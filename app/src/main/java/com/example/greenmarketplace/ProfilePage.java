package com.example.greenmarketplace;

import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation; // Import this for Navigation Component
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ProfilePage extends Fragment {

    private RecyclerView activeListingsRecyclerView;
    private RecyclerView myListingsRecyclerView;
    private RecyclerView achievementsRecyclerView;
    private PostingsAdapter activeListingsAdapter;
    private PostingsAdapter myListingsAdapter;
    private AchievementAdapter achievementAdapter;
    private List<Posting> activeListings = new ArrayList<>();
    private List<Posting> myListings = new ArrayList<>();
    private List<Achievement> achievements = new ArrayList<>();

    public ProfilePage() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_profile_page, container, false);

        // Setup RecyclerViews
        activeListingsRecyclerView = root.findViewById(R.id.grid_manage_active);
        myListingsRecyclerView = root.findViewById(R.id.grid_my_listings);
        achievementsRecyclerView = root.findViewById(R.id.achievement_scroll);

        // **FIXED**: Use horizontal LinearLayoutManager for listing sections
        activeListingsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        myListingsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        achievementsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));

        activeListingsAdapter = new PostingsAdapter(activeListings);
        myListingsAdapter = new PostingsAdapter(myListings);
        achievementAdapter = new AchievementAdapter(achievements);

        activeListingsRecyclerView.setAdapter(activeListingsAdapter);
        myListingsRecyclerView.setAdapter(myListingsAdapter);
        achievementsRecyclerView.setAdapter(achievementAdapter);

        // Set item click listeners
        activeListingsAdapter.setOnItemClickListener(posting -> {
            Bundle bundle = ListingDetailsArgs.fromPosting(posting).toBundle();
            Navigation.findNavController(requireView()).navigate(R.id.action_nav_profile_to_listingDetail, bundle);
        });

        myListingsAdapter.setOnItemClickListener(posting -> {
            Bundle bundle = ListingDetailsArgs.fromPosting(posting).toBundle();
            Navigation.findNavController(requireView()).navigate(R.id.action_nav_profile_to_listingDetail, bundle);
        });

        achievementAdapter.setOnAchievementClickListener(achievement -> {
            AchievementPopUp.newInstance(achievement.getImageResId(), achievement.getTitle(), achievement.getDescription())
                    .show(getParentFragmentManager(), "achievement_popup");
        });

        // Fetch data from Firebase
        fetchListings();
        fetchAchievements();

        // Setup collapsible sections
        setupCollapsibleSection(root, R.id.section_achievement, "4", "Achievements", R.id.achievement_scroll, true);
        setupCollapsibleSection(root, R.id.section_manage_active, "0", "Manage Active Listing", R.id.grid_manage_active, true);
        setupCollapsibleSection(root, R.id.section_my_listing, "0", "My Listings", R.id.grid_my_listings, false);

        // Setup settings section
        View settingsHeader = root.findViewById(R.id.settings);
        TextView tvSetNum = settingsHeader.findViewById(R.id.section_number);
        TextView tvSetTitle = settingsHeader.findViewById(R.id.section_title);
        ImageView setArrow = settingsHeader.findViewById(R.id.section_arrow);

        setArrow.setVisibility(View.GONE);
        tvSetNum.setText("3");
        tvSetTitle.setText("Settings");

        settingsHeader.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.settingsPage);
        });

        // Make rating pill clickable
        TextView ratingPill = root.findViewById(R.id.rating_pill);
        ratingPill.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.action_profile_to_reviews);
        });

        return root;
    }

    private void fetchListings() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            return; // Not logged in
        }
        String userId = currentUser.getUid();
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("listings")
                .whereEqualTo("sellerId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    activeListings.clear();
                    myListings.clear();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Posting posting = document.toObject(Posting.class);
                        if ("available".equals(posting.getStatus())) {
                            activeListings.add(posting);
                        } else {
                            myListings.add(posting);
                        }
                    }
                    activeListingsAdapter.notifyDataSetChanged();
                    myListingsAdapter.notifyDataSetChanged();

                    // Update the section headers with the new counts
                    View root = getView();
                    if (root != null) {
                        setupCollapsibleSection(root, R.id.section_manage_active, String.valueOf(activeListings.size()), "Manage Active Listing", R.id.grid_manage_active, true);
                        setupCollapsibleSection(root, R.id.section_my_listing, String.valueOf(myListings.size()), "My Listings", R.id.grid_my_listings, false);
                    }
                });
    }

    private void fetchAchievements() {
        // For now, we'll use mock data for achievements
        achievements.clear();
        achievements.add(new Achievement(R.drawable.achievement_1, "First Exchange", "You made your first exchange!"));
        achievements.add(new Achievement(R.drawable.achievement_2, "Eco-Warrior", "You have made 10 exchanges."));
        achievements.add(new Achievement(R.drawable.achievement_3, "Recycling Rockstar", "You have made 25 exchanges."));
        achievements.add(new Achievement(R.drawable.achievement_4, "Green Guru", "You have made 50 exchanges."));
        achievementAdapter.notifyDataSetChanged();

        View root = getView();
        if (root != null) {
            setupCollapsibleSection(root, R.id.section_achievement, String.valueOf(achievements.size()), "Achievements", R.id.achievement_scroll, true);
        }
    }

    private void setupCollapsibleSection(View root, int headerId, String number, String title, int contentId, boolean isExpanded) {
        View header = root.findViewById(headerId);

        TextView tvNumber = header.findViewById(R.id.section_number);
        TextView tvTitle = header.findViewById(R.id.section_title);
        ImageView arrow = header.findViewById(R.id.section_arrow);

        tvNumber.setText(number);
        tvTitle.setText(title);

        if (contentId != -1) {
            View content = root.findViewById(contentId);

            // Set Initial State
            if (isExpanded) {
                content.setVisibility(View.VISIBLE);
                arrow.setRotation(90f); // Point arrow down
            } else {
                content.setVisibility(View.GONE);
                arrow.setRotation(0f);  // Point arrow right
            }

            // Click Listener to Toggle
            header.setOnClickListener(v -> {
                android.transition.TransitionManager.beginDelayedTransition((ViewGroup) root);

                if (content.getVisibility() == View.GONE) {
                    content.setVisibility(View.VISIBLE);
                    arrow.setRotation(90f); // Rotate down
                } else {
                    content.setVisibility(View.GONE);
                    arrow.setRotation(0f);  // Rotate back
                }
            });
        }
    }
}
