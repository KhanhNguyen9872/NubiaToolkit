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
