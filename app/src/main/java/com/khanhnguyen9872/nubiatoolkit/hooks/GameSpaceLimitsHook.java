package com.khanhnguyen9872.nubiatoolkit.hooks;

import android.content.ContentResolver;
import android.provider.Settings;

import java.util.List;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * Removes misc Game Space limits & restrictions:
 * - Expands Custom Performance Profile slots from 12 to 64 (CustomPerfProfileManager.getIdleSerial)
 * - Disables App Time / Sleep Lock checks (AppTimeLockHelper.getLimitedLockedStatusAppList -> false)
 * - Removes statusbar & navigation-bar bans in games (nubia_game_ban_statusbar / nubia_game_ban_naviges -> 0)
 *
 * Verified on REDMAGIC OS 11 GameSpace.apk (v16.0, unobfuscated).
 */
public class GameSpaceLimitsHook extends BaseHook {

    private static final int EXPANDED_MAX_PROFILES = 64;

    @Override
    public boolean shouldHook(LoadPackageParam lpparam) {
        return lpparam.packageName.equals("cn.nubia.gamelauncher");
    }

    private boolean isLimitsRemovedEnabled() {
        Object[] settings = HookUtils.getSettings();
        return settings.length > 17 && (Boolean) settings[0] && (Boolean) settings[17];
    }

    @Override
    public void hook(LoadPackageParam lpparam) throws Throwable {
        // 1. Expand Custom Performance Profile slots (12 -> 64)
        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader,
            "cn.nubia.gamelauncher.gamecontrolpanel.performancetuning.CustomPerfProfileManager",
            new String[]{"getIdleSerial"},
            int.class, new Class<?>[0], false,
            new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    if (!isLimitsRemovedEnabled()) return;
                    Object res = param.getResult();
                    if (res instanceof Integer && (Integer) res >= 0) return;
                    try {
                        List<?> list = (List<?>) XposedHelpers.getObjectField(param.thisObject, "mCustomPerfProfileList");
                        if (list == null) return;
                        for (int candidate = 0; candidate < EXPANDED_MAX_PROFILES; candidate++) {
                            boolean used = false;
                            for (Object item : list) {
                                int serial = (Integer) XposedHelpers.callMethod(item, "getSerial");
                                if (serial == candidate) {
                                    used = true;
                                    break;
                                }
                            }
                            if (!used) {
                                param.setResult(candidate);
                                return;
                            }
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
        );

        // 2. Disable App Time / Sleep Lock list check
        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader,
            "cn.nubia.gamecenter.settings.applearning.AppTimeLockHelper",
            new String[]{"getLimitedLockedStatusAppList"},
            boolean.class, new Class<?>[0], false,
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (isLimitsRemovedEnabled()) {
                        param.setResult(false);
                    }
                }
            }
        );

        // 3. Remove statusbar / navigation bar bans inside GameSpace
        HookUtils.hookFirstMatchingMethod(
            Settings.Global.class,
            new String[]{"getInt"},
            int.class, new Class<?>[]{ContentResolver.class, String.class, int.class}, false,
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    String key = (String) param.args[1];
                    if (("nubia_game_ban_statusbar".equals(key) || "nubia_game_ban_naviges".equals(key))
                            && isLimitsRemovedEnabled()) {
                        param.setResult(0);
                    }
                }
            }
        );
    }
}
