package com.seatsync.dto;

import com.seatsync.entity.Event;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class EventResponse {
    private Long id;
    private String title;
    private String description;
    private String category;
    private String venue;
    private String city;
    private LocalDateTime eventDate;
    private Integer totalSeats;
    private Integer availableSeats;
    private BigDecimal priceMin;
    private BigDecimal priceMax;
    private String imageUrl;

    public static EventResponse from(Event event) {
        return EventResponse.builder()
                .id(event.getId())
                .title(event.getTitle())
                .description(event.getDescription())
                .category(event.getCategory())
                .venue(event.getVenue())
                .city(event.getCity())
                .eventDate(event.getEventDate())
                .totalSeats(event.getTotalSeats())
                .availableSeats(event.getAvailableSeats())
                .priceMin(event.getPriceMin())
                .priceMax(event.getPriceMax())
                .imageUrl(event.getImageUrl())
                .build();
    }
}
