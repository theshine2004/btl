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
import com.uilover.project256.adapters.PlaceManagementAdapter;
import com.uilover.project256.databinding.ActivityPlaceManagementBinding;
import com.uilover.project256.domain.PlaceModel;

import java.util.ArrayList;

public class PlaceManagementActivity extends AppCompatActivity {

    private static final String FIREBASE_PLACES_URL = "https://travel-app-d6e40-default-rtdb.firebaseio.com";

    private ActivityPlaceManagementBinding binding;
    private ArrayList<PlaceModel> placeList;
    private PlaceManagementAdapter adapter;
    private FirebaseDatabase database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPlaceManagementBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        database = FirebaseDatabase.getInstance(FIREBASE_PLACES_URL);

        setupRecyclerView();
        loadPlaces();
        setupListeners();
    }

    private void setupRecyclerView() {
        placeList = new ArrayList<>();

        // Tạo anonymous class implement interface
        adapter = new PlaceManagementAdapter(placeList, new PlaceManagementAdapter.OnPlaceActionListener() {
            @Override
            public void onEdit(PlaceModel place) {
                editPlace(place);
            }

            @Override
            public void onDelete(PlaceModel place) {
                deletePlace(place);
            }
        });

        binding.recyclerViewPlaces.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewPlaces.setAdapter(adapter);
    }

    private void loadPlaces() {
        binding.progressBar.setVisibility(View.VISIBLE);
        DatabaseReference placesRef = database.getReference("places");

        placesRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                placeList.clear();
                if (snapshot.exists()) {
                    for (DataSnapshot placeSnapshot : snapshot.getChildren()) {
                        PlaceModel place = placeSnapshot.getValue(PlaceModel.class);
                        if (place != null) {
                            place.setId(placeSnapshot.getKey());
                            placeList.add(place);
                        }
                    }
                }
                adapter.notifyDataSetChanged();
                binding.progressBar.setVisibility(View.GONE);

                if (placeList.isEmpty()) {
                    binding.tvEmptyMessage.setVisibility(View.VISIBLE);
                } else {
                    binding.tvEmptyMessage.setVisibility(View.GONE);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(PlaceManagementActivity.this,
                        "Lỗi: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupListeners() {
        binding.btnBack.setOnClickListener(v -> finish());
        binding.fabAddPlace.setOnClickListener(v -> {
            Intent intent = new Intent(this, EditPlaceActivity.class);
            startActivity(intent);
        });
    }

    private void editPlace(PlaceModel place) {
        Intent intent = new Intent(this, EditPlaceActivity.class);
        intent.putExtra("place", place);
        intent.putExtra("isEdit", true);
        startActivity(intent);
    }

    private void deletePlace(PlaceModel place) {
        DatabaseReference placeRef = database.getReference("places").child(place.getId());

        placeRef.removeValue()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Đã xóa địa điểm", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadPlaces();
    }
}