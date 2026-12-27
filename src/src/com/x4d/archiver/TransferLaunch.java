package com.x4d.archiver;

import android.app.Activity;
import android.content.Intent;

/* JADX INFO: loaded from: classes4.dex */
public class TransferLaunch implements Runnable {
    final Activity a;
    final boolean send;

    public TransferLaunch(Activity activity, boolean z) {
        this.a = activity;
        this.send = z;
    }

    @Override // java.lang.Runnable
    public void run() {
        this.a.startActivity(new Intent(this.a, (Class<?>) Transfer.class).putExtra("send", this.send));
    }
}
