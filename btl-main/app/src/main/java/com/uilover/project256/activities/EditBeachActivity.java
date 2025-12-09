package com.uilover.project256.activities;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.uilover.project256.databinding.ActivityEditBeachBinding;
import com.uilover.project256.domain.BeachModel;

import java.util.HashMap;
import java.util.Map;

public class EditBeachActivity extends AppCompatActivity {

    private static final String FIREBASE_PLACES_URL = "https://travel-app-d6e40-default-rtdb.firebaseio.com";

    private ActivityEditBeachBinding binding;
    private FirebaseDatabase database;
    private ProgressDialog progressDialog;
    private BeachModel currentBeach;
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEditBeachBinding.inflate(getLayoutInflater());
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
            binding.tvTitle.setText("Sửa bãi biển");
            binding.btnSave.setText("Cập nhật");
            currentBeach = (BeachModel) intent.getSerializableExtra("beach");
            if (currentBeach != null) {
                fillBeachData();
            }
        } else {
            binding.tvTitle.setText("Thêm bãi biển mới");
            binding.btnSave.setText("Thêm");
        }
    }

    private void fillBeachData() {
        binding.etName.setText(currentBeach.getName());
        binding.etAddressBeach.setText(currentBeach.getAddressBeach());
        binding.etAddressCity.setText(currentBeach.getAddressCity());
    }

    private void setupListeners() {
        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnSave.setOnClickListener(v -> {
            if (validateInput()) {
                if (isEditMode) {
                    updateBeach();
                } else {
                    addBeach();
                }
            }
        });
    }

    private boolean validateInput() {
        String name = binding.etName.getText().toString().trim();
        String addressBeach = binding.etAddressBeach.getText().toString().trim();
        String addressCity = binding.etAddressCity.getText().toString().trim();

        if (name.isEmpty()) {
            binding.etName.setError("Vui lòng nhập tên bãi biển");
            binding.etName.requestFocus();
            return false;
        }

        if (addressBeach.isEmpty()) {
            binding.etAddressBeach.setError("Vui lòng nhập địa chỉ bãi biển");
            binding.etAddressBeach.requestFocus();
            return false;
        }

        if (addressCity.isEmpty()) {
            binding.etAddressCity.setError("Vui lòng nhập thành phố");
            binding.etAddressCity.requestFocus();
            return false;
        }

        return true;
    }

    private void addBeach() {
        progressDialog.setMessage("Đang thêm bãi biển...");
        progressDialog.show();

        DatabaseReference beachesRef = database.getReference("beaches");
        String beachId = beachesRef.push().getKey();

        if (beachId == null) {
            progressDialog.dismiss();
            Toast.makeText(this, "Lỗi tạo ID", Toast.LENGTH_SHORT).show();
            return;
        }

        saveBeachToDatabase(beachId, false);
    }

    private void updateBeach() {
        if (currentBeach == null || currentBeach.getId() == null) {
            Toast.makeText(this, "Lỗi: Không tìm thấy thông tin bãi biển", Toast.LENGTH_SHORT).show();
            return;
        }

        progressDialog.setMessage("Đang cập nhật bãi biển...");
        progressDialog.show();

        saveBeachToDatabase(currentBeach.getId(), true);
    }

    private void saveBeachToDatabase(String beachId, boolean isUpdate) {
        Map<String, Object> beachData = new HashMap<>();

        beachData.put("id", beachId);
        beachData.put("name", binding.etName.getText().toString().trim());
        beachData.put("addressBeach", binding.etAddressBeach.getText().toString().trim());
        beachData.put("addressCity", binding.etAddressCity.getText().toString().trim());

        DatabaseReference beachRef = database.getReference("beaches").child(beachId);

        beachRef.updateChildren(beachData)
                .addOnSuccessListener(aVoid -> {
                    progressDialog.dismiss();
                    Toast.makeText(this,
                            isUpdate ? "Đã cập nhật bãi biển" : "Đã thêm bãi biển",
                            Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}