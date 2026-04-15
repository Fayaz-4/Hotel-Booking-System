package com.example.hotelbooking.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.hotelbooking.dto.superadmin.PendingAdminDto;
import com.example.hotelbooking.entity.AdminApprovalStatus;
import com.example.hotelbooking.entity.Role;
import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.exception.UserNotFoundException;
import com.example.hotelbooking.repository.UserRepository;

@Service
public class AdminApprovalService {

    private final UserRepository userRepository;

    public AdminApprovalService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<PendingAdminDto> listPendingAdmins() {
        return userRepository.findByRoleAndAdminApprovalStatus(Role.ADMIN, AdminApprovalStatus.WAITING)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public PendingAdminDto approveAdmin(Long adminId) {
        User admin = getAdmin(adminId);
        admin.setAdminApprovalStatus(AdminApprovalStatus.APPROVED);
        return toDto(userRepository.save(admin));
    }

    @Transactional
    public PendingAdminDto rejectAdmin(Long adminId) {
        User admin = getAdmin(adminId);
        admin.setAdminApprovalStatus(AdminApprovalStatus.REJECTED);
        return toDto(userRepository.save(admin));
    }

    private User getAdmin(Long adminId) {
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new UserNotFoundException("Admin not found"));
        if (admin.getRole() != Role.ADMIN) {
            throw new IllegalArgumentException("User is not an admin");
        }
        return admin;
    }

    private PendingAdminDto toDto(User admin) {
        return new PendingAdminDto(
                admin.getId(),
                admin.getName(),
                admin.getEmail(),
                admin.getHotel() != null ? admin.getHotel().getName() : "-",
                admin.getHotel() != null ? admin.getHotel().getCity() : "-",
                admin.getAdminApprovalStatus().name());
    }
}
