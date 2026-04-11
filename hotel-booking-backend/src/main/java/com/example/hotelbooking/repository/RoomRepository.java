 package com.example.hotelbooking.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.hotelbooking.entity.Room;
import com.example.hotelbooking.entity.RoomType;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {

    long countByHotelId(Long hotelId);

    List<Room> findByHotelId(Long hotelId);

    /**
     * Get all active rooms for a hotel
     */
    List<Room> findByHotelIdAndIsActiveTrue(Long hotelId);

    /**
     * Get rooms by room type
     */
    List<Room> findByHotelIdAndRoomTypeAndIsActiveTrue(Long hotelId, RoomType roomType);

    /**
     * Find rooms within price range
     */
    List<Room> findByHotelIdAndPricePerNightLessThanEqualAndIsActiveTrue(Long hotelId, BigDecimal maxPrice);

}
