// PlaceAdapter.java
package com.uilover.project256.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.uilover.project256.R;
import com.uilover.project256.activities.PlaceDetailActivity;
import com.uilover.project256.databinding.ViewholderPlaceBinding;
import com.uilover.project256.domain.PlaceModel;

import java.util.ArrayList;

public class PlaceAdapter extends RecyclerView.Adapter<PlaceAdapter.Viewholder> {
    ArrayList<PlaceModel> items;
    Context context;

    public PlaceAdapter(ArrayList<PlaceModel> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public PlaceAdapter.Viewholder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ViewholderPlaceBinding binding = ViewholderPlaceBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        context = parent.getContext();
        return new Viewholder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull PlaceAdapter.Viewholder holder, int position) {
        PlaceModel place = items.get(position);

        holder.binding.titleTxt.setText(place.getName());
        holder.binding.addressTxt.setText(place.getAddress());
        holder.binding.scoreTxt.setText(String.valueOf(place.getRating()));
        holder.binding.typeTxt.setText(place.getTypeName());
        holder.binding.roomsTxt.setText(place.getAvailableRooms() + " phòng");

        if (place.getImages() != null && !place.getImages().isEmpty()) {
            Glide.with(context)
                    .load(place.getImages().get(0))
                    .placeholder(R.drawable.ic_launcher_background)
                    .into(holder.binding.pic);
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, PlaceDetailActivity.class);
            intent.putExtra("place", place);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public class Viewholder extends RecyclerView.ViewHolder {
        ViewholderPlaceBinding binding;

        public Viewholder(ViewholderPlaceBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}