/*
 * Portions of this file are derived from:
 * https://github.com/KahramanEdit/LivePhotoUnlock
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

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * Unlocks Live Photo and Front Selfie Screen Flash (photo & video, with RGB color picker)
 * in stock Nubia Camera (com.android.camera).
 *
 * Verified directly on NX769J NubiaCamera.apk (REDMAGIC OS 11).
 */
public class CameraLivePhotoHook extends BaseHook {

    private static final String CFG = "cn.nubia.camera.nubiacameraconfig.Config";
    private static final String DUTIL = "cn.nubia.camera.utils.DeviceUtil";
    private static final String FILTER = "cn.nubia.camera.setting.ListPreferenceFilter";
    private static final String PARAMS = "cn.nubia.camera.devicecontroller.ParametersItem";
    private static final String PGROUP = "com.android.preference.PreferenceGroup";
    private static final String SFV = "cn.nubia.camera.selfieflash.SelfieFlashView";
    private static final String TBF = "cn.nubia.camera.fragment.TopBarFragment";
    private static final String NFN = "cn.nubia.camera.normal.NormalMemberFragment";
    private static final String VF = "cn.nubia.camera.video.VideoFragment";
    private static final String VFRAG = "cn.nubia.camera.video.VideoMemberFragment";

    private static final String KEY_COLOR = "pref_lp_flash_color";
    private static final String KEY_SELFIE = "pref_selfie_flashmode_key";
    private static final String KEY_VF = "pref_video_flashmode_key";
    private static final String TAG_COL = "ntk_lp_color";
    private static final String TAG_FL = "ntk_lp_flash";

    private static final String[] LP_METHODS = {"hasLivePhoto", "hasLivePhotoInFullSizeMode", "hasLivePhotoPrettyMutex"};

    private static ClassLoader sCl;
    private static Object sFragObj;
    private static Dialog sFlashDlg;
    private static Dialog sColorDlg;
    private static boolean sVideoFlash;
    private static int sTmpR = 255, sTmpG = 255, sTmpB = 255;
    private static View sColorPreview;

    @Override
    public boolean shouldHook(LoadPackageParam lpparam) {
        return lpparam.packageName.equals("com.android.camera");
    }

    private boolean isLivePhotoEnabled() {
        return HookUtils.isFlagEnabled(HookUtils.getSettings(), 22);
    }

