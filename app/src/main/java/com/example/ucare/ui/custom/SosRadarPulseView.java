package com.example.ucare.ui.custom;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.annotation.Nullable;

import com.example.ucare.ui.anim.UcareMotion;

/**
 * Continuous, calming red radar/heartbeat pulse rings radiating behind the floating SOS button.
 */
public class SosRadarPulseView extends View {

    private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float phase = 0f;
    private ValueAnimator animator;

    public SosRadarPulseView(Context context) {
        super(context);
        init();
    }

    public SosRadarPulseView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public SosRadarPulseView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        ringPaint.setStyle(Paint.Style.STROKE);
        ringPaint.setColor(Color.parseColor("#DC2626"));
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        refreshAnimationState();
    }

    public void refreshAnimationState() {
        if (UcareMotion.isReducedMotion(getContext())) {
            if (animator != null) {
                animator.cancel();
                animator = null;
            }
            phase = 0.45f;
            invalidate();
            return;
        }
        if (animator != null && animator.isRunning()) {
            return;
        }
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(2200L);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(a -> {
            phase = (float) a.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    @Override
    protected void onDetachedFromWindow() {
        if (animator != null) {
            animator.cancel();
            animator = null;
        }
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float maxR = Math.min(cx, cy) - 4f;
        float minR = maxR * 0.56f;
        float stroke = 2.5f * getResources().getDisplayMetrics().density;
        ringPaint.setStrokeWidth(stroke);

        drawWave(canvas, cx, cy, minR, maxR, phase);
        drawWave(canvas, cx, cy, minR, maxR, (phase + 0.5f) % 1f);
    }

    private void drawWave(Canvas canvas, float cx, float cy, float minR, float maxR, float t) {
        float r = minR + (maxR - minR) * t;
        int alpha = Math.max(0, Math.min(130, Math.round((1f - t) * 130f)));
        ringPaint.setAlpha(alpha);
        canvas.drawCircle(cx, cy, r, ringPaint);
    }
}
