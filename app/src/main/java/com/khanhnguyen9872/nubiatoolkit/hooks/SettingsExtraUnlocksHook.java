package com.khanhnguyen9872.nubiatoolkit.hooks;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * Unlocks hidden Android Settings options in com.android.settings (Settings_MFV_abroad):
 * - SystemUI refresh-rate quick toggle (ScreenRateSystemUIController).
 * - Resolution changer menu (ScreenUtils.isSupportResolutionChange).
 * - VoNR toggle & 5G debug info (SimUtils, ZteUtils).
 * - Extra color modes (ZteUtils.isSupportColorModeKuSai).
 * - Extra Side Shortcut Key actions (AI Key, Live Translator, Recorder, Transparent Wallpaper).
 * - Unmasks region-hidden utilities (Edge Touch Lock, Screen Record, Scheduled Power On/Off,
 *   Front Camera Algorithm, Shoulder Key Abroad, Launch Camera Mode).
 *
 * Verified directly on NX769J Settings_MFV_abroad.apk (REDMAGIC OS 11).
 */
public class SettingsExtraUnlocksHook extends BaseHook {

    @Override
    public boolean shouldHook(LoadPackageParam lpparam) {
        return lpparam.packageName.equals("com.android.settings");
    }

    private boolean isEnabled() {
        return HookUtils.isFlagEnabled(HookUtils.getSettings(), 35);
    }

    @Override
    public void hook(LoadPackageParam lpparam) throws Throwable {
        ClassLoader cl = lpparam.classLoader;

        XC_MethodHook retTrue = new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                if (isEnabled()) param.setResult(true);
            }
        };
        XC_MethodHook retFalse = new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                if (isEnabled()) param.setResult(false);
            }
        };

        hookMethods(cl, "com.zte.settings.display.screerefresh.ScreenRateSystemUIController",
                new String[]{"isShowSystemUiRateSwitch"}, retTrue);

        hookMethods(cl, "com.zte.settings.utils.ScreenUtils",
                new String[]{"isSupportResolutionChange"}, retTrue);

        hookMethods(cl, "com.zte.settings.utils.SimUtils",
                new String[]{"isSupportVonr"}, retTrue);

        hookMethods(cl, "com.zte.settings.utils.ZteUtils",
                new String[]{"isShowFiveGDebugMsg", "isSupportColorMode", "isSupportColorModeKuSai"}, retTrue);

        hookMethods(cl, "com.zte.settings.utility.sidekey.SideShortcutKeySettings",
                new String[]{
                    "isSupportAIKey", "isSupportFaceToFaceTranslation",
                    "isSupportLiveTranslator", "isSupportRecorder", "isSupportTransparentWallpaper"
                }, retTrue);

        hookMethods(cl, "com.zte.settings.utils.ZteUtilityUtils",
                new String[]{"isSupportFrontCameraAlgorithm", "isSupportShoulderKeyAbroad", "isSupportLaunchCameraMode"}, retTrue);

        hookMethods(cl, "com.zte.settings.utils.ZteUtilityUtils",
                new String[]{"needMaskEdgeTouchLock", "needMaskRecordScreen", "needMaskScheduledPowerOnOff"}, retFalse);
    }

    private static void hookMethods(ClassLoader cl, String className, String[] methods, XC_MethodHook cb) {
        try {
            Class<?> cls = XposedHelpers.findClassIfExists(className, cl);
            if (cls == null) return;
            for (String m : methods) {
                try {
                    XposedBridge.hookAllMethods(cls, m, cb);
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable t) {
            XposedBridge.log("NubiaToolkit: SettingsExtraUnlocksHook " + className + " failed: " + t.getMessage());
        }
    }
}
