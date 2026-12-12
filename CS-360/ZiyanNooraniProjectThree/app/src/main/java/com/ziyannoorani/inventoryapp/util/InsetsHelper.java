package com.ziyannoorani.inventoryapp.util;

import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Apps that target Android 15 or newer draw edge to edge by default. This
 * pads a screen's root view so content clears the status bar, the
 * navigation bar, and the on-screen keyboard.
 */
public final class InsetsHelper {

    private InsetsHelper() {
        // Static helpers only.
    }

    public static void padForSystemBars(View root) {
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, windowInsets) -> {
            Insets bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
    }
}
