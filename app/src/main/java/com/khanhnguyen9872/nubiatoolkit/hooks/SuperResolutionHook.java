package com.khanhnguyen9872.nubiatoolkit.hooks;

import android.content.Context;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * Hook module for "Super Resolution" feature - enables Super Resolution on unsupported devices/apps.
 * Supports both REDMAGIC OS 10 and REDMAGIC OS 11 (R8-obfuscated GameAssist + unobfuscated GameSpace).
 */
public class SuperResolutionHook extends BaseHook {

    @Override
    public boolean shouldHook(LoadPackageParam lpparam) {
        return lpparam.packageName.equals("cn.nubia.gameassist") ||
               lpparam.packageName.equals("cn.nubia.gamelauncher");
    }

    @Override
    public void hook(LoadPackageParam lpparam) throws Throwable {
        if (lpparam.packageName.equals("cn.nubia.gameassist")) {
            hookPluginUtils(lpparam);
            hookSuperResolutionTypeDataManager(lpparam);
            hookZteFeature(lpparam);
            hookPluginConfig(lpparam);
            hookUtils(lpparam);
        } else if (lpparam.packageName.equals("cn.nubia.gamelauncher")) {
            hookSuperResolutionHelper(lpparam);
        }
    }

    private boolean isSuperResEnabled() {
        Object[] settings = HookUtils.getSettings();
        return (Boolean) settings[0] && (Boolean) settings[6];
    }

    /**
     * Hook PluginUtils methods to enable Super Resolution support.
     * OS 10: getGfrcCapByPkg / isSupportResolutionOld / isSupportResolutionSettingsInXml / supportResolution
     * OS 11 (v16.5): e(String)->I / h()->Z / i()->Z / p(String)->Z
     */
    private void hookPluginUtils(LoadPackageParam lpparam) {
        String cls = "cn.nubia.gameassist.plugin.PluginUtils";

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader, cls,
            new String[]{"getGfrcCapByPkg", "e"},
            int.class, new Class<?>[]{String.class}, true,
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (isSuperResEnabled()) {
                        param.setResult(1);
                    }
                }
            }
        );

        XC_MethodHook returnTrue = new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                if (isSuperResEnabled()) {
                    param.setResult(true);
                }
            }
        };

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader, cls,
            new String[]{"isSupportResolutionOld", "h"},
            boolean.class, new Class<?>[0], false,
            returnTrue
        );

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader, cls,
            new String[]{"isSupportResolutionSettingsInXml", "i"},
            boolean.class, new Class<?>[0], false,
            returnTrue
        );

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader, cls,
            new String[]{"supportResolution", "p"},
            boolean.class, new Class<?>[]{String.class}, true,
            returnTrue
        );
    }

    /**
     * Hook SuperResolutionTypeDataManager.getItem() / d(String, String) -> String
     */
    private void hookSuperResolutionTypeDataManager(LoadPackageParam lpparam) {
        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader,
            "cn.nubia.plugin.superresolution.SuperResolutionTypeDataManager",
            new String[]{"getItem", "d"},
            String.class,
            new Class<?>[]{String.class, String.class},
            true,
            new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    if (isSuperResEnabled()) {
                        String type = (String) param.args[1];
                        String result = (String) param.getResult();

                        if ("imageQuality".equals(type) && ("origin".equals(result) || result == null)) {
                            param.setResult("1");
                        } else if ("frameRate".equals(type) && ("frameRate_origin".equals(result) || result == null)) {
                            param.setResult("1");
                        }
                    }
                }
            }
        );
    }

    /**
     * Hook ZteFeature super resolution flags (unobfuscated in OS 10 & OS 11)
     */
    private void hookZteFeature(LoadPackageParam lpparam) {
        String cls = "com.zte.gameassist.config.ZteFeature";
        XC_MethodHook returnTrue = new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                if (isSuperResEnabled()) {
                    param.setResult(true);
                }
            }
        };

        HookUtils.hookFirstMatchingMethod(lpparam.classLoader, cls, new String[]{"isSupportSuperResolution"}, boolean.class, new Class<?>[0], false, returnTrue);
        HookUtils.hookFirstMatchingMethod(lpparam.classLoader, cls, new String[]{"isSupportSuperResolutionOld"}, boolean.class, new Class<?>[0], false, returnTrue);
        HookUtils.hookFirstMatchingMethod(lpparam.classLoader, cls, new String[]{"isSupportSuperResolutionSettings"}, boolean.class, new Class<?>[0], false, returnTrue);
    }

    /**
     * Hook PluginConfig plugin enable checks for "super_resolution" / "super_resolution_old".
     * OS 10: isPluginEnable(Context, String)
     * OS 11 (v16.5): k(Context, String) -> boolean and l(Context, String, String) -> boolean
     */
    private void hookPluginConfig(LoadPackageParam lpparam) {
        String cls = "cn.nubia.gameassist.plugin.config.PluginConfig";
        XC_MethodHook forceSuperResEnable = new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                String pluginName = (String) param.args[1];
                if ("super_resolution".equals(pluginName) || "super_resolution_old".equals(pluginName)) {
                    if (isSuperResEnabled()) {
                        param.setResult(true);
                    }
                }
            }
        };

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader, cls,
            new String[]{"isPluginEnable", "k"},
            boolean.class, new Class<?>[]{Context.class, String.class}, true,
            forceSuperResEnable
        );

        // OS 11 combined plugin enable + package whitelist/blacklist check
        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader, cls,
            new String[]{"l"},
            boolean.class, new Class<?>[]{Context.class, String.class, String.class}, false,
            forceSuperResEnable
        );
    }

    /**
     * Hook GameSpace SuperResolution helpers (unobfuscated in OS 10 & OS 11)
     */
    private void hookSuperResolutionHelper(LoadPackageParam lpparam) {
        try {
            XposedHelpers.findAndHookMethod(
                "cn.nubia.gamelauncher.gamecontrolpanel.superresolution.SuperResolutionHelper",
                lpparam.classLoader,
                "supportSuperResolutionByPkgName",
                String.class,
                new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        if (isSuperResEnabled()) {
                            param.setResult(true);
                        }
                    }
                });

            XposedHelpers.findAndHookMethod(
                "cn.nubia.gamelauncher.gamecontrolpanel.utils.ControlPanelFeatureHelper",
                lpparam.classLoader,
                "getZteFeatureMagicSuperResolution",
                new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        if (isSuperResEnabled()) {
                            param.setResult(true);
                        }
                    }
                });
        } catch (Throwable t) {
            XposedBridge.log("SuperResolutionHook: GameLauncher hooks failed: " + t.getMessage());
        }
    }

    /**
     * Hook Utils.isSmallWindowOpen(Context) / Utils.P(Context) -> false
     * Prevents the "Please close float window first" toast.
     */
    private void hookUtils(LoadPackageParam lpparam) {
        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader,
            "cn.nubia.gameassist.utils.Utils",
            new String[]{"isSmallWindowOpen", "P"},
            boolean.class,
            new Class<?>[]{Context.class},
            false,
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (isSuperResEnabled()) {
                        param.setResult(false);
                    }
                }
            }
        );
    }
}
