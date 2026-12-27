package com.x4d.archiver;

import android.content.ContentResolver;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.widget.Toast;

/* JADX INFO: loaded from: classes.dex */
final class Watch {
    private static final String SECURE = "android.permission.WRITE_SECURE_SETTINGS";
    static volatile boolean busy;
    private static boolean warned;

    Watch() {
    }

    private static boolean allowed(Context context) {
        return context.checkSelfPermission(SECURE) == 0;
    }

    static void rearm(Context context) {
        Adb.prefs(context).edit().putBoolean("reopen", true).apply();
    }

    private static void refuse(final Context context, String str) {
        Adb.shell(context, "p=/data/local/tmp/x4d_watch.pid\no=$(cat $p 2>/dev/null)\n[ -n \"$o\" ] && grep -q x4d_watch /proc/$o/cmdline 2>/dev/null && kill $o\nrm -f $p");
        if (!warned) {
            warned = true;
            final String str2 = "Auto on/off is disabled: Android refused the settings permission. On Xiaomi/Redmi, enable \"USB debugging (Security settings)\" in Developer options, then reopen." + (str.length() > 0 ? "\n" + str : "");
            Adb.last = str2;
            new Handler(Looper.getMainLooper()).post(new Runnable() { // from class: com.x4d.archiver.Watch.1
                @Override // java.lang.Runnable
                public void run() {
                    Toast.makeText(context.getApplicationContext(), str2, 1).show();
                }
            });
        }
    }

    static void arm(Context context) {
        rearm(context);
        if (!allowed(context)) {
            Run runShell = Adb.shell(context, "pm grant com.x4d.archiver android.permission.WRITE_SECURE_SETTINGS 2>&1");
            if (!allowed(context)) {
                String strTrim = runShell.out == null ? "" : runShell.out.trim();
                if (strTrim.length() > 160) {
                    strTrim = strTrim.substring(0, 160);
                }
                refuse(context, strTrim);
                return;
            }
        }
        Adb.shell(context, "p=/data/local/tmp/x4d_watch.pid\no=$(cat $p 2>/dev/null)\n[ -n \"$o\" ] && grep -q x4d_watch /proc/$o/cmdline 2>/dev/null && kill $o\nrm -f $p\nnohup setsid sh -c '\necho $$ > /data/local/tmp/x4d_watch.pid\nn=0\nwhile [ $n -lt 2 ]; do\n  sleep 5\n  [ \"$(settings get global development_settings_enabled)$(settings get global adb_wifi_enabled)\" = 00 ] && exit\n  a=$(dumpsys activity activities 2>/dev/null)\n  echo \"$a\" | grep -q \"Hist \" || continue\n  if echo \"$a\" | grep -q \"Hist .* com\\.x4d\\.archiver/\"; then n=0; continue; fi\n  if pidof com.x4d.archiver >/dev/null && dumpsys activity services com.x4d.archiver | grep -qE \"TaskService|ShareProgress\"; then n=0; continue; fi\n  n=$((n+1))\ndone\nsettings put global development_settings_enabled 0\nsettings put global adb_wifi_enabled 0\n' >/dev/null 2>&1 </dev/null &");
    }

    static void disarm(Context context) {
        Adb.prefs(context).edit().putBoolean("reopen", false).apply();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean on(Context context, String str) {
        return Settings.Global.getInt(context.getContentResolver(), str, 0) == 1;
    }

    /* JADX WARN: Type inference failed for: r0v7, types: [com.x4d.archiver.Watch$2] */
    static void wake(final MainActivity mainActivity) {
        if (busy || Adb.mode(mainActivity) == 0) {
            return;
        }
        if (Adb.prefs(mainActivity).getBoolean("reopen", Adb.prefs(mainActivity).getBoolean("paired", false) || allowed(mainActivity))) {
            if (!on(mainActivity, "development_settings_enabled") || !on(mainActivity, "adb_wifi_enabled")) {
                if (!allowed(mainActivity)) {
                    mainActivity.toast("Can't turn debugging on: connect once in Root access first.");
                } else {
                    busy = true;
                    new Thread() { // from class: com.x4d.archiver.Watch.2
                        @Override // java.lang.Thread, java.lang.Runnable
                        public void run() {
                            try {
                                ContentResolver contentResolver = mainActivity.getContentResolver();
                                Settings.Global.putInt(contentResolver, "development_settings_enabled", 1);
                                Thread.sleep(1000L);
                                Settings.Global.putInt(contentResolver, "adb_wifi_enabled", 1);
                                for (int i = 0; i < 4; i++) {
                                    Thread.sleep(2500L);
                                    if (Adb.connect(mainActivity.getApplicationContext())) {
                                        break;
                                    }
                                }
                                final boolean zOn = Watch.on(mainActivity, "adb_wifi_enabled");
                                mainActivity.ui.post(new Runnable() { // from class: com.x4d.archiver.Watch.2.1
                                    @Override // java.lang.Runnable
                                    public void run() {
                                        if (!mainActivity.isDestroyed()) {
                                            if (!mainActivity.inSettings) {
                                                mainActivity.refresh();
                                            }
                                            mainActivity.toast(zOn ? Adb.last : "Wireless debugging stayed off. Connect to Wi-Fi and choose Always allow on this network.");
                                        }
                                    }
                                });
                            } catch (Exception e) {
                                Adb.last = e.toString();
                            } finally {
                                Watch.busy = false;
                            }
                        }
                    }.start();
                }
            }
        }
    }
}
