package com.example.greenmarketplace;

import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

/**
 * Adapter for displaying NotificationItem objects in a RecyclerView.
 */
public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.ViewHolder> {

    private List<NotificationItem> notificationList;

    public NotificationAdapter(List<NotificationItem> notificationList) {
        this.notificationList = notificationList;
    }

    /**
     * Updates the list of notifications and notifies the adapter of data changes.
     * @param newList The new list of NotificationItem objects.
     */
    public void updateList(List<NotificationItem> newList) {
        this.notificationList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notification, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        NotificationItem item = notificationList.get(position);
        
        holder.title.setText(item.getTitle());
        holder.description.setText(item.getDescription());
        holder.timePosted.setText(item.getTimePosted());
        holder.distance.setText(String.format(Locale.getDefault(), "%.1f km", item.getDistanceKm()));
        
        // Set image if provided, otherwise use default or a placeholder
        if (item.getImageResId() != 0) {
            holder.image.setImageResource(item.getImageResId());
        } else {
            // Default image if none is provided for the item
            holder.image.setImageResource(R.drawable.marketplace_8__1); 
        }
    }

    @Override
    public int getItemCount() {
        return notificationList.size();
    }

    /**
     * ViewHolder for individual notification items.
     */
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, description, timePosted, distance;
        ImageView image;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.itemTitle);
            description = itemView.findViewById(R.id.itemDescription);
            timePosted = itemView.findViewById(R.id.itemTimePosted);
            distance = itemView.findViewById(R.id.itemDistance);
            image = itemView.findViewById(R.id.listingImage);
        }
    }
}