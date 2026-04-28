package com.example.greenmarketplace;

import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import androidx.navigation.fragment.NavHostFragment;

public class ForYouPage extends Fragment {

    private List<Posting> allPostings;
    private List<Posting> filteredList;
    private PostingsAdapter adapter;
    private GuideAdapter guideAdapter;
    private Set<String> activeFilters = new HashSet<>();
    private View layoutNoResults;
    private TextView tvEcoMetric;

    public ForYouPage() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_for_you_page, container, false);

        allPostings = new ArrayList<>();
        filteredList = new ArrayList<>();

        RecyclerView recyclerView = root.findViewById(R.id.rv_postings);
        adapter = new PostingsAdapter(filteredList);
        recyclerView.setAdapter(adapter);

        adapter.setOnItemClickListener(posting -> {
            ListingDetailsArgs args = ListingDetailsArgs.fromPosting(posting);
            NavHostFragment.findNavController(this)
                    .navigate(R.id.action_nav_for_you_to_nav_listing_detail, args.toBundle());
        });

        RecyclerView guidesRecyclerView = root.findViewById(R.id.rv_guides);
        guidesRecyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));

        List<Guide> guideList = new ArrayList<>();
        guideList.add(new Guide("DIY Planters", R.drawable.diy_plants));
        guideList.add(new Guide("Composting 101", R.drawable.composting_101));
        guideList.add(new Guide("Upcycled Decor", R.drawable.upcycling));

        guideAdapter = new GuideAdapter(guideList);
        guidesRecyclerView.setAdapter(guideAdapter);

        guideAdapter.setOnItemClickListener(guide -> {
            Bundle bundle = new Bundle();
            bundle.putString("guideTitle", guide.getTitle());
            bundle.putInt("guideImage", guide.getImageResource());
            NavHostFragment.findNavController(this).navigate(R.id.action_nav_for_you_to_nav_guide_detail, bundle);
        });



        tvEcoMetric = root.findViewById(R.id.tv_eco_metric);

        listenToFirebase();
        setupFilters(root);
        calculateEcoMetric();

        layoutNoResults = root.findViewById(R.id.layout_no_results);

        return root;
    }

    private void calculateEcoMetric() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            return; // Not logged in
        }
        String userId = currentUser.getUid();
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        AtomicInteger totalWeight = new AtomicInteger(0);

        // Sold items
        db.collection("listings")
                .whereEqualTo("sellerId", userId)
                .whereEqualTo("status", "sold")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Posting posting = document.toObject(Posting.class);
                        totalWeight.addAndGet(posting.getItemWeight());
                    }
                    updateEcoMetricUI(totalWeight.get());
                });

        // Purchased items
        db.collection("listings")
                .whereEqualTo("buyerId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Posting posting = document.toObject(Posting.class);
                        totalWeight.addAndGet(posting.getItemWeight());
                    }
                    updateEcoMetricUI(totalWeight.get());
                });
    }

    private void updateEcoMetricUI(int totalWeight) {
        if (totalWeight > 0) {
            tvEcoMetric.setText(String.format("%d kg of waste diverted", totalWeight));
            tvEcoMetric.setVisibility(View.VISIBLE);
        } else if (totalWeight == 0) {
            tvEcoMetric.setText("0kg of waste diverted");
            tvEcoMetric.setVisibility(View.VISIBLE);
        } else {
            tvEcoMetric.setVisibility(View.GONE);
        }
    }

    private void setupFilters(View root) {
        TextView filterAll = root.findViewById(R.id.filter_all);
        TextView filterIndoor = root.findViewById(R.id.filter_indoor);
        TextView filterOutdoor = root.findViewById(R.id.filter_outdoor);
        TextView filterFree = root.findViewById(R.id.filter_free);
        TextView filterTools = root.findViewById(R.id.filter_tools);
        TextView filterGardening = root.findViewById(R.id.filter_gardening);

        List<TextView> subFilters = Arrays.asList(filterIndoor, filterOutdoor, filterFree, filterGardening, filterTools);

        filterAll.setSelected(true);

        View.OnClickListener subFilterListener = v -> {
            TextView pill = (TextView) v;
            pill.setSelected(!pill.isSelected());
            String category = pill.getText().toString();

            if (pill.isSelected()) {
                activeFilters.add(category);
                filterAll.setSelected(false);
            } else {
                activeFilters.remove(category);
            }

            if (activeFilters.isEmpty()) {
                filterAll.setSelected(true);
            }

            updatePillUI(pill);
            applyFilters();
        };

        filterAll.setOnClickListener(v -> {
            filterAll.setSelected(true);
            activeFilters.clear();
            for (TextView filter : subFilters) {
                filter.setSelected(false);
                updatePillUI(filter);
            }
            applyFilters();
        });

        filterIndoor.setOnClickListener(subFilterListener);
        filterOutdoor.setOnClickListener(subFilterListener);
        filterFree.setOnClickListener(subFilterListener);
        filterGardening.setOnClickListener(subFilterListener);
        filterTools.setOnClickListener(subFilterListener);
    }

    private void listenToFirebase() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("listings")
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        android.util.Log.e("Firebase", "Listen failed.", error);
                        return;
                    }

                    if (value != null) {
                        allPostings.clear();
                        for (QueryDocumentSnapshot doc : value) {
                            Posting posting = doc.toObject(Posting.class);
                            List<String> plantCategories = Arrays.asList("Free", "Outdoor", "Indoor", "Tools", "Gardening");
                            if (plantCategories.contains(posting.getCategory())) {
                                allPostings.add(posting);
                            }
                        }
                        applyFilters();
                    }
                });
    }

    private void applyFilters() {
        filteredList.clear();
        if (activeFilters.isEmpty()) {
            filteredList.addAll(allPostings);
        } else {
            for (Posting posting : allPostings) {
                if (activeFilters.contains(posting.getCategory())) {
                    filteredList.add(posting);
                }
            }
        }

        if (filteredList.isEmpty()) {
            layoutNoResults.setVisibility(View.VISIBLE);
        } else {
            layoutNoResults.setVisibility(View.GONE);
        }

        adapter.updateList(filteredList);
    }

    private void updatePillUI(TextView view) {
        if (view.isSelected() && view.getId() != R.id.filter_all) {
            view.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_close_white, 0);
        } else {
            view.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0);
        }
    }
}
