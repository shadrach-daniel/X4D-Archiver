package com.x4d.archiver;

import android.content.Context;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
final class Speed {
    private static long lastKb;
    private static long lastTime;
    private static Thread owner;

    Speed() {
    }

    static synchronized String text(Context context, long j, long j2) {
        String str;
        long jNanoTime = System.nanoTime();
        str = (j / 1024) + " MB of " + (j2 / 1024) + " MB";
        if (owner == Thread.currentThread() && jNanoTime > lastTime) {
            double dMax = Math.max(0L, j - lastKb) / ((jNanoTime - lastTime) / 1.0E9d);
            str = str + (Adb.prefs(context).getBoolean("speed_mb", true) ? String.format(Locale.US, "  •  %.1f MB/s", Double.valueOf(dMax / 1024.0d)) : String.format(Locale.US, "  •  %.0f KB/s", Double.valueOf(dMax)));
        }
        owner = Thread.currentThread();
        lastKb = j;
        lastTime = jNanoTime;
        return str;
    }
}
