package com.example.expensetracker.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.expensetracker.data.dao.BudgetDao;
import com.example.expensetracker.data.dao.CategoryDao;
import com.example.expensetracker.data.dao.RecurringTransactionDao;
import com.example.expensetracker.data.dao.TransactionDao;
import com.example.expensetracker.data.database.SpendlyDatabase;
import com.example.expensetracker.data.entity.BudgetEntity;
import com.example.expensetracker.data.entity.CategoryEntity;
import com.example.expensetracker.data.entity.RecurringTransactionEntity;
import com.example.expensetracker.data.entity.TransactionEntity;
import com.example.expensetracker.data.model.CategorySum;

import java.util.Calendar;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;

public class SpendlyRepository {

    private final TransactionDao transactionDao;
    private final CategoryDao categoryDao;
    private final BudgetDao budgetDao;
    private final RecurringTransactionDao recurringTransactionDao;
    private static volatile SpendlyRepository INSTANCE;

    public SpendlyRepository(Application application) {
        SpendlyDatabase db = SpendlyDatabase.getInstance(application);
        this.transactionDao = db.transactionDao();
        this.categoryDao = db.categoryDao();
        this.budgetDao = db.budgetDao();
        this.recurringTransactionDao = db.recurringTransactionDao();
    }

    public static SpendlyRepository getInstance(Application application) {
        if (INSTANCE == null) {
            synchronized (SpendlyRepository.class) {
                if (INSTANCE == null) {
                    INSTANCE = new SpendlyRepository(application);
                }
            }
        }
        return INSTANCE;
    }

    // ================= Transaction Methods ================= //

    public void insertTransaction(TransactionEntity transaction, Runnable onComplete) {
        SpendlyDatabase.databaseWriteExecutor.execute(() -> {
            transactionDao.insert(transaction);
            if (onComplete != null) onComplete.run();
        });
    }

    public void updateTransaction(TransactionEntity transaction, Runnable onComplete) {
        SpendlyDatabase.databaseWriteExecutor.execute(() -> {
            transactionDao.update(transaction);
            if (onComplete != null) onComplete.run();
        });
    }

    public void deleteTransaction(TransactionEntity transaction, Runnable onComplete) {
        SpendlyDatabase.databaseWriteExecutor.execute(() -> {
            transactionDao.delete(transaction);
            if (onComplete != null) onComplete.run();
        });
    }

    public void deleteTransactionById(long id, Runnable onComplete) {
        SpendlyDatabase.databaseWriteExecutor.execute(() -> {
            transactionDao.deleteById(id);
            if (onComplete != null) onComplete.run();
        });
    }

    public LiveData<List<TransactionEntity>> getAllTransactionsLive() {
        return transactionDao.getAllTransactionsLive();
    }

    public LiveData<List<TransactionEntity>> getRecentTransactionsLive(int limit) {
        return transactionDao.getRecentTransactionsLive(limit);
    }

    public LiveData<List<TransactionEntity>> getTransactionsBetweenLive(long startTime, long endTime) {
        return transactionDao.getTransactionsBetweenLive(startTime, endTime);
    }

    public LiveData<Long> getTotalIncomeLive() {
        return transactionDao.getTotalIncomeLive();
    }

    public LiveData<Long> getTotalExpenseLive() {
        return transactionDao.getTotalExpenseLive();
    }

    public LiveData<Long> getIncomeBetweenLive(long startTime, long endTime) {
        return transactionDao.getIncomeBetweenLive(startTime, endTime);
    }

    public LiveData<Long> getExpenseBetweenLive(long startTime, long endTime) {
        return transactionDao.getExpenseBetweenLive(startTime, endTime);
    }

    public LiveData<List<CategorySum>> getExpenseByCategoryBetweenLive(long startTime, long endTime) {
        return transactionDao.getExpenseByCategoryBetweenLive(startTime, endTime);
    }

    public LiveData<Long> getExpenseForCategoryBetweenLive(long categoryId, long startTime, long endTime) {
        return transactionDao.getExpenseForCategoryBetweenLive(categoryId, startTime, endTime);
    }

    public List<TransactionEntity> getAllTransactionsSync() {
        return transactionDao.getAllTransactionsSync();
    }

    public <T> Future<T> executeAsync(Callable<T> callable) {
        return SpendlyDatabase.databaseWriteExecutor.submit(callable);
    }

    // ================= Category Methods ================= //

    public LiveData<List<CategoryEntity>> getAllCategoriesLive() {
        return categoryDao.getAllCategoriesLive();
    }

    public LiveData<List<CategoryEntity>> getCategoriesByTypeLive(String type) {
        return categoryDao.getCategoriesByTypeLive(type);
    }

