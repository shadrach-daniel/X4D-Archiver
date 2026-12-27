package com.x4d.archiver;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.security.keystore.KeyGenParameterSpec;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/* JADX INFO: loaded from: classes11.dex */
final class Compile {
    private static final int ICON = 99;

    Compile() {
    }

    static boolean isPackage(String str) {
        return str.toLowerCase(Locale.US).matches(".*\\.(apk|apks|xapk|apkm)");
    }

    private static boolean isBundle(String str) {
        return str.toLowerCase(Locale.US).matches(".*\\.(apks|xapk|apkm)");
    }

    static boolean menu(Activity activity, File file) {
        MainActivity mainActivity = (MainActivity) activity;
        if (!isPackage(file.getName()) || !file.getParentFile().equals(mainActivity.dir)) {
            return false;
        }
        mainActivity.fileMenu(new MainActivity.Item(file.getName(), false, file.length(), file.lastModified()));
        return true;
    }

    static void install(MainActivity mainActivity, File file) {
        if (!file.getName().toLowerCase(Locale.US).endsWith(".apk")) {
            mainActivity.startActivity(new Intent(mainActivity, (Class<?>) ApkInstall.class).putExtra("path", file.getPath()));
        } else {
            mainActivity.external(file, true);
        }
    }

    static void add(Sheet sheet, final Activity activity, final File file) {
        if (isBundle(file.getName())) {
            sheet.item(ICON, "Compile to APK", new Runnable() { // from class: com.x4d.archiver.Compile.1
                @Override // java.lang.Runnable
                public void run() {
                    Compile.start((MainActivity) activity, file);
                }
            });
        }
    }

    static Drawable icon(int i, Drawable drawable) {
        return i != ICON ? drawable : new Drawable() { // from class: com.x4d.archiver.Compile.2
            @Override // android.graphics.drawable.Drawable
            public void draw(Canvas canvas) {
                Rect bounds = getBounds();
                Paint paint = new Paint(1);
                paint.setColor(-1);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(bounds.width() / 12.0f);
                float fWidth = bounds.width();
                float fHeight = bounds.height();
                float f = bounds.left;
                float f2 = bounds.top;
                canvas.drawRect(f + (0.2f * fWidth), f2 + (0.55f * fHeight), f + (0.8f * fWidth), f2 + (0.9f * fHeight), paint);
                canvas.drawLine(f + (fWidth * 0.5f), f2 + (0.08f * fHeight), f + (fWidth * 0.5f), f2 + (0.42f * fHeight), paint);
                canvas.drawLine(f + (0.32f * fWidth), f2 + (fHeight * 0.25f), f + (fWidth * 0.5f), f2 + (fHeight * 0.43f), paint);
                canvas.drawLine(f + (0.68f * fWidth), f2 + (fHeight * 0.25f), f + (fWidth * 0.5f), f2 + (fHeight * 0.43f), paint);
            }

            @Override // android.graphics.drawable.Drawable
            public void setAlpha(int i2) {
            }

            @Override // android.graphics.drawable.Drawable
            public void setColorFilter(ColorFilter colorFilter) {
            }

            @Override // android.graphics.drawable.Drawable
            public int getOpacity() {
                return -3;
            }
        };
    }

    /* JADX INFO: renamed from: com.x4d.archiver.Compile$3, reason: invalid class name */
    class AnonymousClass3 extends Thread {
        final /* synthetic */ Cascade val$busy;
        final /* synthetic */ File val$from;
        final /* synthetic */ MainActivity val$m;

