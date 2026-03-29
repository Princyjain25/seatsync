package com.seatsync.controller;

import com.seatsync.dto.BookingConfirmRequest;
import com.seatsync.dto.BookingHoldRequest;
import com.seatsync.dto.BookingResponse;
import com.seatsync.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping("/hold")
    public ResponseEntity<BookingResponse> holdSeats(@Valid @RequestBody BookingHoldRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.holdSeats(request));
    }

    @PostMapping("/confirm")
    public ResponseEntity<BookingResponse> confirmBooking(@Valid @RequestBody BookingConfirmRequest request) {
        BookingResponse response = bookingService.confirmBooking(
                request.getBookingRef(), request.getRazorpayPaymentId());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{ref}")
    public ResponseEntity<BookingResponse> getBooking(@PathVariable String ref) {
        return ResponseEntity.ok(bookingService.getBooking(ref));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<BookingResponse>> getUserBookings(@PathVariable Long userId) {
        return ResponseEntity.ok(bookingService.getUserBookings(userId));
    }

    @DeleteMapping("/{ref}")
    public ResponseEntity<BookingResponse> cancelBooking(@PathVariable String ref) {
        return ResponseEntity.ok(bookingService.cancelBooking(ref));
    }
}
