# 💎 Spendly - Premium Personal Finance Manager for Android

Spendly is a modern, high-performance personal finance management application for Android built using **Java 17**, **Room Database**, and the **MVVM Architecture** (Model-View-ViewModel with LiveData).

Transformed from a basic SQLite expense tracker, Spendly brings a comprehensive fintech dashboard, income and expense management, analytics with interactive charts, category and monthly budgets with alerts, DayNight theming, and data export/backup capabilities—all while preserving existing SQLite database records via an automated zero-data-loss migration engine.

---

## ✨ Features

### 📊 1. Financial Dashboard
- **Dynamic Greeting & Header**: Personalized greeting, live date, and direct profile/settings shortcut.
- **Total Balance Card**: Real-time balance calculation (`Balance = Total Income - Total Expenses`) with total income and total expense counters.
- **Monthly Spending Overview**: Monthly expenses, income, assigned monthly budget limit, remaining budget, and an adaptive progress bar.
- **Interactive Spending Chart**: Visual daily and periodic spending bar chart.
- **Recent Transactions**: Quick view of recent transactions with category icons, timestamps, amounts, and income/expense color badges.
- **Quick Action Shortcuts**: Direct triggers for Add Expense, Add Income, Analytics, and Budget management.

### 💳 2. Transaction Management
- **Add / Edit / Delete Transactions**: Dual-mode toggle for Income and Expense.
- **Category Selector**: Comprehensive predefined categories (Food & Dining, Shopping, Transport, Entertainment, Bills & Utilities, Healthcare, Salary, Investment, Freelance, etc.) with custom icon badges.
- **Integer Precision**: Currency engine powered by integer paise/cents (`long`) to eliminate floating-point calculation inaccuracies.
- **Interactive History Screen**: Full-text search by title/notes, filter by transaction type (All / Expense / Income), and sort order.
- **Safe Deletion**: Two-step alert confirmation before deleting transactions, with immediate balance recalculation.

### 📈 3. Analytics & Visualizations
- **Donut Expense Chart**: Custom lightweight hardware-accelerated Canvas donut chart showing proportional breakdown per category.
- **Top Spending Category**: Highlights the highest expenditure category and exact contribution percentage.
- **Daily Spending Average**: Automatic statistical computation of daily expense rate.
- **Periodic Spending Bar Chart**: Visual comparison of daily spending.

### 🎯 4. Budget Management & Alerts
- **Monthly Overall Budget**: Set and update global monthly spending limits.
- **Category-Wise Budgets**: Individual limits per category with live spent tracking.
- **Visual Progress & Alerts**:
  - Green (Normal): Spending < 80%
  - Amber (Warning): Spending ≥ 80% and < 100%
  - Red (Over Budget): Spending ≥ 100%

### 🎨 5. Modern Fintech Design & Theming
- **Material 3 Design System**: Rounded corners, consistent padding, subtle elevation, and fintech color palette:
  - Primary Brand: `#635BFF`
  - Success: `#16B981`
  - Warning: `#F59E0B`
  - Error: `#EF4444`
  - Dark Surface: `#101827` / `#1E293B`
  - Light Surface: `#F5F7FB` / `#FFFFFF`
- **DayNight Theming**: Seamless switching between Light, Dark, and System Default themes with immediate persistence.

### ⚙️ 6. Settings, Export & Backup
- **Currency Selection**: Support for ₹ (INR), $ (USD), € (EUR), and £ (GBP).
- **CSV Data Export**: Generate and share complete transaction logs formatted for Microsoft Excel / Google Sheets via Android FileProvider.
- **JSON Backup & Restore**: Full database backup and restoration capability.
- **Automated Data Migration**: Built-in `LegacyDataMigrator` automatically checks for legacy `ExpenseManager.db` records on startup and imports them seamlessly into Room with zero data loss.

---

## 🛠️ Architecture & Tech Stack

- **Language**: Java 17
- **UI Architecture**: MVVM (Model-View-ViewModel) + Repository Pattern
- **UI Framework**: Android XML with Material Design Components (MDC)
- **Reactive State**: `LiveData`, `MediatorLiveData`, and `ViewModel` (Android Jetpack Lifecycle 2.8.7)
- **Local Persistence**: Android Jetpack Room 2.6.1 (SQLite engine)
- **Charts**: Custom hardware-accelerated Canvas Views (`SpendlyDonutChartView`, `SpendlyBarChartView`)
- **Compatibility**: Android API 24+ (Android 7.0 Nougat to Android 16+)
- **Build System**: Gradle 8.13 with Android Gradle Plugin (AGP) 8.13.2

---

## 📂 Project Structure

```
app/src/main/java/com/example/expensetracker/
├── data/
│   ├── dao/
│   │   ├── BudgetDao.java
│   │   ├── CategoryDao.java
│   │   ├── RecurringTransactionDao.java
│   │   └── TransactionDao.java
│   ├── database/
│   │   ├── LegacyDataMigrator.java
│   │   └── SpendlyDatabase.java
│   ├── entity/
│   │   ├── BudgetEntity.java
│   │   ├── CategoryEntity.java
│   │   ├── RecurringTransactionEntity.java
│   │   └── TransactionEntity.java
│   ├── model/
│   │   └── CategorySum.java
│   └── repository/
│       └── SpendlyRepository.java
├── ui/
│   ├── adapter/
│   │   ├── BudgetAdapter.java
│   │   └── TransactionAdapter.java
│   ├── analytics/
│   │   └── AnalyticsFragment.java
│   ├── budget/
│   │   └── BudgetFragment.java
│   ├── charts/
│   │   ├── SpendlyBarChartView.java
│   │   └── SpendlyDonutChartView.java
│   ├── history/
│   │   └── TransactionHistoryActivity.java
│   ├── home/
│   │   └── HomeFragment.java
│   ├── settings/
│   │   └── SettingsFragment.java
│   ├── transaction/
│   │   └── AddTransactionActivity.java
│   └── viewmodel/
│       └── SpendlyViewModel.java
├── utils/
│   ├── BackupHelper.java
│   ├── CsvExportHelper.java
│   ├── CurrencyUtils.java
│   ├── DateUtils.java
│   ├── NotificationHelper.java
│   └── ThemeManager.java
├── MainActivity.java
├── SplashActivity.java
├── AddExpenseActivity.java (backward compatibility shim)
└── DatabaseHelper.java (legacy reference)
```

---

## 🚀 Building & Running

### Prerequisites
- Android Studio Ladybug / Meerkat or later (or command line tools)
- JDK 17 (`JAVA_HOME` pointing to OpenJDK 17)
- Android SDK with Platform 36 (or 34+) and Build-Tools

### Build APK
```bash
./gradlew assembleDebug
```
The debug APK will be generated at `app/build/outputs/apk/debug/app-debug.apk`.

### Install to Connected Device / Emulator
```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.example.expensetracker/.SplashActivity
```

---

## 📄 License
This project is licensed under the Apache License 2.0.
