/*
 * Portions of this file are derived from:
 * https://github.com/KahramanEdit/RedMagic-GameSpace-CustomMode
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

import android.content.res.Resources;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * Fixes two firmware bugs when the hidden Custom Performance Mode is enabled:
 * 1. Replaces missing TextViewZTE inflation tags with standard android.widget.TextView in GameSpace.
 * 2. Aligns leftMargin across the 4 landscape mode buttons in GameAssist PerformanceViewController
 *    (supports both OS 10 unobfuscated and OS 11 v16.5 R8 methods D0/E0/F0/V + field m).
 *
 * Verified on NX769J GameAssist.apk (v16.5) & GameSpace.apk (v16.0).
 */
public class CustomModeFixHook extends BaseHook {

    private static final String[] MODE_IDS = {
        "game_assist_performance_effect_expand_economize",
        "game_assist_performance_effect_expand_balance",
        "game_assist_performance_effect_expand_awakening",
        "game_assist_performance_effect_expand_custome"
    };

    private static final String[] ROOT_VIEW_FIELDS = {"mModuleRootView", "m"};
    private static final String[] PANEL_METHODS = {
        "initView", "initExpandPanel", "updateRotationText", "updateButtonText",
        "D0", "E0", "F0", "V"
    };

    @Override
    public boolean shouldHook(LoadPackageParam lpparam) {
        return lpparam.packageName.equals("cn.nubia.gamelauncher") ||
               lpparam.packageName.equals("cn.nubia.gameassist");
    }

    private boolean isCustomModeFixEnabled() {
        return HookUtils.isFlagEnabled(HookUtils.getSettings(), 24);
    }

    @Override
    public void hook(LoadPackageParam lpparam) throws Throwable {
        if (lpparam.packageName.equals("cn.nubia.gamelauncher")) {
            XC_MethodHook replaceTag = new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (param.args == null || !isCustomModeFixEnabled()) return;
                    for (int i = 0; i < param.args.length; i++) {
                        if (param.args[i] instanceof String && ((String) param.args[i]).endsWith("TextViewZTE")) {
                            param.args[i] = "android.widget.TextView";
                        }
                    }
                }
            };
            for (String m : new String[]{"createViewFromTag", "createView", "tryCreateView"}) {
                try {
                    XposedBridge.hookAllMethods(LayoutInflater.class, m, replaceTag);
                } catch (Throwable ignored) {
                }
            }
        } else if (lpparam.packageName.equals("cn.nubia.gameassist")) {
            try {
                Class<?> cls = XposedHelpers.findClass("cn.nubia.gameassist.performance.PerformanceViewController", lpparam.classLoader);
                XC_MethodHook fixMarginHook = new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        if (!isCustomModeFixEnabled()) return;
                        fixMargins(param.thisObject);
                    }
                };
                for (String m : PANEL_METHODS) {
                    try {
                        XposedBridge.hookAllMethods(cls, m, fixMarginHook);
                    } catch (Throwable ignored) {
                    }
                }
            } catch (Throwable t) {
                XposedBridge.log("NubiaToolkit: CustomModeFixHook PerformanceViewController failed: " + t.getMessage());
            }
        }
    }

    private static void fixMargins(Object controller) {
        try {
            Object rootObj = HookUtils.getObjectFieldFirst(controller, ROOT_VIEW_FIELDS);
            if (!(rootObj instanceof View)) return;
            View root = (View) rootObj;
            Resources res = root.getResources();
            if (res == null) return;

            View[] views = new View[MODE_IDS.length];
            int minMargin = Integer.MAX_VALUE;
            int found = 0;
            for (int i = 0; i < MODE_IDS.length; i++) {
                int id = res.getIdentifier(MODE_IDS[i], "id", "cn.nubia.gameassist");
                if (id == 0) continue;
                View v = root.findViewById(id);
                if (v == null) continue;
                views[i] = v;
                ViewGroup.LayoutParams lp = v.getLayoutParams();
                if (lp instanceof ViewGroup.MarginLayoutParams) {
                    int lm = ((ViewGroup.MarginLayoutParams) lp).leftMargin;
                    found++;
                    if (lm >= 0 && lm <= 300 && lm < minMargin) {
                        minMargin = lm;
                    }
                }
            }
            if (found < 2 || minMargin == Integer.MAX_VALUE) return;
            for (View v : views) {
                if (v == null) continue;
                ViewGroup.LayoutParams lp = v.getLayoutParams();
                if (lp instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
                    if (mlp.leftMargin != minMargin) {
                        mlp.leftMargin = minMargin;
                        v.setLayoutParams(mlp);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }
}
