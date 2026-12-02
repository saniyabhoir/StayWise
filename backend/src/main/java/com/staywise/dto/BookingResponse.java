package com.staywise.dto;

import com.staywise.model.BookingStatus;
import java.math.BigDecimal;
import java.time.LocalDate;

public record BookingResponse(String reference, String hotelName, String location,
                              LocalDate checkIn, LocalDate checkOut, String guestName,
                              String guestEmail, long nights, BigDecimal pricePerNight,
                              BigDecimal totalPrice, String cancellationPolicy,
                              BookingStatus status) {}
