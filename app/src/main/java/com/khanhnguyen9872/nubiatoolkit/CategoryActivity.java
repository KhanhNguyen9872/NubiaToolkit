package com.khanhnguyen9872.nubiatoolkit;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Dedicated per-app feature page launched from MainActivity's Dashboard cards.
 */
public class CategoryActivity extends Activity {

    public static final String EXTRA_CATEGORY_ID = "category_id";
    public static final String EXTRA_XPOSED_ACTIVE = "xposed_active";
    public static final String EXTRA_CATEGORY_HOOK_ACTIVE = "category_hook_active";

    private FeatureRegistry.Category category;
    private boolean isXposedActive;
    private boolean isCategoryHookActive;
    private String currentLang;

    private final Map<String, Switch> switchMap = new HashMap<>();
    private final Map<String, View> rowMap = new HashMap<>();
    private final Map<String, SeekBar> sliderMap = new HashMap<>();

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LocaleHelper.onAttach(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category);
        currentLang = LocaleHelper.getLanguage(this);

        String catId = getIntent().getStringExtra(EXTRA_CATEGORY_ID);
        isXposedActive = getIntent().getBooleanExtra(EXTRA_XPOSED_ACTIVE, false);
        isCategoryHookActive = getIntent().getBooleanExtra(EXTRA_CATEGORY_HOOK_ACTIVE, isXposedActive);
        category = FeatureRegistry.getCategoryById(catId);

        View btnBack = findViewById(R.id.btn_category_back);
        btnBack.setOnClickListener(v -> finish());

        ImageView headerIcon = findViewById(R.id.img_category_header_icon);
        TextView headerTitle = findViewById(R.id.text_category_header_title);
        TextView headerSub = findViewById(R.id.text_category_header_subtitle);
        FeatureRegistry.loadCategoryIcon(this, headerIcon, category);
        headerTitle.setText(category.titleRes);
        headerSub.setText(category.subtitleRes);

