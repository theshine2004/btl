package com.uilover.project256.activities;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.uilover.project256.R;
import com.uilover.project256.adapters.CategoryAdapters;
import com.uilover.project256.adapters.PlaceAdapter;
import com.uilover.project256.adapters.PopularAdapter;
import com.uilover.project256.databinding.ActivityMainBinding;
import com.uilover.project256.domain.CategoryModel;
import com.uilover.project256.domain.ItemModel;
import com.uilover.project256.domain.PlaceModel;
import com.uilover.project256.fragments.BookmarkFragment;
import com.uilover.project256.fragments.ProfileFragment;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    private static final String FIREBASE_DATABASE_URL = "https://travel-app-d6e40-default-rtdb.firebaseio.com";

    private FirebaseDatabase database;
    private ActivityMainBinding binding;
    private boolean showingPlaces = true;
    private Fragment currentFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());

        database = FirebaseDatabase.getInstance(FIREBASE_DATABASE_URL);

        EdgeToEdge.enable(this);
        setContentView(binding.getRoot());

        loadUserProfile();
        initCategory();
        initPlaces();
        setupToggleButton();
        setupBottomNavigation();
    }

    /**
     * ✅ Load thông tin user từ SharedPreferences và hiển thị
     */
    private void loadUserProfile() {
        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        String fullName = prefs.getString("fullName", "User");
        String avatarPath = prefs.getString("avatarPath", "");
        boolean isLoggedIn = prefs.getBoolean("isLoggedIn", false);

        if (isLoggedIn && fullName != null && !fullName.isEmpty()) {
            // Hiển thị tên
            binding.textView3.setText("Hi, " + fullName);
        } else {
            // Chưa đăng nhập
            binding.textView3.setText("Hi, Guest");
        }

        // Load avatar
        if (avatarPath != null && !avatarPath.isEmpty() && !avatarPath.equals("local/path/avatar_uid_sample123.png")) {
            // Nếu có URL hợp lệ, dùng Glide load
            Glide.with(this)
                    .load(avatarPath)
                    .placeholder(R.drawable.user_1)
                    .error(R.drawable.user_1)
                    .circleCrop()
                    .into(binding.imageView);
        } else {
            // Dùng ảnh mặc định
            binding.imageView.setImageResource(R.drawable.user_1);
        }
    }

    private void setupBottomNavigation() {
        binding.chipNavigationBar.setOnItemSelectedListener(i -> {
            Fragment fragment = null;

            if (i == R.id.home) {
                binding.scrollView2.setVisibility(View.VISIBLE);
                if (currentFragment != null) {
                    getSupportFragmentManager().beginTransaction()
                            .remove(currentFragment)
                            .commit();
                    currentFragment = null;
                }
            } else if (i == R.id.explorer) {
                binding.scrollView2.setVisibility(View.GONE);
                Toast.makeText(this, "Explorer đang phát triển", Toast.LENGTH_SHORT).show();
            } else if (i == R.id.bookmark) {
                binding.scrollView2.setVisibility(View.GONE);
                fragment = new BookmarkFragment();
            } else if (i == R.id.profile) {
                binding.scrollView2.setVisibility(View.GONE);
                fragment = new ProfileFragment();
            }

            if (fragment != null) {
                currentFragment = fragment;
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, fragment)
                        .commit();
            }
        });
    }

    private void setupToggleButton() {
        binding.textView7.setOnClickListener(v -> {
            showingPlaces = !showingPlaces;
            if (showingPlaces) {
                binding.textView6.setText("Places & Beaches");
                binding.textView7.setText("See Tours");
                initPlaces();
            } else {
                binding.textView6.setText("Popular Tours");
                binding.textView7.setText("See Places");
                initPopularTours();
            }
        });
    }

    private void initPlaces() {
        DatabaseReference placesRef = database.getReference("places");
        binding.progressBarPopular.setVisibility(View.VISIBLE);
        ArrayList<PlaceModel> list = new ArrayList<>();

        placesRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    for (DataSnapshot placeSnapshot : snapshot.getChildren()) {
                        PlaceModel place = placeSnapshot.getValue(PlaceModel.class);
                        if (place != null) {
                            list.add(place);
                        }
                    }
                }
                if (!list.isEmpty()) {
                    binding.recyclerViewPopular.setLayoutManager(
                            new LinearLayoutManager(MainActivity.this, LinearLayoutManager.VERTICAL, false)
                    );
                    RecyclerView.Adapter adapter = new PlaceAdapter(list);
                    binding.recyclerViewPopular.setAdapter(adapter);
                } else {
                    Toast.makeText(MainActivity.this, "Không có dữ liệu Places", Toast.LENGTH_SHORT).show();
                }
                binding.progressBarPopular.setVisibility(View.GONE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                binding.progressBarPopular.setVisibility(View.GONE);
                Toast.makeText(MainActivity.this, "Lỗi tải Places: " + error.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void initPopularTours() {
        DatabaseReference myref = database.getReference("popularTours");
        binding.progressBarPopular.setVisibility(View.VISIBLE);
        ArrayList<ItemModel> list = new ArrayList<>();

        myref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    for (DataSnapshot issue : snapshot.getChildren()) {
                        ItemModel item = issue.getValue(ItemModel.class);
                        if (item != null) {
                            list.add(item);
                        }
                    }
                }
                if (!list.isEmpty()) {
                    binding.recyclerViewPopular.setLayoutManager(
                            new LinearLayoutManager(MainActivity.this, LinearLayoutManager.VERTICAL, false)
                    );
                    RecyclerView.Adapter adapter = new PopularAdapter(list);
                    binding.recyclerViewPopular.setAdapter(adapter);
                } else {
                    Toast.makeText(MainActivity.this, "Không có dữ liệu Tours", Toast.LENGTH_SHORT).show();
                }
                binding.progressBarPopular.setVisibility(View.GONE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                binding.progressBarPopular.setVisibility(View.GONE);
                Toast.makeText(MainActivity.this, "Lỗi tải Tours: " + error.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void initCategory() {
        DatabaseReference myref = database.getReference("categories");
        binding.progressBarCategory.setVisibility(View.VISIBLE);

        ArrayList<CategoryModel> list = new ArrayList<>();
        myref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    for (DataSnapshot issue : snapshot.getChildren()) {
                        CategoryModel category = issue.getValue(CategoryModel.class);
                        if (category != null) {
                            list.add(category);
                        }
                    }
                    if (!list.isEmpty()) {
                        binding.recyclerViewCategory.setLayoutManager(
                                new GridLayoutManager(MainActivity.this, 4)
                        );
                        RecyclerView.Adapter adapter = new CategoryAdapters(list);
                        binding.recyclerViewCategory.setAdapter(adapter);
                    }
                }
                binding.progressBarCategory.setVisibility(View.GONE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                binding.progressBarCategory.setVisibility(View.GONE);
                Toast.makeText(MainActivity.this, "Lỗi tải Categories: " + error.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}