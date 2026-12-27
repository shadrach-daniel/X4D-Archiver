package com.x4d.archiver;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.provider.Settings;

/* JADX INFO: loaded from: classes7.dex */
final class AutoReceive {
    static final String[] KEYS = {"adb_wifi_enabled", "development_settings_enabled"};
    static boolean asked;

    AutoReceive() {
    }

    static void prompt(final Transfer transfer) {
        if (!asked && !transfer.busy && transfer.offered == null && !Adb.prefs(transfer).getBoolean("paired", false) && ShizukuHelper.state() != 2) {
            asked = true;
            new AlertDialog.Builder(transfer).setTitle("Pair ADB for automatic receiving").setMessage("Pair once so this phone can join the sender by itself.\n\n1. Connect to any Wi-Fi.\n2. Turn on Developer options and Wireless debugging.\n3. Tap \"Pair device with pairing code\".\n4. Keep that popup open and type the code into the X4D notification.").setNegativeButton("Not now", (DialogInterface.OnClickListener) null).setPositiveButton("Pair now", new DialogInterface.OnClickListener() { // from class: com.x4d.archiver.AutoReceive.1
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i) {
                    PairReceiver.notify(transfer, "Open the pairing popup, then enter the code here", true);
                    try {
                        transfer.startActivity(new Intent("android.settings.APPLICATION_DEVELOPMENT_SETTINGS"));
                    } catch (Exception e) {
                        transfer.startActivity(new Intent("android.settings.DEVICE_INFO_SETTINGS"));
                    }
                }
            }).show();
        }
    }

    static void remember(Transfer transfer) {
        SharedPreferences.Editor editorEdit = Adb.prefs(transfer).edit();
        for (String str : KEYS) {
            if (Settings.Global.getInt(transfer.getContentResolver(), str, 0) == 0) {
                editorEdit.putBoolean("restore_" + str, true);
            }
        }
        editorEdit.commit();
    }

    static void restore(Transfer transfer) {
        SharedPreferences sharedPreferencesPrefs = Adb.prefs(transfer);
        for (String str : KEYS) {
            if (sharedPreferencesPrefs.getBoolean("restore_" + str, false)) {
                try {
                    Settings.Global.putInt(transfer.getContentResolver(), str, 0);
                    sharedPreferencesPrefs.edit().remove("restore_" + str).commit();
                } catch (Exception e) {
                }
            }
        }
    }
}
