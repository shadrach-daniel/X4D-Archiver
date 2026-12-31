package com.x4d.archiver;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/* JADX INFO: loaded from: classes13.dex */
final class Bin {
    static final String EXTRA = "x4dhex";
    static File archive;
    static String entry;
    static boolean hidden;
    static String source;
    static final String TOKEN = UUID.randomUUID().toString();
    private static final List<String> EXT = Arrays.asList("bin so dex odex vdex oat art dat img elf o a ko class arsc exe dll sys rom efi mbn dtb dtbo nib pak obb db sqlite sav assets bundle unity3d wasm dylib pyc mo res raw fw hcd ttf otf".split(" "));
    static String password = "";

    Bin() {
    }

    static boolean externalBinary(Activity activity, Intent intent) {
        String string;
        Cursor cursorQuery;
        Uri data = intent.getData();
        if (data == null) {
            return false;
        }
        try {
            String lastPathSegment = data.getLastPathSegment();
            if (!"content".equals(data.getScheme()) || (cursorQuery = activity.getContentResolver().query(data, new String[]{"_display_name"}, null, null, null)) == null) {
                string = lastPathSegment;
            } else {
                try {
                    string = (!cursorQuery.moveToFirst() || cursorQuery.getString(0) == null) ? lastPathSegment : cursorQuery.getString(0);
                } finally {
                    cursorQuery.close();
                }
            }
            if (string != null && string.indexOf(46) >= 0 && EXT.contains(Opener.ext(string))) {
                return true;
            }
        } catch (Exception e) {
        }
        try {
            InputStream inputStreamOpenInputStream = activity.getContentResolver().openInputStream(data);
            if (inputStreamOpenInputStream == null) {
                return false;
            }
            try {
                byte[] bArr = new byte[8192];
                int i = inputStreamOpenInputStream.read(bArr);
                for (int i2 = 0; i2 < i; i2++) {
                    if (bArr[i2] == 0) {
                        return true;
                    }
                }
                return false;
            } finally {
                inputStreamOpenInputStream.close();
            }
        } catch (Exception e2) {
            return false;
        }
    }

    static boolean open(Activity activity, File file) {
        if (!EXT.contains(Opener.ext(file.getName())) && (!"*/*".equals(Files.mime(file.getName())) || !looksBinary(file))) {
            return false;
        }
        archive = null;
        source = null;
        try {
            String str = new File(activity.getCacheDir(), "view").getCanonicalPath() + "/";
            if ((activity instanceof MainActivity) && file.getCanonicalPath().startsWith(str)) {
                MainActivity mainActivity = (MainActivity) activity;
                if (mainActivity.arc != null) {
                    archive = mainActivity.arc;
                    entry = mainActivity.arcPrefix + file.getName();
                    password = mainActivity.arcPw;
                    hidden = mainActivity.arcHidden;
                    source = file.getAbsolutePath();
                }
            }
        } catch (IOException e) {
            archive = null;
        }
        activity.startActivity(new Intent(activity, (Class<?>) TextViewer.class).putExtra("path", file.getAbsolutePath()).putExtra(EXTRA, TOKEN));
        return true;
    }

    private static boolean looksBinary(File file) {
        try {
            FileInputStream fileInputStream = new FileInputStream(file);
            try {
                byte[] bArr = new byte[8192];
                int i = fileInputStream.read(bArr);
                for (int i2 = 0; i2 < i; i2++) {
                    if (bArr[i2] == 0) {
                        return true;
                    }
                }
                return false;
            } finally {
                fileInputStream.close();
            }
        } catch (IOException e) {
            return false;
        }
    }

