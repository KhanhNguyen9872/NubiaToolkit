package com.khanhnguyen9872.nubiatoolkit.hooks;

import android.content.Context;
import android.text.TextUtils;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * Unlocks all GameAssist / GameSpace plugins (Hunting Mode, 4D Vibrate, AI Detect/Tip,
 * Game Prediction, Range Line, Timer, AI Trigger, Aim Helper, etc.) by bypassing
 * PluginConfig whitelists/blacklists/region gates and Aim Helper / AI Trigger app gates.
 *
 * Verified on REDMAGIC OS 11 GameAssist.apk (v16.5 R8) & GameSpace.apk (v16.0 unobfuscated).
 */
public class AllPluginsHook extends BaseHook {

    @Override
    public boolean shouldHook(LoadPackageParam lpparam) {
        return lpparam.packageName.equals("cn.nubia.gameassist") ||
               lpparam.packageName.equals("cn.nubia.gamelauncher");
    }

    private boolean isAllPluginsEnabled() {
        Object[] settings = HookUtils.getSettings();
        return settings.length > 11 && (Boolean) settings[0] && (Boolean) settings[11];
    }

    private boolean isSuperResPlugin(String pluginName) {
        return "super_resolution".equals(pluginName) || "super_resolution_old".equals(pluginName);
    }

    @Override
    public void hook(LoadPackageParam lpparam) throws Throwable {
        if (lpparam.packageName.equals("cn.nubia.gameassist")) {
            hookGameAssist(lpparam);
        } else if (lpparam.packageName.equals("cn.nubia.gamelauncher")) {
            hookGameSpace(lpparam);
        }
    }

    private void hookGameAssist(LoadPackageParam lpparam) {
        String cfgCls = "cn.nubia.gameassist.plugin.config.PluginConfig";

        XC_MethodHook clearArray = new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                String pluginName = (String) param.args[1];
                if (!isSuperResPlugin(pluginName) && isAllPluginsEnabled()) {
                    param.setResult(new String[0]);
                }
            }
        };

        // getBlackList / d(Context, String) -> String[] (no sig fallback: shares sig with getWhiteList/i)
        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader, cfgCls,
            new String[]{"getBlackList", "d"},
            String[].class, new Class<?>[]{Context.class, String.class}, false,
            clearArray
        );

        // getWhiteList / i(Context, String) -> String[]
        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader, cfgCls,
            new String[]{"getWhiteList", "i"},
            String[].class, new Class<?>[]{Context.class, String.class}, false,
            clearArray
        );

        // isPluginEnable / k(Context, String) -> boolean
        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader, cfgCls,
            new String[]{"isPluginEnable", "k"},
            boolean.class, new Class<?>[]{Context.class, String.class}, true,
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    String pluginName = (String) param.args[1];
                    if (!isSuperResPlugin(pluginName) && isAllPluginsEnabled()) {
                        param.setResult(true);
                    }
                }
            }
        );

        // isPluginSupport / l(Context, String, String) -> boolean
        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader, cfgCls,
            new String[]{"isPluginSupport", "isPluginEnable", "l"},
            boolean.class, new Class<?>[]{Context.class, String.class, String.class}, true,
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    String pluginName = (String) param.args[1];
                    if (!isSuperResPlugin(pluginName) && isAllPluginsEnabled()) {
                        param.setResult(true);
                    }
                }
            }
        );

        // AITriggerTile: OS 10 isAppEnable() / OS 11 v16.5 f0() -> boolean
        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader,
            "cn.nubia.gameassist.plugin.tiles.AITriggerTile",
            new String[]{"isAppEnable", "f0"},
            boolean.class, new Class<?>[0], false,
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (isAllPluginsEnabled()) {
                        param.setResult(true);
                    }
                }
            }
        );
    }

    private void hookGameSpace(LoadPackageParam lpparam) {
        String cfgCls = "cn.nubia.gamelauncher.gamecontrolpanel.config.PluginConfig";

        XC_MethodHook clearArray = new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                String pluginName = (String) param.args[1];
                if (!isSuperResPlugin(pluginName) && isAllPluginsEnabled()) {
                    param.setResult(new String[0]);
                }
            }
        };

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader, cfgCls,
            new String[]{"getBlackList"},
            String[].class, new Class<?>[]{Context.class, String.class}, false,
            clearArray
        );

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader, cfgCls,
            new String[]{"getWhiteList"},
            String[].class, new Class<?>[]{Context.class, String.class}, false,
            clearArray
        );

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader, cfgCls,
            new String[]{"isPluginEnable"},
            boolean.class, new Class<?>[]{Context.class, String.class, String.class, boolean.class}, false,
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    String pluginName = (String) param.args[1];
                    if (!isSuperResPlugin(pluginName) && isAllPluginsEnabled()) {
                        param.setResult(true);
                    }
                }
            }
        );

        // Aim Helper whitelist bypass
        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader,
            "cn.nubia.gamelauncher.aimhelper.GameWhiteList",
            new String[]{"isSupportGame"},
            boolean.class, new Class<?>[]{String.class}, false,
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (isAllPluginsEnabled()) {
                        String pkg = (String) param.args[0];
                        if (!TextUtils.isEmpty(pkg)) {
                            param.setResult(true);
                        }
                    }
                }
            }
        );
    }
}
