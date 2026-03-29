package com.seatsync.service;

import com.seatsync.dto.EventRequest;
import com.seatsync.dto.EventResponse;
import com.seatsync.dto.SeatMapResponse;
import com.seatsync.dto.SeatResponse;
import com.seatsync.entity.Event;
import com.seatsync.entity.Seat;
import com.seatsync.exception.ResourceNotFoundException;
import com.seatsync.repository.EventRepository;
import com.seatsync.repository.SeatRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventService {

    private final EventRepository eventRepository;
    private final SeatRepository seatRepository;

    public Page<EventResponse> searchEvents(String city, String category,
                                             LocalDateTime from, LocalDateTime to,
                                             String keyword, Pageable pageable) {
        return eventRepository.searchEvents(city, category, from, to, keyword, pageable)
                .map(EventResponse::from);
    }

    public EventResponse getEvent(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found: " + id));
        return EventResponse.from(event);
    }

    @Transactional
    public EventResponse createEvent(EventRequest request) {
        Event event = Event.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .category(request.getCategory().toUpperCase())
                .venue(request.getVenue())
                .city(request.getCity())
                .eventDate(request.getEventDate())
                .totalSeats(request.getTotalSeats())
                .availableSeats(request.getTotalSeats())
                .priceMin(request.getPriceMin())
                .priceMax(request.getPriceMax())
                .imageUrl(request.getImageUrl())
                .build();

        event = eventRepository.save(event);
        log.info("Created event: {} (id={})", event.getTitle(), event.getId());
        return EventResponse.from(event);
    }

    @Transactional
    public EventResponse createEventWithSeats(EventRequest request, List<SeatConfig> seatConfigs) {
        EventResponse eventResponse = createEvent(request);
        Long eventId = eventResponse.getId();
        Event event = eventRepository.findById(eventId).orElseThrow();

        List<Seat> seats = new ArrayList<>();
        for (SeatConfig config : seatConfigs) {
            for (int i = 1; i <= config.count(); i++) {
                seats.add(Seat.builder()
                        .event(event)
                        .rowLabel(config.rowLabel())
                        .seatNumber(i)
                        .category(config.category())
                        .price(config.price())
                        .build());
            }
        }
        seatRepository.saveAll(seats);
        log.info("Created {} seats for event {}", seats.size(), eventId);
        return eventResponse;
    }

    public SeatMapResponse getSeatMap(Long eventId) {
        if (!eventRepository.existsById(eventId)) {
            throw new ResourceNotFoundException("Event not found: " + eventId);
        }

        List<Seat> seats = seatRepository.findByEventIdOrderByRowLabelAscSeatNumberAsc(eventId);

        Map<String, List<Seat>> grouped = seats.stream()
                .collect(Collectors.groupingBy(Seat::getRowLabel, LinkedHashMap::new, Collectors.toList()));

        List<SeatMapResponse.SeatRow> rows = grouped.entrySet().stream()
                .map(entry -> SeatMapResponse.SeatRow.builder()
                        .rowLabel(entry.getKey())
                        .category(entry.getValue().get(0).getCategory())
                        .seats(entry.getValue().stream().map(SeatResponse::from).toList())
                        .build())
                .toList();

        return SeatMapResponse.builder()
                .eventId(eventId)
                .rows(rows)
                .build();
    }

    public record SeatConfig(String rowLabel, String category, BigDecimal price, int count) {}
}
