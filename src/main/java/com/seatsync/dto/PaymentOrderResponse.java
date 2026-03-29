package com.seatsync.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PaymentOrderResponse {
    private String razorpayOrderId;
    private Long amount;
    private String currency;
    private String razorpayKeyId;
    private String bookingRef;
}
