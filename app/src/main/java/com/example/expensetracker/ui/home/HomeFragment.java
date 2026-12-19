package com.example.expensetracker.ui.home;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.expensetracker.MainActivity;
import com.example.expensetracker.R;
import com.example.expensetracker.data.entity.BudgetEntity;
import com.example.expensetracker.data.entity.TransactionEntity;
import com.example.expensetracker.databinding.FragmentHomeBinding;
import com.example.expensetracker.ui.adapter.TransactionAdapter;
import com.example.expensetracker.ui.charts.SpendlyBarChartView;
import com.example.expensetracker.ui.history.TransactionHistoryActivity;
import com.example.expensetracker.ui.transaction.AddTransactionActivity;
import com.example.expensetracker.ui.viewmodel.SpendlyViewModel;
import com.example.expensetracker.utils.CurrencyUtils;
import com.example.expensetracker.utils.DateUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class HomeFragment extends Fragment implements TransactionAdapter.OnTransactionClickListener {

    private FragmentHomeBinding binding;
    private SpendlyViewModel viewModel;
    private TransactionAdapter adapter;

    private int selectedChartFilter = 0; // 0 = Week, 1 = Month, 2 = Year

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(SpendlyViewModel.class);

        setupHeader();
        setupRecyclerView();
        setupObservers();
        setupQuickActions();
        setupChartTabs();
    }

    private void setupHeader() {
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, MMM dd", Locale.getDefault());
        binding.tvCurrentDate.setText(sdf.format(new Date()));

        binding.btnSettingsShortcut.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToTab(R.id.nav_settings);
            }
        });
    }

    private void setupRecyclerView() {
        adapter = new TransactionAdapter(this);
        binding.recyclerRecentTransactions.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerRecentTransactions.setAdapter(adapter);

        binding.btnViewAllTransactions.setOnClickListener(v -> {
            startActivity(new Intent(getContext(), TransactionHistoryActivity.class));
        });
    }

    private void setupObservers() {
        // Total Balance Observer
        viewModel.getTotalBalance().observe(getViewLifecycleOwner(), balance -> {
            long b = balance != null ? balance : 0L;
            binding.tvTotalBalance.setText(CurrencyUtils.formatAmount(b, requireContext()));
        });

        // Income Observer
        viewModel.getTotalIncome().observe(getViewLifecycleOwner(), income -> {
            long inc = income != null ? income : 0L;
            binding.tvTotalIncome.setText(CurrencyUtils.formatAmount(inc, requireContext()));
        });

        // Expense Observer
        viewModel.getTotalExpense().observe(getViewLifecycleOwner(), expense -> {
            long exp = expense != null ? expense : 0L;
            binding.tvTotalExpense.setText(CurrencyUtils.formatAmount(exp, requireContext()));
        });

        // Monthly Budget & Spending Observer
        viewModel.getCurrentMonthExpense().observe(getViewLifecycleOwner(), spentPaise -> updateMonthlyBudgetUI());
        viewModel.getCurrentMonthOverallBudget().observe(getViewLifecycleOwner(), budget -> updateMonthlyBudgetUI());

        // Recent Transactions Observer
        viewModel.getRecentTransactions().observe(getViewLifecycleOwner(), list -> {
            if (list == null || list.isEmpty()) {
                binding.recyclerRecentTransactions.setVisibility(View.GONE);
                binding.emptyStateHome.setVisibility(View.VISIBLE);
            } else {
                binding.recyclerRecentTransactions.setVisibility(View.VISIBLE);
                binding.emptyStateHome.setVisibility(View.GONE);
                adapter.setTransactions(list);
            }
        });

        // Load chart data
        loadChartData();
    }

    private void updateMonthlyBudgetUI() {
        if (!isAdded()) return;
        BudgetEntity b = viewModel.getCurrentMonthOverallBudget().getValue();
        Long spent = viewModel.getCurrentMonthExpense().getValue();

        long budgetPaise = (b != null) ? b.getAmountInPaise() : 0L;
        long spentPaise = (spent != null) ? spent : 0L;
        long remainingPaise = budgetPaise - spentPaise;

        binding.tvMonthlySpent.setText("Spent: " + CurrencyUtils.formatAmount(spentPaise, requireContext()));

        if (budgetPaise > 0) {
            binding.tvRemainingBudgetBadge.setText("Budget: " + CurrencyUtils.formatAmount(budgetPaise, requireContext()));
            int progress = (int) Math.min(100, Math.max(0, (spentPaise * 100.0) / budgetPaise));
            binding.progressMonthlyBudget.setProgress(progress);

            if (spentPaise >= budgetPaise) {
                binding.tvMonthlyRemaining.setText("Exceeded by: " + CurrencyUtils.formatAmount(spentPaise - budgetPaise, requireContext()));
                binding.tvMonthlyRemaining.setTextColor(ContextCompat.getColor(requireContext(), R.color.spendly_error));
                binding.progressMonthlyBudget.setIndicatorColor(ContextCompat.getColor(requireContext(), R.color.spendly_error));
            } else {
                binding.tvMonthlyRemaining.setText("Remaining: " + CurrencyUtils.formatAmount(remainingPaise, requireContext()));
                if (progress >= 80) {
                    binding.tvMonthlyRemaining.setTextColor(ContextCompat.getColor(requireContext(), R.color.spendly_warning));
                    binding.progressMonthlyBudget.setIndicatorColor(ContextCompat.getColor(requireContext(), R.color.spendly_warning));
                } else {
                    binding.tvMonthlyRemaining.setTextColor(ContextCompat.getColor(requireContext(), R.color.spendly_success));
                    binding.progressMonthlyBudget.setIndicatorColor(ContextCompat.getColor(requireContext(), R.color.spendly_primary));
                }
            }
        } else {
            binding.tvRemainingBudgetBadge.setText("No budget set");
            binding.progressMonthlyBudget.setProgress(0);
            binding.tvMonthlyRemaining.setText("Set a budget in Budgets tab");
            binding.tvMonthlyRemaining.setTextColor(ContextCompat.getColor(requireContext(), R.color.spendly_text_secondary_light));
        }
    }

    private void setupQuickActions() {
        binding.btnQuickAddExpense.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), AddTransactionActivity.class);
            intent.putExtra("EXTRA_TYPE", "EXPENSE");
            startActivity(intent);
        });

        binding.btnQuickAddIncome.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), AddTransactionActivity.class);
            intent.putExtra("EXTRA_TYPE", "INCOME");
            startActivity(intent);
        });

        binding.btnQuickAnalytics.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToTab(R.id.nav_analytics);
            }
        });

        binding.btnQuickBudget.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToTab(R.id.nav_budget);
            }
        });
    }

    private void setupChartTabs() {
        binding.btnTabWeek.setOnClickListener(v -> {
            selectedChartFilter = 0;
            updateTabStyles();
            loadChartData();
        });

        binding.btnTabMonth.setOnClickListener(v -> {
            selectedChartFilter = 1;
            updateTabStyles();
            loadChartData();
        });

        binding.btnTabYear.setOnClickListener(v -> {
            selectedChartFilter = 2;
            updateTabStyles();
            loadChartData();
        });
    }

    private void updateTabStyles() {
        if (!isAdded()) return;
        binding.btnTabWeek.setBackgroundResource(selectedChartFilter == 0 ? R.drawable.bg_tab_selected : R.drawable.bg_tab_unselected);
        binding.btnTabWeek.setTextColor(selectedChartFilter == 0 ? Color.WHITE : ContextCompat.getColor(requireContext(), R.color.spendly_text_secondary_light));

        binding.btnTabMonth.setBackgroundResource(selectedChartFilter == 1 ? R.drawable.bg_tab_selected : R.drawable.bg_tab_unselected);
        binding.btnTabMonth.setTextColor(selectedChartFilter == 1 ? Color.WHITE : ContextCompat.getColor(requireContext(), R.color.spendly_text_secondary_light));

        binding.btnTabYear.setBackgroundResource(selectedChartFilter == 2 ? R.drawable.bg_tab_selected : R.drawable.bg_tab_unselected);
        binding.btnTabYear.setTextColor(selectedChartFilter == 2 ? Color.WHITE : ContextCompat.getColor(requireContext(), R.color.spendly_text_secondary_light));
    }

    private void loadChartData() {
        Calendar cal = Calendar.getInstance();
        long now = cal.getTimeInMillis();
        long start, end;

        if (selectedChartFilter == 0) { // Week
            start = DateUtils.getStartOfWeek(now);
            end = DateUtils.getEndOfWeek(now);
        } else if (selectedChartFilter == 1) { // Month
            start = DateUtils.getStartOfMonth(cal.get(Calendar.MONTH) + 1, cal.get(Calendar.YEAR));
            end = DateUtils.getEndOfMonth(cal.get(Calendar.MONTH) + 1, cal.get(Calendar.YEAR));
        } else { // Year
            start = DateUtils.getStartOfYear(cal.get(Calendar.YEAR));
            end = DateUtils.getEndOfYear(cal.get(Calendar.YEAR));
        }

        viewModel.getTransactionsBetween(start, end).observe(getViewLifecycleOwner(), list -> {
            List<SpendlyBarChartView.BarItem> barItems = new ArrayList<>();
            if (selectedChartFilter == 0) {
                // 7 days of week
                String[] days = new String[]{"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
                long[] dailyExpenses = new long[7];
                if (list != null) {
                    for (TransactionEntity t : list) {
                        if ("EXPENSE".equalsIgnoreCase(t.getType())) {
                            Calendar c = Calendar.getInstance();
                            c.setTimeInMillis(t.getTransactionDate());
                            int dayIdx = c.get(Calendar.DAY_OF_WEEK) - 1; // 0 to 6
                            if (dayIdx >= 0 && dayIdx < 7) {
                                dailyExpenses[dayIdx] += t.getAmountInPaise();
                            }
                        }
                    }
                }
                for (int i = 0; i < 7; i++) {
                    barItems.add(new SpendlyBarChartView.BarItem(days[i], dailyExpenses[i]));
                }
            } else if (selectedChartFilter == 1) {
                // 4 weeks of month
                long[] weekExpenses = new long[4];
                if (list != null) {
                    for (TransactionEntity t : list) {
                        if ("EXPENSE".equalsIgnoreCase(t.getType())) {
                            Calendar c = Calendar.getInstance();
                            c.setTimeInMillis(t.getTransactionDate());
                            int day = c.get(Calendar.DAY_OF_MONTH);
                            int weekIdx = Math.min(3, (day - 1) / 7);
                            weekExpenses[weekIdx] += t.getAmountInPaise();
                        }
                    }
                }
                barItems.add(new SpendlyBarChartView.BarItem("W1", weekExpenses[0]));
                barItems.add(new SpendlyBarChartView.BarItem("W2", weekExpenses[1]));
                barItems.add(new SpendlyBarChartView.BarItem("W3", weekExpenses[2]));
                barItems.add(new SpendlyBarChartView.BarItem("W4", weekExpenses[3]));
            } else {
                // 12 months
                String[] months = new String[]{"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
                long[] monthExpenses = new long[12];
                if (list != null) {
                    for (TransactionEntity t : list) {
                        if ("EXPENSE".equalsIgnoreCase(t.getType())) {
                            Calendar c = Calendar.getInstance();
                            c.setTimeInMillis(t.getTransactionDate());
                            int m = c.get(Calendar.MONTH);
                            if (m >= 0 && m < 12) {
                                monthExpenses[m] += t.getAmountInPaise();
                            }
                        }
                    }
                }
                for (int i = 0; i < 12; i++) {
                    barItems.add(new SpendlyBarChartView.BarItem(months[i], monthExpenses[i]));
                }
            }
            binding.homeBarChart.setItems(barItems);
        });
    }

    @Override
    public void onTransactionClick(TransactionEntity transaction) {
        Intent intent = new Intent(getContext(), AddTransactionActivity.class);
        intent.putExtra("EXTRA_TRANSACTION_ID", transaction.getId());
        startActivity(intent);
    }

    @Override
    public void onTransactionLongClick(TransactionEntity transaction) {
        // Can open edit/delete options
        onTransactionClick(transaction);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
