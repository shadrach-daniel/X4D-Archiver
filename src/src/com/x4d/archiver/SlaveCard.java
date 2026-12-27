package com.x4d.archiver;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.MediaScannerConnection;
import android.widget.ProgressBar;
import android.widget.TextView;
import java.io.File;
import java.util.HashSet;
import java.util.Properties;
import java.util.Set;

/* JADX INFO: loaded from: classes3.dex */
final class SlaveCard implements Runnable {
    private static volatile int joinPercent;
    private static volatile String joinResult;
    private static volatile boolean joining;
    private final Home a;
    private ProgressBar bar;
    private TextView big;
    private Dialog card;
    private boolean joinShown;
    private boolean on;
    private TextView small;
    private static volatile String joinName = "";
    private static final Set<String> joinFailed = new HashSet();
    private String job = "";
    private String hidden = "";
    private String finished = "";
    private Rate rate = new Rate();

    SlaveCard(Home home) {
        this.a = home;
    }

    void start() {
        stop();
        this.on = true;
        this.a.ui.post(this);
    }

    void stop() {
        this.on = false;
        this.a.ui.removeCallbacks(this);
    }

    void close() {
        stop();
        if (this.card != null) {
            this.card.dismiss();
        }
        this.card = null;
    }

    @Override // java.lang.Runnable
    public void run() {
        if (this.on) {
            try {
                check();
            } catch (Exception e) {
            }
            this.a.ui.postDelayed(this, 500L);
        }
    }

    private boolean cableIn() {
        Intent intentRegisterReceiver = this.a.registerReceiver(null, new IntentFilter("android.hardware.usb.action.USB_STATE"));
        return intentRegisterReceiver == null || intentRegisterReceiver.getBooleanExtra("connected", false);
    }

    private void check() {
        String str;
        String str2;
        if (!Task.running) {
            File fileNewest = Status.newest(this.a.root);
            Properties properties = Status.read(fileNewest);
            if (!showJoin()) {
                if (((properties != null && "running".equals(properties.getProperty("state")) && cableIn()) || !startJoin()) && properties != null) {
                    String property = properties.getProperty("job");
                    boolean zEquals = "running".equals(properties.getProperty("state"));
                    boolean z = this.card != null && this.card.isShowing() && property.equals(this.job);
                    if (!property.equals(this.finished)) {
                        if (!z) {
                            long jCurrentTimeMillis = System.currentTimeMillis() - fileNewest.lastModified();
                            if (property.equals(this.hidden)) {
                                return;
                            }
                            if (jCurrentTimeMillis > (zEquals ? 21600000L : 20000L)) {
                                return;
                            }
                            if (!zEquals || cableIn()) {
                                open(property, properties);
                            } else {
                                return;
                            }
                        }
                        String property2 = properties.getProperty("master", "the other phone");
                        if (!zEquals) {
                            this.finished = property;
                            String property3 = properties.getProperty("state");
                            this.bar.setIndeterminate(false);
                            this.bar.setProgress("done".equals(property3) ? 100 : this.bar.getProgress());
                            TextView textView = this.big;
                            if ("done".equals(property3)) {
                                str2 = "Done";
                            } else {
                                str2 = "stopped".equals(property3) ? "Stopped" : "Finished with errors";
                            }
                            textView.setText(str2);
                            this.small.setText(properties.getProperty("number") + " items" + ("failed".equals(property3) ? ", " + properties.getProperty("failed") + " failed. Check " + property2 + "." : ""));
                            end();
                            return;
                        }
                        if (!cableIn()) {
                            this.finished = property;
                            this.bar.setIndeterminate(false);
                            this.big.setText("Cable unplugged");
                            this.small.setText("The transfer did not finish.");
                            end();
                            return;
                        }
                        int iPercent = Status.percent(properties, this.a.root);
                        this.bar.setIndeterminate(iPercent < 0);
                        this.bar.setProgress(Math.max(0, iPercent));
                        this.big.setText(iPercent < 0 ? "Working..." : iPercent + "%");
                        String property4 = properties.getProperty("doing");
                        if ("receiving".equals(property4)) {
                            str = "Receiving from ";
                        } else if ("sending".equals(property4)) {
                            str = "Sending to ";
                        } else {
                            str = "deleting".equals(property4) ? "Deleting, asked by " : "Working for ";
                        }
                        String strAdd = "";
                        if ("receiving".equals(property4) && properties.getProperty("path", "").length() > 0) {
                            strAdd = this.rate.add(Status.bytes(properties, this.a.root), System.currentTimeMillis());
                        }
                        this.small.setText((strAdd.length() > 0 ? strAdd + "\n" : "") + str + property2 + "\n" + properties.getProperty("number") + " of " + properties.getProperty("count") + "   " + properties.getProperty("name"));
                    }
                }
            }
        }
    }

