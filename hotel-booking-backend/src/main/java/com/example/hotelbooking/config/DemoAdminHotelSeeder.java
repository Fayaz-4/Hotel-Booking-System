package com.example.hotelbooking.config;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.math.RoundingMode;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.example.hotelbooking.entity.Hotel;
import com.example.hotelbooking.entity.HotelCategory;
import com.example.hotelbooking.entity.Role;
import com.example.hotelbooking.entity.Room;
import com.example.hotelbooking.entity.RoomImage;
import com.example.hotelbooking.entity.RoomType;
import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.repository.HotelRepository;
import com.example.hotelbooking.repository.UserRepository;

/**
 * Dev-only seed for quickly creating many admin-owned hotels.
 * Enable with: app.seed.demo-admin-hotels=true
 */
@Component
public class DemoAdminHotelSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final HotelRepository hotelRepository;
    private final PasswordEncoder passwordEncoder;
    private final boolean enabled;
    private final int count;
    private final String passwordPrefix;
    private final String outputDir;

    public DemoAdminHotelSeeder(
            UserRepository userRepository,
            HotelRepository hotelRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.seed.demo-admin-hotels:false}") boolean enabled,
            @Value("${app.seed.demo-admin-hotels.count:40}") int count,
            @Value("${app.seed.demo-admin-hotels.password-prefix:StayVibeAdmin@}") String passwordPrefix,
            @Value("${app.seed.demo-admin-hotels.output-dir:seed-output}") String outputDir) {
        this.userRepository = userRepository;
        this.hotelRepository = hotelRepository;
        this.passwordEncoder = passwordEncoder;
        this.enabled = enabled;
        this.count = Math.max(0, count);
        this.passwordPrefix = passwordPrefix == null ? "StayVibeAdmin@" : passwordPrefix;
        this.outputDir = outputDir == null || outputDir.isBlank() ? "seed-output" : outputDir.trim();
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (!enabled || count <= 0) {
            return;
        }

        List<String> outputLines = new ArrayList<>();
        outputLines.add("hotelName,city,adminEmail,adminPassword");

        List<String> cities = List.of(
                "Bangalore",
                "Chennai",
                "Hyderabad",
                "Mumbai",
                "Delhi",
                "Goa",
                "Kochi",
                "Jaipur"
        );

        List<HotelCategory> categories = new ArrayList<>(EnumSet.allOf(HotelCategory.class));
        if (categories.isEmpty()) {
            categories = List.of(HotelCategory.POPULAR);
        }

        int created = 0;
        for (int i = 1; i <= count; i++) {
            String index = String.format(Locale.ROOT, "%02d", i);
            String email = ("admin" + index + "@seedhotels.example.com").toLowerCase(Locale.ROOT);
            String password = passwordPrefix + index;
            String hotelName = "Seed Hotel " + index;
            String city = cities.get((i - 1) % cities.size());

            User admin = userRepository.findByEmail(email).orElse(null);
            if (admin == null) {
                admin = new User();
                admin.setName(hotelName + " Admin");
                admin.setEmail(email);
                admin.setPhone("0000000000");
                admin.setRole(Role.ADMIN);
                admin.setPasswordHash(passwordEncoder.encode(password));
                admin = userRepository.save(admin);
                created++;
            } else if (admin.getRole() != Role.ADMIN && admin.getRole() != Role.SUPER_ADMIN) {
                admin.setRole(Role.ADMIN);
                admin = userRepository.save(admin);
            }

            Hotel hotel = hotelRepository.findByAdmin_Id(admin.getId()).orElse(null);
            if (hotel == null) {
                Hotel existingByNameAndCity = hotelRepository
                        .findByNameIgnoreCaseAndCityIgnoreCase(hotelName, city)
                        .orElse(null);
                if (existingByNameAndCity != null) {
                    outputLines.add(csv(existingByNameAndCity.getName(), existingByNameAndCity.getCity(), email, password));
                    continue;
                }

                hotel = new Hotel();
                hotel.setName(hotelName);
                hotel.setCity(city);
                hotel.setAddress("Demo Address " + index);
                hotel.setDescription("Seeded demo hotel created on " + Instant.now() + ".");
                hotel.setRating(BigDecimal.valueOf(4.1 + ((i % 8) * 0.1)).setScale(1, RoundingMode.HALF_UP));
                hotel.setBasePrice(BigDecimal.valueOf(3000 + (i * 50L)));
                hotel.setAmenities("WiFi, AC, Breakfast, Parking");
                hotel.setActive(true);
                hotel.setAdmin(admin);
                admin.setHotel(hotel);

                int categoryOffset = (i - 1) % categories.size();
                Set<HotelCategory> hotelCategories = EnumSet.of(categories.get(categoryOffset));
                if (categories.size() > 1 && i % 3 == 0) {
                    hotelCategories.add(categories.get((categoryOffset + 1) % categories.size()));
                }
                hotel.getCategories().addAll(hotelCategories);
            } else {
                if (hotel.isDeleted()) {
                    outputLines.add(csv(hotel.getName(), hotel.getCity(), email, password));
                    continue;
                }
                if (hotel.getAdmin() == null) {
                    hotel.setAdmin(admin);
                }
                if (admin.getHotel() == null) {
                    admin.setHotel(hotel);
                }
            }

            List<String> imageUrls = buildRoomImageUrls(index);
            hotel.setImageUrl(imageUrls.get(0));
            ensureRoomWithImages(hotel, resolveRoomType(i), hotel.getBasePrice(), imageUrls);

            hotel = hotelRepository.save(hotel);
            userRepository.save(admin);

            outputLines.add(csv(hotel.getName(), hotel.getCity(), email, password));
        }

        Path dir = Paths.get(outputDir);
        Files.createDirectories(dir);
        Path outFile = dir.resolve("demo-admin-hotels.csv");
        Files.write(outFile, outputLines, StandardCharsets.UTF_8);

        System.out.println("[DemoAdminHotelSeeder] Created " + created + " hotels/admins. Credentials: " + outFile.toAbsolutePath());
    }

    private void ensureRoomWithImages(Hotel hotel, RoomType roomType, BigDecimal pricePerNight, List<String> imageUrls) {
        if (hotel.getRooms() == null) {
            hotel.setRooms(new ArrayList<>());
        }

        Room room;
        if (hotel.getRooms().isEmpty()) {
            room = new Room();
            room.setHotel(hotel);
            room.setRoomNumber("101");
            room.setRoomType(roomType);
            room.setCapacity(resolveCapacity(roomType));
            room.setPricePerNight(pricePerNight);
            room.setAmenities("WiFi, AC, TV, Mini Fridge");
            hotel.getRooms().add(room);
        } else {
            room = hotel.getRooms().get(0);
        }

        room.getImages().clear();
        for (int imgIndex = 0; imgIndex < imageUrls.size(); imgIndex++) {
            RoomImage image = new RoomImage();
            image.setRoom(room);
            image.setUrl(imageUrls.get(imgIndex));
            image.setPrimary(imgIndex == 0);
            room.getImages().add(image);
        }
    }

    private RoomType resolveRoomType(int i) {
        int mod = i % 4;
        return switch (mod) {
            case 0 -> RoomType.SUITE;
            case 1 -> RoomType.SINGLE;
            case 2 -> RoomType.DOUBLE;
            default -> RoomType.FAMILY;
        };
    }

    private int resolveCapacity(RoomType roomType) {
        if (roomType == null) return 2;
        return switch (roomType) {
            case SINGLE -> 1;
            case DOUBLE -> 2;
            case FAMILY -> 4;
            case SUITE -> 3;
        };
    }

    private List<String> buildRoomImageUrls(String index) {
        // Remote placeholder images; stable enough for dev and require no local storage.
        List<String> urls = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            urls.add("https://picsum.photos/seed/stayvibe-hotel-" + index + "-img-" + i + "/1200/800");
        }
        return urls;
    }

    private String csv(String hotelName, String city, String email, String password) {
        return escapeCsv(hotelName) + "," + escapeCsv(city) + "," + escapeCsv(email) + "," + escapeCsv(password);
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        String v = value.replace("\"", "\"\"");
        return "\"" + v + "\"";
    }
}
