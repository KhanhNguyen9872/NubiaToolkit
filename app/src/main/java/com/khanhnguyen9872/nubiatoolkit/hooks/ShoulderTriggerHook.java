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

import android.content.ContentResolver;
import android.content.Context;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * Hook module for "Unlock Shoulder Triggers" feature.
 * Removes per-game fairness restrictions that disable Shoulder Triggers,
 * mask out trigger modes (rapid fire, macro/keylink, press/release, etc.),
 * gray out radio buttons in TgkMapView, or blacklist keylink / touch_* plugins
 * for competitive games (HoK, PUBG, DFM, CF, etc.).
 *
 * Verified on REDMAGIC OS 11 live APKs:
 * - GameSpace.apk (cn.nubia.gamelauncher v16.0.000.000.2607091406, unobfuscated):
 *   - cn.nubia.tgk.TgkHelper: disableTgkFunction, getTgkDisableOpt, getTgkLinkState, getTgkLinkCaseState
 *   - cn.nubia.tgk.TgkMapView: initTgkMenuPopView (mTgkDisableFlag[] = true for enabled!),
 *     getGameKeyLinkMotionState (mSupportedGameKeyLink = true), showGameKeyLinkMotion
 *   - cn.nubia.tgk.widget.TgkCustomRadioButton: setEnabled(boolean)
 *   - cn.nubia.gamelauncher.gamecontrolpanel.config.PluginConfig: getBlackList, isPluginEnable
 * - GameAssist.apk (cn.nubia.gameassist v16.5.000.2607091930, R8-obfuscated; OS 10 unobfuscated):
 *   - cn.nubia.gameassist.plugin.config.PluginConfig: getBlackList/d, isPluginSupport/l
 */
public class ShoulderTriggerHook extends BaseHook {

    private static final String PERMISSION_CONTROLLER_PKG = "com.android.permissioncontroller";

    @Override
    public boolean shouldHook(LoadPackageParam lpparam) {
        return lpparam.packageName.equals("cn.nubia.gamelauncher") ||
               lpparam.packageName.equals("cn.nubia.gameassist");
    }

    private boolean isShoulderTriggerUnlockEnabled() {
        Object[] settings = HookUtils.getSettings();
        return settings.length > 10 && (Boolean) settings[0] && (Boolean) settings[10];
    }

    private boolean isTriggerPlugin(String pluginName) {
        return "keylink".equals(pluginName) ||
               (pluginName != null && pluginName.startsWith("touch_"));
    }

    @Override
    public void hook(LoadPackageParam lpparam) throws Throwable {
        if (lpparam.packageName.equals("cn.nubia.gamelauncher")) {
            hookGameSpaceTgk(lpparam);
            hookGameSpaceTgkUi(lpparam);
            hookGameSpacePluginConfig(lpparam);
        } else if (lpparam.packageName.equals("cn.nubia.gameassist")) {
            hookGameAssistPluginConfig(lpparam);
        }
    }

