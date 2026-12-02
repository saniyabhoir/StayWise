package com.staywise.config;

import com.staywise.model.Hotel;
import com.staywise.model.Room;
import com.staywise.repository.HotelRepository;
import com.staywise.repository.RoomRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.math.BigDecimal;
import java.util.List;

@Configuration
public class DataSeeder {
    @Bean
    CommandLineRunner seedHotels(HotelRepository hotels, RoomRepository rooms) {
        return args -> {
            if (hotels.count() > 0) return;
            seed(hotels, rooms, "Harbour View Residency", "Mumbai", "Comfortable city stay close to the waterfront.",
                    List.of("Wi-Fi", "Air conditioning", "Breakfast"), "Free cancellation up to 2 days before check-in.",
                    "Deluxe Room", "4200.00", 4);
            seed(hotels, rooms, "Palm Grove Inn", "Goa", "Relaxed stay with easy access to popular beaches.",
                    List.of("Wi-Fi", "Swimming pool", "Parking"), "Free cancellation up to 3 days before check-in.",
                    "Standard Room", "3500.00", 5);
            seed(hotels, rooms, "Sahyadri Comfort Suites", "Pune", "Practical rooms for business and leisure travellers.",
                    List.of("Wi-Fi", "Air conditioning", "Restaurant"), "Free cancellation up to 24 hours before check-in.",
                    "Business Room", "2900.00", 3);
            seed(hotels, rooms, "Lakefront Retreat", "Udaipur", "A quiet retreat with views and warm hospitality.",
                    List.of("Wi-Fi", "Lake view", "Restaurant"), "Free cancellation up to 2 days before check-in.",
                    "Lake View Room", "5100.00", 2);
            seed(hotels, rooms, "Metro Park Hotel", "Bengaluru", "Modern accommodation suited to short city visits.",
                    List.of("Wi-Fi", "Gym", "Parking"), "Free cancellation up to 1 day before check-in.",
                    "Queen Room", "3900.00", 6);
        };
    }

    private void seed(HotelRepository hotels, RoomRepository rooms, String name, String location,
                      String description, List<String> amenities, String policy,
                      String roomType, String price, int count) {
        Hotel hotel = hotels.save(new Hotel(name, location, description, amenities, policy));
        rooms.save(new Room(hotel, new BigDecimal(price), count, roomType));
    }
}
