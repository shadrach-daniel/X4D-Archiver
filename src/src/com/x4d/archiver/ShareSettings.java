package com.x4d.archiver;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.widget.LinearLayout;
import android.widget.Switch;

/* JADX INFO: loaded from: classes8.dex */
public final class ShareSettings {
    static boolean set(Context context) {
        return Adb.prefs(context).getBoolean("paired", false) || ShizukuHelper.state() == 2;
    }

    static boolean auto(Context context) {
        return Adb.prefs(context).getBoolean("autojoin", set(context));
    }

    static void add(final MainActivity mainActivity, LinearLayout linearLayout) {
        LinearLayout linearLayout2 = (LinearLayout) linearLayout.getParent();
        mainActivity.section(linearLayout2, "Wireless file sharing");
        final Switch r1 = new Switch(mainActivity);
        r1.setChecked(auto(mainActivity));
        r1.setClickable(false);
        mainActivity.line(mainActivity.card(linearLayout2), "Auto-accept sender's network", "When receiving, join the sender's Wi-Fi by itself. Needs a one-time ADB pairing or Shizuku. When off, Android asks you to tap Connect.", new Runnable() { // from class: com.x4d.archiver.ShareSettings.1
            @Override // java.lang.Runnable
            public void run() {
                if (r1.isChecked()) {
                    r1.setChecked(false);
                    Adb.prefs(mainActivity).edit().putBoolean("autojoin", false).apply();
                } else if (ShareSettings.set(mainActivity)) {
                    r1.setChecked(true);
                    Adb.prefs(mainActivity).edit().putBoolean("autojoin", true).apply();
                } else {
                    ShareSettings.pair(mainActivity);
                }
            }
        }).addView(r1);
    }

    static void pair(final MainActivity mainActivity) {
        new AlertDialog.Builder(mainActivity).setTitle("Pair ADB for automatic receiving").setMessage("Pair once so this phone can join the sender by itself.\n\n1. Connect to any Wi-Fi.\n2. Turn on Developer options and Wireless debugging.\n3. Tap \"Pair device with pairing code\".\n4. Keep that popup open and type the code into the X4D notification.").setNegativeButton("Not now", (DialogInterface.OnClickListener) null).setPositiveButton("Pair now", new DialogInterface.OnClickListener() { // from class: com.x4d.archiver.ShareSettings.2
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                Adb.prefs(mainActivity).edit().remove("autojoin").apply();
                PairReceiver.notify(mainActivity, "Open the pairing popup, then enter the code here", true);
                try {
                    mainActivity.startActivity(new Intent("android.settings.APPLICATION_DEVELOPMENT_SETTINGS"));
                } catch (Exception e) {
                    mainActivity.startActivity(new Intent("android.settings.DEVICE_INFO_SETTINGS"));
                }
            }
        }).show();
    }
}
