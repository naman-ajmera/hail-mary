package com.ticketbooking.booking.service;

import com.ticketbooking.booking.dto.BookingResponse;
import com.ticketbooking.booking.dto.ConfirmBookingRequest;
import com.ticketbooking.booking.dto.CreateBookingRequest;
import com.ticketbooking.booking.entity.BookingEntity;
import com.ticketbooking.booking.repository.BookingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Service
public class BookingService {

    private static final Logger log = LoggerFactory.getLogger(BookingService.class);

    private final BookingRepository bookingRepository;
    private final StripeService stripeService;
    private final SeatLockService seatLockService;

    public BookingService(
            BookingRepository bookingRepository,
            StripeService stripeService,
            SeatLockService seatLockService) {
        this.bookingRepository = bookingRepository;
        this.stripeService = stripeService;
        this.seatLockService = seatLockService;
    }

    @Transactional
    public BookingResponse createBooking(String userId, CreateBookingRequest request) {
        // 1. Check for seat conflicts with already CONFIRMED bookings in PostgreSQL
        List<BookingEntity> existingConfirmed = bookingRepository.findByShowIdAndStatus(request.showId(), "CONFIRMED");
        Set<String> takenSeats = new HashSet<>();
        for (BookingEntity b : existingConfirmed) {
            takenSeats.addAll(b.getSeatIds());
        }

        for (String requestedSeat : request.seatIds()) {
            if (takenSeats.contains(requestedSeat)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Seat " + requestedSeat + " has been reserved now, please select another seat.");
            }
        }

        String bookingId = UUID.randomUUID().toString();

        // 2. Atomically acquire pessimistic Redis locks (SET seatlock:{showId}:{seatId} {bookingId} NX EX 180)
        seatLockService.acquireLocks(request.showId(), request.seatIds(), bookingId);

        try {
            String currency = (request.currency() != null && !request.currency().isBlank())
                    ? request.currency().toLowerCase()
                    : stripeService.getDefaultCurrency();

            BigDecimal amount = request.totalAmount();
            if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                // Default calculation: €12.50 per seat + €1.50 fee
                amount = BigDecimal.valueOf(request.seatIds().size())
                        .multiply(BigDecimal.valueOf(12.50))
                        .add(BigDecimal.valueOf(1.50 * request.seatIds().size()));
            }

            // Create Stripe PaymentIntent
            StripeService.PaymentIntentResult intentResult = stripeService.createPaymentIntent(
                    amount,
                    currency,
                    bookingId,
                    "Tickets for event " + request.eventId() + ", show " + request.showId()
            );

            String now = Instant.now().toString();
            BookingEntity entity = new BookingEntity(
                    bookingId,
                    userId,
                    request.eventId(),
                    request.showId(),
                    request.seatIds(),
                    amount,
                    currency,
                    "PENDING",
                    intentResult.paymentIntentId(),
                    intentResult.clientSecret(),
                    null,
                    now,
                    null
            );

            BookingEntity saved = bookingRepository.save(entity);
            log.info("Created PENDING booking id={} with paymentIntent={}", bookingId, intentResult.paymentIntentId());

            return mapToResponse(saved);
        } catch (RuntimeException ex) {
            seatLockService.releaseLocks(request.showId(), request.seatIds(), bookingId);
            throw ex;
        }
    }

    @Transactional(noRollbackFor = ResponseStatusException.class)
    public BookingResponse confirmBooking(String bookingId, ConfirmBookingRequest request) {
        BookingEntity entity = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found with id: " + bookingId));

        if ("CONFIRMED".equalsIgnoreCase(entity.getStatus())) {
            log.info("Booking id={} is already CONFIRMED", bookingId);
            return mapToResponse(entity);
        }

        if ("EXPIRED".equalsIgnoreCase(entity.getStatus())
                || "CANCELLED".equalsIgnoreCase(entity.getStatus())
                || "FAILED".equalsIgnoreCase(entity.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This booking is no longer active (status: " + entity.getStatus() + "). Please select your seats again."
            );
        }

        // Verify the Redis pessimistic lock is still held by this booking (hasn't expired after 3 minutes)
        if (!seatLockService.verifyLocksHeld(entity.getShowId(), entity.getSeatIds(), entity.getBookingId())) {
            entity.setStatus("EXPIRED");
            entity.setUpdatedAt(Instant.now().toString());
            bookingRepository.save(entity);
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Your seat reservation expired before payment was completed. Please select your seats again."
            );
        }

        // Belt-and-suspenders: ensure no other confirmed booking in PostgreSQL already holds any of these seats
        List<BookingEntity> existingConfirmed = bookingRepository.findByShowIdAndStatus(entity.getShowId(), "CONFIRMED");
        Set<String> takenSeats = new HashSet<>();
        for (BookingEntity b : existingConfirmed) {
            if (!b.getBookingId().equals(entity.getBookingId()) && b.getSeatIds() != null) {
                takenSeats.addAll(b.getSeatIds());
            }
        }
        for (String seatId : entity.getSeatIds()) {
            if (takenSeats.contains(seatId)) {
                entity.setStatus("CANCELLED");
                entity.setUpdatedAt(Instant.now().toString());
                bookingRepository.save(entity);
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Seat " + seatId + " has already been booked by another user."
                );
            }
        }

        entity.setStatus("CONFIRMED");
        entity.setPaymentMethod(request != null && request.paymentMethod() != null
                ? request.paymentMethod()
                : "Stripe Card Payment");
        entity.setUpdatedAt(Instant.now().toString());

        BookingEntity updated = bookingRepository.save(entity);
        seatLockService.releaseLocks(entity.getShowId(), entity.getSeatIds(), entity.getBookingId());
        log.info("Booking id={} confirmed successfully via {}", bookingId, entity.getPaymentMethod());

        return mapToResponse(updated);
    }

    @Transactional
    public BookingResponse cancelBooking(String bookingId) {
        BookingEntity entity = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found with id: " + bookingId));

        if ("CONFIRMED".equalsIgnoreCase(entity.getStatus())) {
            return mapToResponse(entity);
        }

        if (!"CANCELLED".equalsIgnoreCase(entity.getStatus())) {
            entity.setStatus("CANCELLED");
            entity.setUpdatedAt(Instant.now().toString());
            entity = bookingRepository.save(entity);
        }

        seatLockService.releaseLocks(entity.getShowId(), entity.getSeatIds(), entity.getBookingId());
        log.info("Cancelled PENDING booking id={} and released Redis seat locks", bookingId);
        return mapToResponse(entity);
    }

    @Transactional(readOnly = true)
    public BookingResponse getBooking(String bookingId) {
        return bookingRepository.findById(bookingId)
                .map(this::mapToResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found with id: " + bookingId));
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getUserBookings(String userId) {
        if (userId == null || userId.isBlank()) {
            return Collections.emptyList();
        }
        return bookingRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .filter(b -> "CONFIRMED".equalsIgnoreCase(b.getStatus()))
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<String> getBookedSeatsForShow(String showId) {
        if (showId == null || showId.isBlank()) {
            return Collections.emptyList();
        }
        Set<String> bookedSeats = new LinkedHashSet<>();

        // 1. Permanently confirmed seats from PostgreSQL
        List<BookingEntity> confirmedBookings = bookingRepository.findByShowIdAndStatus(showId, "CONFIRMED");
        for (BookingEntity b : confirmedBookings) {
            if (b.getSeatIds() != null) {
                bookedSeats.addAll(b.getSeatIds());
            }
        }

        // 2. Temporarily locked seats (in-progress checkout, 180s TTL) from Redis
        bookedSeats.addAll(seatLockService.getLockedSeatsForShow(showId));

        return new ArrayList<>(bookedSeats);
    }

    public StripeService getStripeService() {
        return stripeService;
    }

    private BookingResponse mapToResponse(BookingEntity entity) {
        return new BookingResponse(
                entity.getBookingId(),
                entity.getUserId(),
                entity.getEventId(),
                entity.getShowId(),
                entity.getSeatIds(),
                entity.getTotalAmount(),
                entity.getCurrency(),
                entity.getStatus(),
                entity.getStripePaymentIntentId(),
                entity.getStripeClientSecret(),
                entity.getPaymentMethod(),
                stripeService.getPublishableKey(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
