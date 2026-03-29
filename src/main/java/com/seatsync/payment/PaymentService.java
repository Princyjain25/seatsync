package com.seatsync.payment;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;
import com.seatsync.dto.BookingConfirmRequest;
import com.seatsync.dto.PaymentOrderResponse;
import com.seatsync.entity.Booking;
import com.seatsync.exception.PaymentVerificationException;
import com.seatsync.exception.ResourceNotFoundException;
import com.seatsync.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final RazorpayClient razorpayClient;
    private final BookingRepository bookingRepository;

    @Value("${seatsync.razorpay.key-id}")
    private String razorpayKeyId;

    @Value("${seatsync.razorpay.key-secret}")
    private String razorpayKeySecret;

    /**
     * Create a Razorpay order for a pending booking.
     * Amount is in paise (INR * 100).
     */
    public PaymentOrderResponse createOrder(String bookingRef) {
        Booking booking = bookingRepository.findByBookingRef(bookingRef)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + bookingRef));

        long amountInPaise = booking.getTotalAmount().multiply(java.math.BigDecimal.valueOf(100)).longValue();

        try {
            JSONObject orderRequest = new JSONObject();
            orderRequest.put("amount", amountInPaise);
            orderRequest.put("currency", "INR");
            orderRequest.put("receipt", bookingRef);

            Order order = razorpayClient.orders.create(orderRequest);
            String razorpayOrderId = order.get("id");

            // Store the Razorpay order ID on the booking
            booking.setPaymentId(razorpayOrderId);
            booking.setPaymentStatus(Booking.PaymentStatus.CREATED);
            bookingRepository.save(booking);

            log.info("Razorpay order created: {} for booking {}", razorpayOrderId, bookingRef);

            return PaymentOrderResponse.builder()
                    .razorpayOrderId(razorpayOrderId)
                    .amount(amountInPaise)
                    .currency("INR")
                    .razorpayKeyId(razorpayKeyId)
                    .bookingRef(bookingRef)
                    .build();

        } catch (RazorpayException e) {
            log.error("Failed to create Razorpay order for booking {}: {}", bookingRef, e.getMessage());
            throw new PaymentVerificationException("Failed to create payment order: " + e.getMessage());
        }
    }

    /**
     * Verify Razorpay payment signature to ensure payment authenticity.
     * This prevents tampered payment callbacks.
     */
    public boolean verifyPayment(BookingConfirmRequest request) {
        try {
            JSONObject attributes = new JSONObject();
            attributes.put("razorpay_order_id", request.getRazorpayOrderId());
            attributes.put("razorpay_payment_id", request.getRazorpayPaymentId());
            attributes.put("razorpay_signature", request.getRazorpaySignature());

            boolean isValid = Utils.verifyPaymentSignature(attributes, razorpayKeySecret);
            log.info("Payment verification for {}: {}", request.getBookingRef(), isValid ? "SUCCESS" : "FAILED");
            return isValid;

        } catch (RazorpayException e) {
            log.error("Payment verification error for {}: {}", request.getBookingRef(), e.getMessage());
            return false;
        }
    }
}
