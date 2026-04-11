package com.example.hotelbooking.dto.auth;

// Kept for backwards compatibility but no longer used by the current UI.
// The password reset flow now uses ForgotPasswordRequest directly.
public record ResetPasswordRequest(
        String token,
        String newPassword) {
}
