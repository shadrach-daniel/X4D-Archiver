package com.x4d.archiver;

import android.content.Intent;
import android.widget.Toast;
import java.io.File;
import java.util.Locale;

/* JADX INFO: loaded from: classes12.dex */
final class PickPackage {
    PickPackage() {
    }

    static boolean take(MainActivity mainActivity, MainActivity.Item item) {
        if (!mainActivity.getIntent().getBooleanExtra("x4d.pick_package", false) || !"com.x4d.pkgstripper".equals(mainActivity.getCallingPackage())) {
            return false;
        }
        File file = new File(mainActivity.dir, item.name);
        if (!file.isFile() || !file.canRead()) {
            return false;
        }
        if (!item.name.toLowerCase(Locale.US).matches(".*\\.(apk|apks|xapk|apkm)")) {
            Toast.makeText(mainActivity, "Pick an APK, APKS, XAPK or APKM file", 0).show();
            return true;
        }
        mainActivity.setResult(-1, new Intent().setData(Files.uri(file)).addFlags(1));
        mainActivity.finish();
        return true;
    }
}
