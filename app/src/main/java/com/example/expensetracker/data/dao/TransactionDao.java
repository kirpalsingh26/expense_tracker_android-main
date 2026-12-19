package com.example.expensetracker.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.expensetracker.data.entity.TransactionEntity;
import com.example.expensetracker.data.model.CategorySum;

import java.util.List;

@Dao
public interface TransactionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(TransactionEntity transaction);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<TransactionEntity> transactions);

    @Update
    int update(TransactionEntity transaction);

    @Delete
    int delete(TransactionEntity transaction);

    @Query("DELETE FROM transactions WHERE id = :id")
    int deleteById(long id);

    @Query("SELECT * FROM transactions WHERE id = :id LIMIT 1")
    TransactionEntity getTransactionById(long id);

    @Query("SELECT * FROM transactions ORDER BY transactionDate DESC, id DESC")
    LiveData<List<TransactionEntity>> getAllTransactionsLive();

    @Query("SELECT * FROM transactions ORDER BY transactionDate DESC, id DESC")
    List<TransactionEntity> getAllTransactionsSync();

    @Query("SELECT * FROM transactions ORDER BY transactionDate DESC, id DESC LIMIT :limit")
    LiveData<List<TransactionEntity>> getRecentTransactionsLive(int limit);

    @Query("SELECT * FROM transactions WHERE transactionDate >= :startTime AND transactionDate <= :endTime ORDER BY transactionDate DESC, id DESC")
    LiveData<List<TransactionEntity>> getTransactionsBetweenLive(long startTime, long endTime);

    @Query("SELECT * FROM transactions WHERE transactionDate >= :startTime AND transactionDate <= :endTime ORDER BY transactionDate DESC, id DESC")
    List<TransactionEntity> getTransactionsBetweenSync(long startTime, long endTime);

    @Query("SELECT COALESCE(SUM(amountInPaise), 0) FROM transactions WHERE type = 'INCOME'")
    LiveData<Long> getTotalIncomeLive();

    @Query("SELECT COALESCE(SUM(amountInPaise), 0) FROM transactions WHERE type = 'EXPENSE'")
    LiveData<Long> getTotalExpenseLive();

    @Query("SELECT COALESCE(SUM(amountInPaise), 0) FROM transactions WHERE type = 'INCOME'")
    long getTotalIncomeSync();

    @Query("SELECT COALESCE(SUM(amountInPaise), 0) FROM transactions WHERE type = 'EXPENSE'")
    long getTotalExpenseSync();

    @Query("SELECT COALESCE(SUM(amountInPaise), 0) FROM transactions WHERE type = 'INCOME' AND transactionDate >= :startTime AND transactionDate <= :endTime")
    LiveData<Long> getIncomeBetweenLive(long startTime, long endTime);

    @Query("SELECT COALESCE(SUM(amountInPaise), 0) FROM transactions WHERE type = 'EXPENSE' AND transactionDate >= :startTime AND transactionDate <= :endTime")
    LiveData<Long> getExpenseBetweenLive(long startTime, long endTime);

    @Query("SELECT COALESCE(SUM(amountInPaise), 0) FROM transactions WHERE type = 'INCOME' AND transactionDate >= :startTime AND transactionDate <= :endTime")
    long getIncomeBetweenSync(long startTime, long endTime);

    @Query("SELECT COALESCE(SUM(amountInPaise), 0) FROM transactions WHERE type = 'EXPENSE' AND transactionDate >= :startTime AND transactionDate <= :endTime")
    long getExpenseBetweenSync(long startTime, long endTime);

    @Query("SELECT categoryId, categoryName, COALESCE(SUM(amountInPaise), 0) as totalAmountInPaise FROM transactions " +
           "WHERE type = 'EXPENSE' AND transactionDate >= :startTime AND transactionDate <= :endTime " +
           "GROUP BY categoryId, categoryName ORDER BY totalAmountInPaise DESC")
    LiveData<List<CategorySum>> getExpenseByCategoryBetweenLive(long startTime, long endTime);

    @Query("SELECT categoryId, categoryName, COALESCE(SUM(amountInPaise), 0) as totalAmountInPaise FROM transactions " +
           "WHERE type = 'EXPENSE' AND transactionDate >= :startTime AND transactionDate <= :endTime " +
           "GROUP BY categoryId, categoryName ORDER BY totalAmountInPaise DESC")
    List<CategorySum> getExpenseByCategoryBetweenSync(long startTime, long endTime);

    @Query("SELECT COALESCE(SUM(amountInPaise), 0) FROM transactions WHERE type = 'EXPENSE' AND categoryId = :categoryId AND transactionDate >= :startTime AND transactionDate <= :endTime")
    LiveData<Long> getExpenseForCategoryBetweenLive(long categoryId, long startTime, long endTime);

    @Query("SELECT COALESCE(SUM(amountInPaise), 0) FROM transactions WHERE type = 'EXPENSE' AND categoryId = :categoryId AND transactionDate >= :startTime AND transactionDate <= :endTime")
    long getExpenseForCategoryBetweenSync(long categoryId, long startTime, long endTime);

    @Query("DELETE FROM transactions")
    void clearAll();
}
