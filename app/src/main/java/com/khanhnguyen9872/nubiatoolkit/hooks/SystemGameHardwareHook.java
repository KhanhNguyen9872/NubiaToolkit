package com.khanhnguyen9872.nubiatoolkit.hooks;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * Unlocks RedMagic hardware gaming features at the system_server (android) layer:
 * - 4D Vibration hardware whitelist (Vibration4D629Controller.isWhiteListApp).
 * - Gyroscope sensitivity & Sharpen display (PerformanceUtils).
 * - Hunting Mode / color invert & Game Voice (GameStrengthenCtrl, GameStrengthenModeCtrl).
 * - Shoulder trigger Move-Vision (TouchGameKeyVisionController.isSupportTgkMoveVision).
 *
 * Verified directly on NX769J services.jar (REDMAGIC OS 11).
 */
public class SystemGameHardwareHook extends BaseHook {

    @Override
    public boolean shouldHook(LoadPackageParam lpparam) {
        return lpparam.packageName.equals("android");
    }

    private static boolean isEnabled() {
        return HookUtils.isFlagEnabled(HookUtils.getSettingsFastForSystem(), 38);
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

        hookMethods(cl, "com.android.server.redmagic.game.vibration4d.Vibration4D629Controller",
                new String[]{"isWhiteListApp"}, retTrue);
        hookMethods(cl, "com.android.server.redmagic.game.gameperformance.PerformanceUtils",
                new String[]{"isSupportGyroSen", "supportSharpenDisplay"}, retTrue);
        hookMethods(cl, "com.android.server.redmagic.game.GameStrengthenCtrl",
                new String[]{"supportColorInvertApps"}, retTrue);
        hookMethods(cl, "com.android.server.redmagic.game.GameStrengthenModeCtrl",
                new String[]{"isSupportGameVoice", "supportColorInvertApps"}, retTrue);
        hookMethods(cl, "com.android.server.redmagic.game.touchgamekey.TouchGameKeyVisionController",
                new String[]{"isSupportTgkMoveVision"}, retTrue);
    }

    private static void hookMethods(ClassLoader cl, String clsName, String[] methods, XC_MethodHook cb) {
        try {
            Class<?> cls = XposedHelpers.findClassIfExists(clsName, cl);
            if (cls == null) return;
            for (String m : methods) {
                try { XposedBridge.hookAllMethods(cls, m, cb); } catch (Throwable ignored) {}
            }
        } catch (Throwable t) {
            XposedBridge.log("NubiaToolkit: SystemGameHardwareHook " + clsName + " failed: " + t.getMessage());
        }
    }
}
