package com.uilover.project256.adapters;

import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.uilover.project256.R;
import com.uilover.project256.domain.BeachModel;

import java.util.ArrayList;

public class BeachAdapter extends RecyclerView.Adapter<BeachAdapter.ViewHolder> {

    private ArrayList<BeachModel> beaches;
    private OnBeachActionListener actionListener;

    public interface OnBeachActionListener {
        void onEdit(BeachModel beach);
        void onDelete(BeachModel beach);
    }

    // Constructor chỉ nhận 2 tham số
    public BeachAdapter(ArrayList<BeachModel> beaches, OnBeachActionListener listener) {
        this.beaches = beaches;
        this.actionListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_beach, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BeachModel beach = beaches.get(position);

        holder.tvName.setText(beach.getName());
        holder.tvAddressBeach.setText(beach.getAddressBeach());
        holder.tvAddressCity.setText(beach.getAddressCity());
        holder.tvFullAddress.setText(beach.getFullAddress());

        // Edit button
        holder.btnEdit.setOnClickListener(v -> {
            if (actionListener != null) {
                actionListener.onEdit(beach);
            }
        });

        // Delete button
        holder.btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(holder.itemView.getContext())
                    .setTitle("Xác nhận xóa")
                    .setMessage("Bạn có chắc muốn xóa bãi biển " + beach.getName() + "?")
                    .setPositiveButton("Xóa", (dialog, which) -> {
                        if (actionListener != null) {
                            actionListener.onDelete(beach);
                        }
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return beaches.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvAddressBeach, tvAddressCity, tvFullAddress;
        ImageView btnEdit, btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvAddressBeach = itemView.findViewById(R.id.tvAddressBeach);
            tvAddressCity = itemView.findViewById(R.id.tvAddressCity);
            tvFullAddress = itemView.findViewById(R.id.tvFullAddress);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}