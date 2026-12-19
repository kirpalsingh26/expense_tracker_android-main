package com.example.expensetracker.ui.charts;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;

import androidx.annotation.Nullable;

import com.example.expensetracker.R;
import com.example.expensetracker.data.model.CategorySum;
import com.example.expensetracker.utils.CurrencyUtils;

import java.util.ArrayList;
import java.util.List;

public class SpendlyDonutChartView extends View {

    private final Paint arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textTitlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textValuePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF bounds = new RectF();

    private final List<CategorySum> dataList = new ArrayList<>();
    private long totalPaise = 0;

    // Liquid Glass pastel-vibrant slice colors
    private final int[] sliceColors = new int[]{
            Color.parseColor("#8175FF"),
            Color.parseColor("#35D6A0"),
            Color.parseColor("#FFBE69"),
            Color.parseColor("#FF7795"),
            Color.parseColor("#60A5FA"),
            Color.parseColor("#A78BFA"),
            Color.parseColor("#F472B6"),
            Color.parseColor("#2DD4BF"),
            Color.parseColor("#FB923C"),
            Color.parseColor("#94A3B8")
    };

    public SpendlyDonutChartView(Context context) {
        super(context);
        init();
    }

    public SpendlyDonutChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public SpendlyDonutChartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        arcPaint.setStyle(Paint.Style.STROKE);
        arcPaint.setStrokeCap(Paint.Cap.ROUND);

        textTitlePaint.setTextAlign(Paint.Align.CENTER);
        textTitlePaint.setTextSize(spToPx(12));

        textValuePaint.setTextAlign(Paint.Align.CENTER);
        textValuePaint.setTextSize(spToPx(17));
        textValuePaint.setFakeBoldText(true);
    }

    public void setData(List<CategorySum> list) {
        dataList.clear();
        totalPaise = 0;
        if (list != null) {
            for (CategorySum item : list) {
                if (item.totalAmountInPaise > 0) {
                    dataList.add(item);
                    totalPaise += item.totalAmountInPaise;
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
        if (width <= 0 || height <= 0) return;

        int size = Math.min(width, height);
        float strokeWidth = size * 0.16f;
        arcPaint.setStrokeWidth(strokeWidth);

        float padding = strokeWidth / 2f + dpToPx(8);
        bounds.set(
                (width - size) / 2f + padding,
                (height - size) / 2f + padding,
                (width + size) / 2f - padding,
                (height + size) / 2f - padding
        );

        float centerX = width / 2f;
        float centerY = height / 2f;

        int titleColor = getThemeColor(R.attr.spendlyTextColorSecondary, Color.parseColor("#9496B8"));
        int valueColor = getThemeColor(R.attr.spendlyTextColorPrimary, Color.parseColor("#F5F6FF"));
        int emptyRingColor = getThemeColor(R.attr.spendlyGlassInputBg, Color.parseColor("#1FFFFFFF"));

        if (totalPaise <= 0 || dataList.isEmpty()) {
            arcPaint.setColor(emptyRingColor);
            canvas.drawArc(bounds, 0, 360, false, arcPaint);

            textTitlePaint.setColor(titleColor);
            canvas.drawText("No Expenses", centerX, centerY - dpToPx(4), textTitlePaint);
            textValuePaint.setColor(titleColor);
            canvas.drawText("in this period", centerX, centerY + dpToPx(16), textValuePaint);
            return;
        }

        // Draw background slot ring
        arcPaint.setColor(emptyRingColor);
        canvas.drawArc(bounds, 0, 360, false, arcPaint);

        float currentAngle = -90f;
        for (int i = 0; i < dataList.size(); i++) {
            CategorySum item = dataList.get(i);
            float sweepAngle = (item.totalAmountInPaise / (float) totalPaise) * 360f;
            if (sweepAngle <= 0) continue;

            arcPaint.setColor(sliceColors[i % sliceColors.length]);
            float gap = dataList.size() > 1 ? 3f : 0f;
            canvas.drawArc(bounds, currentAngle + gap / 2f, sweepAngle - gap, false, arcPaint);
            currentAngle += sweepAngle;
        }

        // Center typography: Total Spent
        textTitlePaint.setColor(titleColor);
        canvas.drawText("Total Spent", centerX, centerY - dpToPx(8), textTitlePaint);

        textValuePaint.setColor(valueColor);
        String formatted = CurrencyUtils.formatAmount(totalPaise, getContext());
        canvas.drawText(formatted, centerX, centerY + dpToPx(14), textValuePaint);
    }

    private float dpToPx(float dp) {
        return dp * getResources().getDisplayMetrics().density;
    }

    private float spToPx(float sp) {
        return sp * getResources().getDisplayMetrics().scaledDensity;
    }
}
