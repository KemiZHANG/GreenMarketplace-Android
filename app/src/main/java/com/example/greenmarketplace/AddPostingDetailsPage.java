package com.example.greenmarketplace;

import android.media.Image;
import android.os.Bundle;
import android.view.*;
import android.widget.*;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.UUID;

public class AddPostingDetailsPage extends Fragment {

    private EditText etName, etCondition, etLocation, etPrice;
    private Spinner spinnerMaterial;
    private ChipGroup cgSustainability;
    private Button btnPublish;

    private LinearLayout listUploadedImages;
    private FrameLayout btnAddPhoto;

    private final ActivityResultLauncher<String> getContent = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    addImageToLayout(uri);
                }
            }
    );

    private void addImageToLayout(android.net.Uri uri) {
        ImageView imageView = new ImageView(getContext());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(250, 250); // 100dp approx
        params.setMargins(0, 0, 20, 0);
        imageView.setLayoutParams(params);
        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        imageView.setImageURI(uri);

        // Add it to the horizontal list
        listUploadedImages.addView(imageView);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_add_posting_details_page, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        etName = view.findViewById(R.id.et_item_name);
        etCondition = view.findViewById(R.id.et_condition);
        etLocation = view.findViewById(R.id.et_pickup_location);
        etPrice = view.findViewById(R.id.et_price);
        spinnerMaterial = view.findViewById(R.id.spinner_material);
        cgSustainability = view.findViewById(R.id.cg_sustainability);
        btnPublish = view.findViewById(R.id.btn_publish);
        listUploadedImages = view.findViewById(R.id.list_uploaded_images);
        btnAddPhoto = view.findViewById(R.id.btn_add_photo);

        btnAddPhoto.setOnClickListener(v -> getContent.launch("image/*"));

        // Setup Spinner
        String[] categories = {"Woods", "Plastics", "Paper", "Glass", "Indoor", "Outdoor", "Tools", "Gardening"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, categories);
        spinnerMaterial.setAdapter(adapter);

        btnPublish.setOnClickListener(v -> saveListingToFirebase());

        view.findViewById(R.id.btn_posting_details_back).setOnClickListener(v -> {
            Navigation.findNavController(v).popBackStack();
        });
    }

    private void saveListingToFirebase() {
        String title = etName.getText().toString().trim();
        String condition = etCondition.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String price = etPrice.getText().toString().trim();
        String category = spinnerMaterial.getSelectedItem().toString();

        if (title.isEmpty() || condition.isEmpty()) {
            Toast.makeText(getContext(), "Please fill in title and condition", Toast.LENGTH_SHORT).show();
            return;
        }

        // Get selected chips as tags
        StringBuilder tags = new StringBuilder();
        for (int i = 0; i < cgSustainability.getChildCount(); i++) {
            Chip chip = (Chip) cgSustainability.getChildAt(i);
            if (chip.isChecked()) {
                tags.append(chip.getText().toString()).append(",");
            }
        }

        String sellerId = null;
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            sellerId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        }

        // Create new Posting object
        String uniqueID = UUID.randomUUID().toString();
        Posting newPosting = new Posting(
                uniqueID,
                title,
                category,
                price,
                R.drawable.plant_1, // Default placeholder image
                false,
                1.5, // Dummy distance
                tags.toString(),
                condition + " | Pickup: " + location,
                System.currentTimeMillis(),
                0, // itemWeight
                sellerId, // sellerId
                null, // buyerId
                "available" // status
        );

        // Save to Firebase
        FirebaseFirestore.getInstance().collection("listings")
                .document(uniqueID)
                .set(newPosting)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(getContext(), "Listing Published!", Toast.LENGTH_SHORT).show();
                    Navigation.findNavController(requireView()).navigate(R.id.nav_explore);
                })
                .addOnFailureListener(e -> Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}