package com.x4d.archiver;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.ParcelFileDescriptor;
import android.system.Os;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;

/* JADX INFO: loaded from: classes9.dex */
final class OpenWith {
    OpenWith() {
    }

    static void created(MainActivity mainActivity, Bundle bundle) {
        if (bundle == null) {
            handle(mainActivity, mainActivity.getIntent());
        }
    }

    /* JADX WARN: Type inference failed for: r2v1, types: [com.x4d.archiver.OpenWith$1] */
    static void handle(final MainActivity mainActivity, Intent intent) {
        final Uri data;
        if (intent != null && "android.intent.action.VIEW".equals(intent.getAction()) && (intent.getFlags() & 1048576) == 0 && (data = intent.getData()) != null) {
            final Handler handler = new Handler(Looper.getMainLooper());
            new Thread() { // from class: com.x4d.archiver.OpenWith.1
                @Override // java.lang.Thread, java.lang.Runnable
                public void run() {
                    final String message;
                    final File fileLocate;
                    try {
                        fileLocate = OpenWith.locate(mainActivity, data);
                        message = null;
                    } catch (Exception e) {
                        message = e.getMessage();
                        fileLocate = null;
                    }
                    handler.post(new Runnable() { // from class: com.x4d.archiver.OpenWith.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (!mainActivity.isDestroyed()) {
                                if (fileLocate == null) {
                                    mainActivity.toast("Could not open this file: " + message);
                                    return;
                                }
                                DestPick.clear();
                                mainActivity.inSettings = false;
                                mainActivity.arc = null;
                                mainActivity.dir = fileLocate.getParentFile();
                                mainActivity.viewArchive(fileLocate, "");
                            }
                        }
                    });
                }
            }.start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:104:0x01cc  */
    /* JADX WARN: Code duplicated, block: B:105:0x01cf  */
    /* JADX WARN: Code duplicated, block: B:106:0x01d3  */
    /* JADX WARN: Code duplicated, block: B:107:0x0030 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:112:0x004a A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:12:0x0036 A[Catch: all -> 0x01c0, Exception -> 0x01c3, TryCatch #0 {all -> 0x01c0, blocks: (B:10:0x0030, B:12:0x0036, B:14:0x0044, B:16:0x004a, B:18:0x0050), top: B:107:0x0030 }] */
    /* JADX WARN: Code duplicated, block: B:14:0x0044 A[Catch: all -> 0x01c0, Exception -> 0x01c3, TRY_LEAVE, TryCatch #0 {all -> 0x01c0, blocks: (B:10:0x0030, B:12:0x0036, B:14:0x0044, B:16:0x004a, B:18:0x0050), top: B:107:0x0030 }] */
    /* JADX WARN: Code duplicated, block: B:18:0x0050 A[Catch: all -> 0x01c0, Exception -> 0x01c6, TRY_LEAVE, TryCatch #0 {all -> 0x01c0, blocks: (B:10:0x0030, B:12:0x0036, B:14:0x0044, B:16:0x004a, B:18:0x0050), top: B:107:0x0030 }] */
    /* JADX WARN: Code duplicated, block: B:21:0x0058  */
    /* JADX WARN: Code duplicated, block: B:7:0x001f  */
    public static File locate(MainActivity mainActivity, Uri uri) throws Exception {
        long j;
        Throwable th;
        Cursor cursorQuery;
        String str;
        File file;
        ParcelFileDescriptor parcelFileDescriptorOpenFileDescriptor;
        String path;
        int columnIndex;
        String string;
        long j2;
        boolean z = true;
        Cursor cursor = null;
        if ("file".equals(uri.getScheme())) {
            file = new File(uri.getPath());
            if (!file.canRead()) {
                j = -1;
                try {
                    cursorQuery = mainActivity.getContentResolver().query(uri, null, null, null, null);
                    if (cursorQuery == null) {
                        try {
                            try {
                                if (cursorQuery.moveToFirst()) {
                                    int columnIndex2 = cursorQuery.getColumnIndex("_display_name");
                                    columnIndex = cursorQuery.getColumnIndex("_size");
                                    string = columnIndex2 >= 0 ? cursorQuery.getString(columnIndex2) : null;
                                    if (columnIndex < 0) {
                                        try {
                                            if (cursorQuery.isNull(columnIndex)) {
                                                j2 = -1;
                                                str = string;
                                            } else {
                                                j2 = cursorQuery.getLong(columnIndex);
                                                str = string;
                                            }
                                        } catch (Exception e) {
                                            str = string;
                                            if (cursorQuery != null) {
                                                cursorQuery.close();
                                            }
                                        }
                                    } else {
                                        j2 = -1;
                                        str = string;
                                    }
                                } else {
                                    j2 = -1;
                                    str = null;
                                }
                            } catch (Throwable th2) {
                                th = th2;
                                cursor = cursorQuery;
                                if (cursor == null) {
                                    throw th;
                                }
                                cursor.close();
                                throw th;
                            }
                        } catch (Exception e2) {
                            str = null;
                        }
                    } else {
                        j2 = -1;
                        str = null;
                    }
                    if (cursorQuery != null) {
                        cursorQuery.close();
                        j = j2;
                    } else {
                        j = j2;
                    }
                } catch (Exception e3) {
                    cursorQuery = null;
                    str = null;
                } catch (Throwable th3) {
                    th = th3;
                }
                try {
                    parcelFileDescriptorOpenFileDescriptor = mainActivity.getContentResolver().openFileDescriptor(uri, "r");
                    try {
                        file = new File(Os.readlink("/proc/self/fd/" + parcelFileDescriptorOpenFileDescriptor.getFd()));
                        path = file.getPath();
                        if ((!path.startsWith("/storage/") || path.startsWith("/sdcard/")) && file.canRead()) {
                            parcelFileDescriptorOpenFileDescriptor.close();
                        } else {
                            parcelFileDescriptorOpenFileDescriptor.close();
                            String lastPathSegment = str == null ? uri.getLastPathSegment() : str;
                            if (lastPathSegment == null) {
                                lastPathSegment = "archive.zip";
                            }
                            String strSubstring = lastPathSegment.substring(lastPathSegment.lastIndexOf(47) + 1);
                            if (strSubstring.length() == 0 || strSubstring.equals(".") || strSubstring.equals("..")) {
                                strSubstring = "archive.zip";
                            }
                            File file2 = new File(Environment.getExternalStorageDirectory(), "Download/X4D Opened");
                            if ((!file2.isDirectory() && !file2.mkdirs()) || !file2.canWrite()) {
                                file2 = new File(mainActivity.getCacheDir(), "opened");
                                file2.mkdirs();
                            }
                            file = new File(file2, strSubstring);
                            int iLastIndexOf = strSubstring.lastIndexOf(46);
                            int i = 1;
                            while (file.exists()) {
                                if (j < 0 || file.length() != j || !same(mainActivity, uri, file)) {
                                    file = new File(file2, iLastIndexOf > 0 ? strSubstring.substring(0, iLastIndexOf) + "_" + i + strSubstring.substring(iLastIndexOf) : strSubstring + "_" + i);
                                    i++;
                                }
                            }
                            InputStream inputStreamOpenInputStream = mainActivity.getContentResolver().openInputStream(uri);
                            try {
                                FileOutputStream fileOutputStream = new FileOutputStream(file);
                                try {
                                    byte[] bArr = new byte[262144];
                                    for (int i2 = inputStreamOpenInputStream.read(bArr); i2 > 0; i2 = inputStreamOpenInputStream.read(bArr)) {
                                        fileOutputStream.write(bArr, 0, i2);
                                    }
                                    try {
                                        fileOutputStream.close();
                                        inputStreamOpenInputStream.close();
                                    } catch (Throwable th4) {
                                        th = th4;
                                        inputStreamOpenInputStream.close();
                                        if (!z) {
                                            file.delete();
                                        }
                                        throw th;
                                    }
                                } catch (Throwable th5) {
                                    fileOutputStream.close();
                                    throw th5;
                                }
                            } catch (Throwable th6) {
                                th = th6;
                                z = false;
                            }
                        }
                    } catch (Throwable th7) {
                        parcelFileDescriptorOpenFileDescriptor.close();
                        throw th7;
                    }
                } catch (Exception e4) {
                }
            }
        } else {
            j = -1;
            cursorQuery = mainActivity.getContentResolver().query(uri, null, null, null, null);
            if (cursorQuery == null) {
                j2 = -1;
                str = null;
            } else if (cursorQuery.moveToFirst()) {
                int columnIndex3 = cursorQuery.getColumnIndex("_display_name");
                columnIndex = cursorQuery.getColumnIndex("_size");
                if (columnIndex3 >= 0) {
                }
                if (columnIndex < 0) {
                    j2 = -1;
                    str = string;
                } else if (cursorQuery.isNull(columnIndex)) {
                    j2 = cursorQuery.getLong(columnIndex);
                    str = string;
                } else {
                    j2 = -1;
                    str = string;
                }
            } else {
                j2 = -1;
                str = null;
            }
            if (cursorQuery != null) {
                cursorQuery.close();
                j = j2;
            } else {
                j = j2;
            }
            parcelFileDescriptorOpenFileDescriptor = mainActivity.getContentResolver().openFileDescriptor(uri, "r");
            file = new File(Os.readlink("/proc/self/fd/" + parcelFileDescriptorOpenFileDescriptor.getFd()));
            path = file.getPath();
            if (path.startsWith("/storage/")) {
                parcelFileDescriptorOpenFileDescriptor.close();
            } else {
                parcelFileDescriptorOpenFileDescriptor.close();
            }
        }
        return file;
    }

    private static boolean same(MainActivity mainActivity, Uri uri, File file) throws Exception {
        BufferedInputStream bufferedInputStream = new BufferedInputStream(mainActivity.getContentResolver().openInputStream(uri), 65536);
        BufferedInputStream bufferedInputStream2 = new BufferedInputStream(new FileInputStream(file), 65536);
        try {
            for (int i = bufferedInputStream.read(); i == bufferedInputStream2.read(); i = bufferedInputStream.read()) {
                if (i < 0) {
                    bufferedInputStream.close();
                    bufferedInputStream2.close();
                    return true;
                }
            }
            bufferedInputStream.close();
            bufferedInputStream2.close();
            return false;
        } catch (Throwable th) {
            bufferedInputStream.close();
            bufferedInputStream2.close();
            throw th;
        }
    }
}
