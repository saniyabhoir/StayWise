package com.staywise.repository;

import com.staywise.model.Room;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface RoomRepository extends JpaRepository<Room, Long> {
    Optional<Room> findByHotelId(Long hotelId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Room r join fetch r.hotel where r.hotel.id = :hotelId")
    Optional<Room> findByHotelIdForUpdate(@Param("hotelId") Long hotelId);
}
