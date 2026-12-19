package com.example.expensetracker.utils;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import com.example.expensetracker.data.entity.TransactionEntity;

import java.io.File;
import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CsvExportHelper {

    public static void exportTransactionsToCsv(Context context, List<TransactionEntity> transactions) {
        if (transactions == null || transactions.isEmpty()) {
            Toast.makeText(context, "No transactions to export", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            File exportDir = new File(context.getExternalFilesDir(null), "exports");
            if (!exportDir.exists()) {
                exportDir.mkdirs();
            }

            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            File csvFile = new File(exportDir, "Spendly_Transactions_" + timeStamp + ".csv");
            FileWriter writer = new FileWriter(csvFile);

            // Write CSV Header
            writer.append("ID,Title,Amount,Type,Category,Date,Payment Method,Notes\n");

            for (TransactionEntity t : transactions) {
                double amount = t.getAmountInPaise() / 100.0;
                String dateStr = DateUtils.formatDate(t.getTransactionDate());

                writer.append(String.valueOf(t.getId())).append(",");
                writer.append(escapeCsv(t.getTitle())).append(",");
                writer.append(String.format(Locale.US, "%.2f", amount)).append(",");
                writer.append(escapeCsv(t.getType())).append(",");
                writer.append(escapeCsv(t.getCategoryName())).append(",");
                writer.append(escapeCsv(dateStr)).append(",");
                writer.append(escapeCsv(t.getPaymentMethod())).append(",");
                writer.append(escapeCsv(t.getNotes() != null ? t.getNotes() : "")).append("\n");
            }

            writer.flush();
            writer.close();

            // Share file via Intent
            Uri uri = FileProvider.getUriForFile(context, context.getPackageName() + ".provider", csvFile);
            Intent sendIntent = new Intent(Intent.ACTION_SEND);
            sendIntent.setType("text/csv");
            sendIntent.putExtra(Intent.EXTRA_STREAM, uri);
            sendIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            context.startActivity(Intent.createChooser(sendIntent, "Export Spendly Transactions"));
        } catch (Exception e) {
            Toast.makeText(context, "Error exporting CSV: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private static String escapeCsv(String data) {
        if (data == null) return "\"\"";
        String escaped = data.replaceAll("\"", "\"\"");
        return "\"" + escaped + "\"";
    }
}
