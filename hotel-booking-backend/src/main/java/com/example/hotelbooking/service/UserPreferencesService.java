package com.example.hotelbooking.service;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.hotelbooking.dto.user.UserPreferencesRequest;
import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.entity.UserPreferences;
import com.example.hotelbooking.exception.UserNotFoundException;
import com.example.hotelbooking.repository.UserPreferencesRepository;
import com.example.hotelbooking.repository.UserRepository;

@Service
public class UserPreferencesService {

    private final UserPreferencesRepository userPreferencesRepository;
    private final UserRepository userRepository;

    public UserPreferencesService(UserPreferencesRepository userPreferencesRepository, UserRepository userRepository) {
        this.userPreferencesRepository = userPreferencesRepository;
        this.userRepository = userRepository;
    }

    /**
     * Get the preferences for a user.
     *
     * @param userId The ID of the user.
     * @return The user's preferences, or null if not found.
     */
    @Transactional(readOnly = true)
    public UserPreferences getUserPreferences(@NonNull Long userId) {
        return userPreferencesRepository.findByUserId(userId).orElse(null);
    }

    /**
     * Save or update the preferences for a user.
     *
     * @param userId The ID of the user.
     * @param request The DTO with the preferences to save.
     * @return The saved preferences entity.
     */
    @Transactional
    public UserPreferences saveUserPreferences(@NonNull Long userId, UserPreferencesRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));

        UserPreferences preferences = userPreferencesRepository.findByUserId(userId)
                .orElse(new UserPreferences());

        preferences.setUser(user);
        preferences.setPreferredCity(request.getPreferredCity());
        preferences.setMinBudget(request.getMinBudget());
        preferences.setMaxBudget(request.getMaxBudget());
        preferences.setPreferredRoomType(request.getPreferredRoomType());
        preferences.setAccessibilityNeeds(request.getAccessibilityNeeds());

        return userPreferencesRepository.save(preferences);
    }
}
