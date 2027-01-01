/*
 * Portions of this file are derived from:
 * https://github.com/KahramanEdit/RedMagic-11-Pro-ZRAM-16GB-RamSlider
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

import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.SeekBar;
import android.widget.TextView;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * Unlocks the Extended RAM / ZRAM slider in Android Settings (com.android.settings)
 * up to 24 GB (steps 1..24 GB) instead of the hardcoded 12 GB stock cap.
 *
 * Verified directly on NX769J Settings_MFV_abroad.apk (REDMAGIC OS 11):
 * - com.zte.settings.utils.MindSyncUtils.setZRamSwapSize(int)
 * - com.zte.settings.smart.RamByRomReplaceSettings:
 *   initSeekbar, setSeekbarLabelsEnabled, getIndexBySize, getSizeByIndex, setSeekbarProgress
 */
public class ZramSliderHook extends BaseHook {

    private static final String FRAG_CLS = "com.zte.settings.smart.RamByRomReplaceSettings";
    private static final String UTILS_CLS = "com.zte.settings.utils.MindSyncUtils";
    private static final String PROP_WB_SIZE = "persist.zte.mindsync.zram.wb_size";
    private static final int MAX_GB = 24;

    @Override
    public boolean shouldHook(LoadPackageParam lpparam) {
        return lpparam.packageName.equals("com.android.settings");
    }

    private boolean isZram24Enabled() {
        return HookUtils.isFlagEnabled(HookUtils.getSettings(), 27);
    }

