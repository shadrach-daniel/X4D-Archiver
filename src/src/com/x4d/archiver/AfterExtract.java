package com.x4d.archiver;

import java.io.File;

/* JADX INFO: loaded from: classes10.dex */
public final class AfterExtract {
    private AfterExtract() {
    }

    public static void offer(final MainActivity mainActivity, final File file, int i) {
        if (i == 0 && !mainActivity.isFinishing() && !mainActivity.isDestroyed() && file.isFile() && !file.getName().toLowerCase().matches(".*(\\.\\d{3}|\\.part\\d+\\.rar|\\.z\\d\\d|\\.r\\d\\d)")) {
            mainActivity.confirm("Extracted. Permanently delete \"" + file.getName() + "\"?", "Delete", new Runnable() { // from class: com.x4d.archiver.AfterExtract.1
                @Override // java.lang.Runnable
                public void run() {
                    mainActivity.toast(file.delete() ? "Archive deleted" : "Could not delete the archive");
                    mainActivity.refresh();
                }
            });
        }
    }
}
