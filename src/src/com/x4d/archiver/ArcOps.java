package com.x4d.archiver;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
final class ArcOps {
    ArcOps() {
    }

    static String q(String str) {
        return "'" + str.replace("'", "'\\''") + "'";
    }

    static boolean editable(String str) {
        return str.toLowerCase().matches(".*\\.(zip|7z|tar|jar|apk|rar)");
    }

    static String parent(String str) {
        int iLastIndexOf = str.lastIndexOf(47);
        return iLastIndexOf < 0 ? "" : str.substring(0, iLastIndexOf + 1);
    }

    static String name(String str) {
        return str.substring(str.lastIndexOf(47) + 1);
    }

    static String keys(String str, String str2, boolean z) {
        String str3 = str2.length() > 0 ? " " + q("-p" + str2) : "";
        if (str2.length() > 0 && str.toLowerCase().endsWith(".7z") && z) {
            str3 = str3 + " -mhe=on";
        }
        return (str2.length() <= 0 || !str.toLowerCase().endsWith(".zip")) ? str3 : str3 + " -mem=AES256";
    }

    static String delete(String str, String str2, String str3, boolean z, List<String> list) {
        StringBuilder sb = new StringBuilder(q(str) + " d -y -spd -bsp1" + keys(str2, str3, z) + " -- " + q(str2));
        Iterator<String> it = list.iterator();
        while (it.hasNext()) {
            sb.append(' ').append(q(it.next()));
        }
        return sb.append(" </dev/null").toString();
    }

    static String rename(String str, String str2, String str3, boolean z, List<String> list) {
        StringBuilder sb = new StringBuilder(q(str) + " rn -y -spd -bsp1" + keys(str2, str3, z) + " -- " + q(str2));
        Iterator<String> it = list.iterator();
        while (it.hasNext()) {
            sb.append(' ').append(q(it.next()));
        }
        return sb.append(" </dev/null").toString();
    }

    static String unpack(String str, String str2, String str3, List<String> list, String str4) {
        StringBuilder sb = new StringBuilder("mkdir -p " + q(str4 + "/out") + " && " + q(str) + " x -y -spd -bsp1 " + q("-p" + str3) + " " + q("-o" + str4 + "/out") + " -- " + q(str2));
        Iterator<String> it = list.iterator();
        while (it.hasNext()) {
            sb.append(' ').append(q(it.next()));
        }
        return sb.append(" </dev/null").toString();
    }

    static String add(String str, String str2, String str3, boolean z, String str4) {
        return "( cd " + q(str4 + "/in") + " && " + q(str) + " a -y -bsp1" + keys(str2, str3, z) + " -- " + q(str2) + " " + q("*") + " </dev/null )";
    }

    static String transfer(String str, String str2, String str3, boolean z, List<String> list, String str4, String str5, boolean z2, List<String> list2, boolean z3, String str6) {
        int i = 0;
        if (z3 && str2.equals(str4)) {
            ArrayList arrayList = new ArrayList();
            while (true) {
                int i2 = i;
                if (i2 < list.size()) {
                    arrayList.add(list.get(i2));
                    arrayList.add(list2.get(i2));
                    i = i2 + 1;
                } else {
                    return rename(str, str4, str5, z2, arrayList);
                }
            }
        } else {
            StringBuilder sb = new StringBuilder(unpack(str, str2, str3, list, str6));
            while (true) {
                int i3 = i;
                if (i3 >= list.size()) {
                    break;
                }
                sb.append(" && mkdir -p ").append(q(str6 + "/in/" + parent(list2.get(i3))));
                sb.append(" && mv ").append(q(str6 + "/out/" + list.get(i3))).append(' ').append(q(str6 + "/in/" + list2.get(i3)));
                i = i3 + 1;
            }
            sb.append(" && ").append(add(str, str4, str5, z2, str6));
            if (z3) {
                sb.append(" && ").append(delete(str, str2, str3, z, list));
            }
            return sb.toString();
        }
    }

    static String addFiles(String str, List<String> list, String str2, String str3, boolean z, String str4, boolean z2, String str5) {
        StringBuilder sb = new StringBuilder("mkdir -p " + q(str5 + "/in/" + str4));
        for (String str6 : list) {
            sb.append(" && cp -r ").append(q(str6)).append(' ').append(q(str5 + "/in/" + str4 + name(str6)));
        }
        sb.append(" && ").append(add(str, str2, str3, z, str5));
        if (z2) {
            sb.append(" && rm -rf --");
            Iterator<String> it = list.iterator();
            while (it.hasNext()) {
                sb.append(' ').append(q(it.next()));
            }
        }
        return sb.toString();
    }

    static String takeOut(String str, String str2, String str3, boolean z, List<String> list, String str4, boolean z2, String str5) {
        StringBuilder sb = new StringBuilder(unpack(str, str2, str3, list, str5));
        for (String str6 : list) {
            sb.append(" && cp -r ").append(q(str5 + "/out/" + str6)).append(' ').append(q(str4 + "/" + name(str6)));
        }
        if (z2) {
            sb.append(" && ").append(delete(str, str2, str3, z, list));
        }
        return sb.toString();
    }

    static String cleanup(String str, String str2) {
        return "( " + str + " ); r=$?; rm -rf " + q(str2) + "; exit $r";
    }
}
