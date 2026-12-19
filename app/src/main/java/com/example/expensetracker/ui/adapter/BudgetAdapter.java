package com.example.expensetracker.ui.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.LifecycleOwner;
import androidx.recyclerview.widget.RecyclerView;

import com.example.expensetracker.R;
import com.example.expensetracker.data.entity.BudgetEntity;
import com.example.expensetracker.databinding.ItemBudgetBinding;
import com.example.expensetracker.ui.viewmodel.SpendlyViewModel;
import com.example.expensetracker.utils.CurrencyUtils;
import com.example.expensetracker.utils.DateUtils;

import java.util.ArrayList;
import java.util.List;

public class BudgetAdapter extends RecyclerView.Adapter<BudgetAdapter.BudgetViewHolder> {

    public interface OnBudgetActionListener {
        void onEdit(BudgetEntity budget);
        void onDelete(BudgetEntity budget);
    }

    private final List<BudgetEntity> budgets = new ArrayList<>();
    private final SpendlyViewModel viewModel;
    private final LifecycleOwner lifecycleOwner;
    private final OnBudgetActionListener listener;

    public BudgetAdapter(SpendlyViewModel viewModel, LifecycleOwner lifecycleOwner, OnBudgetActionListener listener) {
        this.viewModel = viewModel;
        this.lifecycleOwner = lifecycleOwner;
        this.listener = listener;
    }

    public void setBudgets(List<BudgetEntity> list) {
        this.budgets.clear();
        if (list != null) {
            for (BudgetEntity b : list) {
                // CategoryId == 0 is overall monthly, so only include category-specific budgets
                if (b.getCategoryId() != 0) {
                    this.budgets.add(b);
                }
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BudgetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemBudgetBinding binding = ItemBudgetBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new BudgetViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull BudgetViewHolder holder, int position) {
        holder.bind(budgets.get(position));
    }

    @Override
    public int getItemCount() {
        return budgets.size();
    }

    class BudgetViewHolder extends RecyclerView.ViewHolder {
        private final ItemBudgetBinding binding;

        public BudgetViewHolder(ItemBudgetBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(BudgetEntity item) {
            Context context = itemView.getContext();
            binding.tvBudgetItemName.setText(item.getCategoryName());

            long start = DateUtils.getStartOfMonth(item.getMonth(), item.getYear());
            long end = DateUtils.getEndOfMonth(item.getMonth(), item.getYear());

            viewModel.getExpenseForCategoryBetween(item.getCategoryId(), start, end)
                    .observe(lifecycleOwner, spentPaise -> {
                        long spent = spentPaise != null ? spentPaise : 0L;
                        long limit = item.getAmountInPaise();
                        long remaining = limit - spent;

                        int percent = (int) Math.min(100, Math.max(0, (spent * 100.0) / limit));
                        binding.progressBudgetItem.setProgress(percent);

                        binding.tvBudgetSpentAndLimit.setText(
                                "Spent: " + CurrencyUtils.formatAmount(spent, context) +
                                        " / " + CurrencyUtils.formatAmount(limit, context));

                        if (spent >= limit) {
                            binding.tvBudgetItemStatus.setText("Exceeded (100%+)");
                            binding.tvBudgetItemStatus.setTextColor(ContextCompat.getColor(context, R.color.spendly_error));
                            binding.progressBudgetItem.setIndicatorColor(ContextCompat.getColor(context, R.color.spendly_error));
                            binding.tvBudgetRemaining.setText("Exceeded by: " + CurrencyUtils.formatAmount(spent - limit, context));
                            binding.tvBudgetRemaining.setTextColor(ContextCompat.getColor(context, R.color.spendly_error));
                        } else if (percent >= 80) {
                            binding.tvBudgetItemStatus.setText("Warning: 80% Reached");
                            binding.tvBudgetItemStatus.setTextColor(ContextCompat.getColor(context, R.color.spendly_warning));
                            binding.progressBudgetItem.setIndicatorColor(ContextCompat.getColor(context, R.color.spendly_warning));
                            binding.tvBudgetRemaining.setText("Remaining: " + CurrencyUtils.formatAmount(remaining, context));
                            binding.tvBudgetRemaining.setTextColor(ContextCompat.getColor(context, R.color.spendly_warning));
                        } else {
                            binding.tvBudgetItemStatus.setText("On Track (" + percent + "%)");
                            binding.tvBudgetItemStatus.setTextColor(ContextCompat.getColor(context, R.color.spendly_success));
                            binding.progressBudgetItem.setIndicatorColor(ContextCompat.getColor(context, R.color.spendly_primary));
                            binding.tvBudgetRemaining.setText("Remaining: " + CurrencyUtils.formatAmount(remaining, context));
                            binding.tvBudgetRemaining.setTextColor(ContextCompat.getColor(context, R.color.spendly_success));
                        }
                    });

            binding.btnEditBudget.setOnClickListener(v -> {
                if (listener != null) listener.onEdit(item);
            });

            binding.btnDeleteBudget.setOnClickListener(v -> {
                if (listener != null) listener.onDelete(item);
            });
        }
    }
}
