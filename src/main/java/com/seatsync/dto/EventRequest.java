package com.seatsync.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class EventRequest {

    @NotBlank
    private String title;

    private String description;

    @NotBlank
    private String category;

    @NotBlank
    private String venue;

    @NotBlank
    private String city;

    @NotNull
    private LocalDateTime eventDate;

    @NotNull @Positive
    private Integer totalSeats;

    private BigDecimal priceMin;
    private BigDecimal priceMax;
    private String imageUrl;
}
