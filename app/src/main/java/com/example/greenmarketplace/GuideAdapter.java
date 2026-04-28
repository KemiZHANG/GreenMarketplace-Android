package com.example.greenmarketplace;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class GuideAdapter extends RecyclerView.Adapter<GuideAdapter.GuideViewHolder> {

    private final List<Guide> guideList;
    private OnItemClickListener listener;


    public GuideAdapter(List<Guide> guideList) {
        this.guideList = guideList;
    }

    @NonNull
    @Override
    public GuideViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_guide, parent, false);
        return new GuideViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GuideViewHolder holder, int position) {
        Guide guide = guideList.get(position);
        holder.guideTitle.setText(guide.getTitle());
        holder.guideImage.setImageResource(guide.getImageResource());
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(guide);
            }
        });
    }

    @Override
    public int getItemCount() {
        return guideList.size();
    }

    static class GuideViewHolder extends RecyclerView.ViewHolder {
        ImageView guideImage;
        TextView guideTitle;

        public GuideViewHolder(@NonNull View itemView) {
            super(itemView);
            guideImage = itemView.findViewById(R.id.iv_guide_image);
            guideTitle = itemView.findViewById(R.id.tv_guide_title);
        }
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public interface OnItemClickListener {
        void onItemClick(Guide guide);
    }


}
