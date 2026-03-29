package com.seatsync.config;

import com.seatsync.dto.EventRequest;
import com.seatsync.entity.User;
import com.seatsync.repository.EventRepository;
import com.seatsync.repository.UserRepository;
import com.seatsync.service.EventService;
import com.seatsync.service.EventService.SeatConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Component
@Profile("dev")
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final EventService eventService;
    private final UserRepository userRepository;
    private final EventRepository eventRepository;

    @Override
    public void run(String... args) {
        if (eventRepository.count() > 0) {
            log.info("Data already seeded, skipping.");
            return;
        }

        log.info("Seeding demo data...");

        // Seed users
        User alice = userRepository.save(User.builder()
                .name("Alice Sharma")
                .email("alice@example.com")
                .passwordHash("$2a$10$placeholder")
                .phone("9876543210")
                .build());

        User bob = userRepository.save(User.builder()
                .name("Bob Patel")
                .email("bob@example.com")
                .passwordHash("$2a$10$placeholder")
                .phone("9876543211")
                .build());

        // Seed Event 1: Concert
        EventRequest concert = new EventRequest();
        concert.setTitle("Arijit Singh Live in Concert");
        concert.setDescription("An unforgettable evening of soulful music");
        concert.setCategory("CONCERT");
        concert.setVenue("Palace Grounds");
        concert.setCity("Bangalore");
        concert.setEventDate(LocalDateTime.now().plusDays(10));
        concert.setTotalSeats(50);
        concert.setPriceMin(BigDecimal.valueOf(999));
        concert.setPriceMax(BigDecimal.valueOf(4999));

        eventService.createEventWithSeats(concert, List.of(
                new SeatConfig("A", "VIP", BigDecimal.valueOf(4999), 10),
                new SeatConfig("B", "PREMIUM", BigDecimal.valueOf(2499), 15),
                new SeatConfig("C", "REGULAR", BigDecimal.valueOf(999), 25)
        ));

        // Seed Event 2: Tech Conference
        EventRequest techConf = new EventRequest();
        techConf.setTitle("DevConf India 2026");
        techConf.setDescription("India's largest developer conference");
        techConf.setCategory("CONFERENCE");
        techConf.setVenue("HICC");
        techConf.setCity("Hyderabad");
        techConf.setEventDate(LocalDateTime.now().plusDays(20));
        techConf.setTotalSeats(40);
        techConf.setPriceMin(BigDecimal.valueOf(499));
        techConf.setPriceMax(BigDecimal.valueOf(1999));

        eventService.createEventWithSeats(techConf, List.of(
                new SeatConfig("A", "VIP", BigDecimal.valueOf(1999), 10),
                new SeatConfig("B", "REGULAR", BigDecimal.valueOf(499), 30)
        ));

        // Seed Event 3: Cricket
        EventRequest cricket = new EventRequest();
        cricket.setTitle("IPL 2026 Final");
        cricket.setDescription("The grand finale of IPL 2026");
        cricket.setCategory("SPORTS");
        cricket.setVenue("Wankhede Stadium");
        cricket.setCity("Mumbai");
        cricket.setEventDate(LocalDateTime.now().plusDays(30));
        cricket.setTotalSeats(60);
        cricket.setPriceMin(BigDecimal.valueOf(1500));
        cricket.setPriceMax(BigDecimal.valueOf(9999));

        eventService.createEventWithSeats(cricket, List.of(
                new SeatConfig("A", "VIP", BigDecimal.valueOf(9999), 10),
                new SeatConfig("B", "PREMIUM", BigDecimal.valueOf(4999), 20),
                new SeatConfig("C", "REGULAR", BigDecimal.valueOf(1500), 30)
        ));

        log.info("Demo data seeded: 2 users, 3 events with seats.");
    }
}
