package com.example.expensetracker.ui.history;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.expensetracker.R;
import com.example.expensetracker.data.entity.TransactionEntity;
import com.example.expensetracker.databinding.ActivityTransactionHistoryBinding;
import com.example.expensetracker.ui.adapter.TransactionAdapter;
import com.example.expensetracker.ui.transaction.AddTransactionActivity;
import com.example.expensetracker.ui.viewmodel.SpendlyViewModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TransactionHistoryActivity extends AppCompatActivity implements TransactionAdapter.OnTransactionClickListener {

    private ActivityTransactionHistoryBinding binding;
    private SpendlyViewModel viewModel;
    private TransactionAdapter adapter;

    private final List<TransactionEntity> masterList = new ArrayList<>();
    private String searchQuery = "";
    private String selectedTypeFilter = "ALL";
    private boolean sortNewestFirst = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTransactionHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(SpendlyViewModel.class);

        setupToolbar();
        setupRecyclerView();
        setupFilters();
        setupSearch();
        observeTransactions();
    }

    private void setupToolbar() {
        binding.btnBackHistory.setOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        adapter = new TransactionAdapter(this);
        binding.recyclerHistory.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerHistory.setAdapter(adapter);
    }

    private void setupFilters() {
        binding.chipFilterAll.setOnClickListener(v -> {
            selectedTypeFilter = "ALL";
            applyFilter();
        });

        binding.chipFilterExpense.setOnClickListener(v -> {
            selectedTypeFilter = "EXPENSE";
            applyFilter();
        });

        binding.chipFilterIncome.setOnClickListener(v -> {
            selectedTypeFilter = "INCOME";
            applyFilter();
        });

        binding.chipSortDate.setOnClickListener(v -> {
            sortNewestFirst = !sortNewestFirst;
            binding.chipSortDate.setText(sortNewestFirst ? "Sort: Newest" : "Sort: Oldest");
            applyFilter();
        });
    }

    private void setupSearch() {
        binding.editSearchHistory.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s != null ? s.toString().trim().toLowerCase() : "";
                applyFilter();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void observeTransactions() {
        viewModel.getAllTransactions().observe(this, list -> {
            masterList.clear();
            if (list != null) {
                masterList.addAll(list);
            }
            applyFilter();
        });
    }

    private void applyFilter() {
        List<TransactionEntity> filtered = new ArrayList<>();
        for (TransactionEntity t : masterList) {
            // Type check
            if (!"ALL".equals(selectedTypeFilter) && !selectedTypeFilter.equalsIgnoreCase(t.getType())) {
                continue;
            }

            // Search query check
            if (!searchQuery.isEmpty()) {
                String title = t.getTitle() != null ? t.getTitle().toLowerCase() : "";
                String cat = t.getCategoryName() != null ? t.getCategoryName().toLowerCase() : "";
                String method = t.getPaymentMethod() != null ? t.getPaymentMethod().toLowerCase() : "";
                String notes = t.getNotes() != null ? t.getNotes().toLowerCase() : "";
                if (!title.contains(searchQuery) && !cat.contains(searchQuery) && !method.contains(searchQuery) && !notes.contains(searchQuery)) {
                    continue;
                }
            }

            filtered.add(t);
        }

        if (!sortNewestFirst) {
            Collections.reverse(filtered);
        }

        adapter.setTransactions(filtered);
        binding.tvTransactionCount.setText(filtered.size() + " transactions");

        if (filtered.isEmpty()) {
            binding.recyclerHistory.setVisibility(View.GONE);
            binding.emptyStateHistory.setVisibility(View.VISIBLE);
        } else {
            binding.recyclerHistory.setVisibility(View.VISIBLE);
            binding.emptyStateHistory.setVisibility(View.GONE);
        }
    }

    @Override
    public void onTransactionClick(TransactionEntity transaction) {
        Intent intent = new Intent(this, AddTransactionActivity.class);
        intent.putExtra("EXTRA_TRANSACTION_ID", transaction.getId());
        startActivity(intent);
    }

    @Override
    public void onTransactionLongClick(TransactionEntity transaction) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Transaction")
                .setMessage("Delete \"" + transaction.getTitle() + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    viewModel.deleteTransaction(transaction, () -> runOnUiThread(() -> {
                        Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show();
                    }));
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
