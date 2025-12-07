package com.uilover.project256.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.uilover.project256.R;
import com.uilover.project256.adapters.PicListAdapter;
import com.uilover.project256.databinding.ActivityPlaceDetailBinding;
import com.uilover.project256.domain.BeachModel;
import com.uilover.project256.domain.PlaceModel;

import java.util.ArrayList;

public class PlaceDetailActivity extends AppCompatActivity {
    private static final String TAG = "PlaceDetailActivity";
    private static final String FIREBASE_DATABASE_URL = "https://travel-app-d6e40-default-rtdb.firebaseio.com";

    private ActivityPlaceDetailBinding binding;
    private PlaceModel place;
    private BeachModel beach;
    private FirebaseDatabase database;
    private String currentUserId;
    private boolean isFavorite = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityPlaceDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        database = FirebaseDatabase.getInstance(FIREBASE_DATABASE_URL);

        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        currentUserId = prefs.getString("userId", null);

        Log.d(TAG, "Current User ID: " + currentUserId);

        place = (PlaceModel) getIntent().getSerializableExtra("place");

        if (place != null) {
            Log.d(TAG, "Place ID: " + place.getId());
            Log.d(TAG, "Place Name: " + place.getName());

            loadBeachInfo();
            checkFavoriteStatus();
            initList();
            setVariable();
        } else {
            Toast.makeText(this, "Lỗi: Không tìm thấy thông tin địa điểm", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void checkFavoriteStatus() {
        if (currentUserId == null) {
            Log.d(TAG, "User not logged in, skipping favorite check");
            updateFavoriteIcon();
            return;
        }

        if (place.getId() == null) {
            Log.e(TAG, "Place ID is null");
            return;
        }

        DatabaseReference favRef = database.getReference("customers")
                .child(currentUserId)
                .child("favorites")
                .child(place.getId());

        favRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                isFavorite = snapshot.exists();
                Log.d(TAG, "Is Favorite: " + isFavorite);
                updateFavoriteIcon();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Error checking favorite status: " + error.getMessage());
            }
        });
    }

    /**
     * ✅ Hiện/ẩn trái tim đỏ overlay
     */
    private void updateFavoriteIcon() {
        if (isFavorite) {
            // Hiện trái tim đỏ đè lên
            binding.favBtnFilled.setVisibility(View.VISIBLE);
            Log.d(TAG, "Showing red heart overlay");
        } else {
            // Ẩn trái tim đỏ, chỉ hiện icon gốc
            binding.favBtnFilled.setVisibility(View.GONE);
            Log.d(TAG, "Hiding red heart overlay");
        }
    }

    private void toggleFavorite() {
        if (currentUserId == null) {
            Toast.makeText(this, "Vui lòng đăng nhập để sử dụng chức năng này", Toast.LENGTH_SHORT).show();
            Log.d(TAG, "User not logged in");
            return;
        }

        if (place.getId() == null) {
            Toast.makeText(this, "Lỗi: Không xác định được địa điểm", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "Place ID is null");
            return;
        }

        DatabaseReference favRef = database.getReference("customers")
                .child(currentUserId)
                .child("favorites")
                .child(place.getId());

        if (isFavorite) {
            Log.d(TAG, "Removing from favorites");
            favRef.removeValue()
                    .addOnSuccessListener(aVoid -> {
                        isFavorite = false;
                        updateFavoriteIcon();
                        Toast.makeText(this, "Đã xóa khỏi danh sách yêu thích", Toast.LENGTH_SHORT).show();
                        Log.d(TAG, "Successfully removed from favorites");
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        Log.e(TAG, "Failed to remove from favorites: " + e.getMessage());
                    });
        } else {
            Log.d(TAG, "Adding to favorites");
            favRef.setValue(true)
                    .addOnSuccessListener(aVoid -> {
                        isFavorite = true;
                        updateFavoriteIcon();
                        Toast.makeText(this, "Đã thêm vào danh sách yêu thích ❤️", Toast.LENGTH_SHORT).show();
                        Log.d(TAG, "Successfully added to favorites");
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        Log.e(TAG, "Failed to add to favorites: " + e.getMessage());
                    });
        }
    }

    private void loadBeachInfo() {
        if (place.getIdBeach() != null) {
            DatabaseReference beachRef = database.getReference("beaches").child(place.getIdBeach());
            beachRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        beach = snapshot.getValue(BeachModel.class);
                        if (beach != null) {
                            binding.beachNameTxt.setText(beach.getName());
                            Log.d(TAG, "Beach loaded: " + beach.getName());
                        }
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.e(TAG, "Error loading beach: " + error.getMessage());
                }
            });
        }
    }

    private void setVariable() {
        binding.titleTxt.setText(place.getName());
        binding.addressTxt.setText(place.getAddress());
        binding.bedTxt.setText(place.getBeds() + " Bed");
        binding.descriptionTxt.setText(place.getDescription());
        binding.ratingTxt.setText(place.getRating() + " Rating");
        binding.ratingBar.setRating((float) place.getRating());
        binding.typeTxt.setText(place.getTypeName());
        binding.roomsTxt.setText(place.getAvailableRooms() + "/" + place.getTotalRooms() + " Phòng");

        if (place.isGuide()) {
            binding.guideTxt.setText("Có HDV");
        } else {
            binding.guideTxt.setText("Không HDV");
        }

        if (place.isWifi()) {
            binding.wifiTxt.setText("Có Wifi");
        } else {
            binding.wifiTxt.setText("Không Wifi");
        }

        binding.backBtn.setOnClickListener(v -> finish());

        // ✅ Click vào container để toggle favorite
        binding.favContainer.setOnClickListener(v -> {
            Log.d(TAG, "Favorite button clicked");
            toggleFavorite();
        });

        binding.addressTxt.setOnClickListener(v -> openGoogleMaps());

        binding.reserveBtn.setOnClickListener(v -> {
            Toast.makeText(this, "Chức năng đặt phòng đang phát triển", Toast.LENGTH_SHORT).show();
        });
    }

    private void openGoogleMaps() {
        if (place.getAddress() != null && !place.getAddress().isEmpty()) {
            String address = place.getAddress();
            Uri gmmIntentUri = Uri.parse("geo:0,0?q=" + Uri.encode(address));

            Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
            mapIntent.setPackage("com.google.android.apps.maps");

            if (mapIntent.resolveActivity(getPackageManager()) != null) {
                startActivity(mapIntent);
                Log.d(TAG, "Opening Google Maps");
            } else {
                Uri webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=" + Uri.encode(address));
                Intent webIntent = new Intent(Intent.ACTION_VIEW, webUri);
                startActivity(webIntent);
                Log.d(TAG, "Opening Maps in browser");
            }
        } else {
            Toast.makeText(this, "Không có thông tin địa chỉ", Toast.LENGTH_SHORT).show();
        }
    }

    private void initList() {
        if (place.getImages() != null && !place.getImages().isEmpty()) {
            ArrayList<String> picList = new ArrayList<>(place.getImages());

            Glide.with(this)
                    .load(picList.get(0))
                    .into(binding.pic);

            binding.picList.setAdapter(new PicListAdapter(picList, binding.pic));
            binding.picList.setLayoutManager(
                    new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));

            Log.d(TAG, "Loaded " + picList.size() + " images");
        } else {
            Log.d(TAG, "No images available");
        }
    }
}