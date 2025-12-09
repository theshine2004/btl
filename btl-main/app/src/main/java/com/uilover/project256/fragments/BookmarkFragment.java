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
    // ✅ Đổi sang database project256-57ce0 (nơi lưu customers và favorites)
    private static final String FIREBASE_CUSTOMER_URL = "https://project256-57ce0-default-rtdb.asia-southeast1.firebasedatabase.app";
    // Database travel-app chỉ dùng để load place details
    private static final String FIREBASE_PLACES_URL = "https://travel-app-d6e40-default-rtdb.firebaseio.com";

    private FragmentBookmarkBinding binding;
    private FirebaseDatabase customerDatabase;
    private FirebaseDatabase placesDatabase;
    private String currentUserId;
    private PlaceAdapter adapter;
    private ArrayList<PlaceModel> favoritesList;
    private int loadedCount = 0;
    private int totalFavorites = 0;
    private boolean isLoading = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentBookmarkBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // ✅ Khởi tạo 2 database instances
        customerDatabase = FirebaseDatabase.getInstance(FIREBASE_CUSTOMER_URL);
        placesDatabase = FirebaseDatabase.getInstance(FIREBASE_PLACES_URL);

        SharedPreferences prefs = requireActivity().getSharedPreferences("UserSession", MODE_PRIVATE);
        currentUserId = prefs.getString("userId", null);

        Log.d(TAG, "============================================");
        Log.d(TAG, "Current User ID: " + currentUserId);
        Log.d(TAG, "Customer Database: " + FIREBASE_CUSTOMER_URL);
        Log.d(TAG, "Places Database: " + FIREBASE_PLACES_URL);
        Log.d(TAG, "============================================");

        favoritesList = new ArrayList<>();
        setupRecyclerView();
        loadFavorites();
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d(TAG, "onResume - Reloading favorites");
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

        favoritesList.clear();
        loadedCount = 0;
        adapter.notifyDataSetChanged();

        // ✅ Load favorites từ customerDatabase
        DatabaseReference favoritesRef = customerDatabase.getReference("customers")
                .child(currentUserId)
                .child("favorites");

        Log.d(TAG, "🔍 Loading favorites from: customers/" + currentUserId + "/favorites");
        Log.d(TAG, "Database: " + FIREBASE_CUSTOMER_URL);

        favoritesRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Log.d(TAG, "✅ Favorites snapshot received");
                Log.d(TAG, "Exists: " + snapshot.exists());
                Log.d(TAG, "Children count: " + snapshot.getChildrenCount());

                if (!snapshot.exists() || snapshot.getChildrenCount() == 0) {
                    isLoading = false;
                    binding.progressBar.setVisibility(View.GONE);
                    showEmptyState("Chưa có địa điểm yêu thích nào");
                    Log.d(TAG, "No favorites found");
                    return;
                }

                totalFavorites = (int) snapshot.getChildrenCount();
                Log.d(TAG, "Total favorites: " + totalFavorites);

                for (DataSnapshot favoriteSnapshot : snapshot.getChildren()) {
                    String placeId = favoriteSnapshot.getKey();
                    Boolean isFavorite = favoriteSnapshot.getValue(Boolean.class);

                    Log.d(TAG, "Found favorite: " + placeId + " = " + isFavorite);

                    if (isFavorite != null && isFavorite) {
                        loadPlaceDetails(placeId);
                    } else {
                        totalFavorites--;
                    }
                }

                if (totalFavorites == 0) {
                    isLoading = false;
                    binding.progressBar.setVisibility(View.GONE);
                    showEmptyState("Chưa có địa điểm yêu thích nào");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                isLoading = false;
                binding.progressBar.setVisibility(View.GONE);
                Log.e(TAG, "❌ Error loading favorites: " + error.getMessage());
                showEmptyState("Lỗi: " + error.getMessage());
            }
        });
    }

    private void loadPlaceDetails(String placeId) {
        // ✅ Load place details từ placesDatabase
        DatabaseReference placeRef = placesDatabase.getReference("places").child(placeId);

        Log.d(TAG, "📍 Loading place details for: " + placeId);
        Log.d(TAG, "From database: " + FIREBASE_PLACES_URL);

        placeRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    PlaceModel place = snapshot.getValue(PlaceModel.class);
                    if (place != null) {
                        Log.d(TAG, "✅ Place loaded: " + place.getName());
                        favoritesList.add(place);
                        loadedCount++;

                        adapter.notifyDataSetChanged();
                        binding.recyclerViewBookmark.setVisibility(View.VISIBLE);

                        if (loadedCount >= totalFavorites) {
                            isLoading = false;
                            binding.progressBar.setVisibility(View.GONE);
                            Log.d(TAG, "✅ All favorites loaded: " + loadedCount + "/" + totalFavorites);
                        }
                    }
                } else {
                    Log.d(TAG, "⚠️ Place not found: " + placeId);
                    loadedCount++;
                    if (loadedCount >= totalFavorites) {
                        isLoading = false;
                        binding.progressBar.setVisibility(View.GONE);
                        if (favoritesList.isEmpty()) {
                            showEmptyState("Không tìm thấy thông tin địa điểm");
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "❌ Error loading place: " + error.getMessage());
                loadedCount++;
                if (loadedCount >= totalFavorites) {
                    isLoading = false;
                    binding.progressBar.setVisibility(View.GONE);
                    if (favoritesList.isEmpty()) {
                        showEmptyState("Lỗi tải dữ liệu");
                    }
                }
            }
        });
    }

    private void showEmptyState(String message) {
        binding.emptyView.setVisibility(View.VISIBLE);
        binding.emptyView.setText(message);
        binding.recyclerViewBookmark.setVisibility(View.GONE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}