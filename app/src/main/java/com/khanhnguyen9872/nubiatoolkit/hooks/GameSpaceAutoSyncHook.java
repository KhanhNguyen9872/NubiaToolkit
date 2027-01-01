/*
 * Portions of this file are derived from:
 * https://github.com/KahramanEdit/GameSpace-Auto-Sync
 *
 * MIT License
 *
 * Copyright (c) 2026 Clenix/Kahraman
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package com.khanhnguyen9872.nubiatoolkit.hooks;

import android.app.Application;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.text.TextUtils;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.HashSet;
import java.util.Set;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * Automatically backs up added Game Space packages from AppAddProvider to a persistent
 * local snapshot file inside GameSpace's files directory, and restores any missing installed
 * apps automatically if the AppAddProvider DB gets wiped (e.g. after Safe Mode).
 *
 * Verified URI on NX769J GameSpace.apk: content://cn.nubia.gamelauncher.db.AppAddProvider/appadd
 */
public class GameSpaceAutoSyncHook extends BaseHook {

    private static final Uri APPADD_URI = Uri.parse("content://cn.nubia.gamelauncher.db.AppAddProvider/appadd");
    private static final String BACKUP_FILENAME = "ntk_gamespace_library_backup.txt";

    @Override
    public boolean shouldHook(LoadPackageParam lpparam) {
        return lpparam.packageName.equals("cn.nubia.gamelauncher");
    }

    private boolean isAutoSyncEnabled() {
        return HookUtils.isFlagEnabled(HookUtils.getSettings(), 25);
    }

    @Override
    public void hook(LoadPackageParam lpparam) throws Throwable {
        try {
            XposedHelpers.findAndHookMethod(
                "android.app.Instrumentation",
                lpparam.classLoader,
                "callApplicationOnCreate",
                Application.class,
                new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        final Application app = (Application) param.args[0];
                        if (app == null) return;
                        new Thread(() -> {
                            try {
                                Thread.sleep(3000L);
                                if (isAutoSyncEnabled()) {
                                    syncAndBackup(app);
                                }
                            } catch (Throwable t) {
                                XposedBridge.log("NubiaToolkit: GameSpaceAutoSync error: " + t.getMessage());
                            }
                        }, "NTKGameSpaceSync").start();
                    }
                }
            );
        } catch (Throwable t) {
            XposedBridge.log("NubiaToolkit: GameSpaceAutoSync hook failed: " + t.getMessage());
        }
    }

    private void syncAndBackup(Application app) {
        ContentResolver cr = app.getContentResolver();
        File backupFile = new File(app.getFilesDir(), BACKUP_FILENAME);
        Set<String> currentAdded = readAddedPackages(cr);
        Set<String> backedUp = readBackupFile(backupFile);

        // If DB has significantly fewer entries than backup (e.g. wiped after Safe Mode), restore missing installed apps
        if (!backedUp.isEmpty() && currentAdded.size() < backedUp.size()) {
            int restored = 0;
            for (String pkg : backedUp) {
                if (currentAdded.contains(pkg)) continue;
                if (restorePackage(app, cr, pkg)) {
                    currentAdded.add(pkg);
                    restored++;
                }
            }
            if (restored > 0) {
                XposedBridge.log("NubiaToolkit: GameSpaceAutoSync restored " + restored + " apps");
            }
        }

        // Persist updated library snapshot when non-empty
        if (!currentAdded.isEmpty()) {
            writeBackupFile(backupFile, currentAdded);
        }
    }

    private Set<String> readAddedPackages(ContentResolver cr) {
        Set<String> pkgs = new HashSet<>();
        Cursor c = null;
        try {
            c = cr.query(APPADD_URI, null, "isAdd = 1", null, null);
            if (c != null) {
                int compIdx = c.getColumnIndex("component");
                while (c.moveToNext()) {
                    if (compIdx >= 0) {
                        String comp = c.getString(compIdx);
                        if (!TextUtils.isEmpty(comp)) {
                            int sep = comp.indexOf(',');
                            if (sep < 0) sep = comp.indexOf('/');
                            String pkg = (sep > 0) ? comp.substring(0, sep) : comp;
                            if (!TextUtils.isEmpty(pkg)) pkgs.add(pkg.trim());
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        } finally {
            if (c != null) c.close();
        }
        return pkgs;
    }

    private boolean restorePackage(Application app, ContentResolver cr, String pkg) {
        try {
            Intent launch = app.getPackageManager().getLaunchIntentForPackage(pkg);
            if (launch == null || launch.getComponent() == null) return false;

            boolean exists = false;
            Cursor q = cr.query(APPADD_URI, null, "component LIKE ?", new String[]{pkg + ",%"}, null);
            if (q != null) {
                try {
                    exists = q.getCount() > 0;
                } finally {
                    q.close();
                }
            }
            if (exists) {
                ContentValues cv = new ContentValues();
                cv.put("isAdd", 1);
                cr.update(APPADD_URI, cv, "component LIKE ?", new String[]{pkg + ",%"});
            } else {
                ContentValues cv = new ContentValues();
                cv.put("component", launch.getComponent().flattenToString().replace('/', ','));
                cv.put("isAdd", 1);
                cv.put("isGame", 1);
                cv.put("gamename", pkg);
                cr.insert(APPADD_URI, cv);
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private Set<String> readBackupFile(File file) {
        Set<String> set = new HashSet<>();
        if (!file.exists()) return set;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String s = line.trim();
                if (!s.isEmpty()) set.add(s);
            }
        } catch (Throwable ignored) {
        }
        return set;
    }

    private void writeBackupFile(File file, Set<String> pkgs) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, false))) {
            for (String p : pkgs) {
                bw.write(p);
                bw.newLine();
            }
        } catch (Throwable ignored) {
        }
    }
}
