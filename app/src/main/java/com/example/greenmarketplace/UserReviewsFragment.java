package com.example.greenmarketplace;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class UserReviewsFragment extends Fragment {

    public UserReviewsFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_user_reviews, container, false);

        ImageButton backButton = view.findViewById(R.id.btn_back);

        RecyclerView recyclerView = view.findViewById(R.id.rv_reviews);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Create mock data for reviews
        List<Review> reviewList = new ArrayList<>();
        reviewList.add(new Review("Jane Doe", "Great seller! Item was exactly as described.", R.drawable.john_pork));
        reviewList.add(new Review("John Smith", "Friendly and communicative. Would buy from again.", R.drawable.john_pork));
        reviewList.add(new Review("Peter Jones", "Item was in great condition. Thanks!", R.drawable.john_pork));

        ReviewAdapter adapter = new ReviewAdapter(reviewList);
        recyclerView.setAdapter(adapter);

        backButton.setOnClickListener(v ->
                NavHostFragment.findNavController(this).popBackStack()
        );

        return view;
    }
}
