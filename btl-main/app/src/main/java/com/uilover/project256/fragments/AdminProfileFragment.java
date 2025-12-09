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
import com.uilover.project256.activities.AdminInfoActivity;
import com.uilover.project256.activities.BeachManagementActivity;
import com.uilover.project256.activities.CustomerManagementActivity;
import com.uilover.project256.activities.LoginAdminActivity;
import com.uilover.project256.activities.PlaceManagementActivity;

import static android.content.Context.MODE_PRIVATE;

public class AdminProfileFragment extends Fragment {

    private static final String FIREBASE_DATABASE_URL = "https://project256-57ce0-default-rtdb.asia-southeast1.firebasedatabase.app";

    private ImageView imgAvatar;
    private TextView tvFullName;
    private String adminId;
    private String username;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_profile, container, false);

        initViews(view);
        loadAdminData();
        setupListeners(view);

        return view;
    }

    private void initViews(View view) {
        imgAvatar = view.findViewById(R.id.imgAvatar);
        tvFullName = view.findViewById(R.id.tvFullName);
    }

    private void loadAdminData() {
        SharedPreferences prefs = requireActivity().getSharedPreferences("AdminSession", MODE_PRIVATE);
        adminId = prefs.getString("adminId", "");
        username = prefs.getString("username", "");
        String fullName = prefs.getString("fullName", "Admin");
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
        // Thông tin Admin
        view.findViewById(R.id.btnAdminInfo).setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), AdminInfoActivity.class);
            startActivity(intent);
        });

        // Thông tin khách hàng
        view.findViewById(R.id.btnCustomerManagement).setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), CustomerManagementActivity.class);
            startActivity(intent);
        });

        // Thông tin về bãi biển
        view.findViewById(R.id.btnBeachManagement).setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), BeachManagementActivity.class);
            startActivity(intent);
        });

        // Thông tin về địa điểm
        view.findViewById(R.id.btnPlaceManagement).setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), PlaceManagementActivity.class);
            startActivity(intent);
        });

        // Xóa tài khoản
        view.findViewById(R.id.btnDeleteAccount).setOnClickListener(v -> showDeleteAccountDialog());

        // Đăng xuất
        view.findViewById(R.id.btnLogout).setOnClickListener(v -> showLogoutDialog());
    }

    private void showDeleteAccountDialog() {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_confirm_delete, null);

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        Button btnYes = dialogView.findViewById(R.id.btnYes);
        Button btnNo = dialogView.findViewById(R.id.btnNo);

        btnYes.setOnClickListener(v -> {
            dialog.dismiss();
            showDeleteAccountConfirmation();
        });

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
        SharedPreferences prefs = requireActivity().getSharedPreferences("AdminSession", MODE_PRIVATE);
        String savedUsername = prefs.getString("username", "");

        DatabaseReference adminsRef = FirebaseDatabase.getInstance(FIREBASE_DATABASE_URL)
                .getReference("admins");

        adminsRef.orderByChild("username").equalTo(savedUsername)
                .addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull com.google.firebase.database.DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            for (com.google.firebase.database.DataSnapshot adminSnapshot : snapshot.getChildren()) {
                                String storedPassword = adminSnapshot.child("password").getValue(String.class);

                                if (inputUsername.equals(savedUsername) && inputPassword.equals(storedPassword)) {
                                    // Xóa tài khoản
                                    adminSnapshot.getRef().removeValue()
                                            .addOnSuccessListener(aVoid -> {
                                                Toast.makeText(getContext(), "Tài khoản Admin đã được xóa", Toast.LENGTH_SHORT).show();

                                                // Xóa session và chuyển về login
                                                SharedPreferences.Editor editor = prefs.edit();
                                                editor.clear();
                                                editor.apply();

                                                Intent intent = new Intent(getActivity(), LoginAdminActivity.class);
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
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_confirm_logout, null);

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        Button btnYes = dialogView.findViewById(R.id.btnYes);
        Button btnNo = dialogView.findViewById(R.id.btnNo);

        btnYes.setOnClickListener(v -> {
            // Xóa session
            SharedPreferences prefs = requireActivity().getSharedPreferences("AdminSession", MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            editor.clear();
            editor.apply();

            // Chuyển về login
            Intent intent = new Intent(getActivity(), LoginAdminActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);

            dialog.dismiss();
        });

        btnNo.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadAdminData();
    }
}