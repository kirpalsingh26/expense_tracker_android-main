package com.example.expensetracker.data.database;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.example.expensetracker.data.dao.CategoryDao;
import com.example.expensetracker.data.dao.TransactionDao;
import com.example.expensetracker.data.entity.CategoryEntity;
import com.example.expensetracker.data.entity.TransactionEntity;

import java.io.File;

public class LegacyDataMigrator {

    private static final String TAG = "LegacyDataMigrator";
    private static final String PREFS_NAME = "spendly_prefs";
    private static final String KEY_MIGRATED = "legacy_migrated_v1";
    private static final String OLD_DB_NAME = "ExpenseManager.db";

    public static void checkAndMigrate(Context context, SpendlyDatabase database) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        if (prefs.getBoolean(KEY_MIGRATED, false)) {
            Log.d(TAG, "Legacy data already migrated.");
            return;
        }

        File oldDbFile = context.getDatabasePath(OLD_DB_NAME);
        if (!oldDbFile.exists()) {
            Log.d(TAG, "No legacy database found at " + oldDbFile.getAbsolutePath());
            prefs.edit().putBoolean(KEY_MIGRATED, true).apply();
            return;
        }

        SQLiteDatabase oldDb = null;
        try {
            oldDb = SQLiteDatabase.openDatabase(oldDbFile.getAbsolutePath(), null, SQLiteDatabase.OPEN_READONLY);
            // Verify table exists
            Cursor tableCheck = oldDb.rawQuery(
                    "SELECT name FROM sqlite_master WHERE type='table' AND name='expenses'", null);
            if (tableCheck == null || !tableCheck.moveToFirst()) {
                if (tableCheck != null) tableCheck.close();
                prefs.edit().putBoolean(KEY_MIGRATED, true).apply();
                return;
            }
            tableCheck.close();

            Cursor cursor = oldDb.rawQuery("SELECT ID, TITLE, AMOUNT FROM expenses ORDER BY ID ASC", null);
            if (cursor != null) {
                TransactionDao transactionDao = database.transactionDao();
                CategoryDao categoryDao = database.categoryDao();

                long now = System.currentTimeMillis();
                int migratedCount = 0;

                while (cursor.moveToNext()) {
                    String title = cursor.getString(1);
                    String amountStr = cursor.getString(2);

                    long amountInPaise = 0;
                    try {
                        double val = Double.parseDouble(amountStr.trim());
                        amountInPaise = Math.round(val * 100);
                    } catch (Exception e) {
                        Log.e(TAG, "Error parsing amount: " + amountStr, e);
                    }

                    if (amountInPaise <= 0) {
                        amountInPaise = 10000; // default 100 INR if missing
                    }

                    // Auto-categorize based on title
                    String catName = "Other";
                    if (title != null) {
                        String lower = title.toLowerCase();
                        if (lower.contains("book") || lower.contains("study") || lower.contains("course")) {
                            catName = "Education";
                        } else if (lower.contains("food") || lower.contains("coffee") || lower.contains("tea") ||
                                lower.contains("lunch") || lower.contains("dinner") || lower.contains("pizza")) {
                            catName = "Food & Dining";
                        } else if (lower.contains("grocer") || lower.contains("milk") || lower.contains("fruit")) {
                            catName = "Groceries";
                        } else if (lower.contains("travel") || lower.contains("flight") || lower.contains("hotel")) {
                            catName = "Travel";
                        } else if (lower.contains("cab") || lower.contains("uber") || lower.contains("petrol") || lower.contains("fuel")) {
                            catName = "Transportation";
                        }
                    }

                    long catId = 10; // Default fallback to Other
                    CategoryEntity matchedCategory = categoryDao.getCategoryByName(catName);
                    if (matchedCategory != null) {
                        catId = matchedCategory.getId();
                        catName = matchedCategory.getName();
                    }

                    TransactionEntity entity = new TransactionEntity(
                            title != null ? title : "Expense",
                            amountInPaise,
                            "EXPENSE",
                            catId,
                            catName,
                            now - (migratedCount * 3600000L), // offset by an hour each for natural timeline
                            "Cash",
                            "Migrated from existing Expense Tracker",
                            now,
                            now
                    );
                    transactionDao.insert(entity);
                    migratedCount++;
                }
                cursor.close();
                Log.d(TAG, "Successfully migrated " + migratedCount + " legacy expenses into Spendly.");
            }

            prefs.edit().putBoolean(KEY_MIGRATED, true).apply();
        } catch (Exception e) {
            Log.e(TAG, "Legacy migration error", e);
        } finally {
            if (oldDb != null && oldDb.isOpen()) {
                oldDb.close();
            }
        }
    }
}
