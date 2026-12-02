package com.staywise.controller;

import com.staywise.dto.HotelResponse;
import com.staywise.service.HotelService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/hotels")
public class HotelController {
    private final HotelService service;
    public HotelController(HotelService service) { this.service = service; }

    @GetMapping
    public List<HotelResponse> list(@RequestParam(required = false) String location) {
        return service.list(location);
    }

    @GetMapping("/{id}")
    public HotelResponse get(@PathVariable Long id) { return service.get(id); }

    @GetMapping("/{id}/availability")
    public AvailabilityResponse availability(@PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut) {
        return new AvailabilityResponse(id, checkIn, checkOut, service.available(id, checkIn, checkOut));
    }

    public record AvailabilityResponse(Long hotelId, LocalDate checkIn, LocalDate checkOut, int availableRooms) {}
}
