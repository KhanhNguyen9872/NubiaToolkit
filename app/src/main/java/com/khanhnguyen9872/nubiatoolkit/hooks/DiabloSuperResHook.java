/*
 * Portions of this file are derived from:
 * https://github.com/KahramanEdit/DiabloSuperUnlock
 *
 * MIT License
 *
 * Copyright (c) 2026 Clenix/Kahraman
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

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
