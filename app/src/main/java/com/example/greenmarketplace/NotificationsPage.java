package com.example.greenmarketplace;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/**
 * Fragment for displaying Neighbourhood Watch notifications.
 * Handles toggle switch, radius selection, and filtering of dummy listings.
 */
public class NotificationsPage extends Fragment {

    private SwitchCompat switchRadius;
    private View radiusGroup;
    private RecyclerView recyclerView;
    private NotificationAdapter adapter;
    
    // Dummy listings to demonstrate filtering logic.
    private final List<NotificationItem> allDummyNotifications = new ArrayList<>();
    
    private int selectedRadiusKm = 0; // 0 means no selection made yet

    public NotificationsPage() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_notifications_page, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize UI components
        switchRadius = view.findViewById(R.id.switchRadius);
        radiusGroup = view.findViewById(R.id.radiusGroup);
        recyclerView = view.findViewById(R.id.notificationsRecyclerView);

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new NotificationAdapter(new ArrayList<>()); 
        recyclerView.setAdapter(adapter);

        // Load the dummy data
        loadDummyData();

        // 1. Toggle Switch Listener
        switchRadius.setOnCheckedChangeListener((buttonView, isChecked) -> {
            updateRadiusUIVisibility(isChecked);
            // Per requirement: Do NOT show listings yet when switch is ON
            // and clear listings when switch is OFF.
            selectedRadiusKm = 0;
            updateRadiusUI(view, 0); // Reset button highlighting
            adapter.updateList(new ArrayList<>()); 
        });

        // 2. Radius Button Listeners
        setupRadiusButtons(view);

        // Initial State check
        updateRadiusUIVisibility(switchRadius.isChecked());
        adapter.updateList(new ArrayList<>());
    }

    private void updateRadiusUIVisibility(boolean show) {
        radiusGroup.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    private void setupRadiusButtons(View v) {
        TextView btn1 = radiusGroup.findViewById(R.id.onekmbox);
        TextView btn3 = radiusGroup.findViewById(R.id.threekmbox);
        TextView btn5 = radiusGroup.findViewById(R.id.fivekmbox);

        btn1.setOnClickListener(view -> {
            selectedRadiusKm = 1;
            updateRadiusUI(v, 1);
            filterAndDisplayListings();
        });

        btn3.setOnClickListener(view -> {
            selectedRadiusKm = 3;
            updateRadiusUI(v, 3);
            filterAndDisplayListings();
        });

        btn5.setOnClickListener(view -> {
            selectedRadiusKm = 5;
            updateRadiusUI(v, 5);
            filterAndDisplayListings();
        });
    }

    private void updateRadiusUI(View v, int km) {
        TextView t1 = radiusGroup.findViewById(R.id.onekmbox);
        TextView t3 = radiusGroup.findViewById(R.id.threekmbox);
        TextView t5 = radiusGroup.findViewById(R.id.fivekmbox);

        t1.setSelected(km == 1);
        t3.setSelected(km == 3);
        t5.setSelected(km == 5);
    }

    private void loadDummyData() {
        allDummyNotifications.clear();
        // Listing A -> Existing drawable placeholder
        allDummyNotifications.add(new NotificationItem(
                "Listing A: Plywood Scraps",
                "A neighbor posted plywood scraps!",
                "3 mins ago",
                0.8,
                R.drawable.marketplace_8__1));

        // Listing B -> garden_tools drawable
        allDummyNotifications.add(new NotificationItem(
                "Listing B: Garden Tools",
                "A neighbor is giving away unused garden tools in good condition.",
                "10 mins ago",
                2.4,
                R.drawable.garden_tools));

        // Listing C -> timber_plank drawable
        allDummyNotifications.add(new NotificationItem(
                "Listing C: Timber Planks",
                "Extra timber planks available from a recent renovation project.",
                "1 hour ago",
                4.7,
                R.drawable.timber_planks));

        Log.d("NotificationsPage", "Loaded " + allDummyNotifications.size() + " dummy notifications.");
    }

    private void filterAndDisplayListings() {
        if (selectedRadiusKm == 0) return;
        
        List<NotificationItem> filteredList = new ArrayList<>();
        for (NotificationItem item : allDummyNotifications) {
            if (item.getDistanceKm() <= selectedRadiusKm) {
                filteredList.add(item);
            }
        }
        
        adapter.updateList(filteredList);
        Log.d("NotificationsPage", "Filtered list size for " + selectedRadiusKm + "km: " + filteredList.size());
    }
}