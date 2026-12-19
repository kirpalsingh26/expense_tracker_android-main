package com.example.expensetracker.utils;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import com.example.expensetracker.data.entity.BudgetEntity;
import com.example.expensetracker.data.entity.TransactionEntity;
import com.example.expensetracker.data.repository.SpendlyRepository;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BackupHelper {

    public static void exportBackup(Context context, List<TransactionEntity> transactions, List<BudgetEntity> budgets) {
        try {
            JSONObject root = new JSONObject();
            root.put("version", 1);
            root.put("appName", "Spendly");
            root.put("exportTime", System.currentTimeMillis());

            // Transactions Array
            JSONArray txArray = new JSONArray();
            if (transactions != null) {
                for (TransactionEntity t : transactions) {
                    JSONObject obj = new JSONObject();
                    obj.put("title", t.getTitle());
                    obj.put("amountInPaise", t.getAmountInPaise());
                    obj.put("type", t.getType());
                    obj.put("categoryId", t.getCategoryId());
                    obj.put("categoryName", t.getCategoryName());
                    obj.put("transactionDate", t.getTransactionDate());
                    obj.put("paymentMethod", t.getPaymentMethod());
                    obj.put("notes", t.getNotes() != null ? t.getNotes() : "");
                    obj.put("createdAt", t.getCreatedAt());
                    obj.put("updatedAt", t.getUpdatedAt());
                    txArray.put(obj);
                }
            }
            root.put("transactions", txArray);

            // Budgets Array
            JSONArray bgArray = new JSONArray();
            if (budgets != null) {
                for (BudgetEntity b : budgets) {
                    JSONObject obj = new JSONObject();
                    obj.put("categoryId", b.getCategoryId());
                    obj.put("categoryName", b.getCategoryName());
                    obj.put("amountInPaise", b.getAmountInPaise());
                    obj.put("month", b.getMonth());
                    obj.put("year", b.getYear());
                    obj.put("createdAt", b.getCreatedAt());
                    bgArray.put(obj);
                }
            }
            root.put("budgets", bgArray);

            File exportDir = new File(context.getExternalFilesDir(null), "exports");
            if (!exportDir.exists()) exportDir.mkdirs();

            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            File jsonFile = new File(exportDir, "Spendly_Backup_" + timeStamp + ".json");
            FileWriter writer = new FileWriter(jsonFile);
            writer.write(root.toString(2));
            writer.flush();
            writer.close();

            Uri uri = FileProvider.getUriForFile(context, context.getPackageName() + ".provider", jsonFile);
            Intent sendIntent = new Intent(Intent.ACTION_SEND);
            sendIntent.setType("application/json");
            sendIntent.putExtra(Intent.EXTRA_STREAM, uri);
            sendIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            context.startActivity(Intent.createChooser(sendIntent, "Backup Spendly Data"));
        } catch (Exception e) {
            Toast.makeText(context, "Error creating backup: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    public static boolean restoreFromUri(Context context, Uri uri, SpendlyRepository repository, Runnable onDone) {
        try {
            BufferedReader reader = new BufferedReader(
                    new java.io.InputStreamReader(context.getContentResolver().openInputStream(uri)));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            reader.close();

            JSONObject root = new JSONObject(sb.toString());
            JSONArray txArray = root.optJSONArray("transactions");
            JSONArray bgArray = root.optJSONArray("budgets");

            List<TransactionEntity> transactions = new ArrayList<>();
            if (txArray != null) {
                for (int i = 0; i < txArray.length(); i++) {
                    JSONObject obj = txArray.getJSONObject(i);
                    TransactionEntity t = new TransactionEntity(
                            obj.getString("title"),
                            obj.getLong("amountInPaise"),
                            obj.getString("type"),
                            obj.optLong("categoryId", 0),
                            obj.optString("categoryName", "General"),
                            obj.getLong("transactionDate"),
                            obj.optString("paymentMethod", "Cash"),
                            obj.optString("notes", ""),
                            obj.optLong("createdAt", System.currentTimeMillis()),
                            obj.optLong("updatedAt", System.currentTimeMillis())
                    );
                    transactions.add(t);
                }
            }

            List<BudgetEntity> budgets = new ArrayList<>();
            if (bgArray != null) {
                for (int i = 0; i < bgArray.length(); i++) {
                    JSONObject obj = bgArray.getJSONObject(i);
                    BudgetEntity b = new BudgetEntity(
                            obj.getLong("categoryId"),
                            obj.getString("categoryName"),
                            obj.getLong("amountInPaise"),
                            obj.getInt("month"),
                            obj.getInt("year"),
                            obj.optLong("createdAt", System.currentTimeMillis())
                    );
                    budgets.add(b);
                }
            }

            repository.restoreData(transactions, budgets, onDone);
            return true;
        } catch (Exception e) {
            Toast.makeText(context, "Failed to restore backup: " + e.getMessage(), Toast.LENGTH_LONG).show();
            return false;
        }
    }
}
