package com.exteragram.messenger.profilecolor;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.widget.Toast;

import org.telegram.messenger.FileLog;
import org.telegram.ui.ActionBar.BaseFragment;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Map;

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

    public static void showEditor(BaseFragment fragment, int account, Runnable onChanged) {
        if (fragment == null || fragment.getContext() == null) {
            return;
        }
        try {
            Class<?> controllerClass = Class.forName(
                    "com.exteragram.messenger.plugins.PluginsController");
            Object controller = controllerClass.getMethod("getInstance").invoke(null);
            Object pluginsObject = controllerClass.getMethod("getPlugins").invoke(controller);
            Object plugin = ((Map<?, ?>) pluginsObject).get("custom_profile");
            if (plugin == null || !Boolean.TRUE.equals(
                    plugin.getClass().getMethod("isEnabled").invoke(plugin))) {
                Toast.makeText(fragment.getContext(),
                        "Включите плагин Custom Profile в разделе «Плагины».",
                        Toast.LENGTH_LONG).show();
                return;
            }

            Class<?> settingsClass = Class.forName(
                    "com.exteragram.messenger.plugins.ui.PluginSettingsActivity");
            Constructor<?> constructor = settingsClass.getConstructor(plugin.getClass());
            BaseFragment settingsFragment = (BaseFragment) constructor.newInstance(plugin);
            fragment.presentFragment(settingsFragment);

            Object settings = controllerClass.getMethod(
                    "getPluginSettingsList", String.class).invoke(controller, "custom_profile");
            if (settings == null) {
                Method loadSettings = controllerClass.getMethod(
                        "loadPluginSettings", String.class);
                loadSettings.invoke(controller, "custom_profile");
            }
        } catch (Throwable e) {
            FileLog.e("[Custom Profile] Не удалось открыть редактор плагина", e);
            Toast.makeText(fragment.getContext(),
                    "Не удалось открыть редактор Custom Profile. Проверьте, что плагин установлен и включён.",
                    Toast.LENGTH_LONG).show();
        }
    }
}
