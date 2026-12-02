package com.staywise.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record BookingRequest(
        @NotNull Long hotelId,
        @NotNull LocalDate checkIn,
        @NotNull LocalDate checkOut,
        @NotBlank @Size(max = 100) String guestName,
        @NotBlank @Email @Size(max = 180) String guestEmail
) {}
