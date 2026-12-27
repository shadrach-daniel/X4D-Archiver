package com.x4d.archiver;

import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;
import java.io.File;
import java.lang.ref.WeakReference;

/* JADX INFO: loaded from: classes9.dex */
final class DestPick {
    private static File archive;
    private static WeakReference<MainActivity> owner;

    DestPick() {
    }

    static boolean active(MainActivity mainActivity) {
        return (archive == null || owner == null || owner.get() != mainActivity) ? false : true;
    }

    static void start(MainActivity mainActivity, File file) {
        owner = new WeakReference<>(mainActivity);
        archive = file;
        mainActivity.picked.clear();
        mainActivity.filter = "";
        mainActivity.refresh();
        mainActivity.redraw();
        mainActivity.toast("Open a folder, then tap Extract here");
    }

    static void clear() {
        archive = null;
        owner = null;
    }

    static boolean draw(final MainActivity mainActivity) {
        if (!active(mainActivity) || mainActivity.arc != null || mainActivity.bottom == null) {
            return false;
        }
        mainActivity.picked.clear();
        mainActivity.bottom.removeAllViews();
        mainActivity.fab.setVisibility(8);
        mainActivity.footer();
        TextView textViewText = mainActivity.text(34, -1);
        textViewText.setText("  Extract " + archive.getName() + " to this folder");
        textViewText.setSingleLine(true);
        textViewText.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        mainActivity.bottom.addView(textViewText);
        mainActivity.bottom.addView(mainActivity.bar(mainActivity.button("Extract here", new View.OnClickListener() { // from class: com.x4d.archiver.DestPick.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                DestPick.here(mainActivity);
            }
        }), mainActivity.button("New folder", new View.OnClickListener() { // from class: com.x4d.archiver.DestPick.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                mainActivity.make(true);
            }
        }), mainActivity.button("Cancel", new View.OnClickListener() { // from class: com.x4d.archiver.DestPick.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                DestPick.cancel(mainActivity);
            }
        })));
        return true;
    }

    static boolean block(MainActivity mainActivity) {
        if (!active(mainActivity)) {
            return false;
        }
        mainActivity.toast("Open a folder, then tap Extract here");
        return true;
    }

    static boolean back(MainActivity mainActivity) {
        if (!active(mainActivity) || mainActivity.inSettings || mainActivity.arc != null || mainActivity.filter.length() > 0 || !mainActivity.dir.equals(mainActivity.root)) {
            return false;
        }
        cancel(mainActivity);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void here(MainActivity mainActivity) {
        File file = archive;
        File file2 = mainActivity.dir;
        if (file != null) {
            if (file2.getPath().startsWith("/@phone")) {
                mainActivity.toast("Pick a folder on this device");
                return;
            }
            clear();
            mainActivity.redraw();
            mainActivity.extract(file, file2, "");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void cancel(MainActivity mainActivity) {
        File file = archive;
        clear();
        if (file != null) {
            mainActivity.dir = file.getParentFile();
        }
        mainActivity.filter = "";
        mainActivity.refresh();
        mainActivity.redraw();
    }
}
