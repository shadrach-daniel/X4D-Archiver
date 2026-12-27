package com.x4d.archiver;

import android.os.storage.StorageManager;
import android.os.storage.StorageVolume;
import android.text.TextUtils;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.io.File;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes3.dex */
final class Shortcuts implements View.OnClickListener {
    private static int next;
    private final MainActivity a;
    private final int which;

    private Shortcuts(MainActivity mainActivity, int i) {
        this.a = mainActivity;
        this.which = i;
    }

    static void add(MainActivity mainActivity) {
        LinearLayout linearLayout = new LinearLayout(mainActivity);
        linearLayout.setBackgroundColor(-300150240);
        linearLayout.setPadding(mainActivity.px(20), 0, mainActivity.px(20), mainActivity.px(16));
        String[] strArr = {"Home", "Download", "External", "Phone"};
        for (int i = 0; i < strArr.length; i++) {
            TextView textViewText = mainActivity.text(34, -1);
            textViewText.setText(strArr[i]);
            textViewText.setGravity(17);
            textViewText.setSingleLine(true);
            textViewText.setEllipsize(TextUtils.TruncateAt.END);
            textViewText.setPadding(mainActivity.px(10), mainActivity.px(24), mainActivity.px(10), mainActivity.px(24));
            textViewText.setBackground(mainActivity.glass(-651356636));
            textViewText.setOnClickListener(new Shortcuts(mainActivity, i));
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
            layoutParams.setMargins(mainActivity.px(8), 0, mainActivity.px(8), 0);
            linearLayout.addView(textViewText, layoutParams);
            if (i == 3 && (mainActivity instanceof Home)) {
                ((Home) mainActivity).bindPhoneTab(textViewText);
            }
        }
        mainActivity.page.addView(linearLayout);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        if (this.which != 0) {
            if (this.which != 1) {
                if (this.which != 3) {
                    ArrayList arrayList = new ArrayList();
                    for (StorageVolume storageVolume : ((StorageManager) this.a.getSystemService("storage")).getStorageVolumes()) {
                        if (!storageVolume.isPrimary() && storageVolume.getUuid() != null && "mounted".equals(storageVolume.getState())) {
                            arrayList.add(new File("/storage/" + storageVolume.getUuid()));
                        }
                    }
                    if (!arrayList.isEmpty()) {
                        MainActivity mainActivity = this.a;
                        int i = next;
                        next = i + 1;
                        mainActivity.go((File) arrayList.get(i % arrayList.size()));
                        return;
                    }
                    this.a.toast("No SD card or USB drive found");
                    return;
                }
                ((Home) this.a).openPhone();
                return;
            }
            this.a.go(new File(this.a.root, "Download"));
            return;
        }
        this.a.go(this.a.root);
    }
}
