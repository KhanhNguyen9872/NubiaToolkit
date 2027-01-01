package com.khanhnguyen9872.nubiatoolkit.hooks;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * Keeps high refresh rate (120Hz) in Split-Screen and enables Multi-Resume so both
 * split-screen / multi-landscape apps remain active simultaneously without pausing.
 *
 * Verified directly on NX769J services.jar (REDMAGIC OS 11).
 */
public class SystemDisplayMultitaskHook extends BaseHook {

    @Override
    public boolean shouldHook(LoadPackageParam lpparam) {
        return lpparam.packageName.equals("android");
    }

    private static boolean isEnabled() {
        return HookUtils.isFlagEnabled(HookUtils.getSettingsFastForSystem(), 39);
    }

    @Override
    public void hook(LoadPackageParam lpparam) throws Throwable {
        ClassLoader cl = lpparam.classLoader;

        try {
            Class<?> rrc = XposedHelpers.findClassIfExists("com.android.server.am.ScreenRefreshRateController", cl);
            if (rrc != null) {
                XposedBridge.hookAllMethods(rrc, "shouldFixFps4SplitScreen", new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        if (isEnabled()) param.setResult(false);
                    }
                });
            }
        } catch (Throwable t) {
            XposedBridge.log("NubiaToolkit: SystemDisplayMultitaskHook ScreenRefreshRateController failed: " + t.getMessage());
        }

        try {
            Class<?> ml = XposedHelpers.findClassIfExists("com.android.server.wm.ZteMultiLandsWindowService", cl);
            if (ml != null) {
                XC_MethodHook retTrue = new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        if (isEnabled()) param.setResult(true);
                    }
                };
                for (String m : new String[]{
                        "isSupportMultiResume",
                        "isSupportMultiResumeMetaData",
                        "shouldSkipPausingForMultiLandscape",
                        "shouldSkipPausingForMultiLandscapeWhenRealStart"}) {
                    try { XposedBridge.hookAllMethods(ml, m, retTrue); } catch (Throwable ignored) {}
                }
            }
        } catch (Throwable t) {
            XposedBridge.log("NubiaToolkit: SystemDisplayMultitaskHook ZteMultiLandsWindowService failed: " + t.getMessage());
        }
    }
}
