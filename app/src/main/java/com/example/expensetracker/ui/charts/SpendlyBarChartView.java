package com.example.expensetracker.ui.charts;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;

import androidx.annotation.Nullable;

import com.example.expensetracker.R;

import java.util.ArrayList;
import java.util.List;

public class SpendlyBarChartView extends View {

    public static class BarItem {
        public String label;
        public long amountInPaise;

        public BarItem(String label, long amountInPaise) {
            this.label = label;
            this.amountInPaise = amountInPaise;
        }
    }

    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint barBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    private final List<BarItem> items = new ArrayList<>();
    private long maxPaise = 1;

    public SpendlyBarChartView(Context context) {
        super(context);
        init();
    }

    public SpendlyBarChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public SpendlyBarChartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        barPaint.setStyle(Paint.Style.FILL);
        barBgPaint.setStyle(Paint.Style.FILL);

        textPaint.setTextSize(spToPx(11));
        textPaint.setTextAlign(Paint.Align.CENTER);

        gridPaint.setStrokeWidth(dpToPx(1));
    }

    public void setItems(List<BarItem> list) {
        items.clear();
        maxPaise = 1;
        if (list != null) {
            items.addAll(list);
            for (BarItem it : list) {
                if (it.amountInPaise > maxPaise) {
                    maxPaise = it.amountInPaise;
                }
            }
        }
        invalidate();
    }

    private int getThemeColor(int attrRes, int fallback) {
        TypedValue typedValue = new TypedValue();
        if (getContext().getTheme().resolveAttribute(attrRes, typedValue, true)) {
            return typedValue.data;
        }
        return fallback;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();
        if (width <= 0 || height <= 0 || items.isEmpty()) return;

        float bottomPadding = dpToPx(28);
        float topPadding = dpToPx(16);
        float availableHeight = height - bottomPadding - topPadding;

        int gridColor = getThemeColor(R.attr.spendlyDividerColor, Color.parseColor("#1FFFFFFF"));
        int slotBgColor = getThemeColor(R.attr.spendlyGlassInputBg, Color.parseColor("#1FFFFFFF"));
        int textColor = getThemeColor(R.attr.spendlyTextColorSecondary, Color.parseColor("#9496B8"));

        gridPaint.setColor(gridColor);
        barBgPaint.setColor(slotBgColor);
        textPaint.setColor(textColor);

        // Draw horizontal subtle glass grid lines
        for (int i = 0; i <= 3; i++) {
            float y = topPadding + (availableHeight / 3f) * i;
            canvas.drawLine(dpToPx(8), y, width - dpToPx(8), y, gridPaint);
        }

        int count = items.size();
        float columnWidth = (float) width / count;
        float barWidth = Math.min(columnWidth * 0.46f, dpToPx(24));
        float cornerRadius = dpToPx(8);

        for (int i = 0; i < count; i++) {
            BarItem item = items.get(i);
            float centerX = columnWidth * i + columnWidth / 2f;
            float left = centerX - barWidth / 2f;
            float right = centerX + barWidth / 2f;
            float bottom = height - bottomPadding;

            // Draw translucent glass background slot
            rect.set(left, topPadding, right, bottom);
            canvas.drawRoundRect(rect, cornerRadius, cornerRadius, barBgPaint);

            // Draw active gradient bar
            float barHeight = 0;
            if (maxPaise > 0 && item.amountInPaise > 0) {
                barHeight = (item.amountInPaise / (float) maxPaise) * availableHeight;
            }
            if (barHeight < dpToPx(5) && item.amountInPaise > 0) {
                barHeight = dpToPx(5);
            }
            float top = bottom - barHeight;
            rect.set(left, top, right, bottom);

            // Linear Gradient Shader for the bar
            LinearGradient gradient = new LinearGradient(
                    left, top, left, bottom,
                    Color.parseColor("#8175FF"),
                    Color.parseColor("#9065F5"),
                    Shader.TileMode.CLAMP
            );
            barPaint.setShader(gradient);
            canvas.drawRoundRect(rect, cornerRadius, cornerRadius, barPaint);

            // Draw label
            canvas.drawText(item.label, centerX, height - dpToPx(8), textPaint);
        }
    }

    private float dpToPx(float dp) {
        return dp * getResources().getDisplayMetrics().density;
    }

    private float spToPx(float sp) {
        return sp * getResources().getDisplayMetrics().scaledDensity;
    }
}
