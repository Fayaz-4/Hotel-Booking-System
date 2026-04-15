package com.example.hotelbooking.service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.hotelbooking.dto.admin.AdminHotelRequest;
import com.example.hotelbooking.dto.admin.AdminHotelResponse;
import com.example.hotelbooking.entity.Hotel;
import com.example.hotelbooking.entity.HotelCategory;
import com.example.hotelbooking.exception.HotelNotFoundException;
import com.example.hotelbooking.repository.HotelRepository;

@Service
@Transactional
public class SuperAdminHotelService {

    private final HotelRepository hotelRepository;

    public SuperAdminHotelService(HotelRepository hotelRepository) {
        this.hotelRepository = hotelRepository;
    }

    @Transactional(readOnly = true)
    public List<Hotel> listAllHotels(boolean includeInactive) {
        List<Hotel> all = hotelRepository.findAll();
        all = all.stream().filter(hotel -> hotel != null && !hotel.isDeleted()).toList();
        if (includeInactive) {
            return all;
        }
        return all.stream().filter(Hotel::isActive).toList();
    }

    public Hotel createHotel(AdminHotelRequest request) {
        String name = Objects.requireNonNullElse(request.name(), "").trim();
        String city = Objects.requireNonNullElse(request.city(), "").trim();
        String address = Objects.requireNonNullElse(request.address(), "").trim();

        if (name.isEmpty() || city.isEmpty() || address.isEmpty()) {
            throw new IllegalArgumentException("Name, city, and address are required");
        }

        Hotel hotel = new Hotel();
        hotel.setName(name);
        hotel.setCity(city);
        hotel.setAddress(address);
        hotel.setDescription(request.description());
        hotel.setRating(request.rating());
        hotel.setBasePrice(request.basePrice());
        hotel.setImageUrl(request.imageUrl());
        hotel.setAmenities(request.amenities());
        hotel.setActive(request.isActive() == null ? true : request.isActive());

        return hotelRepository.save(hotel);
    }

    public Hotel updateHotel(Long hotelId, AdminHotelRequest request) {
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new HotelNotFoundException("Hotel not found"));

        applyHotelUpdates(hotel, request);
        return hotelRepository.save(hotel);
    }

    /**
     * Hard delete: removes the hotel row from the database.
     *
     * If the hotel is referenced by existing bookings (FK constraints), this falls back to
     * deactivating the hotel (isActive = false) so it disappears from user listings.
     */
    public void deleteHotel(Long hotelId) {
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new HotelNotFoundException("Hotel not found"));
        try {
            hotelRepository.delete(hotel);
            hotelRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            hotel.setActive(false);
            hotel.setDeleted(true);
            hotelRepository.save(hotel);
            hotelRepository.flush();
        }
    }

    public Hotel addHotelToCategory(Long hotelId, HotelCategory category) {
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new HotelNotFoundException("Hotel not found"));

        if (hotel.isDeleted()) {
            throw new HotelNotFoundException("Hotel not found");
        }

        hotel.getCategories().add(category);
        return hotelRepository.save(hotel);
    }

    public Hotel removeHotelFromCategory(Long hotelId, HotelCategory category) {
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new HotelNotFoundException("Hotel not found"));

        if (hotel.isDeleted()) {
            throw new HotelNotFoundException("Hotel not found");
        }

        hotel.getCategories().remove(category);
        return hotelRepository.save(hotel);
    }

    @Transactional(readOnly = true)
    public AdminHotelResponse toAdminHotelResponse(Hotel hotel) {
        List<String> categories = hotel.getCategories().stream().map(HotelCategory::name).collect(Collectors.toList());
        return new AdminHotelResponse(
                hotel.getId(),
                hotel.getName(),
                hotel.getCity(),
                hotel.getAddress(),
                hotel.getDescription(),
                hotel.getRating(),
                hotel.getBasePrice(),
                hotel.getImageUrl(),
                hotel.getAmenities(),
                hotel.isActive(),
                hotel.getAdmin() != null ? hotel.getAdmin().getId() : null,
                hotel.getAdmin() != null ? hotel.getAdmin().getName() : null,
                hotel.getAdmin() != null ? hotel.getAdmin().getEmail() : null,
                categories);
    }

    private void applyHotelUpdates(Hotel hotel, AdminHotelRequest request) {
        if (request.name() != null && !request.name().isBlank()) {
            hotel.setName(request.name().trim());
        }
        if (request.city() != null && !request.city().isBlank()) {
            hotel.setCity(request.city().trim());
        }
        if (request.address() != null && !request.address().isBlank()) {
            hotel.setAddress(request.address().trim());
        }
        if (request.description() != null) {
            hotel.setDescription(request.description());
        }
        if (request.rating() != null) {
            hotel.setRating(request.rating());
        }
        if (request.basePrice() != null) {
            hotel.setBasePrice(request.basePrice());
        }
        if (request.imageUrl() != null) {
            hotel.setImageUrl(request.imageUrl());
        }
        if (request.amenities() != null) {
            hotel.setAmenities(request.amenities());
        }
        if (request.isActive() != null) {
            hotel.setActive(request.isActive());
        }
    }
}
