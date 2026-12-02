package com.staywise.controller;

import com.staywise.dto.BookingRequest;
import com.staywise.dto.BookingResponse;
import com.staywise.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {
    private final BookingService service;
    public BookingController(BookingService service) { this.service = service; }

    @PostMapping
    public BookingResponse create(@Valid @RequestBody BookingRequest request) {
        return service.create(request);
    }

    @GetMapping("/{reference}")
    public BookingResponse find(@PathVariable String reference, @RequestParam String email) {
        return service.find(reference, email);
    }

    @DeleteMapping("/{reference}")
    public BookingResponse cancel(@PathVariable String reference, @RequestParam String email) {
        return service.cancel(reference, email);
    }
}
