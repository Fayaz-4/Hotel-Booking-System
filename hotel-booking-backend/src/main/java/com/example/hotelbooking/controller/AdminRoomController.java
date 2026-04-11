package com.example.hotelbooking.controller;

import com.example.hotelbooking.dto.admin.AdminRoomRequest;
import com.example.hotelbooking.dto.admin.AdminRoomResponse;
import com.example.hotelbooking.service.AdminRoomService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/hotels/{hotelId}/rooms")
public class AdminRoomController {

    private final AdminRoomService adminRoomService;

    public AdminRoomController(AdminRoomService adminRoomService) {
        this.adminRoomService = adminRoomService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AdminRoomResponse createRoom(
            @PathVariable Long hotelId,
            @Valid @RequestBody AdminRoomRequest request,
            Authentication authentication) {
        return adminRoomService.createRoom(hotelId, request, authentication);
    }

    @PutMapping("/{roomId}")
    public AdminRoomResponse updateRoom(
            @PathVariable Long hotelId,
            @PathVariable Long roomId,
            @Valid @RequestBody AdminRoomRequest request,
            Authentication authentication) {
        return adminRoomService.updateRoom(hotelId, roomId, request, authentication);
    }

    @DeleteMapping("/{roomId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRoom(
            @PathVariable Long hotelId,
            @PathVariable Long roomId,
            Authentication authentication) {
        adminRoomService.deleteRoom(hotelId, roomId, authentication);
    }
}
