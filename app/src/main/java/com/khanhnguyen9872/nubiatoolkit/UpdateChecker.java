package com.khanhnguyen9872.nubiatoolkit;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Checks GitHub Releases API for newer versions of Nubia Toolkit, downloads the APK
 * in-app with live progress, and installs it automatically via Root (pm install -r)
 * when Root is available, or opens the system PackageInstaller otherwise.
 */
public final class UpdateChecker {

    public static final String KEY_AUTO_CHECK_UPDATE = "pref_auto_check_update";
    private static final String PREF_NAME = "com.khanhnguyen9872.nubiatoolkit_preferences";
    private static final String KEY_USE_ROOT = "pref_use_root";
    private static final String LATEST_RELEASE_API =
            "https://api.github.com/repos/KhanhNguyen9872/NubiaToolkit/releases/latest";
    private static final String FALLBACK_RELEASES_URL =
            "https://github.com/KhanhNguyen9872/NubiaToolkit/releases";
    private static final int MAX_REDIRECTS = 5;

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
                conn = openConnectionFollowRedirects(LATEST_RELEASE_API, currentVersion, true);
                if (conn == null || conn.getResponseCode() != HttpURLConnection.HTTP_OK) {
                    if (manual) postToast(activity, R.string.msg_update_check_failed);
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

                if (tagName.isEmpty()) {
                    if (manual) postToast(activity, R.string.msg_update_check_failed);
                    return;
                }

                final String finalApkUrl = apkUrl;
                if (isNewerVersion(tagName, currentVersion)) {
                    activity.runOnUiThread(() -> showUpdateDialog(
                            activity, currentVersion, tagName, body, finalApkUrl, htmlUrl));
                } else if (manual) {
                    postToast(activity, R.string.msg_update_up_to_date);
                }
            } catch (Throwable ignored) {
                if (manual) postToast(activity, R.string.msg_update_check_failed);
            } finally {
                if (conn != null) conn.disconnect();
            }
        }, "NTKUpdateCheck");
        worker.setDaemon(true);
        worker.start();
    }

    private static HttpURLConnection openConnectionFollowRedirects(String urlStr, String currentVersion, boolean isJsonApi) throws Exception {
        String current = urlStr;
        for (int i = 0; i <= MAX_REDIRECTS; i++) {
            URL url = new URL(current);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(15000);
            conn.setRequestProperty("User-Agent", "NubiaToolkit-Android/" + currentVersion);
            if (isJsonApi) {
                conn.setRequestProperty("Accept", "application/vnd.github+json");
            }
            int code = conn.getResponseCode();
            if (code == HttpURLConnection.HTTP_MOVED_PERM
                    || code == HttpURLConnection.HTTP_MOVED_TEMP
                    || code == HttpURLConnection.HTTP_SEE_OTHER
                    || code == 307 || code == 308) {
                String loc = conn.getHeaderField("Location");
                conn.disconnect();
                if (loc == null || loc.isEmpty()) return null;
                current = new URL(url, loc).toString();
                continue;
            }
            return conn;
        }
        return null;
    }

    private static void showUpdateDialog(
            final Activity activity,
            String currentVersion,
            String latestTag,
            String changelog,
            final String apkUrl,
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
                .setPositiveButton(R.string.btn_update_download, (d, w) -> {
                    if (apkUrl != null && !apkUrl.isEmpty()) {
                        downloadAndInstall(activity, apkUrl, cleanLatest);
                    } else {
                        openUrl(activity, releasePageUrl);
                    }
                })
                .setNegativeButton(R.string.btn_update_later, null)
                .setNeutralButton(R.string.btn_update_release_page, (d, w) -> openUrl(activity, releasePageUrl));

        builder.show();
    }

    @SuppressWarnings("deprecation")
    private static void downloadAndInstall(final Activity activity, final String apkUrl, final String versionLabel) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;

        final ProgressDialog progress = new ProgressDialog(activity);
        progress.setTitle(R.string.title_downloading_update);
        progress.setMessage(activity.getString(R.string.msg_downloading_update, versionLabel));
        progress.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
        progress.setIndeterminate(true);
        progress.setCancelable(false);
        progress.show();

        final String currentVersion = getInstalledVersionName(activity);

        Thread t = new Thread(() -> {
            HttpURLConnection conn = null;
            File targetFile = ApkFileProvider.getUpdateApkFile(activity);
            File partFile = new File(targetFile.getParentFile(), targetFile.getName() + ".part");
            try {
                conn = openConnectionFollowRedirects(apkUrl, currentVersion, false);
                if (conn == null || conn.getResponseCode() != HttpURLConnection.HTTP_OK) {
                    dismissAndToast(activity, progress, R.string.msg_update_download_failed);
                    return;
                }

                final int totalBytes = conn.getContentLength();
                if (totalBytes > 0) {
                    activity.runOnUiThread(() -> {
                        if (progress.isShowing()) {
                            progress.setIndeterminate(false);
                            progress.setMax(100);
                            progress.setProgress(0);
                        }
                    });
                }

                long downloaded = 0;
                int lastPct = -1;
                try (InputStream in = new BufferedInputStream(conn.getInputStream());
                     FileOutputStream out = new FileOutputStream(partFile)) {
                    byte[] buf = new byte[16384];
                    int read;
                    while ((read = in.read(buf)) != -1) {
                        out.write(buf, 0, read);
                        downloaded += read;
                        if (totalBytes > 0) {
                            final int pct = (int) Math.min(100, (downloaded * 100L) / totalBytes);
                            if (pct != lastPct) {
                                lastPct = pct;
                                activity.runOnUiThread(() -> {
                                    if (progress.isShowing()) progress.setProgress(pct);
                                });
                            }
                        }
                    }
                    out.flush();
                }

                if (!isValidApkZip(partFile)) {
                    partFile.delete();
                    dismissAndToast(activity, progress, R.string.msg_update_download_failed);
                    return;
                }
                if (targetFile.exists()) targetFile.delete();
                if (!partFile.renameTo(targetFile)) {
                    partFile.delete();
                    dismissAndToast(activity, progress, R.string.msg_update_download_failed);
                    return;
                }

                // Attempt direct Root install if Use Root is enabled or root access is already granted
                SharedPreferences prefs = activity.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
                boolean tryRoot = prefs.getBoolean(KEY_USE_ROOT, false) || isRootGrantedQuietly();
                if (tryRoot) {
                    activity.runOnUiThread(() -> {
                        if (progress.isShowing()) {
                            progress.setIndeterminate(true);
                            progress.setMessage(activity.getString(R.string.msg_installing_root));
                        }
                    });
                    if (installViaRoot(targetFile)) {
                        activity.runOnUiThread(() -> {
                            safeDismiss(progress);
                            Toast.makeText(activity, R.string.msg_update_installed_root, Toast.LENGTH_LONG).show();
                        });
                        return;
                    }
                }

                // Fallback (or non-root): launch Android PackageInstaller UI for the user to confirm
                activity.runOnUiThread(() -> {
                    safeDismiss(progress);
                    launchPackageInstaller(activity);
                });
            } catch (Throwable ignored) {
                partFile.delete();
                dismissAndToast(activity, progress, R.string.msg_update_download_failed);
            } finally {
                if (conn != null) conn.disconnect();
            }
        }, "NTKUpdateDownload");
        t.setDaemon(true);
        t.start();
    }

    private static boolean isValidApkZip(File file) {
        if (file == null || !file.exists() || file.length() < 4096) return false;
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] magic = new byte[4];
            if (fis.read(magic) != 4) return false;
            return magic[0] == 0x50 && magic[1] == 0x4B && magic[2] == 0x03 && magic[3] == 0x04;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isRootGrantedQuietly() {
        Process p = null;
        try {
            p = Runtime.getRuntime().exec(new String[]{"su", "-c", "id"});
            return p.waitFor() == 0;
        } catch (Throwable ignored) {
            return false;
        } finally {
            if (p != null) p.destroy();
        }
    }

    private static boolean installViaRoot(File apkFile) {
        Process p = null;
        try {
            String src = apkFile.getAbsolutePath().replace("'", "'\\''");
            String tmp = "/data/local/tmp/ntk_update.apk";
            // Copy to /data/local/tmp so pm/package-manager daemon can always read it cleanly,
            // install in-place, clean up, and relaunch MainActivity if Android stops our process.
            String cmd = "cp '" + src + "' " + tmp
                    + " && chmod 644 " + tmp
                    + " && OUT=$(pm install -r " + tmp + " 2>&1)"
                    + "; RC=$?; rm -f " + tmp
                    + "; echo \"$OUT\"; [ $RC -eq 0 ] && echo \"$OUT\" | grep -qi Success"
                    + " && (sleep 1; am start -n com.khanhnguyen9872.nubiatoolkit/.MainActivity >/dev/null 2>&1 &)"
                    + "; exit $RC";
            p = Runtime.getRuntime().exec(new String[]{"su", "-c", cmd});
            StringBuilder out = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
                String line;
                while ((line = br.readLine()) != null) {
                    out.append(line).append('\n');
                }
            }
            int rc = p.waitFor();
            return rc == 0 && out.toString().toLowerCase().contains("success");
        } catch (Throwable ignored) {
            return false;
        } finally {
            if (p != null) p.destroy();
        }
    }

    private static void launchPackageInstaller(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(ApkFileProvider.UPDATE_APK_URI, "application/vnd.android.package-archive");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
            activity.startActivity(intent);
        } catch (Throwable t) {
            try {
                Intent fallback = new Intent(Intent.ACTION_INSTALL_PACKAGE);
                fallback.setData(ApkFileProvider.UPDATE_APK_URI);
                fallback.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
                activity.startActivity(fallback);
            } catch (Throwable ignored) {
                Toast.makeText(activity, R.string.msg_update_install_failed, Toast.LENGTH_LONG).show();
            }
        }
    }

    @SuppressWarnings("deprecation")
    private static void dismissAndToast(final Activity activity, final ProgressDialog progress, final int msgResId) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        activity.runOnUiThread(() -> {
            safeDismiss(progress);
            if (!activity.isFinishing() && !activity.isDestroyed()) {
                Toast.makeText(activity, msgResId, Toast.LENGTH_LONG).show();
            }
        });
    }

    @SuppressWarnings("deprecation")
    private static void safeDismiss(ProgressDialog progress) {
        try {
            if (progress != null && progress.isShowing()) progress.dismiss();
        } catch (Throwable ignored) {
        }
    }

    private static void postToast(final Activity activity, final int msgResId) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        activity.runOnUiThread(() -> {
            if (!activity.isFinishing() && !activity.isDestroyed()) {
                Toast.makeText(activity, msgResId, Toast.LENGTH_SHORT).show();
            }
        });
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
