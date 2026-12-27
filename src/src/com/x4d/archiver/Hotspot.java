package com.x4d.archiver;

import android.content.Intent;
import android.location.LocationManager;
import android.net.Uri;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.view.ViewGroup;

/* JADX INFO: loaded from: classes8.dex */
public final class Hotspot {
    static int generation;
    static boolean pending;
    static boolean retry;
    static Transfer want;

    static void start(Transfer transfer) {
        want = transfer;
        generation = transfer.generation;
        retry = false;
        transfer.qr.setVisibility(8);
        transfer.hint.setText("Starting hotspot…");
        if (!pending) {
            try {
                pending = true;
                ((WifiManager) transfer.getApplicationContext().getSystemService("wifi")).startLocalOnlyHotspot(new WifiManager.LocalOnlyHotspotCallback() { // from class: com.x4d.archiver.Hotspot.1
                    @Override // android.net.wifi.WifiManager.LocalOnlyHotspotCallback
                    public void onStarted(WifiManager.LocalOnlyHotspotReservation localOnlyHotspotReservation) {
                        Hotspot.pending = false;
                        Transfer transfer2 = Hotspot.want;
                        if (transfer2 == null || transfer2.dead || !transfer2.hotspot || !transfer2.send || transfer2.generation != Hotspot.generation) {
                            localOnlyHotspotReservation.close();
                            return;
                        }
                        transfer2.spot = localOnlyHotspotReservation;
                        transfer2.qr.setVisibility(0);
                        if (Build.VERSION.SDK_INT < 30) {
                            transfer2.serve(localOnlyHotspotReservation.getWifiConfiguration().SSID, localOnlyHotspotReservation.getWifiConfiguration().preSharedKey);
                        } else {
                            transfer2.serve(localOnlyHotspotReservation.getSoftApConfiguration().getSsid(), localOnlyHotspotReservation.getSoftApConfiguration().getPassphrase());
                        }
                    }

                    @Override // android.net.wifi.WifiManager.LocalOnlyHotspotCallback
                    public void onFailed(int i) {
                        Hotspot.pending = false;
                        Transfer transfer2 = Hotspot.want;
                        if (transfer2 != null && !transfer2.dead && transfer2.hotspot && transfer2.generation == Hotspot.generation) {
                            Hotspot.fail(transfer2, "Hotspot failed (" + i + "). Turn off your normal hotspot or tethering, then try again.", null, null);
                        }
                    }

                    @Override // android.net.wifi.WifiManager.LocalOnlyHotspotCallback
                    public void onStopped() {
                        Hotspot.pending = false;
                    }
                }, transfer.ui);
            } catch (Exception e) {
                pending = false;
                explain(transfer, e);
            }
        }
    }

    static void explain(Transfer transfer, Exception exc) {
        if (transfer.checkSelfPermission("android.permission.ACCESS_FINE_LOCATION") != 0 || (Build.VERSION.SDK_INT >= 33 && transfer.checkSelfPermission("android.permission.NEARBY_WIFI_DEVICES") != 0)) {
            fail(transfer, "Allow precise Location and Nearby devices for X4D Archiver.", "Open app permissions", new Intent("android.settings.APPLICATION_DETAILS_SETTINGS", Uri.parse("package:" + transfer.getPackageName())));
        } else if (Build.VERSION.SDK_INT >= 28 && !((LocationManager) transfer.getSystemService("location")).isLocationEnabled()) {
            fail(transfer, "Location is turned off. Android needs it on to start a hotspot.", "Turn on Location", new Intent("android.settings.LOCATION_SOURCE_SETTINGS"));
        } else {
            fail(transfer, "Cannot start the hotspot: " + exc.getMessage(), null, null);
        }
    }

    static void fail(final Transfer transfer, String str, String str2, final Intent intent) {
        transfer.hint.setText(str);
        ViewGroup viewGroup = (ViewGroup) transfer.hint.getParent();
        if (intent != null) {
            transfer.button(viewGroup, str2, true, new Runnable() { // from class: com.x4d.archiver.Hotspot.2
                @Override // java.lang.Runnable
                public void run() {
                    Hotspot.retry = true;
                    try {
                        transfer.startActivity(intent);
                    } catch (Exception e) {
                        transfer.startActivity(new Intent("android.settings.SETTINGS"));
                    }
                }
            });
        }
        transfer.button(viewGroup, "Try again", false, new Runnable() { // from class: com.x4d.archiver.Hotspot.3
            @Override // java.lang.Runnable
            public void run() {
                transfer.offer();
            }
        });
    }

    static void resume(Transfer transfer) {
        if (retry && want == transfer && transfer.hotspot && transfer.send) {
            retry = false;
            transfer.offer();
        }
    }
}
