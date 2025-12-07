package com.uilover.project256.fragments;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.uilover.project256.R;
import com.uilover.project256.activities.ChangePasswordActivity;
import com.uilover.project256.activities.ChangeUsernameActivity;
import com.uilover.project256.activities.CustomerInfoActivity;
import com.uilover.project256.activities.LoginClientActivity;

import static android.content.Context.MODE_PRIVATE;

public class ProfileFragment extends Fragment {

    private static final String FIREBASE_DATABASE_URL = "https://project256-57ce0-default-rtdb.asia-southeast1.firebasedatabase.app";

    private ImageView imgAvatar;
    private TextView tvFullName;
    private String userId;
    private String username;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        initViews(view);
        loadUserData();
        setupListeners(view);

        return view;
    }

    private void initViews(View view) {
        imgAvatar = view.findViewById(R.id.imgAvatar);
        tvFullName = view.findViewById(R.id.tvFullName);
    }

    private void loadUserData() {
        SharedPreferences prefs = requireActivity().getSharedPreferences("UserSession", MODE_PRIVATE);
        userId = prefs.getString("userId", "");
        username = prefs.getString("username", "");
        String fullName = prefs.getString("fullName", "User");
        String avatarPath = prefs.getString("avatarPath", "");

        tvFullName.setText(fullName);

        // Load avatar
        if (avatarPath != null && !avatarPath.isEmpty() &&
                (avatarPath.startsWith("http://") || avatarPath.startsWith("https://"))) {
            Glide.with(this)
                    .load(avatarPath)
                    .placeholder(R.drawable.user_1)
                    .error(R.drawable.user_1)
                    .circleCrop()
                    .into(imgAvatar);
        } else {
            Glide.with(this)
                    .load(R.drawable.user_1)
                    .circleCrop()
                    .into(imgAvatar);
        }
    }

    private void setupListeners(View view) {
        // Thông tin khách hàng
        view.findViewById(R.id.btnCustomerInfo).setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), CustomerInfoActivity.class);
            startActivity(intent);
        });

        // Đổi tên đăng nhập
        view.findViewById(R.id.btnChangeUsername).setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), ChangeUsernameActivity.class);
            startActivity(intent);
        });

        // Đổi mật khẩu
        view.findViewById(R.id.btnChangePassword).setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), ChangePasswordActivity.class);
            startActivity(intent);
        });

        // Xem phòng đã đặt (tạm thời)
        view.findViewById(R.id.btnViewBookings).setOnClickListener(v -> {
            Toast.makeText(getContext(), "Tính năng đang phát triển", Toast.LENGTH_SHORT).show();
        });

        // Xóa tài khoản
        view.findViewById(R.id.btnDeleteAccount).setOnClickListener(v -> showDeleteAccountDialog());

        // Đăng xuất
        view.findViewById(R.id.btnLogout).setOnClickListener(v -> showLogoutDialog());
    }

    private void showDeleteAccountDialog() {
        // Tạo custom dialog view
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_confirm_delete, null);

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        Button btnYes = dialogView.findViewById(R.id.btnYes);
        Button btnNo = dialogView.findViewById(R.id.btnNo);

        // Nút "Có" - màu xám
        btnYes.setOnClickListener(v -> {
            dialog.dismiss();
            showDeleteAccountConfirmation();
        });

        // Nút "Không" - màu xanh
        btnNo.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void showDeleteAccountConfirmation() {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_delete_account, null);

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        EditText etUsername = dialogView.findViewById(R.id.etUsernameDelete);
        EditText etPassword = dialogView.findViewById(R.id.etPasswordDelete);
        Button btnDelete = dialogView.findViewById(R.id.btnConfirmDelete);

        btnDelete.setOnClickListener(v -> {
            String inputUsername = etUsername.getText().toString().trim();
            String inputPassword = etPassword.getText().toString().trim();

            if (inputUsername.isEmpty() || inputPassword.isEmpty()) {
                Toast.makeText(getContext(), "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                return;
            }

            verifyAndDeleteAccount(inputUsername, inputPassword, dialog);
        });

        dialog.show();
    }

    private void verifyAndDeleteAccount(String inputUsername, String inputPassword, AlertDialog dialog) {
        SharedPreferences prefs = requireActivity().getSharedPreferences("UserSession", MODE_PRIVATE);
        String savedUsername = prefs.getString("username", "");

        DatabaseReference customersRef = FirebaseDatabase.getInstance(FIREBASE_DATABASE_URL)
                .getReference("customers");

        customersRef.orderByChild("username").equalTo(savedUsername)
                .addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull com.google.firebase.database.DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            for (com.google.firebase.database.DataSnapshot userSnapshot : snapshot.getChildren()) {
                                String storedPassword = userSnapshot.child("password").getValue(String.class);

                                if (inputUsername.equals(savedUsername) && inputPassword.equals(storedPassword)) {
                                    // Xóa tài khoản
                                    userSnapshot.getRef().removeValue()
                                            .addOnSuccessListener(aVoid -> {
                                                Toast.makeText(getContext(), "Tài khoản đã được xóa", Toast.LENGTH_SHORT).show();

                                                // Xóa session và chuyển về login
                                                SharedPreferences.Editor editor = prefs.edit();
                                                editor.clear();
                                                editor.apply();

                                                Intent intent = new Intent(getActivity(), LoginClientActivity.class);
                                                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                                startActivity(intent);

                                                dialog.dismiss();
                                            })
                                            .addOnFailureListener(e -> {
                                                Toast.makeText(getContext(), "Lỗi khi xóa tài khoản", Toast.LENGTH_SHORT).show();
                                            });
                                } else {
                                    Toast.makeText(getContext(), "Tên đăng nhập hoặc mật khẩu không đúng", Toast.LENGTH_SHORT).show();
                                }
                            }
                        } else {
                            Toast.makeText(getContext(), "Không tìm thấy tài khoản", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull com.google.firebase.database.DatabaseError error) {
                        Toast.makeText(getContext(), "Lỗi: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void showLogoutDialog() {
        // Tạo custom dialog view
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_confirm_logout, null);

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        Button btnYes = dialogView.findViewById(R.id.btnYes);
        Button btnNo = dialogView.findViewById(R.id.btnNo);

        // Nút "Có" - màu xanh
        btnYes.setOnClickListener(v -> {
            // Xóa session
            SharedPreferences prefs = requireActivity().getSharedPreferences("UserSession", MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            editor.clear();
            editor.apply();

            // Chuyển về login
            Intent intent = new Intent(getActivity(), LoginClientActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);

            dialog.dismiss();
        });

        // Nút "Không" - màu xám
        btnNo.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadUserData(); // Reload khi quay lại từ các activity khác
    }
}