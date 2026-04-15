package com.example.hotelbooking.security;

import java.util.List;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.entity.AdminApprovalStatus;
import com.example.hotelbooking.entity.Role;
import com.example.hotelbooking.repository.UserRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));

        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPasswordHash(),
                user.getRole() == Role.ADMIN
                        ? user.getAdminApprovalStatus() == AdminApprovalStatus.APPROVED
                        : true,
                true,
                true,
                user.getRole() == Role.ADMIN
                        ? user.getAdminApprovalStatus() == AdminApprovalStatus.APPROVED
                        : true,
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name())));
    }
}
