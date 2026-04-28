package com.example.greenmarketplace;

/**
 * Model class for a Notification listing.
 * Contains title, description, time posted, distance in kilometers, and an optional image resource ID.
 */
public class NotificationItem {
    private String title;
    private String description;
    private String timePosted;
    private double distanceKm; // Distance in kilometers
    private int imageResId;    // Resource ID for the listing's image

    public NotificationItem(String title, String description, String timePosted, double distanceKm, int imageResId) {
        this.title = title;
        this.description = description;
        this.timePosted = timePosted;
        this.distanceKm = distanceKm;
        this.imageResId = imageResId;
    }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getTimePosted() { return timePosted; }
    public double getDistanceKm() { return distanceKm; }
    public int getImageResId() { return imageResId; }
}