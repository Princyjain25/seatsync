package com.seatsync.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class BookingEventProducer {

    private final KafkaTemplate<String, BookingEvent> kafkaTemplate;

    public void sendBookingConfirmed(BookingEvent event) {
        log.info("Publishing booking.confirmed: {}", event.getBookingRef());
        kafkaTemplate.send("booking.confirmed", event.getBookingRef(), event);
    }

    public void sendBookingCancelled(BookingEvent event) {
        log.info("Publishing booking.cancelled: {}", event.getBookingRef());
        kafkaTemplate.send("booking.cancelled", event.getBookingRef(), event);
    }

    public void sendPaymentFailed(BookingEvent event) {
        log.info("Publishing payment.failed: {}", event.getBookingRef());
        kafkaTemplate.send("payment.failed", event.getBookingRef(), event);
    }
}