    public void insertCategory(CategoryEntity category, Runnable onComplete) {
        SpendlyDatabase.databaseWriteExecutor.execute(() -> {
            categoryDao.insert(category);
            if (onComplete != null) onComplete.run();
        });
    }

    // ================= Budget Methods ================= //

    public void insertOrUpdateBudget(BudgetEntity budget, Runnable onComplete) {
        SpendlyDatabase.databaseWriteExecutor.execute(() -> {
            BudgetEntity existing = budgetDao.getBudgetSync(budget.getCategoryId(), budget.getMonth(), budget.getYear());
            if (existing != null) {
                budget.setId(existing.getId());
                budgetDao.update(budget);
            } else {
                budgetDao.insert(budget);
            }
            if (onComplete != null) onComplete.run();
        });
    }

    public void deleteBudget(BudgetEntity budget, Runnable onComplete) {
        SpendlyDatabase.databaseWriteExecutor.execute(() -> {
            budgetDao.delete(budget);
            if (onComplete != null) onComplete.run();
        });
    }

    public LiveData<BudgetEntity> getOverallBudgetLive(int month, int year) {
        return budgetDao.getOverallBudgetLive(month, year);
    }

    public LiveData<List<BudgetEntity>> getAllBudgetsForMonthLive(int month, int year) {
        return budgetDao.getAllBudgetsForMonthLive(month, year);
    }

    public LiveData<List<BudgetEntity>> getAllBudgetsLive() {
        return budgetDao.getAllBudgetsLive();
    }

    public LiveData<BudgetEntity> getBudgetLive(long categoryId, int month, int year) {
        return budgetDao.getBudgetLive(categoryId, month, year);
    }

    // ================= Recurring Transactions ================= //

    public void insertRecurring(RecurringTransactionEntity recurring, Runnable onComplete) {
        SpendlyDatabase.databaseWriteExecutor.execute(() -> {
            recurringTransactionDao.insert(recurring);
            if (onComplete != null) onComplete.run();
        });
    }

    public void updateRecurring(RecurringTransactionEntity recurring, Runnable onComplete) {
        SpendlyDatabase.databaseWriteExecutor.execute(() -> {
            recurringTransactionDao.update(recurring);
            if (onComplete != null) onComplete.run();
        });
    }

    public void deleteRecurring(RecurringTransactionEntity recurring, Runnable onComplete) {
        SpendlyDatabase.databaseWriteExecutor.execute(() -> {
            recurringTransactionDao.delete(recurring);
            if (onComplete != null) onComplete.run();
        });
    }

    public LiveData<List<RecurringTransactionEntity>> getAllRecurringLive() {
        return recurringTransactionDao.getAllRecurringLive();
    }

    public void processDueRecurringTransactions(Runnable onComplete) {
        SpendlyDatabase.databaseWriteExecutor.execute(() -> {
            long now = System.currentTimeMillis();
            List<RecurringTransactionEntity> due = recurringTransactionDao.getDueRecurringTransactions(now);
            for (RecurringTransactionEntity r : due) {
                // Insert transaction record
                TransactionEntity t = new TransactionEntity(
                        r.getTitle(),
                        r.getAmountInPaise(),
                        r.getType(),
                        r.getCategoryId(),
                        r.getCategoryName(),
                        r.getNextOccurrence(),
                        r.getPaymentMethod(),
                        "Recurring: " + (r.getNotes() != null ? r.getNotes() : ""),
                        now,
                        now
                );
                transactionDao.insert(t);

                // Compute next occurrence
                Calendar cal = Calendar.getInstance();
                cal.setTimeInMillis(r.getNextOccurrence());
                String freq = r.getFrequency() != null ? r.getFrequency().toUpperCase() : "MONTHLY";
                if ("DAILY".equals(freq)) {
                    cal.add(Calendar.DAY_OF_YEAR, 1);
                } else if ("WEEKLY".equals(freq)) {
                    cal.add(Calendar.WEEK_OF_YEAR, 1);
                } else if ("YEARLY".equals(freq)) {
                    cal.add(Calendar.YEAR, 1);
                } else { // MONTHLY default
                    cal.add(Calendar.MONTH, 1);
                }
                r.setNextOccurrence(cal.getTimeInMillis());
                recurringTransactionDao.update(r);
            }
            if (onComplete != null) onComplete.run();
        });
    }

    public void restoreData(List<TransactionEntity> transactions, List<BudgetEntity> budgets, Runnable onComplete) {
        SpendlyDatabase.databaseWriteExecutor.execute(() -> {
            if (transactions != null && !transactions.isEmpty()) {
                transactionDao.clearAll();
                transactionDao.insertAll(transactions);
            }
            if (budgets != null && !budgets.isEmpty()) {
                budgetDao.clearAll();
                budgetDao.insertAll(budgets);
            }
            if (onComplete != null) onComplete.run();
        });
    }
}
