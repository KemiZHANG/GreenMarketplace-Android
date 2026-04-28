package com.example.greenmarketplace;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AchievementAdapter extends RecyclerView.Adapter<AchievementAdapter.AchievementViewHolder> {

    public interface OnAchievementClickListener {
        void onAchievementClick(Achievement achievement);
    }

    private final List<Achievement> achievementList;
    private OnAchievementClickListener clickListener;

    public AchievementAdapter(List<Achievement> achievementList) {
        this.achievementList = achievementList;
    }

    public void setOnAchievementClickListener(OnAchievementClickListener listener) {
        this.clickListener = listener;
    }

    @NonNull
    @Override
    public AchievementViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_achievement, parent, false);
        return new AchievementViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AchievementViewHolder holder, int position) {
        Achievement achievement = achievementList.get(position);
        holder.achievementIcon.setImageResource(achievement.getImageResId());

        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onAchievementClick(achievement);
            }
        });
    }

    @Override
    public int getItemCount() {
        return achievementList.size();
    }

    static class AchievementViewHolder extends RecyclerView.ViewHolder {
        ImageView achievementIcon;

        public AchievementViewHolder(@NonNull View itemView) {
            super(itemView);
            achievementIcon = itemView.findViewById(R.id.iv_achievement_icon);
        }
    }
}
