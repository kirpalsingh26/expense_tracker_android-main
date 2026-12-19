package com.example.expensetracker.ui.settings;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.expensetracker.data.database.SpendlyDatabase;
import com.example.expensetracker.data.entity.BudgetEntity;
import com.example.expensetracker.data.entity.TransactionEntity;
import com.example.expensetracker.databinding.FragmentSettingsBinding;
import com.example.expensetracker.ui.viewmodel.SpendlyViewModel;
import com.example.expensetracker.utils.BackupHelper;
import com.example.expensetracker.utils.CsvExportHelper;
import com.example.expensetracker.utils.CurrencyUtils;
import com.example.expensetracker.utils.NotificationHelper;
import com.example.expensetracker.utils.ThemeManager;

import java.util.List;

public class SettingsFragment extends Fragment {

    private FragmentSettingsBinding binding;
    private SpendlyViewModel viewModel;

    private final ActivityResultLauncher<Intent> restoreFilePicker =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    if (uri != null && getContext() != null) {
                        confirmRestore(uri);
                    }
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(SpendlyViewModel.class);

        updateLabels();
        setupActions();
    }

    private void updateLabels() {
        if (!isAdded()) return;

        // Theme label
        String mode = ThemeManager.getThemeMode(requireContext());
        if (ThemeManager.THEME_LIGHT.equals(mode)) {
            binding.tvCurrentThemeValue.setText("Light Theme");
        } else if (ThemeManager.THEME_DARK.equals(mode)) {
            binding.tvCurrentThemeValue.setText("Dark Theme");
        } else {
            binding.tvCurrentThemeValue.setText("System Default");
        }

        // Currency label
        String code = CurrencyUtils.getCurrencyCode(requireContext());
        switch (code) {
            case CurrencyUtils.CURRENCY_USD:
                binding.tvCurrentCurrencyValue.setText("US Dollar ($ USD)");
                break;
            case CurrencyUtils.CURRENCY_EUR:
                binding.tvCurrentCurrencyValue.setText("Euro (€ EUR)");
                break;
            case CurrencyUtils.CURRENCY_GBP:
                binding.tvCurrentCurrencyValue.setText("British Pound (£ GBP)");
                break;
            case CurrencyUtils.CURRENCY_INR:
            default:
                binding.tvCurrentCurrencyValue.setText("Indian Rupee (₹ INR)");
                break;
        }

        binding.switchNotifications.setChecked(NotificationHelper.areNotificationsEnabled(requireContext()));
    }

    private void setupActions() {
        binding.rowThemeSetting.setOnClickListener(v -> showThemeDialog());
        binding.rowCurrencySetting.setOnClickListener(v -> showCurrencyDialog());

        binding.switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            NotificationHelper.setNotificationsEnabled(requireContext(), isChecked);
        });

        binding.rowExportCsv.setOnClickListener(v -> exportCsv());
        binding.rowBackupData.setOnClickListener(v -> backupData());
        binding.rowRestoreData.setOnClickListener(v -> pickRestoreFile());
    }

    private void showThemeDialog() {
        String[] options = new String[]{"Light Theme", "Dark Theme", "System Default"};
        String currentMode = ThemeManager.getThemeMode(requireContext());
        int checkedItem = 2;
        if (ThemeManager.THEME_LIGHT.equals(currentMode)) checkedItem = 0;
        else if (ThemeManager.THEME_DARK.equals(currentMode)) checkedItem = 1;

        new AlertDialog.Builder(requireContext())
                .setTitle("Select App Theme")
                .setSingleChoiceItems(options, checkedItem, (dialog, which) -> {
                    String selectedMode = ThemeManager.THEME_SYSTEM;
                    if (which == 0) selectedMode = ThemeManager.THEME_LIGHT;
                    else if (which == 1) selectedMode = ThemeManager.THEME_DARK;

                    ThemeManager.setThemeMode(requireContext(), selectedMode);
                    updateLabels();
                    dialog.dismiss();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showCurrencyDialog() {
        String[] options = new String[]{
                "Indian Rupee (₹ INR)",
                "US Dollar ($ USD)",
                "Euro (€ EUR)",
                "British Pound (£ GBP)"
        };
        String currentCode = CurrencyUtils.getCurrencyCode(requireContext());
        int checkedItem = 0;
        if (CurrencyUtils.CURRENCY_USD.equals(currentCode)) checkedItem = 1;
        else if (CurrencyUtils.CURRENCY_EUR.equals(currentCode)) checkedItem = 2;
        else if (CurrencyUtils.CURRENCY_GBP.equals(currentCode)) checkedItem = 3;

        new AlertDialog.Builder(requireContext())
                .setTitle("Select Default Currency")
                .setSingleChoiceItems(options, checkedItem, (dialog, which) -> {
                    String selectedCode = CurrencyUtils.CURRENCY_INR;
                    if (which == 1) selectedCode = CurrencyUtils.CURRENCY_USD;
                    else if (which == 2) selectedCode = CurrencyUtils.CURRENCY_EUR;
                    else if (which == 3) selectedCode = CurrencyUtils.CURRENCY_GBP;

                    CurrencyUtils.setCurrencyCode(requireContext(), selectedCode);
                    updateLabels();
                    dialog.dismiss();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void exportCsv() {
        SpendlyDatabase.databaseWriteExecutor.execute(() -> {
            List<TransactionEntity> list = viewModel.getRepository().getAllTransactionsSync();
            if (getActivity() != null) {
                getActivity().runOnUiThread(() ->
                        CsvExportHelper.exportTransactionsToCsv(requireContext(), list));
            }
        });
    }

    private void backupData() {
        SpendlyDatabase.databaseWriteExecutor.execute(() -> {
            List<TransactionEntity> transactions = viewModel.getRepository().getAllTransactionsSync();
            List<BudgetEntity> budgets = viewModel.getRepository().getAllBudgetsLive().getValue();
            if (getActivity() != null) {
                getActivity().runOnUiThread(() ->
                        BackupHelper.exportBackup(requireContext(), transactions, budgets));
            }
        });
    }

    private void pickRestoreFile() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        restoreFilePicker.launch(intent);
    }

    private void confirmRestore(Uri uri) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Restore Financial Records")
                .setMessage("Restoring from this backup will replace current records. Are you sure you wish to proceed?")
                .setPositiveButton("Restore", (dialog, which) -> {
                    BackupHelper.restoreFromUri(requireContext(), uri, viewModel.getRepository(), () -> {
                        if (getActivity() != null) {
                            getActivity().runOnUiThread(() ->
                                    Toast.makeText(getContext(), "Financial data restored successfully!", Toast.LENGTH_SHORT).show());
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
