package com.example.ucare.ui.custom;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;

import androidx.annotation.Nullable;

import com.example.ucare.ui.anim.UcareMotion;

/**
 * Glowing teal laser scan line sweeping up and down over the OCR camera frame.
 */
public class OcrLaserOverlayView extends View {

    private final Paint laserLinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowTrailPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint cornerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private float scanFraction = 0.35f;
    private ValueAnimator animator;

    public OcrLaserOverlayView(Context context) {
        super(context);
        init();
    }

    public OcrLaserOverlayView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public OcrLaserOverlayView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        float d = getResources().getDisplayMetrics().density;
        laserLinePaint.setColor(Color.parseColor("#2DD4BF"));
        laserLinePaint.setStrokeWidth(3f * d);

        cornerPaint.setColor(Color.parseColor("#5EEAD4"));
        cornerPaint.setStyle(Paint.Style.STROKE);
        cornerPaint.setStrokeWidth(3f * d);
        cornerPaint.setStrokeCap(Paint.Cap.ROUND);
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
            scanFraction = 0.5f;
            invalidate();
            return;
        }
        if (animator != null && animator.isRunning()) {
            return;
        }
        animator = ValueAnimator.ofFloat(0.10f, 0.90f);
        animator.setDuration(2000L);
        animator.setRepeatMode(ValueAnimator.REVERSE);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setInterpolator(new AccelerateDecelerateInterpolator());
        animator.addUpdateListener(a -> {
            scanFraction = (float) a.getAnimatedValue();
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

        float d = getResources().getDisplayMetrics().density;
        float pad = 16f * d;
        float cornerLen = 22f * d;

        // Viewfinder corner brackets
        canvas.drawLine(pad, pad, pad + cornerLen, pad, cornerPaint);
        canvas.drawLine(pad, pad, pad, pad + cornerLen, cornerPaint);

        canvas.drawLine(w - pad, pad, w - pad - cornerLen, pad, cornerPaint);
        canvas.drawLine(w - pad, pad, w - pad, pad + cornerLen, cornerPaint);

        canvas.drawLine(pad, h - pad, pad + cornerLen, h - pad, cornerPaint);
        canvas.drawLine(pad, h - pad, pad, h - pad - cornerLen, cornerPaint);

        canvas.drawLine(w - pad, h - pad, w - pad - cornerLen, h - pad, cornerPaint);
        canvas.drawLine(w - pad, h - pad, w - pad, h - pad - cornerLen, cornerPaint);

        // Glowing sweeping laser line
        float y = h * scanFraction;
        float trail = 24f * d;
        glowTrailPaint.setShader(new LinearGradient(
                0, y - trail, 0, y + trail,
                new int[]{Color.TRANSPARENT, Color.argb(95, 45, 212, 191), Color.TRANSPARENT},
                new float[]{0f, 0.5f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawRect(pad, y - trail, w - pad, y + trail, glowTrailPaint);
        canvas.drawLine(pad, y, w - pad, y, laserLinePaint);
    }
}
