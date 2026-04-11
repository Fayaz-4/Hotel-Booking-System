package com.example.hotelbooking.service;

import com.example.hotelbooking.dto.hotel.HotelDetailsDto;
import com.example.hotelbooking.dto.hotel.RoomDetailDto;
import com.example.hotelbooking.entity.BookingStatus;
import com.example.hotelbooking.entity.Hotel;
import com.example.hotelbooking.entity.HotelCategory;
import com.example.hotelbooking.entity.Room;
import com.example.hotelbooking.entity.RoomImage;
import com.example.hotelbooking.entity.RoomType;
import com.example.hotelbooking.exception.HotelNotFoundException;
import com.example.hotelbooking.repository.BookingRepository;
import com.example.hotelbooking.repository.HotelRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class HotelService {

    private static final List<BookingStatus> AVAILABILITY_BLOCKING_STATUSES = List.of(
            BookingStatus.PENDING,
            BookingStatus.CONFIRMED,
            BookingStatus.CHECKED_IN);

    private final HotelRepository hotelRepository;
    private final BookingRepository bookingRepository;

    public HotelService(HotelRepository hotelRepository, BookingRepository bookingRepository) {
        this.hotelRepository = hotelRepository;
        this.bookingRepository = bookingRepository;
    }

    /**
     * Search for hotels based on various criteria.
     * Availability is applied only when both dates are provided and checkOut is after checkIn.
     * If dates are missing or invalid, availability filtering is skipped for backward compatibility.
     *
     * @param city      The city to search for hotels in.
     * @param checkIn   The check-in date (optional).
     * @param checkOut  The check-out date (optional).
     * @param guests    The number of guests required.
     * @param minPrice  The minimum price per night.
     * @param maxPrice  The maximum price per night.
     * @param roomType  The desired room type.
     * @return A list of hotels with rooms matching the criteria.
     */
    @Transactional(readOnly = true)
    public List<Hotel> searchHotels(
            String city,
            LocalDate checkIn,
            LocalDate checkOut,
            Integer guests,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            RoomType roomType) {

        List<Hotel> hotels = hotelRepository.findByCityIgnoreCaseAndIsActiveTrue(city);
        // Backward-compatible behavior: apply availability only when dates are complete + valid.
        boolean applyAvailabilityFilter = shouldApplyAvailabilityFilter(checkIn, checkOut);

        return hotels.stream()
                .map(hotel -> {
                    List<Room> matchingRooms = hotel.getRooms().stream()
                            .filter(Room::isActive)
                            .filter(room -> guests == null || room.getCapacity() >= guests)
                            .filter(room -> minPrice == null || room.getPricePerNight().compareTo(minPrice) >= 0)
                            .filter(room -> maxPrice == null || room.getPricePerNight().compareTo(maxPrice) <= 0)
                            .filter(room -> roomType == null || room.getRoomType() == roomType)
                            .filter(room -> !applyAvailabilityFilter || isRoomAvailableForStay(room.getId(), checkIn, checkOut))
                            .collect(Collectors.toList());

                    if (matchingRooms.isEmpty()) {
                        return null;
                    }
                     // Create a new Hotel instance to avoid modifying the original from the cache
                     Hotel filteredHotel = new Hotel();
                     // Copy properties from original hotel
                     filteredHotel.setId(hotel.getId());
                     filteredHotel.setName(hotel.getName());
                     filteredHotel.setCity(hotel.getCity());
                     filteredHotel.setAddress(hotel.getAddress());
                     filteredHotel.setDescription(hotel.getDescription());
                     filteredHotel.setRating(hotel.getRating());
                     filteredHotel.setImageUrl(hotel.getImageUrl());
                     filteredHotel.setCategories(new HashSet<>(hotel.getCategories()));
                     filteredHotel.setRooms(matchingRooms);
                     return filteredHotel;
                 })
                  .filter(java.util.Objects::nonNull)
                  .collect(Collectors.toList());
    }

    private boolean shouldApplyAvailabilityFilter(LocalDate checkIn, LocalDate checkOut) {
        return checkIn != null && checkOut != null && checkOut.isAfter(checkIn);
    }

    private boolean isRoomAvailableForStay(Long roomId, LocalDate checkIn, LocalDate checkOut) {
        return bookingRepository.findConflictingBookings(roomId, checkIn, checkOut, AVAILABILITY_BLOCKING_STATUSES).isEmpty();
    }

    /**
     * List all active hotels (used for the Hotels page when no city filter is provided).
     * Rooms are filtered to active rooms only; hotels with no active rooms are excluded.
     */
    @Transactional(readOnly = true)
    public List<Hotel> listHotels() {
        return hotelRepository.findAll().stream()
                .map(this::toListingHotel)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * Get the details of a hotel by its ID.
     *
     * @param hotelId The ID of the hotel.
     * @return The hotel details.
     */
    @Transactional(readOnly = true)
    public HotelDetailsDto getHotelDetails(long hotelId) {
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new HotelNotFoundException("Hotel not found with id: " + hotelId));

        if (!hotel.isActive() || hotel.isDeleted()) {
            throw new HotelNotFoundException("Hotel not found with id: " + hotelId);
        }

        List<RoomDetailDto> roomDtos = hotel.getRooms().stream()
                .filter(Room::isActive)
                .map(this::convertToRoomDetailDto)
                .collect(Collectors.toList());

        List<String> categoryNames = hotel.getCategories().stream().map(HotelCategory::name).collect(Collectors.toList());

        return new HotelDetailsDto(
                hotel.getId(),
                hotel.getName(),
                hotel.getCity(),
                hotel.getAddress(),
                hotel.getImageUrl(),
                hotel.getDescription(),
                hotel.getRating(),
                categoryNames,
                roomDtos);
    }

    @Transactional(readOnly = true)
    public List<Hotel> getHotelsByCategory(HotelCategory category) {
        return hotelRepository.findDistinctByCategoriesContaining(category).stream()
                .map(this::toListingHotel)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<Hotel> getHotelsByCategoryAndCity(HotelCategory category, String city) {
        if (city == null || city.isBlank()) {
            return getHotelsByCategory(category);
        }
        return hotelRepository.findByCityIgnoreCaseAndCategoriesContaining(city.trim(), category).stream()
                .map(this::toListingHotel)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Map<HotelCategory, List<Hotel>> getLandingCategorySections(List<HotelCategory> categories, int limitPerCategory) {
        Map<HotelCategory, List<Hotel>> sections = new HashMap<>();
        for (HotelCategory category : categories) {
            List<Hotel> hotels = getHotelsByCategory(category).stream()
                    .limit(limitPerCategory)
                    .collect(Collectors.toList());
            sections.put(category, hotels);
        }
        return sections;
    }

    private Hotel toListingHotel(Hotel hotel) {
        if (hotel == null || !hotel.isActive() || hotel.isDeleted()) {
            return null;
        }

        List<Room> activeRooms = hotel.getRooms().stream()
                .filter(Room::isActive)
                .collect(Collectors.toList());

        if (activeRooms.isEmpty()) {
            return null;
        }

        Hotel filteredHotel = new Hotel();
        filteredHotel.setId(hotel.getId());
        filteredHotel.setName(hotel.getName());
        filteredHotel.setCity(hotel.getCity());
        filteredHotel.setAddress(hotel.getAddress());
        filteredHotel.setDescription(hotel.getDescription());
        filteredHotel.setRating(hotel.getRating());
        filteredHotel.setImageUrl(hotel.getImageUrl());
        filteredHotel.setCategories(new HashSet<>(hotel.getCategories()));
        filteredHotel.setRooms(activeRooms);
        return filteredHotel;
    }

    private RoomDetailDto convertToRoomDetailDto(Room room) {
        List<String> imageUrls = room.getImages().stream()
                .map(RoomImage::getUrl)
                .collect(Collectors.toList());

        return new RoomDetailDto(
                room.getId(),
                room.getRoomType(),
                room.getCapacity(),
                room.getPricePerNight(),
                room.getAmenities(),
                imageUrls);
    }
}
