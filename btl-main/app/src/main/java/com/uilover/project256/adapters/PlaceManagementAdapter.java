package com.uilover.project256.adapters;

import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.uilover.project256.R;
import com.uilover.project256.domain.PlaceModel;

import java.util.ArrayList;

public class PlaceManagementAdapter extends RecyclerView.Adapter<PlaceManagementAdapter.ViewHolder> {

    private ArrayList<PlaceModel> places;
    private OnPlaceActionListener actionListener;

    public interface OnPlaceActionListener {
        void onEdit(PlaceModel place);
        void onDelete(PlaceModel place);
    }

    public PlaceManagementAdapter(ArrayList<PlaceModel> places, OnPlaceActionListener listener) {
        this.places = places;
        this.actionListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_place_management, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        PlaceModel place = places.get(position);

        holder.tvName.setText(place.getName());
        holder.tvType.setText(place.getTypeName());
        holder.tvAddress.setText(place.getAddress());
        holder.tvRating.setText(String.format("%.1f", place.getRating()));
        holder.tvRooms.setText(place.getAvailableRooms() + "/" + place.getTotalRooms() + " phòng");

        // Load image
        if (place.getImages() != null && !place.getImages().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(place.getImages().get(0))
                    .placeholder(R.drawable.ic_launcher_background)
                    .error(R.drawable.ic_launcher_background)
                    .centerCrop()
                    .into(holder.imgPlace);
        } else {
            holder.imgPlace.setImageResource(R.drawable.ic_launcher_background);
        }

        // Edit button
        holder.btnEdit.setOnClickListener(v -> {
            if (actionListener != null) {
                actionListener.onEdit(place);
            }
        });

        // Delete button
        holder.btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(holder.itemView.getContext())
                    .setTitle("Xác nhận xóa")
                    .setMessage("Bạn có chắc muốn xóa địa điểm " + place.getName() + "?")
                    .setPositiveButton("Xóa", (dialog, which) -> {
                        if (actionListener != null) {
                            actionListener.onDelete(place);
                        }
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return places.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgPlace, btnEdit, btnDelete;
        TextView tvName, tvType, tvAddress, tvRating, tvRooms;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgPlace = itemView.findViewById(R.id.imgPlace);
            tvName = itemView.findViewById(R.id.tvName);
            tvType = itemView.findViewById(R.id.tvType);
            tvAddress = itemView.findViewById(R.id.tvAddress);
            tvRating = itemView.findViewById(R.id.tvRating);
            tvRooms = itemView.findViewById(R.id.tvRooms);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}