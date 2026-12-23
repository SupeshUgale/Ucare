package com.example.ucare.ui.custom;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

import androidx.annotation.Nullable;

import com.example.ucare.ui.anim.UcareMotion;

/**
 * Animated medical ECG / heartbeat waveform trace used on Splash and Doctor Triage views.
 */
public class EcgWaveView extends View {

    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path wavePath = new Path();

    private float sweepProgress = 0.7f;
    private ValueAnimator animator;
    private int waveColor = Color.parseColor("#2DD4BF");

    public EcgWaveView(Context context) {
        super(context);
        init();
    }

    public EcgWaveView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public EcgWaveView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        float d = getResources().getDisplayMetrics().density;
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeWidth(2.6f * d);
        linePaint.setStrokeCap(Paint.Cap.ROUND);
        linePaint.setStrokeJoin(Paint.Join.ROUND);

        dotPaint.setStyle(Paint.Style.FILL);
        if ("dark".equals(getTag())) {
            waveColor = Color.parseColor("#12B8A6");
        } else {
            waveColor = Color.parseColor("#CCFBF1");
        }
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
            sweepProgress = 1.0f;
            invalidate();
            return;
        }
        if (animator != null && animator.isRunning()) {
            return;
        }
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(2400L);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(a -> {
            sweepProgress = (float) a.getAnimatedValue();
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
        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }

        float midY = h * 0.55f;
        float activeEndX = w * sweepProgress;

        linePaint.setShader(new LinearGradient(
                0, 0, Math.max(20f, activeEndX), 0,
                Color.argb(40, Color.red(waveColor), Color.green(waveColor), Color.blue(waveColor)),
                waveColor,
                Shader.TileMode.CLAMP
        ));

        wavePath.reset();
        wavePath.moveTo(0f, midY);

        int steps = 72;
        float lastX = 0f;
        float lastY = midY;
        for (int i = 1; i <= steps; i++) {
            float xFrac = i / (float) steps;
            if (xFrac > sweepProgress) {
                break;
            }
            float x = xFrac * w;
            float y = sampleEcgY(xFrac, midY, h * 0.40f);
            wavePath.lineTo(x, y);
            lastX = x;
            lastY = y;
        }
        canvas.drawPath(wavePath, linePaint);

        if (sweepProgress > 0.02f && sweepProgress < 0.99f) {
            dotPaint.setColor(waveColor);
            dotPaint.setAlpha(240);
            canvas.drawCircle(lastX, lastY, 4.2f * getResources().getDisplayMetrics().density, dotPaint);
        }
    }

    private float sampleEcgY(float t, float midY, float amp) {
        // Two calm P-QRS-T heartbeat complexes across the width
        float cycle = (t * 2f) % 1.0f;
        if (cycle > 0.16f && cycle < 0.24f) {
            return midY - amp * 0.18f * (float) Math.sin(((cycle - 0.16f) / 0.08f) * Math.PI);
        }
        if (cycle >= 0.34f && cycle < 0.38f) {
            return midY + amp * 0.24f * ((cycle - 0.34f) / 0.04f);
        }
        if (cycle >= 0.38f && cycle < 0.43f) {
            float u = (cycle - 0.38f) / 0.05f;
            return midY + amp * (0.24f - 1.18f * u);
        }
        if (cycle >= 0.43f && cycle < 0.48f) {
            float u = (cycle - 0.43f) / 0.05f;
            return midY - amp * (0.94f - 1.24f * u);
        }
        if (cycle >= 0.48f && cycle < 0.52f) {
            float u = (cycle - 0.48f) / 0.04f;
            return midY + amp * (0.30f * (1f - u));
        }
        if (cycle >= 0.62f && cycle < 0.74f) {
            return midY - amp * 0.26f * (float) Math.sin(((cycle - 0.62f) / 0.12f) * Math.PI);
        }
        return midY;
    }
}
