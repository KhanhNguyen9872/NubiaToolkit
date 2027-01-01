package com.khanhnguyen9872.nubiatoolkit;

import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.widget.ImageView;

import java.io.File;
import java.util.Arrays;
import java.util.List;

/**
 * Central definition of all app categories, feature switches, multiplier sliders,
 * target packages, and force-stop rules so Dashboard (MainActivity) and
 * dedicated category pages (CategoryActivity) stay 100% synchronized.
 */
public final class FeatureRegistry {

    public static final String PREF_NAME = "com.khanhnguyen9872.nubiatoolkit_preferences";
    public static final String KEY_GLOBAL_ENABLED = "pref_global_enabled";
    public static final String KEY_USE_ROOT = "pref_use_root";
    public static final String KEY_FORCE_STOP = "pref_force_stop_on_apply";

    public static final String CAT_GAME_HELPER = "game_helper";
    public static final String CAT_GAME_SPACE = "game_space";
    public static final String CAT_SYSTEM = "system";
    public static final String CAT_SETTINGS = "settings";
    public static final String CAT_CAMERA = "camera";
    public static final String CAT_KEYMAP = "keymap";
    public static final String CAT_FACE = "face";
    public static final String CAT_DOUBLEAPP = "doubleapp";
    public static final String CAT_SCREENSHOT = "screenshot";
    public static final String CAT_COLORFULLIGHT = "colorfullight";

    public static final class FeatureItem {
        public final String prefKey;
        public final boolean defaultValue;
        public final int titleRes;
        public final int descRes;
        public final String[] forceStopPackages;
        public final int forceStopSuccessRes;
        public final int forceStopReminderRes;
        public final boolean systemScopeToastOnly;
        // Optional stepped multiplier slider (1.0x..5.0x, step 0.5x)
        public final String sliderPrefKey;
        public final float sliderDefault;
        public final int sliderLabelRes;

        public FeatureItem(
                String prefKey, boolean defaultValue, int titleRes, int descRes,
                String[] forceStopPackages, int forceStopSuccessRes, int forceStopReminderRes,
                boolean systemScopeToastOnly,
                String sliderPrefKey, float sliderDefault, int sliderLabelRes) {
            this.prefKey = prefKey;
            this.defaultValue = defaultValue;
            this.titleRes = titleRes;
            this.descRes = descRes;
            this.forceStopPackages = forceStopPackages;
            this.forceStopSuccessRes = forceStopSuccessRes;
            this.forceStopReminderRes = forceStopReminderRes;
            this.systemScopeToastOnly = systemScopeToastOnly;
            this.sliderPrefKey = sliderPrefKey;
            this.sliderDefault = sliderDefault;
            this.sliderLabelRes = sliderLabelRes;
        }
    }

    public static final class Category {
        public final String id;
        public final int titleRes;
        public final int subtitleRes;
        public final int fallbackIconRes;
        public final String[] iconPackages;
        public final String[] checkPackages; // Empty/null = system framework (always installed)
        public final boolean requiresAnyPackage;
        public final int missingErrorRes;
        public final int disabledErrorRes;
        public final List<FeatureItem> features;

        public Category(
                String id, int titleRes, int subtitleRes, int fallbackIconRes,
                String[] iconPackages, String[] checkPackages, boolean requiresAnyPackage,
                int missingErrorRes, int disabledErrorRes, List<FeatureItem> features) {
            this.id = id;
            this.titleRes = titleRes;
            this.subtitleRes = subtitleRes;
            this.fallbackIconRes = fallbackIconRes;
            this.iconPackages = iconPackages;
            this.checkPackages = checkPackages;
            this.requiresAnyPackage = requiresAnyPackage;
            this.missingErrorRes = missingErrorRes;
            this.disabledErrorRes = disabledErrorRes;
            this.features = features;
        }
    }

