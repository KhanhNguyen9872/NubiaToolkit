package com.khanhnguyen9872.nubiatoolkit.hooks;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * Forces maximum screen brightness (255) during Face Unlock for fast, reliable
 * low-light facial recognition on RedMagic / Nubia devices.
 *
 * Verified directly on NX769J FaceVerify_ZTE.apk (REDMAGIC OS 11):
 * - com.zte.faceverify.utils.CommonUtils.setScreenBrightness(...)
 */
public class FaceBrightnessHook extends BaseHook {

    @Override
    public boolean shouldHook(LoadPackageParam lpparam) {
        return lpparam.packageName.equals("com.zte.faceverify");
    }

    private boolean isFaceBrightnessEnabled() {
        return HookUtils.isFlagEnabled(HookUtils.getSettings(), 23);
    }

    @Override
    public void hook(LoadPackageParam lpparam) throws Throwable {
        try {
            Class<?> cls = XposedHelpers.findClass("com.zte.faceverify.utils.CommonUtils", lpparam.classLoader);
            XposedBridge.hookAllMethods(cls, "setScreenBrightness", new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (!isFaceBrightnessEnabled() || param.args == null) return;
                    for (int i = 0; i < param.args.length; i++) {
                        if (param.args[i] instanceof Integer) {
                            int val = (Integer) param.args[i];
                            if (val > 0 && val < 255) {
                                param.args[i] = 255;
                            }
                            return;
                        }
                    }
                }
            });
        } catch (Throwable t) {
            XposedBridge.log("NubiaToolkit: FaceBrightnessHook failed: " + t.getMessage());
        }
    }
}
