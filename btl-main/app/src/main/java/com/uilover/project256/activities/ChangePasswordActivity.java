package com.uilover.project256.activities;

import android.app.ProgressDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.uilover.project256.databinding.ActivityChangePasswordBinding;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

public class ChangePasswordActivity extends AppCompatActivity {

    private static final String TAG = "ChangePasswordActivity";
    private static final String FIREBASE_DATABASE_URL = "https://project256-57ce0-default-rtdb.asia-southeast1.firebasedatabase.app";

    private ActivityChangePasswordBinding binding;
    private ProgressDialog progressDialog;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityChangePasswordBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        progressDialog = new ProgressDialog(this);
        progressDialog.setCancelable(false);

        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        userId = prefs.getString("userId", "");

        setupListeners();
    }

    private void setupListeners() {
        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnChangePassword.setOnClickListener(v -> validateAndChangePassword());
    }

    private void validateAndChangePassword() {
        String oldPassword = binding.etOldPassword.getText().toString();
        String newPassword = binding.etNewPassword.getText().toString();
        String confirmPassword = binding.etConfirmPassword.getText().toString();

        // Validate old password
        if (oldPassword.isEmpty()) {
            binding.etOldPassword.setError("Vui lòng nhập mật khẩu cũ");
            binding.etOldPassword.requestFocus();
            Toast.makeText(this, "Vui lòng nhập mật khẩu cũ", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate new password
        if (newPassword.isEmpty()) {
            binding.etNewPassword.setError("Vui lòng nhập mật khẩu mới");
            binding.etNewPassword.requestFocus();
            Toast.makeText(this, "Vui lòng nhập mật khẩu mới", Toast.LENGTH_SHORT).show();
            return;
        }

        if (newPassword.length() < 8) {
            binding.etNewPassword.setError("Mật khẩu phải có ít nhất 8 ký tự");
            binding.etNewPassword.requestFocus();
            Toast.makeText(this, "Mật khẩu không đủ 8 ký tự", Toast.LENGTH_LONG).show();
            return;
        }

        if (isWeakPassword(newPassword)) {
            binding.etNewPassword.setError("Mật khẩu quá dễ đoán");
            binding.etNewPassword.requestFocus();
            Toast.makeText(this, "Mật khẩu dễ đoán (ví dụ: 12345678). Vui lòng chọn mật khẩu khác", Toast.LENGTH_LONG).show();
            return;
        }

        // Validate confirm password
        if (confirmPassword.isEmpty()) {
            binding.etConfirmPassword.setError("Vui lòng xác nhận mật khẩu");
            binding.etConfirmPassword.requestFocus();
            Toast.makeText(this, "Vui lòng xác nhận mật khẩu", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            binding.etConfirmPassword.setError("Mật khẩu xác nhận không khớp");
            binding.etConfirmPassword.requestFocus();
            Toast.makeText(this, "Mật khẩu mới và xác nhận mật khẩu mới không trùng khớp nhau", Toast.LENGTH_LONG).show();
            return;
        }

        verifyOldPasswordAndUpdate(oldPassword, newPassword);
    }

    private void verifyOldPasswordAndUpdate(String oldPassword, String newPassword) {
        progressDialog.setMessage("Đang kiểm tra mật khẩu...");
        progressDialog.show();

        DatabaseReference userRef = FirebaseDatabase.getInstance(FIREBASE_DATABASE_URL)
                .getReference("customers").child(userId);

        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String storedPassword = snapshot.child("password").getValue(String.class);

                    if (storedPassword != null && storedPassword.equals(oldPassword)) {
                        // Old password correct, update to new password
                        updatePassword(newPassword);
                    } else {
                        progressDialog.dismiss();
                        binding.etOldPassword.setError("Mật khẩu cũ không đúng");
                        binding.etOldPassword.requestFocus();
                        Toast.makeText(ChangePasswordActivity.this,
                                "Nhập mật khẩu cũ không trùng khớp với mật khẩu đã đăng ký trước đó",
                                Toast.LENGTH_LONG).show();
                    }
                } else {
                    progressDialog.dismiss();
                    Toast.makeText(ChangePasswordActivity.this,
                            "Không tìm thấy thông tin người dùng", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressDialog.dismiss();
                Toast.makeText(ChangePasswordActivity.this,
                        "Lỗi: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updatePassword(String newPassword) {
        progressDialog.setMessage("Đang cập nhật mật khẩu...");

        DatabaseReference userRef = FirebaseDatabase.getInstance(FIREBASE_DATABASE_URL)
                .getReference("customers").child(userId);

        Map<String, Object> updates = new HashMap<>();
        updates.put("password", newPassword);

        userRef.updateChildren(updates)
                .addOnSuccessListener(aVoid -> {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Đổi mật khẩu thành công", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Lỗi cập nhật: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Error updating password", e);
                });
    }

    private boolean isWeakPassword(String password) {
        String[] weakPasswords = {
                "12345678", "123456789", "1234567890",
                "password", "password123", "password12345678",
                "qwerty123", "qwertyuiop", "qwerty12345678",
                "abc12345", "abc123456", "abcd1234", "abcdefgh",
                "11111111", "00000000", "88888888",
                "iloveyou", "letmein", "welcome123"
        };

        String lowerPassword = password.toLowerCase();
        for (String weak : weakPasswords) {
            if (lowerPassword.equals(weak)) {
                return true;
            }
        }

        if (password.matches("^(\\d)\\1{7,}$")) {
            return true;
        }

        if (password.matches("^(\\w)\\1{7,}$")) {
            return true;
        }

        return false;
    }
}