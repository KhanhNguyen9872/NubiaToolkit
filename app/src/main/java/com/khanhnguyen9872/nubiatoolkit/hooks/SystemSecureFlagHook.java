package com.khanhnguyen9872.nubiatoolkit.hooks;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * Disables FLAG_SECURE screenshot & screen-recording blocks across both System Framework
 * (android) and ZTE Screenshot/Recorder (com.android.ztescreenshot).
 *
 * Verified directly on NX769J services.jar and ZteScreenshot_MFV_abroad.apk (REDMAGIC OS 11).
 */
public class SystemSecureFlagHook extends BaseHook {

    @Override
    public boolean shouldHook(LoadPackageParam lpparam) {
        return lpparam.packageName.equals("android")
                || lpparam.packageName.equals("com.android.ztescreenshot");
    }

    private static boolean isEnabled(boolean isSystem) {
        Object[] s = isSystem ? HookUtils.getSettingsFastForSystem() : HookUtils.getSettings();
        return HookUtils.isFlagEnabled(s, 40);
    }

    @Override
    public void hook(LoadPackageParam lpparam) throws Throwable {
        ClassLoader cl = lpparam.classLoader;

        if (lpparam.packageName.equals("android")) {
            XC_MethodHook retFalseSys = new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (isEnabled(true)) param.setResult(false);
                }
            };
            for (String clsName : new String[]{
                    "com.android.server.wm.WindowState",
                    "com.android.server.wm.WindowManagerService"}) {
                try {
                    Class<?> cls = XposedHelpers.findClassIfExists(clsName, cl);
                    if (cls != null) XposedBridge.hookAllMethods(cls, "isSecureLocked", retFalseSys);
                } catch (Throwable ignored) {}
            }
        } else if (lpparam.packageName.equals("com.android.ztescreenshot")) {
            XC_MethodHook retFalseApp = new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (isEnabled(false)) param.setResult(false);
                }
            };
            try {
                Class<?> pdu = XposedHelpers.findClassIfExists("com.android.ztescreenshot.longcapture.PictureDataUtils", cl);
                if (pdu != null) {
                    XposedBridge.hookAllMethods(pdu, "getIsSecure", retFalseApp);
                    XposedBridge.hookAllMethods(pdu, "setIsSecure", new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) {
                            if (isEnabled(false) && param.args != null && param.args.length > 0 && param.args[0] instanceof Boolean) {
                                param.args[0] = false;
                            }
                        }
                    });
                }
            } catch (Throwable ignored) {}

            try {
                Class<?> util = XposedHelpers.findClassIfExists("com.android.ztescreenshot.tools.Util", cl);
                if (util != null) XposedBridge.hookAllMethods(util, "getWindowIsSecure", retFalseApp);
            } catch (Throwable ignored) {}

            try {
                Class<?> lcv = XposedHelpers.findClassIfExists("com.android.ztescreenshot.longcapture.LongCaptureView", cl);
                if (lcv != null) {
                    XposedBridge.hookAllMethods(lcv, "needDisableLongCapture", retFalseApp);
                    XposedBridge.hookAllMethods(lcv, "forbidLongcapture", new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) {
                            if (isEnabled(false) && param.args != null && param.args.length > 0 && param.args[0] instanceof Boolean) {
                                param.args[0] = false;
                            }
                        }
                    });
                }
            } catch (Throwable ignored) {}
        }
    }
}
