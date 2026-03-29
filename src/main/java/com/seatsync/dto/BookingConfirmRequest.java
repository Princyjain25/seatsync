package com.seatsync.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BookingConfirmRequest {

    @NotBlank
    private String bookingRef;

    @NotBlank
    private String razorpayPaymentId;

    private String razorpayOrderId;

    private String razorpaySignature;
}
