package com.staywise.repository;

import com.staywise.model.Booking;
import com.staywise.model.BookingStatus;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    @Query("select count(b) from Booking b where b.room.id = :roomId and b.status = :status " +
           "and b.checkIn < :requestedCheckOut and b.checkOut > :requestedCheckIn")
    long countOverlappingBookings(@Param("roomId") Long roomId,
                                  @Param("requestedCheckIn") LocalDate requestedCheckIn,
                                  @Param("requestedCheckOut") LocalDate requestedCheckOut,
                                  @Param("status") BookingStatus status);

    Optional<Booking> findByReferenceAndGuestEmailIgnoreCase(String reference, String guestEmail);
}
