package com.seatsync.repository;

import com.seatsync.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Query("SELECT b FROM Booking b LEFT JOIN FETCH b.event LEFT JOIN FETCH b.seats LEFT JOIN FETCH b.user WHERE b.bookingRef = :ref")
    Optional<Booking> findByBookingRef(@Param("ref") String bookingRef);

    @Query("SELECT DISTINCT b FROM Booking b LEFT JOIN FETCH b.event LEFT JOIN FETCH b.seats WHERE b.user.id = :userId AND b.status IN ('PENDING', 'CONFIRMED')")
    List<Booking> findByUserId(@Param("userId") Long userId);

    List<Booking> findByStatusAndExpiresAtBefore(Booking.BookingStatus status, LocalDateTime now);
}
