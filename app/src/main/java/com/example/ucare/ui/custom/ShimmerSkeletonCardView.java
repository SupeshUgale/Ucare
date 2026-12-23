package com.example.ucare.ui.custom;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

import androidx.annotation.Nullable;

import com.example.ucare.ui.anim.UcareMotion;

/**
 * Lightweight 60fps medical shimmer skeleton card rendered while fetching patient triage,
 * graphs, or medical record lists.
 */
public class ShimmerSkeletonCardView extends View {

    private final Paint cardPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shimmerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final RectF block = new RectF();

    private float shimmerProgress = 0.35f;
    private ValueAnimator animator;

    public ShimmerSkeletonCardView(Context context) {
        super(context);
        init();
    }

    public ShimmerSkeletonCardView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public ShimmerSkeletonCardView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        cardPaint.setColor(Color.WHITE);
        borderPaint.setColor(Color.parseColor("#E2F1EE"));
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(1.5f * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (UcareMotion.isReducedMotion(getContext())) {
            shimmerProgress = 0.5f;
            return;
        }
        if (animator != null) {
            animator.cancel();
        }
        animator = ValueAnimator.ofFloat(-0.35f, 1.35f);
        animator.setDuration(1350L);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(a -> {
            shimmerProgress = (float) a.getAnimatedValue();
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
        float radius = 22f * d;

        rect.set(2f, 2f, w - 2f, h - 2f);
        canvas.drawRoundRect(rect, radius, radius, cardPaint);
        canvas.drawRoundRect(rect, radius, radius, borderPaint);

        float center = shimmerProgress * w;
        float band = w * 0.42f;
        shimmerPaint.setShader(new LinearGradient(
                center - band, 0f, center + band, 0f,
                new int[]{Color.parseColor("#E6F4F2"), Color.parseColor("#F8FDFC"), Color.parseColor("#E6F4F2")},
                new float[]{0f, 0.5f, 1f},
                Shader.TileMode.CLAMP
        ));

        float pad = 16f * d;
        float avatarSize = 44f * d;
        block.set(pad, pad, pad + avatarSize, pad + avatarSize);
        canvas.drawRoundRect(block, avatarSize / 2f, avatarSize / 2f, shimmerPaint);

        float textLeft = pad + avatarSize + 12f * d;
        block.set(textLeft, pad + 2f * d, w - pad * 2.6f, pad + 18f * d);
        canvas.drawRoundRect(block, 8f * d, 8f * d, shimmerPaint);

        block.set(textLeft, pad + 26f * d, w - pad * 4.2f, pad + 39f * d);
        canvas.drawRoundRect(block, 7f * d, 7f * d, shimmerPaint);

        block.set(pad, pad + avatarSize + 14f * d, w - pad, pad + avatarSize + 30f * d);
        canvas.drawRoundRect(block, 8f * d, 8f * d, shimmerPaint);
    }
}
