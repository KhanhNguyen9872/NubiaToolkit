package com.khanhnguyen9872.nubiatoolkit.hooks;

import android.content.Context;
import android.os.Bundle;

import java.util.List;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * Hook module for "No Kill" feature - prevents automatic app cleanup.
 * Supports both REDMAGIC OS 10 and REDMAGIC OS 11 (R8-obfuscated GameAssist).
 */
public class NoKillHook extends BaseHook {

    @Override
    public boolean shouldHook(LoadPackageParam lpparam) {
        return lpparam.packageName.equals("cn.nubia.gameassist");
    }

    @Override
    public void hook(LoadPackageParam lpparam) throws Throwable {
        hookCleanAnimationController(lpparam);
        hookMindSyncManager(lpparam);
        hookOneMoreThingManager(lpparam);
    }

    /**
     * Hook CleanAnimationController cleanup entry points.
     * OS 10: startClean()
     * OS 11 (v16.5): h() posts cleanup runnable -> f() builds slide view -> g(Context, List) calls MindSyncManager
     */
    private void hookCleanAnimationController(LoadPackageParam lpparam) {
        try {
            Class<?> clazz = XposedHelpers.findClass(
                "cn.nubia.gameassist.dessert.policy.clean.CleanAnimationController",
                lpparam.classLoader
            );

            XC_MethodHook blockWithToast = new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    Object[] settings = HookUtils.getSettings();
                    boolean globalEnabled = (Boolean) settings[0];
                    boolean featureEnabled = (Boolean) settings[1];
                    boolean showToastEnabled = (Boolean) settings[2];
                    String lang = (String) settings[3];

                    if (!globalEnabled) return;

                    if (featureEnabled) {
                        if (showToastEnabled) {
                            HookUtils.showToast(HookUtils.getLocalizedNoKillToast(lang));
                        }
                        param.setResult(null);
                    }
                }
            };

            XC_MethodHook blockSilent = new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    Object[] settings = HookUtils.getSettings();
                    if ((Boolean) settings[0] && (Boolean) settings[1]) {
                        param.setResult(null);
                    }
                }
            };

            // Try OS 10 unobfuscated name first; otherwise hook OS 11 obfuscated entry + inner cleanup
            boolean hookedOs10 = HookUtils.hookFirstMatchingMethod(
                clazz, new String[]{"startClean"}, void.class, new Class<?>[0], false, blockWithToast
            );
            if (!hookedOs10) {
                HookUtils.hookFirstMatchingMethod(
                    clazz, new String[]{"h"}, void.class, new Class<?>[0], false, blockWithToast
                );
                HookUtils.hookFirstMatchingMethod(
                    clazz, new String[]{"f"}, void.class, new Class<?>[0], false, blockSilent
                );
                HookUtils.hookFirstMatchingMethod(
                    clazz, new String[]{"g"}, void.class, new Class<?>[]{Context.class, List.class}, true, blockSilent
                );
            }
        } catch (Throwable t) {
            XposedBridge.log("NoKillHook: CleanAnimationController hook failed: " + t.getMessage());
        }
    }

    /**
     * Hook MindSyncManager.startBgAppCleanupFromGameMode() - secondary protection (framework class)
     */
    private void hookMindSyncManager(LoadPackageParam lpparam) {
        try {
            XposedHelpers.findAndHookMethod(
                "com.zte.performance.mindsync.MindSyncManager",
                lpparam.classLoader,
                "startBgAppCleanupFromGameMode",
                List.class,
                new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        Object[] settings = HookUtils.getSettings();
                        if (!(Boolean) settings[0]) return;

                        if ((Boolean) settings[1]) {
                            param.setResult(null);
                        }
                    }
                });
        } catch (Throwable t) {
            XposedBridge.log("NoKillHook: MindSyncManager hook failed/class not found (optional hook)");
        }
    }

    /**
     * Hook OneMoreThingManager to intercept "kill" command.
     * OS 10: linkOMTProvider(String, Bundle)
     * OS 11 (v16.5): j(String, Bundle) -> Bundle (sync) and k(String, Bundle) -> void (async)
     */
    private void hookOneMoreThingManager(LoadPackageParam lpparam) {
        try {
            Class<?> clazz = XposedHelpers.findClass(
                "cn.nubia.gameassist.onemorething.OneMoreThingManager",
                lpparam.classLoader
            );

            XC_MethodHook interceptKill = new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    String method = (String) param.args[0];
                    if ("kill".equals(method)) {
                        Object[] settings = HookUtils.getSettings();
                        if ((Boolean) settings[0] && (Boolean) settings[1]) {
                            XposedBridge.log("NoKillHook: Intercepted OneMoreThingManager.kill");
                            param.setResult(null);
                        }
                    }
                }
            };

            // Sync provider call: linkOMTProvider / j(String, Bundle) -> Bundle
            boolean hookedOs10 = HookUtils.hookFirstMatchingMethod(
                clazz, new String[]{"linkOMTProvider"}, null, new Class<?>[]{String.class, Bundle.class}, false, interceptKill
            );
            if (!hookedOs10) {
                HookUtils.hookFirstMatchingMethod(
                    clazz, new String[]{"j"}, Bundle.class, new Class<?>[]{String.class, Bundle.class}, true, interceptKill
                );
                HookUtils.hookFirstMatchingMethod(
                    clazz, new String[]{"k"}, void.class, new Class<?>[]{String.class, Bundle.class}, false, interceptKill
                );
            }
        } catch (Throwable t) {
            // Optional hook
        }
    }
}
