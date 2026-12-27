package com.x4d.archiver;

import android.nfc.cardemulation.HostApduService;
import android.os.Bundle;
import android.os.Handler;
import java.util.Arrays;

/* JADX INFO: loaded from: classes4.dex */
public class Tap extends HostApduService {
    static volatile byte[] ndef;
    static volatile Runnable seen;
    byte[] file;
    static volatile String trace = "";
    static final byte[] CC = {0, 15, 32, 0, -1, 0, -1, 4, 6, -31, 4, 4, 0, 0, -1};

    void note(String str) {
        if (trace.length() < 160) {
            trace += str + " ";
        }
        Runnable runnable = seen;
        if (runnable != null) {
            new Handler(getMainLooper()).post(runnable);
        }
    }

    static byte[] sw(int i, int i2) {
        return new byte[]{(byte) i, (byte) i2};
    }

    @Override // android.nfc.cardemulation.HostApduService
    public byte[] processCommandApdu(byte[] bArr, Bundle bundle) {
        byte[] bArr2 = ndef;
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i < bArr.length && i < 7; i++) {
            sb.append(String.format("%02X", Integer.valueOf(bArr[i] & 255)));
        }
        note(bArr2 == null ? "(nothing to send) " + ((Object) sb) : sb.toString());
        if (bArr2 == null || bArr.length < 5) {
            return sw(106, 130);
        }
        if (bArr[1] == -92) {
            if (bArr[2] == 4) {
                this.file = null;
                return sw(144, 0);
            }
            if (bArr.length < 7) {
                return sw(106, 130);
            }
            if (bArr[5] == -31 && bArr[6] == 3) {
                this.file = CC;
                return sw(144, 0);
            }
            if (bArr[5] != -31 || bArr[6] != 4) {
                return sw(106, 130);
            }
            this.file = new byte[bArr2.length + 2];
            this.file[0] = (byte) (bArr2.length >> 8);
            this.file[1] = (byte) bArr2.length;
            System.arraycopy(bArr2, 0, this.file, 2, bArr2.length);
            return sw(144, 0);
        }
        if (bArr[1] == -80 && this.file != null) {
            int i2 = (bArr[3] & 255) | ((bArr[2] & 255) << 8);
            int i3 = bArr[4] & 255;
            if (i3 == 0) {
                i3 = 256;
            }
            if (i2 >= this.file.length) {
                return sw(107, 0);
            }
            int iMin = Math.min(i3, this.file.length - i2);
            byte[] bArrCopyOfRange = Arrays.copyOfRange(this.file, i2, i2 + iMin + 2);
            bArrCopyOfRange[iMin] = -112;
            bArrCopyOfRange[iMin + 1] = 0;
            return bArrCopyOfRange;
        }
        return sw(109, 0);
    }

    @Override // android.nfc.cardemulation.HostApduService
    public void onDeactivated(int i) {
    }
}
