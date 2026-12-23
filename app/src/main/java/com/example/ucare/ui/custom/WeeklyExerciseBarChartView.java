package com.example.ucare.ui.custom;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.ucare.R;
import com.example.ucare.model.DayExerciseSummary;
import com.example.ucare.ui.anim.UcareMotion;

import java.util.ArrayList;
import java.util.List;

/**
 * Animated Mon-Sun column bar chart rising smoothly from the baseline in a Mon -> Sun wave sequence.
 */
public class WeeklyExerciseBarChartView extends View {

    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint barBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint barFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint todayFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dayLabelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint todayLabelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint valueLabelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF barRect = new RectF();
    private final DecelerateInterpolator barEase = new DecelerateInterpolator(1.3f);

    private final List<DayExerciseSummary> summaries = new ArrayList<>();
    private final float[] animatedPercents = new float[7];
    private final float[] startPercents = new float[7];
    private ValueAnimator animator;

    public WeeklyExerciseBarChartView(Context context) {
        super(context);
        init(context);
    }

    public WeeklyExerciseBarChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public WeeklyExerciseBarChartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        float sd = getResources().getDisplayMetrics().scaledDensity;
        float d = getResources().getDisplayMetrics().density;

        gridPaint.setColor(ContextCompat.getColor(context, R.color.ucare_divider));
        gridPaint.setStrokeWidth(1f * d);

        barBgPaint.setColor(ContextCompat.getColor(context, R.color.ucare_teal_soft));
        barFillPaint.setColor(android.graphics.Color.parseColor("#6FE3D5"));
        todayFillPaint.setColor(ContextCompat.getColor(context, R.color.ucare_teal_primary));

        dayLabelPaint.setTextAlign(Paint.Align.CENTER);
        dayLabelPaint.setColor(ContextCompat.getColor(context, R.color.ucare_text_secondary));
        dayLabelPaint.setTextSize(12f * sd);

        todayLabelPaint.setTextAlign(Paint.Align.CENTER);
        todayLabelPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        todayLabelPaint.setColor(ContextCompat.getColor(context, R.color.ucare_teal_dark));
        todayLabelPaint.setTextSize(12.5f * sd);

        valueLabelPaint.setTextAlign(Paint.Align.CENTER);
        valueLabelPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        valueLabelPaint.setColor(ContextCompat.getColor(context, R.color.ucare_text_primary));
        valueLabelPaint.setTextSize(11f * sd);
    }

    public void setWeeklyData(List<DayExerciseSummary> newSummaries) {
        summaries.clear();
        if (newSummaries != null) {
            summaries.addAll(newSummaries);
        }
        int count = Math.min(7, summaries.size());

        if (UcareMotion.isReducedMotion(getContext())) {
            for (int i = 0; i < count; i++) {
                animatedPercents[i] = summaries.get(i).getCompletionPercent();
            }
            invalidate();
            return;
        }

        System.arraycopy(animatedPercents, 0, startPercents, 0, 7);

        if (animator != null) {
            animator.cancel();
        }
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(780L);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(a -> {
            float globalT = (float) a.getAnimatedValue();
            for (int i = 0; i < count; i++) {
                // Staggered Mon -> Sun wave offset
                float startOffset = i * 0.075f;
                float span = 0.52f;
                float localT = Math.max(0f, Math.min(1f, (globalT - startOffset) / span));
                float eased = barEase.getInterpolation(localT);
                float target = summaries.get(i).getCompletionPercent();
                animatedPercents[i] = startPercents[i] + (target - startPercents[i]) * eased;
            }
            invalidate();
        });
        animator.start();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (summaries.isEmpty()) {
            return;
        }

        float density = getResources().getDisplayMetrics().density;
        float topPadding = 22f * density;
        float bottomLabelSpace = 24f * density;
        float chartTop = topPadding;
        float chartBottom = getHeight() - bottomLabelSpace;
        float chartHeight = Math.max(20f, chartBottom - chartTop);

        canvas.drawLine(0f, chartTop, getWidth(), chartTop, gridPaint);
        canvas.drawLine(0f, chartTop + chartHeight * 0.5f, getWidth(), chartTop + chartHeight * 0.5f, gridPaint);
        canvas.drawLine(0f, chartBottom, getWidth(), chartBottom, gridPaint);

        int count = Math.min(7, summaries.size());
        float slotWidth = getWidth() / (float) count;
        float barWidth = Math.min(22f * density, slotWidth * 0.52f);
        float radius = 8f * density;

        for (int i = 0; i < count; i++) {
            DayExerciseSummary day = summaries.get(i);
            float cx = slotWidth * i + slotWidth / 2f;
            float left = cx - barWidth / 2f;
            float right = cx + barWidth / 2f;

            barRect.set(left, chartTop, right, chartBottom);
            canvas.drawRoundRect(barRect, radius, radius, barBgPaint);

            float pct = Math.max(0f, Math.min(100f, animatedPercents[i]));
            float fillHeight = (pct / 100f) * chartHeight;
            if (fillHeight > 2f) {
                float fillTop = chartBottom - fillHeight;
                barRect.set(left, fillTop, right, chartBottom);
                canvas.drawRoundRect(barRect, radius, radius, day.isToday() ? todayFillPaint : barFillPaint);
            }

            String pctText = Math.round(pct) + "%";
            float textY = Math.max(12f * density, (chartBottom - fillHeight) - 6f * density);
            canvas.drawText(pctText, cx, textY, valueLabelPaint);

            String label = day.isToday() ? day.getDayLabel() + "•" : day.getDayLabel();
            canvas.drawText(label, cx, getHeight() - 6f * density, day.isToday() ? todayLabelPaint : dayLabelPaint);
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        if (animator != null) {
            animator.cancel();
        }
        super.onDetachedFromWindow();
    }
}
