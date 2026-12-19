package com.example.expensetracker.data.model;

public class CategorySum {
    public long categoryId;
    public String categoryName;
    public long totalAmountInPaise;

    public CategorySum() {
    }

    @androidx.room.Ignore
    public CategorySum(long categoryId, String categoryName, long totalAmountInPaise) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.totalAmountInPaise = totalAmountInPaise;
    }
}
