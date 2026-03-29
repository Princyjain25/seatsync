package com.seatsync.service;

import com.seatsync.dto.BookingHoldRequest;
import com.seatsync.dto.BookingResponse;
import com.seatsync.entity.Booking;
import com.seatsync.entity.Booking.BookingStatus;
import com.seatsync.entity.Event;
import com.seatsync.entity.Seat;
import com.seatsync.entity.Seat.SeatStatus;
import com.seatsync.entity.User;
import com.seatsync.exception.BookingExpiredException;
import com.seatsync.exception.ResourceNotFoundException;
import com.seatsync.exception.SeatUnavailableException;
import com.seatsync.kafka.BookingEvent;
import com.seatsync.kafka.BookingEventProducer;
import com.seatsync.repository.BookingRepository;
import com.seatsync.repository.EventRepository;
import com.seatsync.repository.SeatRepository;
import com.seatsync.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingService {

    private final BookingRepository bookingRepository;
    private final SeatRepository seatRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final SeatLockService seatLockService;
    private final BookingEventProducer bookingEventProducer;

    @Value("${seatsync.booking.lock-ttl-minutes:5}")
    private int lockTtlMinutes;

    /**
     * STEP 1: Hold seats — Redis lock + DB optimistic lock.
     * This is the concurrency-critical path.
     */
    @Transactional
    public BookingResponse holdSeats(BookingHoldRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + request.getUserId()));

        Event event = eventRepository.findById(request.getEventId())
                .orElseThrow(() -> new ResourceNotFoundException("Event not found: " + request.getEventId()));

        List<Long> seatIds = request.getSeatIds();

        // Generate unique booking reference
        String bookingRef = "BK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        // 1. Try Redis distributed lock first (fast-fail for concurrent requests)
        boolean locked = seatLockService.tryLockSeats(event.getId(), seatIds, bookingRef);
        if (!locked) {
            throw new SeatUnavailableException("One or more seats are currently being held by another user");
        }

        try {
            // 2. DB-level check — update seats from AVAILABLE → LOCKED (optimistic locking via @Version)
            int updated = seatRepository.updateStatusByIdsAndExpectedStatus(
                    seatIds, SeatStatus.LOCKED, SeatStatus.AVAILABLE);

            if (updated < seatIds.size()) {
                // Some seats were not AVAILABLE in DB — rollback Redis locks
                seatLockService.releaseSeats(event.getId(), seatIds, bookingRef);
                // Revert the ones that were updated
                seatRepository.updateStatusByIdsAndExpectedStatus(seatIds, SeatStatus.AVAILABLE, SeatStatus.LOCKED);
                throw new SeatUnavailableException(
                        "Only " + updated + " of " + seatIds.size() + " seats are available");
            }

            // 3. Calculate total amount
            List<Seat> seats = seatRepository.findAllById(seatIds);
            BigDecimal totalAmount = seats.stream()
                    .map(Seat::getPrice)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // 4. Create booking with PENDING status
            Booking booking = Booking.builder()
                    .bookingRef(bookingRef)
                    .user(user)
                    .event(event)
                    .status(BookingStatus.PENDING)
                    .totalAmount(totalAmount)
                    .expiresAt(LocalDateTime.now().plusMinutes(lockTtlMinutes))
                    .seats(seats)
                    .build();

            booking = bookingRepository.save(booking);

            // 5. Decrement available seats on the event
            event.setAvailableSeats(event.getAvailableSeats() - seatIds.size());
            eventRepository.save(event);

            log.info("Seats held: bookingRef={}, user={}, event={}, seats={}",
                    bookingRef, user.getEmail(), event.getTitle(), seatIds);

            return BookingResponse.from(booking);

        } catch (SeatUnavailableException e) {
            throw e;
        } catch (Exception e) {
            // Rollback Redis locks on any unexpected error
            seatLockService.releaseSeats(event.getId(), seatIds, bookingRef);
            throw new RuntimeException("Failed to hold seats: " + e.getMessage(), e);
        }
    }

    /**
     * STEP 2: Confirm booking after payment verification.
     */
    @Transactional
    public BookingResponse confirmBooking(String bookingRef, String paymentId) {
        Booking booking = bookingRepository.findByBookingRef(bookingRef)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + bookingRef));

        if (booking.getStatus() == BookingStatus.EXPIRED) {
            throw new BookingExpiredException("Booking " + bookingRef + " has expired");
        }
        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            return BookingResponse.from(booking);
        }
        if (LocalDateTime.now().isAfter(booking.getExpiresAt())) {
            expireBooking(booking);
            throw new BookingExpiredException("Booking " + bookingRef + " has expired");
        }

        // Update seat status: LOCKED → BOOKED
        List<Long> seatIds = booking.getSeats().stream().map(Seat::getId).toList();
        seatRepository.updateStatusByIdsAndExpectedStatus(seatIds, SeatStatus.BOOKED, SeatStatus.LOCKED);

        // Update booking
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setPaymentId(paymentId);
        booking.setPaymentStatus(Booking.PaymentStatus.PAID);
        bookingRepository.save(booking);

        // Release Redis locks (no longer needed after BOOKED)
        seatLockService.releaseSeats(booking.getEvent().getId(), seatIds, bookingRef);

        // Publish Kafka event
        bookingEventProducer.sendBookingConfirmed(buildKafkaEvent(booking, "CONFIRMED"));

        log.info("Booking confirmed: {}", bookingRef);
        return BookingResponse.from(booking);
    }

    /**
     * Cancel a booking — release seats back to AVAILABLE.
     */
    @Transactional
    public BookingResponse cancelBooking(String bookingRef) {
        Booking booking = bookingRepository.findByBookingRef(bookingRef)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + bookingRef));

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            return BookingResponse.from(booking);
        }

        List<Long> seatIds = booking.getSeats().stream().map(Seat::getId).toList();

        // Release seats: LOCKED/BOOKED → AVAILABLE
        seatRepository.updateStatusByIdsAndExpectedStatus(seatIds, SeatStatus.AVAILABLE, SeatStatus.LOCKED);
        seatRepository.updateStatusByIdsAndExpectedStatus(seatIds, SeatStatus.AVAILABLE, SeatStatus.BOOKED);

        // Release Redis locks
        seatLockService.releaseSeats(booking.getEvent().getId(), seatIds, bookingRef);

        // Restore available seats count
        Event event = booking.getEvent();
        event.setAvailableSeats(event.getAvailableSeats() + seatIds.size());
        eventRepository.save(event);

        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);

        // Publish Kafka event
        bookingEventProducer.sendBookingCancelled(buildKafkaEvent(booking, "CANCELLED"));

        log.info("Booking cancelled: {}", bookingRef);
        return BookingResponse.from(booking);
    }

    public BookingResponse getBooking(String bookingRef) {
        Booking booking = bookingRepository.findByBookingRef(bookingRef)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + bookingRef));
        return BookingResponse.from(booking);
    }

    public List<BookingResponse> getUserBookings(Long userId) {
        return bookingRepository.findByUserId(userId).stream()
                .map(BookingResponse::from)
                .toList();
    }

    /**
     * Scheduled job: expire PENDING bookings that have passed their expiresAt.
     * Runs every minute (configured via YAML: seatsync.booking.cleanup-cron).
     */
    @Scheduled(cron = "${seatsync.booking.cleanup-cron}")
    @Transactional
    public void cleanupExpiredBookings() {
        List<Booking> expired = bookingRepository
                .findByStatusAndExpiresAtBefore(BookingStatus.PENDING, LocalDateTime.now());

        for (Booking booking : expired) {
            expireBooking(booking);
        }

        if (!expired.isEmpty()) {
            log.info("Expired {} pending bookings", expired.size());
        }
    }

    private BookingEvent buildKafkaEvent(Booking booking, String action) {
        return BookingEvent.builder()
                .bookingRef(booking.getBookingRef())
                .userId(booking.getUser().getId())
                .userEmail(booking.getUser().getEmail())
                .userName(booking.getUser().getName())
                .eventId(booking.getEvent().getId())
                .eventTitle(booking.getEvent().getTitle())
                .totalAmount(booking.getTotalAmount())
                .seatIds(booking.getSeats().stream().map(Seat::getId).toList())
                .action(action)
                .build();
    }

    private void expireBooking(Booking booking) {
        List<Long> seatIds = booking.getSeats().stream().map(Seat::getId).toList();

        seatRepository.updateStatusByIdsAndExpectedStatus(seatIds, SeatStatus.AVAILABLE, SeatStatus.LOCKED);
        seatLockService.releaseSeats(booking.getEvent().getId(), seatIds, booking.getBookingRef());

        Event event = booking.getEvent();
        event.setAvailableSeats(event.getAvailableSeats() + seatIds.size());
        eventRepository.save(event);

        booking.setStatus(BookingStatus.EXPIRED);
        bookingRepository.save(booking);

        log.info("Expired booking: {}", booking.getBookingRef());
    }
}
