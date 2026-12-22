package com.example.cricscore.dataBase;

import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.ComponentActivity;
import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Configures consistent edge-to-edge system bar styling and insets handling across Android 15+ and older APIs.
 */
public final class EdgeToEdgeHelper {

    private EdgeToEdgeHelper() {
    }

    public static void enable(ComponentActivity activity) {
        boolean isDark = ThemeHelper.isDarkModeActive(activity);
        SystemBarStyle barStyle = isDark
                ? SystemBarStyle.dark(Color.TRANSPARENT)
                : SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT);
        EdgeToEdge.enable(activity, barStyle, barStyle);
    }

    public static void applySystemBarPadding(View view, boolean applyTop, boolean applyBottom) {
        applySystemBarPadding(view, true, applyTop, applyBottom, false);
    }

    public static void applySystemBarPadding(View view, boolean applyTop, boolean applyBottom, boolean includeIme) {
        applySystemBarPadding(view, true, applyTop, applyBottom, includeIme);
    }

    public static void applySystemBarPadding(
            View view,
            boolean applyHorizontal,
            boolean applyTop,
            boolean applyBottom,
            boolean includeIme
    ) {
        if (view == null) return;
        final int initLeft = view.getPaddingLeft();
        final int initTop = view.getPaddingTop();
        final int initRight = view.getPaddingRight();
        final int initBottom = view.getPaddingBottom();

        int mask = WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout();
        if (includeIme) {
            mask |= WindowInsetsCompat.Type.ime();
        }
        final int finalMask = mask;

        ViewCompat.setOnApplyWindowInsetsListener(view, (v, windowInsets) -> {
            Insets sys = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            Insets combined = windowInsets.getInsets(finalMask);
            int left = applyHorizontal ? initLeft + sys.left : initLeft;
            int top = applyTop ? initTop + sys.top : initTop;
            int right = applyHorizontal ? initRight + sys.right : initRight;
            int bottom = applyBottom ? initBottom + (includeIme ? combined.bottom : sys.bottom) : initBottom;
            v.setPadding(left, top, right, bottom);
            return windowInsets;
        });
        ViewCompat.requestApplyInsets(view);
    }

    public static void applyBottomMargin(View view) {
        if (view == null) return;
        ViewGroup.LayoutParams lp = view.getLayoutParams();
        if (!(lp instanceof ViewGroup.MarginLayoutParams)) return;
        final int initBottomMargin = ((ViewGroup.MarginLayoutParams) lp).bottomMargin;

        ViewCompat.setOnApplyWindowInsetsListener(view, (v, windowInsets) -> {
            Insets sys = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) v.getLayoutParams();
            params.bottomMargin = initBottomMargin + sys.bottom;
            v.setLayoutParams(params);
            return windowInsets;
        });
        ViewCompat.requestApplyInsets(view);
    }
}
