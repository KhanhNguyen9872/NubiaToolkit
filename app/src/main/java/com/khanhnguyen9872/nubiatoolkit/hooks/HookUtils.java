package com.khanhnguyen9872.nubiatoolkit.hooks;

import android.app.AndroidAppHelper;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.SystemClock;
import android.widget.Toast;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XSharedPreferences;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;

/**
 * Utility class providing shared helper methods for all hooks.
 */
public class HookUtils {

    private static final String MODULE_PKG = "com.khanhnguyen9872.nubiatoolkit";
    private static final String PREF_NAME = "com.khanhnguyen9872.nubiatoolkit_preferences";
    private static final Uri SETTINGS_URI = Uri.parse("content://com.khanhnguyen9872.nubiatoolkit.provider/settings");

    private static final long SYSTEM_CACHE_TTL_MS = 2500L;
    private static volatile Object[] sSystemCachedSettings = null;
    private static volatile long sSystemCacheTimeMs = 0L;
    private static volatile boolean sSystemRefreshScheduled = false;
    private static volatile Handler sSystemBgHandler = null;
    private static volatile XSharedPreferences sXPrefs = null;

    private static Object[] defaultSettings() {
        return new Object[]{
            true,  // [0] global
            true,  // [1] nokill
            true,  // [2] showToast
            "en",  // [3] langCode
            false, // [4] globalMode
            false, // [5] hideEnergyCube
            false, // [6] superResolution
            false, // [7] watermarkLength
            false, // [8] smallWindow
            false, // [9] gyroSensitivity
            false, // [10] shoulderTrigger
            false, // [11] allPlugins
            false, // [12] diabloSuperRes
            false, // [13] deviceFeatures
            false, // [14] playModeUnlock
            false, // [15] touchDisplayAudio
            false, // [16] rapidFire2x
            false, // [17] gamespaceLimits
            false, // [18] macroMouseUnlock
            false, // [19] gameStretch
            false, // [20] splitScreenUnlock
            false, // [21] cameraZoomSlomo
            false, // [22] cameraLivePhoto
            false, // [23] faceBrightness
            false, // [24] customModeFix
            false, // [25] gameSpaceAutoSync
            false, // [26] volumeLock
            false, // [27] zram24gb
            1.0f,  // [28] gyroMultiplier
            2.0f,  // [29] rapidFireMultiplier
            2.0f,  // [30] mouseMultiplier
            false, // [31] cameraThermalLimit
            false, // [32] cameraProModes
            false, // [33] gameSpaceExtraUnlocks
            false, // [34] gameAssistExtraFeatures
            false, // [35] settingsExtraUnlocks
            false, // [36] keyMapExtraUnlocks
            false, // [37] faceExtra
            false, // [38] sysGameHw
            false, // [39] sysDisplayMultitask
            false, // [40] sysDisableSecure
            false, // [41] sysMiscBypass
            false, // [42] doubleAppUnlock
            false, // [43] screenshotRecorderBoost
            false  // [44] colorfulLightUnlock
        };
    }

    private static Object[] querySettingsFromContext(Context context) {
        Object[] out = defaultSettings();
        if (context == null) return null;
        try {
            Cursor cursor = context.getContentResolver().query(SETTINGS_URI, null, null, null, null);
            if (cursor != null) {
                try {
                    if (cursor.moveToFirst()) {
                        int cols = cursor.getColumnCount();
                        out[0] = cursor.getInt(0) == 1;
                        out[1] = cursor.getInt(1) == 1;
                        if (cols > 2) out[2] = cursor.getInt(2) == 1;
                        if (cols > 3) out[3] = cursor.getString(3);
                        for (int i = 4; i <= 27 && i < cols; i++) {
                            out[i] = cursor.getInt(i) == 1;
                        }
                        if (cols > 28) out[28] = clampMult(cursor.getFloat(28), 1.0f);
                        if (cols > 29) out[29] = clampMult(cursor.getFloat(29), 2.0f);
                        if (cols > 30) out[30] = clampMult(cursor.getFloat(30), 2.0f);
                        for (int i = 31; i <= 44 && i < cols; i++) {
                            out[i] = cursor.getInt(i) == 1;
                        }
                        return out;
                    }
                } finally {
                    cursor.close();
                }
            }
        } catch (Throwable t) {
            XposedBridge.log("NubiaToolkit: Failed to query provider: " + t.getMessage());
        }
        return null;
    }

