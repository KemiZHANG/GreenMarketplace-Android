package com.example.greenmarketplace;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

public class AchievementPopUp extends DialogFragment {

    private static final String ARG_IMAGE_RES_ID = "imageResId";
    private static final String ARG_TITLE = "title";
    private static final String ARG_DESCRIPTION = "description";

    public static AchievementPopUp newInstance(int imageResId, String title, String description) {
        AchievementPopUp fragment = new AchievementPopUp();
        Bundle args = new Bundle();
        args.putInt(ARG_IMAGE_RES_ID, imageResId);
        args.putString(ARG_TITLE, title);
        args.putString(ARG_DESCRIPTION, description);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_achievement_pop_up, container, false);

        ImageView icon = view.findViewById(R.id.popup_achievement_icon);
        TextView title = view.findViewById(R.id.popup_title);
        TextView description = view.findViewById(R.id.popup_description);

        if (getArguments() != null) {
            icon.setImageResource(getArguments().getInt(ARG_IMAGE_RES_ID));
            title.setText(getArguments().getString(ARG_TITLE));
            description.setText(getArguments().getString(ARG_DESCRIPTION));
        }

        // Make the dialog background transparent so the CardView's corners show
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            // Dim background
            getDialog().getWindow().setDimAmount(0.3f);
        }

        view.findViewById(R.id.btn_close).setOnClickListener(v -> dismiss());

        return view;
    }
}
