/*
 * Portions of this file are derived from:
 * https://github.com/KahramanEdit/GameStretchUnlock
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
import android.provider.Settings;

import java.util.Set;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * Removes Nubia/ZTE's split_screen_black_list in system_server so all apps and games
 * (Honor of Kings, PUBG, CODM, Wild Rift, Camera, etc.) can be opened in Split-Screen.
 *
 * Verified on NX769J services.jar (REDMAGIC OS 11, Android 16):
 * - com.android.server.wm.ActivityTaskManagerServiceZteHook.parseSplitScreenBlackList(String)
 * - com.android.server.wm.ActivityTaskManagerServiceZteHook.initSplitScreenBlackList()
 * - field mRealSplitScreenBlackListPackages (HashSet)
 */
public class SplitScreenUnlockHook extends BaseHook {

    @Override
    public boolean shouldHook(LoadPackageParam lpparam) {
        return lpparam.packageName.equals("android");
    }

    private boolean isSplitScreenUnlockEnabled() {
        return HookUtils.isFlagEnabled(HookUtils.getSettingsFastForSystem(), 20);
    }

    @Override
    public void hook(LoadPackageParam lpparam) throws Throwable {
        String cls = "com.android.server.wm.ActivityTaskManagerServiceZteHook";

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader, cls,
            new String[]{"parseSplitScreenBlackList"},
            void.class, new Class<?>[]{String.class}, false,
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (!isSplitScreenUnlockEnabled()) return;
                    clearBlackListSet(param.thisObject);
                    param.setResult(null);
                }
            }
        );

        HookUtils.hookFirstMatchingMethod(
            lpparam.classLoader, cls,
            new String[]{"initSplitScreenBlackList"},
            void.class, new Class<?>[0], false,
            new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    if (!isSplitScreenUnlockEnabled()) return;
                    clearBlackListSet(param.thisObject);
                    try {
                        Context ctx = (Context) XposedHelpers.getStaticObjectField(param.thisObject.getClass(), "mContext");
                        if (ctx != null) {
                            Settings.Global.putString(ctx.getContentResolver(), "split_screen_black_list", "");
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
        );
    }

    private void clearBlackListSet(Object instance) {
        if (instance == null) return;
        try {
            Object setObj = XposedHelpers.getObjectField(instance, "mRealSplitScreenBlackListPackages");
            if (setObj instanceof Set) {
                ((Set<?>) setObj).clear();
            }
        } catch (Throwable ignored) {
        }
    }
}
