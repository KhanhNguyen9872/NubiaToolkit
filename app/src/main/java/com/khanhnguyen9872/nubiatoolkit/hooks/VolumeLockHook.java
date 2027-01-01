/*
 * Portions of this file are derived from:
 * https://github.com/KahramanEdit/VolumeLock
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

import android.app.AndroidAppHelper;
import android.app.Application;
import android.content.Context;
import android.media.AudioManager;
import android.widget.SeekBar;

import java.lang.reflect.Field;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * Volume Lock: snaps non-media volume streams (Ring, Notification, System, DTMF, Alarm)
 * to either MAX or MUTE (no accidental half-volume), while leaving Media volume untouched.
 *
 * Scopes: android (AudioService) + com.android.systemui (AudioManager & VolumeDialogImpl).
 */
public class VolumeLockHook extends BaseHook {

    private static final int ADJUST_MUTE = -100;
    private static final int ADJUST_UNMUTE = 100;
    private static final int RINGER_NORMAL = 2;
    private static final int S_SYSTEM = 1;
    private static final int S_RING = 2;
    private static final int S_ALARM = 4;
    private static final int S_NOTIFICATION = 5;
    private static final int S_DTMF = 8;

    private static Field sFieldMax;
    private static Field sFieldRinger;
    private static Class<?> sAudioSvcCls;
    private static final ThreadLocal<Boolean> BUSY = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> ALARM_MUTE = new ThreadLocal<>();

    @Override
    public boolean shouldHook(LoadPackageParam lpparam) {
        return lpparam.packageName.equals("android") ||
               lpparam.packageName.equals("com.android.systemui");
    }

    private static boolean isEnabled(boolean isSystem) {
        Object[] settings = isSystem ? HookUtils.getSettingsFastForSystem() : HookUtils.getSettings();
        return HookUtils.isFlagEnabled(settings, 26);
    }

    private static boolean isLockedStream(int s) {
        return s == S_SYSTEM || s == S_RING || s == S_NOTIFICATION || s == S_DTMF || s == S_ALARM;
    }

    @Override
    public void hook(LoadPackageParam lpparam) throws Throwable {
        if (lpparam.packageName.equals("android")) {
            hookServer(lpparam);
        } else if (lpparam.packageName.equals("com.android.systemui")) {
            hookSystemUi(lpparam);
        }
    }

