package com.khanhnguyen9872.nubiatoolkit.hooks;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * Unlocks extra KeyMapCenter limits in cn.nubia.keymapcenter:
 * - Allows Key/Mouse mapping on all apps (KeyMouseMgr.isAllowKeyMouseMap / isSupportKeyMouseMap).
 * - Unlocks Local KeyMouse support & expands max mapped elements (LkmMgr.isSupported / checkSupport / getMaxSize).
 * - Enables Continuous Click (rapid-fire) globally (Util.isSupportContinuousClick).
 *
 * Verified directly on NX769J KeyMapCenter.apk (REDMAGIC OS 11).
 */
public class KeyMapExtraUnlocksHook extends BaseHook {

    @Override
    public boolean shouldHook(LoadPackageParam lpparam) {
        return lpparam.packageName.equals("cn.nubia.keymapcenter");
    }

    private boolean isEnabled() {
        return HookUtils.isFlagEnabled(HookUtils.getSettings(), 36);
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

        try {
            Class<?> kmCls = XposedHelpers.findClassIfExists("cn.nubia.keymousemap.KeyMouseMgr", cl);
            if (kmCls != null) {
                XposedBridge.hookAllMethods(kmCls, "isAllowKeyMouseMap", retTrue);
                XposedBridge.hookAllMethods(kmCls, "isSupportKeyMouseMap", retTrue);
            }
        } catch (Throwable t) {
            XposedBridge.log("NubiaToolkit: KeyMapExtraUnlocksHook KeyMouseMgr failed: " + t.getMessage());
        }

        try {
            Class<?> lkmCls = XposedHelpers.findClassIfExists("cn.nubia.localkeymouse.LkmMgr", cl);
            if (lkmCls != null) {
                XposedBridge.hookAllMethods(lkmCls, "isSupported", retTrue);
                XposedBridge.hookAllMethods(lkmCls, "checkSupport", retTrue);
                XposedBridge.hookAllMethods(lkmCls, "getMaxSize", new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        if (!isEnabled()) return;
                        Object r = param.getResult();
                        int cur = (r instanceof Integer) ? (Integer) r : 0;
                        if (cur < 64) {
                            param.setResult(64);
                        }
                    }
                });
            }
        } catch (Throwable t) {
            XposedBridge.log("NubiaToolkit: KeyMapExtraUnlocksHook LkmMgr failed: " + t.getMessage());
        }

        try {
            Class<?> utilCls = XposedHelpers.findClassIfExists("cn.nubia.keymapcenter.util.Util", cl);
            if (utilCls != null) {
                XposedBridge.hookAllMethods(utilCls, "isSupportContinuousClick", retTrue);
            }
        } catch (Throwable t) {
            XposedBridge.log("NubiaToolkit: KeyMapExtraUnlocksHook Util failed: " + t.getMessage());
        }
    }
}
