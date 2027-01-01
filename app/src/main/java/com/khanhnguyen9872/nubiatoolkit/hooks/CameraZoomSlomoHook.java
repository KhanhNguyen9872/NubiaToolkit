/*
 * Portions of this file are derived from:
 * https://github.com/KahramanEdit/CameraZoomSlowmotionUnlock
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
import android.util.Range;

import java.util.ArrayList;
import java.util.HashMap;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * Unlocks 100x digital zoom (20x/50x/100x) and 1920fps Slow-Motion interpolation (480 -> 1920fps)
 * in stock Nubia Camera (com.android.camera).
 *
 * Verified directly on NX769J NubiaCamera.apk (REDMAGIC OS 11):
 * - cn.nubia.camera.nubiacameraconfig.Config: getFloatList, getRangeMap, hasSlomoInterpolationFps
 * - cn.nubia.camera.video.VideoUtil: getBasicSlomoFps, getSlomoFps, getMultipleSlomoFps, isSlomoInterpolationOn
 * - cn.nubia.camera.three_a.ui.TabSelectView: addTab
 */
public class CameraZoomSlomoHook extends BaseHook {

    private static final float MAX_ZOOM = 100.0f;
    private static final float[] EXTRA_ZOOM = {20.0f, 50.0f, MAX_ZOOM};
    private static final int SLOMO_BASE = 480;
    private static final int SLOMO_MULT = 4;
    private static final int SLOMO_TARGET = 1920;

    @Override
    public boolean shouldHook(LoadPackageParam lpparam) {
        return lpparam.packageName.equals("com.android.camera");
    }

    private boolean isZoomSlomoEnabled() {
        return HookUtils.isFlagEnabled(HookUtils.getSettings(), 21);
    }

    private static boolean isSlomoMember(Object member) {
        return (member instanceof Enum) && "VIDEO_SLOMO".equals(((Enum<?>) member).name());
    }

    private static boolean isBase480(Class<?> vu, Object prefs, Object ctx) {
        try {
            int base = (Integer) XposedHelpers.callStaticMethod(vu, "getBasicSlomoFps", prefs, ctx);
            return base == SLOMO_BASE;
        } catch (Throwable ignored) {
            return false;
        }
    }

    @Override
    public void hook(LoadPackageParam lpparam) throws Throwable {
        String cfgCls = "cn.nubia.camera.nubiacameraconfig.Config";

        try {
            XposedHelpers.findAndHookMethod(cfgCls, lpparam.classLoader, "getFloatList", String.class, new XC_MethodHook() {
                @Override
                @SuppressWarnings("unchecked")
                protected void afterHookedMethod(MethodHookParam p) {
                    if (!isZoomSlomoEnabled()) return;
                    try {
                        String key = (String) p.args[0];
                        Object r = p.getResult();
                        if (r instanceof ArrayList && ("ZoomKeyPhoto".equals(key) || "ZoomKeyVideo".equals(key))) {
                            ArrayList<Float> ext = new ArrayList<>((ArrayList<Float>) r);
                            for (float z : EXTRA_ZOOM) {
                                if (!ext.contains(z)) ext.add(z);
                            }
                            p.setResult(ext);
                        }
                    } catch (Throwable ignored) {
                    }
                }
            });

            XposedHelpers.findAndHookMethod(cfgCls, lpparam.classLoader, "getRangeMap", String.class, new XC_MethodHook() {
                @Override
                @SuppressWarnings("unchecked")
                protected void afterHookedMethod(MethodHookParam p) {
                    if (!isZoomSlomoEnabled()) return;
                    try {
                        String key = (String) p.args[0];
                        Object r = p.getResult();
                        if (r instanceof HashMap && "ZoomRange".equals(key)) {
                            HashMap<String, Range<Float>> map = (HashMap<String, Range<Float>>) r;
                            Range<Float> main = map.get("main");
                            if (main != null && main.getUpper() < MAX_ZOOM) {
                                map.put("main", new Range<>(main.getLower(), MAX_ZOOM));
                            }
                        }
                    } catch (Throwable ignored) {
                    }
                }
            });

            HookUtils.hookFirstMatchingMethod(
                lpparam.classLoader, cfgCls,
                new String[]{"hasSlomoInterpolationFps"},
                boolean.class, new Class<?>[0], false,
                new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        if (isZoomSlomoEnabled()) param.setResult(true);
                    }
                }
            );
        } catch (Throwable t) {
            XposedBridge.log("NubiaToolkit: CameraZoomSlomo Config hooks failed: " + t.getMessage());
        }

        try {
            final Class<?> vu = XposedHelpers.findClass("cn.nubia.camera.video.VideoUtil", lpparam.classLoader);
            XposedHelpers.findAndHookMethod(vu, "getSlomoFps", "com.android.preference.ComboPreferences", Context.class, new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam p) {
                    if (isZoomSlomoEnabled() && isBase480(vu, p.args[0], p.args[1])) {
                        p.setResult(String.valueOf(SLOMO_TARGET));
                    }
                }
            });

            XposedHelpers.findAndHookMethod(vu, "getMultipleSlomoFps", "com.android.preference.ComboPreferences", Context.class, new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam p) {
                    if (isZoomSlomoEnabled() && isBase480(vu, p.args[0], p.args[1])) {
                        p.setResult(SLOMO_MULT);
                    }
                }
            });

            XposedHelpers.findAndHookMethod(vu, "isSlomoInterpolationOn", "com.android.preference.ComboPreferences", Context.class, "cn.nubia.camera.metadata.CameraMember", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam p) {
                    if (isZoomSlomoEnabled() && isSlomoMember(p.args[2]) && isBase480(vu, p.args[0], p.args[1])) {
                        p.setResult(true);
                    }
                }
            });
        } catch (Throwable t) {
            XposedBridge.log("NubiaToolkit: CameraZoomSlomo VideoUtil hooks failed: " + t.getMessage());
        }

        try {
            XposedHelpers.findAndHookMethod("android.widget.TextView", lpparam.classLoader, "setText", CharSequence.class, new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam p) {
                    CharSequence cs = (CharSequence) p.args[0];
                    if (cs == null || !"480".equals(cs.toString())) return;
                    if (!isZoomSlomoEnabled()) return;
                    for (StackTraceElement e : Thread.currentThread().getStackTrace()) {
                        if ("cn.nubia.camera.three_a.ui.TabSelectView".equals(e.getClassName()) && "addTab".equals(e.getMethodName())) {
                            p.args[0] = String.valueOf(SLOMO_TARGET);
                            return;
                        }
                    }
                }
            });
        } catch (Throwable ignored) {
        }
    }
}
