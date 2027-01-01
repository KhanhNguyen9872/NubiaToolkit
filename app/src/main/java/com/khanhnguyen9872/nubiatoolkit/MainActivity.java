package com.khanhnguyen9872.nubiatoolkit;

import android.app.Activity;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.content.Context;
import android.graphics.Color;
import android.widget.ImageView;
import java.io.File;
import java.util.Locale;

public class MainActivity extends Activity {
    
    private static final String PREF_NAME = "com.khanhnguyen9872.nubiatoolkit_preferences";
    private static final String KEY_GLOBAL_ENABLED = "pref_global_enabled";
    private static final String KEY_NOKILL_ENABLED = "pref_nokill_enabled";
    private static final String KEY_GLOBAL_MODE_ENABLED = "pref_global_mode_enabled";
    private static final String KEY_HIDE_ENERGY_CUBE = "pref_hide_energy_cube";
    private static final String KEY_SUPER_RESOLUTION = "pref_super_resolution_enabled";
    private static final String KEY_WATERMARK_LENGTH = "pref_watermark_length_enabled";
    private static final String KEY_SMALL_WINDOW = "pref_small_window_enabled";
    private static final String KEY_GYRO_SENSITIVITY = "pref_gyro_sensitivity_enabled";
    private static final String KEY_SHOULDER_TRIGGER = "pref_shoulder_trigger_enabled";
    private static final String KEY_ALL_PLUGINS = "pref_all_plugins_enabled";
    private static final String KEY_DIABLO_SUPER_RES = "pref_diablo_super_res_enabled";
    private static final String KEY_DEVICE_FEATURES = "pref_device_features_enabled";
    private static final String KEY_PLAY_MODE_UNLOCK = "pref_play_mode_unlock_enabled";
    private static final String KEY_TOUCH_DISPLAY_AUDIO = "pref_touch_display_audio_enabled";
    private static final String KEY_RAPID_FIRE_2X = "pref_rapid_fire_2x_enabled";
    private static final String KEY_GAMESPACE_LIMITS = "pref_gamespace_limits_enabled";
    private static final String KEY_MACRO_MOUSE_UNLOCK = "pref_macro_mouse_unlock_enabled";
    private static final String KEY_GAME_STRETCH = "pref_game_stretch_enabled";
    private static final String KEY_SPLIT_SCREEN_UNLOCK = "pref_split_screen_unlock_enabled";
    private static final String KEY_CAMERA_ZOOM_SLOMO = "pref_camera_zoom_slomo_enabled";
    private static final String KEY_CAMERA_LIVE_PHOTO = "pref_camera_live_photo_enabled";
    private static final String KEY_FACE_BRIGHTNESS = "pref_face_brightness_enabled";
    private static final String KEY_CUSTOM_MODE_FIX = "pref_custom_mode_fix_enabled";
    private static final String KEY_GAMESPACE_AUTOSYNC = "pref_gamespace_autosync_enabled";
    private static final String KEY_VOLUME_LOCK = "pref_volume_lock_enabled";
    private static final String KEY_ZRAM_24GB = "pref_zram_24gb_enabled";
    private static final String KEY_GYRO_MULTIPLIER = "pref_gyro_multiplier";
    private static final String KEY_RAPID_FIRE_MULTIPLIER = "pref_rapid_fire_multiplier";
    private static final String KEY_MOUSE_MULTIPLIER = "pref_mouse_multiplier";
    private static final String KEY_USE_ROOT = "pref_use_root";
    private static final String KEY_FORCE_STOP = "pref_force_stop_on_apply";
    
