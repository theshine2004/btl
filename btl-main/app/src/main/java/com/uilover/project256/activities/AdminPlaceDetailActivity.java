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
import com.uilover.project256.databinding.ActivityAdminPlaceDetailBinding;
import com.uilover.project256.domain.BeachModel;
import com.uilover.project256.domain.PlaceModel;

import java.util.ArrayList;

public class AdminPlaceDetailActivity extends AppCompatActivity {
    private static final String TAG = "AdminPlaceDetail";
    // ✅ Database project256-57ce0 (chứa admins và favorites)
    private static final String FIREBASE_ADMIN_URL = "https://project256-57ce0-default-rtdb.asia-southeast1.firebasedatabase.app";
    // Database travel-app (chứa places, beaches, tours)
    private static final String FIREBASE_PLACES_URL = "https://travel-app-d6e40-default-rtdb.firebaseio.com";

    private ActivityAdminPlaceDetailBinding binding;
    private PlaceModel place;
    private BeachModel beach;
    private FirebaseDatabase adminDatabase;
    private FirebaseDatabase placesDatabase;
    private String currentAdminId;
    private boolean isFavorite = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityAdminPlaceDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // ✅ Khởi tạo 2 database instances
        adminDatabase = FirebaseDatabase.getInstance(FIREBASE_ADMIN_URL);
        placesDatabase = FirebaseDatabase.getInstance(FIREBASE_PLACES_URL);

        // ✅ Lấy adminId từ AdminSession SharedPreferences
        SharedPreferences prefs = getSharedPreferences("AdminSession", MODE_PRIVATE);
        currentAdminId = prefs.getString("adminId", null);

        Log.d(TAG, "============================================");
        Log.d(TAG, "🔑 ADMIN PLACE DETAIL");
        Log.d(TAG, "Current Admin ID: " + currentAdminId);
        Log.d(TAG, "Admin Database: " + FIREBASE_ADMIN_URL);
        Log.d(TAG, "Places Database: " + FIREBASE_PLACES_URL);
        Log.d(TAG, "============================================");

        // Nhận PlaceModel từ Intent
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

