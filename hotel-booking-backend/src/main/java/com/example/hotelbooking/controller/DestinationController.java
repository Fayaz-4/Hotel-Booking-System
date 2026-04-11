package com.example.hotelbooking.controller;

import com.example.hotelbooking.dto.destination.DestinationCategorySectionDto;
import com.example.hotelbooking.service.DestinationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/destinations")
public class DestinationController {

    private final DestinationService destinationService;

    public DestinationController(DestinationService destinationService) {
        this.destinationService = destinationService;
    }

    @GetMapping("/landing")
    public List<DestinationCategorySectionDto> getLandingDestinations() {
        return destinationService.getLandingSections();
    }
}