    @Override
    public void hook(LoadPackageParam lpparam) throws Throwable {
        ClassLoader cl = lpparam.classLoader;

        try {
            XposedHelpers.findAndHookMethod(UTILS_CLS, cl, "setZRamSwapSize", int.class, new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
                    if (!isZram24Enabled()) return;
                    int sizeGb = (Integer) param.args[0];
                    if (sizeGb > 12 && sizeGb <= MAX_GB) {
                        Class<?> sp = Class.forName("android.os.SystemProperties");
                        sp.getMethod("set", String.class, String.class).invoke(null, PROP_WB_SIZE, String.valueOf(sizeGb));
                        XposedBridge.log("NubiaToolkit: ZRAM wb_size=" + sizeGb + "GB");
                        param.setResult(null);
                    }
                }
            });
        } catch (Throwable t) {
            XposedBridge.log("NubiaToolkit: ZramSlider MindSyncUtils hook failed: " + t.getMessage());
        }

        try {
            XposedHelpers.findAndHookMethod(FRAG_CLS, cl, "getIndexBySize", int.class, new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (!isZram24Enabled()) return;
                    int size = (Integer) param.args[0];
                    if (size >= 1 && size <= MAX_GB) {
                        param.setResult(size - 1);
                    }
                }
            });

            XposedHelpers.findAndHookMethod(FRAG_CLS, cl, "getSizeByIndex", int.class, new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (!isZram24Enabled()) return;
                    int idx = (Integer) param.args[0];
                    if (idx >= 0 && idx < MAX_GB) {
                        param.setResult(idx + 1);
                    }
                }
            });

            XposedHelpers.findAndHookMethod(FRAG_CLS, cl, "initSeekbar", new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (!isZram24Enabled()) return;
                    try {
                        int top = XposedHelpers.getIntField(param.thisObject, "mZRamTopLevel");
                        if (top > 0 && top < MAX_GB) {
                            XposedHelpers.setIntField(param.thisObject, "mZRamTopLevel", MAX_GB);
                        }
                    } catch (Throwable ignored) {
                    }
                }

                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    if (!isZram24Enabled()) return;
                    try {
                        if (XposedHelpers.getIntField(param.thisObject, "mZRamTopLevel") != MAX_GB) return;
                        Object sb = XposedHelpers.getObjectField(param.thisObject, "mSeekBar");
                        if (sb == null) return;
                        String[] labels = new String[MAX_GB];
                        for (int i = 0; i < MAX_GB; i++) {
                            labels[i] = String.valueOf(i + 1);
                        }
                        try { XposedHelpers.callMethod(sb, "setLabels", (Object) labels); } catch (Throwable ignored) {}
                        XposedHelpers.callMethod(sb, "setMax", MAX_GB - 1);
                        int init = XposedHelpers.getIntField(param.thisObject, "mInitialSize");
                        int idx = Math.max(0, Math.min(MAX_GB - 1, init - 1));
                        XposedHelpers.callMethod(sb, "setProgress", idx);
                        fixLabels(param.thisObject);
                    } catch (Throwable ignored) {
                    }
                }
            });

            XposedHelpers.findAndHookMethod(FRAG_CLS, cl, "setSeekbarLabelsEnabled", boolean.class, new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    if (isZram24Enabled()) fixLabels(param.thisObject);
                }
            });

            XposedBridge.hookAllMethods(XposedHelpers.findClass(FRAG_CLS, cl), "updateHeaderSummaryText", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    if (isZram24Enabled()) fixLabels(param.thisObject);
                }
            });
        } catch (Throwable t) {
            XposedBridge.log("NubiaToolkit: ZramSlider RamByRomReplaceSettings hook failed: " + t.getMessage());
        }
    }

    private static void fixLabels(Object frag) {
        try {
            if (XposedHelpers.getIntField(frag, "mZRamTopLevel") != MAX_GB) return;
            final SeekBar sb = (SeekBar) XposedHelpers.getObjectField(frag, "mSeekBar");
            Object pref = XposedHelpers.getObjectField(frag, "mSeekbarPreference");
            int[] ids = (int[]) XposedHelpers.getStaticObjectField(frag.getClass(), "SEEKBAR_LEVEL_LABELS");
            if (sb == null || pref == null || ids == null || ids.length < 3) return;

            final TextView[] tv = new TextView[ids.length];
            for (int i = 0; i < ids.length; i++) {
                Object v = XposedHelpers.callMethod(pref, "findViewById", ids[i]);
                tv[i] = (v instanceof TextView) ? (TextView) v : null;
            }
            final int last = ids.length - 1;
            final int mid = Math.min(5, last - 1);
            if (tv[0] == null || tv[last] == null || tv[mid] == null) return;

            final int max = sb.getMax();
            int cur = sb.getProgress();
            float alpha = sb.isEnabled() ? 1.0f : 0.56f;
            for (int i = 1; i < last; i++) {
                if (tv[i] != null && i != mid) tv[i].setVisibility(View.INVISIBLE);
            }
            tv[0].setText("1");
            tv[0].setVisibility(View.VISIBLE);
            tv[last].setText(String.valueOf(MAX_GB));
            tv[last].setVisibility(View.VISIBLE);
            if (cur >= 1 && cur < max) {
                tv[mid].setText(String.valueOf(cur + 1));
                tv[mid].setVisibility(View.VISIBLE);
            } else {
                tv[mid].setVisibility(View.INVISIBLE);
            }
            tv[0].setAlpha(alpha);
            tv[last].setAlpha(alpha);
            tv[mid].setAlpha(alpha);

            Runnable r = () -> {
                place(sb, tv[0], 0, max);
                place(sb, tv[last], max, max);
                place(sb, tv[mid], sb.getProgress(), max);
            };
            sb.post(r);
            sb.postDelayed(r, 80L);
        } catch (Throwable ignored) {
        }
    }

    private static void place(SeekBar sb, TextView t, int pos, int max) {
        if (max <= 0 || t.getWidth() == 0) return;
        int[] a = new int[2];
        sb.getLocationOnScreen(a);
        Drawable thumb = sb.getThumb();
        int tw = thumb != null ? Math.max(0, thumb.getIntrinsicWidth()) : 0;
        int off = sb.getThumbOffset();
        float avail = (((sb.getWidth() - sb.getPaddingLeft()) - sb.getPaddingRight()) - tw) + (off * 2);
        float cx = ((a[0] + sb.getPaddingLeft()) - off) + ((pos * avail) / max) + (tw / 2.0f);
        int[] b = new int[2];
        t.getLocationOnScreen(b);
        float cur = b[0] + (t.getWidth() / 2.0f);
        t.setTranslationX(t.getTranslationX() + (cx - cur));
    }
}
