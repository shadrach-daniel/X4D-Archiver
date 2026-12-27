package com.x4d.archiver;

import android.content.Context;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;

/* JADX INFO: loaded from: classes.dex */
public class Run {
    public final int code;
    public final String out;

    Run(int i, String str) {
        this.code = i;
        this.out = str;
    }

    static Run exec(Context context, int i, String str, String... strArr) {
        try {
            ArrayList arrayList = new ArrayList();
            arrayList.add(context.getApplicationInfo().nativeLibraryDir + "/" + str);
            arrayList.addAll(Arrays.asList(strArr));
            ProcessBuilder processBuilderRedirectErrorStream = new ProcessBuilder(arrayList).redirectErrorStream(true);
            processBuilderRedirectErrorStream.environment().put("HOME", context.getFilesDir().getAbsolutePath());
            processBuilderRedirectErrorStream.environment().put("TMPDIR", context.getCacheDir().getAbsolutePath());
            processBuilderRedirectErrorStream.environment().put("LOGNAME", "X4DACHIVER ");
            processBuilderRedirectErrorStream.environment().put("HOSTNAME", "X4D");
            File fileCreateTempFile = File.createTempFile("run", ".log", context.getCacheDir());
            processBuilderRedirectErrorStream.redirectOutput(fileCreateTempFile);
            Process processStart = processBuilderRedirectErrorStream.start();
            processStart.getOutputStream().close();
            boolean zWaitFor = processStart.waitFor(i, TimeUnit.SECONDS);
            if (!zWaitFor) {
                processStart.destroy();
            }
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            FileInputStream fileInputStream = new FileInputStream(fileCreateTempFile);
            byte[] bArr = new byte[8192];
            while (true) {
                int i2 = fileInputStream.read(bArr);
                if (i2 <= 0 || byteArrayOutputStream.size() >= 8000000) {
                    break;
                }
                byteArrayOutputStream.write(bArr, 0, i2);
            }
            fileInputStream.close();
            fileCreateTempFile.delete();
            return new Run(zWaitFor ? processStart.exitValue() : -1, byteArrayOutputStream.toString("UTF-8") + (zWaitFor ? "" : "\nTimed out."));
        } catch (Exception e) {
            return new Run(-1, e.toString());
        }
    }

    static Run sh(int i, String[] strArr) {
        try {
            final Process processStart = new ProcessBuilder(strArr).redirectErrorStream(true).start();
            processStart.getOutputStream().close();
            final long j = ((long) i) * 1000;
            Thread thread = new Thread() { // from class: com.x4d.archiver.Run.1
                @Override // java.lang.Thread, java.lang.Runnable
                public void run() {
                    try {
                        Thread.sleep(j);
                        processStart.destroy();
                    } catch (InterruptedException e) {
                    }
                }
            };
            thread.start();
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            InputStream inputStream = processStart.getInputStream();
            byte[] bArr = new byte[8192];
            while (true) {
                int i2 = inputStream.read(bArr);
                if (i2 <= 0) {
                    int iWaitFor = processStart.waitFor();
                    thread.interrupt();
                    return new Run(iWaitFor, byteArrayOutputStream.toString("UTF-8"));
                }
                if (byteArrayOutputStream.size() < 8000000) {
                    byteArrayOutputStream.write(bArr, 0, i2);
                }
            }
        } catch (Exception e) {
            return new Run(-1, e.toString());
        }
    }

    static Run zip(Context context, String... strArr) {
        return exec(context, 3600, "libx4dz.so", strArr);
    }
}
