package com.example.expensetracker.ui.budget;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.expensetracker.data.entity.BudgetEntity;
import com.example.expensetracker.data.entity.CategoryEntity;
import com.example.expensetracker.databinding.DialogAddBudgetBinding;
import com.example.expensetracker.databinding.FragmentBudgetBinding;
import com.example.expensetracker.ui.adapter.BudgetAdapter;
import com.example.expensetracker.ui.viewmodel.SpendlyViewModel;
import com.example.expensetracker.utils.CurrencyUtils;
import com.example.expensetracker.utils.DateUtils;

import java.util.ArrayList;
import java.util.List;

public class BudgetFragment extends Fragment implements BudgetAdapter.OnBudgetActionListener {

    private FragmentBudgetBinding binding;
    private SpendlyViewModel viewModel;
    private BudgetAdapter adapter;

    private final List<CategoryEntity> expenseCategories = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentBudgetBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(SpendlyViewModel.class);

        int month = viewModel.getCurrentMonth();
        int year = viewModel.getCurrentYear();
        binding.tvBudgetMonthSubtitle.setText(DateUtils.formatMonthYear(month, year));

        setupRecyclerView();
        setupObservers();

        binding.btnEditOverallBudget.setOnClickListener(v -> showBudgetDialog(null, true));
        binding.btnAddCategoryBudget.setOnClickListener(v -> showBudgetDialog(null, false));

