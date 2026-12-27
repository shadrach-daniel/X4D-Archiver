package com.x4d.archiver;

import android.view.View;

/* JADX INFO: loaded from: classes2.dex */
final class Fold {
    private Fold() {
    }

    static void add(final MainActivity mainActivity) {
        Shortcuts.add(mainActivity);
        final View childAt = mainActivity.page.getChildAt(mainActivity.page.getChildCount() - 1);
        childAt.setVisibility(Adb.prefs(mainActivity).getBoolean("shortcuts_hidden", false) ? 8 : 0);
        ((View) mainActivity.titleText.getParent()).setOnClickListener(new View.OnClickListener() { // from class: com.x4d.archiver.Fold.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                boolean z = childAt.getVisibility() == 0;
                childAt.setVisibility(z ? 8 : 0);
                Adb.prefs(mainActivity).edit().putBoolean("shortcuts_hidden", z).apply();
            }
        });
    }
}
