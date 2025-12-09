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
import com.uilover.project256.databinding.ActivityRegisterAdminBinding;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

public class RegisterAdminActivity extends AppCompatActivity {
    private static final String TAG = "RegisterAdminActivity";
    private static final String FIREBASE_DATABASE_URL = "https://project256-57ce0-default-rtdb.asia-southeast1.firebasedatabase.app";

    ActivityRegisterAdminBinding binding;
    private FirebaseDatabase database;
    private DatabaseReference adminsRef;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityRegisterAdminBinding.inflate(getLayoutInflater());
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

            Log.d(TAG, "✅ Firebase initialized for Admin registration");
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
                Log.d(TAG, "Current admins count: " + snapshot.getChildrenCount());

                for (DataSnapshot child : snapshot.getChildren()) {
                    String username = child.child("username").getValue(String.class);
                    Log.d(TAG, "Existing admin: " + username + " (key: " + child.getKey() + ")");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "❌ Database connection failed!");
                Log.e(TAG, "Error: " + error.getMessage());
                Toast.makeText(RegisterAdminActivity.this,
                        "Lỗi kết nối Firebase: " + error.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setupListeners() {
        // Back button - về LoginAdminActivity
        binding.backButton.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterAdminActivity.this, LoginAdminActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        binding.registerBtn.setOnClickListener(v -> validateAndRegister());
    }

    private void validateAndRegister() {
        String fullName = binding.fullNameEditText.getText().toString().trim();
        String phone = binding.phoneEditText.getText().toString().trim();
        String email = binding.emailEditText.getText().toString().trim();
        String username = binding.usernameEditText.getText().toString().trim();
        String password = binding.passwordEditText.getText().toString();
        String confirmPassword = binding.confirmPasswordEditText.getText().toString();

        // 1. KIỂM TRA HỌ VÀ TÊN
        if (fullName.isEmpty()) {
            binding.fullNameEditText.setError("Vui lòng nhập họ và tên");
            binding.fullNameEditText.requestFocus();
            Toast.makeText(this, "Vui lòng nhập họ và tên", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isValidFullName(fullName)) {
            binding.fullNameEditText.setError("Họ và tên không hợp lệ. Chỉ được chứa chữ cái và khoảng trắng");
            binding.fullNameEditText.requestFocus();
            Toast.makeText(this, "Họ và tên không đúng định dạng", Toast.LENGTH_LONG).show();
            return;
        }

        // 2. KIỂM TRA SỐ ĐIỆN THOẠI
        if (phone.isEmpty()) {
            binding.phoneEditText.setError("Vui lòng nhập số điện thoại");
            binding.phoneEditText.requestFocus();
            Toast.makeText(this, "Vui lòng nhập số điện thoại", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isValidPhone(phone)) {
            binding.phoneEditText.setError("Số điện thoại không đúng định dạng (phải bắt đầu bằng +84 hoặc 0 và có 10-11 chữ số)");
            binding.phoneEditText.requestFocus();
            Toast.makeText(this, "Số điện thoại không đúng định dạng", Toast.LENGTH_LONG).show();
            return;
        }

        // 3. KIỂM TRA EMAIL
        if (email.isEmpty()) {
            binding.emailEditText.setError("Vui lòng nhập email");
            binding.emailEditText.requestFocus();
            Toast.makeText(this, "Vui lòng nhập email", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isValidEmail(email)) {
            binding.emailEditText.setError("Email không đúng định dạng");
            binding.emailEditText.requestFocus();
            Toast.makeText(this, "Email không đúng định dạng", Toast.LENGTH_LONG).show();
            return;
        }

        // 4. KIỂM TRA TÊN ĐĂNG NHẬP
        if (username.isEmpty()) {
            binding.usernameEditText.setError("Vui lòng nhập tên đăng nhập");
            binding.usernameEditText.requestFocus();
            Toast.makeText(this, "Vui lòng nhập tên đăng nhập", Toast.LENGTH_SHORT).show();
            return;
        }

        if (username.length() < 4) {
            binding.usernameEditText.setError("Tên đăng nhập phải có ít nhất 4 ký tự");
            binding.usernameEditText.requestFocus();
            Toast.makeText(this, "Tên đăng nhập phải có ít nhất 4 ký tự", Toast.LENGTH_SHORT).show();
            return;
        }

        // 5. KIỂM TRA MẬT KHẨU - PHẢI TỐI THIỂU 8 KÝ TỰ
        if (password.isEmpty()) {
            binding.passwordEditText.setError("Vui lòng nhập mật khẩu");
            binding.passwordEditText.requestFocus();
            Toast.makeText(this, "Vui lòng nhập mật khẩu", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 8) {
            binding.passwordEditText.setError("Mật khẩu phải có ít nhất 8 ký tự");
            binding.passwordEditText.requestFocus();
            Toast.makeText(this, "Mật khẩu không đủ 8 ký tự", Toast.LENGTH_LONG).show();
            return;
        }

        // 6. KIỂM TRA MẬT KHẨU DỄ ĐOÁN
        if (isWeakPassword(password)) {
            binding.passwordEditText.setError("Mật khẩu quá dễ đoán. Vui lòng chọn mật khẩu phức tạp hơn");
            binding.passwordEditText.requestFocus();
            Toast.makeText(this, "Mật khẩu dễ đoán (ví dụ: 12345678). Vui lòng chọn mật khẩu khác", Toast.LENGTH_LONG).show();
            return;
        }

        // 7. KIỂM TRA XÁC NHẬN MẬT KHẨU
        if (confirmPassword.isEmpty()) {
            binding.confirmPasswordEditText.setError("Vui lòng xác nhận mật khẩu");
            binding.confirmPasswordEditText.requestFocus();
            Toast.makeText(this, "Vui lòng xác nhận mật khẩu", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirmPassword)) {
            binding.confirmPasswordEditText.setError("Mật khẩu xác nhận không khớp");
            binding.confirmPasswordEditText.requestFocus();
            Toast.makeText(this, "Mục xác nhận mật khẩu không khớp với Mật khẩu", Toast.LENGTH_LONG).show();
            return;
        }

        // Tất cả validation đã pass, kiểm tra username và phone trong cả 2 bảng
        checkUsernameAndRegister(fullName, phone, email, username, password);
    }

    private void checkUsernameAndRegister(String fullName, String phone, String email,
                                          String username, String password) {
        progressDialog.setMessage("Đang kiểm tra tên đăng nhập...");
        progressDialog.show();

        Log.d(TAG, "===== CHECKING USERNAME IN ADMINS =====");
        Log.d(TAG, "Username to check: " + username);

        // BƯỚC 1: Kiểm tra username trong ADMINS
        adminsRef.orderByChild("username").equalTo(username)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            // Username đã tồn tại trong ADMINS
                            progressDialog.dismiss();
                            binding.usernameEditText.setError("Tên đăng nhập đã tồn tại");
                            binding.usernameEditText.requestFocus();
                            Toast.makeText(RegisterAdminActivity.this,
                                    "Tên đăng nhập trùng khớp với cơ sở dữ liệu. Vui lòng nhập lại",
                                    Toast.LENGTH_LONG).show();
                            Log.d(TAG, "❌ Username exists in ADMINS");
                        } else {
                            // Username không có trong admins, kiểm tra CUSTOMERS
                            Log.d(TAG, "✅ Username not in admins, checking customers...");
                            checkUsernameInCustomers(fullName, phone, email, username, password);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        progressDialog.dismiss();
                        Log.e(TAG, "❌ Error checking username in admins: " + error.getMessage());
                        Toast.makeText(RegisterAdminActivity.this,
                                "Lỗi kiểm tra tên đăng nhập: " + error.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void checkUsernameInCustomers(String fullName, String phone, String email,
                                          String username, String password) {
        progressDialog.setMessage("Đang kiểm tra tên đăng nhập...");

        // Kiểm tra username trong CUSTOMERS
        DatabaseReference customersRef = database.getReference("customers");

        customersRef.orderByChild("username").equalTo(username)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            // Username đã tồn tại trong CUSTOMERS
                            progressDialog.dismiss();
                            binding.usernameEditText.setError("Tên đăng nhập đã tồn tại");
                            binding.usernameEditText.requestFocus();
                            Toast.makeText(RegisterAdminActivity.this,
                                    "Tên đăng nhập trùng khớp với cơ sở dữ liệu. Vui lòng nhập lại",
                                    Toast.LENGTH_LONG).show();
                            Log.d(TAG, "❌ Username exists in CUSTOMERS");
                        } else {
                            // Username khả dụng trong cả 2 bảng, tiếp tục kiểm tra SỐ ĐIỆN THOẠI
                            Log.d(TAG, "✅ Username available in both tables, checking phone...");
                            checkPhoneNumber(fullName, phone, email, username, password);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        progressDialog.dismiss();
                        Log.e(TAG, "❌ Error checking username in customers: " + error.getMessage());
                        Toast.makeText(RegisterAdminActivity.this,
                                "Lỗi kiểm tra tên đăng nhập: " + error.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void checkPhoneNumber(String fullName, String phone, String email,
                                  String username, String password) {
        progressDialog.setMessage("Đang kiểm tra số điện thoại...");

        // Chuẩn hóa số điện thoại người dùng nhập
        String normalizedPhone = normalizePhoneNumber(phone);
        Log.d(TAG, "===== CHECKING PHONE IN ADMINS =====");
        Log.d(TAG, "Original phone: " + phone);
        Log.d(TAG, "Normalized phone: " + normalizedPhone);

        // Kiểm tra trong ADMINS
        adminsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                boolean phoneExistsInAdmins = false;

                // Duyệt qua tất cả admins
                for (DataSnapshot adminSnapshot : snapshot.getChildren()) {
                    String existingPhone = adminSnapshot.child("phone").getValue(String.class);

                    if (existingPhone != null) {
                        String normalizedExistingPhone = normalizePhoneNumber(existingPhone);

                        if (normalizedExistingPhone.equals(normalizedPhone)) {
                            phoneExistsInAdmins = true;
                            Log.d(TAG, "❌ Phone found in ADMINS: " + existingPhone);
                            break;
                        }
                    }
                }

                if (phoneExistsInAdmins) {
                    // Số điện thoại đã tồn tại trong ADMINS
                    progressDialog.dismiss();
                    binding.phoneEditText.setError("Số điện thoại đã được đăng ký");
                    binding.phoneEditText.requestFocus();
                    Toast.makeText(RegisterAdminActivity.this,
                            "Số điện thoại trùng khớp với cơ sở dữ liệu. Vui lòng nhập lại",
                            Toast.LENGTH_LONG).show();
                } else {
                    // Không có trong admins, kiểm tra CUSTOMERS
                    Log.d(TAG, "✅ Phone not in admins, checking customers...");
                    checkPhoneInCustomers(fullName, phone, email, username, password, normalizedPhone);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressDialog.dismiss();
                Log.e(TAG, "❌ Error checking phone in admins: " + error.getMessage());
                Toast.makeText(RegisterAdminActivity.this,
                        "Lỗi kiểm tra số điện thoại: " + error.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void checkPhoneInCustomers(String fullName, String phone, String email,
                                       String username, String password, String normalizedPhone) {
        progressDialog.setMessage("Đang kiểm tra số điện thoại...");

        // Kiểm tra trong CUSTOMERS
        DatabaseReference customersRef = database.getReference("customers");

        customersRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                boolean phoneExistsInCustomers = false;

                // Duyệt qua tất cả customers
                for (DataSnapshot customerSnapshot : snapshot.getChildren()) {
                    String existingPhone = customerSnapshot.child("phone").getValue(String.class);

                    if (existingPhone != null) {
                        String normalizedExistingPhone = normalizePhoneNumber(existingPhone);

                        if (normalizedExistingPhone.equals(normalizedPhone)) {
                            phoneExistsInCustomers = true;
                            Log.d(TAG, "❌ Phone found in CUSTOMERS: " + existingPhone);
                            break;
                        }
                    }
                }

                if (phoneExistsInCustomers) {
                    // Số điện thoại đã tồn tại trong CUSTOMERS
                    progressDialog.dismiss();
                    binding.phoneEditText.setError("Số điện thoại đã được đăng ký");
                    binding.phoneEditText.requestFocus();
                    Toast.makeText(RegisterAdminActivity.this,
                            "Số điện thoại trùng khớp với cơ sở dữ liệu. Vui lòng nhập lại",
                            Toast.LENGTH_LONG).show();
                } else {
                    // Số điện thoại khả dụng trong cả 2 bảng - TIẾN HÀNH ĐĂNG KÝ
                    Log.d(TAG, "✅✅✅ Both username and phone available in all tables!");
                    registerAdmin(fullName, phone, email, username, password);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressDialog.dismiss();
                Log.e(TAG, "❌ Error checking phone in customers: " + error.getMessage());
                Toast.makeText(RegisterAdminActivity.this,
                        "Lỗi kiểm tra số điện thoại: " + error.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void registerAdmin(String fullName, String phone, String email,
                               String username, String password) {
        progressDialog.setMessage("Đang tạo tài khoản admin...");

        String id = "admin_" + username.toLowerCase();

        // Lấy vai trò từ RadioGroup
        String role = binding.adminRadioButton.isChecked() ? "admin" : "superadmin";

        // Lấy ngày hiện tại
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String createdAt = sdf.format(new Date());

        Map<String, Object> adminData = new HashMap<>();
        adminData.put("id", id);
        adminData.put("username", username);
        adminData.put("password", password);
        adminData.put("fullName", fullName);
        adminData.put("phone", phone);
        adminData.put("email", email);
        adminData.put("role", role);
        adminData.put("createdAt", createdAt);

        Log.d(TAG, "===== REGISTERING ADMIN =====");
        Log.d(TAG, "ID: " + id);
        Log.d(TAG, "Username: " + username);
        Log.d(TAG, "Email: " + email);
        Log.d(TAG, "Role: " + role);

        adminsRef.child(id).setValue(adminData)
                .addOnSuccessListener(aVoid -> {
                    progressDialog.dismiss();
                    Log.d(TAG, "✅✅✅ ADMIN REGISTRATION SUCCESSFUL!");

                    Toast.makeText(RegisterAdminActivity.this,
                            "Đăng ký admin thành công!\nChào mừng " + fullName + " với vai trò " + role,
                            Toast.LENGTH_LONG).show();

                    // Chuyển về màn hình đăng nhập admin
                    Intent intent = new Intent(RegisterAdminActivity.this, LoginAdminActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressDialog.dismiss();
                    Log.e(TAG, "❌ ADMIN REGISTRATION FAILED: " + e.getMessage());
                    e.printStackTrace();

                    String errorMsg = "Đăng ký thất bại!";
                    if (e.getMessage() != null) {
                        if (e.getMessage().contains("Permission denied")) {
                            errorMsg = "Lỗi quyền truy cập Firebase!\n\nVui lòng kiểm tra Firebase Rules.";
                        } else {
                            errorMsg = "Đăng ký thất bại: " + e.getMessage();
                        }
                    }

                    Toast.makeText(RegisterAdminActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                });
    }

    /**
     * Chuẩn hóa số điện thoại về dạng +84xxxxxxxxx
     * Chuyển đổi: 0123456789 -> +84123456789
     */
    private String normalizePhoneNumber(String phone) {
        if (phone.startsWith("0")) {
            return "+84" + phone.substring(1);
        }
        return phone;
    }

    /**
     * Kiểm tra họ và tên có hợp lệ không
     * Chỉ chấp nhận chữ cái (bao gồm tiếng Việt có dấu) và khoảng trắng
     */
    private boolean isValidFullName(String fullName) {
        String regex = "^[a-zA-ZÀÁÂÃÈÉÊÌÍÒÓÔÕÙÚĂĐĨŨƠàáâãèéêìíòóôõùúăđĩũơƯĂẠẢẤẦẨẪẬẮẰẲẴẶẸẺẼỀỀỂưăạảấầẩẫậắằẳẵặẹẻẽềềểỄỆỈỊỌỎỐỒỔỖỘỚỜỞỠỢỤỦỨỪễệỉịọỏốồổỗộớờởỡợụủứừỬỮỰỲỴÝỶỸửữựỳỵýỷỹ\\s]+$";
        return Pattern.matches(regex, fullName) && fullName.length() >= 2;
    }

    /**
     * Kiểm tra số điện thoại có hợp lệ không
     * Phải bắt đầu bằng +84 hoặc 0, theo sau là 9-10 chữ số
     */
    private boolean isValidPhone(String phone) {
        String regex = "^(\\+84|0)[0-9]{9,10}$";
        return Pattern.matches(regex, phone);
    }

    /**
     * Kiểm tra email có hợp lệ không
     */
    private boolean isValidEmail(String email) {
        String regex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
        return Pattern.matches(regex, email);
    }

    /**
     * Kiểm tra mật khẩu có dễ đoán không
     */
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

        // Kiểm tra nếu toàn bộ là số hoặc chữ cái giống nhau
        if (password.matches("^(\\d)\\1{7,}$")) {
            return true;
        }

        if (password.matches("^(\\w)\\1{7,}$")) {
            return true;
        }

        return false;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }
}