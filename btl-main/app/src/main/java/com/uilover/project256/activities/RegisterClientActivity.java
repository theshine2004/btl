package com.uilover.project256.activities;

import android.app.DatePickerDialog;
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
import com.uilover.project256.databinding.ActivityRegisterClientBinding;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

public class RegisterClientActivity extends AppCompatActivity {
    private static final String TAG = "RegisterClientActivity";
    private static final String FIREBASE_DATABASE_URL = "https://project256-57ce0-default-rtdb.asia-southeast1.firebasedatabase.app";

    ActivityRegisterClientBinding binding;
    private FirebaseDatabase database;
    private DatabaseReference customersRef;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityRegisterClientBinding.inflate(getLayoutInflater());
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
                Log.d(TAG, "Current customers count: " + snapshot.getChildrenCount());

                for (DataSnapshot child : snapshot.getChildren()) {
                    String username = child.child("username").getValue(String.class);
                    Log.d(TAG, "Existing customer: " + username + " (key: " + child.getKey() + ")");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "❌ Database connection failed!");
                Log.e(TAG, "Error: " + error.getMessage());

                Toast.makeText(RegisterClientActivity.this,
                        "Lỗi kết nối Firebase: " + error.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setupListeners() {
        // Back button - về LoginClientActivity
        binding.backButton.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterClientActivity.this, LoginClientActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        // DatePicker cho ngày sinh
        binding.dateOfBirthEditText.setOnClickListener(v -> showDatePicker());

        // Nút đăng ký
        binding.registerBtn.setOnClickListener(v -> validateAndRegister());
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String date = String.format("%04d-%02d-%02d", selectedYear, selectedMonth + 1, selectedDay);
                    binding.dateOfBirthEditText.setText(date);
                },
                year, month, day
        );
        datePickerDialog.show();
    }

    private void validateAndRegister() {
        String fullName = binding.fullNameEditText.getText().toString().trim();
        String phone = binding.phoneEditText.getText().toString().trim();
        String dob = binding.dateOfBirthEditText.getText().toString().trim();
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

        // 3. KIỂM TRA NGÀY SINH
        if (dob.isEmpty()) {
            binding.dateOfBirthEditText.setError("Vui lòng chọn ngày sinh");
            binding.dateOfBirthEditText.requestFocus();
            Toast.makeText(this, "Vui lòng chọn ngày sinh", Toast.LENGTH_SHORT).show();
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
        checkUsernameAndRegister(fullName, phone, dob, username, password);
    }

    private void checkUsernameAndRegister(String fullName, String phone, String dob,
                                          String username, String password) {
        progressDialog.setMessage("Đang kiểm tra tên đăng nhập...");
        progressDialog.show();

        Log.d(TAG, "===== CHECKING USERNAME IN CUSTOMERS =====");
        Log.d(TAG, "Username to check: " + username);

        // BƯỚC 1: Kiểm tra username trong CUSTOMERS
        customersRef.orderByChild("username").equalTo(username)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            // Username đã tồn tại trong CUSTOMERS
                            progressDialog.dismiss();
                            binding.usernameEditText.setError("Tên đăng nhập đã tồn tại");
                            binding.usernameEditText.requestFocus();
                            Toast.makeText(RegisterClientActivity.this,
                                    "Tên đăng nhập trùng khớp với cơ sở dữ liệu. Vui lòng nhập lại",
                                    Toast.LENGTH_LONG).show();
                            Log.d(TAG, "❌ Username exists in CUSTOMERS");
                        } else {
                            // Username không có trong customers, kiểm tra ADMINS
                            Log.d(TAG, "✅ Username not in customers, checking admins...");
                            checkUsernameInAdmins(fullName, phone, dob, username, password);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        progressDialog.dismiss();
                        Log.e(TAG, "❌ Error checking username in customers: " + error.getMessage());
                        Toast.makeText(RegisterClientActivity.this,
                                "Lỗi kiểm tra tên đăng nhập: " + error.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void checkUsernameInAdmins(String fullName, String phone, String dob,
                                       String username, String password) {
        progressDialog.setMessage("Đang kiểm tra tên đăng nhập...");

        // Kiểm tra username trong ADMINS
        DatabaseReference adminsRef = database.getReference("admins");

        adminsRef.orderByChild("username").equalTo(username)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            // Username đã tồn tại trong ADMINS
                            progressDialog.dismiss();
                            binding.usernameEditText.setError("Tên đăng nhập đã tồn tại");
                            binding.usernameEditText.requestFocus();
                            Toast.makeText(RegisterClientActivity.this,
                                    "Tên đăng nhập trùng khớp với cơ sở dữ liệu. Vui lòng nhập lại",
                                    Toast.LENGTH_LONG).show();
                            Log.d(TAG, "❌ Username exists in ADMINS");
                        } else {
                            // Username khả dụng trong cả 2 bảng, tiếp tục kiểm tra SỐ ĐIỆN THOẠI
                            Log.d(TAG, "✅ Username available in both tables, checking phone...");
                            checkPhoneNumber(fullName, phone, dob, username, password);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        progressDialog.dismiss();
                        Log.e(TAG, "❌ Error checking username in admins: " + error.getMessage());
                        Toast.makeText(RegisterClientActivity.this,
                                "Lỗi kiểm tra tên đăng nhập: " + error.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void checkPhoneNumber(String fullName, String phone, String dob,
                                  String username, String password) {
        progressDialog.setMessage("Đang kiểm tra số điện thoại...");

        // Chuẩn hóa số điện thoại người dùng nhập
        String normalizedPhone = normalizePhoneNumber(phone);
        Log.d(TAG, "===== CHECKING PHONE IN CUSTOMERS =====");
        Log.d(TAG, "Original phone: " + phone);
        Log.d(TAG, "Normalized phone: " + normalizedPhone);

        // Kiểm tra trong CUSTOMERS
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
                    Toast.makeText(RegisterClientActivity.this,
                            "Số điện thoại trùng khớp với cơ sở dữ liệu. Vui lòng nhập lại",
                            Toast.LENGTH_LONG).show();
                } else {
                    // Không có trong customers, kiểm tra ADMINS
                    Log.d(TAG, "✅ Phone not in customers, checking admins...");
                    checkPhoneInAdmins(fullName, phone, dob, username, password, normalizedPhone);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressDialog.dismiss();
                Log.e(TAG, "❌ Error checking phone in customers: " + error.getMessage());
                Toast.makeText(RegisterClientActivity.this,
                        "Lỗi kiểm tra số điện thoại: " + error.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void checkPhoneInAdmins(String fullName, String phone, String dob,
                                    String username, String password, String normalizedPhone) {
        progressDialog.setMessage("Đang kiểm tra số điện thoại...");

        // Kiểm tra trong ADMINS
        DatabaseReference adminsRef = database.getReference("admins");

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
                    Toast.makeText(RegisterClientActivity.this,
                            "Số điện thoại trùng khớp với cơ sở dữ liệu. Vui lòng nhập lại",
                            Toast.LENGTH_LONG).show();
                } else {
                    // Số điện thoại khả dụng trong cả 2 bảng - TIẾN HÀNH ĐĂNG KÝ
                    Log.d(TAG, "✅✅✅ Both username and phone available in all tables!");
                    registerUser(fullName, phone, dob, username, password);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressDialog.dismiss();
                Log.e(TAG, "❌ Error checking phone in admins: " + error.getMessage());
                Toast.makeText(RegisterClientActivity.this,
                        "Lỗi kiểm tra số điện thoại: " + error.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void registerUser(String fullName, String phone, String dob,
                              String username, String password) {
        progressDialog.setMessage("Đang tạo tài khoản...");

        String uid = "uid_" + username.toLowerCase();
        String gender = binding.maleRadioButton.isChecked() ? "Nam" : "Nữ";

        Map<String, Object> customerData = new HashMap<>();
        customerData.put("uid", uid);
        customerData.put("username", username);
        customerData.put("password", password);
        customerData.put("fullName", fullName);
        customerData.put("phone", phone);
        customerData.put("dob", dob);
        customerData.put("gender", gender);
        customerData.put("balance", 0);
        customerData.put("avatarPath", "");

        Log.d(TAG, "===== REGISTERING USER =====");
        Log.d(TAG, "UID: " + uid);
        Log.d(TAG, "Username: " + username);

        customersRef.child(uid).setValue(customerData)
                .addOnSuccessListener(aVoid -> {
                    progressDialog.dismiss();
                    Log.d(TAG, "✅✅✅ REGISTRATION SUCCESSFUL!");

                    Toast.makeText(RegisterClientActivity.this,
                            "Đăng ký thành công!\nChào mừng " + fullName,
                            Toast.LENGTH_LONG).show();

                    // Chuyển về màn hình đăng nhập
                    Intent intent = new Intent(RegisterClientActivity.this, LoginClientActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressDialog.dismiss();
                    Log.e(TAG, "❌ REGISTRATION FAILED: " + e.getMessage());
                    e.printStackTrace();

                    String errorMsg = "Đăng ký thất bại!";
                    if (e.getMessage() != null) {
                        if (e.getMessage().contains("Permission denied")) {
                            errorMsg = "Lỗi quyền truy cập Firebase!\n\nVui lòng kiểm tra Firebase Rules.";
                        } else {
                            errorMsg = "Đăng ký thất bại: " + e.getMessage();
                        }
                    }

                    Toast.makeText(RegisterClientActivity.this, errorMsg, Toast.LENGTH_LONG).show();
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
        // Regex cho phép chữ cái tiếng Việt có dấu và khoảng trắng
        String regex = "^[a-zA-ZÀÁÂÃÈÉÊÌÍÒÓÔÕÙÚĂĐĨŨƠàáâãèéêìíòóôõùúăđĩũơƯĂẠẢẤẦẨẪẬẮẰẲẴẶẸẺẼỀỀỂưăạảấầẩẫậắằẳẵặẹẻẽềềểỄỆỈỊỌỎỐỒỔỖỘỚỜỞỠỢỤỦỨỪễệỉịọỏốồổỗộớờởỡợụủứừỬỮỰỲỴÝỶỸửữựỳỵýỷỹ\\s]+$";
        return Pattern.matches(regex, fullName) && fullName.length() >= 2;
    }

    /**
     * Kiểm tra số điện thoại có hợp lệ không
     * Phải bắt đầu bằng +84 hoặc 0, theo sau là 9-10 chữ số
     */
    private boolean isValidPhone(String phone) {
        // Regex cho số điện thoại Việt Nam: +84xxxxxxxxx hoặc 0xxxxxxxxx
        String regex = "^(\\+84|0)[0-9]{9,10}$";
        return Pattern.matches(regex, phone);
    }

    /**
     * Kiểm tra mật khẩu có dễ đoán không
     * Danh sách các mật khẩu phổ biến và dễ đoán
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

        // Kiểm tra nếu toàn bộ là số hoặc toàn bộ là chữ cái giống nhau
        if (password.matches("^(\\d)\\1{7,}$")) { // Ví dụ: 11111111, 22222222
            return true;
        }

        if (password.matches("^(\\w)\\1{7,}$")) { // Ví dụ: aaaaaaaa, bbbbbbbb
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