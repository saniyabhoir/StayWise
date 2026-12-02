package com.staywise.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "bookings", indexes = {
        @Index(name = "idx_booking_dates_status", columnList = "room_id,check_in,check_out,status")
})
public class Booking {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 24)
    private String reference;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @Column(name = "check_in", nullable = false)
    private LocalDate checkIn;

    @Column(name = "check_out", nullable = false)
    private LocalDate checkOut;

    @Column(nullable = false, length = 100)
    private String guestName;

    @Column(nullable = false, length = 180)
    private String guestEmail;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal pricePerNight;

    @Column(nullable = false)
    private long nights;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalPrice;

    @Column(nullable = false, length = 500)
    private String cancellationPolicySnapshot;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BookingStatus status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    protected Booking() {}

    public Booking(String reference, Room room, LocalDate checkIn, LocalDate checkOut,
                   String guestName, String guestEmail, BigDecimal pricePerNight,
                   long nights, BigDecimal totalPrice, String policySnapshot) {
        this.reference = reference;
        this.room = room;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.guestName = guestName;
        this.guestEmail = guestEmail;
        this.pricePerNight = pricePerNight;
        this.nights = nights;
        this.totalPrice = totalPrice;
        this.cancellationPolicySnapshot = policySnapshot;
        this.status = BookingStatus.CONFIRMED;
        this.createdAt = LocalDateTime.now();
    }

    public void cancel() { this.status = BookingStatus.CANCELLED; }
    public String getReference() { return reference; }
    public Room getRoom() { return room; }
    public LocalDate getCheckIn() { return checkIn; }
    public LocalDate getCheckOut() { return checkOut; }
    public String getGuestName() { return guestName; }
    public String getGuestEmail() { return guestEmail; }
    public BigDecimal getPricePerNight() { return pricePerNight; }
    public long getNights() { return nights; }
    public BigDecimal getTotalPrice() { return totalPrice; }
    public String getCancellationPolicySnapshot() { return cancellationPolicySnapshot; }
    public BookingStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