    private static final String[] PKG_HELPER = {"cn.nubia.gameassist"};
    private static final String[] PKG_SPACE = {"cn.nubia.gamelauncher"};
    private static final String[] PKG_BOTH = {"cn.nubia.gameassist", "cn.nubia.gamelauncher"};
    private static final String[] PKG_SETTINGS = {"com.android.settings"};
    private static final String[] PKG_CAMERA = {"com.android.camera"};
    private static final String[] PKG_FACE = {"com.zte.faceverify"};
    private static final String[] PKG_KEYMAP = {"cn.nubia.keymapcenter", "com.zte.game.plugintrigger", "cn.nubia.gamehelpmodule"};
    private static final String[] PKG_DOUBLEAPP = {"com.zte.cn.doubleapp"};
    private static final String[] PKG_SCREENSHOT = {"com.android.ztescreenshot"};
    private static final String[] PKG_COLORFULLIGHT = {"cn.nubia.colorfullight"};

    private static final List<Category> CATEGORIES = Arrays.asList(
            new Category(
                    CAT_GAME_HELPER,
                    R.string.title_category_game_helper,
                    R.string.subtitle_category_game_helper,
                    R.drawable.logo_game_helper,
                    PKG_HELPER,
                    PKG_HELPER,
                    false,
                    R.string.status_error_pkg_missing,
                    R.string.status_error_pkg_disabled,
                    Arrays.asList(
                            sw(SettingsProvider.KEY_NOKILL, true, R.string.label_feature_nokill, R.string.desc_feature_nokill,
                                    PKG_HELPER, R.string.msg_force_stop_helper, R.string.msg_reminder_force_stop_helper),
                            sw(SettingsProvider.KEY_GLOBAL_MODE, false, R.string.label_feature_global_mode, R.string.desc_feature_global_mode,
                                    PKG_HELPER, R.string.msg_force_stop_helper, R.string.msg_reminder_force_stop_helper),
                            sw(SettingsProvider.KEY_HIDE_ENERGY_CUBE, false, R.string.label_feature_hide_energy_cube, R.string.desc_feature_hide_energy_cube,
                                    PKG_HELPER, R.string.msg_force_stop_helper, R.string.msg_reminder_force_stop_helper),
                            sw(SettingsProvider.KEY_SUPER_RESOLUTION, false, R.string.settings_super_resolution, R.string.settings_super_resolution_desc,
                                    PKG_BOTH, R.string.msg_force_stop_both, R.string.msg_reminder_force_stop_both),
                            sw(SettingsProvider.KEY_SMALL_WINDOW, false, R.string.label_feature_small_window, R.string.desc_feature_small_window,
                                    PKG_HELPER, R.string.msg_force_stop_helper, R.string.msg_reminder_force_stop_helper),
                            sw(SettingsProvider.KEY_ALL_PLUGINS, false, R.string.label_feature_all_plugins, R.string.desc_feature_all_plugins,
                                    PKG_BOTH, R.string.msg_force_stop_both, R.string.msg_reminder_force_stop_both),
                            sw(SettingsProvider.KEY_DIABLO_SUPER_RES, false, R.string.label_feature_diablo_super_res, R.string.desc_feature_diablo_super_res,
                                    PKG_HELPER, R.string.msg_force_stop_helper, R.string.msg_reminder_force_stop_helper),
                            sw(SettingsProvider.KEY_DEVICE_FEATURES, false, R.string.label_feature_device_features, R.string.desc_feature_device_features,
                                    PKG_BOTH, R.string.msg_force_stop_both, R.string.msg_reminder_force_stop_both),
                            sw(SettingsProvider.KEY_CUSTOM_MODE_FIX, false, R.string.label_feature_custom_mode_fix, R.string.desc_feature_custom_mode_fix,
                                    PKG_BOTH, R.string.msg_force_stop_both, R.string.msg_reminder_force_stop_both),
                            sw(SettingsProvider.KEY_GAMEASSIST_EXTRA_FEATURES, false, R.string.label_feature_gameassist_extra, R.string.desc_feature_gameassist_extra,
                                    PKG_HELPER, R.string.msg_force_stop_helper, R.string.msg_reminder_force_stop_helper)
                    )
            ),
            new Category(
                    CAT_GAME_SPACE,
                    R.string.title_category_game_space,
                    R.string.subtitle_category_game_space,
                    R.drawable.logo_game_space,
                    PKG_SPACE,
                    PKG_SPACE,
                    false,
                    R.string.status_error_space_pkg_missing,
                    R.string.status_error_space_pkg_disabled,
                    Arrays.asList(
                            sw(SettingsProvider.KEY_WATERMARK_LENGTH, false, R.string.label_feature_watermark_length, R.string.desc_feature_watermark_length,
                                    PKG_SPACE, R.string.msg_force_stop_space, R.string.msg_reminder_force_stop_space),
                            swSlider(SettingsProvider.KEY_GYRO_SENSITIVITY, false, R.string.label_feature_gyro_sensitivity, R.string.desc_feature_gyro_sensitivity,
                                    PKG_SPACE, R.string.msg_force_stop_space, R.string.msg_reminder_force_stop_space,
                                    SettingsProvider.KEY_GYRO_MULTIPLIER, 1.0f, R.string.label_gyro_multiplier),
                            sw(SettingsProvider.KEY_SHOULDER_TRIGGER, false, R.string.label_feature_shoulder_trigger, R.string.desc_feature_shoulder_trigger,
                                    PKG_BOTH, R.string.msg_force_stop_both, R.string.msg_reminder_force_stop_both),
                            sw(SettingsProvider.KEY_PLAY_MODE_UNLOCK, false, R.string.label_feature_play_mode_unlock, R.string.desc_feature_play_mode_unlock,
                                    PKG_BOTH, R.string.msg_force_stop_both, R.string.msg_reminder_force_stop_both),
                            sw(SettingsProvider.KEY_TOUCH_DISPLAY_AUDIO, false, R.string.label_feature_touch_display_audio, R.string.desc_feature_touch_display_audio,
                                    PKG_SPACE, R.string.msg_force_stop_space, R.string.msg_reminder_force_stop_space),
                            swSlider(SettingsProvider.KEY_RAPID_FIRE_2X, false, R.string.label_feature_rapid_fire_2x, R.string.desc_feature_rapid_fire_2x,
                                    PKG_SPACE, R.string.msg_force_stop_space, R.string.msg_reminder_force_stop_space,
                                    SettingsProvider.KEY_RAPID_FIRE_MULTIPLIER, 2.0f, R.string.label_rapid_fire_multiplier),
                            sw(SettingsProvider.KEY_GAMESPACE_LIMITS, false, R.string.label_feature_gamespace_limits, R.string.desc_feature_gamespace_limits,
                                    PKG_SPACE, R.string.msg_force_stop_space, R.string.msg_reminder_force_stop_space),
                            sw(SettingsProvider.KEY_GAMESPACE_AUTOSYNC, false, R.string.label_feature_gamespace_autosync, R.string.desc_feature_gamespace_autosync,
                                    PKG_SPACE, R.string.msg_force_stop_space, R.string.msg_reminder_force_stop_space),
                            sw(SettingsProvider.KEY_GAMESPACE_EXTRA_UNLOCKS, false, R.string.label_feature_gamespace_extra, R.string.desc_feature_gamespace_extra,
                                    PKG_SPACE, R.string.msg_force_stop_space, R.string.msg_reminder_force_stop_space)
                    )
            ),
            new Category(
                    CAT_SYSTEM,
                    R.string.title_category_system,
                    R.string.subtitle_category_system,
                    R.drawable.ic_system_framework,
                    new String[]{"android"},
                    null,
                    false,
                    0,
                    0,
                    Arrays.asList(
                            sw(SettingsProvider.KEY_GAME_STRETCH, false, R.string.label_feature_game_stretch, R.string.desc_feature_game_stretch,
                                    PKG_HELPER, R.string.msg_system_scope_hint, R.string.msg_system_scope_hint),
                            swSys(SettingsProvider.KEY_SPLIT_SCREEN_UNLOCK, R.string.label_feature_split_screen_unlock, R.string.desc_feature_split_screen_unlock),
                            swSys(SettingsProvider.KEY_VOLUME_LOCK, R.string.label_feature_volume_lock, R.string.desc_feature_volume_lock),
                            swSys(SettingsProvider.KEY_SYS_GAME_HW, R.string.label_feature_sys_game_hw, R.string.desc_feature_sys_game_hw),
                            swSys(SettingsProvider.KEY_SYS_DISPLAY_MULTITASK, R.string.label_feature_sys_display_multitask, R.string.desc_feature_sys_display_multitask),
                            sw(SettingsProvider.KEY_SYS_DISABLE_SECURE, false, R.string.label_feature_sys_disable_secure, R.string.desc_feature_sys_disable_secure,
                                    PKG_SCREENSHOT, R.string.msg_system_scope_hint, R.string.msg_system_scope_hint),
                            swSys(SettingsProvider.KEY_SYS_MISC_BYPASS, R.string.label_feature_sys_misc_bypass, R.string.desc_feature_sys_misc_bypass)
                    )
            ),
            new Category(
                    CAT_SETTINGS,
                    R.string.title_category_settings,
                    R.string.subtitle_category_settings,
                    R.drawable.ic_settings,
                    PKG_SETTINGS,
                    PKG_SETTINGS,
                    false,
                    R.string.status_error_settings_missing,
                    R.string.status_error_settings_disabled,
                    Arrays.asList(
                            sw(SettingsProvider.KEY_ZRAM_24GB, false, R.string.label_feature_zram_24gb, R.string.desc_feature_zram_24gb,
                                    PKG_SETTINGS, R.string.msg_force_stop_settings, R.string.msg_reminder_force_stop_settings),
                            sw(SettingsProvider.KEY_SETTINGS_EXTRA_UNLOCKS, false, R.string.label_feature_settings_extra, R.string.desc_feature_settings_extra,
                                    PKG_SETTINGS, R.string.msg_force_stop_settings, R.string.msg_reminder_force_stop_settings)
                    )
            ),
            new Category(
                    CAT_CAMERA,
                    R.string.title_category_camera,
                    R.string.subtitle_category_camera,
                    R.drawable.ic_camera,
                    PKG_CAMERA,
                    PKG_CAMERA,
                    false,
                    R.string.status_error_camera_missing,
                    R.string.status_error_camera_disabled,
                    Arrays.asList(
                            sw(SettingsProvider.KEY_CAMERA_ZOOM_SLOMO, false, R.string.label_feature_camera_zoom_slomo, R.string.desc_feature_camera_zoom_slomo,
                                    PKG_CAMERA, R.string.msg_force_stop_camera, R.string.msg_reminder_force_stop_camera),
                            sw(SettingsProvider.KEY_CAMERA_LIVE_PHOTO, false, R.string.label_feature_camera_live_photo, R.string.desc_feature_camera_live_photo,
                                    PKG_CAMERA, R.string.msg_force_stop_camera, R.string.msg_reminder_force_stop_camera),
                            sw(SettingsProvider.KEY_CAMERA_THERMAL_LIMIT, false, R.string.label_feature_camera_thermal_limit, R.string.desc_feature_camera_thermal_limit,
                                    PKG_CAMERA, R.string.msg_force_stop_camera, R.string.msg_reminder_force_stop_camera),
                            sw(SettingsProvider.KEY_CAMERA_PRO_MODES, false, R.string.label_feature_camera_pro_modes, R.string.desc_feature_camera_pro_modes,
                                    PKG_CAMERA, R.string.msg_force_stop_camera, R.string.msg_reminder_force_stop_camera)
                    )
            ),
            new Category(
                    CAT_KEYMAP,
                    R.string.title_category_macro,
                    R.string.subtitle_category_macro,
                    R.drawable.ic_keymap_trigger,
                    PKG_KEYMAP,
                    PKG_KEYMAP,
                    true,
                    R.string.status_error_macro_missing,
                    R.string.status_error_macro_disabled,
                    Arrays.asList(
                            swSlider(SettingsProvider.KEY_MACRO_MOUSE_UNLOCK, false, R.string.label_feature_macro_mouse_unlock, R.string.desc_feature_macro_mouse_unlock,
                                    PKG_KEYMAP, R.string.msg_force_stop_both, R.string.msg_reminder_force_stop_both,
                                    SettingsProvider.KEY_MOUSE_MULTIPLIER, 2.0f, R.string.label_mouse_multiplier),
                            sw(SettingsProvider.KEY_KEYMAP_EXTRA_UNLOCKS, false, R.string.label_feature_keymap_extra, R.string.desc_feature_keymap_extra,
                                    PKG_KEYMAP, R.string.msg_force_stop_both, R.string.msg_reminder_force_stop_both)
                    )
            ),
            new Category(
                    CAT_FACE,
                    R.string.title_category_face,
                    R.string.subtitle_category_face,
                    R.drawable.ic_face_unlock,
                    PKG_FACE,
                    PKG_FACE,
                    false,
                    R.string.status_error_face_missing,
                    R.string.status_error_face_disabled,
                    Arrays.asList(
                            sw(SettingsProvider.KEY_FACE_BRIGHTNESS, false, R.string.label_feature_face_brightness, R.string.desc_feature_face_brightness,
                                    PKG_FACE, R.string.msg_force_stop_face, R.string.msg_reminder_force_stop_face),
                            sw(SettingsProvider.KEY_FACE_EXTRA, false, R.string.label_feature_face_extra, R.string.desc_feature_face_extra,
                                    PKG_FACE, R.string.msg_force_stop_face, R.string.msg_reminder_force_stop_face)
                    )
            ),
            new Category(
                    CAT_DOUBLEAPP,
                    R.string.title_category_doubleapp,
                    R.string.subtitle_category_doubleapp,
                    R.drawable.ic_doubleapp,
                    PKG_DOUBLEAPP,
                    PKG_DOUBLEAPP,
                    false,
                    R.string.status_error_doubleapp_missing,
                    R.string.status_error_doubleapp_disabled,
                    Arrays.asList(
                            sw(SettingsProvider.KEY_DOUBLEAPP_UNLOCK, false, R.string.label_feature_doubleapp_unlock, R.string.desc_feature_doubleapp_unlock,
                                    PKG_DOUBLEAPP, R.string.msg_force_stop_both, R.string.msg_reminder_force_stop_both)
                    )
            ),
            new Category(
                    CAT_SCREENSHOT,
                    R.string.title_category_screenshot,
                    R.string.subtitle_category_screenshot,
                    R.drawable.ic_screenshot,
                    PKG_SCREENSHOT,
                    PKG_SCREENSHOT,
                    false,
                    R.string.status_error_screenshot_missing,
                    R.string.status_error_screenshot_disabled,
                    Arrays.asList(
                            sw(SettingsProvider.KEY_SCREENSHOT_RECORDER_BOOST, false, R.string.label_feature_screenshot_boost, R.string.desc_feature_screenshot_boost,
                                    PKG_SCREENSHOT, R.string.msg_force_stop_both, R.string.msg_reminder_force_stop_both)
                    )
            ),
            new Category(
                    CAT_COLORFULLIGHT,
                    R.string.title_category_colorfullight,
                    R.string.subtitle_category_colorfullight,
                    R.drawable.ic_colorfullight,
                    PKG_COLORFULLIGHT,
                    PKG_COLORFULLIGHT,
                    false,
                    R.string.status_error_colorfullight_missing,
                    R.string.status_error_colorfullight_disabled,
                    Arrays.asList(
                            sw(SettingsProvider.KEY_COLORFULLIGHT_UNLOCK, false, R.string.label_feature_colorfullight_unlock, R.string.desc_feature_colorfullight_unlock,
                                    PKG_COLORFULLIGHT, R.string.msg_force_stop_both, R.string.msg_reminder_force_stop_both)
                    )
            )
    );

