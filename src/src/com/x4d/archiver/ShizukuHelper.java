package com.x4d.archiver;

import android.content.Context;
import android.content.Intent;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.reflect.Method;
import rikka.shizuku.Shizuku;

/* JADX INFO: loaded from: classes.dex */
public final class ShizukuHelper {
    public static final int NOT_RUNNING = 0;
    public static final int NO_PERMISSION = 1;
    private static final String PKG = "moe.shizuku.privileged.api";
    public static final int READY = 2;
    private static final int REQUEST_CODE = 1001;

    private ShizukuHelper() {
    }

    public static int state() {
        try {
            if (Shizuku.pingBinder()) {
                return Shizuku.checkSelfPermission() == 0 ? 2 : 1;
            }
            return 0;
        } catch (Throwable th) {
            return 0;
        }
    }

    public static void requestPermission() {
        try {
            Shizuku.requestPermission(REQUEST_CODE);
        } catch (Throwable th) {
        }
    }

    public static boolean openShizuku(Context context) {
        Intent launchIntentForPackage = context.getPackageManager().getLaunchIntentForPackage("moe.shizuku.privileged.api");
        if (launchIntentForPackage == null) {
            return false;
        }
        context.startActivity(launchIntentForPackage);
        return true;
    }

    static Process start(String str) throws Exception {
        Method declaredMethod = Shizuku.class.getDeclaredMethod("newProcess", String[].class, String[].class, String.class);
        declaredMethod.setAccessible(true);
        return (Process) declaredMethod.invoke(null, new String[]{"sh", "-c", str}, null, null);
    }

    static Run run(String str) {
        try {
            Method declaredMethod = Shizuku.class.getDeclaredMethod("newProcess", String[].class, String[].class, String.class);
            declaredMethod.setAccessible(true);
            Process process = (Process) declaredMethod.invoke(null, new String[]{"sh", "-c", "{ " + str + "; } 2>&1"}, null, null);
            StringBuilder sb = new StringBuilder();
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(process.getInputStream(), "UTF-8"));
            while (true) {
                String line = bufferedReader.readLine();
                if (line == null) {
                    return new Run(process.waitFor(), sb.toString());
                }
                if (sb.length() < 8000000) {
                    sb.append(line).append('\n');
                }
            }
        } catch (Throwable th) {
            return new Run(-1, "Shizuku error: " + th);
        }
    }
}
