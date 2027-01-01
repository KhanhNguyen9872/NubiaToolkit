package com.khanhnguyen9872.nubiatoolkit.hooks;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * Unlocks extra hidden Game Space features in cn.nubia.gamelauncher:
 * - Portrait-mode Shoulder Triggers (TgkFeatureUtil).
 * - Auto Highlight / Death Replay recording & Resource Pre-Download for all games (FunctionAllocationHelper).
 * - Hidden OverClock UI toggle & High Touch Sampling Rate (virtual.db.Utils, TouchOperationHelper).
 * - Custom BGM, Live Atmosphere, Mirror/Experience Host Mode, Screen 3D & Shoulder-key launch.
 *
 * Verified directly on NX769J GameSpace.apk (REDMAGIC OS 11).
 */
public class GameSpaceExtraUnlocksHook extends BaseHook {

    @Override
    public boolean shouldHook(LoadPackageParam lpparam) {
        return lpparam.packageName.equals("cn.nubia.gamelauncher");
    }

    private boolean isEnabled() {
        return HookUtils.isFlagEnabled(HookUtils.getSettings(), 33);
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
        XC_MethodHook retFalse = new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                if (isEnabled()) param.setResult(Boolean.FALSE);
            }
        };

        hookMethods(cl, "cn.nubia.tgk.util.TgkFeatureUtil",
                new String[]{"isTgkSupportPortrait", "isSupportTgkPortraitLandscapeEnable"}, retTrue);

        hookMethods(cl, "cn.nubia.gamelauncher.gamecontrolpanel.utils.FunctionAllocationHelper",
                new String[]{"supportGameHighLight", "supportRecordDie", "supportResourcePreDownload", "supportResourcePreDownloadByCurPkg"}, retTrue);
        hookMethods(cl, "cn.nubia.gamelauncher.gamecontrolpanel.utils.FunctionAllocationHelper",
                new String[]{"isOnlySupportManualRecord", "isOnlySupportRandomManualRecord"}, retFalse);

        hookMethods(cl, "cn.nubia.gamelauncher.gamecontrolpanel.virtual.db.Utils",
                new String[]{"supportOverClock"}, retTrue);

        hookMethods(cl, "cn.nubia.gamelauncher.gamecontrolpanel.utils.TouchOperationHelper",
                new String[]{"supportHighTouchRate"}, retTrue);

        hookMethods(cl, "cn.nubia.common.config.GameSpaceConfig",
                new String[]{"supportCustomizedBgm", "supportLiveAtmosphere", "supportExperienceHostMode"}, retTrue);

        hookMethods(cl, "cn.nubia.common.util.FeatureUtil",
                new String[]{"supportMirrorHost", "isSupportShoulderKeyLaunchGamespace", "isSupportScreen3D"}, retTrue);
    }

    private static void hookMethods(ClassLoader cl, String className, String[] methods, XC_MethodHook cb) {
        try {
            Class<?> cls = XposedHelpers.findClassIfExists(className, cl);
            if (cls == null) return;
            for (String m : methods) {
                try {
                    XposedBridge.hookAllMethods(cls, m, cb);
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable t) {
            XposedBridge.log("NubiaToolkit: GameSpaceExtraUnlocksHook " + className + " failed: " + t.getMessage());
        }
    }
}
