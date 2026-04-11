package com.example.hotelbooking.util;

import com.example.hotelbooking.entity.Hotel;
import com.example.hotelbooking.entity.HotelCategory;
import com.example.hotelbooking.repository.HotelRepository;
import org.springframework.boot.CommandLineRunner;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Random;

public class DataInitializer implements CommandLineRunner {

    private final HotelRepository hotelRepository;

    public DataInitializer(HotelRepository hotelRepository) {
        this.hotelRepository = hotelRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        seedHotelCategories();
        seedNewHotels();
    }

    private void seedHotelCategories() {
        List<Hotel> hotels = hotelRepository.findAll();
        HotelCategory[] categories = HotelCategory.values();
        Random random = new Random();

        for (Hotel hotel : hotels) {
            if (hotel.getCategories().isEmpty()) {
                int numberOfCategories = 1 + random.nextInt(3); // 1 to 3 categories
                HashSet<HotelCategory> assignedCategories = new HashSet<>();
                for (int i = 0; i < numberOfCategories; i++) {
                    assignedCategories.add(categories[random.nextInt(categories.length)]);
                }
                hotel.setCategories(assignedCategories);
                hotelRepository.save(hotel);
            }
        }
    }

    private void seedNewHotels() {
        if (hotelRepository.findByCityIgnoreCaseAndIsActiveTrue("Ahmedabad").isEmpty()) {
            Hotel hotel = new Hotel();
            hotel.setName("The House of MG");
            hotel.setCity("Ahmedabad");
            hotel.setAddress("Lal Darwaja, Ahmedabad, Gujarat 380001");
            hotel.setDescription("A historic hotel offering a glimpse into Gujarati culture.");
            hotel.setRating(BigDecimal.valueOf(4.6));
            hotel.setBasePrice(BigDecimal.valueOf(6000));
            hotel.setImageUrl("https://example.com/house_of_mg.jpg");
            hotel.getCategories().add(HotelCategory.HISTORICAL_EXPLORATION);
            hotel.getCategories().add(HotelCategory.CULTURAL_IMMERSIONS);
            hotelRepository.save(hotel);
        }

        if (hotelRepository.findByCityIgnoreCaseAndIsActiveTrue("Jaipur").isEmpty()) {
            Hotel hotel = new Hotel();
            hotel.setName("Rambagh Palace");
            hotel.setCity("Jaipur");
            hotel.setAddress("Bhawani Singh Rd, Rambagh, Jaipur, Rajasthan 302005");
            hotel.setDescription("Live like royalty in this former Maharaja's palace.");
            hotel.setRating(BigDecimal.valueOf(4.8));
            hotel.setBasePrice(BigDecimal.valueOf(45000));
            hotel.setImageUrl("https://example.com/rambagh_palace.jpg");
            hotel.getCategories().add(HotelCategory.ROMANTIC_GETAWAYS);
            hotel.getCategories().add(HotelCategory.HISTORICAL_EXPLORATION);
            hotelRepository.save(hotel);
        }
    }
}
