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
