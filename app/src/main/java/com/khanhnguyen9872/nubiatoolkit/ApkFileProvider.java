package com.khanhnguyen9872.nubiatoolkit;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;

import java.io.File;
import java.io.FileNotFoundException;

/**
 * Lightweight zero-dependency ContentProvider that securely serves ONLY the downloaded
 * update APK from internal cache to Android's PackageInstaller.
 */
public class ApkFileProvider extends ContentProvider {

    public static final String AUTHORITY = "com.khanhnguyen9872.nubiatoolkit.apkprovider";
    public static final Uri UPDATE_APK_URI = Uri.parse("content://" + AUTHORITY + "/update.apk");
    private static final String APK_MIME = "application/vnd.android.package-archive";

    public static File getUpdateApkFile(Context context) {
        File dir = new File(context.getCacheDir(), "updates");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return new File(dir, "nubiatoolkit-update.apk");
    }

    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public String getType(Uri uri) {
        return APK_MIME;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        if (uri == null || !"/update.apk".equals(uri.getPath()) || getContext() == null) {
            return null;
        }
        File file = getUpdateApkFile(getContext());
        if (!file.exists()) return null;

        String[] cols = (projection != null && projection.length > 0)
                ? projection
                : new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE};
        MatrixCursor cursor = new MatrixCursor(cols, 1);
        Object[] row = new Object[cols.length];
        for (int i = 0; i < cols.length; i++) {
            if (OpenableColumns.DISPLAY_NAME.equals(cols[i])) {
                row[i] = "NubiaToolkit-update.apk";
            } else if (OpenableColumns.SIZE.equals(cols[i])) {
                row[i] = file.length();
            }
        }
        cursor.addRow(row);
        return cursor;
    }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        if (uri == null || !"/update.apk".equals(uri.getPath()) || getContext() == null) {
            throw new FileNotFoundException("Invalid URI");
        }
        File file = getUpdateApkFile(getContext());
        if (!file.exists() || !file.isFile()) {
            throw new FileNotFoundException("Update APK not found");
        }
        return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY);
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) { return null; }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) { return 0; }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) { return 0; }
}
