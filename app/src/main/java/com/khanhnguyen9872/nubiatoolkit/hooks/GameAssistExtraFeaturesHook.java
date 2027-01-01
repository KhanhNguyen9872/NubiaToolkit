package com.khanhnguyen9872.nubiatoolkit.hooks;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * Unlocks the remaining hidden feature flags in com.zte.gameassist.config.ZteFeature:
 * - Data Panel, Host Performance Monitor, Host Freeform, Expand Projection, Window Reply.
 * - Game Note, Random Record (replay), Audio Vibrate, 3D Touch Panel, X-Gravity Learned Actions.
 * - Bypass Charge Separation, Charge Separation, Liquid Cooling UI.
 * - AI Chat / Abroad, AI Translation, Game Voice Assist, Game Prediction, Strategy Station.
 *
 * Verified directly on NX769J GameAssist.apk (v16.5, REDMAGIC OS 11).
 */
public class GameAssistExtraFeaturesHook extends BaseHook {

    private static final String[] EXTRA_ZTE_FEATURES = {
        "isSupportDataPanelInPlugin",
        "isSupportHostPerformanceMonitor",
        "isSupportHostFreeform",
        "supportExpandProjection",
        "isSupportCardModeInPlugin",
        "isSupportChatAssistInPlugin",
        "isSupportGameNote",
        "isSupportGameRandomRecord",
        "supportWindowReply",
        "isSupportAudioVibrate",
        "isSupport3DTouchPanel",
        "isSupportLearnedActionForXGravity",
        "supportBypassChargeSeparation",
        "supportChargeSeparation",
        "supportLiquidCooling",
        "isSupportAIChat",
        "isSupportAIChatAbroad",
        "isSupportAITranslation",
        "isSupportGameVoiceAssist",
        "isSupportGamePrediction",
        "isSupportStrategyStation"
    };

    @Override
    public boolean shouldHook(LoadPackageParam lpparam) {
        return lpparam.packageName.equals("cn.nubia.gameassist");
    }

    private boolean isEnabled() {
        return HookUtils.isFlagEnabled(HookUtils.getSettings(), 34);
    }

    @Override
    public void hook(LoadPackageParam lpparam) throws Throwable {
        try {
            Class<?> cls = XposedHelpers.findClassIfExists(
                    "com.zte.gameassist.config.ZteFeature", lpparam.classLoader);
            if (cls == null) return;

            XC_MethodHook retTrue = new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (isEnabled()) param.setResult(true);
                }
            };
            for (String m : EXTRA_ZTE_FEATURES) {
                try {
                    XposedBridge.hookAllMethods(cls, m, retTrue);
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable t) {
            XposedBridge.log("NubiaToolkit: GameAssistExtraFeaturesHook failed: " + t.getMessage());
        }
    }
}
