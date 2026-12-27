package com.x4d.archiver;

import android.content.Context;
import android.content.Intent;
import java.io.InputStreamReader;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes.dex */
public class Task {
    static volatile boolean cancelled;
    private static volatile Context context;
    private static volatile String pid;
    private static volatile Process process;
    static volatile boolean running;
    private static volatile boolean shell;
    static volatile String title = "";
    static volatile String detail = "";
    static volatile int percent = -1;
    private static final Pattern PROGRESS = Pattern.compile("^\\s*(\\d{1,3})%(.*)$");

    interface Done {
        void done(int i, String str);
    }

    /* JADX WARN: Type inference failed for: r0v10, types: [com.x4d.archiver.Task$1] */
    static synchronized boolean start(Context context2, String str, final String str2, final boolean z, final String str3, final String str4, final Done done) {
        boolean z2 = false;
        synchronized (Task.class) {
            if (!running) {
                running = true;
                Clock.begin();
                cancelled = false;
                title = str;
                detail = "Preparing...";
                percent = -1;
                pid = null;
                shell = z;
                final Context applicationContext = context2.getApplicationContext();
                context = applicationContext;
                try {
                    applicationContext.startForegroundService(new Intent(applicationContext, (Class<?>) TaskService.class));
                } catch (Exception e) {
                }
                new Thread() { // from class: com.x4d.archiver.Task.1
                    @Override // java.lang.Thread, java.lang.Runnable
                    public void run() {
                        StringBuilder sb = new StringBuilder();
                        int iWaitFor = -1;
                        try {
                            if (str3 != null) {
                                Task.watch(applicationContext, z, str3, str4);
                            }
                            if (!Task.cancelled) {
                                Process processOpen = Task.open(applicationContext, "echo @@$$; " + str2, z);
                                Process unused = Task.process = processOpen;
                                Task.read(processOpen, sb);
                                iWaitFor = processOpen.waitFor();
                            }
                        } catch (Exception e2) {
                            sb.append(e2.toString());
                        }
                        Process unused2 = Task.process = null;
                        Task.running = false;
                        Done done2 = done;
                        if (Task.cancelled) {
                            iWaitFor = -2;
                        }
                        done2.done(iWaitFor, sb.toString());
                    }
                }.start();
                z2 = true;
            }
        }
        return z2;
        return z2;
    }

    /* JADX WARN: Type inference failed for: r0v1, types: [com.x4d.archiver.Task$2] */
    static void cancel() {
        cancelled = true;
        new Thread() { // from class: com.x4d.archiver.Task.2
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() {
                Task.kill();
            }
        }.start();
    }

    public static void kill() {
        String str = pid;
        if (str != null) {
            try {
                Process processOpen = open(context, "kill -STOP " + str + "; pkill -9 -P " + str + "; kill -9 " + str, shell);
                read(processOpen, new StringBuilder());
                processOpen.waitFor();
            } catch (Exception e) {
            }
        }
        Process process2 = process;
        if (process2 != null) {
            process2.destroy();
        }
    }

    public static Process open(Context context2, String str, boolean z) throws Exception {
        ProcessBuilder processBuilder;
        if (z && Adb.via == 3) {
            return ShizukuHelper.start("{ " + str + "\n} 2>&1");
        }
        if (z && Adb.via == 1) {
            processBuilder = new ProcessBuilder("su", "-c", str);
        } else if (z && Adb.via == 2) {
            processBuilder = new ProcessBuilder(context2.getApplicationInfo().nativeLibraryDir + "/libadb.so", "-s", Adb.serial, "shell", str);
            processBuilder.environment().put("HOME", context2.getFilesDir().getAbsolutePath());
            processBuilder.environment().put("TMPDIR", context2.getCacheDir().getAbsolutePath());
        } else {
            processBuilder = new ProcessBuilder("/system/bin/sh", "-c", str);
        }
        Process processStart = processBuilder.redirectErrorStream(true).start();
        processStart.getOutputStream().close();
        return processStart;
    }

    public static void read(Process process2, StringBuilder sb) throws Exception {
        InputStreamReader inputStreamReader = new InputStreamReader(process2.getInputStream(), "UTF-8");
        char[] cArr = new char[1024];
        StringBuilder sb2 = new StringBuilder();
        while (true) {
            int i = inputStreamReader.read(cArr);
            if (i > 0) {
                for (int i2 = 0; i2 < i; i2++) {
                    char c = cArr[i2];
                    if (c == '\n' || c == '\r' || c == '\b') {
                        take(sb2.toString(), sb);
                        sb2.setLength(0);
                    } else {
                        sb2.append(c);
                    }
                }
            } else {
                take(sb2.toString(), sb);
                return;
            }
        }
    }

    /* JADX WARN: Type inference failed for: r0v16, types: [com.x4d.archiver.Task$3] */
    private static void take(String str, StringBuilder sb) {
        if (str.trim().length() != 0) {
            if (str.startsWith("@@")) {
                pid = str.substring(2).trim().matches("\\d+") ? str.substring(2).trim() : null;
                if (cancelled) {
                    new Thread() { // from class: com.x4d.archiver.Task.3
                        @Override // java.lang.Thread, java.lang.Runnable
                        public void run() {
                            Task.kill();
                        }
                    }.start();
                    return;
                }
                return;
            }
            Matcher matcher = PROGRESS.matcher(str);
            if (matcher.matches()) {
                percent = Math.min(100, Integer.parseInt(matcher.group(1)));
                if (matcher.group(2).trim().length() > 0) {
                    detail = matcher.group(2).trim();
                    return;
                }
                return;
            }
            if (sb.length() < 100000) {
                sb.append(str).append('\n');
            }
        }
    }

    public static long kilobytes(Context context2, boolean z, String str) {
        try {
            Process processOpen = open(context2, str, z);
            StringBuilder sb = new StringBuilder();
            read(processOpen, sb);
            processOpen.waitFor();
            String[] strArrSplit = sb.toString().trim().split("\n");
            return Long.parseLong(strArrSplit[strArrSplit.length - 1].trim().split("\\s+")[0]);
        } catch (Exception e) {
            return -1L;
        }
    }

    /* JADX WARN: Type inference failed for: r0v4, types: [com.x4d.archiver.Task$4] */
    public static void watch(final Context context2, final boolean z, String str, final String str2) {
        detail = "Measuring...";
        final long jKilobytes = kilobytes(context2, z, str);
        detail = "";
        if (jKilobytes > 0) {
            new Thread() { // from class: com.x4d.archiver.Task.4
                @Override // java.lang.Thread, java.lang.Runnable
                public void run() {
                    while (Task.running) {
                        long jKilobytes2 = Task.kilobytes(context2, z, str2);
                        if (Task.running && jKilobytes2 >= 0) {
                            Task.percent = (int) Math.min(99L, (100 * jKilobytes2) / jKilobytes);
                            Task.detail = Speed.text(context2, jKilobytes2, jKilobytes);
                        }
                        try {
                            Thread.sleep(3000L);
                        } catch (InterruptedException e) {
                            return;
                        }
                    }
                }
            }.start();
        }
    }
}
