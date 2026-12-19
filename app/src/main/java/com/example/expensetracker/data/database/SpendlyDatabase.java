package com.example.expensetracker.data.database;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.expensetracker.data.dao.BudgetDao;
import com.example.expensetracker.data.dao.CategoryDao;
import com.example.expensetracker.data.dao.RecurringTransactionDao;
import com.example.expensetracker.data.dao.TransactionDao;
import com.example.expensetracker.data.entity.BudgetEntity;
import com.example.expensetracker.data.entity.CategoryEntity;
import com.example.expensetracker.data.entity.RecurringTransactionEntity;
import com.example.expensetracker.data.entity.TransactionEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(
    entities = {
        TransactionEntity.class,
        CategoryEntity.class,
        BudgetEntity.class,
        RecurringTransactionEntity.class
    },
    version = 1,
    exportSchema = false
)
public abstract class SpendlyDatabase extends RoomDatabase {

    private static final String DATABASE_NAME = "spendly.db";
    private static volatile SpendlyDatabase INSTANCE;
    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor = Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public abstract TransactionDao transactionDao();
    public abstract CategoryDao categoryDao();
    public abstract BudgetDao budgetDao();
    public abstract RecurringTransactionDao recurringTransactionDao();

    public static SpendlyDatabase getInstance(final Context context) {
        if (INSTANCE == null) {
            synchronized (SpendlyDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            SpendlyDatabase.class,
                            DATABASE_NAME
                    )
                    .addCallback(new RoomDatabase.Callback() {
                        @Override
                        public void onCreate(@NonNull SupportSQLiteDatabase db) {
                            super.onCreate(db);
                            databaseWriteExecutor.execute(() -> {
                                seedCategories(INSTANCE.categoryDao());
                                LegacyDataMigrator.checkAndMigrate(context.getApplicationContext(), INSTANCE);
                            });
                        }

                        @Override
                        public void onOpen(@NonNull SupportSQLiteDatabase db) {
                            super.onOpen(db);
                            databaseWriteExecutor.execute(() -> {
                                if (INSTANCE.categoryDao().count() == 0) {
                                    seedCategories(INSTANCE.categoryDao());
                                }
                                LegacyDataMigrator.checkAndMigrate(context.getApplicationContext(), INSTANCE);
                            });
                        }
                    })
                    .build();
                }
            }
        }
        return INSTANCE;
    }

    private static void seedCategories(CategoryDao dao) {
        List<CategoryEntity> list = new ArrayList<>();
        // Default Expense Categories
        list.add(new CategoryEntity("Food & Dining", "ic_food", "#FF6B6B", "EXPENSE", true));
        list.add(new CategoryEntity("Shopping", "ic_shopping", "#4ECDC4", "EXPENSE", true));
        list.add(new CategoryEntity("Transportation", "ic_transport", "#45B7D1", "EXPENSE", true));
        list.add(new CategoryEntity("Entertainment", "ic_entertainment", "#96CEB4", "EXPENSE", true));
        list.add(new CategoryEntity("Bills & Utilities", "ic_bills", "#F39C12", "EXPENSE", true));
        list.add(new CategoryEntity("Health", "ic_health", "#E74C3C", "EXPENSE", true));
        list.add(new CategoryEntity("Education", "ic_education", "#9B59B6", "EXPENSE", true));
        list.add(new CategoryEntity("Travel", "ic_travel", "#3498DB", "EXPENSE", true));
        list.add(new CategoryEntity("Groceries", "ic_groceries", "#2ECC71", "EXPENSE", true));
        list.add(new CategoryEntity("Other", "ic_other", "#95A5A6", "EXPENSE", true));

        // Default Income Categories
        list.add(new CategoryEntity("Salary", "ic_salary", "#16B981", "INCOME", true));
        list.add(new CategoryEntity("Freelancing", "ic_freelance", "#3B82F6", "INCOME", true));
        list.add(new CategoryEntity("Business", "ic_business", "#8B5CF6", "INCOME", true));
        list.add(new CategoryEntity("Investments", "ic_investments", "#F59E0B", "INCOME", true));
        list.add(new CategoryEntity("Gifts", "ic_gifts", "#EC4899", "INCOME", true));
        list.add(new CategoryEntity("Other", "ic_other", "#64748B", "INCOME", true));

        dao.insertAll(list);
    }
}
