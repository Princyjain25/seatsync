package com.seatsync.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class AiRecommendResponse {
    private String message;
    private List<EventRecommendation> recommendations;

    @Data
    @Builder
    public static class EventRecommendation {
        private Long eventId;
        private String title;
        private String reason;
    }
}
