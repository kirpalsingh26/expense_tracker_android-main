package com.example.expensetracker.ui.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.expensetracker.R;
import com.example.expensetracker.data.entity.TransactionEntity;
import com.example.expensetracker.databinding.ItemTransactionBinding;
import com.example.expensetracker.utils.CurrencyUtils;
import com.example.expensetracker.utils.DateUtils;

import java.util.ArrayList;
import java.util.List;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder> {

    public interface OnTransactionClickListener {
        void onTransactionClick(TransactionEntity transaction);
        void onTransactionLongClick(TransactionEntity transaction);
    }

    private final List<TransactionEntity> transactions = new ArrayList<>();
    private final OnTransactionClickListener listener;

    public TransactionAdapter(OnTransactionClickListener listener) {
        this.listener = listener;
    }

    public void setTransactions(List<TransactionEntity> list) {
        this.transactions.clear();
        if (list != null) {
            this.transactions.addAll(list);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTransactionBinding binding = ItemTransactionBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new TransactionViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        holder.bind(transactions.get(position));
    }

    @Override
    public int getItemCount() {
        return transactions.size();
    }

    class TransactionViewHolder extends RecyclerView.ViewHolder {
        private final ItemTransactionBinding binding;

        public TransactionViewHolder(ItemTransactionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(TransactionEntity item) {
            Context context = itemView.getContext();
            binding.tvTitle.setText(item.getTitle());

            String category = item.getCategoryName() != null ? item.getCategoryName() : "General";
            String method = item.getPaymentMethod() != null ? item.getPaymentMethod() : "Cash";
            String date = DateUtils.formatDate(item.getTransactionDate());
            binding.tvSubtitle.setText(category + " • " + method + " • " + date);
            binding.tvPaymentMethod.setText(method);

            boolean isIncome = "INCOME".equalsIgnoreCase(item.getType());
            if (isIncome) {
                binding.tvAmount.setText(CurrencyUtils.formatAmountSigned(item.getAmountInPaise(), "INCOME", context));
                binding.tvAmount.setTextColor(ContextCompat.getColor(context, R.color.spendly_success));
                binding.imgCategory.setImageResource(R.drawable.ic_arrow_income);
                binding.imgCategory.setColorFilter(ContextCompat.getColor(context, R.color.spendly_success));
            } else {
                binding.tvAmount.setText(CurrencyUtils.formatAmountSigned(item.getAmountInPaise(), "EXPENSE", context));
                binding.tvAmount.setTextColor(ContextCompat.getColor(context, R.color.spendly_error));
                binding.imgCategory.setImageResource(R.drawable.ic_arrow_expense);
                binding.imgCategory.setColorFilter(ContextCompat.getColor(context, R.color.spendly_error));
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onTransactionClick(item);
            });

            itemView.setOnLongClickListener(v -> {
                if (listener != null) {
                    listener.onTransactionLongClick(item);
                    return true;
                }
                return false;
            });
        }
    }
}
