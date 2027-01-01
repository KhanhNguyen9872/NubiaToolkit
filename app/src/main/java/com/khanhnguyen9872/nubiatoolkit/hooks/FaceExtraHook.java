package com.khanhnguyen9872.nubiatoolkit.hooks;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * Unlocks Face Unlock low-light screen fill-light and disables the distracting
 * under-display camera ring animation in com.zte.faceverify.
 *
 * Verified directly on NX769J FaceVerify_ZTE.apk (REDMAGIC OS 11).
 */
public class FaceExtraHook extends BaseHook {

    @Override
    public boolean shouldHook(LoadPackageParam lpparam) {
        return lpparam.packageName.equals("com.zte.faceverify");
    }

    private boolean isEnabled() {
        return HookUtils.isFlagEnabled(HookUtils.getSettings(), 37);
    }

    @Override
    public void hook(LoadPackageParam lpparam) throws Throwable {
        try {
            Class<?> cls = XposedHelpers.findClassIfExists(
                    "com.zte.faceverify.config.AlgorithmConfig", lpparam.classLoader);
            if (cls == null) return;

            XposedBridge.hookAllMethods(cls, "supportLightUp", new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (isEnabled()) param.setResult(true);
                }
            });

            XposedBridge.hookAllMethods(cls, "supportUnderScreenCameraAnimation", new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (isEnabled()) param.setResult(false);
                }
            });
        } catch (Throwable t) {
            XposedBridge.log("NubiaToolkit: FaceExtraHook failed: " + t.getMessage());
        }
    }
}
