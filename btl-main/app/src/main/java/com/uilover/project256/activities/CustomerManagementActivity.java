package com.uilover.project256.activities;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.uilover.project256.R;
import com.uilover.project256.adapters.CustomerAdapter;
import com.uilover.project256.databinding.ActivityCustomerManagementBinding;
import com.uilover.project256.domain.CustomerModel;

import java.util.ArrayList;

public class CustomerManagementActivity extends AppCompatActivity {

    private static final String FIREBASE_DATABASE_URL = "https://project256-57ce0-default-rtdb.asia-southeast1.firebasedatabase.app";

    private ActivityCustomerManagementBinding binding;
    private ArrayList<CustomerModel> customerList;
    private CustomerAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCustomerManagementBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupRecyclerView();
        loadCustomers();
        setupListeners();
    }

    private void setupRecyclerView() {
        customerList = new ArrayList<>();
        adapter = new CustomerAdapter(customerList, this::showDeleteCustomerDialog);
        binding.recyclerViewCustomers.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewCustomers.setAdapter(adapter);
    }

    private void loadCustomers() {
        binding.progressBar.setVisibility(View.VISIBLE);
        DatabaseReference customersRef = FirebaseDatabase.getInstance(FIREBASE_DATABASE_URL)
                .getReference("customers");

        customersRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                customerList.clear();
                if (snapshot.exists()) {
                    for (DataSnapshot customerSnapshot : snapshot.getChildren()) {
                        CustomerModel customer = customerSnapshot.getValue(CustomerModel.class);
                        if (customer != null) {
                            customer.setId(customerSnapshot.getKey());
                            customerList.add(customer);
                        }
                    }
                }
                adapter.notifyDataSetChanged();
                binding.progressBar.setVisibility(View.GONE);

                if (customerList.isEmpty()) {
                    binding.tvEmptyMessage.setVisibility(View.VISIBLE);
                } else {
                    binding.tvEmptyMessage.setVisibility(View.GONE);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(CustomerManagementActivity.this,
                        "Lỗi: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showDeleteCustomerDialog(CustomerModel customer) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_confirm_delete, null);

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        Button btnYes = dialogView.findViewById(R.id.btnYes);
        Button btnNo = dialogView.findViewById(R.id.btnNo);

        btnYes.setOnClickListener(v -> {
            deleteCustomer(customer);
            dialog.dismiss();
        });

        btnNo.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void deleteCustomer(CustomerModel customer) {
        DatabaseReference customerRef = FirebaseDatabase.getInstance(FIREBASE_DATABASE_URL)
                .getReference("customers").child(customer.getId());

        customerRef.removeValue()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Đã xóa khách hàng", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void setupListeners() {
        binding.btnBack.setOnClickListener(v -> finish());
    }
}