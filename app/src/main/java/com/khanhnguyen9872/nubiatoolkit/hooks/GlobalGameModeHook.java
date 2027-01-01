package com.khanhnguyen9872.nubiatoolkit.hooks;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * Hook module for "Global Game Mode" feature - treats all apps as game apps.
 * Supports both REDMAGIC OS 10 (unobfuscated) and REDMAGIC OS 11 (R8-obfuscated GameAssist).
 */
public class GlobalGameModeHook extends BaseHook {

    @Override
    public boolean shouldHook(LoadPackageParam lpparam) {
        return lpparam.packageName.equals("cn.nubia.gameassist");
    }

    @Override
    public void hook(LoadPackageParam lpparam) throws Throwable {
        XC_MethodHook callback = new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                Object[] settings = HookUtils.getSettings();
                boolean globalEnabled = (Boolean) settings[0];
                boolean globalModeEnabled = (Boolean) settings[4];

                if (globalEnabled && globalModeEnabled) {
                    param.setResult(true);
                }
            }
        };

        // OS 10: isGameSpaceListApp(String) -> boolean | OS 11 (v16.5): h(String) -> boolean
        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader,
            "com.zte.gameassist.common.GameCheck",
            new String[]{"isGameSpaceListApp", "h"},
            boolean.class,
            new Class<?>[]{String.class},
            true,
            callback
        );

        // OS 10: isGameSpaceListApp(String, int) -> boolean | OS 11 (v16.5): i(String, int) -> boolean
        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader,
            "com.zte.gameassist.common.GameCheck",
            new String[]{"isGameSpaceListApp", "i"},
            boolean.class,
            new Class<?>[]{String.class, int.class},
            true,
            callback
        );
    }
}
