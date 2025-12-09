package com.uilover.project256.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.uilover.project256.adapters.BeachAdapter;
import com.uilover.project256.databinding.ActivityBeachManagementBinding;
import com.uilover.project256.domain.BeachModel;

import java.util.ArrayList;

public class BeachManagementActivity extends AppCompatActivity {

    private static final String FIREBASE_PLACES_URL = "https://travel-app-d6e40-default-rtdb.firebaseio.com";

    private ActivityBeachManagementBinding binding;
    private ArrayList<BeachModel> beachList;
    private BeachAdapter adapter;
    private FirebaseDatabase database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityBeachManagementBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        database = FirebaseDatabase.getInstance(FIREBASE_PLACES_URL);

        setupRecyclerView();
        loadBeaches();
        setupListeners();
    }

    private void setupRecyclerView() {
        beachList = new ArrayList<>();

        // Tạo anonymous class implement interface
        adapter = new BeachAdapter(beachList, new BeachAdapter.OnBeachActionListener() {
            @Override
            public void onEdit(BeachModel beach) {
                editBeach(beach);
            }

            @Override
            public void onDelete(BeachModel beach) {
                deleteBeach(beach);
            }
        });

        binding.recyclerViewBeaches.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewBeaches.setAdapter(adapter);
    }

    private void loadBeaches() {
        binding.progressBar.setVisibility(View.VISIBLE);
        DatabaseReference beachesRef = database.getReference("beaches");

        beachesRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                beachList.clear();
                if (snapshot.exists()) {
                    for (DataSnapshot beachSnapshot : snapshot.getChildren()) {
                        BeachModel beach = beachSnapshot.getValue(BeachModel.class);
                        if (beach != null) {
                            beach.setId(beachSnapshot.getKey());
                            beachList.add(beach);
                        }
                    }
                }
                adapter.notifyDataSetChanged();
                binding.progressBar.setVisibility(View.GONE);

                if (beachList.isEmpty()) {
                    binding.tvEmptyMessage.setVisibility(View.VISIBLE);
                } else {
                    binding.tvEmptyMessage.setVisibility(View.GONE);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(BeachManagementActivity.this,
                        "Lỗi: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupListeners() {
        binding.btnBack.setOnClickListener(v -> finish());
        binding.fabAddBeach.setOnClickListener(v -> {
            Intent intent = new Intent(this, EditBeachActivity.class);
            startActivity(intent);
        });
    }

    private void editBeach(BeachModel beach) {
        Intent intent = new Intent(this, EditBeachActivity.class);
        intent.putExtra("beach", beach);
        intent.putExtra("isEdit", true);
        startActivity(intent);
    }

    private void deleteBeach(BeachModel beach) {
        DatabaseReference beachRef = database.getReference("beaches").child(beach.getId());

        beachRef.removeValue()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Đã xóa bãi biển", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBeaches();
    }
}