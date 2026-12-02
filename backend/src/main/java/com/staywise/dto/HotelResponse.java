package com.staywise.dto;

import java.math.BigDecimal;
import java.util.List;

public record HotelResponse(Long id, String name, String location, String description,
                            List<String> amenities, BigDecimal pricePerNight,
                            String roomType, int totalRooms, String cancellationPolicy) {}
