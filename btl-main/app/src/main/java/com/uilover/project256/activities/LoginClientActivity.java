package com.uilover.project256.activities;

import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.uilover.project256.databinding.ActivityLoginClientBinding;

public class LoginClientActivity extends AppCompatActivity {
    private static final String TAG = "LoginClientActivity";
    private static final String FIREBASE_DATABASE_URL = "https://project256-57ce0-default-rtdb.asia-southeast1.firebasedatabase.app";

    ActivityLoginClientBinding binding;
    private FirebaseDatabase database;
    private DatabaseReference customersRef;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityLoginClientBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        progressDialog = new ProgressDialog(this);
        progressDialog.setCancelable(false);

        initFirebase();
        setupListeners();
    }

    private void initFirebase() {
        try {
            database = FirebaseDatabase.getInstance(FIREBASE_DATABASE_URL);
            customersRef = database.getReference("customers");

            try {
                FirebaseDatabase.getInstance(FIREBASE_DATABASE_URL).setPersistenceEnabled(true);
            } catch (Exception e) {
                Log.d(TAG, "Persistence already enabled");
            }

            Log.d(TAG, "✅ Firebase initialized");
            Log.d(TAG, "Database URL: " + database.getReference().toString());
            testConnection();
        } catch (Exception e) {
            Log.e(TAG, "❌ Firebase init error: " + e.getMessage());
            e.printStackTrace();
            Toast.makeText(this, "Lỗi khởi tạo Firebase: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void testConnection() {
        Log.d(TAG, "Testing database connection...");

        customersRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Log.d(TAG, "✅ Database connected successfully!");
                Log.d(TAG, "Number of customers: " + snapshot.getChildrenCount());

                for (DataSnapshot child : snapshot.getChildren()) {
                    String username = child.child("username").getValue(String.class);
                    Log.d(TAG, "Customer: " + username);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "❌ Connection failed: " + error.getMessage());
                Toast.makeText(LoginClientActivity.this,
                        "Lỗi kết nối: " + error.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setupListeners() {
        binding.loginBtn.setOnClickListener(v -> {
            String username = binding.usernameEditText.getText().toString().trim();
            String password = binding.passwordEditText.getText().toString().trim();

            if (username.isEmpty()) {
                binding.usernameEditText.setError("Vui lòng nhập tên đăng nhập");
                binding.usernameEditText.requestFocus();
                return;
            }

            if (password.isEmpty()) {
                binding.passwordEditText.setError("Vui lòng nhập mật khẩu");
                binding.passwordEditText.requestFocus();
                return;
            }

            loginUser(username, password);
        });

        binding.loginWithGoogleBtn.setOnClickListener(v -> {
            Toast.makeText(this, "Tính năng đang phát triển", Toast.LENGTH_SHORT).show();
        });

        binding.loginAdminBtn.setOnClickListener(v -> {
            Intent intent = new Intent(LoginClientActivity.this, LoginAdminActivity.class);
            startActivity(intent);
        });

        binding.registerBtn.setOnClickListener(v -> {
            Intent intent = new Intent(LoginClientActivity.this, RegisterClientActivity.class);
            startActivity(intent);
        });
    }

    private void loginUser(String username, String password) {
        progressDialog.setMessage("Đang đăng nhập...");
        progressDialog.show();

        Log.d(TAG, "===== LOGIN ATTEMPT =====");
        Log.d(TAG, "Username: " + username);

        customersRef.orderByChild("username").equalTo(username)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        Log.d(TAG, "Query completed. User exists: " + snapshot.exists());

                        if (snapshot.exists()) {
                            boolean loginSuccess = false;

                            for (DataSnapshot userSnapshot : snapshot.getChildren()) {
                                String storedPassword = userSnapshot.child("password").getValue(String.class);
                                String uid = userSnapshot.child("uid").getValue(String.class);
                                String fullName = userSnapshot.child("fullName").getValue(String.class);
                                String phone = userSnapshot.child("phone").getValue(String.class);
                                String dob = userSnapshot.child("dob").getValue(String.class);
                                String gender = userSnapshot.child("gender").getValue(String.class);
                                Long balance = userSnapshot.child("balance").getValue(Long.class);
                                String avatarPath = userSnapshot.child("avatarPath").getValue(String.class);

                                if (storedPassword != null && storedPassword.equals(password)) {
                                    loginSuccess = true;
                                    progressDialog.dismiss();

                                    Log.d(TAG, "✅ LOGIN SUCCESSFUL!");

                                    // ✅ LƯU USER SESSION vào SharedPreferences
                                    SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
                                    SharedPreferences.Editor editor = prefs.edit();
                                    editor.putString("userId", uid);
                                    editor.putString("username", username);
                                    editor.putString("fullName", fullName);
                                    editor.putString("phone", phone != null ? phone : "");
                                    editor.putString("dob", dob != null ? dob : "");
                                    editor.putString("gender", gender != null ? gender : "");
                                    editor.putLong("balance", balance != null ? balance : 0L);
                                    editor.putString("avatarPath", avatarPath != null ? avatarPath : "");
                                    editor.putBoolean("isLoggedIn", true);
                                    editor.apply();

                                    Log.d(TAG, "✅ User session saved: " + uid);

                                    Toast.makeText(LoginClientActivity.this,
                                            "Chào mừng " + fullName + "!",
                                            Toast.LENGTH_SHORT).show();

                                    // Chuyển đến MainActivity
                                    Intent intent = new Intent(LoginClientActivity.this, MainActivity.class);
                                    intent.putExtra("uid", uid);
                                    intent.putExtra("username", username);
                                    intent.putExtra("fullName", fullName);
                                    intent.putExtra("phone", phone != null ? phone : "");
                                    intent.putExtra("dob", dob != null ? dob : "");
                                    intent.putExtra("gender", gender != null ? gender : "");
                                    intent.putExtra("balance", balance != null ? balance : 0L);
                                    intent.putExtra("avatarPath", avatarPath != null ? avatarPath : "");
                                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                    startActivity(intent);
                                    finish();
                                    break;
                                }
                            }

                            if (!loginSuccess) {
                                progressDialog.dismiss();
                                binding.passwordEditText.setError("Mật khẩu không đúng");
                                Toast.makeText(LoginClientActivity.this,
                                        "Mật khẩu không đúng!",
                                        Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            progressDialog.dismiss();
                            binding.usernameEditText.setError("Tên đăng nhập không tồn tại");
                            Toast.makeText(LoginClientActivity.this,
                                    "Tên đăng nhập không tồn tại!",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        progressDialog.dismiss();
                        Log.e(TAG, "❌ Login error: " + error.getMessage());
                        Toast.makeText(LoginClientActivity.this,
                                "Lỗi: " + error.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }
}