    private static int sMax(Object obj, int stream) {
        try {
            if (sFieldMax == null && sAudioSvcCls != null) {
                sFieldMax = sAudioSvcCls.getDeclaredField("MAX_STREAM_VOLUME");
                sFieldMax.setAccessible(true);
            }
            if (sFieldMax != null) {
                int[] arr = (int[]) sFieldMax.get(null);
                if (arr != null && stream >= 0 && stream < arr.length && arr[stream] > 0) {
                    return arr[stream];
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            return (Integer) XposedHelpers.callMethod(obj, "getStreamMaxVolume", stream);
        } catch (Throwable ignored) {
            return -1;
        }
    }

    private static int sMin(Object obj, int stream) {
        try {
            return (Integer) XposedHelpers.callMethod(obj, "getStreamMinVolume", stream);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static int sVol(Object obj, int stream) {
        try {
            return (Integer) XposedHelpers.callMethod(obj, "getStreamVolume", stream);
        } catch (Throwable ignored) {
            return -1;
        }
    }

    private static boolean sMute(Object obj, int stream) {
        try {
            return (Boolean) XposedHelpers.callMethod(obj, "isStreamMute", stream);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static int sRinger(Object obj) {
        try {
            if (sFieldRinger == null && sAudioSvcCls != null) {
                sFieldRinger = sAudioSvcCls.getDeclaredField("mRingerMode");
                sFieldRinger.setAccessible(true);
            }
            if (sFieldRinger != null) {
                return sFieldRinger.getInt(obj);
            }
        } catch (Throwable ignored) {
        }
        try {
            return (Integer) XposedHelpers.callMethod(obj, "getRingerModeInternal");
        } catch (Throwable ignored) {
            return -1;
        }
    }

    private static void sSet(Object obj, int stream, int vol) {
        XposedHelpers.callMethod(obj, "setStreamVolume", stream, vol, 0, "nubiatoolkit_volumelock");
    }

    private static void sAdjust(Object obj, int stream, int dir) {
        XposedHelpers.callMethod(obj, "adjustStreamVolume", stream, dir, 0, "nubiatoolkit_volumelock");
    }

    private static void enforceServer(Object obj, int stream) {
        if (BUSY.get() != null || !isLockedStream(stream)) return;
        int max = sMax(obj, stream);
        if (max <= 0) return;
        int min = sMin(obj, stream);
        BUSY.set(Boolean.TRUE);
        try {
            if (stream == S_ALARM) {
                int vol = sVol(obj, S_ALARM);
                boolean mute = sMute(obj, S_ALARM);
                if (vol <= min) {
                    if (!mute) sAdjust(obj, S_ALARM, ADJUST_MUTE);
                } else {
                    if (mute) sAdjust(obj, S_ALARM, ADJUST_UNMUTE);
                    if (vol != max) sSet(obj, S_ALARM, max);
                }
            } else if (sRinger(obj) == RINGER_NORMAL) {
                int vol = sVol(obj, stream);
                if (vol != max) sSet(obj, stream, max);
            }
        } catch (Throwable ignored) {
        } finally {
            BUSY.remove();
        }
    }

    private static void enforceUi(AudioManager am, int stream) {
        if (BUSY.get() != null || !isLockedStream(stream)) return;
        int max = am.getStreamMaxVolume(stream);
        if (max <= 0) return;
        int min = am.getStreamMinVolume(stream);
        BUSY.set(Boolean.TRUE);
        try {
            if (stream == S_ALARM) {
                int vol = am.getStreamVolume(S_ALARM);
                boolean mute = am.isStreamMute(S_ALARM);
                if (vol <= min) {
                    if (!mute) am.adjustStreamVolume(S_ALARM, ADJUST_MUTE, 0);
                } else {
                    if (mute) am.adjustStreamVolume(S_ALARM, ADJUST_UNMUTE, 0);
                    if (vol != max) am.setStreamVolume(S_ALARM, max, 0);
                }
            } else if (am.getRingerMode() == RINGER_NORMAL) {
                int vol = am.getStreamVolume(stream);
                if (vol != max) am.setStreamVolume(stream, max, 0);
            }
        } catch (Throwable ignored) {
        } finally {
            BUSY.remove();
        }
    }

    private void hookServer(LoadPackageParam lp) {
        try {
            sAudioSvcCls = XposedHelpers.findClass("com.android.server.audio.AudioService", lp.classLoader);
            for (String m : new String[]{"setStreamVolume", "setStreamVolumeWithAttribution", "setStreamVolumeForUid"}) {
                try {
                    XposedBridge.hookAllMethods(sAudioSvcCls, m, new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) {
                            if (BUSY.get() != null || !isEnabled(true)) return;
                            if (param.args == null || param.args.length < 2) return;
                            if (!(param.args[0] instanceof Integer) || !(param.args[1] instanceof Integer)) return;
                            int stream = (Integer) param.args[0];
                            int val = (Integer) param.args[1];
                            if (!isLockedStream(stream)) return;
                            int max = sMax(param.thisObject, stream);
                            if (max <= 0) return;
                            if (stream == S_ALARM) {
                                int min = sMin(param.thisObject, stream);
                                boolean mute = val <= min;
                                int target = mute ? min : max;
                                if (target != val) param.args[1] = target;
                                ALARM_MUTE.set(mute);
                            } else if (sRinger(param.thisObject) == RINGER_NORMAL && val != max) {
                                param.args[1] = max;
                            }
                        }

                        @Override
                        protected void afterHookedMethod(MethodHookParam param) {
                            Boolean mute = ALARM_MUTE.get();
                            if (mute == null) return;
                            ALARM_MUTE.remove();
                            if (BUSY.get() != null) return;
                            if (mute != sMute(param.thisObject, S_ALARM)) {
                                BUSY.set(Boolean.TRUE);
                                try {
                                    sAdjust(param.thisObject, S_ALARM, mute ? ADJUST_MUTE : ADJUST_UNMUTE);
                                } finally {
                                    BUSY.remove();
                                }
                            }
                        }
                    });
                } catch (Throwable ignored) {
                }
            }

            for (final String m : new String[]{"adjustStreamVolume", "adjustStreamVolumeForUid", "adjustSuggestedStreamVolume", "adjustSuggestedStreamVolumeForUid"}) {
                try {
                    XposedBridge.hookAllMethods(sAudioSvcCls, m, new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) {
                            if (BUSY.get() != null || !isEnabled(true) || param.args == null) return;
                            int stream;
                            if (m.startsWith("adjustSuggested")) {
                                if (param.args.length < 2 || !(param.args[1] instanceof Integer)) return;
                                stream = (Integer) param.args[1];
                            } else {
                                if (param.args.length < 1 || !(param.args[0] instanceof Integer)) return;
                                stream = (Integer) param.args[0];
                            }
                            if (isLockedStream(stream)) {
                                enforceServer(param.thisObject, stream);
                            }
                        }
                    });
                } catch (Throwable ignored) {
                }
            }

            XposedBridge.hookAllMethods(sAudioSvcCls, "setRingerModeInt", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    if (BUSY.get() != null || !isEnabled(true)) return;
                    if (sRinger(param.thisObject) != RINGER_NORMAL) return;
                    for (int st : new int[]{S_RING, S_NOTIFICATION, S_SYSTEM, S_DTMF}) {
                        enforceServer(param.thisObject, st);
                    }
                }
            });
        } catch (Throwable t) {
            XposedBridge.log("NubiaToolkit: VolumeLock server hook failed: " + t.getMessage());
        }
    }

