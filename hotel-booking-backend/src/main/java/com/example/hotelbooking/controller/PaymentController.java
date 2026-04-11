package com.example.hotelbooking.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.hotelbooking.dto.payment.CreateOrderRequest;
import com.example.hotelbooking.dto.payment.CreateOrderResponse;
import com.example.hotelbooking.dto.payment.PaymentStatusResponse;
import com.example.hotelbooking.dto.payment.VerifyPaymentRequest;
import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.exception.UserNotFoundException;
import com.example.hotelbooking.repository.UserRepository;
import com.example.hotelbooking.security.JwtService;
import com.example.hotelbooking.service.PaymentService;
import com.razorpay.RazorpayException;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final JwtService jwtService;
    private final UserRepository userRepository;

    public PaymentController(PaymentService paymentService, JwtService jwtService, UserRepository userRepository) {
        this.paymentService = paymentService;
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    // Create Razorpay order
    @PostMapping("/create-order")
    public ResponseEntity<CreateOrderResponse> createOrder(
            @RequestBody CreateOrderRequest request,
            HttpServletRequest httpRequest) throws RazorpayException {

        User currentUser = getCurrentUser(httpRequest);

        CreateOrderResponse response =
                paymentService.createOrder(request.getBookingId(), currentUser.getId());

        return ResponseEntity.ok(response);
    }

    // Verify payment after successful Razorpay payment
    @PostMapping("/verify")
    public ResponseEntity<PaymentStatusResponse> verifyPayment(
            @RequestBody VerifyPaymentRequest request,
            HttpServletRequest httpRequest) throws RazorpayException {

        User currentUser = getCurrentUser(httpRequest);

        PaymentStatusResponse response =
                paymentService.verifyPayment(request, currentUser.getId());

        return ResponseEntity.ok(response);
    }

    // Extract logged-in user from JWT token
    private User getCurrentUser(HttpServletRequest request) {

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new UserNotFoundException("User not authenticated");
        }

        String jwt = authHeader.substring(7);
        String userEmail = jwtService.extractUsername(jwt);

        return userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
    }
}
