package com.khanhnguyen9872.nubiatoolkit.hooks;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * Bypasses ZTE system-level restrictions in android (services.jar):
 * - Anti-Brushing ADB install blocks (AntiBrushingZteHook.isAllowAdbInstall).
 * - Third-party APK sideload store installer checks (PackageInstallerSessionZteHook.isWhiteListedStoreInstaller).
 * - ZTE low-battery warning / 2% shutdown nag popups (ZteBatteryService).
 *
 * Verified directly on NX769J services.jar (REDMAGIC OS 11).
 */
public class SystemMiscBypassHook extends BaseHook {

    @Override
    public boolean shouldHook(LoadPackageParam lpparam) {
        return lpparam.packageName.equals("android");
    }

    private static boolean isEnabled() {
        return HookUtils.isFlagEnabled(HookUtils.getSettingsFastForSystem(), 41);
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

        try {
            Class<?> ab = XposedHelpers.findClassIfExists("com.android.server.pm.AntiBrushingZteHook", cl);
            if (ab != null) XposedBridge.hookAllMethods(ab, "isAllowAdbInstall", retTrue);
        } catch (Throwable ignored) {}

        try {
            Class<?> pi = XposedHelpers.findClassIfExists("com.android.server.pm.PackageInstallerSessionZteHook", cl);
            if (pi != null) XposedBridge.hookAllMethods(pi, "isWhiteListedStoreInstaller", retTrue);
        } catch (Throwable ignored) {}

        try {
            Class<?> bat = XposedHelpers.findClassIfExists("com.android.server.ZteBatteryService", cl);
            if (bat != null) {
                XposedBridge.hookAllMethods(bat, "shouldSendZTEBatteryLowLocked", retFalse);
                XposedBridge.hookAllMethods(bat, "shouldSendZTEBatteryLow_2_PCT_Locked", retFalse);
            }
        } catch (Throwable ignored) {}
    }
}