    private FeatureRegistry() {}

    public static List<Category> getCategories() {
        return CATEGORIES;
    }

    public static Category getCategoryById(String id) {
        for (Category c : CATEGORIES) {
            if (c.id.equals(id)) return c;
        }
        return CATEGORIES.get(0);
    }

    private static FeatureItem sw(
            String key, boolean defVal, int titleRes, int descRes,
            String[] pkgs, int okRes, int remRes) {
        return new FeatureItem(key, defVal, titleRes, descRes, pkgs, okRes, remRes, false, null, 1.0f, 0);
    }

    private static FeatureItem swSlider(
            String key, boolean defVal, int titleRes, int descRes,
            String[] pkgs, int okRes, int remRes,
            String sliderKey, float sliderDef, int sliderLabelRes) {
        return new FeatureItem(key, defVal, titleRes, descRes, pkgs, okRes, remRes, false, sliderKey, sliderDef, sliderLabelRes);
    }

    private static FeatureItem swSys(String key, int titleRes, int descRes) {
        return new FeatureItem(key, false, titleRes, descRes, null, R.string.msg_system_scope_hint, R.string.msg_system_scope_hint, true, null, 1.0f, 0);
    }

    public static void loadCategoryIcon(Context ctx, ImageView view, Category cat) {
        if (view == null || cat == null) return;
        view.setImageResource(cat.fallbackIconRes);
        if (cat.iconPackages == null) return;
        PackageManager pm = ctx.getPackageManager();
        for (String pkg : cat.iconPackages) {
            try {
                Drawable icon = pm.getApplicationIcon(pkg);
                if (icon != null) {
                    view.setImageDrawable(icon);
                    return;
                }
            } catch (Exception ignored) {
            }
        }
    }

