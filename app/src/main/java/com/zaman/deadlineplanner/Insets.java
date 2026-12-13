package com.zaman.deadlineplanner;

import android.app.Activity;
import android.view.View;

import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public final class Insets {

    private Insets() {
    }

    public static void apply(Activity activity, View top, View bottom, boolean lightStatusBar) {
        WindowCompat.getInsetsController(activity.getWindow(), activity.getWindow().getDecorView())
                .setAppearanceLightStatusBars(lightStatusBar);
        final int topStart = top.getPaddingTop();
        final int bottomStart = bottom.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(activity.findViewById(android.R.id.content), (v, insets) -> {
            androidx.core.graphics.Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            int ime = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom;
            top.setPadding(top.getPaddingLeft(), topStart + bars.top, top.getPaddingRight(), top.getPaddingBottom());
            bottom.setPadding(bottom.getPaddingLeft(), bottom.getPaddingTop(), bottom.getPaddingRight(),
                    bottomStart + Math.max(bars.bottom, ime));
            return insets;
        });
    }
}
