package com.khanhnguyen9872.nubiatoolkit.hooks;

import android.app.AndroidAppHelper;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * Unlocks ZTE Dual Apps (com.zte.cn.doubleapp) to allow cloning any launchable installed
 * app with no app count limit or blacklist restrictions.
 *
 * Verified directly on NX769J DoubleLay_Abroad.apk (REDMAGIC OS 11).
 */
public class DoubleAppUnlockHook extends BaseHook {

    @Override
    public boolean shouldHook(LoadPackageParam lpparam) {
        return lpparam.packageName.equals("com.zte.cn.doubleapp");
    }

    private boolean isEnabled() {
        return HookUtils.isFlagEnabled(HookUtils.getSettings(), 42);
    }

    @Override
    public void hook(LoadPackageParam lpparam) throws Throwable {
        ClassLoader cl = lpparam.classLoader;

        // 1. Disable clone count limit (Utils.showLimitedApps -> false)
        try {
            Class<?> utilsCls = XposedHelpers.findClassIfExists("com.zte.cn.doubleapp.common.Utils", cl);
            if (utilsCls != null) {
                XposedBridge.hookAllMethods(utilsCls, "showLimitedApps", new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        if (isEnabled()) param.setResult(false);
                    }
                });
            }
        } catch (Throwable t) {
            XposedBridge.log("NubiaToolkit: DoubleAppUnlockHook Utils failed: " + t.getMessage());
        }

        // 2. Empty all app blacklists
        XC_MethodHook emptyList = new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                if (isEnabled()) param.setResult(new ArrayList<String>());
            }
        };
        try {
            Class<?> adapterCls = XposedHelpers.findClassIfExists("com.zte.cn.doubleapp.common.DoubleLayAdapterUtils", cl);
            if (adapterCls != null) {
                XposedBridge.hookAllMethods(adapterCls, "getSupportAppBlackList", emptyList);
                XposedBridge.hookAllMethods(adapterCls, "getSystemAppsBlackList", emptyList);
            }
        } catch (Throwable ignored) {}

        // 3. Expand supported apps list to include all launchable installed apps
        try {
            Class<?> updCls = XposedHelpers.findClassIfExists("com.zte.cn.doubleapp.common.UpdateUtils", cl);
            if (updCls != null) {
                XposedBridge.hookAllMethods(updCls, "getSupportAppBlackList", emptyList);
                XposedBridge.hookAllMethods(updCls, "getUnSupportSystemApps", emptyList);

                XC_MethodHook expandApps = new XC_MethodHook() {
                    @Override
                    @SuppressWarnings("unchecked")
                    protected void afterHookedMethod(MethodHookParam param) {
                        if (!isEnabled()) return;
                        Context ctx = AndroidAppHelper.currentApplication();
                        if (ctx == null) return;
                        Set<String> merged = new LinkedHashSet<>();
                        Object orig = param.getResult();
                        if (orig instanceof List) {
                            for (Object o : (List<?>) orig) {
                                if (o instanceof String) merged.add((String) o);
                            }
                        }
                        try {
                            PackageManager pm = ctx.getPackageManager();
                            Intent main = new Intent(Intent.ACTION_MAIN, null);
                            main.addCategory(Intent.CATEGORY_LAUNCHER);
                            List<ResolveInfo> infos = pm.queryIntentActivities(main, 0);
                            if (infos != null) {
                                for (ResolveInfo ri : infos) {
                                    if (ri.activityInfo != null && ri.activityInfo.packageName != null) {
                                        String pkg = ri.activityInfo.packageName;
                                        if (!pkg.equals("com.zte.cn.doubleapp") && !pkg.equals("com.khanhnguyen9872.nubiatoolkit")) {
                                            merged.add(pkg);
                                        }
                                    }
                                }
                            }
                        } catch (Throwable ignored) {}
                        param.setResult(new ArrayList<>(merged));
                    }
                };
                for (String m : new String[]{"getSupportApps", "getSupportAppsUsingBlackList", "getSupportAppsLocal"}) {
                    try { XposedBridge.hookAllMethods(updCls, m, expandApps); } catch (Throwable ignored) {}
                }
            }
        } catch (Throwable t) {
            XposedBridge.log("NubiaToolkit: DoubleAppUnlockHook UpdateUtils failed: " + t.getMessage());
        }
    }
}
