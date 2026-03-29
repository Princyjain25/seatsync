package com.seatsync.ai;

import com.seatsync.dto.AiRecommendResponse;
import com.seatsync.dto.AiRecommendResponse.EventRecommendation;
import com.seatsync.entity.Event;
import com.seatsync.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventRecommendationService {

    private final ChatClient.Builder chatClientBuilder;
    private final EventRepository eventRepository;

    private static final String SYSTEM_PROMPT = """
            You are SeatSync AI — an event recommendation assistant.
            You help users find the best events based on their preferences.
            
            You will be given a list of available events. Based on the user's query,
            recommend the most relevant events. For each recommendation, provide:
            - The event ID (from the list)
            - A short reason why this event matches the user's query
            
            Format your response EXACTLY as:
            RECOMMENDATION: [eventId] | [eventTitle] | [reason]
            
            If no events match, say "No matching events found" and suggest what
            kinds of events the user might enjoy.
            Always be helpful, concise, and enthusiastic about events!
            """;

    public AiRecommendResponse recommend(String userQuery) {
        // Fetch all upcoming events from DB to provide as context
        List<Event> events = eventRepository.findAll(PageRequest.of(0, 50)).getContent();

        String eventContext = buildEventContext(events);

        String fullPrompt = String.format("""
                Available Events:
                %s
                
                User Query: %s
                """, eventContext, userQuery);

        try {
            ChatClient chatClient = chatClientBuilder.build();

            String aiResponse = chatClient.prompt()
                    .system(SYSTEM_PROMPT)
                    .user(fullPrompt)
                    .call()
                    .content();

            log.info("AI response for query '{}': {}", userQuery, aiResponse);

            // Parse AI response into structured recommendations
            List<EventRecommendation> recommendations = parseRecommendations(aiResponse);

            return AiRecommendResponse.builder()
                    .message(aiResponse)
                    .recommendations(recommendations)
                    .build();

        } catch (Exception e) {
            log.error("AI recommendation failed: {}", e.getMessage());
            // Fallback: return all events as suggestions
            List<EventRecommendation> fallback = events.stream()
                    .limit(3)
                    .map(ev -> EventRecommendation.builder()
                            .eventId(ev.getId())
                            .title(ev.getTitle())
                            .reason("Popular event in " + ev.getCity())
                            .build())
                    .toList();

            return AiRecommendResponse.builder()
                    .message("AI service is currently unavailable. Here are some popular events:")
                    .recommendations(fallback)
                    .build();
        }
    }

    private String buildEventContext(List<Event> events) {
        StringBuilder sb = new StringBuilder();
        for (Event e : events) {
            sb.append(String.format("ID:%d | %s | %s | %s | %s | %s | Seats:%d | ₹%s-₹%s%n",
                    e.getId(), e.getTitle(), e.getCategory(), e.getCity(),
                    e.getVenue(), e.getEventDate(), e.getAvailableSeats(),
                    e.getPriceMin(), e.getPriceMax()));
        }
        return sb.toString();
    }

    private List<EventRecommendation> parseRecommendations(String aiResponse) {
        List<EventRecommendation> recommendations = new ArrayList<>();
        Pattern pattern = Pattern.compile("RECOMMENDATION:\\s*(\\d+)\\s*\\|\\s*(.+?)\\s*\\|\\s*(.+)");
        Matcher matcher = pattern.matcher(aiResponse);

        while (matcher.find()) {
            try {
                recommendations.add(EventRecommendation.builder()
                        .eventId(Long.parseLong(matcher.group(1).trim()))
                        .title(matcher.group(2).trim())
                        .reason(matcher.group(3).trim())
                        .build());
            } catch (NumberFormatException ex) {
                log.warn("Failed to parse event ID from AI response: {}", matcher.group(1));
            }
        }
        return recommendations;
    }
}
