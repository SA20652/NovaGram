package com.exteragram.messenger.profilecolor;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;

import org.telegram.messenger.ApplicationLoader;

public final class KurogramCustomProfile {
    private static final String PREFS = "kurogram_custom_profile";
    private static final String KEY_ACCENT = "local_accent";

    private KurogramCustomProfile() {}

    private static SharedPreferences prefs(int account) {
        return ApplicationLoader.applicationContext.getSharedPreferences(PREFS + "_" + account, Context.MODE_PRIVATE);
    }

    public static int getAccent(int account) {
        return prefs(account).getInt(KEY_ACCENT, Color.TRANSPARENT);
    }

    private static void setAccent(int account, int color) {
        prefs(account).edit().putInt(KEY_ACCENT, color).apply();
    }

    private static void reset(int account) {
        prefs(account).edit().remove(KEY_ACCENT).apply();
    }

    public static void showEditor(Context context, int account, Runnable onChanged) {
        final String[] options = {"Ocean blue", "Violet", "Emerald", "Sunset", "Reset"};
        final int[] colors = {0xFF38A5E8, 0xFF9874E8, 0xFF36A879, 0xFFE88755};
        new android.app.AlertDialog.Builder(context)
            .setTitle("Оформить профиль")
            .setItems(options, (dialog, which) -> {
                if (which == options.length - 1) {
                    reset(account);
                } else {
                    setAccent(account, colors[which]);
                }
                if (onChanged != null) onChanged.run();
            })
            .setNegativeButton("Отмена", null)
            .show();
    }
}
