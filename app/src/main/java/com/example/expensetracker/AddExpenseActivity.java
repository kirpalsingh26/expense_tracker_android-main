package com.example.expensetracker;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.expensetracker.ui.transaction.AddTransactionActivity;

public class AddExpenseActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Seamlessly forward to the upgraded Spendly AddTransactionActivity
        Intent intent = new Intent(this, AddTransactionActivity.class);
        intent.putExtra("EXTRA_TYPE", "EXPENSE");
        if (getIntent().getExtras() != null) {
            intent.putExtras(getIntent().getExtras());
        }
        startActivity(intent);
        finish();
    }
}
