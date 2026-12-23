package com.example.ucare.ui.custom;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

import androidx.annotation.Nullable;

/**
 * Renders subtle drifting medical particles (soft circles and faint medical crosses)
 * plus gentle translucent waves for Splash and Authentication backgrounds.
 */
public class MedicalParticlesBackgroundView extends View {

    private static class Particle {
        final float xFraction;
        final float yStartFraction;
        final float radiusDp;
        final float speed;
        final boolean isCross;
        final int alpha;

        Particle(float xFraction, float yStartFraction, float radiusDp, float speed, boolean isCross, int alpha) {
            this.xFraction = xFraction;
            this.yStartFraction = yStartFraction;
            this.radiusDp = radiusDp;
            this.speed = speed;
            this.isCross = isCross;
            this.alpha = alpha;
        }
    }

    private final Paint particlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint wavePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path wavePath = new Path();

    private final Particle[] particles = new Particle[]{
            new Particle(0.12f, 0.18f, 16f, 0.35f, false, 34),
            new Particle(0.84f, 0.14f, 11f, 0.45f, true, 40),
            new Particle(0.28f, 0.45f, 22f, 0.25f, false, 24),
            new Particle(0.76f, 0.52f, 14f, 0.40f, true, 36),
            new Particle(0.18f, 0.78f, 12f, 0.50f, true, 38),
            new Particle(0.88f, 0.82f, 20f, 0.30f, false, 28),
            new Particle(0.52f, 0.30f, 9f, 0.55f, false, 32),
            new Particle(0.58f, 0.72f, 15f, 0.38f, true, 30)
    };

    private boolean lightTintMode = false; // true on dark Splash gradient, false on soft light Auth background
    private float phase = 0f;
    private ValueAnimator animator;

    public MedicalParticlesBackgroundView(Context context) {
        super(context);
        init(context, null);
    }

    public MedicalParticlesBackgroundView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context, attrs);
    }

    public MedicalParticlesBackgroundView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context, attrs);
    }

    private void init(Context context, @Nullable AttributeSet attrs) {
        if (attrs != null) {
            TypedArray a = context.obtainStyledAttributes(attrs, new int[]{android.R.attr.tintMode});
            a.recycle();
        }
        String tag = getTag() != null ? getTag().toString() : "";
        lightTintMode = "splash".equals(tag);
    }

    public void setLightTintMode(boolean lightTintMode) {
        this.lightTintMode = lightTintMode;
        invalidate();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (animator != null) {
            animator.cancel();
        }
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(12000L);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setInterpolator(new LinearInterpolator());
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
        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        float density = getResources().getDisplayMetrics().density;

        int baseRgb = lightTintMode ? Color.WHITE : Color.rgb(13, 148, 136);
        int secondaryRgb = lightTintMode ? Color.WHITE : Color.rgb(13, 91, 215);

        // Soft animated gradient wave along bottom
        wavePaint.setColor(secondaryRgb);
        wavePaint.setAlpha(lightTintMode ? 22 : 18);
        wavePath.reset();
        float baseWaveY = h * 0.80f;
        wavePath.moveTo(0, h);
        wavePath.lineTo(0, baseWaveY);
        for (float x = 0; x <= w; x += Math.max(18f, w / 24f)) {
            double angle = (x / w) * Math.PI * 2.0 + phase * Math.PI * 2.0;
            float y = baseWaveY + (float) Math.sin(angle) * (18f * density);
            wavePath.lineTo(x, y);
        }
        wavePath.lineTo(w, h);
        wavePath.close();
        canvas.drawPath(wavePath, wavePaint);

        // Drifting particles & subtle medical crosses
        for (int i = 0; i < particles.length; i++) {
            Particle p = particles[i];
            float yFrac = (p.yStartFraction - phase * p.speed + 1.0f) % 1.0f;
            float cx = p.xFraction * w + (float) Math.sin((phase * 2.0 + i) * Math.PI) * (10f * density);
            float cy = yFrac * h;
            float r = p.radiusDp * density;

            particlePaint.setColor(i % 2 == 0 ? baseRgb : secondaryRgb);
            particlePaint.setAlpha(p.alpha);

            if (p.isCross) {
                float arm = r * 0.85f;
                float thick = Math.max(3f * density, r * 0.34f);
                canvas.drawRoundRect(cx - arm, cy - thick / 2f, cx + arm, cy + thick / 2f, thick / 2f, thick / 2f, particlePaint);
                canvas.drawRoundRect(cx - thick / 2f, cy - arm, cx + thick / 2f, cy + arm, thick / 2f, thick / 2f, particlePaint);
            } else {
                canvas.drawCircle(cx, cy, r, particlePaint);
            }
        }
    }
}
