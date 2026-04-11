package com.example.hotelbooking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.hotelbooking.entity.RoomImage;

@Repository
public interface RoomImageRepository extends JpaRepository<RoomImage, Long> {
}