        buildFeatureRows();
        refreshAvailability();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!LocaleHelper.getLanguage(this).equals(currentLang)) {
            recreate();
            return;
        }
        refreshAvailability();
    }

    private void buildFeatureRows() {
        LinearLayout container = findViewById(R.id.container_category_features);
        container.removeAllViews();
        switchMap.clear();
        rowMap.clear();
        sliderMap.clear();

        final SharedPreferences prefs = getSharedPreferences(FeatureRegistry.PREF_NAME, Context.MODE_PRIVATE);
        LayoutInflater inflater = LayoutInflater.from(this);
        List<FeatureRegistry.FeatureItem> items = category.features;

        for (int i = 0; i < items.size(); i++) {
            final FeatureRegistry.FeatureItem item = items.get(i);
            View row = inflater.inflate(R.layout.item_feature_row, container, false);

            Switch sw = row.findViewById(R.id.switch_item);
            TextView desc = row.findViewById(R.id.desc_item);
            View divider = row.findViewById(R.id.divider_item);
            if (i == items.size() - 1) {
                divider.setVisibility(View.GONE);
            }

            sw.setText(item.titleRes);
            desc.setText(item.descRes);
            sw.setChecked(prefs.getBoolean(item.prefKey, item.defaultValue));

            sw.setOnCheckedChangeListener((buttonView, isChecked) -> {
                SharedPreferences.Editor editor = prefs.edit();
                editor.putBoolean(item.prefKey, isChecked);

                // Special dependency: Hide Energy Cube locks Prevent Cleanup (No Kill) ON
                if (SettingsProvider.KEY_HIDE_ENERGY_CUBE.equals(item.prefKey) && isChecked) {
                    editor.putBoolean(SettingsProvider.KEY_NOKILL, true);
                    Switch noKillSw = switchMap.get(SettingsProvider.KEY_NOKILL);
                    if (noKillSw != null) noKillSw.setChecked(true);
                }
                editor.apply();
                FeatureRegistry.fixPermissions(CategoryActivity.this);

                if (SettingsProvider.KEY_HIDE_ENERGY_CUBE.equals(item.prefKey)) {
                    refreshAvailability();
                }

                if (item.systemScopeToastOnly) {
                    Toast.makeText(CategoryActivity.this, item.forceStopReminderRes, Toast.LENGTH_LONG).show();
                } else if (item.forceStopPackages != null && item.forceStopPackages.length > 0) {
                    forceStopPackages(item.forceStopSuccessRes, item.forceStopReminderRes, item.forceStopPackages);
                }
            });

            if (item.sliderPrefKey != null) {
                View sliderLayout = row.findViewById(R.id.layout_item_slider);
                TextView sliderLabel = row.findViewById(R.id.label_item_slider);
                SeekBar seekBar = row.findViewById(R.id.seekbar_item_slider);
                final TextView valueTv = row.findViewById(R.id.value_item_slider);

                sliderLayout.setVisibility(View.VISIBLE);
                sliderLabel.setText(item.sliderLabelRes);
                float saved = prefs.getFloat(item.sliderPrefKey, item.sliderDefault);
                int initProg = Math.max(0, Math.min(8, Math.round((saved - 1.0f) * 2.0f)));
                seekBar.setMax(8);
                seekBar.setProgress(initProg);
                valueTv.setText(String.format(Locale.US, "%.1fx", 1.0f + initProg * 0.5f));

                seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                        valueTv.setText(String.format(Locale.US, "%.1fx", 1.0f + progress * 0.5f));
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar sb) {}

                    @Override
                    public void onStopTrackingTouch(SeekBar sb) {
                        float mult = 1.0f + sb.getProgress() * 0.5f;
                        prefs.edit().putFloat(item.sliderPrefKey, mult).apply();
                        FeatureRegistry.fixPermissions(CategoryActivity.this);
                    }
                });
                sliderMap.put(item.prefKey, seekBar);
            }

            switchMap.put(item.prefKey, sw);
            rowMap.put(item.prefKey, row);
            container.addView(row);
        }
    }

    private void refreshAvailability() {
        SharedPreferences prefs = getSharedPreferences(FeatureRegistry.PREF_NAME, Context.MODE_PRIVATE);
        boolean globalOn = prefs.getBoolean(FeatureRegistry.KEY_GLOBAL_ENABLED, true);
        int pkgErr = FeatureRegistry.checkCategoryPackageError(this, category);

        TextView warningTv = findViewById(R.id.text_category_status_warning);
        boolean active;
        if (!isXposedActive) {
            warningTv.setVisibility(View.VISIBLE);
            warningTv.setText(getString(R.string.status_error_xposed) + "\n" + getString(R.string.status_hint_xposed));
            active = false;
        } else if (pkgErr != 0) {
            warningTv.setVisibility(View.VISIBLE);
            warningTv.setText(pkgErr);
            active = false;
        } else if (!isCategoryHookActive) {
            warningTv.setVisibility(View.VISIBLE);
            warningTv.setText(R.string.status_error_xposed);
            active = false;
        } else if (!globalOn) {
            warningTv.setVisibility(View.VISIBLE);
            warningTv.setText(R.string.status_module_paused);
            active = false;
        } else {
            warningTv.setVisibility(View.GONE);
            active = true;
        }

        boolean hideEnergyCube = prefs.getBoolean(SettingsProvider.KEY_HIDE_ENERGY_CUBE, false);
        float alpha = active ? 1.0f : 0.4f;

        for (FeatureRegistry.FeatureItem item : category.features) {
            Switch sw = switchMap.get(item.prefKey);
            View row = rowMap.get(item.prefKey);
            SeekBar sb = sliderMap.get(item.prefKey);
            if (row != null) row.setAlpha(alpha);
            if (sw != null) {
                if (active && SettingsProvider.KEY_NOKILL.equals(item.prefKey) && hideEnergyCube) {
                    sw.setEnabled(false);
                    sw.setAlpha(0.5f);
                } else {
                    sw.setEnabled(active);
                    sw.setAlpha(1.0f);
                }
            }
            if (sb != null) sb.setEnabled(active);
        }
    }

    private void forceStopPackages(int successMsgResId, int reminderMsgResId, String... packageNames) {
        new Thread(() -> {
            try {
                SharedPreferences prefs = getSharedPreferences(FeatureRegistry.PREF_NAME, Context.MODE_PRIVATE);
                boolean useRoot = prefs.getBoolean(FeatureRegistry.KEY_USE_ROOT, false);
                boolean forceStop = prefs.getBoolean(FeatureRegistry.KEY_FORCE_STOP, false);

                if (useRoot && forceStop) {
                    for (String pkg : packageNames) {
                        Process p = Runtime.getRuntime().exec(new String[]{"su", "-c", "am force-stop " + pkg});
                        p.waitFor();
                    }
                    runOnUiThread(() -> Toast.makeText(CategoryActivity.this, successMsgResId, Toast.LENGTH_SHORT).show());
                } else {
                    runOnUiThread(() -> Toast.makeText(CategoryActivity.this, reminderMsgResId, Toast.LENGTH_LONG).show());
                }
            } catch (Exception ignored) {
            }
        }).start();
    }
}
