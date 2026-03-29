package com.seatsync.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class BookingHoldRequest {

    @NotNull
    private Long eventId;

    @NotNull
    private Long userId;

    @NotEmpty
    private List<Long> seatIds;
}
