package com.khanhnguyen9872.nubiatoolkit.hooks;

import android.content.Context;
import android.os.Handler;

import java.util.List;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * Hook module for "Hide Energy Cube" feature - prevents Energy Cube overlay.
 * Supports both REDMAGIC OS 10 (createAndShowTips) and REDMAGIC OS 11 (k).
 */
public class HideEnergyCubeHook extends BaseHook {

    @Override
    public boolean shouldHook(LoadPackageParam lpparam) {
        return lpparam.packageName.equals("cn.nubia.gameassist");
    }

    @Override
    public void hook(LoadPackageParam lpparam) throws Throwable {
        try {
            Class<?> tipsClass = XposedHelpers.findClass(
                "cn.nubia.gameassist.tips.GameAssistLaunchTips",
                lpparam.classLoader
            );

            HookUtils.hookFirstMatchingMethod(
                tipsClass,
                new String[]{"createAndShowTips", "k"},
                tipsClass,
                new Class<?>[]{
                    Context.class,
                    Handler.class,
                    Handler.class,
                    String.class,
                    String.class,
                    List.class,
                    Runnable.class,
                    String.class
                },
                true,
                new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        Object[] settings = HookUtils.getSettings();
                        boolean globalEnabled = (Boolean) settings[0];
                        boolean hideEnergyCube = (Boolean) settings[5];

                        if (globalEnabled && hideEnergyCube) {
                            param.setResult(null);
                        }
                    }
                }
            );
        } catch (Throwable t) {
            XposedBridge.log("HideEnergyCubeHook: createAndShowTips hook failed: " + t.getMessage());
        }
    }
}
