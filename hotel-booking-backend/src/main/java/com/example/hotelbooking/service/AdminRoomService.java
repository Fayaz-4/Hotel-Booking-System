package com.example.hotelbooking.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import com.example.hotelbooking.dto.admin.AdminRoomRequest;
import com.example.hotelbooking.dto.admin.AdminRoomResponse;
import com.example.hotelbooking.entity.Hotel;
import com.example.hotelbooking.entity.Room;
import com.example.hotelbooking.entity.RoomImage;
import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.exception.ForbiddenException;
import com.example.hotelbooking.exception.RoomNotFoundException;
import com.example.hotelbooking.exception.UserNotFoundException;
import com.example.hotelbooking.repository.RoomRepository;
import com.example.hotelbooking.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
@Transactional
public class AdminRoomService {

    private static final int MAX_ROOM_IMAGES = 5;

    private final RoomRepository roomRepository;
    private final UserRepository userRepository;
    private final AdminHotelService adminHotelService;

    public AdminRoomService(RoomRepository roomRepository, UserRepository userRepository, AdminHotelService adminHotelService) {
        this.roomRepository = roomRepository;
        this.userRepository = userRepository;
        this.adminHotelService = adminHotelService;
    }

    public AdminRoomResponse createRoom(Long hotelId, AdminRoomRequest request, Authentication authentication) {
        User admin = requireUser(authentication);
        Hotel hotel = adminHotelService.assertAdminOwnsHotel(hotelId, admin);

        Room room = new Room();
        room.setHotel(hotel);
        room.setRoomType(request.roomType());
        room.setCapacity(request.capacity());
        room.setPricePerNight(request.pricePerNight());
        room.setRoomNumber(request.roomNumber());
        room.setAmenities(request.amenities());
        room.setActive(request.isActive() == null ? true : request.isActive());

        updateRoomImages(room, request.imageUrls());

        Room savedRoom = roomRepository.save(room);
        return toResponse(savedRoom);
    }

