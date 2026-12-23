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
 * Soft breathing triage dot rendered next to critical/elevated patient status cards.
 */
public class TriagePulseDotView extends View {

    private final Paint haloPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint corePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int dotColor = Color.parseColor("#DC2626");
    private float pulse = 0f;
    private ValueAnimator animator;

    public TriagePulseDotView(Context context) {
        super(context);
        init();
    }

    public TriagePulseDotView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public TriagePulseDotView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        corePaint.setColor(dotColor);
        haloPaint.setColor(dotColor);
    }

    public void setCritical(boolean critical) {
        dotColor = critical ? Color.parseColor("#DC2626") : Color.parseColor("#0D9488");
        corePaint.setColor(dotColor);
        haloPaint.setColor(dotColor);
        invalidate();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (UcareMotion.isReducedMotion(getContext())) {
            pulse = 0.5f;
            return;
        }
        if (animator != null) {
            animator.cancel();
        }
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(1500L);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(a -> {
            pulse = (float) a.getAnimatedValue();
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
        float maxR = Math.min(cx, cy);
        float coreR = maxR * 0.44f;

        float haloR = coreR + (maxR - coreR) * pulse;
        haloPaint.setAlpha(Math.max(0, Math.round((1f - pulse) * 120f)));
        canvas.drawCircle(cx, cy, haloR, haloPaint);
        canvas.drawCircle(cx, cy, coreR, corePaint);
    }
}