        viewModel.getCategoriesByType("EXPENSE").observe(getViewLifecycleOwner(), list -> {
            expenseCategories.clear();
            if (list != null) {
                expenseCategories.addAll(list);
            }
        });
    }

    private void setupRecyclerView() {
        adapter = new BudgetAdapter(viewModel, getViewLifecycleOwner(), this);
        binding.recyclerCategoryBudgets.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerCategoryBudgets.setAdapter(adapter);
    }

    private void setupObservers() {
        int month = viewModel.getCurrentMonth();
        int year = viewModel.getCurrentYear();

        // Observe Overall Budget
        viewModel.getCurrentMonthOverallBudget().observe(getViewLifecycleOwner(), budget -> updateOverallBudgetUI());
        viewModel.getCurrentMonthExpense().observe(getViewLifecycleOwner(), expense -> updateOverallBudgetUI());

        // Observe Category Budgets
        viewModel.getAllBudgetsForMonth(month, year).observe(getViewLifecycleOwner(), budgets -> {
            boolean hasCategoryBudgets = false;
            if (budgets != null) {
                for (BudgetEntity b : budgets) {
                    if (b.getCategoryId() != 0) {
                        hasCategoryBudgets = true;
                        break;
                    }
                }
            }

            if (hasCategoryBudgets) {
                binding.recyclerCategoryBudgets.setVisibility(View.VISIBLE);
                binding.emptyStateBudgets.setVisibility(View.GONE);
                adapter.setBudgets(budgets);
            } else {
                binding.recyclerCategoryBudgets.setVisibility(View.GONE);
                binding.emptyStateBudgets.setVisibility(View.VISIBLE);
            }
        });
    }

    private void updateOverallBudgetUI() {
        if (!isAdded()) return;
        BudgetEntity b = viewModel.getCurrentMonthOverallBudget().getValue();
        Long spent = viewModel.getCurrentMonthExpense().getValue();

        long budgetPaise = (b != null) ? b.getAmountInPaise() : 0L;
        long spentPaise = (spent != null) ? spent : 0L;
        long remainingPaise = budgetPaise - spentPaise;

        if (budgetPaise > 0) {
            binding.tvOverallBudgetLimit.setText(CurrencyUtils.formatAmount(budgetPaise, requireContext()));
            binding.btnEditOverallBudget.setText("Edit Limit");

            int percent = (int) Math.min(100, Math.max(0, (spentPaise * 100.0) / budgetPaise));
            binding.progressOverallBudget.setProgress(percent);

            binding.tvOverallSpent.setText("Spent: " + CurrencyUtils.formatAmount(spentPaise, requireContext()));

            if (spentPaise >= budgetPaise) {
                binding.tvOverallRemaining.setText("Exceeded by: " + CurrencyUtils.formatAmount(spentPaise - budgetPaise, requireContext()));
                binding.tvOverallStatusWarning.setVisibility(View.VISIBLE);
                binding.tvOverallStatusWarning.setText("⚠️ WARNING: You have reached or exceeded 100% of your monthly budget limit!");
            } else if (percent >= 80) {
                binding.tvOverallRemaining.setText("Remaining: " + CurrencyUtils.formatAmount(remainingPaise, requireContext()));
                binding.tvOverallStatusWarning.setVisibility(View.VISIBLE);
                binding.tvOverallStatusWarning.setText("⚠️ Caution: You have reached " + percent + "% (80%+ threshold) of your monthly limit.");
            } else {
                binding.tvOverallRemaining.setText("Remaining: " + CurrencyUtils.formatAmount(remainingPaise, requireContext()));
                binding.tvOverallStatusWarning.setVisibility(View.GONE);
            }
        } else {
            binding.tvOverallBudgetLimit.setText("No Limit Set");
            binding.btnEditOverallBudget.setText("Set Limit");
            binding.progressOverallBudget.setProgress(0);
            binding.tvOverallSpent.setText("Spent: " + CurrencyUtils.formatAmount(spentPaise, requireContext()));
            binding.tvOverallRemaining.setText("Remaining: --");
            binding.tvOverallStatusWarning.setVisibility(View.GONE);
        }
    }

    private void showBudgetDialog(@Nullable BudgetEntity existingBudget, boolean forceOverall) {
        DialogAddBudgetBinding dialogBinding = DialogAddBudgetBinding.inflate(LayoutInflater.from(getContext()));

        List<String> options = new ArrayList<>();
        if (forceOverall || (existingBudget != null && existingBudget.getCategoryId() == 0)) {
            options.add("Overall Monthly Budget");
            dialogBinding.dropdownBudgetCategory.setEnabled(false);
        } else {
            for (CategoryEntity c : expenseCategories) {
                options.add(c.getName());
            }
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_dropdown_item_1line, options);
        dialogBinding.dropdownBudgetCategory.setAdapter(adapter);

        if (existingBudget != null) {
            dialogBinding.tvBudgetDialogTitle.setText("Edit Budget");
            double val = existingBudget.getAmountInPaise() / 100.0;
            dialogBinding.editBudgetAmount.setText(String.format(java.util.Locale.US, "%.2f", val));
            dialogBinding.dropdownBudgetCategory.setText(existingBudget.getCategoryName(), false);
        } else if (!options.isEmpty()) {
            dialogBinding.dropdownBudgetCategory.setText(options.get(0), false);
        }

        new AlertDialog.Builder(requireContext())
                .setView(dialogBinding.getRoot())
                .setPositiveButton("Save", (dialog, which) -> {
                    String amountStr = dialogBinding.editBudgetAmount.getText() != null ?
                            dialogBinding.editBudgetAmount.getText().toString().trim() : "";
                    long amountInPaise = CurrencyUtils.parseToPaise(amountStr);
                    if (amountInPaise <= 0) {
                        Toast.makeText(getContext(), "Limit must be greater than zero", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    long catId = 0;
                    String catName = "Overall Monthly";

                    if (!forceOverall && (existingBudget == null || existingBudget.getCategoryId() != 0)) {
                        String selected = dialogBinding.dropdownBudgetCategory.getText().toString().trim();
                        for (CategoryEntity c : expenseCategories) {
                            if (c.getName().equalsIgnoreCase(selected)) {
                                catId = c.getId();
                                catName = c.getName();
                                break;
                            }
                        }
                    }

                    int month = viewModel.getCurrentMonth();
                    int year = viewModel.getCurrentYear();

                    BudgetEntity budgetToSave = new BudgetEntity(
                            catId,
                            catName,
                            amountInPaise,
                            month,
                            year,
                            System.currentTimeMillis()
                    );
                    if (existingBudget != null) {
                        budgetToSave.setId(existingBudget.getId());
                    }

                    viewModel.saveBudget(budgetToSave, () -> {
                        if (getActivity() != null) {
                            getActivity().runOnUiThread(() ->
                                    Toast.makeText(getContext(), "Budget saved successfully", Toast.LENGTH_SHORT).show());
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onEdit(BudgetEntity budget) {
        showBudgetDialog(budget, budget.getCategoryId() == 0);
    }

    @Override
    public void onDelete(BudgetEntity budget) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Budget")
                .setMessage("Are you sure you want to delete the budget for \"" + budget.getCategoryName() + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    viewModel.deleteBudget(budget, () -> {
                        if (getActivity() != null) {
                            getActivity().runOnUiThread(() ->
                                    Toast.makeText(getContext(), "Budget deleted", Toast.LENGTH_SHORT).show());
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
