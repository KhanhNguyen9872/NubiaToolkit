package com.khanhnguyen9872.nubiatoolkit.hooks;

import android.content.Context;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * Removes Play Mode / X-Gravity / Peripheral blacklists (keyboard/mouse, controller,
 * screen mirror) that block games like Delta Force Mobile and Minecraft.
 *
 * Verified on REDMAGIC OS 11 GameSpace.apk (v16.0) & GameAssist.apk (v16.5):
 * - cn.nubia.common.config.GameSpaceConfig: isInPlayModeBlackList / supportPlayByMouse / supportPlayByHandle / supportPlayByMirror
 * - PluginConfig ("operation_devices") in both GameSpace and GameAssist
 */
public class PlayModeUnlockHook extends BaseHook {

    private static final String PLUGIN_OPERATION_DEVICES = "operation_devices";

    @Override
    public boolean shouldHook(LoadPackageParam lpparam) {
        return lpparam.packageName.equals("cn.nubia.gamelauncher") ||
               lpparam.packageName.equals("cn.nubia.gameassist");
    }

    private boolean isPlayModeUnlockEnabled() {
        Object[] settings = HookUtils.getSettings();
        return settings.length > 14 && (Boolean) settings[0] && (Boolean) settings[14];
    }

    @Override
    public void hook(LoadPackageParam lpparam) throws Throwable {
        if (lpparam.packageName.equals("cn.nubia.gamelauncher")) {
            hookGameSpace(lpparam);
        } else if (lpparam.packageName.equals("cn.nubia.gameassist")) {
            hookGameAssist(lpparam);
        }
    }

    private void hookGameSpace(LoadPackageParam lpparam) {
        String cfgCls = "cn.nubia.common.config.GameSpaceConfig";

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader, cfgCls,
            new String[]{"isInPlayModeBlackList"},
            boolean.class, new Class<?>[]{String.class}, false,
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (isPlayModeUnlockEnabled()) {
                        param.setResult(false);
                    }
                }
            }
        );

        XC_MethodHook returnTrue = new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                if (isPlayModeUnlockEnabled()) {
                    param.setResult(true);
                }
            }
        };

        for (String m : new String[]{"supportPlayByMouse", "supportPlayByHandle", "supportPlayByMirror"}) {
            HookUtils.hookFirstMatchingMethod(
                lpparam.classLoader, cfgCls,
                new String[]{m}, boolean.class, new Class<?>[]{String.class}, false,
                returnTrue
            );
        }

        String pCls = "cn.nubia.gamelauncher.gamecontrolpanel.config.PluginConfig";
        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader, pCls,
            new String[]{"getBlackList"},
            String[].class, new Class<?>[]{Context.class, String.class}, false,
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (PLUGIN_OPERATION_DEVICES.equals(param.args[1]) && isPlayModeUnlockEnabled()) {
                        param.setResult(new String[0]);
                    }
                }
            }
        );

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader, pCls,
            new String[]{"isPluginEnable"},
            boolean.class, new Class<?>[]{Context.class, String.class, String.class, boolean.class}, false,
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (PLUGIN_OPERATION_DEVICES.equals(param.args[1]) && isPlayModeUnlockEnabled()) {
                        param.setResult(true);
                    }
                }
            }
        );
    }

    private void hookGameAssist(LoadPackageParam lpparam) {
        String pCls = "cn.nubia.gameassist.plugin.config.PluginConfig";

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader, pCls,
            new String[]{"getBlackList", "d"},
            String[].class, new Class<?>[]{Context.class, String.class}, false,
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (PLUGIN_OPERATION_DEVICES.equals(param.args[1]) && isPlayModeUnlockEnabled()) {
                        param.setResult(new String[0]);
                    }
                }
            }
        );

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader, pCls,
            new String[]{"isPluginSupport", "isPluginEnable", "l"},
            boolean.class, new Class<?>[]{Context.class, String.class, String.class}, true,
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (PLUGIN_OPERATION_DEVICES.equals(param.args[1]) && isPlayModeUnlockEnabled()) {
                        param.setResult(true);
                    }
                }
            }
        );
    }
}
