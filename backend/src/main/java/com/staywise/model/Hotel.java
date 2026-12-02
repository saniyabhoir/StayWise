package com.staywise.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "hotels")
public class Hotel {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 100)
    private String location;

    @Column(nullable = false, length = 1000)
    private String description;

    @ElementCollection
    @CollectionTable(name = "hotel_amenities", joinColumns = @JoinColumn(name = "hotel_id"))
    @Column(name = "amenity", nullable = false)
    private List<String> amenities = new ArrayList<>();

    @Column(nullable = false, length = 500)
    private String cancellationPolicy;

    protected Hotel() {}

    public Hotel(String name, String location, String description, List<String> amenities, String cancellationPolicy) {
        this.name = name;
        this.location = location;
        this.description = description;
        this.amenities = new ArrayList<>(amenities);
        this.cancellationPolicy = cancellationPolicy;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getLocation() { return location; }
    public String getDescription() { return description; }
    public List<String> getAmenities() { return List.copyOf(amenities); }
    public String getCancellationPolicy() { return cancellationPolicy; }
}
