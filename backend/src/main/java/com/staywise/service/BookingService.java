package com.staywise.service;

import com.staywise.dto.BookingRequest;
import com.staywise.dto.BookingResponse;
import com.staywise.exception.ApiException;
import com.staywise.model.*;
import com.staywise.repository.BookingRepository;
import com.staywise.repository.RoomRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
public class BookingService {
    private final BookingRepository bookings;
    private final RoomRepository rooms;

    public BookingService(BookingRepository bookings, RoomRepository rooms) {
        this.bookings = bookings; this.rooms = rooms;
    }

    @Transactional(readOnly = true)
    public int availableRooms(Room room, LocalDate checkIn, LocalDate checkOut) {
        long occupied = bookings.countOverlappingBookings(room.getId(), checkIn, checkOut, BookingStatus.CONFIRMED);
        return Math.max(0, room.getTotalRooms() - (int) occupied);
    }

    @Transactional
    public BookingResponse create(BookingRequest request) {
        HotelService.validateDates(request.checkIn(), request.checkOut());

        // Lock the inventory row until this transaction commits, then recheck capacity.
        Room room = rooms.findByHotelIdForUpdate(request.hotelId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Hotel or room inventory not found."));

        long occupied = bookings.countOverlappingBookings(room.getId(), request.checkIn(),
                request.checkOut(), BookingStatus.CONFIRMED);
        if (occupied >= room.getTotalRooms()) {
            throw new ApiException(HttpStatus.CONFLICT, "No rooms are available for the selected dates.");
        }

        long nights = ChronoUnit.DAYS.between(request.checkIn(), request.checkOut());
        BigDecimal total = room.getPricePerNight().multiply(BigDecimal.valueOf(nights));
        String reference = "SW-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();

        Booking booking = new Booking(reference, room, request.checkIn(), request.checkOut(),
                request.guestName().trim(), request.guestEmail().trim().toLowerCase(),
                room.getPricePerNight(), nights, total, room.getHotel().getCancellationPolicy());
        bookings.save(booking);
        return toResponse(booking);
    }

    @Transactional(readOnly = true)
    public BookingResponse find(String reference, String email) {
        Booking booking = bookings.findByReferenceAndGuestEmailIgnoreCase(reference, email)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Booking not found. Check the reference and email."));
        return toResponse(booking);
    }

    @Transactional
    public BookingResponse cancel(String reference, String email) {
        Booking booking = bookings.findByReferenceAndGuestEmailIgnoreCase(reference, email)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Booking not found. Check the reference and email."));
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new ApiException(HttpStatus.CONFLICT, "This booking is already cancelled.");
        }
        booking.cancel();
        return toResponse(booking);
    }

    private BookingResponse toResponse(Booking b) {
        Hotel h = b.getRoom().getHotel();
        return new BookingResponse(b.getReference(), h.getName(), h.getLocation(), b.getCheckIn(),
                b.getCheckOut(), b.getGuestName(), b.getGuestEmail(), b.getNights(),
                b.getPricePerNight(), b.getTotalPrice(), b.getCancellationPolicySnapshot(), b.getStatus());
    }
}
