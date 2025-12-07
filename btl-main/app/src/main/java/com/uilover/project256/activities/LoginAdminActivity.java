package com.uilover.project256.activities;

import android.app.ProgressDialog;
import android.content.Intent;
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
import com.uilover.project256.databinding.ActivityLoginAdminBinding;

public class LoginAdminActivity extends AppCompatActivity {
    private static final String TAG = "LoginAdminActivity";
    private static final String FIREBASE_DATABASE_URL = "https://project256-57ce0-default-rtdb.asia-southeast1.firebasedatabase.app";

    ActivityLoginAdminBinding binding;
    private FirebaseDatabase database;
    private DatabaseReference adminsRef;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityLoginAdminBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        progressDialog = new ProgressDialog(this);
        progressDialog.setCancelable(false);

        initFirebase();
        setupListeners();
    }

    private void initFirebase() {
        try {
            database = FirebaseDatabase.getInstance(FIREBASE_DATABASE_URL);
            adminsRef = database.getReference("admins");

            try {
                FirebaseDatabase.getInstance(FIREBASE_DATABASE_URL).setPersistenceEnabled(true);
            } catch (Exception e) {
                Log.d(TAG, "Persistence already enabled");
            }

            Log.d(TAG, "✅ Firebase initialized for Admin login");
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

        adminsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Log.d(TAG, "✅ Database connected successfully!");
                Log.d(TAG, "Number of admins: " + snapshot.getChildrenCount());

                for (DataSnapshot child : snapshot.getChildren()) {
                    String username = child.child("username").getValue(String.class);
                    Log.d(TAG, "Admin: " + username);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "❌ Connection failed: " + error.getMessage());
                Toast.makeText(LoginAdminActivity.this,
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

            loginAdmin(username, password);
        });

        binding.registerAdminBtn.setOnClickListener(v -> {
            Intent intent = new Intent(LoginAdminActivity.this, RegisterAdminActivity.class);
            startActivity(intent);
        });
    }

    private void loginAdmin(String username, String password) {
        progressDialog.setMessage("Đang đăng nhập...");
        progressDialog.show();

        Log.d(TAG, "===== ADMIN LOGIN ATTEMPT =====");
        Log.d(TAG, "Username: " + username);

        adminsRef.orderByChild("username").equalTo(username)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        Log.d(TAG, "Query completed. Admin exists: " + snapshot.exists());

                        if (snapshot.exists()) {
                            boolean loginSuccess = false;

                            for (DataSnapshot adminSnapshot : snapshot.getChildren()) {
                                String storedPassword = adminSnapshot.child("password").getValue(String.class);
                                String id = adminSnapshot.child("id").getValue(String.class);
                                String fullName = adminSnapshot.child("fullName").getValue(String.class);
                                String phone = adminSnapshot.child("phone").getValue(String.class);
                                String email = adminSnapshot.child("email").getValue(String.class);
                                String role = adminSnapshot.child("role").getValue(String.class);
                                String createdAt = adminSnapshot.child("createdAt").getValue(String.class);

                                if (storedPassword != null && storedPassword.equals(password)) {
                                    loginSuccess = true;
                                    progressDialog.dismiss();

                                    Log.d(TAG, "✅ ADMIN LOGIN SUCCESSFUL!");
                                    Toast.makeText(LoginAdminActivity.this,
                                            "Chào mừng Admin " + fullName + "!",
                                            Toast.LENGTH_SHORT).show();

                                    // TODO: Chuyển đến màn hình admin dashboard
                                    // Hiện tại chỉ hiển thị thông tin
                                    Toast.makeText(LoginAdminActivity.this,
                                            "Đăng nhập thành công với quyền: " + role,
                                            Toast.LENGTH_LONG).show();

                                    // Bạn có thể tạo AdminDashboardActivity sau này
                                    // Intent intent = new Intent(LoginAdminActivity.this, AdminDashboardActivity.class);
                                    // intent.putExtra("adminId", id);
                                    // intent.putExtra("username", username);
                                    // intent.putExtra("fullName", fullName);
                                    // intent.putExtra("email", email);
                                    // intent.putExtra("role", role);
                                    // startActivity(intent);
                                    // finish();
                                    break;
                                }
                            }

                            if (!loginSuccess) {
                                progressDialog.dismiss();
                                binding.passwordEditText.setError("Mật khẩu không đúng");
                                Toast.makeText(LoginAdminActivity.this,
                                        "Mật khẩu không đúng!",
                                        Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            progressDialog.dismiss();
                            binding.usernameEditText.setError("Tên đăng nhập không tồn tại");
                            Toast.makeText(LoginAdminActivity.this,
                                    "Tên đăng nhập admin không tồn tại!",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        progressDialog.dismiss();
                        Log.e(TAG, "❌ Login error: " + error.getMessage());
                        Toast.makeText(LoginAdminActivity.this,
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