package com.example.hotelbooking.service;

import com.example.hotelbooking.dto.destination.DestinationCategorySectionDto;
import com.example.hotelbooking.dto.destination.DestinationDto;
import com.example.hotelbooking.entity.Destination;
import com.example.hotelbooking.entity.DestinationCategory;
import com.example.hotelbooking.repository.DestinationRepository;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DestinationService {

    private final DestinationRepository destinationRepository;

    public DestinationService(DestinationRepository destinationRepository) {
        this.destinationRepository = destinationRepository;
    }

    public List<DestinationCategorySectionDto> getLandingSections() {
        return Arrays.stream(DestinationCategory.values())
                .map(this::createSectionForCategory)
                .collect(Collectors.toList());
    }

    private DestinationCategorySectionDto createSectionForCategory(DestinationCategory category) {
        List<Destination> destinations = destinationRepository.findByCategoryAndActiveTrueOrderBySortOrderAsc(category);
        List<DestinationDto> destinationDtos = destinations.stream()
                .limit(6)
                .map(this::toDto)
                .collect(Collectors.toList());

        return new DestinationCategorySectionDto(category.name(), formatCategoryLabel(category), destinationDtos);
    }

    private DestinationDto toDto(Destination destination) {
        return new DestinationDto(
                destination.getId(),
                destination.getDisplayName(),
                destination.getCitySearchName(),
                destination.getState(),
                destination.getCountryCode(),
                destination.getImageUrl(),
                destination.getShortDescription(),
                destination.getCategory().name(),
                destination.getSortOrder()
        );
    }

    private String formatCategoryLabel(DestinationCategory category) {
        return Arrays.stream(category.name().split("_"))
                .map(word -> word.substring(0, 1).toUpperCase() + word.substring(1).toLowerCase())
                .collect(Collectors.joining(" "));
    }
}
