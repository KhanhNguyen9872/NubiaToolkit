package com.khanhnguyen9872.nubiatoolkit.hooks;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * Unlocks hidden Nubia Z-series / Ultra Camera modes, RAW capture, watermarks,
 * and Pro options gated in cn.nubia.camera.nubiacameraconfig.Config.
 *
 * Verified directly on NX769J NubiaCamera.apk (REDMAGIC OS 11).
 */
public class CameraProModesHook extends BaseHook {

    private static final String[] CONFIG_TRUE_FLAGS = {
        // Street, Watermarks & Pro Tools
        "hasStreetMode",
        "hasStreetWaterMark",
        "hasCultureWatermark",
        "hasBillWaterMark",
        "hasPersonalizedWatermark",
        "hasQuickStreetModeLaunch",
        "hasAudioSoundMute",
        "hasHistogramWarning",
        "hasFrontProCameraPick",
        "hasDebugMode",
        // RAW / Night / Astro / Moon
        "hasDngMode",
        "hasNightSceneRawCapture",
        "hasStarrySkyRaw",
        "hasStarrySkyMode",
        "hasStarrySkyTimelapse",
        "hasAIMoon",
        "hasRawReprocessInMoon",
        "hasRawHdr",
        "hasStarTrackMode",
        "hasStartTrackEnhance",
        "hasLongExposureMode",
        "hasMultiExposureMode",
        // Creative & Video Modes
        "hasHitchcockMode",
        "hasMultiRecordMode",
        "hasVlogMode",
        "hasEleFnoVideoMode",
        "hasFreezeVideoMode",
        "hasVideoNightMode",
        "hasVideoBokeh",
        "has4K120Fps",
        "has8KVideo"
    };

    @Override
    public boolean shouldHook(LoadPackageParam lpparam) {
        return lpparam.packageName.equals("com.android.camera");
    }

    private boolean isEnabled() {
        return HookUtils.isFlagEnabled(HookUtils.getSettings(), 32);
    }

    @Override
    public void hook(LoadPackageParam lpparam) throws Throwable {
        try {
            Class<?> cfgCls = XposedHelpers.findClassIfExists(
                    "cn.nubia.camera.nubiacameraconfig.Config", lpparam.classLoader);
            if (cfgCls == null) return;

            XC_MethodHook retTrue = new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (isEnabled()) param.setResult(true);
                }
            };

            for (String method : CONFIG_TRUE_FLAGS) {
                try {
                    XposedBridge.hookAllMethods(cfgCls, method, retTrue);
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable t) {
            XposedBridge.log("NubiaToolkit: CameraProModesHook failed: " + t.getMessage());
        }
    }
}
