package com.example.hotelbooking.dto.destination;

import java.util.List;

public class DestinationCategorySectionDto {

    private String categoryKey;
    private String label;
    private List<DestinationDto> destinations;

    public DestinationCategorySectionDto(String categoryKey, String label, List<DestinationDto> destinations) {
        this.categoryKey = categoryKey;
        this.label = label;
        this.destinations = destinations;
    }

    // Getters and Setters

    public String getCategoryKey() {
        return categoryKey;
    }

    public void setCategoryKey(String categoryKey) {
        this.categoryKey = categoryKey;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public List<DestinationDto> getDestinations() {
        return destinations;
    }

    public void setDestinations(List<DestinationDto> destinations) {
        this.destinations = destinations;
    }
}
