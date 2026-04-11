package com.example.hotelbooking.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.hotelbooking.dto.admin.AdminHotelRequest;
import com.example.hotelbooking.entity.Hotel;
import com.example.hotelbooking.entity.Role;
import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.exception.ForbiddenException;
import com.example.hotelbooking.exception.HotelNotFoundException;
import com.example.hotelbooking.repository.HotelRepository;

@Service
@Transactional
public class AdminHotelService {

    private final HotelRepository hotelRepository;

    public AdminHotelService(HotelRepository hotelRepository) {
        this.hotelRepository = hotelRepository;
    }

    @Transactional(readOnly = true)
    public List<Hotel> listHotelsForAdmin(User admin) {
        return hotelRepository.findByAdminId(admin.getId());
    }

    @Transactional(readOnly = true)
    public Hotel getHotelForAdmin(User admin) {
        assertAdminRole(admin);
        return hotelRepository.findByAdmin_Id(admin.getId())
                .orElseThrow(() -> new HotelNotFoundException("No hotel assigned to this admin"));
    }

    @Transactional(readOnly = true)
    public Hotel assertAdminOwnsHotel(Long hotelId, User requester) {
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new HotelNotFoundException("Hotel not found"));

        if (requester == null) {
            throw new ForbiddenException("Authentication is required");
        }

        if (requester.getRole() == Role.SUPER_ADMIN) {
            return hotel;
        }

        if (requester.getRole() != Role.ADMIN) {
            throw new ForbiddenException("Admin access required");
        }

        if (hotel.getAdmin() == null || !hotel.getAdmin().getId().equals(requester.getId())) {
            throw new ForbiddenException("You are not authorized to manage this hotel");
        }

        return hotel;
    }

    public Hotel createHotel(AdminHotelRequest request, User admin) {
        if (admin.getHotel() != null) {
            throw new IllegalStateException("Admin is already associated with a hotel");
        }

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
        hotel.setAdmin(admin);
        admin.setHotel(hotel);

        return hotelRepository.save(hotel);
    }

    public Hotel updateHotel(Long hotelId, AdminHotelRequest request, User admin) {
        Hotel hotel = assertAdminOwnsHotel(hotelId, admin);
        applyHotelUpdates(hotel, request);

        return hotelRepository.save(hotel);
    }

    public Hotel updateHotelForAdmin(AdminHotelRequest request, User admin) {
        Hotel hotel = getHotelForAdmin(admin);
        applyHotelUpdates(hotel, request);
        return hotelRepository.save(hotel);
    }

    public Hotel updateHotelImage(MultipartFile file, User admin) {
        Hotel hotel = getHotelForAdmin(admin);

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Image file is required");
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("Only image files are allowed");
        }

        String extension = StringUtils.getFilenameExtension(file.getOriginalFilename());
        String safeExtension = extension == null || extension.isBlank()
                ? "jpg"
                : extension.toLowerCase(Locale.ROOT);
        String filename = "hotel-" + hotel.getId() + "-" + UUID.randomUUID() + "." + safeExtension;

        Path uploadDir = Paths.get("uploads", "hotels", String.valueOf(hotel.getId()));
        try {
            Files.createDirectories(uploadDir);
            Path target = uploadDir.resolve(filename);
            file.transferTo(target);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to store image", ex);
        }

        String imageUrl = "/uploads/hotels/" + hotel.getId() + "/" + filename;
        hotel.setImageUrl(imageUrl);
        return hotelRepository.save(hotel);
    }

    private void assertAdminRole(User admin) {
        if (admin == null || (admin.getRole() != Role.ADMIN && admin.getRole() != Role.SUPER_ADMIN)) {
            throw new ForbiddenException("Admin access required");
        }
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
