package com.khanhnguyen9872.nubiatoolkit;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Checks GitHub Releases API for newer versions of Nubia Toolkit.
 * Auto-check runs at most once per app process when enabled (default: true).
 */
public final class UpdateChecker {

    public static final String KEY_AUTO_CHECK_UPDATE = "pref_auto_check_update";
    private static final String PREF_NAME = "com.khanhnguyen9872.nubiatoolkit_preferences";
    private static final String LATEST_RELEASE_API =
            "https://api.github.com/repos/KhanhNguyen9872/NubiaToolkit/releases/latest";
    private static final String FALLBACK_RELEASES_URL =
            "https://github.com/KhanhNguyen9872/NubiaToolkit/releases";

    private static volatile boolean sAutoCheckedThisProcess = false;

    private UpdateChecker() {}

    public static void checkForUpdate(final Activity activity, final boolean manual) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;

        if (!manual) {
            SharedPreferences prefs = activity.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            if (!prefs.getBoolean(KEY_AUTO_CHECK_UPDATE, true)) return;
            if (sAutoCheckedThisProcess) return;
            sAutoCheckedThisProcess = true;
        } else {
            Toast.makeText(activity, R.string.msg_checking_update, Toast.LENGTH_SHORT).show();
        }

        final String currentVersion = getInstalledVersionName(activity);

        Thread worker = new Thread(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(LATEST_RELEASE_API);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(8000);
                conn.setReadTimeout(8000);
                conn.setRequestProperty("Accept", "application/vnd.github+json");
                conn.setRequestProperty("User-Agent", "NubiaToolkit-Android/" + currentVersion);

                int code = conn.getResponseCode();
                if (code != HttpURLConnection.HTTP_OK) {
                    if (manual) {
                        postToast(activity, R.string.msg_update_check_failed);
                    }
                    return;
                }

                StringBuilder sb = new StringBuilder();
                try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        sb.append(line);
                    }
                }

                JSONObject json = new JSONObject(sb.toString());
                final String tagName = json.optString("tag_name", "").trim();
                final String htmlUrl = json.optString("html_url", FALLBACK_RELEASES_URL).trim();
                final String body = json.optString("body", "").trim();

                String apkUrl = "";
                JSONArray assets = json.optJSONArray("assets");
                if (assets != null) {
                    for (int i = 0; i < assets.length(); i++) {
                        JSONObject asset = assets.optJSONObject(i);
                        if (asset == null) continue;
                        String name = asset.optString("name", "");
                        if ("app-release.apk".equalsIgnoreCase(name)) {
                            apkUrl = asset.optString("browser_download_url", "").trim();
                            break;
                        }
                        if (apkUrl.isEmpty() && name.toLowerCase().endsWith(".apk")) {
                            apkUrl = asset.optString("browser_download_url", "").trim();
                        }
                    }
                }
                final String downloadUrl = !apkUrl.isEmpty() ? apkUrl : htmlUrl;

                if (tagName.isEmpty()) {
                    if (manual) postToast(activity, R.string.msg_update_check_failed);
                    return;
                }

                if (isNewerVersion(tagName, currentVersion)) {
                    activity.runOnUiThread(() -> showUpdateDialog(activity, currentVersion, tagName, body, downloadUrl, htmlUrl));
                } else if (manual) {
                    postToast(activity, R.string.msg_update_up_to_date);
                }
            } catch (Throwable ignored) {
                if (manual) {
                    postToast(activity, R.string.msg_update_check_failed);
                }
            } finally {
                if (conn != null) conn.disconnect();
            }
        }, "NTKUpdateCheck");
        worker.setDaemon(true);
        worker.start();
    }

    private static void postToast(final Activity activity, final int msgResId) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        activity.runOnUiThread(() -> {
            if (!activity.isFinishing() && !activity.isDestroyed()) {
                Toast.makeText(activity, msgResId, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private static void showUpdateDialog(
            final Activity activity,
            String currentVersion,
            String latestTag,
            String changelog,
            final String downloadUrl,
            final String releasePageUrl) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;

        String cleanLatest = stripLeadingV(latestTag);
        StringBuilder msg = new StringBuilder();
        msg.append(activity.getString(R.string.msg_update_available, currentVersion, cleanLatest));
        if (changelog != null && !changelog.isEmpty()) {
            String trimmed = changelog.length() > 600 ? changelog.substring(0, 600) + "..." : changelog;
            msg.append("\n\n").append(trimmed);
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(activity)
                .setTitle(R.string.title_update_available)
                .setMessage(msg.toString())
                .setPositiveButton(R.string.btn_update_download, (d, w) -> openUrl(activity, downloadUrl))
                .setNegativeButton(R.string.btn_update_later, null);

        if (!downloadUrl.equals(releasePageUrl)) {
            builder.setNeutralButton(R.string.btn_update_release_page, (d, w) -> openUrl(activity, releasePageUrl));
        }
        builder.show();
    }

    private static void openUrl(Activity activity, String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            activity.startActivity(intent);
        } catch (Throwable ignored) {
        }
    }

    private static String getInstalledVersionName(Context context) {
        try {
            String v = context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
            return v != null ? v.trim() : "0.0.0";
        } catch (Throwable ignored) {
            return "0.0.0";
        }
    }

    private static String stripLeadingV(String version) {
        if (version == null) return "";
        String s = version.trim();
        if (s.startsWith("v") || s.startsWith("V")) {
            return s.substring(1).trim();
        }
        return s;
    }

    public static boolean isNewerVersion(String remoteVersion, String localVersion) {
        int[] r = parseVersionParts(remoteVersion);
        int[] l = parseVersionParts(localVersion);
        int maxLen = Math.max(r.length, l.length);
        for (int i = 0; i < maxLen; i++) {
            int rv = i < r.length ? r[i] : 0;
            int lv = i < l.length ? l[i] : 0;
            if (rv != lv) return rv > lv;
        }
        return false;
    }

    private static int[] parseVersionParts(String version) {
        String clean = stripLeadingV(version);
        if (clean.isEmpty()) return new int[]{0};
        String[] raw = clean.split("\\.");
        int[] out = new int[raw.length];
        for (int i = 0; i < raw.length; i++) {
            String part = raw[i].replaceAll("[^0-9].*$", "");
            try {
                out[i] = part.isEmpty() ? 0 : Integer.parseInt(part);
            } catch (NumberFormatException e) {
                out[i] = 0;
            }
        }
        return out;
    }
}