    private Switch switchGlobal;
    private Switch switchNoKill;
    private Switch switchGlobalMode;
    private Switch switchHideEnergyCube;
    private Switch switchSuperResolution;
    private Switch switchWatermarkLength;
    private Switch switchSmallWindow;
    private Switch switchGyroSensitivity;
    private Switch switchShoulderTrigger;
    private Switch switchAllPlugins;
    private Switch switchDiabloSuperRes;
    private Switch switchDeviceFeatures;
    private Switch switchPlayModeUnlock;
    private Switch switchTouchDisplayAudio;
    private Switch switchRapidFire2x;
    private Switch switchGameSpaceLimits;
    private Switch switchMacroMouseUnlock;
    private Switch switchGameStretch;
    private Switch switchSplitScreenUnlock;
    private Switch switchCameraZoomSlomo;
    private Switch switchCameraLivePhoto;
    private Switch switchFaceBrightness;
    private Switch switchCustomModeFix;
    private Switch switchGameSpaceAutoSync;
    private Switch switchVolumeLock;
    private Switch switchZram24gb;
    private View layoutGyroMult;
    private SeekBar seekGyroMult;
    private TextView textGyroMultVal;
    private View layoutRapidFireMult;
    private SeekBar seekRapidFireMult;
    private TextView textRapidFireMultVal;
    private View layoutMouseMult;
    private SeekBar seekMouseMult;
    private TextView textMouseMultVal;
    private TextView titleGameHelper;
    private TextView titleGameSpace;
    private TextView titleSystem;
    private TextView subtitleSystem;
    private TextView titleSettings;
    private TextView subtitleSettings;
    private TextView titleCamera;
    private TextView titleFace;
    private TextView titleMacro;
    private TextView subtitleMacro;
    private ImageView imgGameHelper;
    private ImageView imgGameSpace;
    private ImageView imgSystem;
    private ImageView imgSettings;
    private ImageView imgCamera;
    private ImageView imgFace;
    private ImageView imgMacro;
    private TextView descNoKill;
    private TextView descGlobalMode;
    private TextView descHideEnergyCube;
    private TextView descSuperResolution;
    private TextView descWatermarkLength;
    private TextView descSmallWindow;
    private TextView descGyroSensitivity;
    private TextView descShoulderTrigger;
    private TextView descAllPlugins;
    private TextView descDiabloSuperRes;
    private TextView descDeviceFeatures;
    private TextView descPlayModeUnlock;
    private TextView descTouchDisplayAudio;
    private TextView descRapidFire2x;
    private TextView descGameSpaceLimits;
    private TextView descMacroMouseUnlock;
    private TextView descGameStretch;
    private TextView descSplitScreenUnlock;
    private TextView descCameraZoomSlomo;
    private TextView descCameraLivePhoto;
    private TextView descFaceBrightness;
    private TextView descCustomModeFix;
    private TextView descGameSpaceAutoSync;
    private TextView descVolumeLock;
    private TextView descZram24gb;
    private TextView textStatus;
    private TextView textStatusHelper;
    private TextView textStatusSpace;
    private TextView textStatusSettings;
    private TextView textStatusCamera;
    private TextView textStatusFace;
    private TextView textStatusMacro;

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LocaleHelper.onAttach(newBase));
    }

    private String currentLang;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        // Store current lang to detect changes later
        currentLang = LocaleHelper.getLanguage(this);

        switchGlobal = findViewById(R.id.switch_global_enable);
        switchNoKill = findViewById(R.id.switch_feature_nokill);
        switchGlobalMode = findViewById(R.id.switch_feature_global_mode);
        switchHideEnergyCube = findViewById(R.id.switch_feature_hide_energy_cube);
        titleGameHelper = findViewById(R.id.title_category_game_helper);
        titleGameSpace = findViewById(R.id.title_category_game_space);
        titleSystem = findViewById(R.id.title_category_system);
        subtitleSystem = findViewById(R.id.subtitle_category_system);
        titleSettings = findViewById(R.id.title_category_settings);
        subtitleSettings = findViewById(R.id.subtitle_category_settings);
        titleCamera = findViewById(R.id.title_category_camera);
        titleFace = findViewById(R.id.title_category_face);
        titleMacro = findViewById(R.id.title_category_macro);
        subtitleMacro = findViewById(R.id.subtitle_category_macro);
        imgGameHelper = findViewById(R.id.img_category_game_helper);
        imgGameSpace = findViewById(R.id.img_category_game_space);
        imgSystem = findViewById(R.id.img_category_system);
        imgSettings = findViewById(R.id.img_category_settings);
        imgCamera = findViewById(R.id.img_category_camera);
        imgFace = findViewById(R.id.img_category_face);
        imgMacro = findViewById(R.id.img_category_macro);
        loadAppIcon(imgSystem, "android");
        loadAppIcon(imgSettings, "com.android.settings");
        loadAppIcon(imgCamera, "com.android.camera");
        loadAppIcon(imgFace, "com.zte.faceverify");
        loadAppIcon(imgMacro, "cn.nubia.keymapcenter", "com.zte.game.plugintrigger", "cn.nubia.gamehelpmodule");
        descNoKill = findViewById(R.id.desc_feature_nokill);
        descGlobalMode = findViewById(R.id.desc_feature_global_mode);
        descHideEnergyCube = findViewById(R.id.desc_feature_hide_energy_cube);
        descSuperResolution = findViewById(R.id.desc_feature_super_resolution);
        descWatermarkLength = findViewById(R.id.desc_feature_watermark_length);
        descSmallWindow = findViewById(R.id.desc_feature_small_window);
        descGyroSensitivity = findViewById(R.id.desc_feature_gyro_sensitivity);
        descShoulderTrigger = findViewById(R.id.desc_feature_shoulder_trigger);
        descAllPlugins = findViewById(R.id.desc_feature_all_plugins);
        descDiabloSuperRes = findViewById(R.id.desc_feature_diablo_super_res);
        descDeviceFeatures = findViewById(R.id.desc_feature_device_features);
        descPlayModeUnlock = findViewById(R.id.desc_feature_play_mode_unlock);
        descTouchDisplayAudio = findViewById(R.id.desc_feature_touch_display_audio);
        descRapidFire2x = findViewById(R.id.desc_feature_rapid_fire_2x);
        descGameSpaceLimits = findViewById(R.id.desc_feature_gamespace_limits);
        descMacroMouseUnlock = findViewById(R.id.desc_feature_macro_mouse_unlock);
        descGameStretch = findViewById(R.id.desc_feature_game_stretch);
        descSplitScreenUnlock = findViewById(R.id.desc_feature_split_screen_unlock);
        descCameraZoomSlomo = findViewById(R.id.desc_feature_camera_zoom_slomo);
        descCameraLivePhoto = findViewById(R.id.desc_feature_camera_live_photo);
        descFaceBrightness = findViewById(R.id.desc_feature_face_brightness);
        descCustomModeFix = findViewById(R.id.desc_feature_custom_mode_fix);
        descGameSpaceAutoSync = findViewById(R.id.desc_feature_gamespace_autosync);
        descVolumeLock = findViewById(R.id.desc_feature_volume_lock);
        descZram24gb = findViewById(R.id.desc_feature_zram_24gb);
        switchSuperResolution = findViewById(R.id.switch_feature_super_resolution);
        switchWatermarkLength = findViewById(R.id.switch_feature_watermark_length);
        switchSmallWindow = findViewById(R.id.switch_feature_small_window);
        switchGyroSensitivity = findViewById(R.id.switch_feature_gyro_sensitivity);
        switchShoulderTrigger = findViewById(R.id.switch_feature_shoulder_trigger);
        switchAllPlugins = findViewById(R.id.switch_feature_all_plugins);
        switchDiabloSuperRes = findViewById(R.id.switch_feature_diablo_super_res);
        switchDeviceFeatures = findViewById(R.id.switch_feature_device_features);
        switchPlayModeUnlock = findViewById(R.id.switch_feature_play_mode_unlock);
        switchTouchDisplayAudio = findViewById(R.id.switch_feature_touch_display_audio);
        switchRapidFire2x = findViewById(R.id.switch_feature_rapid_fire_2x);
        switchGameSpaceLimits = findViewById(R.id.switch_feature_gamespace_limits);
        switchMacroMouseUnlock = findViewById(R.id.switch_feature_macro_mouse_unlock);
        switchGameStretch = findViewById(R.id.switch_feature_game_stretch);
        switchSplitScreenUnlock = findViewById(R.id.switch_feature_split_screen_unlock);
        switchCameraZoomSlomo = findViewById(R.id.switch_feature_camera_zoom_slomo);
        switchCameraLivePhoto = findViewById(R.id.switch_feature_camera_live_photo);
        switchFaceBrightness = findViewById(R.id.switch_feature_face_brightness);
        switchCustomModeFix = findViewById(R.id.switch_feature_custom_mode_fix);
        switchGameSpaceAutoSync = findViewById(R.id.switch_feature_gamespace_autosync);
        switchVolumeLock = findViewById(R.id.switch_feature_volume_lock);
        switchZram24gb = findViewById(R.id.switch_feature_zram_24gb);
        layoutGyroMult = findViewById(R.id.layout_gyro_mult);
        seekGyroMult = findViewById(R.id.seekbar_gyro_mult);
        textGyroMultVal = findViewById(R.id.text_gyro_mult_value);
        layoutRapidFireMult = findViewById(R.id.layout_rapid_fire_mult);
        seekRapidFireMult = findViewById(R.id.seekbar_rapid_fire_mult);
        textRapidFireMultVal = findViewById(R.id.text_rapid_fire_mult_value);
        layoutMouseMult = findViewById(R.id.layout_mouse_mult);
        seekMouseMult = findViewById(R.id.seekbar_mouse_mult);
        textMouseMultVal = findViewById(R.id.text_mouse_mult_value);
        textStatus = findViewById(R.id.text_status);
        textStatusHelper = findViewById(R.id.text_status_helper);
        textStatusSpace = findViewById(R.id.text_status_space);
        textStatusSettings = findViewById(R.id.text_status_settings);
        textStatusCamera = findViewById(R.id.text_status_camera);
        textStatusFace = findViewById(R.id.text_status_face);
        textStatusMacro = findViewById(R.id.text_status_macro);
        
        final SharedPreferences prefs = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        fixPermissions();
        
        // Load state
        boolean isGlobalEnabled = prefs.getBoolean(KEY_GLOBAL_ENABLED, true);
        boolean isNoKillEnabled = prefs.getBoolean(KEY_NOKILL_ENABLED, true);
        boolean isGlobalModeEnabled = prefs.getBoolean(KEY_GLOBAL_MODE_ENABLED, false);
        boolean isHideEnergyCubeEnabled = prefs.getBoolean(KEY_HIDE_ENERGY_CUBE, false);
        boolean isSuperResolutionEnabled = prefs.getBoolean(KEY_SUPER_RESOLUTION, false);
        boolean isWatermarkLengthEnabled = prefs.getBoolean(KEY_WATERMARK_LENGTH, false);
        boolean isSmallWindowEnabled = prefs.getBoolean(KEY_SMALL_WINDOW, false);
        boolean isGyroSensitivityEnabled = prefs.getBoolean(KEY_GYRO_SENSITIVITY, false);
        boolean isShoulderTriggerEnabled = prefs.getBoolean(KEY_SHOULDER_TRIGGER, false);
        boolean isAllPluginsEnabled = prefs.getBoolean(KEY_ALL_PLUGINS, false);
        boolean isDiabloSuperResEnabled = prefs.getBoolean(KEY_DIABLO_SUPER_RES, false);
        boolean isDeviceFeaturesEnabled = prefs.getBoolean(KEY_DEVICE_FEATURES, false);
        boolean isPlayModeUnlockEnabled = prefs.getBoolean(KEY_PLAY_MODE_UNLOCK, false);
        boolean isTouchDisplayAudioEnabled = prefs.getBoolean(KEY_TOUCH_DISPLAY_AUDIO, false);
        boolean isRapidFire2xEnabled = prefs.getBoolean(KEY_RAPID_FIRE_2X, false);
        boolean isGameSpaceLimitsEnabled = prefs.getBoolean(KEY_GAMESPACE_LIMITS, false);
        boolean isMacroMouseUnlockEnabled = prefs.getBoolean(KEY_MACRO_MOUSE_UNLOCK, false);
        boolean isGameStretchEnabled = prefs.getBoolean(KEY_GAME_STRETCH, false);
        boolean isSplitScreenUnlockEnabled = prefs.getBoolean(KEY_SPLIT_SCREEN_UNLOCK, false);
        boolean isCameraZoomSlomoEnabled = prefs.getBoolean(KEY_CAMERA_ZOOM_SLOMO, false);
        boolean isCameraLivePhotoEnabled = prefs.getBoolean(KEY_CAMERA_LIVE_PHOTO, false);
        boolean isFaceBrightnessEnabled = prefs.getBoolean(KEY_FACE_BRIGHTNESS, false);
        boolean isCustomModeFixEnabled = prefs.getBoolean(KEY_CUSTOM_MODE_FIX, false);
        boolean isGameSpaceAutoSyncEnabled = prefs.getBoolean(KEY_GAMESPACE_AUTOSYNC, false);
        boolean isVolumeLockEnabled = prefs.getBoolean(KEY_VOLUME_LOCK, false);
        boolean isZram24gbEnabled = prefs.getBoolean(KEY_ZRAM_24GB, false);

        switchGlobal.setChecked(isGlobalEnabled);
        switchNoKill.setChecked(isNoKillEnabled);
        switchGlobalMode.setChecked(isGlobalModeEnabled);
        switchHideEnergyCube.setChecked(isHideEnergyCubeEnabled);
        switchSuperResolution.setChecked(isSuperResolutionEnabled);
        switchWatermarkLength.setChecked(isWatermarkLengthEnabled);
        switchSmallWindow.setChecked(isSmallWindowEnabled);
        switchGyroSensitivity.setChecked(isGyroSensitivityEnabled);
        switchShoulderTrigger.setChecked(isShoulderTriggerEnabled);
        switchAllPlugins.setChecked(isAllPluginsEnabled);
        switchDiabloSuperRes.setChecked(isDiabloSuperResEnabled);
        switchDeviceFeatures.setChecked(isDeviceFeaturesEnabled);
        switchPlayModeUnlock.setChecked(isPlayModeUnlockEnabled);
        switchTouchDisplayAudio.setChecked(isTouchDisplayAudioEnabled);
        switchRapidFire2x.setChecked(isRapidFire2xEnabled);
        switchGameSpaceLimits.setChecked(isGameSpaceLimitsEnabled);
        switchMacroMouseUnlock.setChecked(isMacroMouseUnlockEnabled);
        switchGameStretch.setChecked(isGameStretchEnabled);
        switchSplitScreenUnlock.setChecked(isSplitScreenUnlockEnabled);
        switchCameraZoomSlomo.setChecked(isCameraZoomSlomoEnabled);
        switchCameraLivePhoto.setChecked(isCameraLivePhotoEnabled);
        switchFaceBrightness.setChecked(isFaceBrightnessEnabled);
        switchCustomModeFix.setChecked(isCustomModeFixEnabled);
        switchGameSpaceAutoSync.setChecked(isGameSpaceAutoSyncEnabled);
        switchVolumeLock.setChecked(isVolumeLockEnabled);
        switchZram24gb.setChecked(isZram24gbEnabled);

        setupMultiplierSeekBar(seekGyroMult, textGyroMultVal, prefs, KEY_GYRO_MULTIPLIER, 1.0f);
        setupMultiplierSeekBar(seekRapidFireMult, textRapidFireMultVal, prefs, KEY_RAPID_FIRE_MULTIPLIER, 2.0f);
        setupMultiplierSeekBar(seekMouseMult, textMouseMultVal, prefs, KEY_MOUSE_MULTIPLIER, 2.0f);
        
        // Apply initial visual state
        updateFeatureState(isGlobalEnabled);

        // Global Toggle Listener
        switchGlobal.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_GLOBAL_ENABLED, isChecked).apply();
            fixPermissions();
            updateFeatureState(isChecked);
            forceStopPackages(R.string.msg_force_stop_both, R.string.msg_reminder_force_stop_both, "cn.nubia.gameassist", "cn.nubia.gamelauncher");
        });

        // Feature Toggle Listener
        switchNoKill.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_NOKILL_ENABLED, isChecked).apply();
            fixPermissions();
            forceStopPackage("cn.nubia.gameassist", R.string.msg_force_stop_helper, R.string.msg_reminder_force_stop_helper);
        });

        switchGlobalMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_GLOBAL_MODE_ENABLED, isChecked).apply();
            fixPermissions();
            forceStopPackage("cn.nubia.gameassist", R.string.msg_force_stop_helper, R.string.msg_reminder_force_stop_helper);
        });

        switchHideEnergyCube.setOnCheckedChangeListener((buttonView, isChecked) -> {
            SharedPreferences.Editor editor = prefs.edit();
            editor.putBoolean(KEY_HIDE_ENERGY_CUBE, isChecked);
            if (isChecked) {
                // Auto-enable Prevent Cleanup (No Kill)
                editor.putBoolean(KEY_NOKILL_ENABLED, true);
                if (switchNoKill != null) switchNoKill.setChecked(true);
            }
            editor.apply();
            
            fixPermissions();
            // Update UI to reflect locked state
            updateFeatureState(switchGlobal.isChecked());
            forceStopPackage("cn.nubia.gameassist", R.string.msg_force_stop_helper, R.string.msg_reminder_force_stop_helper);
        });

        switchSuperResolution.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_SUPER_RESOLUTION, isChecked).apply();
            fixPermissions();
            forceStopPackages(R.string.msg_force_stop_both, R.string.msg_reminder_force_stop_both, "cn.nubia.gameassist", "cn.nubia.gamelauncher");
        });

        switchWatermarkLength.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_WATERMARK_LENGTH, isChecked).apply();
            fixPermissions();
            forceStopPackage("cn.nubia.gamelauncher", R.string.msg_force_stop_space, R.string.msg_reminder_force_stop_space);
        });

        switchSmallWindow.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_SMALL_WINDOW, isChecked).apply();
            fixPermissions();
            forceStopPackage("cn.nubia.gameassist", R.string.msg_force_stop_helper, R.string.msg_reminder_force_stop_helper);
        });

        switchGyroSensitivity.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_GYRO_SENSITIVITY, isChecked).apply();
            fixPermissions();
            forceStopPackage("cn.nubia.gamelauncher", R.string.msg_force_stop_space, R.string.msg_reminder_force_stop_space);
        });

        switchShoulderTrigger.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_SHOULDER_TRIGGER, isChecked).apply();
            fixPermissions();
            forceStopPackages(R.string.msg_force_stop_both, R.string.msg_reminder_force_stop_both, "cn.nubia.gameassist", "cn.nubia.gamelauncher");
        });

        switchAllPlugins.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_ALL_PLUGINS, isChecked).apply();
            fixPermissions();
            forceStopPackages(R.string.msg_force_stop_both, R.string.msg_reminder_force_stop_both, "cn.nubia.gameassist", "cn.nubia.gamelauncher");
        });

        switchDiabloSuperRes.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_DIABLO_SUPER_RES, isChecked).apply();
            fixPermissions();
            forceStopPackage("cn.nubia.gameassist", R.string.msg_force_stop_helper, R.string.msg_reminder_force_stop_helper);
        });

        switchDeviceFeatures.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_DEVICE_FEATURES, isChecked).apply();
            fixPermissions();
            forceStopPackages(R.string.msg_force_stop_both, R.string.msg_reminder_force_stop_both, "cn.nubia.gameassist", "cn.nubia.gamelauncher");
        });

        switchPlayModeUnlock.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_PLAY_MODE_UNLOCK, isChecked).apply();
            fixPermissions();
            forceStopPackages(R.string.msg_force_stop_both, R.string.msg_reminder_force_stop_both, "cn.nubia.gameassist", "cn.nubia.gamelauncher");
        });

        switchTouchDisplayAudio.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_TOUCH_DISPLAY_AUDIO, isChecked).apply();
            fixPermissions();
            forceStopPackage("cn.nubia.gamelauncher", R.string.msg_force_stop_space, R.string.msg_reminder_force_stop_space);
        });

        switchRapidFire2x.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_RAPID_FIRE_2X, isChecked).apply();
            fixPermissions();
            forceStopPackage("cn.nubia.gamelauncher", R.string.msg_force_stop_space, R.string.msg_reminder_force_stop_space);
        });

        switchGameSpaceLimits.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_GAMESPACE_LIMITS, isChecked).apply();
            fixPermissions();
            forceStopPackage("cn.nubia.gamelauncher", R.string.msg_force_stop_space, R.string.msg_reminder_force_stop_space);
        });

        switchMacroMouseUnlock.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_MACRO_MOUSE_UNLOCK, isChecked).apply();
            fixPermissions();
            forceStopPackages(R.string.msg_force_stop_both, R.string.msg_reminder_force_stop_both,
                "cn.nubia.keymapcenter", "com.zte.game.plugintrigger", "cn.nubia.gamehelpmodule");
        });

        switchGameStretch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_GAME_STRETCH, isChecked).apply();
            fixPermissions();
            forceStopPackage("cn.nubia.gameassist", R.string.msg_system_scope_hint, R.string.msg_system_scope_hint);
        });

        switchSplitScreenUnlock.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_SPLIT_SCREEN_UNLOCK, isChecked).apply();
            fixPermissions();
            android.widget.Toast.makeText(MainActivity.this, R.string.msg_system_scope_hint, android.widget.Toast.LENGTH_LONG).show();
        });

        switchCameraZoomSlomo.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_CAMERA_ZOOM_SLOMO, isChecked).apply();
            fixPermissions();
            forceStopPackage("com.android.camera", R.string.msg_force_stop_camera, R.string.msg_reminder_force_stop_camera);
        });

        switchCameraLivePhoto.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_CAMERA_LIVE_PHOTO, isChecked).apply();
            fixPermissions();
            forceStopPackage("com.android.camera", R.string.msg_force_stop_camera, R.string.msg_reminder_force_stop_camera);
        });

        switchFaceBrightness.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_FACE_BRIGHTNESS, isChecked).apply();
            fixPermissions();
            forceStopPackage("com.zte.faceverify", R.string.msg_force_stop_face, R.string.msg_reminder_force_stop_face);
        });

        switchCustomModeFix.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_CUSTOM_MODE_FIX, isChecked).apply();
            fixPermissions();
            forceStopPackages(R.string.msg_force_stop_both, R.string.msg_reminder_force_stop_both, "cn.nubia.gameassist", "cn.nubia.gamelauncher");
        });

        switchGameSpaceAutoSync.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_GAMESPACE_AUTOSYNC, isChecked).apply();
            fixPermissions();
            forceStopPackage("cn.nubia.gamelauncher", R.string.msg_force_stop_space, R.string.msg_reminder_force_stop_space);
        });

        switchVolumeLock.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_VOLUME_LOCK, isChecked).apply();
            fixPermissions();
            android.widget.Toast.makeText(MainActivity.this, R.string.msg_system_scope_hint, android.widget.Toast.LENGTH_LONG).show();
        });

        switchZram24gb.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_ZRAM_24GB, isChecked).apply();
            fixPermissions();
            forceStopPackage("com.android.settings", R.string.msg_force_stop_settings, R.string.msg_reminder_force_stop_settings);
        });

        findViewById(R.id.btn_settings).setOnClickListener(v -> {
            startActivity(new android.content.Intent(MainActivity.this, SettingsActivity.class));
        });

        checkStatus();
        UpdateChecker.checkForUpdate(this, false);
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Check if language changed while we were away (e.g. in Settings)
        String newLang = LocaleHelper.getLanguage(this);
        if (!newLang.equals(currentLang)) {
            recreate();
            return;
        }
        checkStatus(); 
    }

    private void forceStopPackage(String packageName, int successMsgResId, int reminderMsgResId) {
        forceStopPackages(successMsgResId, reminderMsgResId, packageName);
    }

    private void forceStopPackages(int successMsgResId, int reminderMsgResId, String... packageNames) {
        new Thread(() -> {
            try {
                SharedPreferences prefs = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
                boolean useRoot = prefs.getBoolean(KEY_USE_ROOT, false);
                boolean forceStop = prefs.getBoolean(KEY_FORCE_STOP, false);

                if (useRoot && forceStop) {
                    // Force stop is enabled - automatically stop apps
                    for (String pkg : packageNames) {
                        Process p = Runtime.getRuntime().exec(new String[]{"su", "-c", "am force-stop " + pkg});
                        p.waitFor();
                    }
                    runOnUiThread(() -> {
                        android.widget.Toast.makeText(MainActivity.this, 
                            successMsgResId, 
                            android.widget.Toast.LENGTH_SHORT).show();
                    });
                } else {
                    // Force stop is disabled - show reminder toast
                    runOnUiThread(() -> {
                        android.widget.Toast.makeText(MainActivity.this, 
                            reminderMsgResId, 
                            android.widget.Toast.LENGTH_LONG).show();
                    });
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void updateHelperGroup(boolean globalActive, boolean categoryActive) {
        boolean active = globalActive && categoryActive;
        float alpha = active ? 1.0f : 0.4f;

        if (switchNoKill != null) {
            // Check if Energy Cube is hidden - if so, lock No Kill to enabled
            boolean hideEnergyCube = switchHideEnergyCube != null && switchHideEnergyCube.isChecked();
            if (active && hideEnergyCube) {
                switchNoKill.setEnabled(false); // Disable interaction
                switchNoKill.setAlpha(0.5f);    // Grey out to indicate sealed state
            } else {
                switchNoKill.setEnabled(active);
                switchNoKill.setAlpha(alpha);
            }
        }
        if (switchGlobalMode != null) {
            switchGlobalMode.setEnabled(active);
            switchGlobalMode.setAlpha(alpha);
        }
        if (switchHideEnergyCube != null) {
            switchHideEnergyCube.setEnabled(active);
            switchHideEnergyCube.setAlpha(alpha);
        }
        if (switchSuperResolution != null) {
            switchSuperResolution.setEnabled(active);
            switchSuperResolution.setAlpha(alpha);
        }
        if (switchSmallWindow != null) {
            switchSmallWindow.setEnabled(active);
            switchSmallWindow.setAlpha(alpha);
        }
        if (switchAllPlugins != null) {
            switchAllPlugins.setEnabled(active);
            switchAllPlugins.setAlpha(alpha);
        }
        if (switchDiabloSuperRes != null) {
            switchDiabloSuperRes.setEnabled(active);
            switchDiabloSuperRes.setAlpha(alpha);
        }
        if (switchDeviceFeatures != null) {
            switchDeviceFeatures.setEnabled(active);
            switchDeviceFeatures.setAlpha(alpha);
        }
        if (switchCustomModeFix != null) {
            switchCustomModeFix.setEnabled(active);
            switchCustomModeFix.setAlpha(alpha);
        }
        
        if (titleGameHelper != null) titleGameHelper.setAlpha(alpha);
        if (imgGameHelper != null) imgGameHelper.setAlpha(alpha);
        if (descNoKill != null) descNoKill.setAlpha(alpha);
        if (descGlobalMode != null) descGlobalMode.setAlpha(alpha);
        if (descHideEnergyCube != null) descHideEnergyCube.setAlpha(alpha);
        if (descSuperResolution != null) descSuperResolution.setAlpha(alpha);
        if (descSmallWindow != null) descSmallWindow.setAlpha(alpha);
        if (descAllPlugins != null) descAllPlugins.setAlpha(alpha);
        if (descDiabloSuperRes != null) descDiabloSuperRes.setAlpha(alpha);
        if (descDeviceFeatures != null) descDeviceFeatures.setAlpha(alpha);
        if (descCustomModeFix != null) descCustomModeFix.setAlpha(alpha);
    }

    private void updateSpaceGroup(boolean globalActive, boolean categoryActive) {
        boolean active = globalActive && categoryActive;
        float alpha = active ? 1.0f : 0.4f;

        if (switchWatermarkLength != null) {
            switchWatermarkLength.setEnabled(active);
            switchWatermarkLength.setAlpha(alpha);
        }
        if (switchGyroSensitivity != null) {
            switchGyroSensitivity.setEnabled(active);
            switchGyroSensitivity.setAlpha(alpha);
        }
        if (switchShoulderTrigger != null) {
            switchShoulderTrigger.setEnabled(active);
            switchShoulderTrigger.setAlpha(alpha);
        }
        if (switchPlayModeUnlock != null) {
            switchPlayModeUnlock.setEnabled(active);
            switchPlayModeUnlock.setAlpha(alpha);
        }
        if (switchTouchDisplayAudio != null) {
            switchTouchDisplayAudio.setEnabled(active);
            switchTouchDisplayAudio.setAlpha(alpha);
        }
        if (switchRapidFire2x != null) {
            switchRapidFire2x.setEnabled(active);
            switchRapidFire2x.setAlpha(alpha);
        }
        if (switchGameSpaceLimits != null) {
            switchGameSpaceLimits.setEnabled(active);
            switchGameSpaceLimits.setAlpha(alpha);
        }
        if (switchGameSpaceAutoSync != null) {
            switchGameSpaceAutoSync.setEnabled(active);
            switchGameSpaceAutoSync.setAlpha(alpha);
        }
        if (seekGyroMult != null) seekGyroMult.setEnabled(active);
        if (layoutGyroMult != null) layoutGyroMult.setAlpha(alpha);
        if (seekRapidFireMult != null) seekRapidFireMult.setEnabled(active);
        if (layoutRapidFireMult != null) layoutRapidFireMult.setAlpha(alpha);
        
        if (titleGameSpace != null) titleGameSpace.setAlpha(alpha);
        if (imgGameSpace != null) imgGameSpace.setAlpha(alpha);
        if (descWatermarkLength != null) descWatermarkLength.setAlpha(alpha);
        if (descGyroSensitivity != null) descGyroSensitivity.setAlpha(alpha);
        if (descShoulderTrigger != null) descShoulderTrigger.setAlpha(alpha);
        if (descPlayModeUnlock != null) descPlayModeUnlock.setAlpha(alpha);
        if (descTouchDisplayAudio != null) descTouchDisplayAudio.setAlpha(alpha);
        if (descRapidFire2x != null) descRapidFire2x.setAlpha(alpha);
        if (descGameSpaceLimits != null) descGameSpaceLimits.setAlpha(alpha);
        if (descGameSpaceAutoSync != null) descGameSpaceAutoSync.setAlpha(alpha);
    }

    private void loadAppIcon(ImageView view, String... packageNames) {
        if (view == null || packageNames == null) return;
        PackageManager pm = getPackageManager();
        for (String pkg : packageNames) {
            try {
                android.graphics.drawable.Drawable icon = pm.getApplicationIcon(pkg);
                if (icon != null) {
                    view.setImageDrawable(icon);
                    return;
                }
            } catch (Exception ignored) {
            }
        }
    }

    private void setupMultiplierSeekBar(SeekBar sb, final TextView valTv, final SharedPreferences prefs, final String key, float defaultVal) {
        if (sb == null || valTv == null) return;
        float saved = prefs.getFloat(key, defaultVal);
        int initProg = Math.max(0, Math.min(8, Math.round((saved - 1.0f) * 2.0f)));
        sb.setMax(8);
        sb.setProgress(initProg);
        valTv.setText(String.format(Locale.US, "%.1fx", 1.0f + initProg * 0.5f));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                valTv.setText(String.format(Locale.US, "%.1fx", 1.0f + progress * 0.5f));
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                float mult = 1.0f + seekBar.getProgress() * 0.5f;
                prefs.edit().putFloat(key, mult).apply();
                fixPermissions();
            }
        });
    }

    private void updateSystemGroup(boolean globalActive) {
        float alpha = globalActive ? 1.0f : 0.4f;
        if (switchGameStretch != null) { switchGameStretch.setEnabled(globalActive); switchGameStretch.setAlpha(alpha); }
        if (switchSplitScreenUnlock != null) { switchSplitScreenUnlock.setEnabled(globalActive); switchSplitScreenUnlock.setAlpha(alpha); }
        if (switchVolumeLock != null) { switchVolumeLock.setEnabled(globalActive); switchVolumeLock.setAlpha(alpha); }
        if (titleSystem != null) titleSystem.setAlpha(alpha);
        if (subtitleSystem != null) subtitleSystem.setAlpha(alpha);
        if (imgSystem != null) imgSystem.setAlpha(alpha);
        if (descGameStretch != null) descGameStretch.setAlpha(alpha);
        if (descSplitScreenUnlock != null) descSplitScreenUnlock.setAlpha(alpha);
        if (descVolumeLock != null) descVolumeLock.setAlpha(alpha);
    }

    private void updateSettingsGroup(boolean globalActive, boolean categoryActive) {
        boolean active = globalActive && categoryActive;
        float alpha = active ? 1.0f : 0.4f;
        if (switchZram24gb != null) { switchZram24gb.setEnabled(active); switchZram24gb.setAlpha(alpha); }
        if (titleSettings != null) titleSettings.setAlpha(alpha);
        if (subtitleSettings != null) subtitleSettings.setAlpha(alpha);
        if (imgSettings != null) imgSettings.setAlpha(alpha);
        if (descZram24gb != null) descZram24gb.setAlpha(alpha);
    }

    private void updateCameraGroup(boolean globalActive, boolean categoryActive) {
        boolean active = globalActive && categoryActive;
        float alpha = active ? 1.0f : 0.4f;
        if (switchCameraZoomSlomo != null) { switchCameraZoomSlomo.setEnabled(active); switchCameraZoomSlomo.setAlpha(alpha); }
        if (switchCameraLivePhoto != null) { switchCameraLivePhoto.setEnabled(active); switchCameraLivePhoto.setAlpha(alpha); }
        if (titleCamera != null) titleCamera.setAlpha(alpha);
        if (imgCamera != null) imgCamera.setAlpha(alpha);
        if (descCameraZoomSlomo != null) descCameraZoomSlomo.setAlpha(alpha);
        if (descCameraLivePhoto != null) descCameraLivePhoto.setAlpha(alpha);
    }

    private void updateFaceGroup(boolean globalActive, boolean categoryActive) {
        boolean active = globalActive && categoryActive;
        float alpha = active ? 1.0f : 0.4f;
        if (switchFaceBrightness != null) { switchFaceBrightness.setEnabled(active); switchFaceBrightness.setAlpha(alpha); }
        if (titleFace != null) titleFace.setAlpha(alpha);
        if (imgFace != null) imgFace.setAlpha(alpha);
        if (descFaceBrightness != null) descFaceBrightness.setAlpha(alpha);
    }

    private void updateMacroGroup(boolean globalActive, boolean categoryActive) {
        boolean active = globalActive && categoryActive;
        float alpha = active ? 1.0f : 0.4f;
        if (switchMacroMouseUnlock != null) { switchMacroMouseUnlock.setEnabled(active); switchMacroMouseUnlock.setAlpha(alpha); }
        if (seekMouseMult != null) seekMouseMult.setEnabled(active);
        if (layoutMouseMult != null) layoutMouseMult.setAlpha(alpha);
        if (titleMacro != null) titleMacro.setAlpha(alpha);
        if (subtitleMacro != null) subtitleMacro.setAlpha(alpha);
        if (imgMacro != null) imgMacro.setAlpha(alpha);
        if (descMacroMouseUnlock != null) descMacroMouseUnlock.setAlpha(alpha);
    }

    private void updateFeatureState(boolean isEnabled) {
        checkStatus();
    }
    
    // Standard check for toolkit hook
    public boolean isModuleActive() {
        return false;
    }

    // Granular checks (can be hooked to return true if module is active for these apps)
    public boolean isHelperActive() {
        return isModuleActive(); 
    }

    public boolean isSpaceActive() {
        return isModuleActive();
    }

    private void checkStatus() {
        boolean isXposedActive = isModuleActive();
        boolean isHelperActive = isHelperActive();
        boolean isSpaceActive = isSpaceActive();

        boolean isHelperInstalled = false;
        boolean isHelperEnabled = false;
        try {
            android.content.pm.PackageInfo pi = getPackageManager().getPackageInfo("cn.nubia.gameassist", 0);
            isHelperInstalled = true;
            isHelperEnabled = pi.applicationInfo.enabled;
        } catch (android.content.pm.PackageManager.NameNotFoundException ignored) {}

        boolean isSpaceInstalled = false;
        boolean isSpaceEnabled = false;
        try {
            android.content.pm.PackageInfo pi = getPackageManager().getPackageInfo("cn.nubia.gamelauncher", 0);
            isSpaceInstalled = true;
            isSpaceEnabled = pi.applicationInfo.enabled;
        } catch (android.content.pm.PackageManager.NameNotFoundException ignored) {}

        // Reset visibility
        if (textStatus != null) textStatus.setVisibility(View.GONE);
        if (textStatusHelper != null) textStatusHelper.setVisibility(View.GONE);
        if (textStatusSpace != null) textStatusSpace.setVisibility(View.GONE);
        if (textStatusSettings != null) textStatusSettings.setVisibility(View.GONE);
        if (textStatusCamera != null) textStatusCamera.setVisibility(View.GONE);
        if (textStatusFace != null) textStatusFace.setVisibility(View.GONE);
        if (textStatusMacro != null) textStatusMacro.setVisibility(View.GONE);

        if (!isXposedActive) {
            if (textStatus != null) {
                textStatus.setVisibility(View.VISIBLE);
                textStatus.setText(getString(R.string.status_error_xposed) + "\n" + getString(R.string.status_hint_xposed));
            }
            switchGlobal.setEnabled(false);
            switchGlobal.setAlpha(0.5f);
            updateHelperGroup(false, false);
            updateSpaceGroup(false, false);
            updateSystemGroup(false);
            updateSettingsGroup(false, false);
            updateCameraGroup(false, false);
            updateFaceGroup(false, false);
            updateMacroGroup(false, false);
            return;
        }

        switchGlobal.setEnabled(true);
        switchGlobal.setAlpha(1.0f);
        boolean globalChecked = switchGlobal.isChecked();

        // Check Helper Group
        boolean helperValid = isHelperActive && isHelperInstalled && isHelperEnabled;
        if (!helperValid && textStatusHelper != null) {
            textStatusHelper.setVisibility(View.VISIBLE);
            if (!isHelperInstalled) textStatusHelper.setText(R.string.status_error_pkg_missing);
            else if (!isHelperEnabled) textStatusHelper.setText(R.string.status_error_pkg_disabled);
            else textStatusHelper.setText(R.string.status_error_xposed);
        }
        updateHelperGroup(globalChecked, helperValid);

        // Check Space Group
        boolean spaceValid = isSpaceActive && isSpaceInstalled && isSpaceEnabled;
        if (!spaceValid && textStatusSpace != null) {
            textStatusSpace.setVisibility(View.VISIBLE);
            if (!isSpaceInstalled) textStatusSpace.setText(R.string.status_error_space_pkg_missing);
            else if (!isSpaceEnabled) textStatusSpace.setText(R.string.status_error_space_pkg_disabled);
            else textStatusSpace.setText(R.string.status_error_xposed);
        }
        updateSpaceGroup(globalChecked, spaceValid);

        // System Framework Group
        updateSystemGroup(globalChecked);

        // Android Settings Group
        boolean isSettingsInstalled = false, isSettingsEnabled = false;
        try {
            android.content.pm.PackageInfo pi = getPackageManager().getPackageInfo("com.android.settings", 0);
            isSettingsInstalled = true;
            isSettingsEnabled = pi.applicationInfo.enabled;
        } catch (PackageManager.NameNotFoundException ignored) {}
        boolean settingsValid = isSettingsInstalled && isSettingsEnabled;
        if (!settingsValid && textStatusSettings != null) {
            textStatusSettings.setVisibility(View.VISIBLE);
            textStatusSettings.setText(!isSettingsInstalled ? R.string.status_error_settings_missing : R.string.status_error_settings_disabled);
        }
        updateSettingsGroup(globalChecked, settingsValid);

        // Camera Group
        boolean isCameraInstalled = false, isCameraEnabled = false;
        try {
            android.content.pm.PackageInfo pi = getPackageManager().getPackageInfo("com.android.camera", 0);
            isCameraInstalled = true;
            isCameraEnabled = pi.applicationInfo.enabled;
        } catch (PackageManager.NameNotFoundException ignored) {}
        boolean cameraValid = isCameraInstalled && isCameraEnabled;
        if (!cameraValid && textStatusCamera != null) {
            textStatusCamera.setVisibility(View.VISIBLE);
            textStatusCamera.setText(!isCameraInstalled ? R.string.status_error_camera_missing : R.string.status_error_camera_disabled);
        }
        updateCameraGroup(globalChecked, cameraValid);

        // Face Unlock Group
        boolean isFaceInstalled = false, isFaceEnabled = false;
        try {
            android.content.pm.PackageInfo pi = getPackageManager().getPackageInfo("com.zte.faceverify", 0);
            isFaceInstalled = true;
            isFaceEnabled = pi.applicationInfo.enabled;
        } catch (PackageManager.NameNotFoundException ignored) {}
        boolean faceValid = isFaceInstalled && isFaceEnabled;
        if (!faceValid && textStatusFace != null) {
            textStatusFace.setVisibility(View.VISIBLE);
            textStatusFace.setText(!isFaceInstalled ? R.string.status_error_face_missing : R.string.status_error_face_disabled);
        }
        updateFaceGroup(globalChecked, faceValid);

        // KeyMapCenter / PluginTrigger / GameHelpModule Group (valid if at least one is installed & enabled)
        boolean anyMacroInstalled = false, anyMacroEnabled = false;
        for (String pkg : new String[]{"cn.nubia.keymapcenter", "com.zte.game.plugintrigger", "cn.nubia.gamehelpmodule"}) {
            try {
                android.content.pm.PackageInfo pi = getPackageManager().getPackageInfo(pkg, 0);
                anyMacroInstalled = true;
                if (pi.applicationInfo.enabled) anyMacroEnabled = true;
            } catch (PackageManager.NameNotFoundException ignored) {}
        }
        boolean macroValid = anyMacroInstalled && anyMacroEnabled;
        if (!macroValid && textStatusMacro != null) {
            textStatusMacro.setVisibility(View.VISIBLE);
            textStatusMacro.setText(!anyMacroInstalled ? R.string.status_error_macro_missing : R.string.status_error_macro_disabled);
        }
        updateMacroGroup(globalChecked, macroValid);
    }

    private void fixPermissions() {
        try {
            File prefsFile = new File(getDataDir(), "shared_prefs/" + PREF_NAME + ".xml");
            File prefsDir = prefsFile.getParentFile();

            if (prefsFile.exists()) {
                // Allow world read
                prefsFile.setReadable(true, false);
                // Try shell command for broader access (chmod 664)
                Runtime.getRuntime().exec(new String[]{"chmod", "664", prefsFile.getAbsolutePath()});
            }
            
            if (prefsDir.exists()) {
                // Ensure directory is traversable (chmod 771)
                prefsDir.setExecutable(true, false);
                prefsDir.setReadable(true, false);
                Runtime.getRuntime().exec(new String[]{"chmod", "771", prefsDir.getAbsolutePath()});
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
