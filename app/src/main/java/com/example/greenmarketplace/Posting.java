package com.example.greenmarketplace;

import java.util.UUID;

public class Posting {
    private String id;
    private String title;
    private String category;
    private String price;
    private int imageResId;
    private boolean isLiked;
    private double distanceKm;
    private String sustainabilityTags;
    private String description;
    private long createdAtMillis;
    private int itemWeight; // in kilograms
    private String sellerId;
    private String buyerId;
    private String status;

    public Posting() {}

    public Posting(String title, String category, String price, int imageResId, boolean isLiked) {
        this(UUID.randomUUID().toString(), title, category, price, imageResId, isLiked, 999.0, "", "", System.currentTimeMillis(), 0, null, null, "available");
    }

    public Posting(String title, String category, String price, String description, int imageResId, boolean isLiked) {
        this(UUID.randomUUID().toString(), title, category, price, imageResId, isLiked, 999.0, "", description, System.currentTimeMillis(), 0, null, null, "available");
    }

    public Posting(String id, String title, String category, String price, int imageResId, boolean isLiked,
                   double distanceKm, String sustainabilityTags, String description, long createdAtMillis, int itemWeight, String sellerId, String buyerId, String status) {
        this.id = id == null ? UUID.randomUUID().toString() : id;
        this.title = title;
        this.category = category;
        this.price = price;
        this.imageResId = imageResId;
        this.isLiked = isLiked;
        this.distanceKm = distanceKm;
        this.sustainabilityTags = sustainabilityTags == null ? "" : sustainabilityTags;
        this.description = description == null ? "" : description;
        this.createdAtMillis = createdAtMillis;
        this.itemWeight = itemWeight;
        this.sellerId = sellerId;
        this.buyerId = buyerId;
        this.status = status;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public String getPrice() { return price; }
    public int getImageResId() { return imageResId; }
    public boolean isLiked() { return isLiked; }
    public void setLiked(boolean liked) { isLiked = liked; }
    public double getDistanceKm() { return distanceKm; }
    public void setDistanceKm(double distanceKm) { this.distanceKm = distanceKm; }
    public String getSustainabilityTags() { return sustainabilityTags; }
    public void setSustainabilityTags(String tags) { this.sustainabilityTags = tags == null ? "" : tags; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description == null ? "" : description; }
    public long getCreatedAtMillis() { return createdAtMillis; }
    public int getItemWeight() { return itemWeight; }
    public String getSellerId() { return sellerId; }
    public String getBuyerId() { return buyerId; }
    public String getStatus() { return status; }

    public void setItemWeight(int itemWeight) { this.itemWeight = itemWeight; }
    public void setSellerId(String sellerId) { this.sellerId = sellerId; }
    public void setBuyerId(String buyerId) { this.buyerId = buyerId; }
    public void setStatus(String status) { this.status = status; }

    public boolean isFree() {
        return price != null && price.trim().equalsIgnoreCase("Free");
    }
}