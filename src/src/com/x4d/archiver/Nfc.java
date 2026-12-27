package com.x4d.archiver;

import android.app.Activity;
import android.app.PendingIntent;
import android.content.Intent;
import android.nfc.NfcAdapter;
import android.os.Build;

/* JADX INFO: loaded from: classes5.dex */
final class Nfc {
    Nfc() {
    }

    static void update(Transfer transfer) {
        NfcAdapter defaultAdapter;
        if (transfer.send && !transfer.quieted && !transfer.dead && Tap.ndef != null && (defaultAdapter = NfcAdapter.getDefaultAdapter(transfer)) != null) {
            if (Build.VERSION.SDK_INT >= 35) {
                try {
                    NfcAdapter.class.getMethod("setDiscoveryTechnology", Activity.class, Integer.TYPE, Integer.TYPE).invoke(defaultAdapter, transfer, Integer.valueOf(NfcAdapter.class.getField("FLAG_READER_DISABLE").getInt(null)), Integer.valueOf(NfcAdapter.class.getField("FLAG_LISTEN_KEEP").getInt(null)));
                    return;
                } catch (Exception e) {
                }
            }
            try {
                defaultAdapter.enableForegroundDispatch(transfer, PendingIntent.getActivity(transfer, 7, new Intent(transfer, transfer.getClass()).addFlags(536870912), Build.VERSION.SDK_INT >= 31 ? 33554432 : 0), null, null);
            } catch (Exception e2) {
            }
        }
    }

    static void off(Transfer transfer) {
        NfcAdapter defaultAdapter = NfcAdapter.getDefaultAdapter(transfer);
        if (defaultAdapter != null) {
            if (Build.VERSION.SDK_INT >= 35) {
                try {
                    NfcAdapter.class.getMethod("resetDiscoveryTechnology", Activity.class).invoke(defaultAdapter, transfer);
                } catch (Exception e) {
                }
            }
            try {
                defaultAdapter.disableForegroundDispatch(transfer);
            } catch (Exception e2) {
            }
        }
    }

    static void reader(Transfer transfer, boolean z) {
        if (!z) {
            update(transfer);
        } else {
            off(transfer);
        }
    }
}
