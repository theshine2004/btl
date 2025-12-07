package com.uilover.project256.activities;

import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.uilover.project256.databinding.ActivityCustomerInfoBinding;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

public class CustomerInfoActivity extends AppCompatActivity {

    private static final String TAG = "CustomerInfoActivity";
    private static final String FIREBASE_DATABASE_URL = "https://project256-57ce0-default-rtdb.asia-southeast1.firebasedatabase.app";

    private ActivityCustomerInfoBinding binding;
    private ProgressDialog progressDialog;
    private String userId;
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCustomerInfoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        progressDialog = new ProgressDialog(this);
        progressDialog.setCancelable(false);

        loadUserInfo();
        setupListeners();
    }

    private void loadUserInfo() {
        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        userId = prefs.getString("userId", "");
        String fullName = prefs.getString("fullName", "");
        String phone = prefs.getString("phone", "");
        String dob = prefs.getString("dob", "");
        String gender = prefs.getString("gender", "");

        binding.etFullName.setText(fullName);
        binding.etPhone.setText(phone);
        binding.etDob.setText(dob);

        if (gender.equals("Nam")) {
            binding.rbMale.setChecked(true);
        } else if (gender.equals("Nữ")) {
            binding.rbFemale.setChecked(true);
        }

        setEditableFields(false);
    }

    private void setupListeners() {
        binding.btnBack.setOnClickListener(v -> finish());

        binding.etDob.setOnClickListener(v -> {
            if (isEditMode) {
                showDatePicker();
            }
        });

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
            loadUserInfo(); // Reload dữ liệu gốc
        });
    }

    private void setEditableFields(boolean editable) {
        binding.etFullName.setEnabled(editable);
        binding.etPhone.setEnabled(editable);
        binding.etDob.setEnabled(editable);
        binding.rbMale.setEnabled(editable);
        binding.rbFemale.setEnabled(editable);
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
                    binding.etDob.setText(date);
                },
                year, month, day
        );
        datePickerDialog.show();
    }

    private void validateAndUpdate() {
        String fullName = binding.etFullName.getText().toString().trim();
        String phone = binding.etPhone.getText().toString().trim();
        String dob = binding.etDob.getText().toString().trim();
        String gender = binding.rbMale.isChecked() ? "Nam" : "Nữ";

        // Validate họ tên
        if (fullName.isEmpty()) {
            binding.etFullName.setError("Vui lòng nhập họ và tên");
            binding.etFullName.requestFocus();
            Toast.makeText(this, "Vui lòng nhập họ và tên", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isValidFullName(fullName)) {
            binding.etFullName.setError("Họ và tên không hợp lệ. Chỉ được chứa chữ cái và khoảng trắng");
            binding.etFullName.requestFocus();
            Toast.makeText(this, "Họ và tên không đúng định dạng", Toast.LENGTH_LONG).show();
            return;
        }

        // Validate số điện thoại
        if (phone.isEmpty()) {
            binding.etPhone.setError("Vui lòng nhập số điện thoại");
            binding.etPhone.requestFocus();
            Toast.makeText(this, "Vui lòng nhập số điện thoại", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isValidPhone(phone)) {
            binding.etPhone.setError("Số điện thoại không đúng định dạng");
            binding.etPhone.requestFocus();
            Toast.makeText(this, "Số điện thoại không đúng định dạng", Toast.LENGTH_LONG).show();
            return;
        }

        if (dob.isEmpty()) {
            binding.etDob.setError("Vui lòng chọn ngày sinh");
            Toast.makeText(this, "Vui lòng chọn ngày sinh", Toast.LENGTH_SHORT).show();
            return;
        }

        updateUserInfo(fullName, phone, dob, gender);
    }

    private void updateUserInfo(String fullName, String phone, String dob, String gender) {
        progressDialog.setMessage("Đang cập nhật thông tin...");
        progressDialog.show();

        DatabaseReference userRef = FirebaseDatabase.getInstance(FIREBASE_DATABASE_URL)
                .getReference("customers").child(userId);

        Map<String, Object> updates = new HashMap<>();
        updates.put("fullName", fullName);
        updates.put("phone", phone);
        updates.put("dob", dob);
        updates.put("gender", gender);

        userRef.updateChildren(updates)
                .addOnSuccessListener(aVoid -> {
                    progressDialog.dismiss();

                    // Cập nhật SharedPreferences
                    SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.putString("fullName", fullName);
                    editor.putString("phone", phone);
                    editor.putString("dob", dob);
                    editor.putString("gender", gender);
                    editor.apply();

                    Toast.makeText(this, "Cập nhật thông tin thành công", Toast.LENGTH_SHORT).show();

                    isEditMode = false;
                    setEditableFields(false);
                    binding.btnEdit.setText("Sửa");
                    binding.btnCancel.setVisibility(View.GONE);
                })
                .addOnFailureListener(e -> {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Lỗi cập nhật: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Error updating user info", e);
                });
    }

    private boolean isValidFullName(String fullName) {
        String regex = "^[a-zA-ZÀÁÂÃÈÉÊÌÍÒÓÔÕÙÚĂĐĨŨƠàáâãèéêìíòóôõùúăđĩũơƯĂẠẢẤẦẨẪẬẮẰẲẴẶẸẺẼỀỀỂưăạảấầẩẫậắằẳẵặẹẻẽềềểỄỆỈỊỌỎỐỒỔỖỘỚỜỞỠỢỤỦỨỪễệỉịọỏốồổỗộớờởỡợụủứừỬỮỰỲỴÝỶỸửữựỳỵýỷỹ\\s]+$";
        return Pattern.matches(regex, fullName) && fullName.length() >= 2;
    }

    private boolean isValidPhone(String phone) {
        String regex = "^(\\+84|0)[0-9]{9,10}$";
        return Pattern.matches(regex, phone);
    }
}