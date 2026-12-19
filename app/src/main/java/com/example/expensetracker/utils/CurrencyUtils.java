package com.example.expensetracker.utils;

import android.content.Context;
import android.content.SharedPreferences;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class CurrencyUtils {

    private static final String PREFS_NAME = "spendly_prefs";
    private static final String KEY_CURRENCY = "selected_currency";

    public static final String CURRENCY_INR = "INR";
    public static final String CURRENCY_USD = "USD";
    public static final String CURRENCY_EUR = "EUR";
    public static final String CURRENCY_GBP = "GBP";

    public static String getCurrencyCode(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_CURRENCY, CURRENCY_INR);
    }

    public static void setCurrencyCode(Context context, String code) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_CURRENCY, code).apply();
    }

    public static String getCurrencySymbol(Context context) {
        String code = getCurrencyCode(context);
        switch (code) {
            case CURRENCY_USD:
                return "$";
            case CURRENCY_EUR:
                return "€";
            case CURRENCY_GBP:
                return "£";
            case CURRENCY_INR:
            default:
                return "₹";
        }
    }

    public static String formatAmount(long amountInPaise, Context context) {
        String symbol = getCurrencySymbol(context);
        double value = amountInPaise / 100.0;
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.getDefault());
        DecimalFormat df = new DecimalFormat("#,##0.00", symbols);
        return symbol + " " + df.format(value);
    }

    public static String formatAmountSigned(long amountInPaise, String type, Context context) {
        String base = formatAmount(amountInPaise, context);
        if ("INCOME".equalsIgnoreCase(type)) {
            return "+ " + base;
        } else {
            return "- " + base;
        }
    }

    public static long parseToPaise(String input) {
        if (input == null || input.trim().isEmpty()) {
            return 0;
        }
        try {
            // Strip any currency signs or commas
            String cleaned = input.replaceAll("[^0-9.]", "").trim();
            if (cleaned.isEmpty()) return 0;
            double val = Double.parseDouble(cleaned);
            return Math.round(val * 100.0);
        } catch (Exception e) {
            return 0;
        }
    }
}