    static void copy(File file, File file2) throws IOException {
        FileInputStream fileInputStream = new FileInputStream(file);
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(file2);
            try {
                byte[] bArr = new byte[65536];
                while (true) {
                    int i = fileInputStream.read(bArr);
                    if (i <= 0) {
                        fileOutputStream.close();
                        fileInputStream.close();
                        return;
                    }
                    fileOutputStream.write(bArr, 0, i);
                }
            } catch (Throwable th) {
                fileOutputStream.close();
                throw th;
            }
        } catch (Throwable th2) {
            fileInputStream.close();
            throw th2;
        }
    }

    private static boolean same(File file, File file2) throws IOException {
        int i;
        boolean z = false;
        if (file2.isFile() && file.length() == file2.length()) {
            BufferedInputStream bufferedInputStream = new BufferedInputStream(new FileInputStream(file));
            try {
                bufferedInputStream = new BufferedInputStream(new FileInputStream(file2));
                do {
                    try {
                        i = bufferedInputStream.read();
                        if (i < 0) {
                            z = true;
                            bufferedInputStream.close();
                        }
                    } finally {
                        bufferedInputStream.close();
                    }
                } while (i == bufferedInputStream.read());
                bufferedInputStream.close();
            } catch (Throwable th) {
                bufferedInputStream.close();
                throw th;
            }
        }
        return z;
    }

    static void writeBack(Activity activity, File file) throws Exception {
        File file2 = new File(activity.getCacheDir(), "binedit/" + System.currentTimeMillis());
        File file3 = new File(file2, "in");
        try {
            File file4 = new File(file3, entry);
            if (!file4.getCanonicalPath().startsWith(file3.getCanonicalPath() + "/")) {
                throw new IOException("Unsafe entry name");
            }
            file4.getParentFile().mkdirs();
            copy(file, file4);
            File file5 = new File(archive.getPath() + ".bak");
            if (!file5.exists()) {
                copy(archive, file5);
            }
            String lowerCase = archive.getName().toLowerCase();
            ArrayList arrayList = new ArrayList();
            arrayList.add(activity.getApplicationInfo().nativeLibraryDir + "/libx4dz.so");
            arrayList.add("a");
            arrayList.add("-y");
            arrayList.add("-bsp1");
            if (password.length() > 0) {
                arrayList.add("-p" + password);
                if (lowerCase.endsWith(".7z") && hidden) {
                    arrayList.add("-mhe=on");
                }
                if (lowerCase.endsWith(".zip")) {
                    arrayList.add("-mem=AES256");
                }
            }
            arrayList.add("--");
            arrayList.add(archive.getAbsolutePath());
            arrayList.add("*");
            ProcessBuilder processBuilderRedirectErrorStream = new ProcessBuilder(arrayList).directory(file3).redirectErrorStream(true);
            processBuilderRedirectErrorStream.environment().put("HOME", activity.getFilesDir().getAbsolutePath());
            processBuilderRedirectErrorStream.environment().put("TMPDIR", activity.getCacheDir().getAbsolutePath());
            processBuilderRedirectErrorStream.environment().put("LOGNAME", "X4DACHIVER ");
            processBuilderRedirectErrorStream.environment().put("HOSTNAME", "X4D");
            Process processStart = processBuilderRedirectErrorStream.start();
            processStart.getOutputStream().close();
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            InputStream inputStream = processStart.getInputStream();
            byte[] bArr = new byte[4096];
            while (true) {
                int i = inputStream.read(bArr);
                if (i <= 0) {
                    break;
                } else if (byteArrayOutputStream.size() < 100000) {
                    byteArrayOutputStream.write(bArr, 0, i);
                }
            }
            if (processStart.waitFor() != 0) {
                throw new IOException(byteArrayOutputStream.toString("UTF-8").trim());
            }
            File file6 = new File(file2, "check");
            file6.mkdirs();
            if (Run.zip(activity, "e", "-y", "-spd", "-p" + password, "-o" + file6.getPath(), "--", archive.getAbsolutePath(), entry).code != 0 || !same(file, new File(file6, file4.getName()))) {
                throw new IOException("The archive did not read back the same. The original is kept as " + file5.getName());
            }
            Opener.clear(file2);
            file2.delete();
        } catch (Throwable th) {
            Opener.clear(file2);
            file2.delete();
            throw th;
        }
    }
}
