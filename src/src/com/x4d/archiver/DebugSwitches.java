package com.x4d.archiver;

import android.content.Intent;
import android.provider.Settings;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.Switch;

/* JADX INFO: loaded from: classes.dex */
final class DebugSwitches {
    static final String DEV = "development_settings_enabled";
    static final String WIFI = "adb_wifi_enabled";

    DebugSwitches() {
    }

    static void add(MainActivity mainActivity, LinearLayout linearLayout) {
        linearLayout.addView(make(mainActivity, "Developer options", DEV));
        linearLayout.addView(make(mainActivity, "Wireless debugging (needs Wi-Fi)", WIFI));
    }

    static boolean on(MainActivity mainActivity, String str) {
        return Settings.Global.getInt(mainActivity.getContentResolver(), str, 0) == 1;
    }

    private static Switch make(final MainActivity mainActivity, String str, final String str2) {
        final Switch r0 = new Switch(mainActivity);
        r0.setText(str);
        r0.setTextColor(-1);
        r0.setPadding(mainActivity.dp(10), mainActivity.dp(10), mainActivity.dp(10), mainActivity.dp(10));
        r0.setChecked(on(mainActivity, str2));
        r0.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.x4d.archiver.DebugSwitches.1
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                if (z) {
                    DebugSwitches.set(mainActivity, str2, true);
                } else {
                    mainActivity.confirm("Turning this off disconnects wireless LADB. Continue?", "Turn off", new Runnable() { // from class: com.x4d.archiver.DebugSwitches.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            DebugSwitches.set(mainActivity, str2, false);
                        }
                    });
                    r0.postDelayed(new Runnable() { // from class: com.x4d.archiver.DebugSwitches.1.2
                        @Override // java.lang.Runnable
                        public void run() {
                            r0.setOnCheckedChangeListener(null);
                            mainActivity.showRoot();
                        }
                    }, 0L);
                }
            }
        });
        return r0;
    }

    static void set(final MainActivity mainActivity, final String str, final boolean z) {
        mainActivity.work("Applying", new MainActivity.Job() { // from class: com.x4d.archiver.DebugSwitches.2
            @Override // com.x4d.archiver.MainActivity.Job
            public String run() {
                final boolean zPutInt;
                if (z) {
                    Watch.rearm(mainActivity);
                } else {
                    Watch.disarm(mainActivity);
                }
                int i = z ? 1 : 0;
                try {
                    zPutInt = Settings.Global.putInt(mainActivity.getContentResolver(), str, i);
                    try {
                        if (!z && DebugSwitches.DEV.equals(str)) {
                            Settings.Global.putInt(mainActivity.getContentResolver(), DebugSwitches.WIFI, 0);
                        }
                    } catch (SecurityException e) {
                        if (Adb.ready()) {
                            zPutInt = Adb.shell(mainActivity, new StringBuilder().append("settings put global ").append(str).append(" ").append(i).toString()).code == 0;
                        }
                    }
                } catch (SecurityException e2) {
                    zPutInt = false;
                }
                if (zPutInt && z) {
                    MainActivity mainActivity2 = mainActivity;
                    try {
                        Thread.sleep(1500L);
                    } catch (InterruptedException e3) {
                    }
                    Adb.connect(mainActivity);
                }
                mainActivity.ui.post(new Runnable() { // from class: com.x4d.archiver.DebugSwitches.2.1
                    @Override // java.lang.Runnable
                    public void run() {
                        mainActivity.showRoot();
                        if (!zPutInt) {
                            mainActivity.toast("Do this once by hand. After pairing, the switch works here.");
                            try {
                                mainActivity.startActivity(new Intent("android.settings.APPLICATION_DEVELOPMENT_SETTINGS"));
                            } catch (Exception e4) {
                                mainActivity.toast("Open Android Settings > About phone and tap Build number 7 times");
                            }
                        }
                    }
                });
                return null;
            }
        });
    }
}
