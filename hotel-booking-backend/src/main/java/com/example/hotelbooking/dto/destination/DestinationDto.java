package com.example.hotelbooking.dto.destination;

public class DestinationDto {

    private Long id;
    private String displayName;
    private String citySearchName;
    private String state;
    private String countryCode;
    private String imageUrl;
    private String shortDescription;
    private String categoryKey;
    private int sortOrder;

    public DestinationDto(Long id, String displayName, String citySearchName, String state, String countryCode, String imageUrl, String shortDescription, String categoryKey, int sortOrder) {
        this.id = id;
        this.displayName = displayName;
        this.citySearchName = citySearchName;
        this.state = state;
        this.countryCode = countryCode;
        this.imageUrl = imageUrl;
        this.shortDescription = shortDescription;
        this.categoryKey = categoryKey;
        this.sortOrder = sortOrder;
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getCitySearchName() {
        return citySearchName;
    }

    public void setCitySearchName(String citySearchName) {
        this.citySearchName = citySearchName;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getShortDescription() {
        return shortDescription;
    }

    public void setShortDescription(String shortDescription) {
        this.shortDescription = shortDescription;
    }

    public String getCategoryKey() {
        return categoryKey;
    }

    public void setCategoryKey(String categoryKey) {
        this.categoryKey = categoryKey;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(int sortOrder) {
        this.sortOrder = sortOrder;
    }
}
