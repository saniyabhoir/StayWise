package com.staywise.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "rooms")
public class Room {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "hotel_id", nullable = false, unique = true)
    private Hotel hotel;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal pricePerNight;

    @Column(nullable = false)
    private int totalRooms;

    @Column(nullable = false, length = 80)
    private String roomType;

    protected Room() {}

    public Room(Hotel hotel, BigDecimal pricePerNight, int totalRooms, String roomType) {
        this.hotel = hotel;
        this.pricePerNight = pricePerNight;
        this.totalRooms = totalRooms;
        this.roomType = roomType;
    }

    public Long getId() { return id; }
    public Hotel getHotel() { return hotel; }
    public BigDecimal getPricePerNight() { return pricePerNight; }
    public int getTotalRooms() { return totalRooms; }
    public String getRoomType() { return roomType; }
}
