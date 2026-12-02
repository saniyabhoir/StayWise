package com.staywise.service;

import com.staywise.dto.HotelResponse;
import com.staywise.exception.ApiException;
import com.staywise.model.Hotel;
import com.staywise.model.Room;
import com.staywise.repository.HotelRepository;
import com.staywise.repository.RoomRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
public class HotelService {
    private final HotelRepository hotels;
    private final RoomRepository rooms;
    private final BookingService bookings;

    public HotelService(HotelRepository hotels, RoomRepository rooms, BookingService bookings) {
        this.hotels = hotels; this.rooms = rooms; this.bookings = bookings;
    }

    @Transactional(readOnly = true)
    public List<HotelResponse> list(String location) {
        List<Hotel> found = (location == null || location.isBlank())
                ? hotels.findAll() : hotels.findByLocationContainingIgnoreCase(location.trim());
        return found.stream().map(h -> toResponse(h, rooms.findByHotelId(h.getId()).orElseThrow())).toList();
    }

    @Transactional(readOnly = true)
    public HotelResponse get(Long id) {
        Hotel h = hotels.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Hotel not found."));
        Room r = rooms.findByHotelId(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Room inventory not found."));
        return toResponse(h, r);
    }

    @Transactional(readOnly = true)
    public int available(Long hotelId, LocalDate checkIn, LocalDate checkOut) {
        validateDates(checkIn, checkOut);
        Room room = rooms.findByHotelId(hotelId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Hotel or room inventory not found."));
        return bookings.availableRooms(room, checkIn, checkOut);
    }

    public static void validateDates(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null) throw new ApiException(HttpStatus.BAD_REQUEST, "Check-in and check-out dates are required.");
        if (checkIn.isBefore(LocalDate.now())) throw new ApiException(HttpStatus.BAD_REQUEST, "Check-in date cannot be in the past.");
        if (!checkOut.isAfter(checkIn)) throw new ApiException(HttpStatus.BAD_REQUEST, "Check-out must be after check-in.");
    }

    private HotelResponse toResponse(Hotel h, Room r) {
        return new HotelResponse(h.getId(), h.getName(), h.getLocation(), h.getDescription(),
                h.getAmenities(), r.getPricePerNight(), r.getRoomType(), r.getTotalRooms(), h.getCancellationPolicy());
    }
}
