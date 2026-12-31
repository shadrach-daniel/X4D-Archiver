package com.x4d.archiver;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.DialogInterface;
import android.graphics.Typeface;
import android.os.Environment;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/* JADX INFO: loaded from: classes13.dex */
final class Code {
    private static final String[] SPEC = {"AARCH64.ldefs", "AARCH64.pspec", "AARCH64.cspec", "AARCH64.sla", "ARM.ldefs", "ARMt.pspec", "ARM.cspec", "ARM8_le.sla"};
    private final Activity a;
    private AlertDialog dialog;
    private final BinCore doc;
    private boolean elf;
    private File input;
    private final HexScreen screen;

    private interface Done {
        void got(String str);
    }

    private Code(HexScreen hexScreen, Activity activity, BinCore binCore) {
        this.screen = hexScreen;
        this.a = activity;
        this.doc = binCore;
    }

    static void start(HexScreen hexScreen, Activity activity, BinCore binCore, long j) {
        new Code(hexScreen, activity, binCore).open(j);
    }

    private void open(long j) {
        if (this.doc.length() > 67108864) {
            toast("Code view works on files up to 64 MB");
            return;
        }
        try {
            byte[] bArr = this.doc.read(0L, 4);
            this.elf = bArr.length == 4 && bArr[0] == 127 && bArr[1] == 69 && bArr[2] == 76 && bArr[3] == 70;
            if (!this.elf) {
                askRaw(j);
            } else {
                run("list", null, null, new Done() { // from class: com.x4d.archiver.Code.1
                    @Override // com.x4d.archiver.Code.Done
                    public void got(String str) {
                        Code.this.functions(str);
                    }
                });
            }
        } catch (IOException e) {
            toast(e.getMessage());
        }
    }

    private void askRaw(long j) {
        EditText editText = new EditText(this.a);
        editText.setSingleLine(true);
        editText.setText(String.format(Locale.ROOT, "0x%X", Long.valueOf(Math.max(0L, j) & (-2))));
        String[] strArr = {"aarch64", "arm", "thumb"};
        new AlertDialog.Builder(this.a).setTitle("Code starts at offset").setView(editText).setPositiveButton("ARM64", pick(editText, strArr[0])).setNeutralButton("ARM", pick(editText, strArr[1])).setNegativeButton("Thumb", pick(editText, strArr[2])).show();
    }

