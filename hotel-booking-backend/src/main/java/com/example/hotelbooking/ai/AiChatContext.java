 package com.example.hotelbooking.ai;

/**
 * Context information sent to the AI model
 * to help generate better responses.
 *
 * This class contains user data, booking info,
 * policies and optional search context.
 */
public class AiChatContext {

    private String userName;
    private String role;

    private String bookingSummary;
    private String policiesText;

    private String preferredCity;
    private String preferredRoomType;

    private String systemInstruction;

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getBookingSummary() {
        return bookingSummary;
    }

    public void setBookingSummary(String bookingSummary) {
        this.bookingSummary = bookingSummary;
    }

    public String getPoliciesText() {
        return policiesText;
    }

    public void setPoliciesText(String policiesText) {
        this.policiesText = policiesText;
    }

    public String getPreferredCity() {
        return preferredCity;
    }

    public void setPreferredCity(String preferredCity) {
        this.preferredCity = preferredCity;
    }

    public String getPreferredRoomType() {
        return preferredRoomType;
    }

    public void setPreferredRoomType(String preferredRoomType) {
        this.preferredRoomType = preferredRoomType;
    }

    public String getSystemInstruction() {
        return systemInstruction;
    }

    public void setSystemInstruction(String systemInstruction) {
        this.systemInstruction = systemInstruction;
    }
}