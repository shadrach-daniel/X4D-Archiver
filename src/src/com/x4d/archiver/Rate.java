package com.x4d.archiver;

import java.util.ArrayDeque;
import java.util.Locale;

/* JADX INFO: loaded from: classes3.dex */
final class Rate {
    private final ArrayDeque<long[]> seen = new ArrayDeque<>();

    Rate() {
    }

    synchronized String add(long j, long j2) {
        String str;
        if (!this.seen.isEmpty() && j < this.seen.peekLast()[1]) {
            this.seen.clear();
        }
        this.seen.addLast(new long[]{j2, j});
        while (this.seen.size() > 2 && j2 - this.seen.peekFirst()[0] > 3000) {
            this.seen.removeFirst();
        }
        long j3 = j2 - this.seen.peekFirst()[0];
        if (j3 < 500) {
            str = "";
        } else {
            double d = ((j - this.seen.peekFirst()[1]) * 1000.0d) / j3;
            str = d >= 1048576.0d ? String.format(Locale.US, "%.1f MB/s", Double.valueOf(d / 1048576.0d)) : String.format(Locale.US, "%.0f KB/s", Double.valueOf(d / 1024.0d));
        }
        return str;
    }
}
