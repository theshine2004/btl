package com.uilover.project256.activities;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.uilover.project256.databinding.ActivityAdminInfoBinding;

import java.util.HashMap;
import java.util.Map;

public class AdminInfoActivity extends AppCompatActivity {

    private static final String FIREBASE_DATABASE_URL = "https://project256-57ce0-default-rtdb.asia-southeast1.firebasedatabase.app";

    private ActivityAdminInfoBinding binding;
    private String adminId;
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAdminInfoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        loadAdminInfo();
        setupListeners();
        setEditableFields(false);
    }

    private void loadAdminInfo() {
        SharedPreferences prefs = getSharedPreferences("AdminSession", MODE_PRIVATE);
        adminId = prefs.getString("adminId", "");
        String fullName = prefs.getString("fullName", "");
        String phone = prefs.getString("phone", "");
        String email = prefs.getString("email", "");
        String role = prefs.getString("role", "admin");

        binding.etFullName.setText(fullName);
        binding.etPhone.setText(phone);
        binding.etEmail.setText(email);

        // Set RadioButton dựa vào role
        if ("superadmin".equalsIgnoreCase(role)) {
            binding.superAdminRadioButton.setChecked(true);
        } else {
            binding.adminRadioButton.setChecked(true);
        }
    }

    private void setupListeners() {
        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnEdit.setOnClickListener(v -> {
            if (!isEditMode) {
                // Chuyển sang chế độ chỉnh sửa
                isEditMode = true;
                setEditableFields(true);
                binding.btnEdit.setText("Lưu");
                binding.btnCancel.setVisibility(View.VISIBLE);
            } else {
                // Lưu thông tin
                validateAndUpdate();
            }
        });

        binding.btnCancel.setOnClickListener(v -> {
            isEditMode = false;
            setEditableFields(false);
            binding.btnEdit.setText("Sửa");
            binding.btnCancel.setVisibility(View.GONE);
            loadAdminInfo(); // Reload dữ liệu gốc
        });
    }

    private void setEditableFields(boolean editable) {
        binding.etFullName.setEnabled(editable);
        binding.etPhone.setEnabled(editable);
        binding.etEmail.setEnabled(editable);
        binding.roleRadioGroup.setEnabled(editable);
        binding.adminRadioButton.setEnabled(editable);
        binding.superAdminRadioButton.setEnabled(editable);

        // Giữ nguyên background xám cho cả 2 trạng thái
        // Không cần đổi background
    }

    private void validateAndUpdate() {
        String fullName = binding.etFullName.getText().toString().trim();
        String phone = binding.etPhone.getText().toString().trim();
        String email = binding.etEmail.getText().toString().trim();

        if (fullName.isEmpty()) {
            binding.etFullName.setError("Vui lòng nhập họ tên");
            binding.etFullName.requestFocus();
            return;
        }

        if (phone.isEmpty()) {
            binding.etPhone.setError("Vui lòng nhập số điện thoại");
            binding.etPhone.requestFocus();
            return;
        }

        if (phone.length() < 10) {
            binding.etPhone.setError("Số điện thoại phải có ít nhất 10 số");
            binding.etPhone.requestFocus();
            return;
        }

        if (email.isEmpty()) {
            binding.etEmail.setError("Vui lòng nhập email");
            binding.etEmail.requestFocus();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.setError("Email không hợp lệ");
            binding.etEmail.requestFocus();
            return;
        }

        String role = binding.adminRadioButton.isChecked() ? "admin" : "superadmin";
        updateAdminInfo(fullName, phone, email, role);
    }

    private void updateAdminInfo(String fullName, String phone, String email, String role) {
        DatabaseReference adminRef = FirebaseDatabase.getInstance(FIREBASE_DATABASE_URL)
                .getReference("admins").child(adminId);

        Map<String, Object> updates = new HashMap<>();
        updates.put("fullName", fullName);
        updates.put("phone", phone);
        updates.put("email", email);
        updates.put("role", role);

        adminRef.updateChildren(updates)
                .addOnSuccessListener(aVoid -> {
                    // Cập nhật SharedPreferences
                    SharedPreferences prefs = getSharedPreferences("AdminSession", MODE_PRIVATE);
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.putString("fullName", fullName);
                    editor.putString("phone", phone);
                    editor.putString("email", email);
                    editor.putString("role", role);
                    editor.apply();

                    Toast.makeText(this, "Đã cập nhật thông tin", Toast.LENGTH_SHORT).show();
                    isEditMode = false;
                    setEditableFields(false);
                    binding.btnEdit.setText("Sửa");
                    binding.btnCancel.setVisibility(View.GONE);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}