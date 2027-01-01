package com.khanhnguyen9872.nubiatoolkit.hooks;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * Unlocks 60 FPS & high-bitrate (48 Mbps) screen recording, unlimited scroll length
 * for long screenshots, and removes long-capture blocks in com.android.ztescreenshot.
 *
 * Verified directly on NX769J ZteScreenshot_MFV_abroad.apk (REDMAGIC OS 11).
 */
public class ScreenshotRecorderHook extends BaseHook {

    @Override
    public boolean shouldHook(LoadPackageParam lpparam) {
        return lpparam.packageName.equals("com.android.ztescreenshot");
    }

    private boolean isEnabled() {
        return HookUtils.isFlagEnabled(HookUtils.getSettings(), 43);
    }

    @Override
    public void hook(LoadPackageParam lpparam) throws Throwable {
        ClassLoader cl = lpparam.classLoader;

        // 1. Boost built-in screen recorder from hardcoded 30/24 fps -> 60 fps & 48 Mbps High bitrate
        try {
            Class<?> profCls = XposedHelpers.findClassIfExists(
                    "com.android.ztescreenshot.recordscreen.RecordProfileHelper", cl);
            if (profCls != null) {
                XposedBridge.hookAllMethods(profCls, "getRecordFrameRate", new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        if (isEnabled()) param.setResult(60);
                    }
                });
                XposedBridge.hookAllMethods(profCls, "getRecordBitRateHigh", new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        if (!isEnabled()) return;
                        Object r = param.getResult();
                        int cur = (r instanceof Integer) ? (Integer) r : 0;
                        if (cur < 48000000) param.setResult(48000000);
                    }
                });
                XposedBridge.hookAllMethods(profCls, "isHighLevelDevice", new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        if (isEnabled()) param.setResult(true);
                    }
                });
                XposedBridge.hookAllMethods(profCls, "isLowLevelDevice", new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        if (isEnabled()) param.setResult(false);
                    }
                });
            }
        } catch (Throwable t) {
            XposedBridge.log("NubiaToolkit: ScreenshotRecorderHook RecordProfileHelper failed: " + t.getMessage());
        }

        // 2. Expand long screenshot max scroll height safely (without breaking auto-stop)
        try {
            Class<?> modelCls = XposedHelpers.findClassIfExists(
                    "com.android.ztescreenshot.longcapture.supersnap.model.LongSnapModel", cl);
            if (modelCls != null) {
                XposedBridge.hookAllMethods(modelCls, "initLongSnapMaxLength", new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        if (!isEnabled()) return;
                        Object r = param.getResult();
                        int cur = (r instanceof Integer) ? (Integer) r : 0;
                        if (cur < 60000) param.setResult(60000);
                    }
                });
                XposedBridge.hookAllMethods(modelCls, "getMaxScrollHeight", new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        if (!isEnabled()) return;
                        Object r = param.getResult();
                        int cur = (r instanceof Integer) ? (Integer) r : 0;
                        if (cur < 60000) param.setResult(60000);
                    }
                });
            }
        } catch (Throwable ignored) {}

        try {
            Class<?> viewCls = XposedHelpers.findClassIfExists(
                    "com.android.ztescreenshot.longcapture.LongCaptureView", cl);
            if (viewCls != null) {
                XposedBridge.hookAllMethods(viewCls, "forbidLongcapture", new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        if (isEnabled() && param.args != null && param.args.length > 0 && param.args[0] instanceof Boolean) {
                            param.args[0] = false;
                        }
                    }
                });
                XposedBridge.hookAllMethods(viewCls, "needDisableLongCapture", new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        if (isEnabled()) param.setResult(false);
                    }
                });
            }
        } catch (Throwable ignored) {}

        try {
            Class<?> utilCls = XposedHelpers.findClassIfExists("com.android.ztescreenshot.tools.Util", cl);
            if (utilCls != null) {
                XposedBridge.hookAllMethods(utilCls, "isSupportPhoneRecord", new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        if (isEnabled()) param.setResult(true);
                    }
                });
            }
        } catch (Throwable ignored) {}
    }
}
