package com.example.hotelbooking.controller;

import com.example.hotelbooking.dto.hotel.CategorySectionDto;
import com.example.hotelbooking.dto.hotel.HotelDetailsDto;
import com.example.hotelbooking.dto.hotel.HotelSearchResultDto;
import com.example.hotelbooking.dto.hotel.RoomSummaryDto;
import com.example.hotelbooking.entity.Hotel;
import com.example.hotelbooking.entity.HotelCategory;
import com.example.hotelbooking.entity.Room;
import com.example.hotelbooking.entity.RoomType;
import com.example.hotelbooking.service.HotelService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.Locale;

@RestController
@RequestMapping("/api/hotels")
public class HotelController {

    private final HotelService hotelService;

    public HotelController(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    private static final List<HotelCategory> LANDING_CATEGORIES = Arrays.asList(
            HotelCategory.POPULAR,
            HotelCategory.EXPLORE_INDIA,
            HotelCategory.CULINARY_JOURNEYS,
            HotelCategory.HISTORICAL_EXPLORATION,
            HotelCategory.NATURE_RETREATS,
            HotelCategory.ROMANTIC_GETAWAYS,
            HotelCategory.CULTURAL_IMMERSIONS
    );

    private static final Map<HotelCategory, String> CATEGORY_DESCRIPTIONS = Map.of(
            HotelCategory.POPULAR, "Don't miss these fan favorites.",
            HotelCategory.EXPLORE_INDIA, "Discover the vibrant heart of India.",
            HotelCategory.CULINARY_JOURNEYS, "Taste the world, one dish at a time.",
            HotelCategory.HISTORICAL_EXPLORATION, "Step back in time and explore the past.",
            HotelCategory.NATURE_RETREATS, "Find your peace in the great outdoors.",
            HotelCategory.ROMANTIC_GETAWAYS, "Create unforgettable memories with your loved one.",
            HotelCategory.CULTURAL_IMMERSIONS, "Immerse yourself in new traditions and customs."
    );

    @GetMapping("/search")
    public List<HotelSearchResultDto> searchHotels(
            @RequestParam String city,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut,
            @RequestParam(required = false) Integer guests,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) RoomType roomType) {

        List<Hotel> hotels = hotelService.searchHotels(city, checkIn, checkOut, guests, minPrice, maxPrice, roomType);

        List<HotelSearchResultDto> results = hotels.stream()
                .map(this::convertToSearchResultDto)
                .collect(Collectors.toList());

        return results;
    }

    /**
     * List all hotels (used when the user clicks the Hotels navbar link).
     */
    @GetMapping
    public List<HotelSearchResultDto> getAllHotels() {
        List<Hotel> hotels = hotelService.listHotels();
        List<HotelSearchResultDto> results = hotels.stream()
                .map(this::convertToSearchResultDto)
                .collect(Collectors.toList());

        return results;
    }

    @GetMapping("/{hotelId}")
    public HotelDetailsDto getHotelDetails(@PathVariable long hotelId) {
        return hotelService.getHotelDetails(hotelId);
    }

    @GetMapping("/by-category")
    public List<HotelSearchResultDto> getHotelsByCategory(
            @RequestParam("category") String category,
            @RequestParam(value = "city", required = false) String city) {
        HotelCategory hotelCategory = HotelCategory.valueOf(category.toUpperCase(Locale.ROOT));
        List<Hotel> hotels = (city != null && !city.isBlank())
                ? hotelService.getHotelsByCategoryAndCity(hotelCategory, city)
                : hotelService.getHotelsByCategory(hotelCategory);
        List<HotelSearchResultDto> results = hotels.stream()
                .map(this::convertToSearchResultDto)
                .collect(Collectors.toList());
        return results;
    }

    @GetMapping("/landing-categories")
    public List<CategorySectionDto> getLandingCategories() {
        Map<HotelCategory, List<Hotel>> sections = hotelService.getLandingCategorySections(LANDING_CATEGORIES, 6);

        return LANDING_CATEGORIES.stream()
                .map(category -> {
                    List<Hotel> hotels = sections.getOrDefault(category, List.of());
                    List<HotelSearchResultDto> hotelDtos = hotels.stream()
                            .map(this::convertToSearchResultDto)
                            .collect(Collectors.toList());
                     String categoryKey = category.name();
                     String label = formatCategoryLabel(category);
                     String description = CATEGORY_DESCRIPTIONS.get(category);
                     return new CategorySectionDto(categoryKey, label, description, hotelDtos);
                 })
                 .collect(Collectors.toList());
    }

    private String formatCategoryLabel(HotelCategory category) {
        return Arrays.stream(category.name().split("_"))
                .filter(word -> !word.isBlank())
                .map(word -> word.substring(0, 1).toUpperCase() + word.substring(1).toLowerCase())
                .collect(Collectors.joining(" "));
    }

    private HotelSearchResultDto convertToSearchResultDto(Hotel hotel) {
        List<RoomSummaryDto> roomSummaries = hotel.getRooms().stream()
                .filter(Room::isActive)
                .map(room -> new RoomSummaryDto(room.getId(), room.getRoomType(), room.getCapacity(), room.getPricePerNight()))
                .collect(Collectors.toList());

        List<String> categoryNames = hotel.getCategories().stream()
                .map(HotelCategory::name)
                .collect(Collectors.toList());

        return new HotelSearchResultDto(
                hotel.getId(),
                hotel.getName(),
                hotel.getCity(),
                hotel.getAddress(),
                hotel.getRating(),
                hotel.getImageUrl(),
                roomSummaries,
                categoryNames);
    }
}