    private DialogInterface.OnClickListener pick(final EditText editText, final String str) {
        return new DialogInterface.OnClickListener() { // from class: com.x4d.archiver.Code.2
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                try {
                    Code.this.actions("Offset " + ((Object) editText.getText()), Long.toHexString(Long.decode(editText.getText().toString().trim()).longValue()), str);
                } catch (NumberFormatException e) {
                    Code.this.toast("Not a number");
                }
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void functions(String str) {
        final ArrayList arrayList = new ArrayList();
        for (String str2 : str.split("\n")) {
            String[] strArrSplit = str2.split("\t", 4);
            if (strArrSplit.length == 4) {
                arrayList.add(strArrSplit);
            }
        }
        if (arrayList.isEmpty()) {
            toast("No functions found in this file");
            return;
        }
        final ArrayList arrayList2 = new ArrayList();
        final ArrayList arrayList3 = new ArrayList();
        final ArrayAdapter arrayAdapter = new ArrayAdapter(this.a, android.R.layout.simple_list_item_1, arrayList2);
        final EditText editText = new EditText(this.a);
        editText.setSingleLine(true);
        editText.setHint("Filter " + arrayList.size() + " functions");
        ListView listView = new ListView(this.a);
        listView.setAdapter((ListAdapter) arrayAdapter);
        final Runnable runnable = new Runnable() { // from class: com.x4d.archiver.Code.3
            @Override // java.lang.Runnable
            public void run() {
                String lowerCase = editText.getText().toString().toLowerCase(Locale.ROOT);
                arrayList2.clear();
                arrayList3.clear();
                for (String[] strArr : arrayList) {
                    if (arrayList3.size() >= 2000) {
                        break;
                    }
                    if (strArr[3].toLowerCase(Locale.ROOT).contains(lowerCase) || strArr[0].contains(lowerCase)) {
                        arrayList3.add(strArr);
                        arrayList2.add(strArr[3] + "\n0x" + strArr[0]);
                    }
                }
                arrayAdapter.notifyDataSetChanged();
            }
        };
        editText.addTextChangedListener(new TextWatcher() { // from class: com.x4d.archiver.Code.4
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
                runnable.run();
            }
        });
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.x4d.archiver.Code.5
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long j) {
                String[] strArr = (String[]) arrayList3.get(i);
                Code.this.actions(strArr[3], strArr[0], "");
            }
        });
        LinearLayout linearLayout = new LinearLayout(this.a);
        linearLayout.setOrientation(1);
        linearLayout.addView(editText);
        linearLayout.addView(listView);
        runnable.run();
        this.dialog = new AlertDialog.Builder(this.a).setTitle("Functions").setView(linearLayout).setNegativeButton("Close", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void actions(final String str, final String str2, final String str3) {
        new AlertDialog.Builder(this.a).setTitle(str).setItems(new String[]{"Decompile to C", "Assembly", "Edit the bytes"}, new DialogInterface.OnClickListener() { // from class: com.x4d.archiver.Code.6
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                if (i == 2) {
                    long jFileOffset = Code.this.fileOffset(Long.parseLong(str2, 16));
                    if (jFileOffset < 0) {
                        Code.this.toast("This address has no bytes in the file");
                        return;
                    }
                    if (Code.this.dialog != null) {
                        Code.this.dialog.dismiss();
                    }
                    Code.this.screen.jump(jFileOffset, 4);
                    return;
                }
                Code.this.run(i == 0 ? "c" : "asm", str2, str3, new Done() { // from class: com.x4d.archiver.Code.6.1
                    @Override // com.x4d.archiver.Code.Done
                    public void got(String str4) {
                        Code.this.show(str, str4);
                    }
                });
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public long fileOffset(long j) {
        if (!this.elf) {
            if (j >= this.doc.length()) {
                return -1L;
            }
            return j;
        }
        try {
            RandomAccessFile randomAccessFile = new RandomAccessFile(this.input, "r");
            try {
                byte[] bArr = new byte[64];
                randomAccessFile.readFully(bArr);
                boolean z = bArr[4] == 2;
                long jLe = le(bArr, z ? 32 : 28, z ? 8 : 4);
                int iLe = (int) le(bArr, z ? 54 : 42, 2);
                int iLe2 = (int) le(bArr, z ? 56 : 44, 2);
                byte[] bArr2 = new byte[Math.max(iLe, 56)];
                for (int i = 0; i < iLe2; i++) {
                    randomAccessFile.seek((((long) i) * ((long) iLe)) + jLe);
                    randomAccessFile.readFully(bArr2, 0, iLe);
                    if (le(bArr2, 0, 4) == 1) {
                        long jLe2 = le(bArr2, z ? 8 : 4, z ? 8 : 4);
                        long jLe3 = le(bArr2, z ? 16 : 8, z ? 8 : 4);
                        long jLe4 = le(bArr2, z ? 32 : 16, z ? 8 : 4);
                        if (j >= jLe3 && j < jLe4 + jLe3) {
                            return (jLe2 + j) - jLe3;
                        }
                    }
                }
                return -1L;
            } finally {
                randomAccessFile.close();
            }
        } catch (IOException e) {
            return -1L;
        }
    }

    private static long le(byte[] bArr, int i, int i2) {
        long j = 0;
        for (int i3 = i2 - 1; i3 >= 0; i3--) {
            j = (j << 8) | ((long) (bArr[i + i3] & 255));
        }
        return j;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public File specDir() throws Exception {
        File file = new File(this.a.getFilesDir(), "spec-" + this.a.getPackageManager().getPackageInfo(this.a.getPackageName(), 0).lastUpdateTime);
        file.mkdirs();
        for (String str : SPEC) {
            File file2 = new File(file, str);
            if (file2.length() <= 0) {
                File file3 = new File(file, str + ".part");
                InputStream inputStreamOpen = this.a.getAssets().open("spec/" + str);
                try {
                    FileOutputStream fileOutputStream = new FileOutputStream(file3);
                    try {
                        byte[] bArr = new byte[65536];
                        while (true) {
                            int i = inputStreamOpen.read(bArr);
                            if (i <= 0) {
                                break;
                            }
                            fileOutputStream.write(bArr, 0, i);
                            inputStreamOpen.close();
                            throw th;
                        }
                        fileOutputStream.close();
                        inputStreamOpen.close();
                        file3.renameTo(file2);
                    } catch (Throwable th) {
                        fileOutputStream.close();
                        throw th;
                    }
                } catch (Throwable th2) {
                    inputStreamOpen.close();
                    throw th2;
                }
            }
        }
        return file;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public File current() throws IOException {
        if (!this.doc.dirty()) {
            return this.doc.file();
        }
        File file = new File(this.a.getCacheDir(), "code-input.bin");
        FileOutputStream fileOutputStream = new FileOutputStream(file);
        for (long j = 0; j < this.doc.length(); j += 65536) {
            try {
                fileOutputStream.write(this.doc.read(j, 65536));
            } catch (Throwable th) {
                fileOutputStream.close();
                throw th;
            }
        }
        fileOutputStream.close();
        return file;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String slurp(File file) throws IOException {
        int i;
        int i2 = 0;
        FileInputStream fileInputStream = new FileInputStream(file);
        try {
            byte[] bArr = new byte[(int) Math.min(file.length(), 1500000L)];
            while (i2 < bArr.length && (i = fileInputStream.read(bArr, i2, bArr.length - i2)) >= 0) {
                i2 += i;
            }
            return new String(bArr, 0, i2, "UTF-8");
        } finally {
            fileInputStream.close();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Type inference failed for: r0v3, types: [com.x4d.archiver.Code$7] */
    public void run(final String str, final String str2, final String str3, final Done done) {
        final AlertDialog alertDialogShow = new AlertDialog.Builder(this.a).setMessage("Working…").setCancelable(false).show();
        new Thread() { // from class: com.x4d.archiver.Code.7
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() {
                final String strValueOf;
                final String strSlurp;
                File file = new File(Code.this.a.getCacheDir(), "code-out.txt");
                File file2 = new File(Code.this.a.getCacheDir(), "code-err.txt");
                try {
                    Code.this.input = Code.this.current();
                    ArrayList arrayList = new ArrayList();
                    arrayList.add(Code.this.a.getApplicationInfo().nativeLibraryDir + "/libx4ddec.so");
                    arrayList.add(Code.this.specDir().getPath());
                    arrayList.add(Code.this.input.getPath());
                    arrayList.add(str);
                    if (str2 != null) {
                        arrayList.add(str2);
                    }
                    if (str3 != null && str3.length() > 0) {
                        arrayList.add(str3);
                    }
                    Process processStart = new ProcessBuilder(arrayList).redirectOutput(file).redirectError(file2).start();
                    processStart.getOutputStream().close();
                    if (!processStart.waitFor(90L, TimeUnit.SECONDS)) {
                        processStart.destroy();
                        strValueOf = "This function took longer than 90 seconds.";
                        strSlurp = null;
                    } else if (processStart.exitValue() != 0) {
                        strValueOf = Code.slurp(file2).trim() + " (code " + processStart.exitValue() + ")";
                        strSlurp = null;
                    } else {
                        strSlurp = Code.slurp(file);
                        strValueOf = null;
                    }
                } catch (Throwable th) {
                    strValueOf = String.valueOf(th.getMessage());
                    strSlurp = null;
                }
                Code.this.a.runOnUiThread(new Runnable() { // from class: com.x4d.archiver.Code.7.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (!Code.this.a.isDestroyed()) {
                            alertDialogShow.dismiss();
                            if (strValueOf != null) {
                                new AlertDialog.Builder(Code.this.a).setTitle("Code view failed").setMessage(strValueOf).setPositiveButton("OK", (DialogInterface.OnClickListener) null).show();
                            } else {
                                done.got(strSlurp);
                            }
                        }
                    }
                });
            }
        }.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void show(final String str, final String str2) {
        TextView textViewText = Ui.text(this.a, str2, 12.0f, -922625, false);
        textViewText.setTypeface(Typeface.MONOSPACE);
        textViewText.setTextIsSelectable(true);
        int iDp = Ui.dp(this.a, 12.0f);
        textViewText.setPadding(iDp, iDp, iDp, iDp);
        HorizontalScrollView horizontalScrollView = new HorizontalScrollView(this.a);
        horizontalScrollView.addView(textViewText);
        ScrollView scrollView = new ScrollView(this.a);
        scrollView.addView(horizontalScrollView);
        LinearLayout linearLayout = new LinearLayout(this.a);
        linearLayout.setOrientation(1);
        linearLayout.setBackgroundColor(-15594721);
        linearLayout.setFitsSystemWindows(true);
        TextView textViewText2 = Ui.text(this.a, str, 15.0f, -3629825, true);
        textViewText2.setPadding(iDp, iDp, iDp, iDp);
        linearLayout.addView(textViewText2);
        linearLayout.addView(scrollView, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        LinearLayout linearLayout2 = new LinearLayout(this.a);
        linearLayout2.setBackgroundColor(-14740173);
        final Dialog dialog = new Dialog(this.a, android.R.style.Theme.DeviceDefault.NoActionBar);
        String[] strArr = {"Close", "Copy", "Save"};
        for (final int i = 0; i < strArr.length; i++) {
            TextView textViewText3 = Ui.text(this.a, strArr[i], 14.0f, -3629825, true);
            textViewText3.setGravity(17);
            textViewText3.setPadding(iDp, iDp, iDp, iDp);
            textViewText3.setOnClickListener(new View.OnClickListener() { // from class: com.x4d.archiver.Code.8
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    if (i != 0) {
                        if (i == 1) {
                            Code.this.copy(str2);
                            return;
                        } else {
                            Code.this.save(str, str2);
                            return;
                        }
                    }
                    dialog.dismiss();
                }
            });
            linearLayout2.addView(textViewText3, new LinearLayout.LayoutParams(0, -2, 1.0f));
        }
        linearLayout.addView(linearLayout2);
        dialog.setContentView(linearLayout);
        dialog.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void copy(String str) {
        try {
            ((ClipboardManager) this.a.getSystemService("clipboard")).setPrimaryClip(ClipData.newPlainText("code", str));
            toast("Copied");
        } catch (Exception e) {
            toast("Too large to copy");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void save(String str, String str2) {
        String strReplaceAll = str.replaceAll("[^A-Za-z0-9_.-]", "_");
        if (strReplaceAll.length() > 60) {
            strReplaceAll = strReplaceAll.substring(0, 60);
        }
        File file = new File(Environment.getExternalStorageDirectory(), "Download");
        File file2 = new File(file, strReplaceAll + ".c.txt");
        int i = 1;
        while (file2.exists()) {
            file2 = new File(file, strReplaceAll + "_" + i + ".c.txt");
            i++;
        }
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(file2);
            try {
                fileOutputStream.write(str2.getBytes("UTF-8"));
                fileOutputStream.close();
                toast("Saved " + file2.getPath());
            } catch (Throwable th) {
                fileOutputStream.close();
                throw th;
            }
        } catch (IOException e) {
            toast(e.getMessage());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void toast(String str) {
        Toast.makeText(this.a, str, 1).show();
    }
}
