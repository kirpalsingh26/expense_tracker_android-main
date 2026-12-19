package com.example.expensetracker.ui.transaction;

import android.app.DatePickerDialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.expensetracker.R;
import com.example.expensetracker.data.database.SpendlyDatabase;
import com.example.expensetracker.data.entity.CategoryEntity;
import com.example.expensetracker.data.entity.TransactionEntity;
import com.example.expensetracker.databinding.ActivityAddTransactionBinding;
import com.example.expensetracker.ui.viewmodel.SpendlyViewModel;
import com.example.expensetracker.utils.CurrencyUtils;
import com.example.expensetracker.utils.DateUtils;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class AddTransactionActivity extends AppCompatActivity {

    private ActivityAddTransactionBinding binding;
    private SpendlyViewModel viewModel;

    private String currentType = "EXPENSE";
    private long selectedCategoryId = 1;
    private String selectedCategoryName = "Food & Dining";
    private long selectedDateMillis;
    private long editingTransactionId = -1;
    private TransactionEntity existingTransaction = null;

    private final String[] paymentMethods = new String[]{
            "Cash", "UPI", "Credit Card", "Debit Card", "Bank Transfer", "Other"
    };

    private final List<CategoryEntity> availableCategories = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddTransactionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(SpendlyViewModel.class);
        selectedDateMillis = System.currentTimeMillis();

        String typeExtra = getIntent().getStringExtra("EXTRA_TYPE");
        if (typeExtra != null) {
            currentType = typeExtra;
        }

        editingTransactionId = getIntent().getLongExtra("EXTRA_TRANSACTION_ID", -1);

        setupViews();
        setupPaymentMethods();
        loadCategories();

        if (editingTransactionId != -1) {
            loadExistingTransaction(editingTransactionId);
        } else {
            updateTypeUI();
            updateDateUI();
        }
    }

    private void setupViews() {
        binding.btnBack.setOnClickListener(v -> finish());
        binding.tvCurrencySymbol.setText(CurrencyUtils.getCurrencySymbol(this));

        binding.btnTypeExpense.setOnClickListener(v -> {
            if (!"EXPENSE".equals(currentType)) {
                currentType = "EXPENSE";
                updateTypeUI();
                loadCategories();
            }
        });

        binding.btnTypeIncome.setOnClickListener(v -> {
            if (!"INCOME".equals(currentType)) {
                currentType = "INCOME";
                updateTypeUI();
                loadCategories();
            }
        });

        binding.cardDatePicker.setOnClickListener(v -> showDatePicker());
        binding.cardCategoryPicker.setOnClickListener(v -> showCategoryPicker());

        binding.btnSaveTransaction.setOnClickListener(v -> saveTransaction());

        binding.btnDeleteTransaction.setOnClickListener(v -> confirmDelete());
    }

    private void updateTypeUI() {
        boolean isExpense = "EXPENSE".equals(currentType);
        if (isExpense) {
            binding.btnTypeExpense.setBackgroundResource(R.drawable.bg_tab_selected);
            binding.btnTypeExpense.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.spendly_error)));
            binding.btnTypeExpense.setTextColor(Color.WHITE);

            binding.btnTypeIncome.setBackgroundResource(R.drawable.bg_tab_unselected);
            binding.btnTypeIncome.setBackgroundTintList(null);
            binding.btnTypeIncome.setTextColor(ContextCompat.getColor(this, R.color.spendly_nav_inactive));
        } else {
            binding.btnTypeIncome.setBackgroundResource(R.drawable.bg_tab_selected);
            binding.btnTypeIncome.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.spendly_success)));
            binding.btnTypeIncome.setTextColor(Color.WHITE);

            binding.btnTypeExpense.setBackgroundResource(R.drawable.bg_tab_unselected);
            binding.btnTypeExpense.setBackgroundTintList(null);
            binding.btnTypeExpense.setTextColor(ContextCompat.getColor(this, R.color.spendly_nav_inactive));
        }
    }

    private void setupPaymentMethods() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, paymentMethods);
        binding.dropdownPaymentMethod.setAdapter(adapter);
        binding.dropdownPaymentMethod.setText(paymentMethods[0], false);
    }

    private void loadCategories() {
        viewModel.getCategoriesByType(currentType).observe(this, categories -> {
            availableCategories.clear();
            if (categories != null && !categories.isEmpty()) {
                availableCategories.addAll(categories);
                if (existingTransaction == null) {
                    CategoryEntity first = availableCategories.get(0);
                    selectedCategoryId = first.getId();
                    selectedCategoryName = first.getName();
                    binding.tvCategoryName.setText(selectedCategoryName);
                }
            }
        });
    }

    private void updateDateUI() {
        binding.tvSelectedDate.setText(DateUtils.formatDate(selectedDateMillis));
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(selectedDateMillis);

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    Calendar selected = Calendar.getInstance();
                    selected.set(year, month, dayOfMonth);
                    selectedDateMillis = selected.getTimeInMillis();
                    updateDateUI();
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    private void showCategoryPicker() {
        if (availableCategories.isEmpty()) return;

        String[] names = new String[availableCategories.size()];
        for (int i = 0; i < availableCategories.size(); i++) {
            names[i] = availableCategories.get(i).getName();
        }

        new AlertDialog.Builder(this)
                .setTitle("Select Category")
                .setItems(names, (dialog, which) -> {
                    CategoryEntity cat = availableCategories.get(which);
                    selectedCategoryId = cat.getId();
                    selectedCategoryName = cat.getName();
                    binding.tvCategoryName.setText(selectedCategoryName);
                })
                .show();
    }

    private void loadExistingTransaction(long id) {
        binding.tvScreenTitle.setText("Edit Transaction");
        binding.btnDeleteTransaction.setVisibility(View.VISIBLE);
        binding.btnSaveTransaction.setText("Update Transaction");

        SpendlyDatabase.databaseWriteExecutor.execute(() -> {
            existingTransaction = viewModel.getRepository().getAllTransactionsSync()
                    .stream().filter(t -> t.getId() == id).findFirst().orElse(null);

            if (existingTransaction != null) {
                runOnUiThread(() -> {
                    currentType = existingTransaction.getType();
                    updateTypeUI();

                    double val = existingTransaction.getAmountInPaise() / 100.0;
                    binding.editAmount.setText(String.format(java.util.Locale.US, "%.2f", val));
                    binding.editTitle.setText(existingTransaction.getTitle());

                    selectedCategoryId = existingTransaction.getCategoryId();
                    selectedCategoryName = existingTransaction.getCategoryName();
                    binding.tvCategoryName.setText(selectedCategoryName);

                    selectedDateMillis = existingTransaction.getTransactionDate();
                    updateDateUI();

                    binding.dropdownPaymentMethod.setText(existingTransaction.getPaymentMethod(), false);
                    if (existingTransaction.getNotes() != null) {
                        binding.editNotes.setText(existingTransaction.getNotes());
                    }
                });
            }
        });
    }

    private void saveTransaction() {
        String title = binding.editTitle.getText() != null ? binding.editTitle.getText().toString().trim() : "";
        String amountStr = binding.editAmount.getText() != null ? binding.editAmount.getText().toString().trim() : "";
        String paymentMethod = binding.dropdownPaymentMethod.getText().toString().trim();
        String notes = binding.editNotes.getText() != null ? binding.editNotes.getText().toString().trim() : "";

        if (title.isEmpty()) {
            binding.inputLayoutTitle.setError("Please enter a title");
            return;
        } else {
            binding.inputLayoutTitle.setError(null);
        }

        long amountInPaise = CurrencyUtils.parseToPaise(amountStr);
        if (amountInPaise <= 0) {
            Toast.makeText(this, "Amount must be greater than zero", Toast.LENGTH_SHORT).show();
            return;
        }

        if (paymentMethod.isEmpty()) {
            paymentMethod = "Cash";
        }

        // Prevent double clicks
        binding.btnSaveTransaction.setEnabled(false);

        long now = System.currentTimeMillis();
        if (existingTransaction != null) {
            existingTransaction.setTitle(title);
            existingTransaction.setAmountInPaise(amountInPaise);
            existingTransaction.setType(currentType);
            existingTransaction.setCategoryId(selectedCategoryId);
            existingTransaction.setCategoryName(selectedCategoryName);
            existingTransaction.setTransactionDate(selectedDateMillis);
            existingTransaction.setPaymentMethod(paymentMethod);
            existingTransaction.setNotes(notes);
            existingTransaction.setUpdatedAt(now);

            viewModel.updateTransaction(existingTransaction, () -> runOnUiThread(() -> {
                Toast.makeText(AddTransactionActivity.this, "Transaction updated successfully", Toast.LENGTH_SHORT).show();
                finish();
            }));
        } else {
            TransactionEntity newTransaction = new TransactionEntity(
                    title,
                    amountInPaise,
                    currentType,
                    selectedCategoryId,
                    selectedCategoryName,
                    selectedDateMillis,
                    paymentMethod,
                    notes,
                    now,
                    now
            );

            viewModel.addTransaction(newTransaction, () -> runOnUiThread(() -> {
                Toast.makeText(AddTransactionActivity.this, "Transaction saved successfully", Toast.LENGTH_SHORT).show();
                finish();
            }));
        }
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Transaction")
                .setMessage("Are you sure you want to delete this transaction?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    if (existingTransaction != null) {
                        viewModel.deleteTransaction(existingTransaction, () -> runOnUiThread(() -> {
                            Toast.makeText(AddTransactionActivity.this, "Transaction deleted", Toast.LENGTH_SHORT).show();
                            finish();
                        }));
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
