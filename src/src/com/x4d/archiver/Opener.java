package com.x4d.archiver;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/* JADX INFO: loaded from: classes11.dex */
final class Opener {
    private static final List<String> TEXT = Arrays.asList("txt text md markdown rst log csv tsv json json5 jsonl xml yml yaml toml ini cfg conf properties prop env c h cc cpp cxx hpp hh m mm rs go java kt kts scala groovy gradle swift dart py pyw rb php pl pm lua r jl js mjs cjs ts tsx jsx vue svelte html htm xhtml css scss sass less svg sh bash zsh fish bat cmd ps1 rc mk mak cmake ninja asm s smali sql graphql proto thrift cs fs vb clj cljs ex exs erl hrl hs lhs ml mli nim zig v sv vhd vhdl tcl lisp el scm f f90 pas d diff patch srt vtt ass lrc m3u m3u8 cue nfo tex bib adoc org pem crt pub asc md5 sha1 sha256 sfv gitignore gitattributes gitmodules editorconfig dockerfile makefile license readme changelog lock rules te".split(" "));
    private static final List<String> PACKAGES = Arrays.asList("apk", "apks", "xapk", "apkm");

    Opener() {
    }

    static String ext(String str) {
        return str.substring(str.lastIndexOf(46) + 1).toLowerCase(Locale.ROOT);
    }

    static boolean open(Activity activity, File file) {
        boolean zOpen = Bin.open(activity, file);
        if (zOpen) {
            return zOpen;
        }
        String strExt = ext(file.getName());
        if (PACKAGES.contains(strExt)) {
            if ("apk".equals(strExt)) {
                OpenSheet.show(activity, file);
                return true;
            }
            start(activity, ApkInstall.class, file);
            return true;
        }
        if (TEXT.contains(strExt) || "*/*".equals(Files.mime(file.getName()))) {
            start(activity, TextViewer.class, file);
            return true;
        }
        return false;
    }

    static void start(Activity activity, Class<?> cls, File file) {
        activity.startActivity(new Intent(activity, cls).putExtra("path", file.getAbsolutePath()));
    }

    static File fetch(Context context, Intent intent) throws IOException {
        String lastPathSegment;
        File file;
        String str = null;
        String stringExtra = intent.getStringExtra("path");
        Uri data = intent.getData();
        if (stringExtra == null && data != null && ("file".equals(data.getScheme()) || "com.x4d.archiver.files".equals(data.getAuthority()))) {
            stringExtra = data.getPath();
        }
        if (stringExtra != null) {
            file = new File(stringExtra).getCanonicalFile();
            String path = file.getPath();
            String canonicalPath = context.getFilesDir().getCanonicalPath();
            String canonicalPath2 = new File(context.getFilesDir().getParentFile(), "shared_prefs").getCanonicalPath();
            if (path.startsWith(canonicalPath + "/") || path.startsWith(canonicalPath2 + "/")) {
                throw new IOException("Private app file");
            }
        } else {
            if (data == null) {
                throw new IOException("No file to open");
            }
            try {
                Cursor cursorQuery = context.getContentResolver().query(data, new String[]{"_display_name"}, null, null, null);
                if (cursorQuery != null) {
                    lastPathSegment = cursorQuery.moveToFirst() ? cursorQuery.getString(0) : null;
                    try {
                        cursorQuery.close();
                    } catch (Exception e) {
                        str = lastPathSegment;
                        lastPathSegment = str;
                    }
                } else {
                    lastPathSegment = null;
                }
            } catch (Exception e2) {
            }
            if (lastPathSegment == null) {
                lastPathSegment = data.getLastPathSegment();
            }
            if (lastPathSegment == null) {
                lastPathSegment = "file";
            }
            String name = new File(lastPathSegment).getName();
            File file2 = new File(context.getCacheDir(), "viewer");
            clear(file2);
            file2.mkdirs();
            file = new File(file2, name);
            InputStream inputStreamOpenInputStream = context.getContentResolver().openInputStream(data);
            if (inputStreamOpenInputStream == null) {
                throw new IOException("Cannot read the file");
            }
            try {
                FileOutputStream fileOutputStream = new FileOutputStream(file);
                try {
                    byte[] bArr = new byte[65536];
                    while (true) {
                        int i = inputStreamOpenInputStream.read(bArr);
                        if (i <= 0) {
                            break;
                        }
                        fileOutputStream.write(bArr, 0, i);
                    }
                    fileOutputStream.close();
                    inputStreamOpenInputStream.close();
                } catch (Throwable th) {
                    fileOutputStream.close();
                    throw th;
                }
            } catch (Throwable th2) {
                inputStreamOpenInputStream.close();
                throw th2;
            }
        }
        return file;
    }

    static void clear(File file) {
        File[] fileArrListFiles = file.listFiles();
        if (fileArrListFiles != null) {
            for (File file2 : fileArrListFiles) {
                clear(file2);
                file2.delete();
            }
        }
    }
}
