package com.example.greenmarketplace;

import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

public class GuideDetailPage extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_guide_detail_page, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView tvTitle = view.findViewById(R.id.tv_guide_title);
        TextView tvContent = view.findViewById(R.id.tv_guide_content);
        ImageView ivHeader = view.findViewById(R.id.iv_guide_header);

        // Get data from Bundle
        if (getArguments() != null) {
            String title = getArguments().getString("guideTitle");
            tvTitle.setText(title);
            tvContent.setText(getArticleFor(title));
            int imageRes = getArguments().getInt("guideImage", R.drawable.ic_guide_placeholder);
            ivHeader.setImageResource(imageRes);

        }

        view.findViewById(R.id.btn_back_to_foryou).setOnClickListener(v ->
                Navigation.findNavController(v).popBackStack());
    }

    private String getArticleFor(String title) {
        switch (title) {
            case "DIY Planters":
                return "Don't throw away those old plastic containers! \n\n1. Clean the container thoroughly.\n2. Poke drainage holes in the bottom.\n3. Add a layer of pebbles for aeration.\n4. Use reclaimed wood to create an outer frame for a premium look!";
            case "Composting 101":
                return "Start your green journey by reducing landfill waste.\n\nGreen Waste: Scraps, grass.\nBrown Waste: Cardboard, dried leaves.\nMix 1 part green to 3 parts brown for the perfect nitrogen-carbon balance.";
            case "Upcycled Decor":
                return "Old glass bottles can become beautiful lamps. Reclaimed metal pipes are perfect for industrial-style bookshelves. The only limit is your imagination!";
            default:
                return "Stay tuned for more sustainable DIY guides coming soon!";
        }
    }
}