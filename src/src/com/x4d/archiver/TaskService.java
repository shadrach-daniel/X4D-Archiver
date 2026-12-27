package com.x4d.archiver;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;

/* JADX INFO: loaded from: classes.dex */
public class TaskService extends Service {
    private PowerManager.WakeLock lock;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private final Runnable tick = new Runnable() { // from class: com.x4d.archiver.TaskService.1
        @Override // java.lang.Runnable
        public void run() {
            if (Task.running) {
                ((NotificationManager) TaskService.this.getSystemService("notification")).notify(5, TaskService.this.build());
                TaskService.this.ui.postDelayed(this, 800L);
            } else {
                TaskService.this.stopForeground(true);
                TaskService.this.stopSelf();
            }
        }
    };

    public Notification build() {
        return Clock.notification(new Notification.Builder(this, "task").setSmallIcon(android.R.drawable.stat_sys_download).setContentTitle(Task.title + (Task.percent >= 0 ? "  " + Task.percent + "%" : "")).setContentText(Task.detail).setContentIntent(PendingIntent.getActivity(this, 0, new Intent(this, (Class<?>) MainActivity.class).addFlags(536870912), 67108864)).setOngoing(true).setOnlyAlertOnce(true).setProgress(100, Math.max(0, Task.percent), Task.percent < 0)).build();
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int i, int i2) {
        ((NotificationManager) getSystemService("notification")).createNotificationChannel(new NotificationChannel("task", "File operations", 2));
        startForeground(5, build());
        if (this.lock == null) {
            this.lock = ((PowerManager) getSystemService("power")).newWakeLock(1, "x4d:task");
            this.lock.acquire(21600000L);
        }
        this.ui.removeCallbacks(this.tick);
        this.ui.postDelayed(this.tick, 500L);
        return 2;
    }

    @Override // android.app.Service
    public void onDestroy() {
        this.ui.removeCallbacks(this.tick);
        if (this.lock != null && this.lock.isHeld()) {
            this.lock.release();
        }
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }
}
