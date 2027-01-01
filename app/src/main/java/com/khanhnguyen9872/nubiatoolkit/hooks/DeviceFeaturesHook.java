package com.khanhnguyen9872.nubiatoolkit.hooks;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * Unlocks hidden / model-gated RedMagic features via ZteFeature (GameAssist)
 * and ControlPanelFeatureHelper (GameSpace): Diablo plugin, Display Filter Effect,
 * Sound Probe, High-Sensitivity Wheel, 4D Vibrate, AI Trigger, X-Gravity, Custom Mode,
 * Mipmap LOD, GPU Driver Update UI, Latency Data Switch, and MTGPA Pre-download.
 *
 * Verified directly against REDMAGIC OS 11 GameAssist.apk (v16.5) & GameSpace.apk (v16.0).
 */
public class DeviceFeaturesHook extends BaseHook {

    private static final String[] ZTE_FEATURE_METHODS = {
        "isSupportBiabloPlugin",
        "isSupportGameDisplayFilterEffect",
        "isSupportSoundProbe",
        "isSupportHighSensitivityWheel",
        "isSupport4DVIBRATEPlugin",
        "isSupportAITriggerPlugin",
        "isSupportXGravityPlugin",
        "isSupportOneKeyLink",
        "isSupportCustom",
        "isSupportAudioEqualizer",
        "isSupportCounter",
        "isSupportCardAssistPlugin",
        "isSupportFixedLookPlugin"
    };

    private static final String[] CONTROL_PANEL_BOOL_OBJ_METHODS = {
        "getZteFeatureSupportMipmapLod",
        "getZteFeatureSupportGPUUpdate",
        "getZteFeatureRedMagicGameLatencyDataSwitch",
        "getZteFeatureMtgpaPredownload"
    };

    @Override
    public boolean shouldHook(LoadPackageParam lpparam) {
        return lpparam.packageName.equals("cn.nubia.gameassist") ||
               lpparam.packageName.equals("cn.nubia.gamelauncher");
    }

    private boolean isDeviceFeaturesEnabled() {
        Object[] settings = HookUtils.getSettings();
        return settings.length > 13 && (Boolean) settings[0] && (Boolean) settings[13];
    }

    @Override
    public void hook(LoadPackageParam lpparam) throws Throwable {
        if (lpparam.packageName.equals("cn.nubia.gameassist")) {
            String zfCls = "com.zte.gameassist.config.ZteFeature";
            XC_MethodHook returnTrue = new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (isDeviceFeaturesEnabled()) {
                        param.setResult(true);
                    }
                }
            };
            for (String m : ZTE_FEATURE_METHODS) {
                HookUtils.hookFirstMatchingMethod(
                    lpparam.classLoader, zfCls,
                    new String[]{m}, boolean.class, new Class<?>[0], false,
                    returnTrue
                );
            }
        } else if (lpparam.packageName.equals("cn.nubia.gamelauncher")) {
            String cpCls = "cn.nubia.gamelauncher.gamecontrolpanel.utils.ControlPanelFeatureHelper";
            XC_MethodHook returnBoxedTrue = new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (isDeviceFeaturesEnabled()) {
                        param.setResult(Boolean.TRUE);
                    }
                }
            };
            for (String m : CONTROL_PANEL_BOOL_OBJ_METHODS) {
                HookUtils.hookFirstMatchingMethod(
                    lpparam.classLoader, cpCls,
                    new String[]{m}, Boolean.class, new Class<?>[0], false,
                    returnBoxedTrue
                );
            }
        }
    }
}
