package com.seatsync.dto;

import com.seatsync.entity.Booking;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class BookingResponse {
    private String bookingRef;
    private String status;
    private String paymentStatus;
    private BigDecimal totalAmount;
    private LocalDateTime expiresAt;
    private LocalDateTime bookedAt;
    private Long eventId;
    private String eventTitle;
    private List<SeatResponse> seats;

    public static BookingResponse from(Booking booking) {
        return BookingResponse.builder()
                .bookingRef(booking.getBookingRef())
                .status(booking.getStatus().name())
                .paymentStatus(booking.getPaymentStatus() != null ? booking.getPaymentStatus().name() : null)
                .totalAmount(booking.getTotalAmount())
                .expiresAt(booking.getExpiresAt())
                .bookedAt(booking.getBookedAt())
                .eventId(booking.getEvent().getId())
                .eventTitle(booking.getEvent().getTitle())
                .seats(booking.getSeats().stream().map(SeatResponse::from).toList())
                .build();
    }
}
