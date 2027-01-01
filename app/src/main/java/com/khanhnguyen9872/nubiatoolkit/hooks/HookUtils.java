package com.khanhnguyen9872.nubiatoolkit.hooks;

import android.app.AndroidAppHelper;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;

/**
 * Utility class providing shared helper methods for all hooks.
 */
public class HookUtils {

    /**
     * Get settings from the provider.
     * @return Object array: [global(bool), nokill(bool), showToast(bool), langCode(String),
     *                        globalMode(bool), hideEnergyCube(bool), superResolution(bool), watermarkLength(bool), smallWindow(bool)]
     */
    public static Object[] getSettings() {
        boolean global = true;
        boolean nokill = true;
        boolean showToast = true;
        boolean globalMode = false;
        boolean hideEnergyCube = false;
        boolean superResolution = false;
        boolean watermarkLength = false;
        boolean smallWindow = false;
        String langCode = "en";

        try {
            Context context = AndroidAppHelper.currentApplication();
            if (context != null) {
                Cursor cursor = context.getContentResolver().query(
                    Uri.parse("content://com.khanhnguyen9872.nubiatoolkit.provider/settings"),
                    null, null, null, null);

                if (cursor != null) {
                    try {
                        if (cursor.moveToFirst()) {
                            global = cursor.getInt(0) == 1;
                            nokill = cursor.getInt(1) == 1;
                            if (cursor.getColumnCount() > 2) showToast = cursor.getInt(2) == 1;
                            if (cursor.getColumnCount() > 3) langCode = cursor.getString(3);
                            if (cursor.getColumnCount() > 4) globalMode = cursor.getInt(4) == 1;
                            if (cursor.getColumnCount() > 5) hideEnergyCube = cursor.getInt(5) == 1;
                            if (cursor.getColumnCount() > 6) superResolution = cursor.getInt(6) == 1;
                            if (cursor.getColumnCount() > 7) watermarkLength = cursor.getInt(7) == 1;
                            if (cursor.getColumnCount() > 8) smallWindow = cursor.getInt(8) == 1;
                        }
                    } finally {
                        cursor.close();
                    }
                }
            }
        } catch (Throwable t) {
            XposedBridge.log("NubiaToolkit: Failed to query provider: " + t.getMessage());
        }
        return new Object[]{global, nokill, showToast, langCode, globalMode, hideEnergyCube, superResolution, watermarkLength, smallWindow};
    }

    /**
     * Hook the first matching method by candidate names (e.g. OS 10 unobfuscated name, then OS 11 R8 name).
     * If none of the candidate names match and allowUniqueSignatureFallback is true, resolves the unique
     * declared method matching exact (returnType, paramTypes).
     *
     * @return true if a method was found and hooked
     */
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

    /**
     * Set the first existing boolean field matching candidateNames on target object (walks superclasses).
     */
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

    /**
     * Display a toast message on the main thread.
     * @param message Message to display
     */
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

    /**
     * Get localized message for "Prevent Automatic Cleaning" toast.
     */
    public static String getLocalizedNoKillToast(String lang) {
        if ("vi".equals(lang) || "1".equals(lang)) return "Đã chặn dọn dẹp tự động";
        return "Prevent Automatic Cleaning";
    }

    /**
     * Get localized message for "Global Game Mode" toast.
     */
    public static String getLocalizedGlobalGameModeToast(String lang) {
        if ("vi".equals(lang) || "1".equals(lang)) return "Chế độ Game Toàn Cầu đang bật";
        return "Global Game Mode Active";
    }
}
