package com.example.expensetracker.ui.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.expensetracker.data.entity.BudgetEntity;
import com.example.expensetracker.data.entity.CategoryEntity;
import com.example.expensetracker.data.entity.RecurringTransactionEntity;
import com.example.expensetracker.data.entity.TransactionEntity;
import com.example.expensetracker.data.model.CategorySum;
import com.example.expensetracker.data.repository.SpendlyRepository;
import com.example.expensetracker.utils.DateUtils;

import java.util.Calendar;
import java.util.List;

public class SpendlyViewModel extends AndroidViewModel {

    private final SpendlyRepository repository;

    private final LiveData<Long> totalIncome;
    private final LiveData<Long> totalExpense;
    private final MediatorLiveData<Long> totalBalance = new MediatorLiveData<>();

    private final LiveData<List<TransactionEntity>> recentTransactions;
    private final LiveData<List<TransactionEntity>> allTransactions;
    private final LiveData<List<CategoryEntity>> allCategories;

    private final LiveData<Long> currentMonthExpense;
    private final LiveData<Long> currentMonthIncome;
    private final LiveData<BudgetEntity> currentMonthOverallBudget;
    private final MediatorLiveData<Long> remainingBudget = new MediatorLiveData<>();

    private final int currentMonth;
    private final int currentYear;

    public SpendlyViewModel(@NonNull Application application) {
        super(application);
        repository = SpendlyRepository.getInstance(application);

        Calendar cal = Calendar.getInstance();
        currentMonth = cal.get(Calendar.MONTH) + 1; // 1-12
        currentYear = cal.get(Calendar.YEAR);

        long startOfMonth = DateUtils.getStartOfMonth(currentMonth, currentYear);
        long endOfMonth = DateUtils.getEndOfMonth(currentMonth, currentYear);

        totalIncome = repository.getTotalIncomeLive();
        totalExpense = repository.getTotalExpenseLive();

        // Calculate Total Balance = Income - Expense
        totalBalance.addSource(totalIncome, inc -> recalculateBalance());
        totalBalance.addSource(totalExpense, exp -> recalculateBalance());

        recentTransactions = repository.getRecentTransactionsLive(5);
        allTransactions = repository.getAllTransactionsLive();
        allCategories = repository.getAllCategoriesLive();

        currentMonthExpense = repository.getExpenseBetweenLive(startOfMonth, endOfMonth);
        currentMonthIncome = repository.getIncomeBetweenLive(startOfMonth, endOfMonth);
        currentMonthOverallBudget = repository.getOverallBudgetLive(currentMonth, currentYear);

        // Calculate Remaining Budget = Budget - Expense
        remainingBudget.addSource(currentMonthOverallBudget, b -> recalculateRemainingBudget());
        remainingBudget.addSource(currentMonthExpense, exp -> recalculateRemainingBudget());

        // Process recurring transactions
        repository.processDueRecurringTransactions(null);
    }

    private void recalculateBalance() {
        long inc = totalIncome.getValue() != null ? totalIncome.getValue() : 0L;
        long exp = totalExpense.getValue() != null ? totalExpense.getValue() : 0L;
        totalBalance.setValue(inc - exp);
    }

    private void recalculateRemainingBudget() {
        BudgetEntity b = currentMonthOverallBudget.getValue();
        long budgetPaise = (b != null) ? b.getAmountInPaise() : 0L;
        long exp = currentMonthExpense.getValue() != null ? currentMonthExpense.getValue() : 0L;
        remainingBudget.setValue(budgetPaise - exp);
    }

    public LiveData<Long> getTotalIncome() {
        return totalIncome;
    }

    public LiveData<Long> getTotalExpense() {
        return totalExpense;
    }

    public LiveData<Long> getTotalBalance() {
        return totalBalance;
    }

    public LiveData<List<TransactionEntity>> getRecentTransactions() {
        return recentTransactions;
    }

    public LiveData<List<TransactionEntity>> getAllTransactions() {
        return allTransactions;
    }

    public LiveData<List<CategoryEntity>> getAllCategories() {
        return allCategories;
    }

    public LiveData<List<CategoryEntity>> getCategoriesByType(String type) {
        return repository.getCategoriesByTypeLive(type);
    }

    public LiveData<Long> getCurrentMonthExpense() {
        return currentMonthExpense;
    }

    public LiveData<Long> getCurrentMonthIncome() {
        return currentMonthIncome;
    }

    public LiveData<BudgetEntity> getCurrentMonthOverallBudget() {
        return currentMonthOverallBudget;
    }

    public LiveData<Long> getRemainingBudget() {
        return remainingBudget;
    }

    public int getCurrentMonth() {
        return currentMonth;
    }

    public int getCurrentYear() {
        return currentYear;
    }

    // Dynamic queries
    public LiveData<Long> getExpenseBetween(long start, long end) {
        return repository.getExpenseBetweenLive(start, end);
    }

    public LiveData<Long> getIncomeBetween(long start, long end) {
        return repository.getIncomeBetweenLive(start, end);
    }

    public LiveData<List<TransactionEntity>> getTransactionsBetween(long start, long end) {
        return repository.getTransactionsBetweenLive(start, end);
    }

    public LiveData<List<CategorySum>> getExpenseByCategoryBetween(long start, long end) {
        return repository.getExpenseByCategoryBetweenLive(start, end);
    }

    public LiveData<List<BudgetEntity>> getAllBudgetsForMonth(int month, int year) {
        return repository.getAllBudgetsForMonthLive(month, year);
    }

    public LiveData<Long> getExpenseForCategoryBetween(long categoryId, long start, long end) {
        return repository.getExpenseForCategoryBetweenLive(categoryId, start, end);
    }

    public LiveData<List<RecurringTransactionEntity>> getAllRecurring() {
        return repository.getAllRecurringLive();
    }

    // CRUD
    public void addTransaction(TransactionEntity transaction, Runnable onComplete) {
        repository.insertTransaction(transaction, onComplete);
    }

    public void updateTransaction(TransactionEntity transaction, Runnable onComplete) {
        repository.updateTransaction(transaction, onComplete);
    }

    public void deleteTransaction(TransactionEntity transaction, Runnable onComplete) {
        repository.deleteTransaction(transaction, onComplete);
    }

    public void deleteTransactionById(long id, Runnable onComplete) {
        repository.deleteTransactionById(id, onComplete);
    }

    public void saveBudget(BudgetEntity budget, Runnable onComplete) {
        repository.insertOrUpdateBudget(budget, onComplete);
    }

    public void deleteBudget(BudgetEntity budget, Runnable onComplete) {
        repository.deleteBudget(budget, onComplete);
    }

    public void addRecurring(RecurringTransactionEntity recurring, Runnable onComplete) {
        repository.insertRecurring(recurring, onComplete);
    }

    public void updateRecurring(RecurringTransactionEntity recurring, Runnable onComplete) {
        repository.updateRecurring(recurring, onComplete);
    }

    public void deleteRecurring(RecurringTransactionEntity recurring, Runnable onComplete) {
        repository.deleteRecurring(recurring, onComplete);
    }

    public SpendlyRepository getRepository() {
        return repository;
    }
}
