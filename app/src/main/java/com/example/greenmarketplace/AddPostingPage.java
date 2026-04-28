package com.example.greenmarketplace;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.Toast;

/**
 * Fragment for adding/selling new listings.
 * Displays a "Create a listing" card that users can tap to start listing items.
 */
public class AddPostingPage extends Fragment {

    public AddPostingPage() {
        // Required empty public constructor
    }

    public static AddPostingPage newInstance() {
        return new AddPostingPage();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_add_posting_page, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Close button - navigate back to explore page
        ImageButton btnClose = view.findViewById(R.id.btn_close);
        btnClose.setOnClickListener(v -> {
            // Navigate to explore page
            Navigation.findNavController(v).navigate(R.id.nav_explore);
        });

        // Create listing card - handle tap to create new listing
        CardView cardCreateListing = view.findViewById(R.id.card_create_listing);
        cardCreateListing.setOnClickListener(v -> {

            Navigation.findNavController(v).navigate(R.id.action_addPosting_to_createDetails);
        });
    }
}
