package com.example.expensetracker.ui.analytics;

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

import com.example.expensetracker.R;
import com.example.expensetracker.data.entity.TransactionEntity;
import com.example.expensetracker.data.model.CategorySum;
import com.example.expensetracker.databinding.FragmentAnalyticsBinding;
import com.example.expensetracker.databinding.ItemCategoryBreakdownBinding;
import com.example.expensetracker.ui.charts.SpendlyBarChartView;
import com.example.expensetracker.ui.viewmodel.SpendlyViewModel;
import com.example.expensetracker.utils.CurrencyUtils;
import com.example.expensetracker.utils.DateUtils;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class AnalyticsFragment extends Fragment {

    private FragmentAnalyticsBinding binding;
    private SpendlyViewModel viewModel;
    private int selectedFilter = 1; // 0 = Week, 1 = Month (default), 2 = Year

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAnalyticsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(SpendlyViewModel.class);

        setupTabs();
        loadAnalyticsData();
    }

    private void setupTabs() {
        binding.btnAnalyticsWeek.setOnClickListener(v -> {
            selectedFilter = 0;
            updateTabStyles();
            loadAnalyticsData();
        });

        binding.btnAnalyticsMonth.setOnClickListener(v -> {
            selectedFilter = 1;
            updateTabStyles();
            loadAnalyticsData();
        });

        binding.btnAnalyticsYear.setOnClickListener(v -> {
            selectedFilter = 2;
            updateTabStyles();
            loadAnalyticsData();
        });

        updateTabStyles();
    }

    private void updateTabStyles() {
        if (!isAdded()) return;
        binding.btnAnalyticsWeek.setBackgroundResource(selectedFilter == 0 ? R.drawable.bg_tab_selected : R.drawable.bg_tab_unselected);
        binding.btnAnalyticsWeek.setTextColor(selectedFilter == 0 ? Color.WHITE : ContextCompat.getColor(requireContext(), R.color.spendly_text_secondary_light));

        binding.btnAnalyticsMonth.setBackgroundResource(selectedFilter == 1 ? R.drawable.bg_tab_selected : R.drawable.bg_tab_unselected);
        binding.btnAnalyticsMonth.setTextColor(selectedFilter == 1 ? Color.WHITE : ContextCompat.getColor(requireContext(), R.color.spendly_text_secondary_light));

        binding.btnAnalyticsYear.setBackgroundResource(selectedFilter == 2 ? R.drawable.bg_tab_selected : R.drawable.bg_tab_unselected);
        binding.btnAnalyticsYear.setTextColor(selectedFilter == 2 ? Color.WHITE : ContextCompat.getColor(requireContext(), R.color.spendly_text_secondary_light));
    }

    private void loadAnalyticsData() {
        Calendar cal = Calendar.getInstance();
        long now = cal.getTimeInMillis();
        long start, end;
        int daysCount;

        if (selectedFilter == 0) { // Week
            start = DateUtils.getStartOfWeek(now);
            end = DateUtils.getEndOfWeek(now);
            daysCount = 7;
        } else if (selectedFilter == 1) { // Month
            int month = cal.get(Calendar.MONTH) + 1;
            int year = cal.get(Calendar.YEAR);
            start = DateUtils.getStartOfMonth(month, year);
            end = DateUtils.getEndOfMonth(month, year);
            daysCount = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
        } else { // Year
            int year = cal.get(Calendar.YEAR);
            start = DateUtils.getStartOfYear(year);
            end = DateUtils.getEndOfYear(year);
            daysCount = 365;
        }

        // 1. Observe Category Breakdown
        viewModel.getExpenseByCategoryBetween(start, end).observe(getViewLifecycleOwner(), categorySums -> {
            if (categorySums != null) {
                binding.donutChart.setData(categorySums);
                populateCategoryList(categorySums);
            }
        });

        // 2. Observe Total Expense in Period
        viewModel.getExpenseBetween(start, end).observe(getViewLifecycleOwner(), totalExpense -> {
            long total = totalExpense != null ? totalExpense : 0L;
            binding.tvAnalyticsTotalExpense.setText(CurrencyUtils.formatAmount(total, requireContext()));

            long dailyAvg = daysCount > 0 ? (total / daysCount) : 0L;
            binding.tvAnalyticsDailyAverage.setText(CurrencyUtils.formatAmount(dailyAvg, requireContext()));
        });

        // 3. Observe Transactions for Bar Chart and Top Category
        viewModel.getTransactionsBetween(start, end).observe(getViewLifecycleOwner(), list -> {
            List<SpendlyBarChartView.BarItem> barItems = new ArrayList<>();
            String topCat = "None";
            long topCatAmount = 0;

            if (selectedFilter == 0) {
                String[] days = new String[]{"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
                long[] dailyExpenses = new long[7];
                if (list != null) {
                    for (TransactionEntity t : list) {
                        if ("EXPENSE".equalsIgnoreCase(t.getType())) {
                            Calendar c = Calendar.getInstance();
                            c.setTimeInMillis(t.getTransactionDate());
                            int dayIdx = c.get(Calendar.DAY_OF_WEEK) - 1;
                            if (dayIdx >= 0 && dayIdx < 7) {
                                dailyExpenses[dayIdx] += t.getAmountInPaise();
                            }
                        }
                    }
                }
                for (int i = 0; i < 7; i++) {
                    barItems.add(new SpendlyBarChartView.BarItem(days[i], dailyExpenses[i]));
                }
            } else if (selectedFilter == 1) {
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
            binding.analyticsBarChart.setItems(barItems);
        });
    }

    private void populateCategoryList(List<CategorySum> list) {
        binding.containerCategoryBreakdown.removeAllViews();
        if (list == null || list.isEmpty()) {
            binding.tvAnalyticsTopCategory.setText("None");
            return;
        }

        long total = 0;
        for (CategorySum c : list) {
            total += c.totalAmountInPaise;
        }

        if (total <= 0) {
            binding.tvAnalyticsTopCategory.setText("None");
            return;
        }

        // Top category is the first in descending order
        binding.tvAnalyticsTopCategory.setText(list.get(0).categoryName);

        LayoutInflater inflater = LayoutInflater.from(getContext());
        for (CategorySum c : list) {
            if (c.totalAmountInPaise <= 0) continue;
            ItemCategoryBreakdownBinding itemBinding = ItemCategoryBreakdownBinding.inflate(
                    inflater, binding.containerCategoryBreakdown, false);

            int percent = (int) Math.round((c.totalAmountInPaise * 100.0) / total);
            itemBinding.tvCatBreakdownName.setText(c.categoryName);
            itemBinding.tvCatBreakdownAmount.setText(
                    CurrencyUtils.formatAmount(c.totalAmountInPaise, requireContext()) + " (" + percent + "%)");
            itemBinding.progressCatBreakdown.setProgress(percent);

            binding.containerCategoryBreakdown.addView(itemBinding.getRoot());
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
