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
 * Animated concentric teal sound-wave rings pulsing around the TTS Speaker icon while speaking.
 */
public class SpeakerWavePulseView extends View {

    private final Paint wavePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private boolean speaking = false;
    private float phase = 0f;
    private ValueAnimator animator;

    public SpeakerWavePulseView(Context context) {
        super(context);
        init();
    }

    public SpeakerWavePulseView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public SpeakerWavePulseView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        wavePaint.setStyle(Paint.Style.STROKE);
        wavePaint.setColor(Color.parseColor("#0D9488"));
        wavePaint.setStrokeWidth(2.2f * getResources().getDisplayMetrics().density);
    }

    public void setSpeaking(boolean speaking) {
        if (this.speaking == speaking) {
            return;
        }
        this.speaking = speaking;
        if (!speaking) {
            if (animator != null) {
                animator.cancel();
                animator = null;
            }
            setVisibility(INVISIBLE);
            invalidate();
            return;
        }

        setVisibility(VISIBLE);
        if (UcareMotion.isReducedMotion(getContext())) {
            phase = 0.4f;
            invalidate();
            return;
        }
        if (animator != null) {
            animator.cancel();
        }
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(1100L);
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
        if (!speaking) {
            return;
        }
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float maxR = Math.min(cx, cy) - 2f;
        float minR = maxR * 0.62f;

        drawRing(canvas, cx, cy, minR, maxR, phase);
        drawRing(canvas, cx, cy, minR, maxR, (phase + 0.5f) % 1f);
    }

    private void drawRing(Canvas canvas, float cx, float cy, float minR, float maxR, float t) {
        float r = minR + (maxR - minR) * t;
        wavePaint.setAlpha(Math.max(0, Math.round((1f - t) * 180f)));
        canvas.drawCircle(cx, cy, r, wavePaint);
    }
}
