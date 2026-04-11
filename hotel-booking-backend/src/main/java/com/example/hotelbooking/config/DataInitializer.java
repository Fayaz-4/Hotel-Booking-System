package com.example.hotelbooking.config;

import com.example.hotelbooking.entity.Destination;
import com.example.hotelbooking.entity.DestinationCategory;
import com.example.hotelbooking.entity.AboutUsContent;
import com.example.hotelbooking.entity.Hotel;
import com.example.hotelbooking.entity.HotelCategory;
import com.example.hotelbooking.entity.Room;
import com.example.hotelbooking.entity.RoomType;
import com.example.hotelbooking.repository.AboutUsContentRepository;
import com.example.hotelbooking.repository.DestinationRepository;
import com.example.hotelbooking.repository.HotelRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    private final DestinationRepository destinationRepository;
    private final HotelRepository hotelRepository;
    private final AboutUsContentRepository aboutUsContentRepository;
    private final boolean seedHotelsEnabled;

    public DataInitializer(
            DestinationRepository destinationRepository,
            HotelRepository hotelRepository,
            AboutUsContentRepository aboutUsContentRepository,
            @Value("${app.seed.hotels:false}") boolean seedHotelsEnabled) {
        this.destinationRepository = destinationRepository;
        this.hotelRepository = hotelRepository;
        this.aboutUsContentRepository = aboutUsContentRepository;
        this.seedHotelsEnabled = seedHotelsEnabled;
    }

    @Override
    public void run(String... args) throws Exception {
        seedAboutUs();
        seedDestinations();
        if (seedHotelsEnabled) {
            seedHotels();
        }
    }

    private void seedAboutUs() {
        if (aboutUsContentRepository.count() > 0) {
            return;
        }

        AboutUsContent content = new AboutUsContent();
        content.setHeadline("About StayVibe");
        content.setBody(
                "StayVibe is a modern hotel booking experience designed for comfort, clarity, and trust.\n\n"
                        + "We help you discover the right stay faster with a clean search flow and transparent pricing.\n\n"
                        + "Our goal is simple: make booking feel effortless, and make every stay feel memorable."
        );
        aboutUsContentRepository.save(content);
    }

    private void seedDestinations() {
        List<DestinationSeed> seeds = List.of(
                new DestinationSeed("Hampi", "Hampi", "Karnataka", "IN",
                        "https://images.unsplash.com/photo-1566073771259-6a8506099945?auto=format&fit=crop&w=1200&q=80",
                        "Ancient village in the south Indian state of Karnataka.", DestinationCategory.POPULAR, 1),
                new DestinationSeed("Bangalore", "Bangalore", "Karnataka", "IN",
                        "https://images.unsplash.com/photo-1522798514-97ceb8c4f1c8?auto=format&fit=crop&w=1200&q=80",
                        "The capital of India's southern Karnataka state.", DestinationCategory.POPULAR, 2),
                new DestinationSeed("Goa", "Goa", "Goa", "IN",
                        "https://images.unsplash.com/photo-1505693416388-ac5ce068fe85?auto=format&fit=crop&w=1200&q=80",
                        "Sun-kissed beaches and coastal charm.", DestinationCategory.POPULAR, 3),
                new DestinationSeed("Jaipur", "Jaipur", "Rajasthan", "IN",
                        "https://images.unsplash.com/photo-1582719508428-6cd4627b9a64?auto=format&fit=crop&w=1200&q=80",
                        "Fortresses, palaces, and pink city vibes.", DestinationCategory.EXPLORE_INDIA, 1),
                new DestinationSeed("Udaipur", "Udaipur", "Rajasthan", "IN",
                        "https://images.unsplash.com/photo-1571003123894-d875a4d4713c?auto=format&fit=crop&w=1200&q=80",
                        "Lakeside stays and royal heritage.", DestinationCategory.EXPLORE_INDIA, 2),
                new DestinationSeed("Kochi", "Kochi", "Kerala", "IN",
                        "https://images.unsplash.com/photo-1549294413-26f195200c16?auto=format&fit=crop&w=1200&q=80",
                        "Backwaters, spice markets, and history.", DestinationCategory.EXPLORE_INDIA, 3),
                new DestinationSeed("Coorg", "Coorg", "Karnataka", "IN",
                        "https://images.unsplash.com/photo-1596394516093-501ba68a0ba6?auto=format&fit=crop&w=1200&q=80",
                        "Coffee estates and misty hills.", DestinationCategory.NATURE_RETREATS, 1),
                new DestinationSeed("Munnar", "Munnar", "Kerala", "IN",
                        "https://images.unsplash.com/photo-1596386461350-326ccb3b0e8a?auto=format&fit=crop&w=1200&q=80",
                        "Tea gardens and cool breezes.", DestinationCategory.NATURE_RETREATS, 2),
                new DestinationSeed("Ooty", "Ooty", "Tamil Nadu", "IN",
                        "https://images.unsplash.com/photo-1522798514-97ceb8c4f1c8?auto=format&fit=crop&w=1200&q=80",
                        "Lakes, gardens, and hilltop views.", DestinationCategory.NATURE_RETREATS, 3),
                new DestinationSeed("Agra", "Agra", "Uttar Pradesh", "IN",
                        "https://images.unsplash.com/photo-1505693416388-ac5ce068fe85?auto=format&fit=crop&w=1200&q=80",
                        "Iconic sunsets and marble monuments.", DestinationCategory.ROMANTIC_GETAWAYS, 1),
                new DestinationSeed("Pondicherry", "Pondicherry", "Puducherry", "IN",
                        "https://images.unsplash.com/photo-1582719508428-6cd4627b9a64?auto=format&fit=crop&w=1200&q=80",
                        "French lanes and seaside cafes.", DestinationCategory.ROMANTIC_GETAWAYS, 2)
        );

        for (DestinationSeed seed : seeds) {
            if (destinationRepository.existsByCitySearchNameIgnoreCase(seed.citySearchName)) {
                continue;
            }
            Destination destination = new Destination();
            destination.setDisplayName(seed.displayName);
            destination.setCitySearchName(seed.citySearchName);
            destination.setState(seed.state);
            destination.setCountryCode(seed.countryCode);
            destination.setImageUrl(seed.imageUrl);
            destination.setShortDescription(seed.shortDescription);
            destination.setCategory(seed.category);
            destination.setActive(true);
            destination.setSortOrder(seed.sortOrder);
            destinationRepository.save(destination);
        }
    }

    private void seedHotels() {
        seedCityHotels("Hampi", List.of(
                new HotelSeed("Hampi Heritage Hotel", "Hampi", "Hampi Bazaar Road, Hampi",
                        "A serene heritage stay near the ancient ruins.",
                        bd(4.6), bd(4200), "https://images.unsplash.com/photo-1566073771259-6a8506099945?auto=format&fit=crop&w=1200&q=80",
                        Set.of(HotelCategory.POPULAR, HotelCategory.HISTORICAL_EXPLORATION)),
                new HotelSeed("Stone Temple Retreat", "Hampi", "Riverside Road, Hampi",
                        "Peaceful retreats with temple views and local cuisine.",
                        bd(4.4), bd(3600), "https://images.unsplash.com/photo-1596386461350-326ccb3b0e8a?auto=format&fit=crop&w=1200&q=80",
                        Set.of(HotelCategory.POPULAR, HotelCategory.CULTURAL_IMMERSIONS))
        ));

        seedCityHotels("Bangalore", List.of(
                new HotelSeed("Bangalore Skyline Hotel", "Bangalore", "MG Road, Bangalore",
                        "Modern high-rise stay close to city nightlife.",
                        bd(4.7), bd(5800), "https://images.unsplash.com/photo-1522798514-97ceb8c4f1c8?auto=format&fit=crop&w=1200&q=80",
                        Set.of(HotelCategory.POPULAR, HotelCategory.CULINARY_JOURNEYS)),
                new HotelSeed("Garden City Suites", "Bangalore", "Indiranagar, Bangalore",
                        "Boutique suites tucked away in leafy lanes.",
                        bd(4.5), bd(5200), "https://images.unsplash.com/photo-1571003123894-d875a4d4713c?auto=format&fit=crop&w=1200&q=80",
                        Set.of(HotelCategory.POPULAR))
        ));

        seedCityHotels("Goa", List.of(
                new HotelSeed("Goa Beachfront Resort", "Goa", "Candolim Beach, Goa",
                        "Beachfront views with sunset dining.",
                        bd(4.8), bd(7600), "https://images.unsplash.com/photo-1505693416388-ac5ce068fe85?auto=format&fit=crop&w=1200&q=80",
                        Set.of(HotelCategory.POPULAR, HotelCategory.ROMANTIC_GETAWAYS)),
                new HotelSeed("Palm Cove Villas", "Goa", "Baga, Goa",
                        "Private villas with poolside lounging.",
                        bd(4.5), bd(6900), "https://images.unsplash.com/photo-1582719508428-6cd4627b9a64?auto=format&fit=crop&w=1200&q=80",
                        Set.of(HotelCategory.POPULAR))
        ));

        seedCityHotels("Jaipur", List.of(
                new HotelSeed("Jaipur Palace Inn", "Jaipur", "Hawa Mahal Road, Jaipur",
                        "Palace-inspired interiors with city views.",
                        bd(4.6), bd(5400), "https://images.unsplash.com/photo-1549294413-26f195200c16?auto=format&fit=crop&w=1200&q=80",
                        Set.of(HotelCategory.ROMANTIC_GETAWAYS, HotelCategory.HISTORICAL_EXPLORATION)),
                new HotelSeed("Pink City Retreat", "Jaipur", "MI Road, Jaipur",
                        "Warm hospitality in the heart of the pink city.",
                        bd(4.4), bd(4800), "https://images.unsplash.com/photo-1596394516093-501ba68a0ba6?auto=format&fit=crop&w=1200&q=80",
                        Set.of(HotelCategory.CULTURAL_IMMERSIONS))
        ));

        seedCityHotels("Udaipur", List.of(
                new HotelSeed("Lake View Palace Hotel", "Udaipur", "Lake Pichola, Udaipur",
                        "Lakeside palace views with rooftop dining.",
                        bd(4.7), bd(6500), "https://images.unsplash.com/photo-1566073771259-6a8506099945?auto=format&fit=crop&w=1200&q=80",
                        Set.of(HotelCategory.ROMANTIC_GETAWAYS, HotelCategory.EXPLORE_INDIA)),
                new HotelSeed("Heritage Courtyard Stay", "Udaipur", "Old City, Udaipur",
                        "Courtyard charm with heritage-inspired rooms.",
                        bd(4.5), bd(5900), "https://images.unsplash.com/photo-1522798514-97ceb8c4f1c8?auto=format&fit=crop&w=1200&q=80",
                        Set.of(HotelCategory.EXPLORE_INDIA))
        ));

        seedCityHotels("Kochi", List.of(
                new HotelSeed("Kochi Harbor House", "Kochi", "Fort Kochi, Kochi",
                        "Harbor-side stay with colonial flair.",
                        bd(4.6), bd(4300), "https://images.unsplash.com/photo-1505693416388-ac5ce068fe85?auto=format&fit=crop&w=1200&q=80",
                        Set.of(HotelCategory.EXPLORE_INDIA, HotelCategory.CULTURAL_IMMERSIONS)),
                new HotelSeed("Spice Route Suites", "Kochi", "Mattancherry, Kochi",
                        "Spice market walks and cozy suites.",
                        bd(4.3), bd(3900), "https://images.unsplash.com/photo-1571003123894-d875a4d4713c?auto=format&fit=crop&w=1200&q=80",
                        Set.of(HotelCategory.EXPLORE_INDIA))
        ));

        seedCityHotels("Coorg", List.of(
                new HotelSeed("Coorg Coffee Estate", "Coorg", "Madikeri, Coorg",
                        "Estate stay surrounded by coffee plantations.",
                        bd(4.7), bd(5100), "https://images.unsplash.com/photo-1596394516093-501ba68a0ba6?auto=format&fit=crop&w=1200&q=80",
                        Set.of(HotelCategory.NATURE_RETREATS)),
                new HotelSeed("Misty Hills Lodge", "Coorg", "Somwarpet, Coorg",
                        "Mountain lodge with valley views.",
                        bd(4.4), bd(4700), "https://images.unsplash.com/photo-1549294413-26f195200c16?auto=format&fit=crop&w=1200&q=80",
                        Set.of(HotelCategory.NATURE_RETREATS))
        ));

        seedCityHotels("Munnar", List.of(
                new HotelSeed("Munnar Tea Valley Resort", "Munnar", "Tea Gardens, Munnar",
                        "Resort surrounded by rolling tea estates.",
                        bd(4.6), bd(4800), "https://images.unsplash.com/photo-1596386461350-326ccb3b0e8a?auto=format&fit=crop&w=1200&q=80",
                        Set.of(HotelCategory.NATURE_RETREATS)),
                new HotelSeed("Cloudline Cottages", "Munnar", "Top Station, Munnar",
                        "Cozy cottages with foggy sunrise views.",
                        bd(4.5), bd(4500), "https://images.unsplash.com/photo-1566073771259-6a8506099945?auto=format&fit=crop&w=1200&q=80",
                        Set.of(HotelCategory.NATURE_RETREATS))
        ));

        seedCityHotels("Ooty", List.of(
                new HotelSeed("Ooty Lakeview Hotel", "Ooty", "Lake Road, Ooty",
                        "Lakefront hotel with garden walks.",
                        bd(4.4), bd(4200), "https://images.unsplash.com/photo-1522798514-97ceb8c4f1c8?auto=format&fit=crop&w=1200&q=80",
                        Set.of(HotelCategory.NATURE_RETREATS)),
                new HotelSeed("Nilgiri Breeze Stay", "Ooty", "Botanical Gardens, Ooty",
                        "Hill stay close to the gardens.",
                        bd(4.2), bd(3900), "https://images.unsplash.com/photo-1505693416388-ac5ce068fe85?auto=format&fit=crop&w=1200&q=80",
                        Set.of(HotelCategory.NATURE_RETREATS))
        ));

        seedCityHotels("Agra", List.of(
                new HotelSeed("Agra Marble View", "Agra", "Taj East Gate, Agra",
                        "Views of the Taj from select suites.",
                        bd(4.6), bd(5200), "https://images.unsplash.com/photo-1582719508428-6cd4627b9a64?auto=format&fit=crop&w=1200&q=80",
                        Set.of(HotelCategory.ROMANTIC_GETAWAYS, HotelCategory.HISTORICAL_EXPLORATION)),
                new HotelSeed("Yamuna Riverside Inn", "Agra", "Fatehabad Road, Agra",
                        "Riverside retreat with calm evenings.",
                        bd(4.3), bd(4700), "https://images.unsplash.com/photo-1571003123894-d875a4d4713c?auto=format&fit=crop&w=1200&q=80",
                        Set.of(HotelCategory.ROMANTIC_GETAWAYS))
        ));

        seedCityHotels("Pondicherry", List.of(
                new HotelSeed("Pondicherry Bay House", "Pondicherry", "White Town, Pondicherry",
                        "Sea breeze and French quarter charm.",
                        bd(4.5), bd(5600), "https://images.unsplash.com/photo-1549294413-26f195200c16?auto=format&fit=crop&w=1200&q=80",
                        Set.of(HotelCategory.ROMANTIC_GETAWAYS, HotelCategory.CULTURAL_IMMERSIONS)),
                new HotelSeed("French Quarter Retreat", "Pondicherry", "Promenade, Pondicherry",
                        "Boutique retreat near the promenade.",
                        bd(4.4), bd(5200), "https://images.unsplash.com/photo-1596394516093-501ba68a0ba6?auto=format&fit=crop&w=1200&q=80",
                        Set.of(HotelCategory.ROMANTIC_GETAWAYS))
        ));
    }

    private void seedCityHotels(String city, List<HotelSeed> seeds) {
        for (int i = 0; i < seeds.size(); i++) {
            HotelSeed seed = seeds.get(i);
            if (hotelRepository.findByNameIgnoreCaseAndCityIgnoreCase(seed.name, seed.city).isPresent()) {
                continue;
            }
            Hotel hotel = new Hotel();
            hotel.setName(seed.name);
            hotel.setCity(seed.city);
            hotel.setAddress(seed.address);
            hotel.setDescription(seed.description);
            hotel.setRating(seed.rating);
            hotel.setBasePrice(seed.basePrice);
            hotel.setImageUrl(seed.imageUrl);
            hotel.getCategories().addAll(seed.categories);
            hotel.getRooms().add(createRoom(hotel, "D" + (i + 1), RoomType.DOUBLE, 2, seed.basePrice));
            hotelRepository.save(hotel);
        }
    }

    private Room createRoom(Hotel hotel, String roomNumber, RoomType roomType, int capacity, BigDecimal price) {
        Room room = new Room();
        room.setHotel(hotel);
        room.setRoomNumber(roomNumber);
        room.setRoomType(roomType);
        room.setCapacity(capacity);
        room.setPricePerNight(price);
        room.setAmenities("WiFi, AC, Breakfast");
        return room;
    }

    private BigDecimal bd(double value) {
        return BigDecimal.valueOf(value);
    }

    private static class DestinationSeed {
        private final String displayName;
        private final String citySearchName;
        private final String state;
        private final String countryCode;
        private final String imageUrl;
        private final String shortDescription;
        private final DestinationCategory category;
        private final int sortOrder;

        private DestinationSeed(String displayName, String citySearchName, String state, String countryCode,
                                String imageUrl, String shortDescription, DestinationCategory category, int sortOrder) {
            this.displayName = displayName;
            this.citySearchName = citySearchName;
            this.state = state;
            this.countryCode = countryCode;
            this.imageUrl = imageUrl;
            this.shortDescription = shortDescription;
            this.category = category;
            this.sortOrder = sortOrder;
        }
    }

    private static class HotelSeed {
        private final String name;
        private final String city;
        private final String address;
        private final String description;
        private final BigDecimal rating;
        private final BigDecimal basePrice;
        private final String imageUrl;
        private final Set<HotelCategory> categories;

        private HotelSeed(String name, String city, String address, String description, BigDecimal rating,
                          BigDecimal basePrice, String imageUrl, Set<HotelCategory> categories) {
            this.name = name;
            this.city = city;
            this.address = address;
            this.description = description;
            this.rating = rating;
            this.basePrice = basePrice;
            this.imageUrl = imageUrl;
            this.categories = categories;
        }
    }
}
