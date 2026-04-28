package com.example.greenmarketplace;

public class Review {
    private String reviewerName;
    private String reviewText;
    private int reviewerImageResId;

    public Review(String reviewerName, String reviewText, int reviewerImageResId) {
        this.reviewerName = reviewerName;
        this.reviewText = reviewText;
        this.reviewerImageResId = reviewerImageResId;
    }

    public String getReviewerName() {
        return reviewerName;
    }

    public String getReviewText() {
        return reviewText;
    }

    public int getReviewerImageResId() {
        return reviewerImageResId;
    }
}
