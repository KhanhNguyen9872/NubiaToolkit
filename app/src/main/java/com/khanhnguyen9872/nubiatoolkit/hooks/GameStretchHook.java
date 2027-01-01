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

import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.view.SurfaceControl;

import java.util.Map;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * Stretches RedMagic "Free Screen" (GameRatio) letterboxed games to fill the entire display
 * without black bars, and suppresses GameRatioIndicatorWindow overlay arrows.
 *
 * Adapted for both OS 10 and REDMAGIC OS 11 (R8-obfuscated GameRatioIndicatorWindow.T)
 * with deadlock-safe cached system_server settings reading.
 *
 * Verified on NX769J services.jar + GameAssist.apk (v16.5):
 * - com.android.server.wm.Letterbox.applySurfaceChanges
 * - com.android.server.wm.WindowStateAnimator.prepareSurfaceLocked(SurfaceControl.Transaction)
 * - com.android.server.wm.WindowManagerService.systemReady
 * - cn.nubia.plugin.gameratio.GameRatioIndicatorWindow: show / T(String, String)
 */
public class GameStretchHook extends BaseHook {

    private static final long CACHE_MS = 2000L;
    private static final long POLL_MS = 1000L;
    private static final int MIN_FRAME = 200;
    private static final float STRETCH_THRESHOLD = 1.1f;
    private static final String NUBIA_LIST_KEY = "nubia_gameratio_enable_pkgs";
    private static final String OVERRIDE_KEY = "gamestretch_packages";
    private static final float[][] VALID_ASPECTS = {
        {1.3333334f, 0.08f}, {1.7777778f, 0.1f}, {2.3333333f, 0.1f},
        {3.5555556f, 0.15f}, {2.2222223f, 0.1f}, {0.75f, 0.08f},
        {0.5625f, 0.1f}, {0.42857143f, 0.1f}, {0.45f, 0.1f}
    };

    private static volatile ClassLoader sSysClassLoader = null;
    private static volatile String sCachedList = null;
    private static volatile long sCacheTime = 0L;

    @Override
    public boolean shouldHook(LoadPackageParam lpparam) {
        return lpparam.packageName.equals("android") ||
               lpparam.packageName.equals("cn.nubia.gameassist");
    }

    private boolean isStretchEnabled(boolean isSystem) {
        Object[] settings = isSystem ? HookUtils.getSettingsFastForSystem() : HookUtils.getSettings();
        return HookUtils.isFlagEnabled(settings, 19);
    }

    @Override
    public void hook(LoadPackageParam lpparam) throws Throwable {
        if (lpparam.packageName.equals("android")) {
            sSysClassLoader = lpparam.classLoader;
            hookSystemServer(lpparam);
        } else if (lpparam.packageName.equals("cn.nubia.gameassist")) {
            hookGameAssistIndicator(lpparam);
        }
    }