    /**
     * ✅ Kiểm tra trạng thái yêu thích từ admins/{adminId}/favorites/{placeId}
     */
    private void checkFavoriteStatus() {
        if (currentAdminId == null) {
            Log.d(TAG, "❌ Cannot check favorite: adminId is null");
            return;
        }

        if (place.getId() == null) {
            Log.d(TAG, "❌ Cannot check favorite: placeId is null");
            return;
        }

        // ✅ Đường dẫn: admins/{adminId}/favorites/{placeId}
        DatabaseReference favoriteRef = adminDatabase.getReference("admins")
                .child(currentAdminId)
                .child("favorites")
                .child(place.getId());

        String path = "admins/" + currentAdminId + "/favorites/" + place.getId();
        Log.d(TAG, "🔍 Checking favorite at: " + path);
        Log.d(TAG, "🔍 Database URL: " + FIREBASE_ADMIN_URL);

        favoriteRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                isFavorite = snapshot.exists() && Boolean.TRUE.equals(snapshot.getValue(Boolean.class));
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

    /**
     * ✅ Cập nhật icon trái tim
     */
    private void updateFavoriteIcon() {
        if (isFavorite) {
            // Hiển thị icon trái tim đỏ đầy
            binding.favBtn.setImageResource(R.drawable.fav_icon_layered);
            Log.d(TAG, "💗 Icon changed to FILLED");
        } else {
            // Hiển thị icon trái tim rỗng
            binding.favBtn.setImageResource(R.drawable.fav_icon);
            Log.d(TAG, "🤍 Icon changed to EMPTY");
        }
    }

    /**
     * ✅ Toggle trạng thái yêu thích (thêm/xóa)
     */
    private void toggleFavorite() {
        if (currentAdminId == null) {
            Toast.makeText(this, "Vui lòng đăng nhập để lưu yêu thích", Toast.LENGTH_SHORT).show();
            Log.d(TAG, "❌ Cannot toggle: adminId is null");
            return;
        }

        if (place.getId() == null) {
            Toast.makeText(this, "Lỗi: Không có thông tin địa điểm", Toast.LENGTH_SHORT).show();
            Log.d(TAG, "❌ Cannot toggle: placeId is null");
            return;
        }

        // ✅ Đường dẫn: admins/{adminId}/favorites/{placeId}
        DatabaseReference favoriteRef = adminDatabase.getReference("admins")
                .child(currentAdminId)
                .child("favorites")
                .child(place.getId());

        String path = "admins/" + currentAdminId + "/favorites/" + place.getId();
        Log.d(TAG, "============================================");
        Log.d(TAG, "🔄 Toggling favorite (ADMIN)");
        Log.d(TAG, "Database: " + FIREBASE_ADMIN_URL);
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
                        Log.d(TAG, "Database: " + FIREBASE_ADMIN_URL);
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

    /**
     * ✅ Load thông tin beach từ database places
     */
    private void loadBeachInfo() {
        if (place.getIdBeach() != null) {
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

    /**
     * ✅ Thiết lập các giá trị và listeners
     */
    private void setVariable() {
        binding.titleTxt.setText(place.getName());
        binding.addressTxt.setText(place.getAddress());
        binding.bedTxt.setText(place.getBeds() + " phòng ngủ");
        binding.descriptionTxt.setText(place.getDescription());
        binding.ratingTxt.setText(place.getRating() + " Rating");
        binding.ratingBar.setRating((float) place.getRating());
        binding.typeTxt.setText(getTypeNameVietnamese(place.getType()));
        binding.roomsTxt.setText(place.getAvailableRooms() + "/" + place.getTotalRooms() + " Phòng");

        // Guide
        if (place.isGuide()) {
            binding.guideTxt.setText("Có HDV");
        } else {
            binding.guideTxt.setText("Không HDV");
        }

        // Wifi
        if (place.isWifi()) {
            binding.wifiTxt.setText("Có Wifi");
        } else {
            binding.wifiTxt.setText("Không Wifi");
        }

        // Buttons
        binding.backBtn.setOnClickListener(v -> finish());
        binding.favBtn.setOnClickListener(v -> toggleFavorite());
        binding.addressTxt.setOnClickListener(v -> openGoogleMaps());

        binding.reserveBtn.setOnClickListener(v -> {
            Toast.makeText(this, "Chức năng đặt phòng đang phát triển", Toast.LENGTH_SHORT).show();
        });
    }

    /**
     * ✅ Convert type sang tiếng Việt
     */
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
                return type;
        }
    }

    /**
     * ✅ Mở Google Maps với địa chỉ
     */
    private void openGoogleMaps() {
        if (place.getAddress() != null && !place.getAddress().isEmpty()) {
            String address = place.getAddress();
            Uri gmmIntentUri = Uri.parse("geo:0,0?q=" + Uri.encode(address));

            Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
            mapIntent.setPackage("com.google.android.apps.maps");

            if (mapIntent.resolveActivity(getPackageManager()) != null) {
                startActivity(mapIntent);
            } else {
                // Fallback to web browser
                Uri webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=" + Uri.encode(address));
                Intent webIntent = new Intent(Intent.ACTION_VIEW, webUri);
                startActivity(webIntent);
            }
        } else {
            Toast.makeText(this, "Không có thông tin địa chỉ", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * ✅ Khởi tạo RecyclerView hình ảnh
     */
    private void initList() {
        if (place.getImages() != null && !place.getImages().isEmpty()) {
            ArrayList<String> picList = new ArrayList<>(place.getImages());

            // Load hình đầu tiên vào ImageView chính
            Glide.with(this)
                    .load(picList.get(0))
                    .into(binding.pic);

            // Setup RecyclerView cho các hình còn lại
            binding.picList.setAdapter(new PicListAdapter(picList, binding.pic));
            binding.picList.setLayoutManager(
                    new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        }
    }
}