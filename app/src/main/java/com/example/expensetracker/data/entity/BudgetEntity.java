package com.example.expensetracker.data.entity;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
    tableName = "budgets",
    indices = {
        @Index(value = {"categoryId", "month", "year"}, unique = true)
    }
)
public class BudgetEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;
    private long categoryId; // 0 indicates total monthly budget
    private String categoryName;
    private long amountInPaise;
    private int month; // 1-12
    private int year;
    private long createdAt;

    public BudgetEntity() {
    }

    @androidx.room.Ignore
    public BudgetEntity(long categoryId, String categoryName, long amountInPaise, int month, int year, long createdAt) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.amountInPaise = amountInPaise;
        this.month = month;
        this.year = year;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(long categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public long getAmountInPaise() {
        return amountInPaise;
    }

    public void setAmountInPaise(long amountInPaise) {
        this.amountInPaise = amountInPaise;
    }

    public int getMonth() {
        return month;
    }

    public void setMonth(int month) {
        this.month = month;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}
