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
import com.uilover.project256.databinding.ActivityChangeUsernameBinding;

import java.util.HashMap;
import java.util.Map;

public class ChangeUsernameActivity extends AppCompatActivity {

    private static final String TAG = "ChangeUsernameActivity";
    private static final String FIREBASE_DATABASE_URL = "https://project256-57ce0-default-rtdb.asia-southeast1.firebasedatabase.app";

    private ActivityChangeUsernameBinding binding;
    private ProgressDialog progressDialog;
    private String userId;
    private String currentUsername;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityChangeUsernameBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        progressDialog = new ProgressDialog(this);
        progressDialog.setCancelable(false);

        loadCurrentUsername();
        setupListeners();
    }

    private void loadCurrentUsername() {
        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        userId = prefs.getString("userId", "");
        currentUsername = prefs.getString("username", "");

        binding.tvCurrentUsername.setText("Tên đăng nhập hiện tại: " + currentUsername);
    }

    private void setupListeners() {
        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnChangeUsername.setOnClickListener(v -> validateAndChangeUsername());
    }

    private void validateAndChangeUsername() {
        String newUsername = binding.etNewUsername.getText().toString().trim();

        if (newUsername.isEmpty()) {
            binding.etNewUsername.setError("Vui lòng nhập tên đăng nhập mới");
            binding.etNewUsername.requestFocus();
            Toast.makeText(this, "Vui lòng nhập tên đăng nhập mới", Toast.LENGTH_SHORT).show();
            return;
        }

        if (newUsername.length() < 4) {
            binding.etNewUsername.setError("Tên đăng nhập phải có ít nhất 4 ký tự");
            binding.etNewUsername.requestFocus();
            Toast.makeText(this, "Tên đăng nhập không hợp lệ", Toast.LENGTH_SHORT).show();
            return;
        }

        if (newUsername.equals(currentUsername)) {
            binding.etNewUsername.setError("Tên đăng nhập mới trùng với tên hiện tại");
            binding.etNewUsername.requestFocus();
            Toast.makeText(this, "Vui lòng chọn tên đăng nhập khác", Toast.LENGTH_SHORT).show();
            return;
        }

        checkUsernameAndUpdate(newUsername);
    }

    private void checkUsernameAndUpdate(String newUsername) {
        progressDialog.setMessage("Đang kiểm tra tên đăng nhập...");
        progressDialog.show();

        DatabaseReference customersRef = FirebaseDatabase.getInstance(FIREBASE_DATABASE_URL)
                .getReference("customers");

        // Kiểm tra trong customers
        customersRef.orderByChild("username").equalTo(newUsername)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            progressDialog.dismiss();
                            binding.etNewUsername.setError("Tên đăng nhập đã tồn tại");
                            binding.etNewUsername.requestFocus();
                            Toast.makeText(ChangeUsernameActivity.this,
                                    "Tên đăng nhập trùng với cơ sở dữ liệu. Vui lòng nhập lại",
                                    Toast.LENGTH_LONG).show();
                        } else {
                            // Kiểm tra trong admins
                            checkUsernameInAdmins(newUsername);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        progressDialog.dismiss();
                        Toast.makeText(ChangeUsernameActivity.this,
                                "Lỗi: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void checkUsernameInAdmins(String newUsername) {
        DatabaseReference adminsRef = FirebaseDatabase.getInstance(FIREBASE_DATABASE_URL)
                .getReference("admins");

        adminsRef.orderByChild("username").equalTo(newUsername)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            progressDialog.dismiss();
                            binding.etNewUsername.setError("Tên đăng nhập đã tồn tại");
                            binding.etNewUsername.requestFocus();
                            Toast.makeText(ChangeUsernameActivity.this,
                                    "Tên đăng nhập trùng với cơ sở dữ liệu. Vui lòng nhập lại",
                                    Toast.LENGTH_LONG).show();
                        } else {
                            // Username available, update
                            updateUsername(newUsername);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        progressDialog.dismiss();
                        Toast.makeText(ChangeUsernameActivity.this,
                                "Lỗi: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void updateUsername(String newUsername) {
        progressDialog.setMessage("Đang cập nhật...");

        DatabaseReference userRef = FirebaseDatabase.getInstance(FIREBASE_DATABASE_URL)
                .getReference("customers").child(userId);

        Map<String, Object> updates = new HashMap<>();
        updates.put("username", newUsername);

        userRef.updateChildren(updates)
                .addOnSuccessListener(aVoid -> {
                    progressDialog.dismiss();

                    // Cập nhật SharedPreferences
                    SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.putString("username", newUsername);
                    editor.apply();

                    Toast.makeText(this, "Đổi tên đăng nhập thành công", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Lỗi cập nhật: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Error updating username", e);
                });
    }
}