    public java.util.List<AdminRoomResponse> listRoomsForAdmin(User admin) {
        Hotel hotel = adminHotelService.getHotelForAdmin(admin);
        return roomRepository.findByHotelId(hotel.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public AdminRoomResponse createRoomForAdmin(User admin, AdminRoomRequest request) {
        Hotel hotel = adminHotelService.getHotelForAdmin(admin);
        Room room = new Room();
        room.setHotel(hotel);
        room.setRoomType(request.roomType());
        room.setCapacity(request.capacity());
        room.setPricePerNight(request.pricePerNight());
        room.setRoomNumber(request.roomNumber());
        room.setAmenities(request.amenities());
        room.setActive(request.isActive() == null ? true : request.isActive());

        updateRoomImages(room, request.imageUrls());

        Room savedRoom = roomRepository.save(room);
        return toResponse(savedRoom);
    }

    public AdminRoomResponse updateRoomForAdmin(User admin, Long roomId, AdminRoomRequest request) {
        Hotel hotel = adminHotelService.getHotelForAdmin(admin);
        Hotel ownedHotel = adminHotelService.assertAdminOwnsHotel(hotel.getId(), admin);

        Room room = requireRoom(roomId);
        if (!room.getHotel().getId().equals(ownedHotel.getId())) {
            throw new ForbiddenException("Room does not belong to this hotel");
        }

        room.setRoomType(request.roomType());
        room.setCapacity(request.capacity());
        room.setPricePerNight(request.pricePerNight());
        room.setRoomNumber(request.roomNumber());
        room.setAmenities(request.amenities());
        if (request.isActive() != null) {
            room.setActive(request.isActive());
        }

        updateRoomImages(room, request.imageUrls());

        Room updatedRoom = roomRepository.save(room);
        return toResponse(updatedRoom);
    }

    public void deleteRoomForAdmin(User admin, Long roomId) {
        Hotel hotel = adminHotelService.getHotelForAdmin(admin);
        Room room = requireRoom(roomId);
        if (!room.getHotel().getId().equals(hotel.getId())) {
            throw new ForbiddenException("Room does not belong to this hotel");
        }
        roomRepository.delete(room);
    }

    public AdminRoomResponse uploadRoomImagesForAdmin(User admin, Long roomId, List<MultipartFile> files) {
        Hotel hotel = adminHotelService.getHotelForAdmin(admin);
        Room room = requireRoom(roomId);
        if (!room.getHotel().getId().equals(hotel.getId())) {
            throw new ForbiddenException("Room does not belong to this hotel");
        }
        if (files == null || files.isEmpty()) {
            throw new IllegalArgumentException("At least one image is required");
        }

        List<MultipartFile> nonEmptyFiles = new ArrayList<>();
        for (MultipartFile file : files) {
            if (file != null && !file.isEmpty()) {
                nonEmptyFiles.add(file);
            }
        }
        if (nonEmptyFiles.isEmpty()) {
            throw new IllegalArgumentException("At least one image is required");
        }

        int existingCount = room.getImages() == null ? 0 : room.getImages().size();
        if (existingCount + nonEmptyFiles.size() > MAX_ROOM_IMAGES) {
            int remaining = Math.max(0, MAX_ROOM_IMAGES - existingCount);
            if (remaining == 0) {
                throw new IllegalArgumentException("Maximum of " + MAX_ROOM_IMAGES + " images allowed per room");
            }
            throw new IllegalArgumentException(
                    "You can upload up to " + remaining + " more image" + (remaining == 1 ? "" : "s") + " for this room");
        }

        for (MultipartFile file : nonEmptyFiles) {
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                throw new IllegalArgumentException("Only image files are allowed");
            }
        }

        Path uploadDir = Paths.get("uploads", "rooms", String.valueOf(room.getId()));
        List<String> imageUrls = new ArrayList<>();

        try {
            Files.createDirectories(uploadDir);
            for (MultipartFile file : nonEmptyFiles) {
                String extension = StringUtils.getFilenameExtension(file.getOriginalFilename());
                String safeExtension = extension == null || extension.isBlank()
                        ? "jpg"
                        : extension.toLowerCase(Locale.ROOT);
                String filename = "room-" + room.getId() + "-" + UUID.randomUUID() + "." + safeExtension;
                Path target = uploadDir.resolve(filename);
                file.transferTo(target);
                imageUrls.add("/uploads/rooms/" + room.getId() + "/" + filename);
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to store room images", ex);
        }

        List<String> mergedUrls = new ArrayList<>();
        room.getImages()
                .stream()
                .sorted(Comparator
                        .comparing(RoomImage::isPrimary)
                        .reversed()
                        .thenComparing(RoomImage::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(RoomImage::getUrl)
                .filter(url -> url != null && !url.isBlank())
                .forEach(mergedUrls::add);
        mergedUrls.addAll(imageUrls);

        updateRoomImages(room, mergedUrls);
        Room updatedRoom = roomRepository.save(room);
        return toResponse(updatedRoom);
    }

    public AdminRoomResponse updateRoom(Long hotelId, Long roomId, AdminRoomRequest request, Authentication authentication) {
        User admin = requireUser(authentication);
        Hotel hotel = adminHotelService.assertAdminOwnsHotel(hotelId, admin);

        Room room = requireRoom(roomId);
        if (!room.getHotel().getId().equals(hotelId)) {
            throw new ForbiddenException("Room does not belong to this hotel");
        }

        room.setRoomType(request.roomType());
        room.setCapacity(request.capacity());
        room.setPricePerNight(request.pricePerNight());
        room.setRoomNumber(request.roomNumber());
        room.setAmenities(request.amenities());
        if (request.isActive() != null) {
            room.setActive(request.isActive());
        }

        updateRoomImages(room, request.imageUrls());

        Room updatedRoom = roomRepository.save(room);
        return toResponse(updatedRoom);
    }

    public void deleteRoom(Long hotelId, Long roomId, Authentication authentication) {
        User admin = requireUser(authentication);
        adminHotelService.assertAdminOwnsHotel(hotelId, admin);

        Room room = requireRoom(roomId);
        if (!room.getHotel().getId().equals(hotelId)) {
            throw new ForbiddenException("Room does not belong to this hotel");
        }

        roomRepository.delete(room);
    }

    private User requireUser(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new ForbiddenException("Authentication is required");
        }
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new UserNotFoundException("User not found"));
    }

    private Room requireRoom(Long roomId) {
        return roomRepository.findById(roomId)
                .orElseThrow(() -> new RoomNotFoundException("Room not found"));
    }

    private AdminRoomResponse toResponse(Room room) {
        var imageUrls = room.getImages()
                .stream()
                .map(RoomImage::getUrl)
                .toList();

        return new AdminRoomResponse(
                room.getId(),
                room.getHotel().getId(),
                room.getRoomType(),
                room.getCapacity(),
                room.getPricePerNight(),
                room.getRoomNumber(),
                room.getAmenities(),
                imageUrls,
                room.isActive()
        );
    }

    private void updateRoomImages(Room room, java.util.List<String> imageUrls) {
        if (imageUrls == null) {
            return;
        }

        if (imageUrls.size() > MAX_ROOM_IMAGES) {
            throw new IllegalArgumentException("Maximum of " + MAX_ROOM_IMAGES + " images allowed per room");
        }

        room.getImages().clear();
        int index = 0;
        for (String url : imageUrls) {
            if (url == null || url.isBlank()) {
                continue;
            }
            RoomImage image = new RoomImage();
            image.setRoom(room);
            image.setUrl(url.trim());
            image.setPrimary(index == 0);
            room.getImages().add(image);
            index++;
        }
    }

    public AdminRoomResponse removeRoomImageForAdmin(User admin, Long roomId, String imageUrl) {
        if (imageUrl == null || imageUrl.isBlank()) {
            throw new IllegalArgumentException("Image URL is required");
        }
        Hotel hotel = adminHotelService.getHotelForAdmin(admin);
        Room room = requireRoom(roomId);
        if (!room.getHotel().getId().equals(hotel.getId())) {
            throw new ForbiddenException("Room does not belong to this hotel");
        }

        RoomImage target = room.getImages()
                .stream()
                .filter(img -> imageUrl.equals(img.getUrl()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Image not found"));

        room.getImages().remove(target);

        if (room.getImages().isEmpty()) {
            roomRepository.save(room);
            deleteRoomImageFile(imageUrl);
            return toResponse(room);
        }

        boolean hasPrimary = room.getImages().stream().anyMatch(RoomImage::isPrimary);
        if (!hasPrimary) {
            room.getImages().forEach(img -> img.setPrimary(false));
            room.getImages().get(0).setPrimary(true);
        }

        Room updated = roomRepository.save(room);
        deleteRoomImageFile(imageUrl);
        return toResponse(updated);
    }

    private void deleteRoomImageFile(String imageUrl) {
        if (imageUrl == null || !imageUrl.startsWith("/uploads/")) {
            return;
        }
        Path uploadsRoot = Paths.get("uploads").toAbsolutePath().normalize();
        String relative = imageUrl.substring("/uploads/".length());
        Path target = uploadsRoot.resolve(relative).normalize();
        if (!target.startsWith(uploadsRoot)) {
            return;
        }
        try {
            Files.deleteIfExists(target);
        } catch (IOException ex) {
            // ignore cleanup failures
        }
    }
}
