package com.khanhnguyen9872.nubiatoolkit.hooks;

import android.text.TextUtils;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * Unlocks per-game whitelists in Game Space for:
 * - Touch Partition AI Adjust (ControlPanelFeatureHelper.supportAiAdjustByFeature / supportGames)
 * - Precision Touch Control (ControlPanelFeatureHelper.supportPrecisionByFeature / precisionSupportGames)
 * - Sharpen Display (PerformanceUtils.supportSharpenDisplay)
 * - DTS:X Ultra (PerformanceUtils.supportDTSXULTR)
 *
 * Verified on REDMAGIC OS 11 GameSpace.apk (v16.0, unobfuscated).
 */
public class TouchDisplayAudioHook extends BaseHook {

    @Override
    public boolean shouldHook(LoadPackageParam lpparam) {
        return lpparam.packageName.equals("cn.nubia.gamelauncher");
    }

    private boolean isTouchDisplayAudioEnabled() {
        Object[] settings = HookUtils.getSettings();
        return settings.length > 15 && (Boolean) settings[0] && (Boolean) settings[15];
    }

    @Override
    public void hook(LoadPackageParam lpparam) throws Throwable {
        String cpCls = "cn.nubia.gamelauncher.gamecontrolpanel.utils.ControlPanelFeatureHelper";
        String perfCls = "cn.nubia.gamelauncher.gamecontrolpanel.PerformanceUtils";

        XC_MethodHook returnTrueIfPkg = new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                if (isTouchDisplayAudioEnabled()) {
                    String pkg = (String) param.args[0];
                    if (!TextUtils.isEmpty(pkg)) {
                        param.setResult(true);
                    }
                }
            }
        };

        XC_MethodHook returnBoxedTrueIfPkg = new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                if (isTouchDisplayAudioEnabled()) {
                    String pkg = (String) param.args[0];
                    if (!TextUtils.isEmpty(pkg)) {
                        param.setResult(Boolean.TRUE);
                    }
                }
            }
        };

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader, cpCls,
            new String[]{"supportAiAdjustByFeature"},
            Boolean.class, new Class<?>[]{String.class}, false,
            returnBoxedTrueIfPkg
        );

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader, cpCls,
            new String[]{"supportGames"},
            boolean.class, new Class<?>[]{String.class}, false,
            returnTrueIfPkg
        );

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader, cpCls,
            new String[]{"supportPrecisionByFeature"},
            Boolean.class, new Class<?>[]{String.class}, false,
            returnBoxedTrueIfPkg
        );

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader, cpCls,
            new String[]{"precisionSupportGames"},
            boolean.class, new Class<?>[]{String.class}, false,
            returnTrueIfPkg
        );

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader, perfCls,
            new String[]{"supportSharpenDisplay"},
            boolean.class, new Class<?>[]{String.class}, false,
            returnTrueIfPkg
        );

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader, perfCls,
            new String[]{"supportDTSXULTR"},
            boolean.class, new Class<?>[]{String.class}, false,
            returnTrueIfPkg
        );
    }
}
