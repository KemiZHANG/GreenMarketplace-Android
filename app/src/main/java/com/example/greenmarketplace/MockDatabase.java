package com.example.greenmarketplace;

import android.util.Log;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.List;

public class MockDatabase {

    /**
     * Updates the 'liked' status in Firebase.
     */
    public static void setLiked(String id, boolean liked) {
        if (id == null) return;
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("listings").document(id)
                .update("liked", liked)
                .addOnSuccessListener(aVoid -> Log.d("Firebase", "Updated Like: " + id))
                .addOnFailureListener(e -> Log.e("Firebase", "Error updating like", e));
    }

    public static void uploadAllToFirebase() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Combine both lists into one big master list
        List<Posting> allData = new ArrayList<>();
        allData.addAll(getMockPostings());    // Your plant data
        allData.addAll(getExplorePostings()); // Your material data

        for (Posting p : allData) {
            db.collection("listings").document(p.getId()).set(p)
                    .addOnSuccessListener(aVoid -> Log.d("Firebase", "Uploaded: " + p.getTitle()))
                    .addOnFailureListener(e -> Log.e("Firebase", "Failed: " + p.getTitle(), e));
        }
    }

    /**
     * DATA FOR: Explore Page (Materials)
     */
    public static List<Posting> getExplorePostings() {
        List<Posting> list = new ArrayList<>();
        list.add(new Posting("scrap_wood", "Scrap wood pieces", "Woods", "$6", R.drawable.ex_scrap_wood, false, 1.2, "wood,reuse,diy", "Bundle of scrap wood pieces. Great for DIY, crafts, and small repairs.", System.currentTimeMillis() - 86400000L, 2, null, null, "available"));
        list.add(new Posting("wood_plank", "Wooden Plank", "Woods", "$8", R.drawable.ex_wood_plank, false, 2.7, "wood,reuse", "Solid wooden plank in good condition. Suitable for shelves and small projects.", System.currentTimeMillis() - 43200000L, 3, null, null, "available"));
        list.add(new Posting("plastic_container", "Plastic container", "Plastics", "$3", R.drawable.ex_plastic_container, false, 0.9, "plastic,recycle,storage", "Clean plastic container with lid. Useful for storage and organizing.", System.currentTimeMillis() - 21600000L, 1, null, null, "available"));
        list.add(new Posting("cardboard_box", "Cardboard box", "Paper", "Free", R.drawable.ex_cardboard_box, false, 1.5, "paper,recycle,moving", "Free cardboard box. Great for moving or packing. Pickup only.", System.currentTimeMillis() - 10800000L, 1, null, null, "available"));
        list.add(new Posting("old_books", "Old books", "Paper", "$5", R.drawable.ex_old_books, false, 4.2, "paper,reuse,education", "A stack of old books in fair condition. Perfect for reading or craft reuse.", System.currentTimeMillis() - 108000000L, 4, null, null, "available"));
        list.add(new Posting("glass_bottle_set", "Glass bottle set", "Glass", "$10", R.drawable.ex_glass_bottles, false, 3.1, "glass,reuse,recycle", "Set of glass bottles. Great for decoration, storage, or recycling projects.", System.currentTimeMillis() - 72000000L, 2, null, null, "available"));
        return list;
    }

    /**
     * DATA FOR: For You Page (Plants)
     */
    public static List<Posting> getMockPostings() {
        List<Posting> list = new ArrayList<>();
        list.add(new Posting("plant_1", "Monstera Deliciosa", "Free", "Free", R.drawable.plant_1, false, 2.5, "plant,free,beginner", "A healthy Monstera plant looking for a new home.", System.currentTimeMillis() - 86400000L, 2, null, null, "available"));
        list.add(new Posting("plant_2", "Snake Plant", "Outdoor", "$15.00", R.drawable.plant_2, true, 3.2, "plant,outdoor,low-maintenance", "Low-maintenance outdoor Snake Plant.", System.currentTimeMillis() - 43200000L, 3, null, null, "available"));
        list.add(new Posting("plant_3", "Aloe Vera", "Indoor", "$10.00", R.drawable.plant_3, false, 1.1, "plant,indoor,skincare", "Well-grown indoor Aloe Vera plant.", System.currentTimeMillis() - 21600000L, 1, null, null, "available"));
        list.add(new Posting("plant_4", "Peace Lily", "Tools", "$18.00", R.drawable.plant_4, false, 4.0, "plant,air-quality", "Beautiful Peace Lily.", System.currentTimeMillis() - 108000000L, 2, null, null, "available"));
        list.add(new Posting("plant_5", "Fiddle Leaf Fig", "Gardening", "$45.00", R.drawable.plant_5, false, 5.4, "plant,decor", "Large, vibrant Fiddle Leaf Fig.", System.currentTimeMillis() - 72000000L, 5, null, null, "available"));
        list.add(new Posting("plant_6", "Succulent Mix", "Gardening", "$12.00", R.drawable.plant_6, true, 0.7, "plant,desk,low-water", "A mix of assorted succulents.", System.currentTimeMillis() - 10800000L, 1, null, null, "available"));
        return list;
    }
}
