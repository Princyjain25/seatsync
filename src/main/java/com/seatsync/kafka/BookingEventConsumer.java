package com.seatsync.kafka;

import com.seatsync.entity.Notification;
import com.seatsync.entity.User;
import com.seatsync.repository.BookingRepository;
import com.seatsync.repository.NotificationRepository;
import com.seatsync.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class BookingEventConsumer {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;

    @KafkaListener(topics = "booking.confirmed", groupId = "seatsync-group")
    public void handleBookingConfirmed(BookingEvent event) {
        log.info("Received booking.confirmed: {} for user {}", event.getBookingRef(), event.getUserEmail());

        saveNotification(event, "BOOKING_CONFIRMED", "EMAIL",
                String.format("Your booking %s for '%s' is confirmed! Amount: ₹%s",
                        event.getBookingRef(), event.getEventTitle(), event.getTotalAmount()));
    }

    @KafkaListener(topics = "booking.cancelled", groupId = "seatsync-group")
    public void handleBookingCancelled(BookingEvent event) {
        log.info("Received booking.cancelled: {} for user {}", event.getBookingRef(), event.getUserEmail());

        saveNotification(event, "BOOKING_CANCELLED", "EMAIL",
                String.format("Your booking %s for '%s' has been cancelled. Refund of ₹%s will be processed.",
                        event.getBookingRef(), event.getEventTitle(), event.getTotalAmount()));
    }

    @KafkaListener(topics = "payment.failed", groupId = "seatsync-group")
    public void handlePaymentFailed(BookingEvent event) {
        log.info("Received payment.failed: {} for user {}", event.getBookingRef(), event.getUserEmail());

        saveNotification(event, "PAYMENT_FAILED", "EMAIL",
                String.format("Payment failed for booking %s. Your held seats have been released.",
                        event.getBookingRef()));
    }

    private void saveNotification(BookingEvent event, String type, String channel, String message) {
        User user = userRepository.findById(event.getUserId()).orElse(null);
        if (user == null) {
            log.warn("User not found for notification: {}", event.getUserId());
            return;
        }

        var booking = bookingRepository.findByBookingRef(event.getBookingRef()).orElse(null);

        Notification notification = Notification.builder()
                .user(user)
                .booking(booking)
                .type(type)
                .channel(channel)
                .message(message)
                .sent(true)
                .build();

        notificationRepository.save(notification);
        log.info("Notification saved: [{}] {} → {}", type, message, user.getEmail());
    }
}
