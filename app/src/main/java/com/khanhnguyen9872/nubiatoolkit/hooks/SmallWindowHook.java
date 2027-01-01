package com.khanhnguyen9872.nubiatoolkit.hooks;

import android.content.Context;

import java.util.ArrayList;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * Hook module for "Small Window" feature - allows all apps to open in windowed mode.
 * Supports both REDMAGIC OS 10 and REDMAGIC OS 11 (R8-obfuscated GameAssist).
 */
public class SmallWindowHook extends BaseHook {

    @Override
    public boolean shouldHook(LoadPackageParam lpparam) {
        return lpparam.packageName.equals("cn.nubia.gameassist");
    }

    @Override
    public void hook(LoadPackageParam lpparam) throws Throwable {
        try {
            // 1. Bypass Task Support Check (unobfuscated in OS 10 & OS 11)
            XposedHelpers.findAndHookMethod(
                "com.zte.shared.wrapper.ActivityManagerWrapper",
                lpparam.classLoader,
                "checkTaskSupportWr",
                String.class,
                new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        if (isEnabled()) {
                            param.setResult(true);
                        }
                    }
                }
            );

            // 2. Bypass Hide List (Blacklist)
            // OS 10: TilesUtil.getHideAppList(Context) | OS 11 (v16.5): TilesUtil.k(Context) -> ArrayList
            HookUtils.hookFirstMatchingMethod(
                lpparam.classLoader,
                "cn.nubia.gameassist.utils.TilesUtil",
                new String[]{"getHideAppList", "k"},
                ArrayList.class,
                new Class<?>[]{Context.class},
                false,
                new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        if (isEnabled()) {
                            param.setResult(new ArrayList<String>());
                        }
                    }
                }
            );

            // 3. Bypass "small window already open" guard (hasWindowReply == "1")
            // SmallWindowTile checks !Utils.isSmallWindowOpen(mContext) to enable the tile.
            // OS 10: Utils.isSmallWindowOpen(Context) | OS 11 (v16.5): Utils.P(Context) -> boolean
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
                        if (isEnabled()) {
                            param.setResult(false);
                        }
                    }
                }
            );

            // 4. Force Small Window Tile to be active & visible
            // OS 10: SmallWindowTile.handleUpdateState(QSTile$State, Object), fields value/visible
            // OS 11 (v16.5): SmallWindowTile.c0(QSTile$State, Object), fields i (value) / a (visible)
            Class<?> stateClass = XposedHelpers.findClass(
                "cn.nubia.gameassist.common.QSTile$State",
                lpparam.classLoader
            );
            HookUtils.hookFirstMatchingMethod(
                lpparam.classLoader,
                "cn.nubia.gameassist.dessert.tiles.SmallWindowTile",
                new String[]{"handleUpdateState", "c0"},
                void.class,
                new Class<?>[]{stateClass, Object.class},
                true,
                new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        if (isEnabled()) {
                            Object state = param.args[0];
                            if (state != null) {
                                HookUtils.setBooleanFieldFirst(state, new String[]{"value", "i"}, true);
                                HookUtils.setBooleanFieldFirst(state, new String[]{"visible", "a"}, true);
                            }
                        }
                    }
                }
            );

        } catch (Throwable t) {
            XposedBridge.log("SmallWindowHook: Hook failed: " + t.getMessage());
        }
    }

    private boolean isEnabled() {
        Object[] settings = HookUtils.getSettings();
        if (settings.length <= 8) return false;
        boolean globalEnabled = (Boolean) settings[0];
        boolean smallWindowEnabled = (Boolean) settings[8];
        return globalEnabled && smallWindowEnabled;
    }
}
