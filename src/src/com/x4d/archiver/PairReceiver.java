package com.x4d.archiver;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.RemoteInput;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;

/* JADX INFO: loaded from: classes.dex */
public class PairReceiver extends BroadcastReceiver {
    static void notify(Context context, String str, boolean z) {
        NotificationManager notificationManager = (NotificationManager) context.getSystemService("notification");
        notificationManager.createNotificationChannel(new NotificationChannel("pair", "ADB pairing", 4));
        Notification.Builder contentText = new Notification.Builder(context, "pair").setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("X4D Archiver").setContentText(str);
        if (z) {
            contentText.addAction(new Notification.Action.Builder((android.graphics.drawable.Icon) null, "Enter pairing code", PendingIntent.getBroadcast(context, 7, new Intent(context, (Class<?>) PairReceiver.class), (Build.VERSION.SDK_INT >= 31 ? 33554432 : 0) | 134217728)).addRemoteInput(new RemoteInput.Builder("code").setLabel("6-digit code").build()).build());
        }
        notificationManager.notify(77, contentText.build());
    }

    /* JADX WARN: Type inference failed for: r2v1, types: [com.x4d.archiver.PairReceiver$1] */
    @Override // android.content.BroadcastReceiver
    public void onReceive(final Context context, Intent intent) {
        Bundle resultsFromIntent = RemoteInput.getResultsFromIntent(intent);
        if (resultsFromIntent != null) {
            final String strValueOf = String.valueOf(resultsFromIntent.getCharSequence("code"));
            notify(context, "Pairing...", false);
            final BroadcastReceiver.PendingResult pendingResultGoAsync = goAsync();
            new Thread() { // from class: com.x4d.archiver.PairReceiver.1
                @Override // java.lang.Thread, java.lang.Runnable
                public void run() {
                    PairReceiver.notify(context, Adb.last, !Adb.pair(context.getApplicationContext(), strValueOf));
                    pendingResultGoAsync.finish();
                }
            }.start();
        }
    }
}
