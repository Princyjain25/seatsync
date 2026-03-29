package com.seatsync.controller;

import com.seatsync.dto.BookingConfirmRequest;
import com.seatsync.dto.BookingResponse;
import com.seatsync.dto.PaymentOrderRequest;
import com.seatsync.dto.PaymentOrderResponse;
import com.seatsync.exception.PaymentVerificationException;
import com.seatsync.payment.PaymentService;
import com.seatsync.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    private final BookingService bookingService;

    @PostMapping("/create-order")
    public ResponseEntity<PaymentOrderResponse> createOrder(@Valid @RequestBody PaymentOrderRequest request) {
        return ResponseEntity.ok(paymentService.createOrder(request.getBookingRef()));
    }

    @PostMapping("/verify")
    public ResponseEntity<BookingResponse> verifyAndConfirm(@Valid @RequestBody BookingConfirmRequest request) {
        boolean verified = paymentService.verifyPayment(request);
        if (!verified) {
            throw new PaymentVerificationException("Payment signature verification failed");
        }
        BookingResponse response = bookingService.confirmBooking(
                request.getBookingRef(), request.getRazorpayPaymentId());
        return ResponseEntity.ok(response);
    }
}