    @Override
    public void hook(LoadPackageParam lpparam) throws Throwable {
        sCl = lpparam.classLoader;

        XC_MethodHook forceTrue = new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                if (isLivePhotoEnabled()) param.setResult(Boolean.TRUE);
            }
        };

        for (String m : LP_METHODS) {
            HookUtils.hookFirstMatchingMethod(sCl, CFG, new String[]{m}, boolean.class, new Class<?>[0], false, forceTrue);
        }

        try {
            XposedHelpers.findAndHookMethod(
                FILTER, sCl, "filterUnsupportedOptions",
                XposedHelpers.findClass(PGROUP, sCl),
                XposedHelpers.findClass("com.android.preference.ListPreference", sCl),
                ArrayList.class,
                new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        if (!isLivePhotoEnabled()) return;
                        try {
                            Object pref = param.args[1];
                            if (pref == null) return;
                            String key = String.valueOf(XposedHelpers.callMethod(pref, "getKey"));
                            if (KEY_VF.equals(key) || KEY_SELFIE.equals(key)) {
                                int size = (param.args[2] instanceof List) ? ((List<?>) param.args[2]).size() : 0;
                                if (size <= 1) {
                                    param.setResult(null);
                                }
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                }
            );
        } catch (Throwable ignored) {
        }

        try {
            XposedBridge.hookAllMethods(XposedHelpers.findClass(PARAMS, sCl), "isFrontThirdFlashOn", new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (!isLivePhotoEnabled()) return;
                    try {
                        Object prefs = XposedHelpers.getObjectField(param.thisObject, "mPreferences");
                        if (prefs == null) return;
                        String val = (String) XposedHelpers.callMethod(prefs, "getString", KEY_SELFIE, "off");
                        boolean on = val != null && (val.contains("torch") || "on".equals(val));
                        param.setResult(on);
                    } catch (Throwable ignored) {
                    }
                }
            });
        } catch (Throwable ignored) {
        }

        try {
            XposedHelpers.findAndHookMethod(VFRAG, sCl, "isVideoFrontFlashOn", new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (!isLivePhotoEnabled()) return;
                    try {
                        sFragObj = param.thisObject;
                        Object info = XposedHelpers.callMethod(param.thisObject, "getMemberInfo");
                        if (info == null) return;
                        String camId = (String) XposedHelpers.callMethod(info, "getCameraId");
                        if (Boolean.TRUE.equals(XposedHelpers.callStaticMethod(XposedHelpers.findClass(DUTIL, sCl), "isFacingFront", camId))) {
                            Object prefs = XposedHelpers.callMethod(info, "getPreferences");
                            if (prefs != null) {
                                String val = (String) XposedHelpers.callMethod(prefs, "getString", KEY_SELFIE, "off");
                                boolean on = val != null && (val.contains("torch") || "on".equals(val));
                                XposedHelpers.setBooleanField(param.thisObject, "isFrontFlashOn", on);
                                param.setResult(on);
                            }
                        }
                    } catch (Throwable ignored) {
                    }
                }
            });
        } catch (Throwable ignored) {
        }

        try {
            XposedBridge.hookAllMethods(XposedHelpers.findClass(NFN, sCl), "getSettingKeys", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    if (isLivePhotoEnabled()) sFragObj = param.thisObject;
                }
            });
        } catch (Throwable ignored) {
        }

        try {
            XposedBridge.hookAllMethods(SurfaceView.class, "setZOrderOnTop", new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (isLivePhotoEnabled() && param.args != null && param.args.length == 1) {
                        param.args[0] = Boolean.FALSE;
                    }
                }
            });
        } catch (Throwable ignored) {
        }

        try {
            XposedHelpers.findAndHookMethod(VF, sCl, "startVideoSelfieFlash", new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (isLivePhotoEnabled()) sVideoFlash = true;
                }
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    if (!isLivePhotoEnabled()) return;
                    try {
                        Object sv = XposedHelpers.getObjectField(param.thisObject, "mVideoSelfieFlashView");
                        if (sv instanceof View) {
                            final View v = (View) sv;
                            v.post(() -> showFlashDialog(v.getContext()));
                        }
                    } catch (Throwable ignored) {
                    }
                }
            });

            XC_MethodHook stopFlash = new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    sVideoFlash = false;
                    if (param.thisObject instanceof View) {
                        ((View) param.thisObject).post(CameraLivePhotoHook::hideFlashDialog);
                    } else {
                        hideFlashDialog();
                    }
                }
            };
            XposedBridge.hookAllMethods(XposedHelpers.findClass(VF, sCl), "stopVideoSelfieFlash", stopFlash);
            XposedHelpers.findAndHookMethod(VFRAG, sCl, "stopVideoRecord", stopFlash);
        } catch (Throwable ignored) {
        }

        try {
            Class<?> sfvCls = XposedHelpers.findClass(SFV, sCl);
            XposedHelpers.findAndHookMethod(sfvCls, "open", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    if (!isLivePhotoEnabled()) return;
                    if (param.thisObject instanceof View) {
                        final View v = (View) param.thisObject;
                        v.postDelayed(() -> showFlashDialog(v.getContext()), 120L);
                    }
                }
            });
            XposedHelpers.findAndHookMethod(sfvCls, "close", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    if (!sVideoFlash && param.thisObject instanceof View) {
                        ((View) param.thisObject).post(CameraLivePhotoHook::hideFlashDialog);
                    }
                }
            });
        } catch (Throwable ignored) {
        }

        try {
            XposedBridge.hookAllMethods(XposedHelpers.findClass(TBF, sCl), "updateTopbarList", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    if (!isLivePhotoEnabled()) return;
                    try {
                        Object rootObj = XposedHelpers.getObjectField(param.thisObject, "mRoot");
                        if (!(rootObj instanceof ViewGroup)) return;
                        final ViewGroup root = (ViewGroup) rootObj;
                        boolean isVideo = false;
                        boolean hasSelfieFlash = false;
                        if (param.args.length > 0 && param.args[0] instanceof List) {
                            for (Object item : (List<?>) param.args[0]) {
                                if (item == null) continue;
                                try {
                                    String k = String.valueOf(XposedHelpers.callMethod(item, "getKey"));
                                    if (k.contains("video_anti_shake") || k.contains("video_quality_tab") || k.contains("video_fps_tab")) {
                                        isVideo = true;
                                    }
                                    if (KEY_SELFIE.equals(k)) hasSelfieFlash = true;
                                } catch (Throwable ignored) {
                                }
                            }
                        }
                        if (isVideo) {
                            root.post(() -> placeFlashButtons(root, true));
                        } else if (hasSelfieFlash) {
                            root.post(() -> placeFlashButtons(root, false));
                        }
                    } catch (Throwable ignored) {
                    }
                }
            });
        } catch (Throwable ignored) {
        }
    }

    private static Activity findActivity(Context ctx) {
        while (ctx instanceof ContextWrapper) {
            if (ctx instanceof Activity) return (Activity) ctx;
            ctx = ((ContextWrapper) ctx).getBaseContext();
        }
        return null;
    }

    private static FrameLayout findFrame(View v) {
        int w = v.getResources().getDisplayMetrics().widthPixels;
        for (int i = 0; v != null && i < 14; i++) {
            if (v instanceof FrameLayout && v.getWidth() > w * 0.85) return (FrameLayout) v;
            Object p = v.getParent();
            v = (p instanceof View) ? (View) p : null;
        }
        return null;
    }

    private static View findTag(View v, String tag, int depth) {
        if (v == null || depth > 14) return null;
        if (tag.equals(String.valueOf(v.getTag()))) return v;
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View r = findTag(vg.getChildAt(i), tag, depth + 1);
                if (r != null) return r;
            }
        }
        return null;
    }

    private static String curVal(String key) {
        try {
            if (sFragObj == null) return "off";
            Object prefs = XposedHelpers.callMethod(sFragObj, "getPreferences");
            return prefs != null ? (String) XposedHelpers.callMethod(prefs, "getString", key, "off") : "off";
        } catch (Throwable ignored) {
            return "off";
        }
    }

    private static void putVal(String key, String val) {
        try {
            SharedPreferences prefs = (SharedPreferences) XposedHelpers.callMethod(sFragObj, "getPreferences");
            prefs.edit().putString(key, val).apply();
            try { XposedHelpers.callMethod(sFragObj, "onSettingChanged", key); } catch (Throwable ignored) {}
        } catch (Throwable ignored) {
        }
    }

    private static int loadColor() {
        try {
            SharedPreferences prefs = (SharedPreferences) XposedHelpers.callMethod(sFragObj, "getPreferences");
            return prefs.getInt(KEY_COLOR, -1);
        } catch (Throwable ignored) {
            return -1;
        }
    }

    private static void saveColor(int color) {
        try {
            SharedPreferences prefs = (SharedPreferences) XposedHelpers.callMethod(sFragObj, "getPreferences");
            prefs.edit().putInt(KEY_COLOR, color).apply();
        } catch (Throwable ignored) {
        }
    }

    private static void showFlashDialog(Context ctx) {
        try {
            if (sFlashDlg != null && sFlashDlg.isShowing()) return;
            Activity act = findActivity(ctx);
            if (act == null) return;
            Dialog d = new Dialog(act, android.R.style.Theme_Translucent_NoTitleBar);
            Window w = d.getWindow();
            if (w != null) {
                w.setBackgroundDrawable(new ColorDrawable(loadColor()));
                w.addFlags(1560);
                WindowManager.LayoutParams lp = w.getAttributes();
                lp.screenBrightness = 1.0f;
                w.setAttributes(lp);
            }
            d.setCancelable(false);
            d.setCanceledOnTouchOutside(false);
            d.show();
            sFlashDlg = d;
        } catch (Throwable ignored) {
        }
    }

    private static void hideFlashDialog() {
        try {
            if (sFlashDlg != null) {
                sFlashDlg.dismiss();
                sFlashDlg = null;
            }
        } catch (Throwable ignored) {
        }
    }

    private static void placeFlashButtons(ViewGroup root, boolean withVideoFlashToggle) {
        try {
            FrameLayout frame = findFrame(root);
            if (frame == null) return;
            float d = root.getResources().getDisplayMetrics().density;
            int size = (int) (44f * d);
            int top = (int) (12f * d);

            if (withVideoFlashToggle && findTag(root, TAG_FL, 0) == null) {
                TextView flBtn = makeCircleBtn(frame.getContext(), "⚡", 20f, -1, d);
                flBtn.setTag(TAG_FL);
                String v = curVal(KEY_SELFIE);
                boolean on = v != null && v.contains("torch");
                flBtn.setAlpha(on ? 1.0f : 0.45f);
                flBtn.setOnClickListener(view -> {
                    String cur = curVal(KEY_SELFIE);
                    String next = (cur != null && cur.contains("torch")) ? "off" : "selfie-torch";
                    putVal(KEY_SELFIE, next);
                    view.setAlpha("selfie-torch".equals(next) ? 1.0f : 0.45f);
                });
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(size, size);
                lp.gravity = 53;
                lp.rightMargin = (int) (110f * d);
                lp.topMargin = top;
                frame.addView(flBtn, lp);
                flBtn.bringToFront();
            }

            if (findTag(root, TAG_COL, 0) == null) {
                TextView colBtn = makeCircleBtn(frame.getContext(), "●", 22f, loadColor(), d);
                colBtn.setTag(TAG_COL);
                colBtn.setOnClickListener(view -> view.post(() -> showColorPicker(view.getContext(), colBtn)));
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(size, size);
                lp.gravity = 53;
                lp.rightMargin = (int) ((withVideoFlashToggle ? 164f : 56f) * d);
                lp.topMargin = top;
                frame.addView(colBtn, lp);
                colBtn.bringToFront();
            }
        } catch (Throwable ignored) {
        }
    }

    private static TextView makeCircleBtn(Context ctx, String text, float sp, int textColor, float density) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextSize(sp);
        tv.setGravity(17);
        tv.setTextColor(textColor);
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.OVAL);
        gd.setColor(0x66000000);
        gd.setStroke((int) (1.5f * density), 0x99FFFFFF);
        tv.setBackground(gd);
        tv.setClickable(true);
        tv.setFocusable(true);
        return tv;
    }

    private static void showColorPicker(Context ctx, final TextView colBtn) {
        try {
            Activity act = findActivity(ctx);
            if (act == null) return;
            if (sColorDlg != null && sColorDlg.isShowing()) {
                sColorDlg.dismiss();
                sColorDlg = null;
                return;
            }
            float d = act.getResources().getDisplayMetrics().density;
            int cur = loadColor();
            sTmpR = (cur >> 16) & 255;
            sTmpG = (cur >> 8) & 255;
            sTmpB = cur & 255;

            LinearLayout box = new LinearLayout(act);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setBackgroundColor(0xEE1A1A1A);
            int pad = (int) (16f * d);
            box.setPadding(pad, pad, pad, pad);

            sColorPreview = new View(act);
            sColorPreview.setBackgroundColor(0xFF000000 | (sTmpR << 16) | (sTmpG << 8) | sTmpB);
            box.addView(sColorPreview, new LinearLayout.LayoutParams(-1, (int) (48f * d)));

            String[] labels = {"R", "G", "B"};
            int[] initVals = {sTmpR, sTmpG, sTmpB};
            for (int i = 0; i < 3; i++) {
                final int ch = i;
                LinearLayout row = new LinearLayout(act);
                row.setOrientation(LinearLayout.HORIZONTAL);
                TextView lbl = new TextView(act);
                lbl.setText(labels[i]);
                lbl.setTextColor(-1);
                row.addView(lbl, new LinearLayout.LayoutParams((int) (28f * d), -2));
                SeekBar sb = new SeekBar(act);
                sb.setMax(255);
                sb.setProgress(initVals[i]);
                sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                    @Override public void onProgressChanged(SeekBar seekBar, int p, boolean fromUser) {
                        if (ch == 0) sTmpR = p; else if (ch == 1) sTmpG = p; else sTmpB = p;
                        if (sColorPreview != null) sColorPreview.setBackgroundColor(0xFF000000 | (sTmpR << 16) | (sTmpG << 8) | sTmpB);
                    }
                    @Override public void onStartTrackingTouch(SeekBar seekBar) {}
                    @Override public void onStopTrackingTouch(SeekBar seekBar) {}
                });
                row.addView(sb, new LinearLayout.LayoutParams(-1, -2));
                box.addView(row, new LinearLayout.LayoutParams(-1, -2));
            }

            LinearLayout btns = new LinearLayout(act);
            btns.setOrientation(LinearLayout.HORIZONTAL);
            Button bWhite = new Button(act);
            bWhite.setText("White");
            bWhite.setOnClickListener(v -> {
                saveColor(-1);
                colBtn.setTextColor(-1);
                if (sColorDlg != null) { sColorDlg.dismiss(); sColorDlg = null; }
            });
            Button bCancel = new Button(act);
            bCancel.setText("Cancel");
            bCancel.setOnClickListener(v -> {
                if (sColorDlg != null) { sColorDlg.dismiss(); sColorDlg = null; }
            });
            Button bOk = new Button(act);
            bOk.setText("OK");
            bOk.setOnClickListener(v -> {
                int c = 0xFF000000 | (sTmpR << 16) | (sTmpG << 8) | sTmpB;
                saveColor(c);
                colBtn.setTextColor(c);
                if (sColorDlg != null) { sColorDlg.dismiss(); sColorDlg = null; }
            });
            btns.addView(bWhite);
            btns.addView(bCancel);
            btns.addView(bOk);
            box.addView(btns, new LinearLayout.LayoutParams(-1, -2));

            Dialog dlg = new Dialog(act, android.R.style.Theme_Translucent_NoTitleBar);
            dlg.setContentView(box);
            dlg.show();
            sColorDlg = dlg;
        } catch (Throwable ignored) {
        }
    }
}
