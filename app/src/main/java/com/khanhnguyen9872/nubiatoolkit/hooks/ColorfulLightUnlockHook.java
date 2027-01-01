package com.khanhnguyen9872.nubiatoolkit.hooks;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * Unlocks hidden RGB lighting options, brightness control, night mode, and device-gated
 * lamp preferences in cn.nubia.colorfullight.
 *
 * Verified directly on NX769J ColorFulLight.apk (REDMAGIC OS 11).
 */
public class ColorfulLightUnlockHook extends BaseHook {

    @Override
    public boolean shouldHook(LoadPackageParam lpparam) {
        return lpparam.packageName.equals("cn.nubia.colorfullight");
    }

    private boolean isEnabled() {
        return HookUtils.isFlagEnabled(HookUtils.getSettings(), 44);
    }

    @Override
    public void hook(LoadPackageParam lpparam) throws Throwable {
        ClassLoader cl = lpparam.classLoader;

        XC_MethodHook retTrue = new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                if (isEnabled()) param.setResult(Boolean.TRUE);
            }
        };

        try {
            Class<?> cfg = XposedHelpers.findClassIfExists("cn.nubia.colorfullight.device.DeviceConfigUtils", cl);
            if (cfg != null) XposedBridge.hookAllMethods(cfg, "isSupportColorfulLight", retTrue);
        } catch (Throwable ignored) {}

        try {
            Class<?> dev = XposedHelpers.findClassIfExists("cn.nubia.colorfullight.device.DeviceUtils", cl);
            if (dev != null) {
                XposedBridge.hookAllMethods(dev, "isDeviceSupportBrightness", retTrue);
                XposedBridge.hookAllMethods(dev, "isDeviceSupportNightMode", retTrue);
            }
        } catch (Throwable ignored) {}

        try {
            Class<?> lc = XposedHelpers.findClassIfExists("cn.nubia.colorfullight.config.LightingConfig", cl);
            if (lc != null) XposedBridge.hookAllMethods(lc, "isEnableType", retTrue);
        } catch (Throwable ignored) {}

        try {
            Class<?> frag = XposedHelpers.findClassIfExists("cn.nubia.colorfullight.fragment.PhoneLampsFragment", cl);
            if (frag != null) {
                XposedBridge.hookAllMethods(frag, "removePreferencesUnsupportedByDevice", new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        if (isEnabled()) param.setResult(null);
                    }
                });
            }
        } catch (Throwable ignored) {}
    }
}
