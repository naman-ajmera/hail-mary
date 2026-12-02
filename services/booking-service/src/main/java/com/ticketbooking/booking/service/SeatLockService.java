package com.ticketbooking.booking.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.*;

@Service
public class SeatLockService {

    private static final Logger log = LoggerFactory.getLogger(SeatLockService.class);
    private static final String KEY_PREFIX = "seatlock:";

    private final StringRedisTemplate redisTemplate;
    private final long ttlSeconds;

    public SeatLockService(
            StringRedisTemplate redisTemplate,
            @Value("${booking.seat-lock.ttl-seconds:180}") long ttlSeconds) {
        this.redisTemplate = redisTemplate;
        this.ttlSeconds = ttlSeconds;
    }

    /**
     * Atomically acquires pessimistic Redis locks (SET key value NX EX ttlSeconds)
     * for all requested seats. If any seat is already locked, rolls back any locks
     * acquired in this call and throws 409 Conflict.
     */
    public void acquireLocks(String showId, List<String> seatIds, String bookingId) {
        if (seatIds == null || seatIds.isEmpty()) {
            return;
        }

        List<String> acquiredKeys = new ArrayList<>();
        Duration ttl = Duration.ofSeconds(ttlSeconds);

        for (String seatId : seatIds) {
            String key = buildKey(showId, seatId);
            Boolean acquired = redisTemplate.opsForValue().setIfAbsent(key, bookingId, ttl);

            if (!Boolean.TRUE.equals(acquired)) {
                log.warn("Pessimistic lock conflict for key={} (requested by bookingId={})", key, bookingId);
                rollbackKeys(acquiredKeys, bookingId);
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Seat " + seatId + " is currently reserved by another user. Please choose another seat."
                );
            }

            acquiredKeys.add(key);
            log.info("Acquired Redis seat lock: key={} value={} ttl={}s", key, bookingId, ttlSeconds);
        }
    }

    /**
     * Verifies that all requested seats are still locked in Redis by the given bookingId.
     * Returns false if any lock has expired (TTL elapsed) or is owned by another booking.
     */
    public boolean verifyLocksHeld(String showId, List<String> seatIds, String bookingId) {
        if (seatIds == null || seatIds.isEmpty()) {
            return true;
        }
        for (String seatId : seatIds) {
            String key = buildKey(showId, seatId);
            String currentOwner = redisTemplate.opsForValue().get(key);
            if (!bookingId.equals(currentOwner)) {
                log.warn("Redis lock check failed on confirm: key={} expectedBookingId={} actualOwner={}",
                        key, bookingId, currentOwner);
                return false;
            }
        }
        return true;
    }

    /**
     * Releases Redis locks owned by the given bookingId (e.g. after DB confirmation
     * or if booking creation fails before persisting).
     */
    public void releaseLocks(String showId, List<String> seatIds, String bookingId) {
        if (seatIds == null || seatIds.isEmpty()) {
            return;
        }

        for (String seatId : seatIds) {
            String key = buildKey(showId, seatId);
            String currentOwner = redisTemplate.opsForValue().get(key);
            if (bookingId.equals(currentOwner)) {
                redisTemplate.delete(key);
                log.info("Released Redis seat lock: key={} bookingId={}", key, bookingId);
            }
        }
    }

    /**
     * Returns all seat IDs currently locked in Redis for the given showId.
     */
    public Set<String> getLockedSeatsForShow(String showId) {
        String pattern = KEY_PREFIX + showId + ":*";
        Set<String> keys = redisTemplate.keys(pattern);
        if (keys == null || keys.isEmpty()) {
            return Collections.emptySet();
        }

        String prefix = KEY_PREFIX + showId + ":";
        Set<String> lockedSeats = new LinkedHashSet<>();
        for (String key : keys) {
            if (key.startsWith(prefix)) {
                lockedSeats.add(key.substring(prefix.length()));
            }
        }
        return lockedSeats;
    }

    private void rollbackKeys(List<String> keys, String bookingId) {
        for (String key : keys) {
            String currentOwner = redisTemplate.opsForValue().get(key);
            if (bookingId.equals(currentOwner)) {
                redisTemplate.delete(key);
            }
        }
    }

    private String buildKey(String showId, String seatId) {
        return KEY_PREFIX + showId + ":" + seatId;
    }
}
