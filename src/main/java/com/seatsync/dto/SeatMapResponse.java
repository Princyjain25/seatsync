package com.seatsync.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class SeatMapResponse {
    private Long eventId;
    private List<SeatRow> rows;

    @Data
    @Builder
    public static class SeatRow {
        private String rowLabel;
        private String category;
        private List<SeatResponse> seats;
    }
}
