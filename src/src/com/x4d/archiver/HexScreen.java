package com.x4d.archiver;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Environment;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.format.Formatter;
import android.text.style.BackgroundColorSpan;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.WeakHashMap;

/* JADX INFO: loaded from: classes13.dex */
final class HexScreen {
    private static final WeakHashMap<Activity, HexScreen> OPEN = new WeakHashMap<>();
    private static final int ROW = 8;
    private final Activity a;
    private BaseAdapter adapter;
    private boolean busy;
    private BinCore doc;
    private boolean fold;
    private ListView list;
    private int markLength;
    private byte[] needle;
    private TextView status;
    private long mark = -1;
    private String lastFind = "";

    private interface Job {
        void done(Object obj);

        Object run() throws Exception;
    }

    private HexScreen(Activity activity) {
        this.a = activity;
    }

    static boolean attach(Activity activity) {
        Intent intent = activity.getIntent();
        if (!Bin.TOKEN.equals(intent.getStringExtra("x4dhex"))) {
            if (!Bin.externalBinary(activity, intent)) {
                return false;
            }
            intent.removeExtra("path");
        }
        HexScreen hexScreen = new HexScreen(activity);
        OPEN.put(activity, hexScreen);
        hexScreen.build();
        return true;
    }

    static boolean back(Activity activity) {
        HexScreen hexScreen = OPEN.get(activity);
        if (hexScreen == null || hexScreen.doc == null || !hexScreen.doc.dirty()) {
            return false;
        }
        new AlertDialog.Builder(activity).setTitle("Save " + hexScreen.doc.changes() + " changed bytes?").setPositiveButton("Save", new DialogInterface.OnClickListener() { // from class: com.x4d.archiver.HexScreen.2
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                HexScreen.this.save(true);
            }
        }).setNegativeButton("Discard", new DialogInterface.OnClickListener() { // from class: com.x4d.archiver.HexScreen.1
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                HexScreen.this.a.finish();
            }
        }).setNeutralButton("Cancel", (DialogInterface.OnClickListener) null).show();
        return true;
    }

    private void build() {
        this.a.getWindow().setStatusBarColor(-15594721);
        this.a.getWindow().setNavigationBarColor(-14740173);
        LinearLayout linearLayout = new LinearLayout(this.a);
        linearLayout.setOrientation(1);
        linearLayout.setBackgroundColor(-15594721);
        linearLayout.setFitsSystemWindows(true);
        LinearLayout linearLayout2 = new LinearLayout(this.a);
        linearLayout2.setGravity(16);
        linearLayout2.setPadding(Ui.dp(this.a, 6.0f), Ui.dp(this.a, 8.0f), Ui.dp(this.a, 16.0f), Ui.dp(this.a, 8.0f));
        linearLayout2.addView(Ui.icon(this.a, 0, -922625, new View.OnClickListener() { // from class: com.x4d.archiver.HexScreen.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (HexScreen.back(HexScreen.this.a)) {
                    return;
                }
                HexScreen.this.a.finish();
            }
        }), new LinearLayout.LayoutParams(Ui.dp(this.a, 48.0f), Ui.dp(this.a, 48.0f)));
        LinearLayout linearLayout3 = new LinearLayout(this.a);
        linearLayout3.setOrientation(1);
        TextView textViewText = Ui.text(this.a, "", 17.0f, -922625, true);
        textViewText.setSingleLine(true);
        textViewText.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        this.status = Ui.text(this.a, "Reading…", 12.0f, -6516808, false);
        linearLayout3.addView(textViewText);
        linearLayout3.addView(this.status);
        linearLayout2.addView(linearLayout3, new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout2.addView(button("Open with", new Runnable() { // from class: com.x4d.archiver.HexScreen.4
            @Override // java.lang.Runnable
            public void run() {
                HexScreen.this.openWith();
            }
        }));
        linearLayout.addView(linearLayout2);
        this.list = new ListView(this.a);
        this.list.setDivider(null);
        this.list.setFastScrollEnabled(true);
        this.list.setBackground(Ui.box(this.a, -16054764, 18.0f));
        this.list.setClipToOutline(true);
        this.list.setPadding(0, Ui.dp(this.a, 8.0f), 0, Ui.dp(this.a, 8.0f));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        int iDp = Ui.dp(this.a, 6.0f);
        layoutParams.rightMargin = iDp;
        layoutParams.leftMargin = iDp;
        linearLayout.addView(this.list, layoutParams);
        LinearLayout linearLayout4 = new LinearLayout(this.a);
        linearLayout4.setBackgroundColor(-14740173);
        String[] strArr = {"Go to", "Find", "Text", "Code", "Parts", "Undo", "Save"};
        Runnable[] runnableArr = {new Runnable() { // from class: com.x4d.archiver.HexScreen.5
            @Override // java.lang.Runnable
            public void run() {
                HexScreen.this.goTo();
            }
        }, new Runnable() { // from class: com.x4d.archiver.HexScreen.6
            @Override // java.lang.Runnable
            public void run() {
                HexScreen.this.find();
            }
        }, new Runnable() { // from class: com.x4d.archiver.HexScreen.7
            @Override // java.lang.Runnable
            public void run() {
                HexScreen.this.askStrings();
            }
        }, new Runnable() { // from class: com.x4d.archiver.HexScreen.8
            @Override // java.lang.Runnable
            public void run() {
                Code.start(HexScreen.this, HexScreen.this.a, HexScreen.this.doc, HexScreen.this.mark);
            }
        }, new Runnable() { // from class: com.x4d.archiver.HexScreen.9
            @Override // java.lang.Runnable
            public void run() {
                HexScreen.this.parts();
            }
        }, new Runnable() { // from class: com.x4d.archiver.HexScreen.10
            @Override // java.lang.Runnable
            public void run() {
                HexScreen.this.undo();
            }
        }, new Runnable() { // from class: com.x4d.archiver.HexScreen.11
            @Override // java.lang.Runnable
            public void run() {
                HexScreen.this.save(false);
            }
        }};
        for (int i = 0; i < strArr.length; i++) {
            linearLayout4.addView(button(strArr[i], runnableArr[i]), new LinearLayout.LayoutParams(0, Ui.dp(this.a, 52.0f), 1.0f));
        }
        linearLayout.addView(linearLayout4, new LinearLayout.LayoutParams(-1, -2));
        this.a.setContentView(linearLayout);
        load(textViewText);
    }

    /* JADX WARN: Type inference failed for: r0v1, types: [com.x4d.archiver.HexScreen$12] */
    private void load(final TextView textView) {
        this.busy = true;
        new Thread() { // from class: com.x4d.archiver.HexScreen.12
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() {
                final String message;
                final BinCore binCore;
                try {
                    binCore = new BinCore(Opener.fetch(HexScreen.this.a, HexScreen.this.a.getIntent()));
                    message = null;
                } catch (Exception e) {
                    message = e.getMessage();
                    binCore = null;
                }
                HexScreen.this.a.runOnUiThread(new Runnable() { // from class: com.x4d.archiver.HexScreen.12.1
                    @Override // java.lang.Runnable
                    public void run() {
                        HexScreen.this.busy = false;
                        if (binCore == null) {
                            HexScreen.this.status.setText("Cannot open: " + message);
                            return;
                        }
                        HexScreen.this.doc = binCore;
                        textView.setText(binCore.file().getName());
                        HexScreen.this.ready();
                    }
                });
            }
        }.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void ready() {
        this.adapter = new BaseAdapter() { // from class: com.x4d.archiver.HexScreen.13
            @Override // android.widget.Adapter
            public int getCount() {
                return (int) Math.min(2147483647L, ((HexScreen.this.doc.length() + 8) - 1) / 8);
            }

            @Override // android.widget.Adapter
            public Object getItem(int i) {
                return Integer.valueOf(i);
            }

            @Override // android.widget.Adapter
            public long getItemId(int i) {
                return i;
            }

            @Override // android.widget.Adapter
            public View getView(int i, View view, ViewGroup viewGroup) {
                TextView textViewText = view instanceof TextView ? (TextView) view : null;
                if (textViewText == null) {
                    textViewText = Ui.text(HexScreen.this.a, "", 12.0f, -922625, false);
                    textViewText.setTypeface(Typeface.MONOSPACE);
                    textViewText.setSingleLine(true);
                    textViewText.setPadding(Ui.dp(HexScreen.this.a, 8.0f), Ui.dp(HexScreen.this.a, 3.0f), Ui.dp(HexScreen.this.a, 4.0f), Ui.dp(HexScreen.this.a, 3.0f));
                }
                textViewText.setText(HexScreen.this.line(((long) i) * 8));
                return textViewText;
            }
        };
        this.list.setAdapter((ListAdapter) this.adapter);
        this.list.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.x4d.archiver.HexScreen.14
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long j) {
                HexScreen.this.editRow(((long) i) * 8);
            }
        });
        info();
    }

    private TextView button(String str, final Runnable runnable) {
        TextView textViewText = Ui.text(this.a, str, 13.0f, -3629825, true);
        textViewText.setGravity(17);
        textViewText.setPadding(Ui.dp(this.a, 3.0f), Ui.dp(this.a, 10.0f), Ui.dp(this.a, 3.0f), Ui.dp(this.a, 10.0f));
        textViewText.setSingleLine(true);
        textViewText.setBackground(Ui.press(this.a, 0, 14.0f));
        textViewText.setOnClickListener(new View.OnClickListener() { // from class: com.x4d.archiver.HexScreen.15
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (HexScreen.this.doc == null || HexScreen.this.busy) {
                    return;
                }
                runnable.run();
            }
        });
        return textViewText;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void info() {
        String str = Formatter.formatFileSize(this.a, this.doc.length()) + "  ·  tap a row to edit";
        if (this.doc.dirty()) {
            str = Formatter.formatFileSize(this.a, this.doc.length()) + "  ·  " + this.doc.changes() + " unsaved bytes";
        } else if (isEntry()) {
            str = str + "  ·  inside " + Bin.archive.getName();
        }
        this.status.setText(str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isEntry() {
        return Bin.archive != null && this.doc.file().getAbsolutePath().equals(Bin.source);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public CharSequence line(long j) {
        try {
            byte[] bArr = this.doc.read(j, 8);
            StringBuilder sb = new StringBuilder(String.format(Locale.ROOT, "%08X  ", Long.valueOf(j)));
            int i = 0;
            while (true) {
                int i2 = i;
                if (i2 >= 8) {
                    break;
                }
                sb.append(i2 < bArr.length ? String.format(Locale.ROOT, "%02X ", Integer.valueOf(bArr[i2] & 255)) : "   ");
                i = i2 + 1;
            }
            sb.append(' ');
            for (int i3 = 0; i3 < bArr.length; i3++) {
                sb.append((bArr[i3] < 32 || bArr[i3] >= 127) ? '.' : (char) bArr[i3]);
            }
            SpannableString spannableString = new SpannableString(sb.toString());
            spannableString.setSpan(new ForegroundColorSpan(-10662528), 0, 8, 33);
            for (int i4 = 0; i4 < bArr.length; i4++) {
                int i5 = (i4 * 3) + 10;
                int i6 = i4 + 35;
                if (this.doc.edited(((long) i4) + j)) {
                    spannableString.setSpan(new ForegroundColorSpan(-15770), i5, i5 + 2, 33);
                    spannableString.setSpan(new ForegroundColorSpan(-15770), i6, i6 + 1, 33);
                }
                if (((long) i4) + j >= this.mark && ((long) i4) + j < this.mark + ((long) this.markLength)) {
                    spannableString.setSpan(new BackgroundColorSpan(-11915912), i5, i5 + 2, 33);
                    spannableString.setSpan(new BackgroundColorSpan(-11915912), i6, i6 + 1, 33);
                }
            }
            return spannableString;
        } catch (Exception e) {
            return "Read error";
        }
    }

    void jump(long j, int i) {
        this.mark = j;
        this.markLength = i;
        this.adapter.notifyDataSetChanged();
        this.list.setSelection((int) (j / 8));
    }

    private EditText field(String str, String str2) {
        EditText editText = new EditText(this.a);
        editText.setText(str);
        editText.setHint(str2);
        editText.setTypeface(Typeface.MONOSPACE);
        editText.setInputType(524289);
        return editText;
    }

    private static String ascii(byte[] bArr) {
        StringBuilder sb = new StringBuilder();
        int length = bArr.length;
        for (int i = 0; i < length; i++) {
            byte b = bArr[i];
            sb.append((b < 32 || b >= 127) ? '.' : (char) b);
        }
        return sb.toString();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void editRow(final long j) {
        if (!this.busy) {
            try {
                final byte[] bArr = this.doc.read(j, 8);
                StringBuilder sb = new StringBuilder();
                for (byte b : bArr) {
                    sb.append(String.format(Locale.ROOT, "%02X ", Integer.valueOf(b & 255)));
                }
                final String strTrim = sb.toString().trim();
                final String strAscii = ascii(bArr);
                final EditText editTextField = field(strTrim, "hex bytes");
                final EditText editTextField2 = field(strAscii, "text");
                LinearLayout linearLayout = new LinearLayout(this.a);
                linearLayout.setOrientation(1);
                linearLayout.setPadding(Ui.dp(this.a, 20.0f), 0, Ui.dp(this.a, 20.0f), 0);
                linearLayout.addView(editTextField);
                linearLayout.addView(editTextField2);
                new AlertDialog.Builder(this.a).setTitle(String.format(Locale.ROOT, "Edit %d bytes at 0x%X", Integer.valueOf(bArr.length), Long.valueOf(j))).setView(linearLayout).setPositiveButton("Apply", new DialogInterface.OnClickListener() { // from class: com.x4d.archiver.HexScreen.16
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialogInterface, int i) {
                        byte[] hex = BinCore.parseHex(editTextField.getText().toString());
                        String string = editTextField2.getText().toString();
                        if (editTextField.getText().toString().trim().equals(strTrim) && !string.equals(strAscii)) {
                            if (string.length() != bArr.length) {
                                HexScreen.this.toast("Keep exactly " + bArr.length + " characters");
                                return;
                            }
                            hex = (byte[]) bArr.clone();
                            for (int i2 = 0; i2 < bArr.length; i2++) {
                                if (string.charAt(i2) != strAscii.charAt(i2)) {
                                    if (string.charAt(i2) > 255) {
                                        HexScreen.this.toast("Use plain characters only");
                                        return;
                                    }
                                    hex[i2] = (byte) string.charAt(i2);
                                }
                            }
                        }
                        if (hex == null || hex.length != bArr.length) {
                            HexScreen.this.toast("Enter exactly " + bArr.length + " bytes. The file size cannot change.");
                        } else {
                            HexScreen.this.apply(j, hex);
                        }
                    }
                }).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).show();
            } catch (Exception e) {
                toast(e.getMessage());
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void apply(long j, byte[] bArr) {
        try {
            this.doc.write(j, bArr);
            this.adapter.notifyDataSetChanged();
            info();
        } catch (Exception e) {
            toast(e.getMessage());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void undo() {
        long jUndo = this.doc.undo();
        if (jUndo < 0) {
            toast("Nothing to undo");
        } else {
            jump(jUndo, 1);
            info();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void goTo() {
        final EditText editTextField = field("", "Offset, for example 0x1F40 or 8000");
        new AlertDialog.Builder(this.a).setTitle("Go to offset").setView(editTextField).setPositiveButton("Go", new DialogInterface.OnClickListener() { // from class: com.x4d.archiver.HexScreen.17
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                try {
                    long jLongValue = Long.decode(editTextField.getText().toString().trim()).longValue();
                    if (jLongValue < 0 || jLongValue >= HexScreen.this.doc.length()) {
                        HexScreen.this.toast("Outside the file");
                    } else {
                        HexScreen.this.jump(jLongValue, 1);
                    }
                } catch (NumberFormatException e) {
                    HexScreen.this.toast("Not a number");
                }
            }
        }).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void find() {
        final EditText editTextField = field(this.lastFind, "Text, or hex like 7F 45 4C 46");
        new AlertDialog.Builder(this.a).setTitle("Find").setView(editTextField).setPositiveButton("Text", new DialogInterface.OnClickListener() { // from class: com.x4d.archiver.HexScreen.19
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                HexScreen.this.lastFind = editTextField.getText().toString();
                try {
                    HexScreen.this.search(HexScreen.this.lastFind.getBytes("UTF-8"), true);
                } catch (Exception e) {
                    HexScreen.this.toast(e.getMessage());
                }
            }
        }).setNeutralButton("Hex", new DialogInterface.OnClickListener() { // from class: com.x4d.archiver.HexScreen.18
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                HexScreen.this.lastFind = editTextField.getText().toString();
                byte[] hex = BinCore.parseHex(HexScreen.this.lastFind);
                if (hex == null) {
                    HexScreen.this.toast("Not valid hex");
                } else {
                    HexScreen.this.search(hex, false);
                }
            }
        }).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void search(final byte[] bArr, final boolean z) {
        final long j = 0;
        boolean z2 = this.needle != null && Arrays.equals(this.needle, bArr) && this.fold == z;
        this.needle = bArr;
        this.fold = z;
        if (this.mark >= 0) {
            j = z2 ? this.mark + 1 : this.mark;
        }
        work("Searching…", new Job() { // from class: com.x4d.archiver.HexScreen.20
            @Override // com.x4d.archiver.HexScreen.Job
            public Object run() throws Exception {
                return Long.valueOf(HexScreen.this.doc.find(bArr, j, z));
            }

            @Override // com.x4d.archiver.HexScreen.Job
            public void done(Object obj) {
                long jLongValue = ((Long) obj).longValue();
                if (jLongValue < 0) {
                    HexScreen.this.toast("Not found");
                } else {
                    HexScreen.this.jump(jLongValue, bArr.length);
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void askStrings() {
        final EditText editTextField = field("", "Filter (leave empty for all)");
        new AlertDialog.Builder(this.a).setTitle("Text strings").setView(editTextField).setPositiveButton("List", new DialogInterface.OnClickListener() { // from class: com.x4d.archiver.HexScreen.21
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                HexScreen.this.strings(editTextField.getText().toString());
            }
        }).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void strings(final String str) {
        work("Collecting strings…", new Job() { // from class: com.x4d.archiver.HexScreen.22
            @Override // com.x4d.archiver.HexScreen.Job
            public Object run() throws Exception {
                return HexScreen.this.doc.strings(str, 3000);
            }

            @Override // com.x4d.archiver.HexScreen.Job
            public void done(Object obj) {
                final List<BinCore.Text> list = (List) obj;
                if (list.isEmpty()) {
                    HexScreen.this.toast("No strings found");
                    return;
                }
                ArrayList arrayList = new ArrayList();
                for (BinCore.Text text : list) {
                    arrayList.add(String.format(Locale.ROOT, "%08X  %s", Long.valueOf(text.off), text.value));
                }
                new AlertDialog.Builder(HexScreen.this.a).setTitle(list.size() >= 3000 ? "First 3000 strings" : list.size() + " strings").setAdapter(new ArrayAdapter(HexScreen.this.a, android.R.layout.simple_list_item_1, arrayList), new DialogInterface.OnClickListener() { // from class: com.x4d.archiver.HexScreen.22.1
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialogInterface, int i) {
                        HexScreen.this.editString((BinCore.Text) list.get(i));
                    }
                }).setNegativeButton("Close", (DialogInterface.OnClickListener) null).show();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void editString(final BinCore.Text text) {
        jump(text.off, text.value.length());
        final EditText editTextField = field(text.value, "");
        new AlertDialog.Builder(this.a).setTitle("Edit string (max " + text.value.length() + " characters)").setView(editTextField).setPositiveButton("Apply", new DialogInterface.OnClickListener() { // from class: com.x4d.archiver.HexScreen.23
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                String string = editTextField.getText().toString();
                if (!string.equals(text.value)) {
                    if (string.length() > text.value.length() || !string.matches("[\\x20-\\x7e]*")) {
                        HexScreen.this.toast("Use up to " + text.value.length() + " plain characters");
                        return;
                    }
                    byte[] bArr = new byte[text.value.length()];
                    for (int i2 = 0; i2 < string.length(); i2++) {
                        bArr[i2] = (byte) string.charAt(i2);
                    }
                    HexScreen.this.apply(text.off, bArr);
                }
            }
        }).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).show();
    }

    private File download() {
        return new File(Environment.getExternalStorageDirectory(), "Download");
    }

    private File partsDir() {
        File file = this.doc.file();
        return new File(file.getAbsolutePath().startsWith(this.a.getCacheDir().getAbsolutePath()) || file.getAbsolutePath().contains("/cache/view/") ? download() : file.getParentFile(), file.getName() + "_parts");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void parts() {
        final File filePartsDir = partsDir();
        new AlertDialog.Builder(this.a).setTitle(filePartsDir.getName()).setItems(new File(filePartsDir, "parts.x4d").isFile() ? new String[]{"Extract again (replaces edited parts)", "Put edited parts back"} : new String[]{"Extract parts to a folder"}, new DialogInterface.OnClickListener() { // from class: com.x4d.archiver.HexScreen.24
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                if (i == 0) {
                    HexScreen.this.extract(filePartsDir);
                } else {
                    HexScreen.this.putBack(filePartsDir);
                }
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void extract(final File file) {
        work("Extracting…", new Job() { // from class: com.x4d.archiver.HexScreen.25
            @Override // com.x4d.archiver.HexScreen.Job
            public Object run() throws Exception {
                List<BinCore.Part> listParts = HexScreen.this.doc.parts();
                if (!listParts.isEmpty()) {
                    HexScreen.this.doc.export(listParts, file);
                }
                return Integer.valueOf(listParts.size());
            }

            @Override // com.x4d.archiver.HexScreen.Job
            public void done(Object obj) {
                String str;
                int iIntValue = ((Integer) obj).intValue();
                HexScreen hexScreen = HexScreen.this;
                String str2 = iIntValue == 0 ? "No parts found" : iIntValue + " parts extracted";
                if (iIntValue == 0) {
                    str = "This file has no sections or embedded files that can be separated. You can still edit it here.";
                } else {
                    str = "Saved to " + file.getPath() + "\n\nEdit a part without changing its size, then open this file again and choose Parts, Put edited parts back.";
                }
                hexScreen.message(str2, str);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void putBack(final File file) {
        work("Applying…", new Job() { // from class: com.x4d.archiver.HexScreen.26
            @Override // com.x4d.archiver.HexScreen.Job
            public Object run() throws Exception {
                return HexScreen.this.doc.putBack(file);
            }

            @Override // com.x4d.archiver.HexScreen.Job
            public void done(Object obj) {
                HexScreen.this.adapter.notifyDataSetChanged();
                HexScreen.this.message("Put back", (String) obj);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void save(final boolean z) {
        if (!this.doc.dirty()) {
            toast("No changes to save");
        } else {
            work("Saving…", new Job() { // from class: com.x4d.archiver.HexScreen.27
                @Override // com.x4d.archiver.HexScreen.Job
                public Object run() throws Exception {
                    File file = HexScreen.this.doc.file();
                    String absolutePath = file.getAbsolutePath();
                    if (absolutePath.startsWith(HexScreen.this.a.getCacheDir().getAbsolutePath()) || absolutePath.contains("/cache/view/")) {
                        HexScreen.this.doc.save();
                        if (!HexScreen.this.isEntry() || !ArcOps.editable(Bin.archive.getName())) {
                            return "Saved a copy to " + HexScreen.this.copyOut(file).getPath();
                        }
                        try {
                            Bin.writeBack(HexScreen.this.a, file);
                            return "Saved into " + Bin.archive.getName() + ". The original archive is kept as " + Bin.archive.getName() + ".bak";
                        } catch (Exception e) {
                            return "Could not update the archive. Your edit was saved to " + HexScreen.this.copyOut(file).getPath() + "\n\n" + e.getMessage();
                        }
                    }
                    File file2 = new File(absolutePath + ".bak");
                    if (!file2.exists()) {
                        Bin.copy(file, file2);
                    }
                    HexScreen.this.doc.save();
                    return "Saved. The original is kept as " + file2.getName();
                }

                @Override // com.x4d.archiver.HexScreen.Job
                public void done(Object obj) {
                    HexScreen.this.adapter.notifyDataSetChanged();
                    String str = (String) obj;
                    if (!z || str.startsWith("Could not")) {
                        HexScreen.this.message("Save", str);
                    } else {
                        HexScreen.this.toast(str);
                        HexScreen.this.a.finish();
                    }
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public File copyOut(File file) throws IOException {
        String name = file.getName();
        File file2 = new File(download(), name);
        int i = 1;
        while (file2.exists()) {
            file2 = new File(download(), i + "_" + name);
            i++;
        }
        Bin.copy(file, file2);
        return file2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openWith() {
        try {
            this.a.startActivity(Intent.createChooser(new Intent("android.intent.action.VIEW").setDataAndType(Files.uri(this.doc.file()), Files.mime(this.doc.file().getName())).addFlags(1), "Open with"));
        } catch (Exception e) {
            toast("No app can open this file");
        }
    }

    /* JADX WARN: Type inference failed for: r0v3, types: [com.x4d.archiver.HexScreen$28] */
    private void work(String str, final Job job) {
        this.busy = true;
        this.status.setText(str);
        this.list.setEnabled(false);
        new Thread() { // from class: com.x4d.archiver.HexScreen.28
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() {
                final String string;
                final Object objRun;
                try {
                    objRun = job.run();
                    string = null;
                } catch (Throwable th) {
                    string = th.getMessage() == null ? th.toString() : th.getMessage();
                    objRun = null;
                }
                HexScreen.this.a.runOnUiThread(new Runnable() { // from class: com.x4d.archiver.HexScreen.28.1
                    @Override // java.lang.Runnable
                    public void run() {
                        HexScreen.this.busy = false;
                        if (!HexScreen.this.a.isDestroyed()) {
                            HexScreen.this.list.setEnabled(true);
                            HexScreen.this.info();
                            if (string != null) {
                                HexScreen.this.message("Failed", string);
                            } else {
                                job.done(objRun);
                            }
                        }
                    }
                });
            }
        }.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void message(String str, String str2) {
        new AlertDialog.Builder(this.a).setTitle(str).setMessage(str2).setPositiveButton("OK", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void toast(String str) {
        Toast.makeText(this.a, str, 1).show();
    }
}