    private void hookGameSpaceTgk(LoadPackageParam lpparam) {
        String tgkCls = "cn.nubia.tgk.TgkHelper";

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader,
            tgkCls,
            new String[]{"disableTgkFunction"},
            boolean.class,
            new Class<?>[]{String.class},
            false,
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (isShoulderTriggerUnlockEnabled()) {
                        String pkgName = (String) param.args[0];
                        if (!PERMISSION_CONTROLLER_PKG.equals(pkgName)) {
                            param.setResult(false);
                        }
                    }
                }
            }
        );

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader,
            tgkCls,
            new String[]{"getTgkDisableOpt"},
            int.class,
            new Class<?>[]{ContentResolver.class, String.class},
            false,
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (isShoulderTriggerUnlockEnabled()) {
                        param.setResult(0);
                    }
                }
            }
        );

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader,
            tgkCls,
            new String[]{"getTgkLinkState"},
            boolean.class,
            new Class<?>[]{int.class},
            false,
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (isShoulderTriggerUnlockEnabled()) {
                        param.setResult(true);
                    }
                }
            }
        );

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader,
            tgkCls,
            new String[]{"getTgkLinkCaseState"},
            boolean.class,
            new Class<?>[]{Context.class, String.class, long.class, int.class, int.class},
            false,
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (isShoulderTriggerUnlockEnabled()) {
                        param.setResult(true);
                    }
                }
            }
        );
    }

    private void hookGameSpaceTgkUi(LoadPackageParam lpparam) {
        String mapViewCls = "cn.nubia.tgk.TgkMapView";

        // mTgkDisableFlag[i] == true means enabled in TgkMapView (passed to tgkCustomRadioButton.setEnabled)
        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader,
            mapViewCls,
            new String[]{"initTgkMenuPopView"},
            void.class,
            new Class<?>[0],
            false,
            new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    if (!isShoulderTriggerUnlockEnabled() || param.thisObject == null) return;
                    try {
                        boolean[] flags = (boolean[]) XposedHelpers.getObjectField(param.thisObject, "mTgkDisableFlag");
                        if (flags != null) {
                            for (int i = 0; i < flags.length; i++) {
                                flags[i] = true;
                            }
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
        );

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader,
            mapViewCls,
            new String[]{"getGameKeyLinkMotionState"},
            void.class,
            new Class<?>[0],
            false,
            new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    if (!isShoulderTriggerUnlockEnabled() || param.thisObject == null) return;
                    try {
                        XposedHelpers.setBooleanField(param.thisObject, "mSupportedGameKeyLink", true);
                    } catch (Throwable ignored) {
                    }
                }
            }
        );

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader,
            mapViewCls,
            new String[]{"showGameKeyLinkMotion"},
            void.class,
            new Class<?>[]{Context.class, int.class, boolean.class, int.class, int.class},
            false,
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (isShoulderTriggerUnlockEnabled()) {
                        param.args[2] = Boolean.TRUE;
                    }
                }
            }
        );

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader,
            "cn.nubia.tgk.widget.TgkCustomRadioButton",
            new String[]{"setEnabled"},
            void.class,
            new Class<?>[]{boolean.class},
            false,
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (isShoulderTriggerUnlockEnabled()) {
                        param.args[0] = Boolean.TRUE;
                    }
                }
            }
        );
    }

    private void hookGameSpacePluginConfig(LoadPackageParam lpparam) {
        String cfgCls = "cn.nubia.gamelauncher.gamecontrolpanel.config.PluginConfig";

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader,
            cfgCls,
            new String[]{"getBlackList"},
            String[].class,
            new Class<?>[]{Context.class, String.class},
            false,
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    String pluginName = (String) param.args[1];
                    if (isTriggerPlugin(pluginName) && isShoulderTriggerUnlockEnabled()) {
                        param.setResult(new String[0]);
                    }
                }
            }
        );

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader,
            cfgCls,
            new String[]{"isPluginEnable"},
            boolean.class,
            new Class<?>[]{Context.class, String.class, String.class, boolean.class},
            false,
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    String pluginName = (String) param.args[1];
                    if (isTriggerPlugin(pluginName) && isShoulderTriggerUnlockEnabled()) {
                        param.setResult(true);
                    }
                }
            }
        );
    }

    private void hookGameAssistPluginConfig(LoadPackageParam lpparam) {
        String cfgCls = "cn.nubia.gameassist.plugin.config.PluginConfig";

        // Do not enable unique-signature fallback here: getWhiteList/i shares (Context, String) -> String[]
        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader,
            cfgCls,
            new String[]{"getBlackList", "d"},
            String[].class,
            new Class<?>[]{Context.class, String.class},
            false,
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    String pluginName = (String) param.args[1];
                    if (isTriggerPlugin(pluginName) && isShoulderTriggerUnlockEnabled()) {
                        param.setResult(new String[0]);
                    }
                }
            }
        );

        // Unique (Context, String, String) -> boolean signature in PluginConfig
        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader,
            cfgCls,
            new String[]{"isPluginSupport", "isPluginEnable", "l"},
            boolean.class,
            new Class<?>[]{Context.class, String.class, String.class},
            true,
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    String pluginName = (String) param.args[1];
                    if (isTriggerPlugin(pluginName) && isShoulderTriggerUnlockEnabled()) {
                        param.setResult(true);
                    }
                }
            }
        );
    }
}
