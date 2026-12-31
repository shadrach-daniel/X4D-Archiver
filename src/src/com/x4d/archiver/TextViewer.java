package com.x4d.archiver;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.TextUtils;
import android.text.format.Formatter;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;

/* JADX INFO: loaded from: classes11.dex */
public final class TextViewer extends Activity {
    private BaseAdapter adapter;
    private TextView count;
    private File file;
    private ListView list;
    private int page;
    private LinearLayout pager;
    private int request;
    private TextView status;
    private TextView title;
    private String[] lines = new String[0];
    private String text = "";
    private int pages = 1;
    private int size = 13;
    private int found = -1;
    private boolean wrap = true;

    @Override // android.app.Activity
    public void onBackPressed() {
        if (HexScreen.back(this)) {
            return;
        }
        super.onBackPressed();
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        if (HexScreen.attach(this)) {
            return;
        }
        getWindow().setStatusBarColor(-15594721);
        getWindow().setNavigationBarColor(-14740173);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setBackgroundColor(-15594721);
        linearLayout.setFitsSystemWindows(true);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setGravity(16);
        linearLayout2.setPadding(Ui.dp(this, 6.0f), Ui.dp(this, 8.0f), Ui.dp(this, 16.0f), Ui.dp(this, 8.0f));
        linearLayout2.addView(Ui.icon(this, 0, -922625, new View.OnClickListener() { // from class: com.x4d.archiver.TextViewer.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                TextViewer.this.finish();
            }
        }), new LinearLayout.LayoutParams(Ui.dp(this, 48.0f), Ui.dp(this, 48.0f)));
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        linearLayout3.setPadding(Ui.dp(this, 6.0f), 0, 0, 0);
        this.title = Ui.text(this, "", 17.0f, -922625, true);
        this.title.setSingleLine(true);
        this.title.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        this.status = Ui.text(this, "", 12.0f, -6516808, false);
        linearLayout3.addView(this.title);
        linearLayout3.addView(this.status);
        linearLayout2.addView(linearLayout3, new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout.addView(linearLayout2);
        this.list = new ListView(this);
        this.list.setDivider(null);
        this.list.setFastScrollEnabled(true);
        this.list.setBackground(Ui.box(this, -16054764, 18.0f));
        this.list.setClipToOutline(true);
        this.list.setPadding(0, Ui.dp(this, 8.0f), 0, Ui.dp(this, 8.0f));
        this.adapter = new BaseAdapter() { // from class: com.x4d.archiver.TextViewer.2
            @Override // android.widget.Adapter
            public int getCount() {
                return TextViewer.this.lines.length;
            }

            @Override // android.widget.Adapter
            public Object getItem(int i) {
                return TextViewer.this.lines[i];
            }

            @Override // android.widget.Adapter
            public long getItemId(int i) {
                return i;
            }

            @Override // android.widget.Adapter
            public View getView(int i, View view, ViewGroup viewGroup) {
                LinearLayout linearLayoutRow = view instanceof LinearLayout ? (LinearLayout) view : TextViewer.this.row();
                TextView textView = (TextView) linearLayoutRow.getChildAt(0);
                TextView textView2 = (TextView) linearLayoutRow.getChildAt(1);
                textView.setText(String.valueOf(i + 1));
                textView.setTextSize(2, TextViewer.this.size - 2);
                textView2.setTextSize(2, TextViewer.this.size);
                textView2.setMaxLines(TextViewer.this.wrap ? Integer.MAX_VALUE : 1);
                textView2.setEllipsize(TextViewer.this.wrap ? null : TextUtils.TruncateAt.END);
                textView2.setText(TextViewer.this.lines[i].length() == 0 ? " " : TextViewer.this.lines[i]);
                linearLayoutRow.setBackgroundColor(i == TextViewer.this.found ? -11915912 : 0);
                return linearLayoutRow;
            }
        };
        this.list.setAdapter((ListAdapter) this.adapter);
        this.list.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() { // from class: com.x4d.archiver.TextViewer.3
            @Override // android.widget.AdapterView.OnItemLongClickListener
            public boolean onItemLongClick(AdapterView<?> adapterView, View view, int i, long j) {
                TextViewer.this.copy(TextViewer.this.lines[i]);
                return true;
            }
        });
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        int iDp = Ui.dp(this, 8.0f);
        layoutParams.rightMargin = iDp;
        layoutParams.leftMargin = iDp;
        linearLayout.addView(this.list, layoutParams);
        this.pager = new LinearLayout(this);
        this.pager.setGravity(17);
        this.pager.setVisibility(8);
        this.pager.addView(Ui.icon(this, 1, -3629825, pressed(0)), new LinearLayout.LayoutParams(Ui.dp(this, 48.0f), Ui.dp(this, 48.0f)));
        this.count = Ui.text(this, "", 13.0f, -922625, false);
        this.count.setGravity(17);
        this.pager.addView(this.count, new LinearLayout.LayoutParams(Ui.dp(this, 130.0f), -2));
        this.pager.addView(Ui.icon(this, 2, -3629825, pressed(1)), new LinearLayout.LayoutParams(Ui.dp(this, 48.0f), Ui.dp(this, 48.0f)));
        linearLayout.addView(this.pager);
        LinearLayout linearLayout4 = new LinearLayout(this);
        linearLayout4.setBackgroundColor(-14740173);
        linearLayout4.setPadding(Ui.dp(this, 4.0f), Ui.dp(this, 4.0f), Ui.dp(this, 4.0f), Ui.dp(this, 4.0f));
        int[] iArr = {3, 4, 5, 6, 7, 8};
        String[] strArr = {"Find", "Wrap", "Smaller", "Larger", "Copy", "Open with"};
        for (int i = 0; i < iArr.length; i++) {
            linearLayout4.addView(Ui.tool(this, iArr[i], strArr[i], pressed(i + 2)), new LinearLayout.LayoutParams(0, -2, 1.0f));
        }
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams2.topMargin = Ui.dp(this, 8.0f);
        linearLayout.addView(linearLayout4, layoutParams2);
        setContentView(linearLayout);
        this.page = bundle != null ? bundle.getInt("page") : 0;
        load();
    }

    private View.OnClickListener pressed(final int i) {
        return new View.OnClickListener() { // from class: com.x4d.archiver.TextViewer.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                TextViewer.this.press(i);
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    public LinearLayout row() {
        LinearLayout linearLayout = new LinearLayout(this);
        TextView textViewText = Ui.text(this, "", 11.0f, -10662528, false);
        textViewText.setTypeface(Typeface.MONOSPACE);
        textViewText.setGravity(5);
        linearLayout.addView(textViewText, new LinearLayout.LayoutParams(Ui.dp(this, 46.0f), -2));
        TextView textViewText2 = Ui.text(this, "", this.size, -922625, false);
        textViewText2.setTypeface(Typeface.MONOSPACE);
        textViewText2.setPadding(Ui.dp(this, 10.0f), 0, Ui.dp(this, 10.0f), 0);
        linearLayout.addView(textViewText2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        return linearLayout;
    }

    @Override // android.app.Activity
    protected void onSaveInstanceState(Bundle bundle) {
        super.onSaveInstanceState(bundle);
        bundle.putInt("page", this.page);
    }

    /* JADX WARN: Type inference failed for: r2v0, types: [com.x4d.archiver.TextViewer$5] */
    private void load() {
        this.status.setText("Reading…");
        final int i = this.request + 1;
        this.request = i;
        final int i2 = this.page;
        new Thread() { // from class: com.x4d.archiver.TextViewer.5
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() {
                try {
                    if (TextViewer.this.file == null) {
                        TextViewer.this.file = Opener.fetch(TextViewer.this, TextViewer.this.getIntent());
                    }
                    final Run runZip = Run.zip(TextViewer.this, "view", "--", TextViewer.this.file.getPath(), String.valueOf(i2));
                    TextViewer.this.runOnUiThread(new Runnable() { // from class: com.x4d.archiver.TextViewer.5.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (i == TextViewer.this.request && !TextViewer.this.isDestroyed()) {
                                TextViewer.this.show(runZip);
                            }
                        }
                    });
                } catch (Exception e) {
                    TextViewer.this.runOnUiThread(new Runnable() { // from class: com.x4d.archiver.TextViewer.5.2
                        @Override // java.lang.Runnable
                        public void run() {
                            TextViewer.this.status.setText("Cannot open: " + e.getMessage());
                        }
                    });
                }
            }
        }.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void show(Run run) {
        this.title.setText(this.file.getName());
        int iIndexOf = run.out.indexOf(10);
        String[] strArrSplit = iIndexOf < 0 ? new String[0] : run.out.substring(0, iIndexOf).split("\t");
        if (run.code != 0 || strArrSplit.length < 5 || !"X4DV".equals(strArrSplit[0])) {
            this.status.setText(run.out.trim());
            return;
        }
        this.page = Integer.parseInt(strArrSplit[2]);
        this.pages = Integer.parseInt(strArrSplit[3]);
        this.text = run.out.substring(iIndexOf + 1);
        this.lines = this.text.split("\n");
        this.found = -1;
        this.status.setText(strArrSplit[1] + "  ·  " + Formatter.formatFileSize(this, Long.parseLong(strArrSplit[4])));
        this.count.setText("Page " + (this.page + 1) + " of " + this.pages);
        this.pager.setVisibility(this.pages > 1 ? 0 : 8);
        this.adapter.notifyDataSetChanged();
        this.list.setSelection(0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void press(int i) {
        if (this.file != null) {
            if (i == 0 && this.page > 0) {
                this.page--;
                load();
                return;
            }
            if (i == 1 && this.page < this.pages - 1) {
                this.page++;
                load();
                return;
            }
            if (i == 2) {
                find();
                return;
            }
            if (i == 3) {
                this.wrap = this.wrap ? false : true;
                this.adapter.notifyDataSetChanged();
                toast(this.wrap ? "Line wrap on" : "Line wrap off");
                return;
            }
            if (i == 4 && this.size > 8) {
                this.size--;
                this.adapter.notifyDataSetChanged();
                return;
            }
            if (i == 5 && this.size < 30) {
                this.size++;
                this.adapter.notifyDataSetChanged();
            } else if (i == 6) {
                copy(this.text);
            } else if (i == 7) {
                try {
                    startActivity(Intent.createChooser(new Intent("android.intent.action.VIEW").setDataAndType(Files.uri(this.file), Files.mime(this.file.getName())).addFlags(1), "Open with"));
                } catch (Exception e) {
                    toast("No app can open this file");
                }
            }
        }
    }

    private void find() {
        final EditText editText = new EditText(this);
        editText.setSingleLine(true);
        new AlertDialog.Builder(this).setTitle("Find on this page").setView(editText).setPositiveButton("Next", new DialogInterface.OnClickListener() { // from class: com.x4d.archiver.TextViewer.6
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                String lowerCase = editText.getText().toString().toLowerCase();
                if (lowerCase.length() != 0) {
                    for (int i2 = 1; i2 <= TextViewer.this.lines.length; i2++) {
                        int length = (TextViewer.this.found + i2) % TextViewer.this.lines.length;
                        if (TextViewer.this.lines[length].toLowerCase().contains(lowerCase)) {
                            TextViewer.this.found = length;
                            TextViewer.this.adapter.notifyDataSetChanged();
                            TextViewer.this.list.setSelection(length);
                            return;
                        }
                    }
                    TextViewer.this.toast("Not found");
                }
            }
        }).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void copy(String str) {
        try {
            ((ClipboardManager) getSystemService("clipboard")).setPrimaryClip(ClipData.newPlainText("text", str));
            toast("Copied");
        } catch (Exception e) {
            toast("Too large to copy");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void toast(String str) {
        Toast.makeText(this, str, 0).show();
    }
}
