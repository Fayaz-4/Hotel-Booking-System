package com.example.hotelbooking.controller;

import java.security.Principal;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.hotelbooking.dto.user.UpdateProfileRequest;
import com.example.hotelbooking.dto.user.UserProfileResponse;
import com.example.hotelbooking.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public UserProfileResponse getCurrentUser(Principal principal) {
        return userService.getCurrentUserProfile(principal.getName());
    }

    @PutMapping("/me")
    public UserProfileResponse updateCurrentUser(
            Principal principal,
            @Valid @RequestBody UpdateProfileRequest request) {
        return userService.updateCurrentUserProfile(principal.getName(), request);
    }
}
