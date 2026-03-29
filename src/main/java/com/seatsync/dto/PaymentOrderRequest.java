package com.seatsync.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PaymentOrderRequest {

    @NotBlank
    private String bookingRef;
}
