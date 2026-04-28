package com.example.greenmarketplace;

public class Guide {
    private final String title;
    private final int imageResource;

    public Guide(String title, int imageResource) {
        this.title = title;
        this.imageResource = imageResource;
    }

    public String getTitle() {
        return title;
    }

    public int getImageResource() {
        return imageResource;
    }
}
