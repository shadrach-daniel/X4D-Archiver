package com.x4d.archiver;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.nsd.NsdManager;
import android.net.nsd.NsdServiceInfo;
import android.provider.Settings;
import java.net.NetworkInterface;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/* JADX INFO: loaded from: classes.dex */
public class Adb {
    static final int AUTO = 2;
    static final String LOCAL = "127.0.0.1:5555";
    static final int LOCAL_ADB = 2;
    static final int MANUAL = 1;
    static final int NONE = 0;
    static final int OFF = 0;
    static final int SHIZUKU = 3;
    static final int SU = 1;
    static volatile int via = 0;
    static volatile String serial = "";
    static volatile String last = "";

    static boolean connect(Context context) {
        boolean zConnectNow = connectNow(context);
        if (zConnectNow) {
            Watch.arm(context);
        }
        return zConnectNow;
    }

    static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("x4d", 0);
    }

    static int mode(Context context) {
        return prefs(context).getInt("mode", 0);
    }

    static boolean offline(Context context) {
        return prefs(context).getBoolean("offline", true);
    }

    static boolean ready() {
        return via != 0;
    }

    static String name() {
        if (via == 1) {
            return "Root";
        }
        if (via == 2) {
            return "LADB";
        }
        return via == SHIZUKU ? "Shizuku" : "Off";
    }

    static String quote(String str) {
        return "'" + str.replace("'", "'\\''") + "'";
    }

    static Run adb(Context context, String... strArr) {
        return Run.exec(context, 25, "libadb.so", strArr);
    }

    static int findPort(Context context, String str) {
        final NsdManager nsdManager = (NsdManager) context.getSystemService("servicediscovery");
        final CountDownLatch countDownLatch = new CountDownLatch(1);
        final int[] iArr = {0};
        NsdManager.DiscoveryListener discoveryListener = new NsdManager.DiscoveryListener() { // from class: com.x4d.archiver.Adb.1
            @Override // android.net.nsd.NsdManager.DiscoveryListener
            public void onServiceFound(NsdServiceInfo nsdServiceInfo) {
                nsdManager.resolveService(nsdServiceInfo, new NsdManager.ResolveListener() { // from class: com.x4d.archiver.Adb.1.1
                    @Override // android.net.nsd.NsdManager.ResolveListener
                    public void onServiceResolved(NsdServiceInfo nsdServiceInfo2) {
                        try {
                            if (NetworkInterface.getByInetAddress(nsdServiceInfo2.getHost()) != null) {
                                iArr[0] = nsdServiceInfo2.getPort();
                                countDownLatch.countDown();
                            }
                        } catch (Exception e) {
                        }
                    }

                    @Override // android.net.nsd.NsdManager.ResolveListener
                    public void onResolveFailed(NsdServiceInfo nsdServiceInfo2, int i) {
                    }
                });
            }

            @Override // android.net.nsd.NsdManager.DiscoveryListener
            public void onDiscoveryStarted(String str2) {
            }

            @Override // android.net.nsd.NsdManager.DiscoveryListener
            public void onDiscoveryStopped(String str2) {
            }

            @Override // android.net.nsd.NsdManager.DiscoveryListener
            public void onServiceLost(NsdServiceInfo nsdServiceInfo) {
            }

            @Override // android.net.nsd.NsdManager.DiscoveryListener
            public void onStartDiscoveryFailed(String str2, int i) {
                countDownLatch.countDown();
            }

            @Override // android.net.nsd.NsdManager.DiscoveryListener
            public void onStopDiscoveryFailed(String str2, int i) {
            }
        };
        try {
            nsdManager.discoverServices(str, 1, discoveryListener);
            countDownLatch.await(6L, TimeUnit.SECONDS);
            nsdManager.stopServiceDiscovery(discoveryListener);
        } catch (Exception e) {
        }
        return iArr[0];
    }

    static synchronized boolean pair(Context context, String str) {
        boolean zConnect = false;
        synchronized (Adb.class) {
            synchronized (Adb.class) {
                int iFindPort = findPort(context, "_adb-tls-pairing._tcp");
                if (iFindPort == 0) {
                    last = "Pairing popup not found. Keep it open and try again.";
                } else {
                    String str2 = adb(context, "pair", "localhost:" + iFindPort, str.trim()).out;
                    if (str2.contains("Successfully paired")) {
                        prefs(context).edit().putBoolean("paired", true).apply();
                        if (mode(context) == 0) {
                            prefs(context).edit().putInt("mode", 1).apply();
                        }
                        zConnect = connect(context);
                    } else {
                        last = "Pairing failed: " + str2.trim();
                    }
                }
            }
            return zConnect;
        }
        return zConnect;
    }

    private static boolean tryAdb(Context context, String str) {
        adb(context, "connect", str);
        String str2 = adb(context, "-s", str, "shell", "id").out;
        if (!str2.contains("uid=2000") && !str2.contains("uid=0")) {
            adb(context, "disconnect", str);
            return false;
        }
        serial = str;
        via = 2;
        return true;
    }

    private static void afterAdb(Context context) {
        adb(context, "-s", serial, "shell", "pm grant " + context.getPackageName() + " android.permission.WRITE_SECURE_SETTINGS");
        if (offline(context) && !serial.equals(LOCAL)) {
            String str = serial;
            adb(context, "-s", str, "tcpip", "5555");
            try {
                Thread.sleep(2500L);
            } catch (InterruptedException e) {
            }
            if (!tryAdb(context, LOCAL)) {
                tryAdb(context, str);
            }
        }
    }

    private static synchronized boolean connectNow(Context context) {
        boolean z = true;
        synchronized (Adb.class) {
            synchronized (Adb.class) {
                via = 0;
                if (mode(context) == 0) {
                    last = "Root access is off.";
                    z = false;
                } else if (Run.sh(15, new String[]{"su", "-c", "id"}).out.contains("uid=0")) {
                    via = 1;
                    last = "Connected with root.";
                } else if (tryAdb(context, LOCAL)) {
                    last = "Connected over local ADB. Works without Wi-Fi.";
                } else if (prefs(context).getBoolean("paired", false)) {
                    if (context.checkSelfPermission("android.permission.WRITE_SECURE_SETTINGS") == 0) {
                        try {
                            if (Settings.Global.getInt(context.getContentResolver(), "development_settings_enabled", 0) == 0) {
                                Settings.Global.putInt(context.getContentResolver(), "development_settings_enabled", 1);
                            }
                            if (Settings.Global.getInt(context.getContentResolver(), "adb_wifi_enabled", 0) == 0) {
                                Settings.Global.putInt(context.getContentResolver(), "adb_wifi_enabled", 1);
                                Thread.sleep(1500L);
                            }
                        } catch (Exception e) {
                        }
                    }
                    int iFindPort = findPort(context, "_adb-tls-connect._tcp");
                    if (iFindPort != 0 && tryAdb(context, "localhost:" + iFindPort)) {
                        afterAdb(context);
                        if (via == 2) {
                            last = "Connected over local ADB.";
                        } else if (ShizukuHelper.state() == 2) {
                            via = SHIZUKU;
                            last = "Connected through Shizuku.";
                        } else {
                            last = "Not connected. Pair (Wi-Fi needed) or start Shizuku.";
                            z = false;
                        }
                    } else if (ShizukuHelper.state() == 2) {
                        via = SHIZUKU;
                        last = "Connected through Shizuku.";
                    } else {
                        last = "Not connected. Pair (Wi-Fi needed) or start Shizuku.";
                        z = false;
                    }
                } else if (ShizukuHelper.state() == 2) {
                    via = SHIZUKU;
                    last = "Connected through Shizuku.";
                } else {
                    last = "Not connected. Pair (Wi-Fi needed) or start Shizuku.";
                    z = false;
                }
            }
            return z;
        }
        return z;
    }

    static void disconnect(Context context) {
        via = 0;
        adb(context, "kill-server");
    }

    static Run shell(Context context, String str) {
        if (via == 1) {
            return Run.sh(3600, new String[]{"su", "-c", str});
        }
        if (via == 2) {
            return Run.exec(context, 3600, "libadb.so", "-s", serial, "shell", str);
        }
        return via == SHIZUKU ? ShizukuHelper.run(str) : new Run(-1, "Not connected. Open Settings > Root.");
    }
}
