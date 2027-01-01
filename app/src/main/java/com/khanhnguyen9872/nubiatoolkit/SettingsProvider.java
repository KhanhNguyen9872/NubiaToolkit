package com.khanhnguyen9872.nubiatoolkit;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.content.Context;

public class SettingsProvider extends ContentProvider {

    public static final String AUTHORITY = "com.khanhnguyen9872.nubiatoolkit.provider";
    public static final Uri CONTENT_URI = Uri.parse("content://" + AUTHORITY + "/settings");
    public static final String KEY_GLOBAL = "pref_global_enabled";
    public static final String KEY_NOKILL = "pref_nokill_enabled";
    public static final String KEY_SHOW_TOAST = "pref_show_toasts";
    public static final String KEY_GLOBAL_MODE = "pref_global_mode_enabled";
    public static final String KEY_HIDE_ENERGY_CUBE = "pref_hide_energy_cube";
    public static final String KEY_SUPER_RESOLUTION = "pref_super_resolution_enabled";
    public static final String KEY_WATERMARK_LENGTH = "pref_watermark_length_enabled";
    public static final String KEY_SMALL_WINDOW = "pref_small_window_enabled";
    public static final String KEY_GYRO_SENSITIVITY = "pref_gyro_sensitivity_enabled";
    public static final String KEY_SHOULDER_TRIGGER = "pref_shoulder_trigger_enabled";
    public static final String KEY_ALL_PLUGINS = "pref_all_plugins_enabled";
    public static final String KEY_DIABLO_SUPER_RES = "pref_diablo_super_res_enabled";
    public static final String KEY_DEVICE_FEATURES = "pref_device_features_enabled";
    public static final String KEY_PLAY_MODE_UNLOCK = "pref_play_mode_unlock_enabled";
    public static final String KEY_TOUCH_DISPLAY_AUDIO = "pref_touch_display_audio_enabled";
    public static final String KEY_RAPID_FIRE_2X = "pref_rapid_fire_2x_enabled";
    public static final String KEY_GAMESPACE_LIMITS = "pref_gamespace_limits_enabled";
    public static final String KEY_MACRO_MOUSE_UNLOCK = "pref_macro_mouse_unlock_enabled";
    public static final String KEY_GAME_STRETCH = "pref_game_stretch_enabled";
    public static final String KEY_SPLIT_SCREEN_UNLOCK = "pref_split_screen_unlock_enabled";
    public static final String KEY_CAMERA_ZOOM_SLOMO = "pref_camera_zoom_slomo_enabled";
    public static final String KEY_CAMERA_LIVE_PHOTO = "pref_camera_live_photo_enabled";
    public static final String KEY_FACE_BRIGHTNESS = "pref_face_brightness_enabled";
    public static final String KEY_CUSTOM_MODE_FIX = "pref_custom_mode_fix_enabled";
    public static final String KEY_GAMESPACE_AUTOSYNC = "pref_gamespace_autosync_enabled";
    public static final String KEY_VOLUME_LOCK = "pref_volume_lock_enabled";
    public static final String KEY_ZRAM_24GB = "pref_zram_24gb_enabled";
    public static final String KEY_GYRO_MULTIPLIER = "pref_gyro_multiplier";
    public static final String KEY_RAPID_FIRE_MULTIPLIER = "pref_rapid_fire_multiplier";
    public static final String KEY_MOUSE_MULTIPLIER = "pref_mouse_multiplier";
    public static final String KEY_LANGUAGE = "pref_language";
    private static final String PREF_NAME = "com.khanhnguyen9872.nubiatoolkit_preferences";

    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        MatrixCursor cursor = new MatrixCursor(new String[]{
            KEY_GLOBAL, KEY_NOKILL, KEY_SHOW_TOAST, KEY_LANGUAGE,
            KEY_GLOBAL_MODE, KEY_HIDE_ENERGY_CUBE, KEY_SUPER_RESOLUTION,
            KEY_WATERMARK_LENGTH, KEY_SMALL_WINDOW, KEY_GYRO_SENSITIVITY, KEY_SHOULDER_TRIGGER,
            KEY_ALL_PLUGINS, KEY_DIABLO_SUPER_RES, KEY_DEVICE_FEATURES,
            KEY_PLAY_MODE_UNLOCK, KEY_TOUCH_DISPLAY_AUDIO, KEY_RAPID_FIRE_2X, KEY_GAMESPACE_LIMITS,
            KEY_MACRO_MOUSE_UNLOCK, KEY_GAME_STRETCH, KEY_SPLIT_SCREEN_UNLOCK,
            KEY_CAMERA_ZOOM_SLOMO, KEY_CAMERA_LIVE_PHOTO, KEY_FACE_BRIGHTNESS,
            KEY_CUSTOM_MODE_FIX, KEY_GAMESPACE_AUTOSYNC, KEY_VOLUME_LOCK, KEY_ZRAM_24GB,
            KEY_GYRO_MULTIPLIER, KEY_RAPID_FIRE_MULTIPLIER, KEY_MOUSE_MULTIPLIER
        });
        
