package com.x4d.archiver;

import android.content.Intent;
import android.net.Uri;
import android.nfc.NdefMessage;
import android.nfc.Tag;
import android.os.Parcelable;
import android.widget.Toast;
import java.util.Objects;
import rikka.shizuku.ShizukuProvider;

/* JADX INFO: loaded from: classes5.dex */
final class Net {
    static volatile String done;

    Net() {
    }

    static boolean have(Uri uri) {
        return (uri == null || done == null || !done.equals(uri.getQueryParameter("k"))) ? false : true;
    }

    static void said(Transfer transfer, String str) {
        if (!transfer.send && str != null && str.startsWith("Received ") && transfer.offered != null) {
            done = transfer.offered.getQueryParameter("k");
        }
    }

    static void tech(Transfer transfer, Intent intent) {
        Uri uri;
        try {
            Parcelable[] parcelableArrayExtra = intent.getParcelableArrayExtra("android.nfc.extra.NDEF_MESSAGES");
            if (parcelableArrayExtra != null && parcelableArrayExtra.length > 0 && (uri = ((NdefMessage) parcelableArrayExtra[0]).getRecords()[0].toUri()) != null && "x4dshare".equals(uri.getScheme())) {
                connect(transfer, uri);
            } else {
                Tag tag = (Tag) intent.getParcelableExtra("android.nfc.extra.TAG");
                if (tag != null) {
                    TapIn.start(transfer, tag, intent);
                }
            }
        } catch (Exception e) {
        }
    }

    /* JADX INFO: renamed from: com.x4d.archiver.Net$1, reason: invalid class name */
    class AnonymousClass1 extends Thread {
        final /* synthetic */ Transfer val$t;
        final /* synthetic */ Tag val$tag;

        AnonymousClass1(Transfer transfer, Tag tag) {
            this.val$t = transfer;
            this.val$tag = tag;
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
            this.val$t.tapped(this.val$tag);
        }
    }

    static void connect(Transfer transfer, Uri uri) {
        if (!transfer.busy && uri != null && "x4dshare".equals(uri.getScheme()) && !have(uri)) {
            Intent intent = transfer.getIntent();
            if (intent == null || (intent.getFlags() & 1048576) == 0 || !uri.equals(intent.getData())) {
                transfer.asking = false;
                transfer.noShell = false;
                transfer.offered = uri;
                transfer.join(uri);
            }
        }
    }

    /* JADX WARN: Type inference failed for: r0v2, types: [com.x4d.archiver.Net$2] */
    static void shellJoin(final Transfer transfer, final Uri uri, final String str, final String str2, final String str3) {
        AutoReceive.remember(transfer);
        transfer.busy = true;
        transfer.say("Connecting to the sender…");
        new Thread() { // from class: com.x4d.archiver.Net.2
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() {
                final String string;
                try {
                    string = Net.shell(transfer);
                    if (string == null) {
                        string = Net.joinWifi(transfer, str, str2);
                    }
                } catch (Exception e) {
                    string = e.toString();
                }
                if (!transfer.dead) {
                    if (string == null) {
                        transfer.shellSsid = str;
                        transfer.download(null, str3, null);
                        return;
                    }
                    transfer.runOnUiThread(new Runnable() { // from class: com.x4d.archiver.Net.2.1
                        @Override // java.lang.Runnable
                        public void run() {
                            AutoReceive.restore(transfer);
                            Toast.makeText(transfer, "Auto-connect not possible: " + string, 1).show();
                            transfer.noShell = true;
                            transfer.busy = false;
                            transfer.join(uri);
                        }
                    });
                }
            }
        }.start();
    }

    static boolean works(Transfer transfer) {
        Run runShell = Adb.shell(transfer, "id");
        return runShell.out.contains("uid=2000") || runShell.out.contains("uid=0");
    }

    static boolean installed(Transfer transfer) {
        try {
            transfer.getPackageManager().getPackageInfo(ShizukuProvider.MANAGER_APPLICATION_ID, 0);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    static String shell(Transfer transfer) throws InterruptedException {
        if (Adb.ready() && works(transfer)) {
            return null;
        }
        if (installed(transfer)) {
            for (int i = 0; i < 25 && ShizukuHelper.state() == 0; i++) {
                Thread.sleep(100L);
            }
            if (ShizukuHelper.state() == 2) {
                Adb.via = 3;
                return null;
            }
        }
        if (Adb.mode(transfer) != 0) {
            if (Adb.connect(transfer)) {
                return null;
            }
        } else if (Adb.prefs(transfer).getBoolean("paired", false)) {
            Adb.prefs(transfer).edit().putInt("mode", 1).commit();
            try {
                boolean zConnect = Adb.connect(transfer);
                Adb.prefs(transfer).edit().putInt("mode", 0).commit();
                if (zConnect) {
                    return null;
                }
            } catch (Throwable th) {
                Adb.prefs(transfer).edit().putInt("mode", 0).commit();
                throw th;
            }
        }
        if (ShizukuHelper.state() == 1) {
            transfer.say("Allow X4D Archiver in Shizuku…");
            ShizukuHelper.requestPermission();
            for (int i2 = 0; i2 < 150 && ShizukuHelper.state() == 1; i2++) {
                Thread.sleep(100L);
            }
            if (ShizukuHelper.state() == 2) {
                Adb.via = 3;
                return null;
            }
        }
        return "LADB and Shizuku are not running";
    }

    static String joinWifi(Transfer transfer, String str, String str2) throws InterruptedException {
        Adb.shell(transfer, "cmd wifi set-wifi-enabled enabled");
        String[] strArr = {"wpa2", "wpa2", "wpa3"};
        String str3 = "the hotspot was not found";
        for (int i = 0; i < strArr.length && !transfer.dead; i++) {
            Adb.shell(transfer, "cmd wifi start-scan");
            Thread.sleep(1500L);
            Run runShell = Adb.shell(transfer, "cmd wifi connect-network " + Adb.quote(str) + " " + strArr[i] + " " + Adb.quote(str2));
            String lowerCase = runShell.out.toLowerCase();
            Objects.requireNonNull(runShell);
            if (lowerCase.contains("exception") || lowerCase.contains("unknown command")) {
                str3 = "this Android refused the Wi-Fi command";
            } else {
                for (int i2 = 0; i2 < 18 && !transfer.dead; i2++) {
                    Thread.sleep(500L);
                    if (Adb.shell(transfer, "cmd wifi status").out.contains("connected to \"" + str + "\"") && transfer.gateways().length() > 0) {
                        return null;
                    }
                }
                transfer.say("Still connecting to the sender…");
            }
        }
        return str3;
    }
}
