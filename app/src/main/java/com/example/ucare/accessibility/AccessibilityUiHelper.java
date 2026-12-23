package com.example.ucare.accessibility;

import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.example.ucare.R;

/**
 * Recursively scales TextView font sizes across screens when Large Text accessibility mode is toggled.
 * Stores each TextView's original pixel size in a view tag so toggling on/off never drifts.
 */
public final class AccessibilityUiHelper {

    private static final float LARGE_TEXT_SCALE = 1.22f;

    private AccessibilityUiHelper() {
    }

    public static void applyLargeText(View root, boolean largeTextEnabled) {
        if (root == null) {
            return;
        }
        if (root instanceof TextView) {
            TextView tv = (TextView) root;
            Object tag = tv.getTag(R.id.tag_base_text_size);
            float basePx;
            if (tag instanceof Float) {
                basePx = (Float) tag;
            } else {
                basePx = tv.getTextSize();
                tv.setTag(R.id.tag_base_text_size, basePx);
            }
            float targetPx = largeTextEnabled ? basePx * LARGE_TEXT_SCALE : basePx;
            if (Math.abs(tv.getTextSize() - targetPx) > 0.5f) {
                tv.setTextSize(TypedValue.COMPLEX_UNIT_PX, targetPx);
            }
        }
        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++) {
                applyLargeText(group.getChildAt(i), largeTextEnabled);
            }
        }
    }
}