        // Use standard context to read prefs
        SharedPreferences prefs = getContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        boolean global = prefs.getBoolean(KEY_GLOBAL, true);
        boolean nokill = prefs.getBoolean(KEY_NOKILL, true);
        boolean showToast = prefs.getBoolean(KEY_SHOW_TOAST, true);
        boolean globalMode = prefs.getBoolean(KEY_GLOBAL_MODE, false);
        boolean hideEnergyCube = prefs.getBoolean(KEY_HIDE_ENERGY_CUBE, false);
        boolean superResolution = prefs.getBoolean(KEY_SUPER_RESOLUTION, false);
        boolean watermarkLength = prefs.getBoolean(KEY_WATERMARK_LENGTH, false);
        boolean smallWindow = prefs.getBoolean(KEY_SMALL_WINDOW, false);
        boolean gyroSensitivity = prefs.getBoolean(KEY_GYRO_SENSITIVITY, false);
        boolean shoulderTrigger = prefs.getBoolean(KEY_SHOULDER_TRIGGER, false);
        boolean allPlugins = prefs.getBoolean(KEY_ALL_PLUGINS, false);
        boolean diabloSuperRes = prefs.getBoolean(KEY_DIABLO_SUPER_RES, false);
        boolean deviceFeatures = prefs.getBoolean(KEY_DEVICE_FEATURES, false);
        boolean playModeUnlock = prefs.getBoolean(KEY_PLAY_MODE_UNLOCK, false);
        boolean touchDisplayAudio = prefs.getBoolean(KEY_TOUCH_DISPLAY_AUDIO, false);
        boolean rapidFire2x = prefs.getBoolean(KEY_RAPID_FIRE_2X, false);
        boolean gamespaceLimits = prefs.getBoolean(KEY_GAMESPACE_LIMITS, false);
        boolean macroMouseUnlock = prefs.getBoolean(KEY_MACRO_MOUSE_UNLOCK, false);
        boolean gameStretch = prefs.getBoolean(KEY_GAME_STRETCH, false);
        boolean splitScreenUnlock = prefs.getBoolean(KEY_SPLIT_SCREEN_UNLOCK, false);
        boolean cameraZoomSlomo = prefs.getBoolean(KEY_CAMERA_ZOOM_SLOMO, false);
        boolean cameraLivePhoto = prefs.getBoolean(KEY_CAMERA_LIVE_PHOTO, false);
        boolean faceBrightness = prefs.getBoolean(KEY_FACE_BRIGHTNESS, false);
        boolean customModeFix = prefs.getBoolean(KEY_CUSTOM_MODE_FIX, false);
        boolean gameSpaceAutoSync = prefs.getBoolean(KEY_GAMESPACE_AUTOSYNC, false);
        boolean volumeLock = prefs.getBoolean(KEY_VOLUME_LOCK, false);
        boolean zram24gb = prefs.getBoolean(KEY_ZRAM_24GB, false);
        float gyroMultiplier = prefs.getFloat(KEY_GYRO_MULTIPLIER, 1.0f);
        float rapidFireMultiplier = prefs.getFloat(KEY_RAPID_FIRE_MULTIPLIER, 2.0f);
        float mouseMultiplier = prefs.getFloat(KEY_MOUSE_MULTIPLIER, 2.0f);
        String language = prefs.getString(KEY_LANGUAGE, "en");
        String langCode = ("vi".equals(language) || "Tiếng Việt".equals(language)) ? "vi" : "en";

        cursor.addRow(new Object[]{
            global ? 1 : 0, 
            nokill ? 1 : 0, 
            showToast ? 1 : 0, 
            langCode, 
            globalMode ? 1 : 0, 
            hideEnergyCube ? 1 : 0,
            superResolution ? 1 : 0,
            watermarkLength ? 1 : 0,
            smallWindow ? 1 : 0,
            gyroSensitivity ? 1 : 0,
            shoulderTrigger ? 1 : 0,
            allPlugins ? 1 : 0,
            diabloSuperRes ? 1 : 0,
            deviceFeatures ? 1 : 0,
            playModeUnlock ? 1 : 0,
            touchDisplayAudio ? 1 : 0,
            rapidFire2x ? 1 : 0,
            gamespaceLimits ? 1 : 0,
            macroMouseUnlock ? 1 : 0,
            gameStretch ? 1 : 0,
            splitScreenUnlock ? 1 : 0,
            cameraZoomSlomo ? 1 : 0,
            cameraLivePhoto ? 1 : 0,
            faceBrightness ? 1 : 0,
            customModeFix ? 1 : 0,
            gameSpaceAutoSync ? 1 : 0,
            volumeLock ? 1 : 0,
            zram24gb ? 1 : 0,
            gyroMultiplier,
            rapidFireMultiplier,
            mouseMultiplier
        });
        return cursor;
    }

    @Override
    public String getType(Uri uri) {
        return "vnd.android.cursor.dir/vnd." + AUTHORITY + ".settings";
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) { return null; }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) { return 0; }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) { return 0; }
}
