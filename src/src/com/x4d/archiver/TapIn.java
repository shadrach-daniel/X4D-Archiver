package com.x4d.archiver;

import android.content.Intent;
import android.net.Uri;
import android.nfc.NdefMessage;
import android.nfc.Tag;
import android.nfc.tech.Ndef;

/* JADX INFO: loaded from: classes6.dex */
final class TapIn {
    static final String HOLD = "Keep the phones together…";
    static volatile String info = "";
    static volatile boolean reading;

    TapIn() {
    }

    /* JADX WARN: Type inference failed for: r0v3, types: [com.x4d.archiver.TapIn$1] */
    static void start(final Transfer transfer, final Tag tag, Intent intent) {
        if (!reading && (intent.getFlags() & 1048576) == 0) {
            info = "Android saved no data from the tap";
            try {
                Ndef ndef = Ndef.get(tag);
                NdefMessage cachedNdefMessage = ndef == null ? null : ndef.getCachedNdefMessage();
                Uri uri = cachedNdefMessage != null ? cachedNdefMessage.getRecords()[0].toUri() : null;
                if (uri != null && "x4dshare".equals(uri.getScheme())) {
                    Net.connect(transfer, uri);
                    return;
                }
            } catch (Exception e) {
            }
            reading = true;
            new Thread() { // from class: com.x4d.archiver.TapIn.1
                @Override // java.lang.Thread, java.lang.Runnable
                public void run() {
                    try {
                        transfer.tapped(tag);
                    } finally {
                        transfer.ui.post(new Runnable() { // from class: com.x4d.archiver.TapIn.1.1
                            @Override // java.lang.Runnable
                            public void run() {
                                TapIn.done(transfer);
                            }
                        });
                    }
                }
            }.start();
        }
    }

    static void done(Transfer transfer) {
        reading = false;
        if (!transfer.dead && !transfer.send && !transfer.busy) {
            transfer.reader(true);
        }
    }

    static void failed(final Transfer transfer, Exception exc) {
        if (!reading) {
            transfer.say("Tap didn't finish: " + (exc.getMessage() == null ? "the phones moved apart" : exc.getMessage()) + "\nHold the phones together, or use Scan QR code.");
            return;
        }
        info += "\nFirst read: " + exc.getClass().getSimpleName() + (exc.getMessage() == null ? "" : ", " + exc.getMessage());
        transfer.say(HOLD);
        transfer.ui.postDelayed(new Runnable() { // from class: com.x4d.archiver.TapIn.2
            @Override // java.lang.Runnable
            public void run() {
                if (!transfer.dead && !transfer.send && !transfer.busy && transfer.status != null && TapIn.HOLD.contentEquals(transfer.status.getText())) {
                    transfer.say("Didn't get the details yet.\nBring the phones together, or use Scan QR code.\n\n" + TapIn.info);
                }
            }
        }, 6000L);
    }
}
