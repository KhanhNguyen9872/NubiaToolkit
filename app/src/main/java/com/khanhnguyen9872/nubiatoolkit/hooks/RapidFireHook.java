package com.khanhnguyen9872.nubiatoolkit.hooks;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * Multiplies shoulder-trigger Rapid Fire (multi-click) tap rate in Game Space
 * using the configurable multiplier slider (1.0x - 5.0x, default 2.0x).
 *
 * Verified on REDMAGIC OS 11 GameSpace.apk (v16.0, unobfuscated):
 * - cn.nubia.tgk.proxy.InputManagerProxy.setTgkRapidFireCount(int, int)
 */
public class RapidFireHook extends BaseHook {

    @Override
    public boolean shouldHook(LoadPackageParam lpparam) {
        return lpparam.packageName.equals("cn.nubia.gamelauncher");
    }

    @Override
    public void hook(LoadPackageParam lpparam) throws Throwable {
        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader,
            "cn.nubia.tgk.proxy.InputManagerProxy",
            new String[]{"setTgkRapidFireCount"},
            null,
            new Class<?>[]{int.class, int.class},
            false,
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    Object[] settings = HookUtils.getSettings();
                    if (!HookUtils.isFlagEnabled(settings, 16)) return;
                    if (param.args[0] instanceof Integer) {
                        int count = (Integer) param.args[0];
                        float mult = HookUtils.getFloatSetting(settings, 29, 2.0f);
                        if (count > 0 && mult > 1.0f) {
                            param.args[0] = Math.round(count * mult);
                        }
                    }
                }
            }
        );
    }
}
