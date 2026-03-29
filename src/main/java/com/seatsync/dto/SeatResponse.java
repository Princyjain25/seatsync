package com.seatsync.dto;

import com.seatsync.entity.Seat;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class SeatResponse {
    private Long id;
    private String rowLabel;
    private Integer seatNumber;
    private String category;
    private BigDecimal price;
    private String status;

    public static SeatResponse from(Seat seat) {
        return SeatResponse.builder()
                .id(seat.getId())
                .rowLabel(seat.getRowLabel())
                .seatNumber(seat.getSeatNumber())
                .category(seat.getCategory())
                .price(seat.getPrice())
                .status(seat.getStatus().name())
                .build();
    }
}