    /**
     * Returns 0 if category target packages are valid, or the error string resource ID if missing/disabled.
     */
    public static int checkCategoryPackageError(Context ctx, Category cat) {
        if (cat == null || cat.checkPackages == null || cat.checkPackages.length == 0) {
            return 0;
        }
        PackageManager pm = ctx.getPackageManager();
        boolean anyInstalled = false;
        boolean anyEnabled = false;
        for (String pkg : cat.checkPackages) {
            try {
                android.content.pm.PackageInfo pi = pm.getPackageInfo(pkg, 0);
                anyInstalled = true;
                if (pi.applicationInfo != null && pi.applicationInfo.enabled) {
                    anyEnabled = true;
                }
            } catch (PackageManager.NameNotFoundException ignored) {
            }
        }
        if (!anyInstalled) return cat.missingErrorRes;
        if (!anyEnabled) return cat.disabledErrorRes;
        return 0;
    }

    public static void fixPermissions(Context ctx) {
        try {
            File prefsFile = new File(ctx.getDataDir(), "shared_prefs/" + PREF_NAME + ".xml");
            File prefsDir = prefsFile.getParentFile();
            if (prefsFile.exists()) {
                prefsFile.setReadable(true, false);
                Runtime.getRuntime().exec(new String[]{"chmod", "664", prefsFile.getAbsolutePath()});
            }
            if (prefsDir != null && prefsDir.exists()) {
                prefsDir.setExecutable(true, false);
                prefsDir.setReadable(true, false);
                Runtime.getRuntime().exec(new String[]{"chmod", "771", prefsDir.getAbsolutePath()});
            }
        } catch (Exception ignored) {
        }
    }
}
