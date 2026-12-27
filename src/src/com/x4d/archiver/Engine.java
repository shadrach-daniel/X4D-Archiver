package com.x4d.archiver;

import android.content.Context;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
final class Engine {
    private Engine() {
    }

    static StringBuilder start(Context context, boolean z) {
        StringBuilder sbAppend = new StringBuilder(ArcOps.q(context.getApplicationInfo().nativeLibraryDir + "/libx4dx.so")).append(z ? " mv" : " cp");
        if (!Adb.prefs(context).getBoolean("speed_mb", true)) {
            sbAppend.append(" --kb");
        }
        return sbAppend;
    }

    static void add(StringBuilder sb, String str, String str2) {
        sb.append(' ').append(ArcOps.q(str)).append(' ').append(ArcOps.q(str2));
    }

    static String addFiles(String str, List<String> list, String str2, String str3, boolean z, String str4, boolean z2, String str5) {
        StringBuilder sb = new StringBuilder("mkdir -p " + ArcOps.q(str5 + "/in/" + str4));
        for (String str6 : list) {
            sb.append(str2.startsWith(new StringBuilder().append(str6).append("/").toString()) ? " && cp -r " : " && ln -s ").append(ArcOps.q(str6)).append(' ').append(ArcOps.q(str5 + "/in/" + str4 + ArcOps.name(str6)));
        }
        sb.append(" && ").append(ArcOps.add(str, str2, str3, z, str5));
        if (z2) {
            sb.append(" && rm -rf --");
            Iterator<String> it = list.iterator();
            while (it.hasNext()) {
                sb.append(' ').append(ArcOps.q(it.next()));
            }
        }
        return sb.toString();
    }

    static String takeOut(String str, String str2, String str3, boolean z, List<String> list, String str4, boolean z2, String str5) {
        StringBuilder sb = new StringBuilder(ArcOps.unpack(str, str2, str3, list, str5));
        sb.append(" && ").append(ArcOps.q(str.substring(0, str.lastIndexOf(47) + 1) + "libx4dx.so")).append(" mv --strict");
        for (String str6 : list) {
            add(sb, str5 + "/out/" + str6, str4 + "/" + ArcOps.name(str6));
        }
        if (z2) {
            sb.append(" && ").append(ArcOps.delete(str, str2, str3, z, list));
        }
        return sb.toString();
    }
}
