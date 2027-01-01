package com.khanhnguyen9872.nubiatoolkit.hooks;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * Bypasses thermal and low-battery restrictions in Nubia Camera (com.android.camera):
 * - Prevents FlashPopupDrawerButton / PopupFlashButton from blocking flash on high temp.
 * - Suppresses ThermalCamMonitor broadcast registration and BatteryLevelMonitor unable-work lockouts.
 * - Disables low-battery monitoring for HDR and Adaptive Shot in Config.
 *
 * Verified directly on NX769J NubiaCamera.apk (REDMAGIC OS 11).
 */
public class CameraThermalLimitHook extends BaseHook {

    @Override
    public boolean shouldHook(LoadPackageParam lpparam) {
        return lpparam.packageName.equals("com.android.camera");
    }

    private boolean isEnabled() {
        return HookUtils.isFlagEnabled(HookUtils.getSettings(), 31);
    }

    @Override
    public void hook(LoadPackageParam lpparam) throws Throwable {
        ClassLoader cl = lpparam.classLoader;

        // 1. Flash thermal checks
        for (String clsName : new String[]{
                "cn.nubia.camera.extendedUI.FlashPopupDrawerButton",
                "cn.nubia.camera.extendedUI.PopupFlashButton"}) {
            try {
                Class<?> cls = XposedHelpers.findClassIfExists(clsName, cl);
                if (cls == null) continue;
                XposedBridge.hookAllMethods(cls, "isTemperatureTooHigh", new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        if (isEnabled()) param.setResult(false);
                    }
                });
                XposedBridge.hookAllMethods(cls, "getThermalTemperature", new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        if (isEnabled()) param.setResult(25);
                    }
                });
            } catch (Throwable t) {
                XposedBridge.log("NubiaToolkit: CameraThermalLimitHook " + clsName + " failed: " + t.getMessage());
            }
        }

        // 2. ThermalCamMonitor shutdown / warning receiver
        try {
            Class<?> thermalCls = XposedHelpers.findClassIfExists("cn.nubia.camera.ThermalCamMonitor", cl);
            if (thermalCls != null) {
                XposedBridge.hookAllMethods(thermalCls, "registerThermalCamReceiver", new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        if (isEnabled()) param.setResult(null);
                    }
                });
            }
        } catch (Throwable t) {
            XposedBridge.log("NubiaToolkit: CameraThermalLimitHook ThermalCamMonitor failed: " + t.getMessage());
        }

        // 3. Low-battery camera lockout & flash/HDR restrictions
        try {
            Class<?> batCls = XposedHelpers.findClassIfExists("cn.nubia.camera.BatteryLevelMonitor", cl);
            if (batCls != null) {
                XposedBridge.hookAllMethods(batCls, "setBatteryUnableWorkListener", new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        if (isEnabled()) param.setResult(null);
                    }
                });
                XposedBridge.hookAllMethods(batCls, "getBatteryPercent", new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        if (!isEnabled()) return;
                        Object r = param.getResult();
                        if (r instanceof Integer && (Integer) r < 50) {
                            param.setResult(50);
                        }
                    }
                });
            }
        } catch (Throwable t) {
            XposedBridge.log("NubiaToolkit: CameraThermalLimitHook BatteryLevelMonitor failed: " + t.getMessage());
        }

        // 4. Low-battery HDR / AdaptiveShot monitors in Config
        try {
            Class<?> cfgCls = XposedHelpers.findClassIfExists("cn.nubia.camera.nubiacameraconfig.Config", cl);
            if (cfgCls != null) {
                XC_MethodHook retFalse = new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        if (isEnabled()) param.setResult(false);
                    }
                };
                XposedBridge.hookAllMethods(cfgCls, "moniterLowBattery4HDR", retFalse);
                XposedBridge.hookAllMethods(cfgCls, "moniterLowBattery4AdaptiveAppShot", retFalse);
            }
        } catch (Throwable t) {
            XposedBridge.log("NubiaToolkit: CameraThermalLimitHook Config failed: " + t.getMessage());
        }
    }
}
