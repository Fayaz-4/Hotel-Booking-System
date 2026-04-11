package com.example.hotelbooking.repository;

import com.example.hotelbooking.entity.Hotel;
import com.example.hotelbooking.entity.HotelCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;

import java.util.Optional;

@Repository
public interface HotelRepository extends JpaRepository<Hotel, Long> {

    long countByIsActiveTrue();

    Optional<Hotel> findByNameAndCityAllIgnoreCase(String name, String city);

    Optional<Hotel> findByNameIgnoreCaseAndCityIgnoreCase(String name, String city);

    /**
     * Find active hotels in a specific city
     */
    List<Hotel> findByCityIgnoreCaseAndIsActiveTrue(String city);

    /**
     * Find active hotels across all cities (used for smart search when city is missing).
     * Use Pageable to apply a safe upper-bound.
     */
    List<Hotel> findByIsActiveTrue(Pageable pageable);

    /**
     * Search hotels by city
     */
    List<Hotel> findByCityContainingIgnoreCaseAndIsActiveTrue(String city);

    /**
     * Search hotels by name
     */
    List<Hotel> findByNameContainingIgnoreCaseAndIsActiveTrue(String name);

    /**
     * Find distinct hotels by category.
     */
    List<Hotel> findDistinctByCategoriesContaining(HotelCategory category);

    /**
     * Find hotels by city and category.
     */
    List<Hotel> findByCityIgnoreCaseAndCategoriesContaining(String city, HotelCategory category);
    
    List<Hotel> findByCity(String city);

    List<Hotel> findByAdminId(Long adminId);

    Optional<Hotel> findFirstByAdminId(Long adminId);

    Optional<Hotel> findByAdmin_Id(Long adminId);

    List<Hotel> findByAdminIsNull();
}
