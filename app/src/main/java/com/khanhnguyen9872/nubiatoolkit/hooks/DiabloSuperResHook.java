package com.khanhnguyen9872.nubiatoolkit.hooks;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * Allows Diablo, Balance, and Eco performance modes to run simultaneously with
 * Superior Pic Quality (Super Resolution) without forced disable or mode-switch popups.
 *
 * Verified on REDMAGIC OS 11 GameAssist.apk (v16.5 R8) and OS 10 / NX809J:
 * - SuperResolutionViewController: isEconomizeOrBalanceMode(int) / u(int) -> false
 * - PerformanceModeController: isOpenSuperResolution() -> false (OS 10 / NX809J)
 * - PerformanceModeController: getPerformanceMode(String) -> returns 3 (Rise) when queried by SuperResolutionTile
 */
public class DiabloSuperResHook extends BaseHook {

    @Override
    public boolean shouldHook(LoadPackageParam lpparam) {
        return lpparam.packageName.equals("cn.nubia.gameassist");
    }

    private boolean isDiabloSuperResEnabled() {
        Object[] settings = HookUtils.getSettings();
        return settings.length > 12 && (Boolean) settings[0] && (Boolean) settings[12];
    }

    @Override
    public void hook(LoadPackageParam lpparam) throws Throwable {
        String srvcCls = "cn.nubia.plugin.superresolution.SuperResolutionViewController";
        String perfCls = "cn.nubia.gameassist.performance.PerformanceModeController";

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader, srvcCls,
            new String[]{"isEconomizeOrBalanceMode", "u"},
            boolean.class, new Class<?>[]{int.class}, false,
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (isDiabloSuperResEnabled()) {
                        param.setResult(false);
                    }
                }
            }
        );

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader, perfCls,
            new String[]{"isOpenSuperResolution"},
            boolean.class, new Class<?>[0], false,
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (isDiabloSuperResEnabled()) {
                        param.setResult(false);
                    }
                }
            }
        );

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader, perfCls,
            new String[]{"getPerformanceMode"},
            int.class, new Class<?>[]{String.class}, false,
            new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    if (!isDiabloSuperResEnabled()) return;
                    Object result = param.getResult();
                    if (!(result instanceof Integer)) return;
                    int mode = (Integer) result;
                    // Mode 1 = Eco, 2 = Balance, 5 = Diablo -> report 3 (Rise) to SuperResolutionTile
                    if (mode == 1 || mode == 2 || mode == 5) {
                        for (StackTraceElement el : Thread.currentThread().getStackTrace()) {
                            if (el.getClassName().contains("SuperResolutionTile")) {
                                param.setResult(3);
                                return;
                            }
                        }
                    }
                }
            }
        );
    }
}
