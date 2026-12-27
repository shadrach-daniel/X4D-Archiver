package com.x4d.archiver;

import android.content.ClipData;
import android.content.Intent;
import android.net.Uri;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;

/* JADX INFO: loaded from: classes4.dex */
public class Pick extends Home {
    @Override // com.x4d.archiver.Home, com.x4d.archiver.MainActivity
    void fileMenu(MainActivity.Item item) {
        toggle(item.name);
    }

    @Override // com.x4d.archiver.Home, com.x4d.archiver.MainActivity
    void itemMenu(MainActivity.Item item) {
        toggle(item.name);
    }

    @Override // com.x4d.archiver.Home, com.x4d.archiver.MainActivity
    void drawBottom() {
        if (this.bottom != null) {
            this.bottom.removeAllViews();
            this.fab.setVisibility(8);
            footer();
            TextView textViewText = text(15, -1);
            textViewText.setText(this.picked.isEmpty() ? "  Tap a file to send it" : "  " + this.picked.size() + " selected");
            this.bottom.addView(textViewText);
            Button button = button("Cancel", new View.OnClickListener() { // from class: com.x4d.archiver.Pick.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    Pick.this.finish();
                }
            });
            if (this.picked.isEmpty()) {
                this.bottom.addView(bar(button));
            } else {
                this.bottom.addView(bar(button("Send", new View.OnClickListener() { // from class: com.x4d.archiver.Pick.2
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        Pick.this.done();
                    }
                }), button));
            }
        }
    }

    void done() {
        ArrayList arrayList = new ArrayList();
        Iterator<String> it = this.picked.iterator();
        while (it.hasNext()) {
            File file = new File(this.dir, it.next());
            if (this.arc == null && file.isFile() && file.canRead()) {
                arrayList.add(Files.uri(file));
            }
        }
        if (arrayList.isEmpty()) {
            toast("Pick files, not folders");
            return;
        }
        ClipData clipDataNewRawUri = ClipData.newRawUri("", (Uri) arrayList.get(0));
        int i = 1;
        while (true) {
            int i2 = i;
            if (i2 < arrayList.size()) {
                clipDataNewRawUri.addItem(new ClipData.Item((Uri) arrayList.get(i2)));
                i = i2 + 1;
            } else {
                Intent intent = new Intent();
                intent.setClipData(clipDataNewRawUri);
                setResult(-1, intent);
                finish();
                return;
            }
        }
    }
}
