package com.example.greenmarketplace;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

public class ListingDetailFragment extends Fragment {

    private static final String ARG_TITLE = "title";
    private static final String ARG_PRICE = "price";
    private static final String ARG_CATEGORY = "category";
    private static final String ARG_DESCRIPTION = "description";
    private static final String ARG_IMAGE = "image";
    private static final String ARG_IS_LIKED = "is_liked";

    private boolean isFavorited = false;

    public ListingDetailFragment() { }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_listing_detail, container, false);

        // --- Bind Views ---
        ImageView imageView = view.findViewById(R.id.detail_image);
        TextView titleView = view.findViewById(R.id.detail_title);
        TextView priceView = view.findViewById(R.id.detail_price);
        TextView categoryView = view.findViewById(R.id.detail_category);
        TextView descriptionView = view.findViewById(R.id.detail_description);

        ImageButton favoriteButton = view.findViewById(R.id.btn_favorite);
        ImageButton backButton = view.findViewById(R.id.btn_back);

        Button chatButton = view.findViewById(R.id.btn_chat);
        Button buyButton = view.findViewById(R.id.btn_buy);

        // ✅ Back Button: return to previous fragment
        backButton.setOnClickListener(v ->
                NavHostFragment.findNavController(this).popBackStack()
        );

        Bundle args = getArguments();
        if (args == null) return view;

        // --- Load Data from Arguments ---
        titleView.setText(args.getString(ARG_TITLE, ""));
        priceView.setText(args.getString(ARG_PRICE, ""));
        categoryView.setText(args.getString(ARG_CATEGORY, ""));
        descriptionView.setText(args.getString(ARG_DESCRIPTION, ""));
        imageView.setImageResource(args.getInt(ARG_IMAGE, 0));

        isFavorited = args.getBoolean(ARG_IS_LIKED, false);

        favoriteButton.setImageResource(
                isFavorited ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline
        );

        // --- Favorite Toggle ---
        favoriteButton.setOnClickListener(v -> {
            isFavorited = !isFavorited;

            favoriteButton.setImageResource(
                    isFavorited ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline
            );

            Toast.makeText(
                    requireContext(),
                    isFavorited ? "Added to favorites" : "Removed from favorites",
                    Toast.LENGTH_SHORT
            ).show();
        });

        chatButton.setOnClickListener(v ->
                Toast.makeText(requireContext(), "Chat feature coming soon", Toast.LENGTH_SHORT).show()
        );

        buyButton.setOnClickListener(v ->
                Toast.makeText(requireContext(), "Purchase flow not implemented", Toast.LENGTH_SHORT).show()
        );

        return view;
    }
}