        AnonymousClass3(MainActivity mainActivity, File file, Cascade cascade) {
            this.val$m = mainActivity;
            this.val$from = file;
            this.val$busy = cascade;
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
            final String str;
            final File file;
            File file2 = new File(this.val$m.getCacheDir(), "compile");
            try {
                try {
                    String strSubstring = this.val$from.getName().substring(0, this.val$from.getName().lastIndexOf(46));
                    file = new File(this.val$from.getParentFile(), strSubstring + ".apk");
                    int i = 2;
                    while (file.exists()) {
                        file = new File(this.val$from.getParentFile(), strSubstring + "-" + i + ".apk");
                        i++;
                    }
                    String strBuild = Compile.build(this.val$m, this.val$from, file, file2);
                    Compile.clear(file2);
                    str = strBuild;
                } catch (Throwable th) {
                    str = "Could not compile: " + th.getMessage();
                    Compile.clear(file2);
                    file = null;
                }
                this.val$m.runOnUiThread(new Runnable() { // from class: com.x4d.archiver.Compile.3.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (!AnonymousClass3.this.val$m.isDestroyed()) {
                            AnonymousClass3.this.val$busy.dismiss();
                            AnonymousClass3.this.val$m.refresh();
                            AlertDialog.Builder builder = new AlertDialog.Builder(AnonymousClass3.this.val$m, android.R.style.Theme.DeviceDefault.Dialog.Alert);
                            builder.setMessage(str).setNegativeButton("Close", (DialogInterface.OnClickListener) null);
                            if (file != null) {
                                builder.setPositiveButton("Install", new DialogInterface.OnClickListener() { // from class: com.x4d.archiver.Compile.3.1.1
                                    @Override // android.content.DialogInterface.OnClickListener
                                    public void onClick(DialogInterface dialogInterface, int i2) {
                                        Compile.install(AnonymousClass3.this.val$m, file);
                                    }
                                });
                            }
                            builder.show();
                        }
                    }
                });
            } catch (Throwable th2) {
                Compile.clear(file2);
                throw th2;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void start(MainActivity mainActivity, File file) {
        new AnonymousClass3(mainActivity, file, Cascade.open(mainActivity, "Compiling to APK")).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String build(MainActivity mainActivity, File file, File file2, File file3) throws Exception {
        String str;
        clear(file3);
        if (!file3.mkdirs()) {
            throw new IOException("no working folder");
        }
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        ArrayList arrayList3 = new ArrayList();
        ArrayList arrayList4 = new ArrayList();
        ZipEntry zipEntry = null;
        File file4 = new File(file2.getPath() + ".tmp");
        ZipFile zipFile = new ZipFile(file);
        try {
            for (ZipEntry zipEntry2 : Collections.list(zipFile.entries())) {
                String name = zipEntry2.getName();
                if (!zipEntry2.isDirectory()) {
                    if (!name.equals("universal.apk")) {
                        if (name.toLowerCase(Locale.US).endsWith(".obb")) {
                            arrayList4.add(zipEntry2);
                            zipEntry2 = zipEntry;
                        } else {
                            if (name.endsWith(".apk") && !name.startsWith("standalones/")) {
                                arrayList2.add(zipEntry2);
                                if (name.startsWith("splits/") || name.startsWith("asset-slices/")) {
                                    arrayList3.add(zipEntry2);
                                }
                            }
                            zipEntry2 = zipEntry;
                        }
                    }
                    zipEntry = zipEntry2;
                }
            }
            String strSaveObb = arrayList4.isEmpty() ? "" : saveObb(zipFile, arrayList4, file2);
            if (zipEntry != null) {
                copy(zipFile.getInputStream(zipEntry), file4);
                if (!file4.renameTo(file2)) {
                    throw new IOException("cannot write " + file2.getName());
                }
                str = "Saved " + file2.getName() + strSaveObb;
                zipFile.close();
                file4.delete();
            } else {
                ArrayList<ZipEntry> arrayList5 = !arrayList3.isEmpty() ? arrayList3 : arrayList2;
                if (arrayList5.isEmpty()) {
                    throw new IOException("no APK inside this file");
                }
                for (ZipEntry zipEntry3 : arrayList5) {
                    File file5 = new File(file3, arrayList.size() + ".apk");
                    copy(zipFile.getInputStream(zipEntry3), file5);
                    arrayList.add(file5.getPath());
                }
                File file6 = new File(file3, "merged");
                ArrayList arrayList6 = new ArrayList();
                arrayList6.add(mainActivity.getApplicationInfo().nativeLibraryDir + "/libx4dm.so");
                arrayList6.add("merge");
                arrayList6.add(file6.getPath());
                arrayList6.addAll(arrayList);
                run(arrayList6);
                Iterator it = arrayList.iterator();
                while (it.hasNext()) {
                    new File((String) it.next()).delete();
                }
                sign(file6, file4);
                if (!file4.renameTo(file2)) {
                    throw new IOException("cannot write " + file2.getName());
                }
                str = "Saved " + file2.getName() + "\n\nIt is signed with a new key, so uninstall the original app before installing it." + strSaveObb;
                zipFile.close();
                file4.delete();
            }
            return str;
        } catch (Throwable th) {
            zipFile.close();
            file4.delete();
            throw th;
        }
    }

    private static String saveObb(ZipFile zipFile, List<ZipEntry> list, File file) throws IOException {
        File file2 = new File(file.getPath().substring(0, file.getPath().length() - 4) + "-obb");
        file2.mkdirs();
        for (ZipEntry zipEntry : list) {
            copy(zipFile.getInputStream(zipEntry), new File(file2, new File(zipEntry.getName()).getName()));
        }
        return "\n\nThis app also has OBB game data, which cannot go inside an APK. It is in the folder " + file2.getName() + "; copy it to Android/obb/<package name> before opening the app.";
    }

    private static void run(List<String> list) throws Exception {
        Process processStart = new ProcessBuilder(list).redirectErrorStream(true).start();
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byte[] bArr = new byte[4096];
        while (true) {
            int i = processStart.getInputStream().read(bArr);
            if (i <= 0) {
                break;
            } else {
                byteArrayOutputStream.write(bArr, 0, i);
            }
        }
        int iWaitFor = processStart.waitFor();
        if (iWaitFor != 0) {
            String strTrim = byteArrayOutputStream.toString("UTF-8").trim();
            if (strTrim.length() <= 0) {
                strTrim = "the merger stopped (" + iWaitFor + "), the phone may be out of memory";
            }
            throw new IOException(strTrim);
        }
    }

    private static void sign(File file, File file2) throws Exception {
        KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
        keyStore.load(null);
        if (!keyStore.containsAlias("strip")) {
            KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA", "AndroidKeyStore");
            keyPairGenerator.initialize(new KeyGenParameterSpec.Builder("strip", 4).setDigests("SHA-256").setSignaturePaddings("PKCS1").build());
            keyPairGenerator.generateKeyPair();
        }
        V2Sign.sign(file, file2, (PrivateKey) keyStore.getKey("strip", null), keyStore.getCertificate("strip"));
    }

    private static void copy(InputStream inputStream, File file) throws IOException {
        FileOutputStream fileOutputStream = new FileOutputStream(file);
        try {
            byte[] bArr = new byte[65536];
            while (true) {
                int i = inputStream.read(bArr);
                if (i <= 0) {
                    fileOutputStream.close();
                    inputStream.close();
                    return;
                }
                fileOutputStream.write(bArr, 0, i);
            }
        } catch (Throwable th) {
            fileOutputStream.close();
            inputStream.close();
            throw th;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void clear(File file) {
        File[] fileArrListFiles = file.listFiles();
        if (fileArrListFiles != null) {
            for (File file2 : fileArrListFiles) {
                file2.delete();
            }
        }
        file.delete();
    }
}