    /* JADX WARN: Type inference failed for: r4v1, types: [com.x4d.archiver.SlaveCard$1] */
    private boolean startJoin() {
        final File next = Joiner.next(this.a.root, joinFailed);
        if (next == null) {
            return false;
        }
        joinName = Joiner.load(next).getProperty("name");
        joinPercent = 0;
        joinResult = null;
        joining = true;
        final File file = this.a.root;
        final Context applicationContext = this.a.getApplicationContext();
        new Thread() { // from class: com.x4d.archiver.SlaveCard.1
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() {
                try {
                    MediaScannerConnection.scanFile(applicationContext, new String[]{Joiner.join(file, next, new Joiner.Progress() { // from class: com.x4d.archiver.SlaveCard.1.1
                        @Override // com.x4d.archiver.Joiner.Progress
                        public void update(long j, long j2) {
                            int unused = SlaveCard.joinPercent = (int) Math.min(99L, (100 * j) / Math.max(1L, j2));
                        }
                    }).getPath()}, null, null);
                    String unused = SlaveCard.joinResult = "";
                } catch (Exception e) {
                    SlaveCard.joinFailed.add(next.getName());
                    String unused2 = SlaveCard.joinResult = String.valueOf(e.getMessage());
                }
                boolean unused3 = SlaveCard.joining = false;
            }
        }.start();
        return true;
    }

    private boolean showJoin() {
        if (!joining && !this.joinShown) {
            return false;
        }
        if (!this.joinShown) {
            Properties properties = new Properties();
            properties.setProperty("title", "Big file");
            this.job = "join";
            open("join", properties);
            this.joinShown = true;
        }
        if (this.card != null) {
            this.bar.setIndeterminate(false);
            this.bar.setProgress(joinPercent);
            this.big.setText(joinPercent + "%");
            this.small.setText("Putting the pieces together. Keep the app open.\n" + joinName);
        }
        if (joining) {
            return true;
        }
        this.joinShown = false;
        String str = joinResult;
        if (this.card != null) {
            this.bar.setProgress((str == null || str.length() > 0) ? joinPercent : 100);
            this.big.setText("".equals(str) ? "Done" : "Could not join");
            this.small.setText("".equals(str) ? joinName : str);
            end();
        }
        Properties properties2 = Status.read(Status.newest(this.a.root));
        if (properties2 != null && !"running".equals(properties2.getProperty("state"))) {
            this.finished = properties2.getProperty("job");
        }
        return true;
    }

    private void open(final String str, Properties properties) {
        if (this.card != null) {
            this.card.dismiss();
        }
        this.job = str;
        this.rate = new Rate();
        Sheet sheet = new Sheet(this.a, properties.getProperty("master", "Other phone") + ": " + properties.getProperty("title", "Working"));
        this.big = this.a.text(64, -1);
        this.small = this.a.text(30, -4610352);
        ProgressBar progressBar = new ProgressBar(this.a, null, android.R.attr.progressBarStyleHorizontal);
        this.bar = progressBar;
        Clock.under(progressBar);
        this.bar.setMax(100);
        sheet.add(this.big).add(this.bar).add(this.small);
        sheet.button("Hide", new Runnable() { // from class: com.x4d.archiver.SlaveCard.2
            @Override // java.lang.Runnable
            public void run() {
                SlaveCard.this.hidden = str;
                SlaveCard.this.card = null;
            }
        });
        this.card = sheet.show();
        this.card.setCancelable(false);
        this.card.getWindow().addFlags(128);
    }

    private void end() {
        this.card.getWindow().clearFlags(128);
        this.card.setCancelable(true);
        if (!this.a.inSettings) {
            this.a.refresh();
        }
    }
}
