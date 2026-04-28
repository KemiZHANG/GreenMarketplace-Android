package com.example.greenmarketplace;

import android.view.LayoutInflater;
import android.view.View;import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.imageview.ShapeableImageView;
import java.util.List;

public class PostingsAdapter extends RecyclerView.Adapter<PostingsAdapter.PostingsViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(Posting posting);
    }

    private List<Posting> postingsList;
    private OnItemClickListener itemClickListener;

    public PostingsAdapter(List<Posting> postingsList) {
        this.postingsList = postingsList;
    }

    public void updateList(List<Posting> newList) {
        this.postingsList = newList;
        notifyDataSetChanged();
    }

    public void setOnItemClickListener(OnItemClickListener l) {
        this.itemClickListener = l;
    }

    @NonNull
    @Override
    public PostingsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // This layout is used for each item. Ensure it has the correct ImageView.
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_posting, parent, false);
        return new PostingsViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PostingsViewHolder holder, int position) {
        Posting currentItem = postingsList.get(position);

        holder.tvProductName.setText(currentItem.getTitle());
        holder.tvPrice.setText(currentItem.getPrice());

        // --- Image Handling ---
        // 1. Check if the resource ID is valid (not 0).
        if (currentItem.getImageResId() != 0) {
            // 2. Set the image resource on the correct ImageView.
            holder.ivProduct.setImageResource(currentItem.getImageResId());
        } else {
            // 3. Set a placeholder if no image is available.
            holder.ivProduct.setImageResource(R.drawable.ic_placeholder); // Ensure you have ic_placeholder in drawables
        }

        holder.btnHeart.setSelected(currentItem.isLiked());

        holder.btnHeart.setOnClickListener(v -> {
            boolean newLikedStatus = !currentItem.isLiked();
            currentItem.setLiked(newLikedStatus);
            v.setSelected(newLikedStatus);
            MockDatabase.setLiked(currentItem.getId(), newLikedStatus);
        });

        holder.itemView.setOnClickListener(v -> {
            if (itemClickListener != null) {
                itemClickListener.onItemClick(currentItem);
            }
        });
    }

    @Override
    public int getItemCount() {
        return postingsList == null ? 0 : postingsList.size();
    }

    public static class PostingsViewHolder extends RecyclerView.ViewHolder {
        // Ensure these views exist in item_posting.xml
        ShapeableImageView ivProduct;
        ImageButton btnHeart;
        TextView tvProductName;
        TextView tvPrice;

        public PostingsViewHolder(@NonNull View itemView) {
            super(itemView);
            // These IDs must match the views in R.layout.item_posting
            ivProduct = itemView.findViewById(R.id.iv_product);
            btnHeart = itemView.findViewById(R.id.btn_heart);
            tvProductName = itemView.findViewById(R.id.tv_product_name);
            tvPrice = itemView.findViewById(R.id.tv_price);
        }
    }
}
