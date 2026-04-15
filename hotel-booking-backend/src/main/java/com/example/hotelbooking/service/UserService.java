package com.example.hotelbooking.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.hotelbooking.dto.user.UpdateProfileRequest;
import com.example.hotelbooking.dto.user.UserProfileResponse;
import com.example.hotelbooking.entity.AdminApprovalStatus;
import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.exception.UserNotFoundException;
import com.example.hotelbooking.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getCurrentUserProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        return toUserProfile(user);
    }

    @Transactional
    public UserProfileResponse updateCurrentUserProfile(String email, UpdateProfileRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        user.setName(request.name());
        user.setPhone(request.phone());

        User saved = userRepository.save(user);
        return toUserProfile(saved);
    }

    private UserProfileResponse toUserProfile(User user) {
        return new UserProfileResponse(
                user.getName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole(),
                user.getAdminApprovalStatus() == null ? AdminApprovalStatus.APPROVED : user.getAdminApprovalStatus());
    }
}
