package com.example.expensetracker.data.entity;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
    tableName = "transactions",
    indices = {
        @Index(value = {"transactionDate"}),
        @Index(value = {"type"}),
        @Index(value = {"categoryId"})
    }
)
public class TransactionEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;
    private String title;
    private long amountInPaise;
    private String type; // "EXPENSE" or "INCOME"
    private long categoryId;
    private String categoryName;
    private long transactionDate;
    private String paymentMethod;
    private String notes;
    private long createdAt;
    private long updatedAt;

    public TransactionEntity() {
    }

    @androidx.room.Ignore
    public TransactionEntity(String title, long amountInPaise, String type, long categoryId,
                             String categoryName, long transactionDate, String paymentMethod,
                             String notes, long createdAt, long updatedAt) {
        this.title = title;
        this.amountInPaise = amountInPaise;
        this.type = type;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.transactionDate = transactionDate;
        this.paymentMethod = paymentMethod;
        this.notes = notes;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public long getAmountInPaise() {
        return amountInPaise;
    }

    public void setAmountInPaise(long amountInPaise) {
        this.amountInPaise = amountInPaise;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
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

    public long getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(long transactionDate) {
        this.transactionDate = transactionDate;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }
}
