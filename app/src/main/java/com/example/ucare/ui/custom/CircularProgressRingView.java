package com.example.ucare.ui.custom;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.SweepGradient;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.ucare.R;
import com.example.ucare.ui.anim.UcareMotion;

/**
 * Animated 0-100% circular adherence ring with smooth number count-up
 * and a soft celebratory glow halo when reaching 100% adherence.
 */
public class CircularProgressRingView extends View {

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint progressPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint percentPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint subtitlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF arcBounds = new RectF();

    private float animatedPercent = 0f;
    private int targetPercent = -1;
    private String doseSubtitle = "0 / 0 doses";
    private float glowPhase = 0f;
    private ValueAnimator animator;
    private ValueAnimator glowAnimator;

    public CircularProgressRingView(Context context) {
        super(context);
        init(context);
    }

    public CircularProgressRingView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public CircularProgressRingView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        float density = getResources().getDisplayMetrics().density;

        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setStrokeWidth(14f * density);
        trackPaint.setStrokeCap(Paint.Cap.ROUND);
        trackPaint.setColor(ContextCompat.getColor(context, R.color.ucare_blue_soft));

        progressPaint.setStyle(Paint.Style.STROKE);
        progressPaint.setStrokeWidth(14f * density);
        progressPaint.setStrokeCap(Paint.Cap.ROUND);
        progressPaint.setColor(ContextCompat.getColor(context, R.color.ucare_blue_primary));

        glowPaint.setStyle(Paint.Style.STROKE);
        glowPaint.setStrokeWidth(22f * density);
        glowPaint.setColor(Color.parseColor("#2DD4BF"));

        percentPaint.setTextAlign(Paint.Align.CENTER);
        percentPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        percentPaint.setColor(ContextCompat.getColor(context, R.color.ucare_text_primary));
        percentPaint.setTextSize(26f * getResources().getDisplayMetrics().scaledDensity);

        subtitlePaint.setTextAlign(Paint.Align.CENTER);
        subtitlePaint.setColor(ContextCompat.getColor(context, R.color.ucare_text_secondary));
        subtitlePaint.setTextSize(12.5f * getResources().getDisplayMetrics().scaledDensity);
    }

    public void setProgress(int percent, int taken, int total) {
        int clamped = Math.max(0, Math.min(100, percent));
        this.doseSubtitle = taken + " / " + total + " doses";
        setContentDescription("Today's medication adherence " + clamped + " percent, " + taken + " of " + total + " doses taken");

        updateCelebratoryGlow(clamped == 100);

        if (clamped == targetPercent) {
            invalidate();
            return;
        }
        targetPercent = clamped;

        if (UcareMotion.isReducedMotion(getContext())) {
            animatedPercent = clamped;
            invalidate();
            return;
        }

        if (animator != null) {
            animator.cancel();
        }
        animator = ValueAnimator.ofFloat(animatedPercent, clamped);
        animator.setDuration(720L);
        animator.setInterpolator(new DecelerateInterpolator(1.3f));
        animator.addUpdateListener(a -> {
            animatedPercent = (float) a.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    private void updateCelebratoryGlow(boolean fullAdherence) {
        if (!fullAdherence || UcareMotion.isReducedMotion(getContext())) {
            if (glowAnimator != null) {
                glowAnimator.cancel();
                glowAnimator = null;
            }
            glowPhase = fullAdherence ? 0.6f : 0f;
            return;
        }
        if (glowAnimator != null && glowAnimator.isRunning()) {
            return;
        }
        glowAnimator = ValueAnimator.ofFloat(0.25f, 1.0f);
        glowAnimator.setDuration(1400L);
        glowAnimator.setRepeatMode(ValueAnimator.REVERSE);
        glowAnimator.setRepeatCount(ValueAnimator.INFINITE);
        glowAnimator.setInterpolator(new DecelerateInterpolator());
        glowAnimator.addUpdateListener(a -> {
            glowPhase = (float) a.getAnimatedValue();
            invalidate();
        });
        glowAnimator.start();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        float stroke = trackPaint.getStrokeWidth();
        float pad = stroke / 2f + 10f;
        float size = Math.min(w, h) - pad * 2f;
        float left = (w - size) / 2f;
        float top = (h - size) / 2f;
        arcBounds.set(left, top, left + size, top + size);

        int blue = ContextCompat.getColor(getContext(), R.color.ucare_blue_primary);
        int teal = ContextCompat.getColor(getContext(), R.color.ucare_teal_primary);
        progressPaint.setShader(new SweepGradient(w / 2f, h / 2f,
                new int[]{blue, teal, blue}, new float[]{0f, 0.55f, 1f}));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (targetPercent == 100 && glowPhase > 0f) {
            glowPaint.setAlpha(Math.round(55f * glowPhase));
            canvas.drawArc(arcBounds, 0f, 360f, false, glowPaint);
        }

        canvas.drawArc(arcBounds, 0f, 360f, false, trackPaint);

        float sweep = (animatedPercent / 100f) * 360f;
        if (sweep > 0.5f) {
            canvas.save();
            canvas.rotate(-90f, getWidth() / 2f, getHeight() / 2f);
            canvas.drawArc(arcBounds, 0f, sweep, false, progressPaint);
            canvas.restore();
        }

        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        String pctLabel = Math.round(animatedPercent) + "%";
        canvas.drawText(pctLabel, cx, cy + (percentPaint.getTextSize() * 0.16f), percentPaint);
        canvas.drawText(doseSubtitle, cx, cy + (percentPaint.getTextSize() * 0.85f), subtitlePaint);
    }

    @Override
    protected void onDetachedFromWindow() {
        if (animator != null) {
            animator.cancel();
        }
        if (glowAnimator != null) {
            glowAnimator.cancel();
        }
        super.onDetachedFromWindow();
    }
}
