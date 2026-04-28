package com.example.greenmarketplace;

import android.os.Bundle;

public class ListingDetailsArgs {

    public String title;
    public String price;
    public String category;
    public String description;
    public int imageResId;
    public boolean isLiked;

    public static ListingDetailsArgs fromPosting(Posting posting) {
        ListingDetailsArgs args = new ListingDetailsArgs();
        args.title = posting.getTitle();
        args.price = posting.getPrice();
        args.category = posting.getCategory();
        args.description = posting.getDescription();
        args.imageResId = posting.getImageResId();
        args.isLiked = posting.isLiked();
        return args;
    }


    public Bundle toBundle() {
        Bundle b = new Bundle();
        b.putString("title", title);
        b.putString("price", price);
        b.putString("category", category);
        b.putString("description", description);
        b.putInt("image", imageResId);
        b.putBoolean("is_liked", isLiked);
        return b;
    }
}

