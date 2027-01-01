/*
 * Portions of this file are derived from:
 * https://github.com/KahramanEdit/RedMagic-Trigger-Unlocker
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

import android.content.Context;
import android.text.TextUtils;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * Hook module for "Unlock Gyroscope Sensitivity" + Gyro Sensitivity Multiplier (1.0x - 5.0x).
 * Bypasses gyro_sen_white_list in both Game Space UI (cn.nubia.gamelauncher)
 * and system_server LcdTouchCtrl (android), and optionally scales gyro_x / gyro_y values.
 *
 * Verified on REDMAGIC OS 11 live APKs & services.jar:
 * - GameSpace.apk: PerformanceUtils.hasGyroSenFun(String), isSupportGyroSen(Context), TouchOperationBean.isSupportGyro()
 * - services.jar: com.android.server.redmagic.game.LcdTouchCtrl.hasGyroSenFun(String), setNodeStrVal(String, String)
 */
public class GyroscopeSensitivityHook extends BaseHook {

    @Override
    public boolean shouldHook(LoadPackageParam lpparam) {
        return lpparam.packageName.equals("cn.nubia.gamelauncher") ||
               lpparam.packageName.equals("android");
    }

    @Override
    public void hook(LoadPackageParam lpparam) throws Throwable {
        if (lpparam.packageName.equals("android")) {
            String lcdCls = "com.android.server.redmagic.game.LcdTouchCtrl";

            HookUtils.hookFirstMatchingMethod(
                lpparam.classLoader,
                lcdCls,
                new String[]{"hasGyroSenFun"},
                boolean.class,
                new Class<?>[]{String.class},
                false,
                new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        if (HookUtils.isFlagEnabled(HookUtils.getSettingsFastForSystem(), 9)) {
                            String pkgName = (String) param.args[0];
                            if (!TextUtils.isEmpty(pkgName)) {
                                param.setResult(true);
                            }
                        }
                    }
                }
            );

            HookUtils.hookFirstMatchingMethod(
                lpparam.classLoader,
                lcdCls,
                new String[]{"setNodeStrVal"},
                null,
                new Class<?>[]{String.class, String.class},
                false,
                new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        String path = (String) param.args[0];
                        String val = (String) param.args[1];
                        if (path == null || val == null) return;
                        if (!path.contains("gyro_x") && !path.contains("gyro_y")) return;
                        Object[] settings = HookUtils.getSettingsFastForSystem();
                        if (!HookUtils.isFlagEnabled(settings, 9)) return;
                        float mult = HookUtils.getFloatSetting(settings, 28, 1.0f);
                        if (Math.abs(mult - 1.0f) < 0.01f) return;
                        try {
                            float parsed = Float.parseFloat(val.trim());
                            param.args[1] = String.valueOf(Math.round(parsed * mult));
                        } catch (Throwable ignored) {
                        }
                    }
                }
            );
            return;
        }

        String perfCls = "cn.nubia.gamelauncher.gamecontrolpanel.PerformanceUtils";

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader,
            perfCls,
            new String[]{"hasGyroSenFun"},
            boolean.class,
            new Class<?>[]{String.class},
            false,
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (HookUtils.isFlagEnabled(HookUtils.getSettings(), 9)) {
                        String pkgName = (String) param.args[0];
                        if (!TextUtils.isEmpty(pkgName)) {
                            param.setResult(true);
                        }
                    }
                }
            }
        );

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader,
            perfCls,
            new String[]{"isSupportGyroSen"},
            boolean.class,
            new Class<?>[]{Context.class},
            false,
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (HookUtils.isFlagEnabled(HookUtils.getSettings(), 9)) {
                        param.setResult(true);
                    }
                }
            }
        );

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader,
            "cn.nubia.gamelauncher.gamecontrolpanel.TouchOperationBean",
            new String[]{"isSupportGyro"},
            boolean.class,
            new Class<?>[0],
            false,
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (HookUtils.isFlagEnabled(HookUtils.getSettings(), 9)) {
                        param.setResult(true);
                    }
                }
            }
        );
    }
}
