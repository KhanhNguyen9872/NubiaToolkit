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
import android.view.View;
import android.widget.SeekBar;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * Unlocks Macro, Mouse Sensitivity Range (configurable 1.0x - 5.0x slider),
 * Unlimited Macro Action Steps (EditPolicyView$3), Stopwatch & Plugin Trigger limits across:
 * - cn.nubia.keymapcenter (KeyMapCenter)
 * - com.zte.game.plugintrigger (GamePluginTrigger)
 * - cn.nubia.gamehelpmodule (NubiaGameHelperModule)
 *
 * Verified directly against live REDMAGIC OS 11 APKs on NX769J.
 */
public class MacroMouseHook extends BaseHook {

    @Override
    public boolean shouldHook(LoadPackageParam lpparam) {
        return lpparam.packageName.equals("cn.nubia.keymapcenter") ||
               lpparam.packageName.equals("com.zte.game.plugintrigger") ||
               lpparam.packageName.equals("cn.nubia.gamehelpmodule");
    }

    private boolean isMacroMouseEnabled() {
        return HookUtils.isFlagEnabled(HookUtils.getSettings(), 18);
    }

    @Override
    public void hook(LoadPackageParam lpparam) throws Throwable {
        if (lpparam.packageName.equals("cn.nubia.keymapcenter")) {
            hookKeyMapCenter(lpparam);
        } else if (lpparam.packageName.equals("com.zte.game.plugintrigger")) {
            hookPluginTrigger(lpparam);
        } else if (lpparam.packageName.equals("cn.nubia.gamehelpmodule")) {
            hookGameHelpModule(lpparam);
        }
    }

    private void hookKeyMapCenter(LoadPackageParam lpparam) {
        // Expand max range of mouse sensitivity SeekBar using configurable multiplier (1.0x - 5.0x)
        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader,
            "cn.nubia.keymousemap.ui.GeneralSettingsPanel",
            new String[]{"onFinishInflate"},
            void.class, new Class<?>[0], false,
            new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    Object[] settings = HookUtils.getSettings();
                    if (!HookUtils.isFlagEnabled(settings, 18)) return;
                    float mult = HookUtils.getFloatSetting(settings, 30, 2.0f);
                    if (mult <= 1.0f) return;
                    try {
                        SeekBar bar = (SeekBar) XposedHelpers.getObjectField(param.thisObject, "mMouseSensitivityBar");
                        if (bar != null) {
                            int curMax = bar.getMax();
                            int newMax = Math.max(10, Math.round(curMax * mult));
                            if (newMax > curMax) {
                                bar.setMax(newMax);
                            }
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
        );

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader,
            "cn.nubia.localkeymouse.util.OneKeyLinkHelper",
            new String[]{"isMacroEnable"},
            boolean.class, new Class<?>[]{Context.class, String.class}, false,
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (isMacroMouseEnabled()) param.setResult(true);
                }
            }
        );
    }

    private void hookPluginTrigger(LoadPackageParam lpparam) {
        XC_MethodHook returnTrue = new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                if (isMacroMouseEnabled()) param.setResult(true);
            }
        };
        XC_MethodHook returnFalse = new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                if (isMacroMouseEnabled()) param.setResult(false);
            }
        };

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader,
            "com.zte.game.plugintrigger.service.PluginsController",
            new String[]{"isMacroEnable"},
            boolean.class, new Class<?>[]{String.class}, false,
            returnTrue
        );

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader,
            "com.zte.game.plugintrigger.utils.BlacklistUtils",
            new String[]{"isDisableMacro"},
            boolean.class, new Class<?>[]{String.class}, false,
            returnFalse
        );

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader,
            "com.zte.game.plugintrigger.utils.BlacklistUtils",
            new String[]{"isDisableStopwatch"},
            boolean.class, new Class<?>[]{String.class}, false,
            returnFalse
        );

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader,
            "com.zte.game.plugintrigger.plugins.PluginInfo",
            new String[]{"isSupport"},
            boolean.class, new Class<?>[0], false,
            returnTrue
        );

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader,
            "com.zte.game.plugintrigger.policy.PolicyManager",
            new String[]{"getLegalRangeValue"},
            long.class, new Class<?>[]{long.class, long.class, long.class}, false,
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (isMacroMouseEnabled()) {
                        param.setResult(param.args[0]);
                    }
                }
            }
        );

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader,
            "com.zte.game.plugintrigger.client.views.EditPolicyView",
            new String[]{"initView"},
            void.class, new Class<?>[0], false,
            new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    if (!isMacroMouseEnabled()) return;
                    try { XposedHelpers.setIntField(param.thisObject, "mAccuracy", 40); } catch (Throwable ignored) {}
                    try { XposedHelpers.setIntField(param.thisObject, "mColorTolerance", 12); } catch (Throwable ignored) {}
                    try { XposedHelpers.setIntField(param.thisObject, "mPolicyInterval", 1); } catch (Throwable ignored) {}
                }
            }
        );

        // Remove max 2-action limit in EditPolicyView$3.onClick(View)
        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader,
            "com.zte.game.plugintrigger.client.views.EditPolicyView$3",
            new String[]{"onClick"},
            void.class, new Class<?>[]{View.class}, false,
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (!isMacroMouseEnabled()) return;
                    try {
                        Object outer = XposedHelpers.getObjectField(param.thisObject, "this$0");
                        if (outer == null) return;
                        Object adapter = XposedHelpers.getObjectField(outer, "mSelectActionsAdatper");
                        if (adapter != null) {
                            XposedHelpers.callMethod(adapter, "addItem");
                            param.setResult(null);
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
        );
    }

    private void hookGameHelpModule(LoadPackageParam lpparam) {
        XC_MethodHook returnTrue = new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                if (isMacroMouseEnabled()) param.setResult(true);
            }
        };
        XC_MethodHook returnFalse = new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                if (isMacroMouseEnabled()) param.setResult(false);
            }
        };

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader,
            "cn.nubia.gamehelper.utils.PackageUtils",
            new String[]{"isBlackPackageName"},
            boolean.class, new Class<?>[]{String.class}, false,
            returnFalse
        );

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader,
            "cn.nubia.gamehelper.db.DbHelper",
            new String[]{"isPackageCanUseMacro"},
            boolean.class, new Class<?>[]{String.class}, false,
            returnTrue
        );

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader,
            "cn.nubia.gamehelper.db.DbHelper",
            new String[]{"macroCanUse"},
            boolean.class, new Class<?>[0], false,
            returnTrue
        );

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader,
            "cn.nubia.gamehelper.db.DbHelper",
            new String[]{"getSpeedModeValue"},
            boolean.class, new Class<?>[0], false,
            returnTrue
        );

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader,
            "cn.nubia.gamehelper.application.GameHelperApplication",
            new String[]{"isInterceptRemoteCall"},
            boolean.class, new Class<?>[0], false,
            returnFalse
        );

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader,
            "cn.nubia.gamehelper.MacroSwitch",
            new String[]{"isMacroEnable"},
            boolean.class, new Class<?>[0], false,
            returnTrue
        );

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader,
            "cn.nubia.gamehelper.manager.GameMotionHelperManager",
            new String[]{"isMacroEnable"},
            boolean.class, new Class<?>[0], false,
            returnTrue
        );
    }
}
