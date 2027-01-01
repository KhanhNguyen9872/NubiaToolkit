/*
 * Portions of this file are derived from:
 * https://github.com/KahramanEdit/RedMagic-FaceBrightness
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
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * Forces maximum screen brightness (255) during Face Unlock for fast, reliable
 * low-light facial recognition on RedMagic / Nubia devices.
 *
 * Verified directly on NX769J FaceVerify_ZTE.apk (REDMAGIC OS 11):
 * - com.zte.faceverify.utils.CommonUtils.setScreenBrightness(...)
 */
public class FaceBrightnessHook extends BaseHook {

    @Override
    public boolean shouldHook(LoadPackageParam lpparam) {
        return lpparam.packageName.equals("com.zte.faceverify");
    }

    private boolean isFaceBrightnessEnabled() {
        return HookUtils.isFlagEnabled(HookUtils.getSettings(), 23);
    }

    @Override
    public void hook(LoadPackageParam lpparam) throws Throwable {
        try {
            Class<?> cls = XposedHelpers.findClass("com.zte.faceverify.utils.CommonUtils", lpparam.classLoader);
            XposedBridge.hookAllMethods(cls, "setScreenBrightness", new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (!isFaceBrightnessEnabled() || param.args == null) return;
                    for (int i = 0; i < param.args.length; i++) {
                        if (param.args[i] instanceof Integer) {
                            int val = (Integer) param.args[i];
                            if (val > 0 && val < 255) {
                                param.args[i] = 255;
                            }
                            return;
                        }
                    }
                }
            });
        } catch (Throwable t) {
            XposedBridge.log("NubiaToolkit: FaceBrightnessHook failed: " + t.getMessage());
        }
    }
}