    private void hookSystemServer(LoadPackageParam lp) {
        try {
            Class<?> lb = XposedHelpers.findClass("com.android.server.wm.Letterbox", lp.classLoader);
            XposedBridge.hookAllMethods(lb, "applySurfaceChanges", new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (isStretchEnabled(true)) {
                        param.setResult(null);
                    }
                }
            });
        } catch (Throwable t) {
            XposedBridge.log("NubiaToolkit: GameStretch Letterbox hook failed: " + t.getMessage());
        }

        try {
            Class<?> wsa = XposedHelpers.findClass("com.android.server.wm.WindowStateAnimator", lp.classLoader);
            XposedHelpers.findAndHookMethod(wsa, "prepareSurfaceLocked", SurfaceControl.Transaction.class, new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    if (!isStretchEnabled(true)) return;
                    try {
                        Object win = XposedHelpers.getObjectField(param.thisObject, "mWin");
                        SurfaceControl.Transaction tx = (SurfaceControl.Transaction) param.args[0];
                        applyToWindow(win, tx);
                    } catch (Throwable ignored) {
                    }
                }
            });
        } catch (Throwable t) {
            XposedBridge.log("NubiaToolkit: GameStretch WSA hook failed: " + t.getMessage());
        }

        try {
            Class<?> wmsCls = XposedHelpers.findClass("com.android.server.wm.WindowManagerService", lp.classLoader);
            XposedBridge.hookAllMethods(wmsCls, "systemReady", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    final Object wms = param.thisObject;
                    final Handler h = new Handler(Looper.getMainLooper());
                    Runnable r = new Runnable() {
                        @Override
                        public void run() {
                            try {
                                if (isStretchEnabled(true)) {
                                    scanAllWindows(wms);
                                }
                            } catch (Throwable ignored) {
                            }
                            h.postDelayed(this, POLL_MS);
                        }
                    };
                    h.postDelayed(r, POLL_MS);
                }
            });
        } catch (Throwable t) {
            XposedBridge.log("NubiaToolkit: GameStretch WMS poll hook failed: " + t.getMessage());
        }
    }

    private void scanAllWindows(Object wms) {
        Object map = XposedHelpers.getObjectField(wms, "mWindowMap");
        if (map instanceof Map) {
            for (Object ws : ((Map<?, ?>) map).values()) {
                try {
                    SurfaceControl.Transaction tx = new SurfaceControl.Transaction();
                    if (applyToWindow(ws, tx)) {
                        tx.apply();
                    }
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private boolean applyToWindow(Object win, SurfaceControl.Transaction tx) {
        if (win == null || tx == null) return false;
        Object ar = XposedHelpers.getObjectField(win, "mActivityRecord");
        if (ar == null) return false;
        String pkg = (String) XposedHelpers.getObjectField(ar, "packageName");
        if (pkg == null) return false;

        String list = getTargetList(ar);
        if (list == null || list.isEmpty() || !list.contains(pkg)) return false;

        Rect frame = (Rect) XposedHelpers.callMethod(ar, "getBounds");
        Object dc = XposedHelpers.callMethod(win, "getDisplayContent");
        if (frame == null || dc == null || frame.width() < MIN_FRAME || frame.height() < MIN_FRAME) {
            return false;
        }
        Rect disp = (Rect) XposedHelpers.callMethod(dc, "getBounds");
        if (disp == null || disp.width() <= 0 || disp.height() <= 0) return false;

        float frameW = frame.width();
        float frameH = frame.height();
        float aspect = frameW / frameH;
        if (!isAspectValid(aspect)) return false;

        float dispLong = Math.max(disp.width(), disp.height());
        float dispShort = Math.min(disp.width(), disp.height());
        int rotation = (Integer) XposedHelpers.callMethod(dc, "getRotation");
        boolean landscape = (rotation == 1 || rotation == 3);
        float targetW = landscape ? dispLong : dispShort;
        float targetH = landscape ? dispShort : dispLong;
        float sx = targetW / frameW;
        float sy = targetH / frameH;
        if (sx <= STRETCH_THRESHOLD && sy <= STRETCH_THRESHOLD) return false;

        Object arSc = XposedHelpers.getObjectField(ar, "mSurfaceControl");
        if (arSc != null) {
            try {
                XposedHelpers.callMethod(tx, "setMatrix", arSc, sx, 0.0f, 0.0f, sy);
                XposedHelpers.callMethod(tx, "setPosition", arSc, 0.0f, 0.0f);
            } catch (Throwable ignored) {
            }
        }
        try {
            Object task = XposedHelpers.callMethod(ar, "getTask");
            if (task != null) {
                Object taskSc = XposedHelpers.getObjectField(task, "mSurfaceControl");
                if (taskSc != null) {
                    int maxDim = (int) Math.max(targetW, targetH);
                    Rect bigCrop = new Rect(0, 0, maxDim, maxDim);
                    try {
                        XposedHelpers.callMethod(tx, "setWindowCrop", taskSc, bigCrop);
                    } catch (Throwable t) {
                        XposedHelpers.callMethod(tx, "setCrop", taskSc, bigCrop);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return true;
    }

    private String getTargetList(Object ar) {
        long now = System.currentTimeMillis();
        if (sCachedList != null && (now - sCacheTime) < CACHE_MS) {
            return sCachedList;
        }
        try {
            Object wmService = XposedHelpers.getObjectField(ar, "mWmService");
            Object ctx = XposedHelpers.getObjectField(wmService, "mContext");
            Object resolver = XposedHelpers.callMethod(ctx, "getContentResolver");
            if (resolver == null) return sCachedList != null ? sCachedList : "";
            Class<?> sg = XposedHelpers.findClass("android.provider.Settings$Global", sSysClassLoader);
            String nubia = (String) XposedHelpers.callStaticMethod(sg, "getString", resolver, NUBIA_LIST_KEY);
            String ovr = (String) XposedHelpers.callStaticMethod(sg, "getString", resolver, OVERRIDE_KEY);
            StringBuilder sb = new StringBuilder();
            if (nubia != null && !nubia.isEmpty()) sb.append(nubia);
            if (ovr != null && !ovr.isEmpty()) {
                if (sb.length() > 0) sb.append(",");
                sb.append(ovr);
            }
            sCachedList = sb.toString();
            sCacheTime = now;
            return sCachedList;
        } catch (Throwable ignored) {
            return sCachedList != null ? sCachedList : "";
        }
    }

    private boolean isAspectValid(float aspect) {
        for (float[] r : VALID_ASPECTS) {
            if (Math.abs(aspect - r[0]) < r[1]) return true;
        }
        return false;
    }

    private void hookGameAssistIndicator(LoadPackageParam lp) {
        String cls = "cn.nubia.plugin.gameratio.GameRatioIndicatorWindow";
        XC_MethodHook suppress = new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                if (isStretchEnabled(false)) {
                    param.setResult(null);
                }
            }
        };

        // OS 10: show(String, String) | OS 11 v16.5 R8: T(String, String)
        HookUtils.hookFirstMatchingMethod(
            lp.classLoader, cls,
            new String[]{"show", "T"},
            void.class, new Class<?>[]{String.class, String.class}, false,
            suppress
        );

        HookUtils.hookFirstMatchingMethod(
            lp.classLoader, cls,
            new String[]{"show"},
            void.class, new Class<?>[0], false,
            suppress
        );
    }
}
