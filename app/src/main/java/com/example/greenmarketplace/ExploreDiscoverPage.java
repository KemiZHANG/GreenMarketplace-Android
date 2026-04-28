package com.example.greenmarketplace;

import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.slider.Slider;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class ExploreDiscoverPage extends Fragment {

    private RecyclerView rv;
    private PostingsAdapter adapter;

    private EditText etSearch;
    private ImageButton btnMenu, btnCamera, btnCart, btnChat;

    private View catLikes, catWoods, catPlastics, catPaper, catGlass, catUpcycled, catLocal, catOrganic, catRefurbished, catRecyclable, catBiodegradable, catReusable;
    private TextView tabTopPicks, tabNearby, tabFreeItems;

    private TextView btnQuickClear;
    private ChipGroup cgActiveFilters;
    private TextView tvExploreEmpty;

    private final List<Posting> allItems = new ArrayList<>();

    private String selectedCategory = "All";
    private Tab selectedTab = Tab.TOP_PICKS;
    private String query = "";

    private Double maxDistanceKm = null;
    private String tagQuery = "";

    private enum Tab { TOP_PICKS, NEARBY, FREE }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_explore_discover_page, container, false);

        rv = root.findViewById(R.id.rvExploreList);
        rv.setLayoutManager(new GridLayoutManager(getContext(), 2));
        rv.setHasFixedSize(true);

        adapter = new PostingsAdapter(new ArrayList<>());
        rv.setAdapter(adapter);

        etSearch = root.findViewById(R.id.etSearch);

        btnMenu = root.findViewById(R.id.btnMenu);
        btnCamera = root.findViewById(R.id.btnCamera);
        btnCart = root.findViewById(R.id.btnCart);
        btnChat = root.findViewById(R.id.btnChat);

        tabTopPicks = root.findViewById(R.id.tabTopPicks);
        tabNearby = root.findViewById(R.id.tabNearby);
        tabFreeItems = root.findViewById(R.id.tabFreeItems);

        catLikes = root.findViewById(R.id.catLikes);
        catWoods = root.findViewById(R.id.catWoods);
        catPlastics = root.findViewById(R.id.catPlastics);
        catPaper = root.findViewById(R.id.catPaper);
        catGlass = root.findViewById(R.id.catGlass);
        catUpcycled = root.findViewById(R.id.catUpcycled);
        catLocal = root.findViewById(R.id.catLocal);
        catOrganic = root.findViewById(R.id.catOrganic);
        catRefurbished = root.findViewById(R.id.catRefurbished);
        catRecyclable = root.findViewById(R.id.catRecyclable);
        catBiodegradable = root.findViewById(R.id.catBiodegradable);
        catReusable = root.findViewById(R.id.catReusable);

        btnQuickClear = root.findViewById(R.id.btnQuickClear);
        cgActiveFilters = root.findViewById(R.id.cgActiveFilters);
        tvExploreEmpty = root.findViewById(R.id.tvExploreEmpty);

        bindSearch();
        bindTabs();
        bindCategories();
        bindTopButtons();
        bindQuickClear();

        listenToFirebaseExplore();
        applyFilters();
        updateTabUi();
        updateCategoryUi();
        renderActiveFilters();

        adapter.setOnItemClickListener(posting -> {
            Bundle b = ListingDetailsArgs.fromPosting(posting).toBundle();
            NavHostFragment.findNavController(this).navigate(R.id.action_nav_explore_to_nav_listing_detail, b);
        });

        LinearLayout sidebarContainer = requireActivity().findViewById(R.id.sidebar_category_list);
        sidebarContainer.removeAllViews(); // Clear old views


        addSidebarCategory(sidebarContainer, "Likes", R.drawable.ic_liked_category);
        addSidebarCategory(sidebarContainer, "Woods", R.drawable.ic_wood_category);
        addSidebarCategory(sidebarContainer, "Plastics", R.drawable.ic_plastic_category);
        addSidebarCategory(sidebarContainer, "Paper", R.drawable.ic_paper_category);
        addSidebarCategory(sidebarContainer, "Glass", R.drawable.ic_glass_category);
        addSidebarCategory(sidebarContainer, "Upcycled", R.drawable.ic_recycle); // Example icon
        addSidebarCategory(sidebarContainer, "Local", R.drawable.ic_local);
        addSidebarCategory(sidebarContainer, "Organic", R.drawable.ic_organic);
        addSidebarCategory(sidebarContainer, "Refurbished", R.drawable.ic_refurbished);
        addSidebarCategory(sidebarContainer, "Recyclable", R.drawable.ic_recyclable);
        addSidebarCategory(sidebarContainer, "Biodegradable", R.drawable.ic_biodegradable);
        addSidebarCategory(sidebarContainer, "Reusable", R.drawable.ic_reusable);


        DrawerLayout drawerLayout = requireActivity().findViewById(R.id.drawer_layout);

        // Open Drawer when Hamburger is pressed
        btnMenu.setOnClickListener(v -> {
            drawerLayout.openDrawer(GravityCompat.START);
        });

        // Setup Slider Logic
        Slider distanceSlider = requireActivity().findViewById(R.id.slider_distance);
        TextView tvDistanceLabel = requireActivity().findViewById(R.id.tv_distance_value);

        distanceSlider.addOnChangeListener((slider, value, fromUser) -> {
            maxDistanceKm = (double) value;
            tvDistanceLabel.setText(String.format("Distance: %.2fkm", value));
            applyFilters();
            renderActiveFilters();
        });

        return root;
    }

    /**
     * Optimized Firebase listener for the Explore Page.
     * Fetches data and filters for material-based categories.
     */
    private void listenToFirebaseExplore() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Define which categories belong on the Explore page
        List<String> exploreCategories = java.util.Arrays.asList(
                "Woods", "Plastics", "Paper", "Glass", "Local", "Upcycled", "Refurbished", "Organic", "Reusable", "Recyclable", "Biodegradable"
        );

        // Set up a real-time listener on the 'listings' collection
        db.collection("listings")
                .whereIn("category", exploreCategories)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        if (getContext() != null) {
                            Toast.makeText(getContext(), "Error syncing with cloud", Toast.LENGTH_SHORT).show();
                        }
                        return;
                    }

                    if (value != null) {
                        allItems.clear();

                        for (com.google.firebase.firestore.DocumentSnapshot doc : value.getDocuments()) {
                            Posting posting = doc.toObject(Posting.class);
                            if (posting != null) {
                                allItems.add(posting);
                            }
                        }

                        // Re-apply search, distance, and tab filters to the new data
                        applyFilters();
                    }
                });
    }

    @Override
    public void onResume() {
        super.onResume();
        listenToFirebaseExplore();
        applyFilters();
        updateCategoryUi();
        renderActiveFilters();
    }

    private void bindTopButtons() {
        btnMenu.setOnClickListener(v -> {
            DrawerLayout drawerLayout = requireActivity().findViewById(R.id.drawer_layout);
            drawerLayout.openDrawer(GravityCompat.START);
        });
        btnCamera.setOnClickListener(v -> Toast.makeText(requireContext(), "Coming soon", Toast.LENGTH_SHORT).show());
        btnCart.setOnClickListener(v -> Toast.makeText(requireContext(), "Coming soon", Toast.LENGTH_SHORT).show());
        btnChat.setOnClickListener(v -> Toast.makeText(requireContext(), "Coming soon", Toast.LENGTH_SHORT).show());
    }

    private void bindQuickClear() {
        btnQuickClear.setOnClickListener(v -> {
            // 1. Reset data filters
            maxDistanceKm = null;
            tagQuery = "";
            query = "";
            etSearch.setText(""); // Clear the search bar text

            // 2. Reset category and tab
            selectedCategory = "All";
            selectedTab = Tab.TOP_PICKS;

            // 3. Refresh UI Components
            updateTabUi();
            updateCategoryUi();
            renderActiveFilters();

            // 4. Re-run the filter logic
            applyFilters();
        });
    }

    private void showFilterDialog() {
        View view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_explore_filters, null, false);
        EditText etRadiusKm = view.findViewById(R.id.etRadiusKm);
        EditText etTag = view.findViewById(R.id.etTag);

        if (maxDistanceKm != null) etRadiusKm.setText(String.valueOf(maxDistanceKm));
        if (tagQuery != null && !tagQuery.isEmpty()) etTag.setText(tagQuery);

        new AlertDialog.Builder(requireContext())
                .setTitle("Filters")
                .setView(view)
                .setPositiveButton("Apply", (d, which) -> {
                    String r = etRadiusKm.getText() == null ? "" : etRadiusKm.getText().toString().trim();
                    String t = etTag.getText() == null ? "" : etTag.getText().toString().trim().toLowerCase();

                    if (r.isEmpty()) {
                        maxDistanceKm = null;
                    } else {
                        try {
                            maxDistanceKm = Double.parseDouble(r);
                        } catch (Exception e) {
                            maxDistanceKm = null;
                        }
                    }

                    tagQuery = t;
                    renderActiveFilters();
                    applyFilters();
                })
                .setNegativeButton("Cancel", null)
                .setNeutralButton("Clear", (d, which) -> {
                    maxDistanceKm = null;
                    tagQuery = "";
                    renderActiveFilters();
                    applyFilters();
                })
                .show();
    }

    private void bindSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                query = s == null ? "" : s.toString().trim().toLowerCase();
                applyFilters();
                renderActiveFilters();
            }
        });
    }

    private void bindTabs() {
        tabTopPicks.setOnClickListener(v -> {
            selectedTab = Tab.TOP_PICKS;
            updateTabUi();
            applyFilters();
            renderActiveFilters();
        });

        tabNearby.setOnClickListener(v -> {
            selectedTab = Tab.NEARBY;
            updateTabUi();
            applyFilters();
            renderActiveFilters();
        });

        tabFreeItems.setOnClickListener(v -> {
            selectedTab = Tab.FREE;
            updateTabUi();
            applyFilters();
            renderActiveFilters();
        });
    }

    private void bindCategories() {
        catLikes.setOnClickListener(v -> toggleCategory("Likes"));
        catWoods.setOnClickListener(v -> toggleCategory("Woods"));
        catPlastics.setOnClickListener(v -> toggleCategory("Plastics"));
        catPaper.setOnClickListener(v -> toggleCategory("Paper"));
        catGlass.setOnClickListener(v -> toggleCategory("Glass"));
        catUpcycled.setOnClickListener(v -> toggleCategory("Upcycled"));
        catLocal.setOnClickListener(v -> toggleCategory("Local"));
        catOrganic.setOnClickListener(v -> toggleCategory("Organic"));
        catRefurbished.setOnClickListener(v -> toggleCategory("Refurbished"));
        catRecyclable.setOnClickListener(v -> toggleCategory("Recyclable"));
        catBiodegradable.setOnClickListener(v -> toggleCategory("Biodegradable"));
        catReusable.setOnClickListener(v -> toggleCategory("Reusable"));
    }

    private void toggleCategory(String cat) {
        if (selectedCategory.equalsIgnoreCase(cat)) {
            selectedCategory = "All";
        } else {
            selectedCategory = cat;
        }
        updateCategoryUi();
        applyFilters();
        renderActiveFilters();
    }

    private void applyFilters() {
        List<Posting> out = new ArrayList<>();

        for (Posting item : allItems) {

            if (!query.isEmpty()) {
                String t = item.getTitle() == null ? "" : item.getTitle().toLowerCase();
                if (!t.contains(query)) continue;
            }

            if ("Likes".equalsIgnoreCase(selectedCategory)) {
                if (!item.isLiked()) continue;
            } else if (!"All".equalsIgnoreCase(selectedCategory)) {
                String c = item.getCategory() == null ? "" : item.getCategory();
                if (!c.equalsIgnoreCase(selectedCategory)) continue;
            }

            if (selectedTab == Tab.FREE) {
                if (!item.isFree()) continue;
            }

            if (maxDistanceKm != null) {
                if (item.getDistanceKm() > maxDistanceKm) continue;
            }

            if (tagQuery != null && !tagQuery.isEmpty()) {
                String tags = item.getSustainabilityTags() == null ? "" : item.getSustainabilityTags().toLowerCase();
                if (!tags.contains(tagQuery.toLowerCase())) continue;
            }

            out.add(item);
        }

        if (selectedTab == Tab.NEARBY) {
            Collections.sort(out, Comparator.comparingDouble(Posting::getDistanceKm));
        }

        adapter.updateList(out);

        if (tvExploreEmpty != null) {
            tvExploreEmpty.setVisibility(out.isEmpty() ? View.VISIBLE : View.GONE);
        }
    }

    private void updateTabUi() {
        setTabSelected(tabTopPicks, selectedTab == Tab.TOP_PICKS);
        setTabSelected(tabNearby, selectedTab == Tab.NEARBY);
        setTabSelected(tabFreeItems, selectedTab == Tab.FREE);
    }

    private void setTabSelected(TextView tv, boolean selected) {
        tv.setAlpha(selected ? 1f : 0.6f);
        tv.setTypeface(null, selected ? Typeface.BOLD : Typeface.NORMAL);
    }

    private void updateCategoryUi() {
        boolean isAll = "All".equalsIgnoreCase(selectedCategory);

        if (isAll) {
            catLikes.setAlpha(1f);
            catWoods.setAlpha(1f);
            catPlastics.setAlpha(1f);
            catPaper.setAlpha(1f);
            catGlass.setAlpha(1f);
            catUpcycled.setAlpha(1f);
            catBiodegradable.setAlpha(1f);
            catLocal.setAlpha(1f);
            catOrganic.setAlpha(1f);
            catRecyclable.setAlpha(1f);
            catRefurbished.setAlpha(1f);
            catReusable.setAlpha(1f);
            return;
        }

        setCatSelected(catLikes, "Likes".equalsIgnoreCase(selectedCategory));
        setCatSelected(catWoods, "Woods".equalsIgnoreCase(selectedCategory));
        setCatSelected(catPlastics, "Plastics".equalsIgnoreCase(selectedCategory));
        setCatSelected(catPaper, "Paper".equalsIgnoreCase(selectedCategory));
        setCatSelected(catGlass, "Glass".equalsIgnoreCase(selectedCategory));
        setCatSelected(catUpcycled, "Upcycled".equalsIgnoreCase(selectedCategory));
        setCatSelected(catBiodegradable, "Biodegradable".equalsIgnoreCase(selectedCategory));
        setCatSelected(catLocal, "Local".equalsIgnoreCase(selectedCategory));
        setCatSelected(catOrganic, "Organic".equalsIgnoreCase(selectedCategory));
        setCatSelected(catRecyclable, "Recyclable".equalsIgnoreCase(selectedCategory));
        setCatSelected(catRefurbished, "Refurbished".equalsIgnoreCase(selectedCategory));
        setCatSelected(catReusable, "Reusable".equalsIgnoreCase(selectedCategory));
    }

    private void setCatSelected(View v, boolean selected) {
        v.setAlpha(selected ? 1f : 0.6f);
        v.setScaleX(selected ? 1.03f : 1f);
        v.setScaleY(selected ? 1.03f : 1f);
    }

    private void renderActiveFilters() {
        if (cgActiveFilters == null || btnQuickClear == null) return;

        cgActiveFilters.removeAllViews();

        boolean hasAny = false;

        if (!query.isEmpty()) {
            cgActiveFilters.addView(makeChip("Search: " + query));
            hasAny = true;
        }

        if (maxDistanceKm != null) {
            String formattedDist = String.format("%.2f",maxDistanceKm);
            cgActiveFilters.addView(makeChip("≤ " + formattedDist + " km"));
            hasAny = true;
        }

        if (tagQuery != null && !tagQuery.isEmpty()) {
            cgActiveFilters.addView(makeChip("Tag: " + tagQuery));
            hasAny = true;
        }

        if (selectedTab == Tab.FREE) {
            cgActiveFilters.addView(makeChip("Free items"));
            hasAny = true;
        }

        if ("Likes".equalsIgnoreCase(selectedCategory)) {
            cgActiveFilters.addView(makeChip("Likes"));
            hasAny = true;
        } else if (!"All".equalsIgnoreCase(selectedCategory)) {
            cgActiveFilters.addView(makeChip(selectedCategory));
            hasAny = true;
        }

        btnQuickClear.setVisibility(hasAny ? View.VISIBLE : View.GONE);
    }

    private Chip makeChip(String text) {
        Chip chip = new Chip(requireContext());
        chip.setText(text);
        chip.setClickable(false);
        chip.setCheckable(false);
        return chip;
    }

    private void addSidebarCategory(LinearLayout container, String name, int iconRes) {
        View row = LayoutInflater.from(requireContext()).inflate(R.layout.item_sidebar_category, container, false);

        ImageView img = row.findViewById(R.id.imgIcon);
        TextView tv = row.findViewById(R.id.tvName);

        img.setImageResource(iconRes);
        tv.setText(name);

        row.setOnClickListener(v -> {
            if (name.equals("Likes") || name.equals("Woods") || name.equals("Plastics") || name.equals("Paper") || name.equals("Glass")) {
                toggleCategory(name);
            } else { // It's a sustainability tag
                tagQuery = name.toLowerCase();
                applyFilters();
                renderActiveFilters();
            }
            // Close the drawer after selection
            androidx.drawerlayout.widget.DrawerLayout drawer = requireActivity().findViewById(R.id.drawer_layout);
            drawer.closeDrawers();
        });

        container.addView(row);
    }
}