    private static float clampMult(float v, float fallback) {
        if (Float.isNaN(v) || Float.isInfinite(v) || v < 1.0f || v > 5.0f) return fallback;
        return v;
    }

    private static Object[] readSettingsFromXPrefs() {
        try {
            if (sXPrefs == null) {
                XSharedPreferences p = new XSharedPreferences(MODULE_PKG, PREF_NAME);
                p.makeWorldReadable();
                sXPrefs = p;
            }
            sXPrefs.reload();
            if (!sXPrefs.getFile().canRead()) {
                return null;
            }
            Object[] out = defaultSettings();
            out[0] = sXPrefs.getBoolean("pref_global_enabled", true);
            out[1] = sXPrefs.getBoolean("pref_nokill_enabled", true);
            out[2] = sXPrefs.getBoolean("pref_show_toasts", true);
            String lang = sXPrefs.getString("pref_language", "en");
            out[3] = ("vi".equals(lang) || "Tiếng Việt".equals(lang)) ? "vi" : "en";
            out[4] = sXPrefs.getBoolean("pref_global_mode_enabled", false);
            out[5] = sXPrefs.getBoolean("pref_hide_energy_cube", false);
            out[6] = sXPrefs.getBoolean("pref_super_resolution_enabled", false);
            out[7] = sXPrefs.getBoolean("pref_watermark_length_enabled", false);
            out[8] = sXPrefs.getBoolean("pref_small_window_enabled", false);
            out[9] = sXPrefs.getBoolean("pref_gyro_sensitivity_enabled", false);
            out[10] = sXPrefs.getBoolean("pref_shoulder_trigger_enabled", false);
            out[11] = sXPrefs.getBoolean("pref_all_plugins_enabled", false);
            out[12] = sXPrefs.getBoolean("pref_diablo_super_res_enabled", false);
            out[13] = sXPrefs.getBoolean("pref_device_features_enabled", false);
            out[14] = sXPrefs.getBoolean("pref_play_mode_unlock_enabled", false);
            out[15] = sXPrefs.getBoolean("pref_touch_display_audio_enabled", false);
            out[16] = sXPrefs.getBoolean("pref_rapid_fire_2x_enabled", false);
            out[17] = sXPrefs.getBoolean("pref_gamespace_limits_enabled", false);
            out[18] = sXPrefs.getBoolean("pref_macro_mouse_unlock_enabled", false);
            out[19] = sXPrefs.getBoolean("pref_game_stretch_enabled", false);
            out[20] = sXPrefs.getBoolean("pref_split_screen_unlock_enabled", false);
            out[21] = sXPrefs.getBoolean("pref_camera_zoom_slomo_enabled", false);
            out[22] = sXPrefs.getBoolean("pref_camera_live_photo_enabled", false);
            out[23] = sXPrefs.getBoolean("pref_face_brightness_enabled", false);
            out[24] = sXPrefs.getBoolean("pref_custom_mode_fix_enabled", false);
            out[25] = sXPrefs.getBoolean("pref_gamespace_autosync_enabled", false);
            out[26] = sXPrefs.getBoolean("pref_volume_lock_enabled", false);
            out[27] = sXPrefs.getBoolean("pref_zram_24gb_enabled", false);
            out[28] = clampMult(sXPrefs.getFloat("pref_gyro_multiplier", 1.0f), 1.0f);
            out[29] = clampMult(sXPrefs.getFloat("pref_rapid_fire_multiplier", 2.0f), 2.0f);
            out[30] = clampMult(sXPrefs.getFloat("pref_mouse_multiplier", 2.0f), 2.0f);
            out[31] = sXPrefs.getBoolean("pref_camera_thermal_limit_enabled", false);
            out[32] = sXPrefs.getBoolean("pref_camera_pro_modes_enabled", false);
            out[33] = sXPrefs.getBoolean("pref_gamespace_extra_unlocks_enabled", false);
            out[34] = sXPrefs.getBoolean("pref_gameassist_extra_features_enabled", false);
            out[35] = sXPrefs.getBoolean("pref_settings_extra_unlocks_enabled", false);
            out[36] = sXPrefs.getBoolean("pref_keymap_extra_unlocks_enabled", false);
            out[37] = sXPrefs.getBoolean("pref_face_extra_enabled", false);
            out[38] = sXPrefs.getBoolean("pref_sys_game_hw_enabled", false);
            out[39] = sXPrefs.getBoolean("pref_sys_display_multitask_enabled", false);
            out[40] = sXPrefs.getBoolean("pref_sys_disable_secure_enabled", false);
            out[41] = sXPrefs.getBoolean("pref_sys_misc_bypass_enabled", false);
            out[42] = sXPrefs.getBoolean("pref_doubleapp_unlock_enabled", false);
            out[43] = sXPrefs.getBoolean("pref_screenshot_recorder_boost_enabled", false);
            out[44] = sXPrefs.getBoolean("pref_colorfullight_unlock_enabled", false);
            return out;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static Object[] getSettings() {
        Context context = AndroidAppHelper.currentApplication();
        Object[] res = querySettingsFromContext(context);
        if (res != null) return res;
        res = readSettingsFromXPrefs();
        if (res != null) return res;
        return defaultSettings();
    }

    public static Object[] getSettingsFastForSystem() {
        long now = SystemClock.uptimeMillis();
        Object[] cached = sSystemCachedSettings;
        if (cached != null && (now - sSystemCacheTimeMs) < SYSTEM_CACHE_TTL_MS) {
            return cached;
        }
        if (!sSystemRefreshScheduled) {
            sSystemRefreshScheduled = true;
            ensureSystemBgHandler().post(new Runnable() {
                @Override
                public void run() {
                    try {
                        Object[] loaded = null;
                        try {
                            Class<?> atCls = Class.forName("android.app.ActivityThread");
                            Object at = atCls.getMethod("currentActivityThread").invoke(null);
                            if (at != null) {
                                Context sysCtx = (Context) atCls.getMethod("getSystemContext").invoke(at);
                                loaded = querySettingsFromContext(sysCtx);
                            }
                        } catch (Throwable ignored) {
                        }
                        if (loaded == null) {
                            loaded = readSettingsFromXPrefs();
                        }
                        if (loaded != null) {
                            sSystemCachedSettings = loaded;
                        } else if (sSystemCachedSettings == null) {
                            sSystemCachedSettings = defaultSettings();
                        }
                        sSystemCacheTimeMs = SystemClock.uptimeMillis();
                    } finally {
                        sSystemRefreshScheduled = false;
                    }
                }
            });
        }
        if (cached != null) return cached;
        Object[] xp = readSettingsFromXPrefs();
        if (xp != null) {
            sSystemCachedSettings = xp;
            sSystemCacheTimeMs = now;
            return xp;
        }
        return defaultSettings();
    }

    private static Handler ensureSystemBgHandler() {
        Handler h = sSystemBgHandler;
        if (h == null) {
            synchronized (HookUtils.class) {
                h = sSystemBgHandler;
                if (h == null) {
                    HandlerThread ht = new HandlerThread("NubiaToolkitSysPrefs");
                    ht.start();
                    h = new Handler(ht.getLooper());
                    sSystemBgHandler = h;
                }
            }
        }
        return h;
    }

    public static boolean isFlagEnabled(Object[] settings, int index) {
        return settings != null && settings.length > index
                && Boolean.TRUE.equals(settings[0])
                && Boolean.TRUE.equals(settings[index]);
    }

    public static float getFloatSetting(Object[] settings, int index, float fallback) {
        if (settings != null && settings.length > index && settings[index] instanceof Float) {
            return clampMult((Float) settings[index], fallback);
        }
        return fallback;
    }

    public static boolean hookFirstMatchingMethod(
            ClassLoader classLoader,
            String className,
            String[] candidateNames,
            Class<?> returnType,
            Class<?>[] paramTypes,
            boolean allowUniqueSignatureFallback,
            XC_MethodHook callback) {
        try {
            Class<?> clazz = XposedHelpers.findClass(className, classLoader);
            return hookFirstMatchingMethod(clazz, candidateNames, returnType, paramTypes, allowUniqueSignatureFallback, callback);
        } catch (Throwable t) {
            XposedBridge.log("NubiaToolkit: Class not found " + className + ": " + t.getMessage());
            return false;
        }
    }

    public static boolean hookFirstMatchingMethod(
            Class<?> clazz,
            String[] candidateNames,
            Class<?> returnType,
            Class<?>[] paramTypes,
            boolean allowUniqueSignatureFallback,
            XC_MethodHook callback) {
        Class<?>[] expectedParams = (paramTypes != null) ? paramTypes : new Class<?>[0];

        if (candidateNames != null) {
            for (String name : candidateNames) {
                Method m = findDeclaredMethodExact(clazz, name, returnType, expectedParams);
                if (m != null) {
                    XposedBridge.hookMethod(m, callback);
                    XposedBridge.log("NubiaToolkit: Hooked " + clazz.getSimpleName() + "." + m.getName() + "()");
                    return true;
                }
            }
        }

        if (allowUniqueSignatureFallback) {
            Method unique = null;
            int matches = 0;
            for (Method m : clazz.getDeclaredMethods()) {
                if (returnType != null && !m.getReturnType().equals(returnType)) continue;
                if (Arrays.equals(m.getParameterTypes(), expectedParams)) {
                    unique = m;
                    matches++;
                }
            }
            if (matches == 1 && unique != null) {
                XposedBridge.hookMethod(unique, callback);
                XposedBridge.log("NubiaToolkit: Hooked (sig fallback) " + clazz.getSimpleName() + "." + unique.getName() + "()");
                return true;
            }
        }

        XposedBridge.log("NubiaToolkit: No matching method in " + clazz.getName()
                + " candidates=" + Arrays.toString(candidateNames));
        return false;
    }

    private static Method findDeclaredMethodExact(Class<?> clazz, String name, Class<?> returnType, Class<?>[] expectedParams) {
        for (Method m : clazz.getDeclaredMethods()) {
            if (!m.getName().equals(name)) continue;
            if (returnType != null && !m.getReturnType().equals(returnType)) continue;
            if (Arrays.equals(m.getParameterTypes(), expectedParams)) {
                return m;
            }
        }
        return null;
    }

    public static boolean setBooleanFieldFirst(Object target, String[] candidateNames, boolean value) {
        if (target == null || candidateNames == null) return false;
        for (String name : candidateNames) {
            Class<?> c = target.getClass();
            while (c != null) {
                try {
                    Field f = c.getDeclaredField(name);
                    if (f.getType() == boolean.class) {
                        f.setAccessible(true);
                        f.setBoolean(target, value);
                        return true;
                    }
                } catch (NoSuchFieldException ignored) {
                } catch (Throwable t) {
                    XposedBridge.log("NubiaToolkit: Failed setting field " + name + ": " + t.getMessage());
                }
                c = c.getSuperclass();
            }
        }
        return false;
    }

    public static Object getObjectFieldFirst(Object target, String[] candidateNames) {
        if (target == null || candidateNames == null) return null;
        for (String name : candidateNames) {
            Class<?> c = target.getClass();
            while (c != null) {
                try {
                    Field f = c.getDeclaredField(name);
                    f.setAccessible(true);
                    return f.get(target);
                } catch (NoSuchFieldException ignored) {
                } catch (Throwable ignored) {
                }
                c = c.getSuperclass();
            }
        }
        return null;
    }

    public static void showToast(final String message) {
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                try {
                    Toast.makeText(AndroidAppHelper.currentApplication(), message, Toast.LENGTH_SHORT).show();
                } catch (Exception e) {
                    XposedBridge.log("NubiaToolkit: Failed to show toast: " + e.getMessage());
                }
            }
        });
    }

    public static String getLocalizedNoKillToast(String lang) {
        if ("vi".equals(lang) || "1".equals(lang)) return "Đã chặn dọn dẹp tự động";
        return "Prevent Automatic Cleaning";
    }

    public static String getLocalizedGlobalGameModeToast(String lang) {
        if ("vi".equals(lang) || "1".equals(lang)) return "Chế độ Game Toàn Cầu đang bật";
        return "Global Game Mode Active";
    }
}
