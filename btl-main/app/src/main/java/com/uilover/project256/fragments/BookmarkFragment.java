package com.uilover.project256.fragments;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.uilover.project256.adapters.PlaceAdapter;
import com.uilover.project256.databinding.FragmentBookmarkBinding;
import com.uilover.project256.domain.PlaceModel;

import java.util.ArrayList;

import static android.content.Context.MODE_PRIVATE;

public class BookmarkFragment extends Fragment {
    private static final String TAG = "BookmarkFragment";
    private static final String FIREBASE_DATABASE_URL = "https://travel-app-d6e40-default-rtdb.firebaseio.com";

    private FragmentBookmarkBinding binding;
    private FirebaseDatabase database;
    private String currentUserId;
    private PlaceAdapter adapter;
    private ArrayList<PlaceModel> favoritesList;
    private int loadedCount = 0;
    private int totalFavorites = 0;
    private boolean isLoading = false; // ✅ Prevent duplicate loads

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentBookmarkBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        database = FirebaseDatabase.getInstance(FIREBASE_DATABASE_URL);

        SharedPreferences prefs = requireActivity().getSharedPreferences("UserSession", MODE_PRIVATE);
        currentUserId = prefs.getString("userId", null);

        Log.d(TAG, "Current User ID: " + currentUserId);

        favoritesList = new ArrayList<>();
        setupRecyclerView();
        loadFavorites();
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d(TAG, "onResume - Reloading favorites");
        // ✅ Chỉ reload nếu không đang load
        if (!isLoading) {
            loadFavorites();
        }
    }

    private void setupRecyclerView() {
        binding.recyclerViewBookmark.setLayoutManager(
                new LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        );
        adapter = new PlaceAdapter(favoritesList);
        binding.recyclerViewBookmark.setAdapter(adapter);
    }

    private void loadFavorites() {
        if (isLoading) {
            Log.d(TAG, "Already loading, skipping...");
            return;
        }

        if (currentUserId == null) {
            showEmptyState("Vui lòng đăng nhập\nđể xem danh sách yêu thích");
            Log.d(TAG, "User not logged in");
            return;
        }

        isLoading = true;
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.emptyView.setVisibility(View.GONE);
        binding.recyclerViewBookmark.setVisibility(View.GONE);

        // ✅ Clear list trước khi load
        favoritesList.clear();
        adapter.notifyDataSetChanged();
        loadedCount = 0;
        totalFavorites = 0;

        DatabaseReference favRef = database.getReference("customers")
                .child(currentUserId)
                .child("favorites");

        favRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists() || snapshot.getChildrenCount() == 0) {
                    isLoading = false;
                    showEmptyState("Chưa có địa điểm yêu thích nào\n\nHãy thêm địa điểm yêu thích\nbằng cách nhấn vào icon ❤️");
                    Log.d(TAG, "No favorites found");
                    return;
                }

                totalFavorites = (int) snapshot.getChildrenCount();
                Log.d(TAG, "Found " + totalFavorites + " favorites");

                for (DataSnapshot favSnapshot : snapshot.getChildren()) {
                    String placeId = favSnapshot.getKey();
                    Log.d(TAG, "Loading place: " + placeId);
                    loadPlaceDetails(placeId);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                isLoading = false;
                showEmptyState("Lỗi tải dữ liệu:\n" + error.getMessage());
                Log.e(TAG, "Error loading favorites: " + error.getMessage());
            }
        });
    }

    private void loadPlaceDetails(String placeId) {
        DatabaseReference placeRef = database.getReference("places").child(placeId);

        placeRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                loadedCount++;

                if (snapshot.exists()) {
                    PlaceModel place = snapshot.getValue(PlaceModel.class);
                    if (place != null) {
                        // ✅ Kiểm tra xem place đã tồn tại trong list chưa (tránh duplicate)
                        boolean exists = false;
                        for (PlaceModel existingPlace : favoritesList) {
                            if (existingPlace.getId() != null && existingPlace.getId().equals(place.getId())) {
                                exists = true;
                                break;
                            }
                        }

                        if (!exists) {
                            favoritesList.add(place);
                            adapter.notifyDataSetChanged();
                            Log.d(TAG, "Loaded place: " + place.getName() + " (" + loadedCount + "/" + totalFavorites + ")");
                        } else {
                            Log.d(TAG, "Place already exists in list: " + place.getName());
                        }
                    }
                }

                checkLoadComplete();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                loadedCount++;
                Log.e(TAG, "Error loading place " + placeId + ": " + error.getMessage());
                checkLoadComplete();
            }
        });
    }

    private void checkLoadComplete() {
        if (loadedCount >= totalFavorites) {
            isLoading = false;
            binding.progressBar.setVisibility(View.GONE);

            if (favoritesList.isEmpty()) {
                showEmptyState("Không tìm thấy thông tin\ncác địa điểm yêu thích");
            } else {
                binding.recyclerViewBookmark.setVisibility(View.VISIBLE);
                binding.emptyView.setVisibility(View.GONE);
                Log.d(TAG, "Successfully loaded " + favoritesList.size() + " places");
            }
        }
    }

    private void showEmptyState(String message) {
        binding.progressBar.setVisibility(View.GONE);
        binding.recyclerViewBookmark.setVisibility(View.GONE);
        binding.emptyView.setVisibility(View.VISIBLE);
        binding.emptyView.setText(message);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}