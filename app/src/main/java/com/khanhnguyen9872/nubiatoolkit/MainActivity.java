package com.khanhnguyen9872.nubiatoolkit;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

/**
 * Dashboard home screen showing module status, global master toggle, and dedicated
 * per-app category cards. Tapping any card opens CategoryActivity for that target app.
 */
public class MainActivity extends Activity {

    private Switch switchGlobal;
    private TextView textStatus;
    private TextView textDashboardSummary;
    private LinearLayout containerCategoryCards;
    private String currentLang;

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LocaleHelper.onAttach(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        currentLang = LocaleHelper.getLanguage(this);

        switchGlobal = findViewById(R.id.switch_global_enable);
        textStatus = findViewById(R.id.text_status);
        textDashboardSummary = findViewById(R.id.text_dashboard_summary);
        containerCategoryCards = findViewById(R.id.container_category_cards);

        final SharedPreferences prefs = getSharedPreferences(FeatureRegistry.PREF_NAME, Context.MODE_PRIVATE);
        FeatureRegistry.fixPermissions(this);

        boolean isGlobalEnabled = prefs.getBoolean(FeatureRegistry.KEY_GLOBAL_ENABLED, true);
        switchGlobal.setChecked(isGlobalEnabled);

        switchGlobal.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(FeatureRegistry.KEY_GLOBAL_ENABLED, isChecked).apply();
            FeatureRegistry.fixPermissions(MainActivity.this);
            refreshDashboard();
            forceStopPackages(R.string.msg_force_stop_both, R.string.msg_reminder_force_stop_both,
                    "cn.nubia.gameassist", "cn.nubia.gamelauncher");
        });

        findViewById(R.id.btn_settings).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, SettingsActivity.class)));

        refreshDashboard();
        UpdateChecker.checkForUpdate(this, false);
    }

    @Override
    protected void onResume() {
        super.onResume();
        String newLang = LocaleHelper.getLanguage(this);
        if (!newLang.equals(currentLang)) {
            recreate();
            return;
        }
        refreshDashboard();
    }

    // Hooked by HookEntry.hookToolkit() to confirm module is active in LSPosed
    public boolean isModuleActive() {
        return false;
    }

    public boolean isHelperActive() {
        return isModuleActive();
    }

    public boolean isSpaceActive() {
        return isModuleActive();
    }

    private void refreshDashboard() {
        boolean xposedActive = isModuleActive();
        boolean helperActive = isHelperActive();
        boolean spaceActive = isSpaceActive();

        SharedPreferences prefs = getSharedPreferences(FeatureRegistry.PREF_NAME, Context.MODE_PRIVATE);
        boolean globalChecked = prefs.getBoolean(FeatureRegistry.KEY_GLOBAL_ENABLED, true);

        if (!xposedActive) {
            textStatus.setVisibility(View.VISIBLE);
            textStatus.setText(getString(R.string.status_error_xposed) + "\n" + getString(R.string.status_hint_xposed));
            switchGlobal.setEnabled(false);
            switchGlobal.setAlpha(0.5f);
        } else {
            textStatus.setVisibility(View.GONE);
            switchGlobal.setEnabled(true);
            switchGlobal.setAlpha(1.0f);
        }

        containerCategoryCards.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        List<FeatureRegistry.Category> categories = FeatureRegistry.getCategories();

        int totalEnabled = 0;
        int totalFeatures = 0;

        for (final FeatureRegistry.Category cat : categories) {
            View card = inflater.inflate(R.layout.item_category_card, containerCategoryCards, false);
            ImageView icon = card.findViewById(R.id.img_card_icon);
            TextView title = card.findViewById(R.id.text_card_title);
            TextView subtitle = card.findViewById(R.id.text_card_subtitle);
            TextView errorTv = card.findViewById(R.id.text_card_error);
            TextView countTv = card.findViewById(R.id.text_card_count);

            FeatureRegistry.loadCategoryIcon(this, icon, cat);
            title.setText(cat.titleRes);
            subtitle.setText(cat.subtitleRes);

            int catEnabled = 0;
            int catTotal = cat.features.size();
            for (FeatureRegistry.FeatureItem f : cat.features) {
                if (prefs.getBoolean(f.prefKey, f.defaultValue)) catEnabled++;
            }
            totalEnabled += catEnabled;
            totalFeatures += catTotal;

            countTv.setText(catEnabled + "/" + catTotal);

            int pkgErr = FeatureRegistry.checkCategoryPackageError(this, cat);
            boolean hookActiveForCat = xposedActive;
            if (FeatureRegistry.CAT_GAME_HELPER.equals(cat.id)) hookActiveForCat = xposedActive && helperActive;
            else if (FeatureRegistry.CAT_GAME_SPACE.equals(cat.id)) hookActiveForCat = xposedActive && spaceActive;

            if (xposedActive && pkgErr != 0) {
                errorTv.setVisibility(View.VISIBLE);
                errorTv.setText(pkgErr);
            } else {
                errorTv.setVisibility(View.GONE);
            }

            boolean cardReady = hookActiveForCat && globalChecked && pkgErr == 0;
            card.setAlpha(cardReady ? 1.0f : 0.55f);
            countTv.setAlpha(catEnabled > 0 && cardReady ? 1.0f : 0.65f);

            final boolean passHookActive = hookActiveForCat;
            card.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, CategoryActivity.class);
                intent.putExtra(CategoryActivity.EXTRA_CATEGORY_ID, cat.id);
                intent.putExtra(CategoryActivity.EXTRA_XPOSED_ACTIVE, xposedActive);
                intent.putExtra(CategoryActivity.EXTRA_CATEGORY_HOOK_ACTIVE, passHookActive);
                startActivity(intent);
            });

            containerCategoryCards.addView(card);
        }

        textDashboardSummary.setText(getString(R.string.desc_dashboard_summary, totalEnabled, totalFeatures));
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
                    runOnUiThread(() -> Toast.makeText(MainActivity.this, successMsgResId, Toast.LENGTH_SHORT).show());
                } else {
                    runOnUiThread(() -> Toast.makeText(MainActivity.this, reminderMsgResId, Toast.LENGTH_LONG).show());
                }
            } catch (Exception ignored) {
            }
        }).start();
    }
}
