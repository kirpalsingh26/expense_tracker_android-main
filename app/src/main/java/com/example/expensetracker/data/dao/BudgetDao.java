package com.example.expensetracker.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.expensetracker.data.entity.BudgetEntity;

import java.util.List;

@Dao
public interface BudgetDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(BudgetEntity budget);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<BudgetEntity> budgets);

    @Update
    int update(BudgetEntity budget);

    @Delete
    int delete(BudgetEntity budget);

    @Query("DELETE FROM budgets WHERE id = :id")
    int deleteById(long id);

    @Query("SELECT * FROM budgets WHERE categoryId = :categoryId AND month = :month AND year = :year LIMIT 1")
    LiveData<BudgetEntity> getBudgetLive(long categoryId, int month, int year);

    @Query("SELECT * FROM budgets WHERE categoryId = :categoryId AND month = :month AND year = :year LIMIT 1")
    BudgetEntity getBudgetSync(long categoryId, int month, int year);

    @Query("SELECT * FROM budgets WHERE categoryId = 0 AND month = :month AND year = :year LIMIT 1")
    LiveData<BudgetEntity> getOverallBudgetLive(int month, int year);

    @Query("SELECT * FROM budgets WHERE categoryId = 0 AND month = :month AND year = :year LIMIT 1")
    BudgetEntity getOverallBudgetSync(int month, int year);

    @Query("SELECT * FROM budgets WHERE month = :month AND year = :year ORDER BY categoryId ASC")
    LiveData<List<BudgetEntity>> getAllBudgetsForMonthLive(int month, int year);

    @Query("SELECT * FROM budgets WHERE month = :month AND year = :year ORDER BY categoryId ASC")
    List<BudgetEntity> getAllBudgetsForMonthSync(int month, int year);

    @Query("SELECT * FROM budgets ORDER BY year DESC, month DESC, categoryId ASC")
    LiveData<List<BudgetEntity>> getAllBudgetsLive();

    @Query("SELECT * FROM budgets ORDER BY year DESC, month DESC, categoryId ASC")
    List<BudgetEntity> getAllBudgetsSync();

    @Query("DELETE FROM budgets")
    void clearAll();
}
