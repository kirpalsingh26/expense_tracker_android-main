package com.example.expensetracker.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.expensetracker.data.entity.RecurringTransactionEntity;

import java.util.List;

@Dao
public interface RecurringTransactionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(RecurringTransactionEntity recurring);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<RecurringTransactionEntity> recurringList);

    @Update
    int update(RecurringTransactionEntity recurring);

    @Delete
    int delete(RecurringTransactionEntity recurring);

    @Query("DELETE FROM recurring_transactions WHERE id = :id")
    int deleteById(long id);

    @Query("SELECT * FROM recurring_transactions WHERE id = :id LIMIT 1")
    RecurringTransactionEntity getById(long id);

    @Query("SELECT * FROM recurring_transactions ORDER BY isActive DESC, nextOccurrence ASC")
    LiveData<List<RecurringTransactionEntity>> getAllRecurringLive();

    @Query("SELECT * FROM recurring_transactions ORDER BY isActive DESC, nextOccurrence ASC")
    List<RecurringTransactionEntity> getAllRecurringSync();

    @Query("SELECT * FROM recurring_transactions WHERE isActive = 1 AND nextOccurrence <= :now")
    List<RecurringTransactionEntity> getDueRecurringTransactions(long now);

    @Query("DELETE FROM recurring_transactions")
    void clearAll();
}
