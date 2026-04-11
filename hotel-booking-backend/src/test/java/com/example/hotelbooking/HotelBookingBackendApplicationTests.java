package com.example.hotelbooking;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.example.hotelbooking.repository.HotelRepository;
import com.example.hotelbooking.repository.PasswordResetTokenRepository;
import com.example.hotelbooking.repository.RoomRepository;
import com.example.hotelbooking.repository.UserPreferencesRepository;
import com.example.hotelbooking.repository.UserRepository;
import com.example.hotelbooking.repository.BookingRepository;
import com.example.hotelbooking.repository.PaymentRepository;

@SpringBootTest
class HotelBookingBackendApplicationTests {

	@MockitoBean
	private UserRepository userRepository;

	@MockitoBean
	private PasswordResetTokenRepository passwordResetTokenRepository;

	@MockitoBean
	private HotelRepository hotelRepository;

	@MockitoBean
	private RoomRepository roomRepository;

	@MockitoBean
	private UserPreferencesRepository userPreferencesRepository;

	@MockitoBean
	private BookingRepository bookingRepository;

	@MockitoBean
	private PaymentRepository paymentRepository;

	@Test
	void contextLoads() {
	}

}
