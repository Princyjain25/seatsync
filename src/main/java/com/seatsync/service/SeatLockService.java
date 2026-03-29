package com.seatsync.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class SeatLockService {

    private final StringRedisTemplate redisTemplate;

    @Value("${seatsync.booking.lock-ttl-minutes:5}")
    private int lockTtlMinutes;

    private String lockKey(Long eventId, Long seatId) {
        return "seat-lock:" + eventId + ":" + seatId;
    }

    /**
     * Try to acquire Redis locks for all seats atomically.
     * If any seat is already locked by someone else, release all acquired locks and return false.
     */
    public boolean tryLockSeats(Long eventId, List<Long> seatIds, String bookingRef) {
        for (Long seatId : seatIds) {
            String key = lockKey(eventId, seatId);
            Boolean acquired = redisTemplate.opsForValue()
                    .setIfAbsent(key, bookingRef, lockTtlMinutes, TimeUnit.MINUTES);

            if (Boolean.FALSE.equals(acquired)) {
                // Someone else holds this lock — rollback all acquired
                log.warn("Seat {} already locked for event {}", seatId, eventId);
                releaseSeats(eventId, seatIds.subList(0, seatIds.indexOf(seatId)), bookingRef);
                return false;
            }
            log.debug("Locked seat {} for event {} (bookingRef={})", seatId, eventId, bookingRef);
        }
        return true;
    }

    /**
     * Release Redis locks only if they belong to the given bookingRef (prevent releasing someone else's lock).
     */
    public void releaseSeats(Long eventId, List<Long> seatIds, String bookingRef) {
        for (Long seatId : seatIds) {
            String key = lockKey(eventId, seatId);
            String holder = redisTemplate.opsForValue().get(key);
            if (bookingRef.equals(holder)) {
                redisTemplate.delete(key);
                log.debug("Released lock for seat {} event {}", seatId, eventId);
            }
        }
    }

    /**
     * Check if a seat is currently locked in Redis.
     */
    public boolean isSeatLocked(Long eventId, Long seatId) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(lockKey(eventId, seatId)));
    }
}
