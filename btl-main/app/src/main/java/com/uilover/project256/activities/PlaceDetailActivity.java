package com.uilover.project256.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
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
    // ✅ QUAN TRỌNG: Đổi sang database project256-57ce0 (nơi lưu customers)
    private static final String FIREBASE_DATABASE_URL = "https://project256-57ce0-default-rtdb.asia-southeast1.firebasedatabase.app";
    // Database travel-app chỉ dùng để load places, beaches
    private static final String FIREBASE_PLACES_URL = "https://travel-app-d6e40-default-rtdb.firebaseio.com";

    private ActivityPlaceDetailBinding binding;
    private PlaceModel place;
    private BeachModel beach;
    private FirebaseDatabase customerDatabase;  // Database cho customers
    private FirebaseDatabase placesDatabase;    // Database cho places
    private String currentUserId;
    private boolean isFavorite = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityPlaceDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // ✅ Khởi tạo 2 database instances
        customerDatabase = FirebaseDatabase.getInstance(FIREBASE_DATABASE_URL);
        placesDatabase = FirebaseDatabase.getInstance(FIREBASE_PLACES_URL);

        // Lấy userId từ SharedPreferences
        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        currentUserId = prefs.getString("userId", null);

        Log.d(TAG, "============================================");
        Log.d(TAG, "Current User ID: " + currentUserId);
        Log.d(TAG, "Customer Database: " + FIREBASE_DATABASE_URL);
        Log.d(TAG, "Places Database: " + FIREBASE_PLACES_URL);
        Log.d(TAG, "============================================");

        place = (PlaceModel) getIntent().getSerializableExtra("place");

        if (place != null) {
            Log.d(TAG, "Place ID: " + place.getId());
            Log.d(TAG, "Place Name: " + place.getName());
            loadBeachInfo();
            initList();
            setVariable();
            checkFavoriteStatus();
        } else {
            Toast.makeText(this, "Lỗi: Không tìm thấy thông tin địa điểm", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void checkFavoriteStatus() {
        if (currentUserId == null) {
            Log.d(TAG, "❌ Cannot check favorite: userId is null");
            return;
        }

        if (place.getId() == null) {
            Log.d(TAG, "❌ Cannot check favorite: placeId is null");
            return;
        }

        // ✅ Dùng customerDatabase để check favorites
        DatabaseReference favoriteRef = customerDatabase.getReference("customers")
                .child(currentUserId)
                .child("favorites")
                .child(place.getId());

        String path = "customers/" + currentUserId + "/favorites/" + place.getId();
        Log.d(TAG, "🔍 Checking favorite at: " + path);
        Log.d(TAG, "🔍 Database URL: " + FIREBASE_DATABASE_URL);

        favoriteRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                isFavorite = snapshot.exists();
                Log.d(TAG, "✅ Favorite status loaded: " + isFavorite);
                Log.d(TAG, "Snapshot exists: " + snapshot.exists());
                Log.d(TAG, "Snapshot value: " + snapshot.getValue());
                updateFavoriteIcon();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "❌ Error checking favorite: " + error.getMessage());
                Log.e(TAG, "Error code: " + error.getCode());
                Log.e(TAG, "Error details: " + error.getDetails());
            }
        });
    }

    private void updateFavoriteIcon() {
        if (isFavorite) {
            // Hiển thị icon trái tim đỏ đầy với outline
            binding.favBtn.setImageResource(R.drawable.fav_icon_layered);
            Log.d(TAG, "💗 Icon changed to FILLED");
        } else {
            // Hiển thị icon trái tim rỗng
            binding.favBtn.setImageResource(R.drawable.fav_icon);
            Log.d(TAG, "🤍 Icon changed to EMPTY");
        }
    }

    private void toggleFavorite() {
        if (currentUserId == null) {
            Toast.makeText(this, "Vui lòng đăng nhập để lưu yêu thích", Toast.LENGTH_SHORT).show();
            Log.d(TAG, "❌ Cannot toggle: userId is null");
            return;
        }

        if (place.getId() == null) {
            Toast.makeText(this, "Lỗi: Không có thông tin địa điểm", Toast.LENGTH_SHORT).show();
            Log.d(TAG, "❌ Cannot toggle: placeId is null");
            return;
        }

        // ✅ Dùng customerDatabase để lưu favorites
        DatabaseReference favoriteRef = customerDatabase.getReference("customers")
                .child(currentUserId)
                .child("favorites")
                .child(place.getId());

        String path = "customers/" + currentUserId + "/favorites/" + place.getId();
        Log.d(TAG, "============================================");
        Log.d(TAG, "🔄 Toggling favorite");
        Log.d(TAG, "Database: " + FIREBASE_DATABASE_URL);
        Log.d(TAG, "Path: " + path);
        Log.d(TAG, "Current status: " + (isFavorite ? "FAVORITED" : "NOT FAVORITED"));

        if (isFavorite) {
            // Xóa khỏi favorites
            Log.d(TAG, "⏳ Removing from favorites...");
            favoriteRef.removeValue()
                    .addOnSuccessListener(aVoid -> {
                        isFavorite = false;
                        updateFavoriteIcon();
                        Log.d(TAG, "✅ Successfully REMOVED from favorites");
                        Log.d(TAG, "Path removed: " + path);
                        Log.d(TAG, "============================================");
                        Toast.makeText(this, "Đã xóa khỏi yêu thích", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "❌ Error removing favorite");
                        Log.e(TAG, "Error message: " + e.getMessage());
                        Log.e(TAG, "Error class: " + e.getClass().getName());
                        e.printStackTrace();
                        Log.d(TAG, "============================================");
                        Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        } else {
            // Thêm vào favorites với giá trị true
            Log.d(TAG, "⏳ Adding to favorites...");
            favoriteRef.setValue(true)
                    .addOnSuccessListener(aVoid -> {
                        isFavorite = true;
                        updateFavoriteIcon();
                        Log.d(TAG, "✅ Successfully ADDED to favorites");
                        Log.d(TAG, "Database: " + FIREBASE_DATABASE_URL);
                        Log.d(TAG, "Path: " + path);
                        Log.d(TAG, "Value: true");
                        Log.d(TAG, "============================================");
                        Toast.makeText(this, "Đã thêm vào yêu thích", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "❌ Error adding favorite");
                        Log.e(TAG, "Error message: " + e.getMessage());
                        Log.e(TAG, "Error class: " + e.getClass().getName());
                        e.printStackTrace();
                        Log.d(TAG, "============================================");
                        Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        }
    }

    private void loadBeachInfo() {
        if (place.getIdBeach() != null) {
            // ✅ Dùng placesDatabase để load beaches
            DatabaseReference beachRef = placesDatabase.getReference("beaches").child(place.getIdBeach());
            beachRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        beach = snapshot.getValue(BeachModel.class);
                        if (beach != null) {
                            binding.beachNameTxt.setText(beach.getName());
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

        // ✅ Đổi sang tiếng Việt
        binding.bedTxt.setText(place.getBeds() + " phòng ngủ");

        binding.descriptionTxt.setText(place.getDescription());
        binding.ratingTxt.setText(place.getRating() + " Rating");
        binding.ratingBar.setRating((float) place.getRating());

        // ✅ Type name tiếng Việt
        binding.typeTxt.setText(getTypeNameVietnamese(place.getType()));

        binding.roomsTxt.setText(place.getAvailableRooms() + "/" + place.getTotalRooms() + " Phòng");

        // ✅ Guide tiếng Việt
        if (place.isGuide()) {
            binding.guideTxt.setText("Có HDV");
        } else {
            binding.guideTxt.setText("Không HDV");
        }

        // ✅ Wifi tiếng Việt
        if (place.isWifi()) {
            binding.wifiTxt.setText("Có Wifi");
        } else {
            binding.wifiTxt.setText("Không Wifi");
        }

        binding.backBtn.setOnClickListener(v -> finish());

        // ✅ Nút favorite
        binding.favBtn.setOnClickListener(v -> toggleFavorite());

        // ✅ Click vào địa chỉ để mở Google Maps
        binding.addressTxt.setOnClickListener(v -> openGoogleMaps());

        // Nút đặt phòng
        binding.reserveBtn.setOnClickListener(v -> {
            Toast.makeText(this, "Chức năng đặt phòng đang phát triển", Toast.LENGTH_SHORT).show();
        });
    }

    // ✅ Thêm method helper để convert type sang tiếng Việt
    private String getTypeNameVietnamese(String type) {
        if (type == null) return "Khác";

        switch (type.toLowerCase()) {
            case "villa":
                return "Biệt thự";
            case "hotel":
                return "Khách sạn";
            case "apartment":
                return "Căn hộ";
            case "guesthouse":
                return "Nhà khách";
            case "beach":
                return "Bãi biển";
            case "camp":
            case "camping":
                return "Lều trại";
            default:
                return type; // Giữ nguyên nếu không match
        }
    }

    private void openGoogleMaps() {
        if (place.getAddress() != null && !place.getAddress().isEmpty()) {
            String address = place.getAddress();
            Uri gmmIntentUri = Uri.parse("geo:0,0?q=" + Uri.encode(address));

            Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
            mapIntent.setPackage("com.google.android.apps.maps");

            if (mapIntent.resolveActivity(getPackageManager()) != null) {
                startActivity(mapIntent);
            } else {
                Uri webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=" + Uri.encode(address));
                Intent webIntent = new Intent(Intent.ACTION_VIEW, webUri);
                startActivity(webIntent);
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
        }
    }
}