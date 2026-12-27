package com.x4d.archiver;

import android.app.Activity;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

/* JADX INFO: loaded from: classes7.dex */
public class ShareProgress extends Service {
    static final int END = 7;
    static final int LIVE = 6;
    static boolean active;
    static Context app;
    static Button button;
    static Transfer current;
    static long last;
    static int percent;
    static boolean sending;
    static ShareProgress service;
    private PowerManager.WakeLock wake;
    private WifiManager.WifiLock wifi;
    static final Handler ui = new Handler(Looper.getMainLooper());
    static String title = "";
    static String detail = "";
    static final Runnable watch = new Runnable() { // from class: com.x4d.archiver.ShareProgress.1
        @Override // java.lang.Runnable
        public void run() {
            if (ShareProgress.active) {
                if (SystemClock.elapsedRealtime() - ShareProgress.last <= 40000) {
                    ShareProgress.ui.postDelayed(this, 5000L);
                } else {
                    ShareProgress.end("Transfer stopped", ShareProgress.title);
                }
            }
        }
    };

    static void ask(Activity activity) {
        if (Build.VERSION.SDK_INT >= 33 && activity.checkSelfPermission("android.permission.POST_NOTIFICATIONS") != 0) {
            activity.requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 9);
        }
    }

    static void update(Transfer transfer, String str, int i) {
        app = transfer.getApplicationContext();
        long jElapsedRealtime = SystemClock.elapsedRealtime();
        if (transfer.sock == null || !transfer.sock.isClosed()) {
            current = transfer;
            boolean z = !active;
            if (z || i >= 100 || jElapsedRealtime - last >= 600) {
                int iLastIndexOf = str.lastIndexOf(10);
                String strSubstring = iLastIndexOf < 0 ? "" : str.substring(0, iLastIndexOf);
                sending = transfer.send;
                percent = i;
                title = (sending ? "Sending " : "Receiving ") + i + "%";
                detail = strSubstring + "  ·  " + str.substring(iLastIndexOf + 1).replace(i + "%  ·  ", "");
                int iIndexOf = transfer.names.indexOf(strSubstring);
                if (sending && transfer.names.size() > 1 && iIndexOf >= 0) {
                    title += "  (file " + (iIndexOf + 1) + " of " + transfer.names.size() + ")";
                }
                last = jElapsedRealtime;
                active = true;
                try {
                    manager().createNotificationChannel(new NotificationChannel("share", "Phone to phone transfer", 2));
                    if (z) {
                        ui.removeCallbacks(watch);
                        ui.postDelayed(watch, 5000L);
                        manager().cancel(END);
                        button = transfer.button(transfer.box, "Cancel transfer", false, new Runnable() { // from class: com.x4d.archiver.ShareProgress.2
                            @Override // java.lang.Runnable
                            public void run() {
                                ShareProgress.cancel();
                            }
                        });
                        try {
                            app.startForegroundService(new Intent(app, (Class<?>) ShareProgress.class));
                        } catch (Exception e) {
                        }
                    }
                    manager().notify(6, build(true, title, detail));
                } catch (Exception e2) {
                }
            }
        }
    }

    static void said(Transfer transfer, final String str) {
        ui.post(new Runnable() { // from class: com.x4d.archiver.ShareProgress.3
            @Override // java.lang.Runnable
            public void run() {
                if (ShareProgress.active && str != null) {
                    if (!str.startsWith("Sent ")) {
                        if (!str.startsWith("Received ")) {
                            if (str.startsWith("Failed") || str.startsWith("The other phone did not")) {
                                ShareProgress.end("Transfer failed", str);
                                return;
                            }
                            return;
                        }
                        ShareProgress.end("Received", str + " in Download/X4D Transfer");
                        return;
                    }
                    ShareProgress.end("Sent", str);
                }
            }
        });
    }

    static void cancel() {
        final Transfer transfer = current;
        if (active && transfer != null) {
            halt();
            transfer.offered = null;
            transfer.stop();
            if (transfer.send) {
                transfer.pickPage();
            } else {
                transfer.receivePage();
                transfer.reader(true);
                ui.postDelayed(new Runnable() { // from class: com.x4d.archiver.ShareProgress.4
                    @Override // java.lang.Runnable
                    public void run() {
                        if (transfer.busy || transfer.status == null) {
                            return;
                        }
                        transfer.status.setText("Transfer cancelled");
                    }
                }, 800L);
            }
            Toast.makeText(app, "Transfer cancelled", 0).show();
        }
    }

    static void lost(Transfer transfer) {
        if (active) {
            end("Transfer failed", "The connection to the other phone ended");
            transfer.offered = null;
            if (transfer.status != null) {
                transfer.status.setText("The connection to the other phone ended");
            }
        }
    }

    static void stop() {
        if (active) {
            halt();
        }
    }

    private static void halt() {
        active = false;
        ui.removeCallbacks(watch);
        if (button != null && button.getParent() != null) {
            ((ViewGroup) button.getParent()).removeView(button);
        }
        button = null;
        current = null;
        if (service != null) {
            service.stopForeground(true);
            service.stopSelf();
        }
        try {
            manager().cancel(6);
        } catch (Exception e) {
        }
    }

    static void end(String str, String str2) {
        halt();
        try {
            manager().notify(END, build(false, str, str2));
        } catch (Exception e) {
        }
    }

    static NotificationManager manager() {
        return (NotificationManager) app.getSystemService("notification");
    }

    static Notification build(boolean z, String str, String str2) {
        Notification.Builder contentIntent = new Notification.Builder(app, "share").setSmallIcon(sending ? android.R.drawable.stat_sys_upload : android.R.drawable.stat_sys_download).setContentTitle(str).setContentText(str2).setOnlyAlertOnce(true).setContentIntent(PendingIntent.getActivity(app, 1, new Intent(app, (Class<?>) Transfer.class).addFlags(805437440), 67108864));
        if (z) {
            contentIntent.setOngoing(true).setProgress(100, percent, false).addAction(android.R.drawable.ic_menu_close_clear_cancel, "Cancel", PendingIntent.getService(app, 2, new Intent(app, (Class<?>) ShareProgress.class).setAction("cancel"), 67108864));
        } else {
            contentIntent.setAutoCancel(true);
        }
        return contentIntent.build();
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int i, int i2) {
        app = getApplicationContext();
        if (intent != null && "cancel".equals(intent.getAction())) {
            cancel();
            if (service == null) {
                stopSelf();
            }
        } else {
            try {
                startForeground(6, build(true, title, detail));
            } catch (Exception e) {
            }
            if (!active) {
                stopForeground(true);
                stopSelf();
            } else {
                service = this;
                if (this.wake == null) {
                    this.wake = ((PowerManager) getSystemService("power")).newWakeLock(1, "x4d:share");
                    this.wake.acquire(21600000L);
                    try {
                        this.wifi = ((WifiManager) app.getSystemService("wifi")).createWifiLock(3, "x4d:share");
                        this.wifi.acquire();
                    } catch (Exception e2) {
                    }
                }
            }
        }
        return 2;
    }

    @Override // android.app.Service
    public void onDestroy() {
        service = null;
        if (this.wake != null && this.wake.isHeld()) {
            this.wake.release();
        }
        if (this.wifi == null || !this.wifi.isHeld()) {
            return;
        }
        this.wifi.release();
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }
}
