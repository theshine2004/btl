package com.uilover.project256.activities;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.uilover.project256.R;
import com.uilover.project256.databinding.ActivityEditPlaceBinding;
import com.uilover.project256.domain.PlaceModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class EditPlaceActivity extends AppCompatActivity {

    private static final String FIREBASE_PLACES_URL = "https://travel-app-d6e40-default-rtdb.firebaseio.com";
    private static final int PICK_IMAGE_REQUEST = 1;

    private ActivityEditPlaceBinding binding;
    private FirebaseDatabase database;
    private ProgressDialog progressDialog;
    private PlaceModel currentPlace;
    private boolean isEditMode = false;
    private Uri imageUri;
    private String currentImageUrl;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEditPlaceBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        database = FirebaseDatabase.getInstance(FIREBASE_PLACES_URL);
        progressDialog = new ProgressDialog(this);
        progressDialog.setCancelable(false);

        checkEditMode();
        setupListeners();
    }

    private void checkEditMode() {
        Intent intent = getIntent();
        isEditMode = intent.getBooleanExtra("isEdit", false);

        if (isEditMode) {
            binding.tvTitle.setText("Sửa địa điểm");
            binding.btnSave.setText("Cập nhật");
            currentPlace = (PlaceModel) intent.getSerializableExtra("place");
            if (currentPlace != null) {
                fillPlaceData();
            }
        } else {
            binding.tvTitle.setText("Thêm địa điểm mới");
            binding.btnSave.setText("Thêm");
        }
    }

    private void fillPlaceData() {
        binding.etName.setText(currentPlace.getName());
        binding.etAddress.setText(currentPlace.getAddress());
        binding.etRating.setText(String.valueOf(currentPlace.getRating()));
        binding.etDescription.setText(currentPlace.getDescription());
        binding.etBeds.setText(String.valueOf(currentPlace.getBeds()));
        binding.etTotalRooms.setText(String.valueOf(currentPlace.getTotalRooms()));
        binding.etAvailableRooms.setText(String.valueOf(currentPlace.getAvailableRooms()));

        // Set type
        String type = currentPlace.getType();
        if (type != null) {
            switch (type.toLowerCase()) {
                case "villa":
                    binding.rbVilla.setChecked(true);
                    break;
                case "hotel":
                    binding.rbHotel.setChecked(true);
                    break;
                case "apartment":
                    binding.rbApartment.setChecked(true);
                    break;
                case "guesthouse":
                    binding.rbGuesthouse.setChecked(true);
                    break;
                case "camp":
                    binding.rbCamp.setChecked(true);
                    break;
            }
        }

        // Set wifi
        if (currentPlace.isWifi()) {
            binding.rbWifiYes.setChecked(true);
        } else {
            binding.rbWifiNo.setChecked(true);
        }

        // Set guide
        if (currentPlace.isGuide()) {
            binding.rbGuideYes.setChecked(true);
        } else {
            binding.rbGuideNo.setChecked(true);
        }

        // Load and display current image
        if (currentPlace.getImages() != null && !currentPlace.getImages().isEmpty()) {
            currentImageUrl = currentPlace.getImages().get(0);
            Glide.with(this)
                    .load(currentImageUrl)
                    .placeholder(R.drawable.ic_launcher_background)
                    .error(R.drawable.ic_launcher_background)
                    .into(binding.imgPreview);
            binding.imgPreview.setVisibility(View.VISIBLE);
        }
    }

    private void setupListeners() {
        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnSelectImage.setOnClickListener(v -> {
            Intent intent = new Intent();
            intent.setType("image/*");
            intent.setAction(Intent.ACTION_GET_CONTENT);
            startActivityForResult(Intent.createChooser(intent, "Chọn ảnh"), PICK_IMAGE_REQUEST);
        });

        binding.btnSave.setOnClickListener(v -> {
            if (validateInput()) {
                if (isEditMode) {
                    updatePlace();
                } else {
                    addPlace();
                }
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK
                && data != null && data.getData() != null) {
            imageUri = data.getData();
            binding.imgPreview.setImageURI(imageUri);
            binding.imgPreview.setVisibility(View.VISIBLE);
        }
    }

    private boolean validateInput() {
        String name = binding.etName.getText().toString().trim();
        String address = binding.etAddress.getText().toString().trim();
        String ratingStr = binding.etRating.getText().toString().trim();
        String description = binding.etDescription.getText().toString().trim();
        String bedsStr = binding.etBeds.getText().toString().trim();
        String totalRoomsStr = binding.etTotalRooms.getText().toString().trim();
        String availableRoomsStr = binding.etAvailableRooms.getText().toString().trim();

        if (name.isEmpty()) {
            binding.etName.setError("Vui lòng nhập tên place");
            binding.etName.requestFocus();
            return false;
        }

        if (address.isEmpty()) {
            binding.etAddress.setError("Vui lòng nhập địa chỉ");
            binding.etAddress.requestFocus();
            return false;
        }

        if (ratingStr.isEmpty()) {
            binding.etRating.setError("Vui lòng nhập đánh giá");
            binding.etRating.requestFocus();
            return false;
        }

        try {
            double rating = Double.parseDouble(ratingStr);
            if (rating < 0 || rating > 5) {
                binding.etRating.setError("Đánh giá phải từ 0.0 đến 5.0");
                binding.etRating.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            binding.etRating.setError("Đánh giá không hợp lệ");
            binding.etRating.requestFocus();
            return false;
        }

        if (description.isEmpty()) {
            binding.etDescription.setError("Vui lòng nhập mô tả");
            binding.etDescription.requestFocus();
            return false;
        }

        if (bedsStr.isEmpty()) {
            binding.etBeds.setError("Vui lòng nhập số lượng giường");
            binding.etBeds.requestFocus();
            return false;
        }

        if (totalRoomsStr.isEmpty()) {
            binding.etTotalRooms.setError("Vui lòng nhập tổng số phòng");
            binding.etTotalRooms.requestFocus();
            return false;
        }

        if (availableRoomsStr.isEmpty()) {
            binding.etAvailableRooms.setError("Vui lòng nhập số phòng còn lại");
            binding.etAvailableRooms.requestFocus();
            return false;
        }

        try {
            int availableRooms = Integer.parseInt(availableRoomsStr);
            int totalRooms = Integer.parseInt(totalRoomsStr);
            if (availableRooms > totalRooms) {
                binding.etAvailableRooms.setError("Số phòng còn lại không được lớn hơn tổng số phòng");
                binding.etAvailableRooms.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Số phòng không hợp lệ", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (binding.rgType.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Vui lòng chọn loại địa điểm", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private void addPlace() {
        progressDialog.setMessage("Đang thêm địa điểm...");
        progressDialog.show();

        DatabaseReference placesRef = database.getReference("places");
        String placeId = placesRef.push().getKey();

        if (placeId == null) {
            progressDialog.dismiss();
            Toast.makeText(this, "Lỗi tạo ID", Toast.LENGTH_SHORT).show();
            return;
        }

        if (imageUri != null) {
            uploadImageAndSavePlace(placeId, false);
        } else {
            savePlaceToDatabase(placeId, null, false);
        }
    }

    private void updatePlace() {
        if (currentPlace == null || currentPlace.getId() == null) {
            Toast.makeText(this, "Lỗi: Không tìm thấy thông tin place", Toast.LENGTH_SHORT).show();
            return;
        }

        progressDialog.setMessage("Đang cập nhật địa điểm...");
        progressDialog.show();

        if (imageUri != null) {
            // Upload new image
            uploadImageAndSavePlace(currentPlace.getId(), true);
        } else {
            // Keep existing image
            savePlaceToDatabase(currentPlace.getId(), currentImageUrl, true);
        }
    }

    private void uploadImageAndSavePlace(String placeId, boolean isUpdate) {
        StorageReference storageRef = FirebaseStorage.getInstance()
                .getReference("places/" + placeId + "_" + System.currentTimeMillis() + ".jpg");

        storageRef.putFile(imageUri)
                .addOnSuccessListener(taskSnapshot -> {
                    storageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                        String imageUrl = uri.toString();
                        savePlaceToDatabase(placeId, imageUrl, isUpdate);
                    }).addOnFailureListener(e -> {
                        progressDialog.dismiss();
                        Toast.makeText(this, "Lỗi lấy URL ảnh: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
                })
                .addOnFailureListener(e -> {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Lỗi upload ảnh: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void savePlaceToDatabase(String placeId, String imageUrl, boolean isUpdate) {
        Map<String, Object> placeData = new HashMap<>();

        // Basic info
        placeData.put("id", placeId);
        placeData.put("name", binding.etName.getText().toString().trim());
        placeData.put("address", binding.etAddress.getText().toString().trim());
        placeData.put("rating", Double.parseDouble(binding.etRating.getText().toString().trim()));
        placeData.put("description", binding.etDescription.getText().toString().trim());
        placeData.put("beds", Integer.parseInt(binding.etBeds.getText().toString().trim()));
        placeData.put("totalRooms", Integer.parseInt(binding.etTotalRooms.getText().toString().trim()));
        placeData.put("availableRooms", Integer.parseInt(binding.etAvailableRooms.getText().toString().trim()));

        // Type - Convert Vietnamese to English code
        int selectedTypeId = binding.rgType.getCheckedRadioButtonId();
        RadioButton rbType = findViewById(selectedTypeId);
        String typeText = rbType.getText().toString();
        String type = convertTypeToCode(typeText);
        placeData.put("type", type);

        // Wifi
        placeData.put("wifi", binding.rbWifiYes.isChecked());

        // Guide
        placeData.put("guide", binding.rbGuideYes.isChecked());

        // Images
        if (imageUrl != null) {
            ArrayList<String> images = new ArrayList<>();
            images.add(imageUrl);
            placeData.put("images", images);

            ArrayList<String> idImages = new ArrayList<>();
            idImages.add(placeId + "_0");
            placeData.put("idImages", idImages);
        } else if (isUpdate && currentPlace != null && currentPlace.getImages() != null) {
            // Keep existing images
            placeData.put("images", currentPlace.getImages());
            if (currentPlace.getIdImages() != null) {
                placeData.put("idImages", currentPlace.getIdImages());
            }
        }

        // IdBeach - keep existing or set default
        if (isUpdate && currentPlace != null && currentPlace.getIdBeach() != null) {
            placeData.put("idBeach", currentPlace.getIdBeach());
        } else {
            // Set default beach ID or you can let admin select
            placeData.put("idBeach", "beach_default");
        }

        // Save to Firebase
        DatabaseReference placeRef = database.getReference("places").child(placeId);

        placeRef.updateChildren(placeData)
                .addOnSuccessListener(aVoid -> {
                    progressDialog.dismiss();
                    Toast.makeText(this,
                            isUpdate ? "Đã cập nhật địa điểm" : "Đã thêm địa điểm",
                            Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private String convertTypeToCode(String typeText) {
        switch (typeText) {
            case "Biệt thự":
                return "villa";
            case "Khách sạn":
                return "hotel";
            case "Căn hộ":
                return "apartment";
            case "Nhà khách":
                return "guesthouse";
            case "Lều trại":
                return "camp";
            default:
                return "hotel"; // Default
        }
    }
}