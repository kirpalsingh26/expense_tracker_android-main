package com.example.expensetracker.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "recurring_transactions")
public class RecurringTransactionEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;
    private String title;
    private long amountInPaise;
    private String type; // "EXPENSE" or "INCOME"
    private long categoryId;
    private String categoryName;
    private String paymentMethod;
    private String notes;
    private String frequency; // "DAILY", "WEEKLY", "MONTHLY", "YEARLY"
    private long nextOccurrence; // epoch millis
    private boolean isActive;
    private long createdAt;

    public RecurringTransactionEntity() {
    }

    @androidx.room.Ignore
    public RecurringTransactionEntity(String title, long amountInPaise, String type, long categoryId,
                                      String categoryName, String paymentMethod, String notes,
                                      String frequency, long nextOccurrence, boolean isActive, long createdAt) {
        this.title = title;
        this.amountInPaise = amountInPaise;
        this.type = type;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.paymentMethod = paymentMethod;
        this.notes = notes;
        this.frequency = frequency;
        this.nextOccurrence = nextOccurrence;
        this.isActive = isActive;
        this.createdAt = createdAt;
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

    public String getFrequency() {
        return frequency;
    }

    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }

    public long getNextOccurrence() {
        return nextOccurrence;
    }

    public void setNextOccurrence(long nextOccurrence) {
        this.nextOccurrence = nextOccurrence;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}
