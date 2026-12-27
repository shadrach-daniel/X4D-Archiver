package com.x4d.archiver;

import java.io.File;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
final class Lister extends Thread {
    private static int latest;
    private final MainActivity a;
    private final File dir;
    private final File[] files;
    private final int seq;

    private Lister(MainActivity mainActivity, File file, File[] fileArr) {
        this.a = mainActivity;
        this.dir = file;
        this.files = fileArr;
        int i = latest + 1;
        latest = i;
        this.seq = i;
    }

    static void go(MainActivity mainActivity, File file, File[] fileArr) {
        mainActivity.items.clear();
        mainActivity.redraw();
        new Lister(mainActivity, file, fileArr).start();
    }

    @Override // java.lang.Thread, java.lang.Runnable
    public void run() {
        final ArrayList arrayList = new ArrayList();
        if (this.files != null) {
            for (int i = 0; i < this.files.length; i++) {
                File file = this.files[i];
                arrayList.add(new MainActivity.Item(file.getName(), file.isDirectory(), file.length(), file.lastModified()));
            }
        }
        this.a.ui.post(new Runnable() { // from class: com.x4d.archiver.Lister.1
            @Override // java.lang.Runnable
            public void run() {
                if (Lister.this.seq == Lister.latest && Lister.this.a.arc == null && Lister.this.dir.equals(Lister.this.a.dir)) {
                    if (Lister.this.files == null) {
                        Lister.this.a.path.setText(Lister.this.dir.getPath() + "  (needs Root access)");
                    }
                    Lister.this.a.fill(arrayList);
                }
            }
        });
    }
}
