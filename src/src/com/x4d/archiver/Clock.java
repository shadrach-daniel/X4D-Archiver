package com.x4d.archiver;

import android.app.Activity;
import android.app.Notification;
import android.os.SystemClock;
import android.text.format.DateUtils;
import android.view.ViewGroup;
import android.widget.Chronometer;
import android.widget.ProgressBar;
import android.widget.TextView;

/* JADX INFO: loaded from: classes10.dex */
public final class Clock {
    private static volatile long started;

    private Clock() {
    }

    public static void begin() {
        started = SystemClock.elapsedRealtime();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String text(long j) {
        return DateUtils.formatElapsedTime((SystemClock.elapsedRealtime() - j) / 1000);
    }

    private static void show(Activity activity, Sheet sheet, long j) {
        Chronometer chronometer = new Chronometer(activity);
        chronometer.setBase(j);
        chronometer.setFormat("Time elapsed %s");
        chronometer.setTextColor(-1);
        chronometer.start();
        sheet.add(chronometer);
    }

    public static void card(Activity activity, Sheet sheet) {
        show(activity, sheet, started > 0 ? started : SystemClock.elapsedRealtime());
    }

    public static void work(Activity activity, Sheet sheet) {
        show(activity, sheet, SystemClock.elapsedRealtime());
    }

    public static String append(String str) {
        return started > 0 ? str + "  " + text(started) : str;
    }

    public static String done(int i, String str) {
        return (i != 0 || started <= 0) ? str : str + " in " + text(started);
    }

    public static Notification.Builder notification(Notification.Builder builder) {
        if (started > 0) {
            builder.setWhen(System.currentTimeMillis() - (SystemClock.elapsedRealtime() - started));
            builder.setShowWhen(true);
            builder.setUsesChronometer(true);
        }
        return builder;
    }

    public static void under(final ProgressBar progressBar) {
        progressBar.post(new Runnable() { // from class: com.x4d.archiver.Clock.1
            private TextView label;
            private long since;

            @Override // java.lang.Runnable
            public void run() {
                if (this.label == null) {
                    if (progressBar.getParent() instanceof ViewGroup) {
                        ViewGroup viewGroup = (ViewGroup) progressBar.getParent();
                        this.label = new TextView(progressBar.getContext());
                        this.label.setTextColor(-1);
                        this.label.setVisibility(8);
                        viewGroup.addView(this.label, viewGroup.indexOfChild(progressBar) + 1);
                    } else {
                        return;
                    }
                }
                if (progressBar.isAttachedToWindow()) {
                    if (progressBar.getVisibility() == 0) {
                        boolean z = !progressBar.isIndeterminate() && progressBar.getProgress() >= progressBar.getMax();
                        if (this.since == 0) {
                            this.since = SystemClock.elapsedRealtime();
                        }
                        this.label.setVisibility(0);
                        if (!z) {
                            this.label.setText("Time elapsed " + Clock.text(this.since));
                        }
                    }
                    progressBar.postDelayed(this, 500L);
                }
            }
        });
    }
}
