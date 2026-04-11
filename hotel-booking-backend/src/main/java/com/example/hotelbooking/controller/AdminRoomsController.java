package com.example.hotelbooking.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.MediaType;

import com.example.hotelbooking.dto.admin.AdminRoomRequest;
import com.example.hotelbooking.dto.admin.AdminRoomResponse;
import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.exception.ForbiddenException;
import com.example.hotelbooking.exception.UserNotFoundException;
import com.example.hotelbooking.repository.UserRepository;
import com.example.hotelbooking.service.AdminRoomService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/rooms")
public class AdminRoomsController {

    private final AdminRoomService adminRoomService;
    private final UserRepository userRepository;

    public AdminRoomsController(AdminRoomService adminRoomService, UserRepository userRepository) {
        this.adminRoomService = adminRoomService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<AdminRoomResponse> listRooms(Authentication authentication) {
        User admin = requireUser(authentication);
        return adminRoomService.listRoomsForAdmin(admin);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AdminRoomResponse createRoom(@Valid @RequestBody AdminRoomRequest request, Authentication authentication) {
        User admin = requireUser(authentication);
        return adminRoomService.createRoomForAdmin(admin, request);
    }

    @PutMapping("/{roomId}")
    public AdminRoomResponse updateRoom(
            @PathVariable Long roomId,
            @Valid @RequestBody AdminRoomRequest request,
            Authentication authentication) {
        User admin = requireUser(authentication);
        return adminRoomService.updateRoomForAdmin(admin, roomId, request);
    }

    @DeleteMapping("/{roomId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRoom(@PathVariable Long roomId, Authentication authentication) {
        User admin = requireUser(authentication);
        adminRoomService.deleteRoomForAdmin(admin, roomId);
    }

    @PostMapping(value = "/{roomId}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public AdminRoomResponse uploadRoomImages(
            @PathVariable Long roomId,
            @RequestParam("files") List<MultipartFile> files,
            Authentication authentication) {
        User admin = requireUser(authentication);
        return adminRoomService.uploadRoomImagesForAdmin(admin, roomId, files);
    }

    @DeleteMapping("/{roomId}/images")
    public AdminRoomResponse removeRoomImage(
            @PathVariable Long roomId,
            @RequestParam("imageUrl") String imageUrl,
            Authentication authentication) {
        User admin = requireUser(authentication);
        return adminRoomService.removeRoomImageForAdmin(admin, roomId, imageUrl);
    }

    private User requireUser(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new ForbiddenException("Authentication is required");
        }

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new UserNotFoundException("User not found"));
    }
}