    private static AudioManager getUiAudioManager() {
        try {
            Application app = AndroidAppHelper.currentApplication();
            if (app != null) return (AudioManager) app.getSystemService(Context.AUDIO_SERVICE);
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static void snapSlider(SeekBar sb, int target) {
        if (sb == null) return;
        try {
            try {
                if (XposedHelpers.getBooleanField(sb, "mIsSliding")) {
                    XposedHelpers.setBooleanField(sb, "mIsSliding", false);
                }
            } catch (Throwable ignored) {}
            try { XposedHelpers.callMethod(sb, "setFinalProgress", target); } catch (Throwable ignored) {}
            try {
                XposedHelpers.callMethod(sb, "setProgress", (float) target, Boolean.FALSE);
            } catch (Throwable t) {
                sb.setProgress(target);
            }
        } catch (Throwable ignored) {
        }
    }

    private static int desiredSliderProgress(SeekBar sb, int stream) {
        int max = sb.getMax();
        if (max <= 0) return -1;
        if (stream == S_ALARM) {
            return sb.getProgress() <= 0 ? 0 : max;
        }
        AudioManager am = getUiAudioManager();
        if (am == null || am.getRingerMode() != RINGER_NORMAL) return -1;
        return max;
    }

    private void hookSystemUi(LoadPackageParam lp) {
        try {
            XposedHelpers.findAndHookMethod(AudioManager.class, "setStreamVolume", int.class, int.class, int.class, new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (BUSY.get() != null || !isEnabled(false)) return;
                    AudioManager am = (AudioManager) param.thisObject;
                    int stream = (Integer) param.args[0];
                    int val = (Integer) param.args[1];
                    if (!isLockedStream(stream)) return;
                    int max = am.getStreamMaxVolume(stream);
                    if (max <= 0) return;
                    if (stream == S_ALARM) {
                        int min = am.getStreamMinVolume(stream);
                        boolean mute = val <= min;
                        int target = mute ? min : max;
                        if (target != val) param.args[1] = target;
                        ALARM_MUTE.set(mute);
                    } else if (am.getRingerMode() == RINGER_NORMAL && val != max) {
                        param.args[1] = max;
                    }
                }

                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    Boolean mute = ALARM_MUTE.get();
                    if (mute == null) return;
                    ALARM_MUTE.remove();
                    if (BUSY.get() != null) return;
                    AudioManager am = (AudioManager) param.thisObject;
                    if (mute != am.isStreamMute(S_ALARM)) {
                        BUSY.set(Boolean.TRUE);
                        try {
                            am.adjustStreamVolume(S_ALARM, mute ? ADJUST_MUTE : ADJUST_UNMUTE, 0);
                        } finally {
                            BUSY.remove();
                        }
                    }
                }
            });

            XposedHelpers.findAndHookMethod(AudioManager.class, "adjustStreamVolume", int.class, int.class, int.class, new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    if (BUSY.get() != null || !isEnabled(false)) return;
                    enforceUi((AudioManager) param.thisObject, (Integer) param.args[0]);
                }
            });

            for (String m : new String[]{"setRingerMode", "setRingerModeInternal"}) {
                try {
                    XposedBridge.hookAllMethods(AudioManager.class, m, new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) {
                            if (BUSY.get() != null || !isEnabled(false)) return;
                            AudioManager am = (AudioManager) param.thisObject;
                            if (am.getRingerMode() != RINGER_NORMAL) return;
                            for (int st : new int[]{S_RING, S_NOTIFICATION, S_SYSTEM, S_DTMF}) {
                                enforceUi(am, st);
                            }
                        }
                    });
                } catch (Throwable ignored) {
                }
            }

            Class<?> listenerCls = XposedHelpers.findClassIfExists("com.android.systemui.volume.VolumeDialogImpl$VolumeSeekBarChangeListener", lp.classLoader);
            if (listenerCls != null) {
                XposedBridge.hookAllMethods(listenerCls, "onProgressChanged", new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        if (BUSY.get() != null || !isEnabled(false) || param.args == null || param.args.length < 3) return;
                        if (!(param.args[0] instanceof SeekBar)) return;
                        try {
                            SeekBar sb = (SeekBar) param.args[0];
                            int prog = (Integer) param.args[1];
                            int stream = XposedHelpers.getIntField(XposedHelpers.getObjectField(param.thisObject, "mRow"), "stream");
                            if (!isLockedStream(stream)) return;
                            int target = desiredSliderProgress(sb, stream);
                            if (target >= 0 && prog != target) {
                                BUSY.set(Boolean.TRUE);
                                try { snapSlider(sb, target); } finally { BUSY.remove(); }
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                });

                XposedBridge.hookAllMethods(listenerCls, "onStopTrackingTouch", new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        if (!isEnabled(false) || param.args == null || param.args.length < 1 || !(param.args[0] instanceof SeekBar)) return;
                        try {
                            SeekBar sb = (SeekBar) param.args[0];
                            int stream = XposedHelpers.getIntField(XposedHelpers.getObjectField(param.thisObject, "mRow"), "stream");
                            if (!isLockedStream(stream)) return;
                            int target = desiredSliderProgress(sb, stream);
                            if (target >= 0) {
                                BUSY.set(Boolean.TRUE);
                                try { snapSlider(sb, target); } finally { BUSY.remove(); }
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                });
            }
        } catch (Throwable t) {
            XposedBridge.log("NubiaToolkit: VolumeLock SystemUI hook failed: " + t.getMessage());
        }
    }
}
