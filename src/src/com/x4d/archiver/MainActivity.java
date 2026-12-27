package com.x4d.archiver;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.PorterDuff;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.StatFs;
import android.text.TextUtils;
import android.text.format.DateFormat;
import android.text.format.Formatter;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
public class MainActivity extends Activity {
    BaseAdapter adapter;
    File arc;
    boolean arcHidden;
    ImageView bg;
    LinearLayout bottom;
    boolean cardOpen;
    File clipArc;
    boolean clipHidden;
    boolean cutting;
    File dir;
    ImageView fab;
    TextView footLeft;
    TextView footRight;
    boolean inSettings;
    TextView mini;
    LinearLayout page;
    TextView path;
    Dialog progressCard;
    Icon shellIcon;
    int sort;
    TextView titleText;
    boolean viaShell;
    final Handler ui = new Handler(Looper.getMainLooper());
    final File root = Environment.getExternalStorageDirectory();
    final List<Item> items = new ArrayList();
    final Set<String> picked = new LinkedHashSet();
    final List<String> clip = new ArrayList();
    String arcPrefix = "";
    String arcPw = "";
    String reopenPrefix = "";
    final List<String> arcClip = new ArrayList();
    String clipPw = "";
    String filter = "";
    final List<Item> arcAll = new ArrayList();
    final Runnable miniTick = new Runnable() { // from class: com.x4d.archiver.MainActivity.1
        @Override // java.lang.Runnable
        public void run() {
            if (MainActivity.this.mini != null) {
                if (Task.running && !MainActivity.this.cardOpen) {
                    MainActivity.this.mini.setVisibility(0);
                    MainActivity.this.mini.setText(Clock.append(Task.title + (Task.percent >= 0 ? "  " + Task.percent + "%" : "...") + "   (tap to show)"));
                    MainActivity.this.ui.postDelayed(this, 500L);
                } else {
                    MainActivity.this.mini.setVisibility(8);
                    if (!Task.running) {
                        MainActivity.this.keepScreen(false);
                    }
                }
            }
        }
    };
    String lastDir = "";

    interface Job {
        String run();
    }

    interface Text {
        void got(String str);
    }

    void install(File file) {
        OpenSheet.show(this, file);
    }

    void paste() {
        if (this.arc != null) {
            pasteIntoArchive();
        } else if (this.arcClip.isEmpty()) {
            PasteGuard.local(this);
        } else {
            pasteFromArchive();
        }
    }

    static class Item {
        boolean dir;
        String name;
        long size;
        long time;

        Item(String str, boolean z, long j, long j2) {
            this.name = str;
            this.dir = z;
            this.size = j;
            this.time = j2;
        }
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        String strInstall = CrashReporter.install(this);
        this.dir = this.root;
        FrameLayout frameLayout = new FrameLayout(this);
        this.bg = new ImageView(this);
        this.bg.setScaleType(ImageView.ScaleType.CENTER_CROP);
        frameLayout.addView(this.bg);
        View view = new View(this);
        view.setBackgroundColor(1426063360);
        frameLayout.addView(view);
        this.page = new LinearLayout(this);
        this.page.setOrientation(1);
        this.page.setFitsSystemWindows(true);
        frameLayout.addView(this.page);
        setContentView(frameLayout);
        loadBackground();
        if (strInstall != null) {
            new File(getFilesDir(), "last_crash.txt").delete();
            message("Last crash (screenshot this)", strInstall);
        }
        askStorage();
        showFiles();
        this.sort = Adb.prefs(this).getInt("sort", 0);
        if (Adb.mode(this) == 2) {
            connectShell(false);
        }
    }

    /* JADX WARN: Type inference failed for: r0v0, types: [com.x4d.archiver.MainActivity$2] */
    void connectShell(final boolean z) {
        new Thread() { // from class: com.x4d.archiver.MainActivity.2
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() {
                Adb.connect(MainActivity.this);
                MainActivity.this.ui.post(new Runnable() { // from class: com.x4d.archiver.MainActivity.2.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (!MainActivity.this.isDestroyed()) {
                            if (!MainActivity.this.inSettings) {
                                MainActivity.this.refresh();
                            }
                            if (z || !Adb.ready()) {
                                MainActivity.this.toast(Adb.last);
                            }
                        }
                    }
                });
            }
        }.start();
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        Watch.wake(this);
        if (!this.inSettings) {
            refresh();
        }
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        if (DestPick.back(this)) {
            return;
        }
        if (!this.inSettings) {
            if (this.picked.isEmpty()) {
                if (this.filter.length() <= 0) {
                    if (this.arc == null && this.dir.equals(this.root)) {
                        super.onBackPressed();
                        return;
                    } else {
                        up();
                        return;
                    }
                }
                this.filter = "";
                refresh();
                return;
            }
            this.picked.clear();
            redraw();
            return;
        }
        showFiles();
    }

    void up() {
        this.picked.clear();
        this.filter = "";
        if (this.arc != null) {
            if (this.arcPrefix.length() == 0) {
                this.arc = null;
            } else {
                this.arcPrefix = this.arcPrefix.substring(0, this.arcPrefix.lastIndexOf(47, this.arcPrefix.length() - 2) + 1);
            }
        } else if (this.dir.getParentFile() != null) {
            this.dir = this.dir.getParentFile();
        }
        refresh();
    }

    void askStorage() {
        if (Build.VERSION.SDK_INT >= 30) {
            if (!Environment.isExternalStorageManager()) {
                try {
                    startActivity(new Intent("android.settings.MANAGE_APP_ALL_FILES_ACCESS_PERMISSION", Uri.parse("package:" + getPackageName())));
                    return;
                } catch (Exception e) {
                    startActivity(new Intent("android.settings.MANAGE_ALL_FILES_ACCESS_PERMISSION"));
                    return;
                }
            }
            return;
        }
        if (checkSelfPermission("android.permission.WRITE_EXTERNAL_STORAGE") != 0) {
            requestPermissions(new String[]{"android.permission.WRITE_EXTERNAL_STORAGE"}, 1);
        }
    }

    @Override // android.app.Activity
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        if (!this.inSettings) {
            refresh();
        }
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        if (this.progressCard != null) {
            this.progressCard.dismiss();
        }
        this.ui.removeCallbacks(this.miniTick);
        super.onDestroy();
    }

    int dp(int i) {
        return (int) ((i * getResources().getDisplayMetrics().density) + 0.5f);
    }

    GradientDrawable glass(int i) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(i);
        gradientDrawable.setCornerRadius(dp(14));
        gradientDrawable.setStroke(dp(1), 872415231);
        return gradientDrawable;
    }

    TextView label(String str, int i, int i2) {
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextSize(i);
        textView.setTextColor(i2);
        textView.setPadding(dp(10), dp(6), dp(10), dp(6));
        return textView;
    }

    Button button(String str, View.OnClickListener onClickListener) {
        Button button = new Button(this);
        button.setText(str);
        button.setAllCaps(false);
        button.setTextColor(-1);
        button.setBackground(glass(-1724900288));
        button.setOnClickListener(onClickListener);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.setMargins(dp(4), dp(4), dp(4), dp(4));
        button.setLayoutParams(layoutParams);
        return button;
    }

    LinearLayout bar(Button... buttonArr) {
        LinearLayout linearLayout = new LinearLayout(this);
        for (Button button : buttonArr) {
            ((LinearLayout.LayoutParams) button.getLayoutParams()).width = 0;
            ((LinearLayout.LayoutParams) button.getLayoutParams()).weight = 1.0f;
            linearLayout.addView(button);
        }
        return linearLayout;
    }

    EditText field(String str, String str2) {
        EditText editText = new EditText(this);
        editText.setHint(str);
        editText.setText(str2);
        editText.setSingleLine(true);
        editText.setTextColor(-1);
        editText.setHintTextColor(-1711276033);
        return editText;
    }

    void toast(final String str) {
        this.ui.post(new Runnable() { // from class: com.x4d.archiver.MainActivity.3
            @Override // java.lang.Runnable
            public void run() {
                Toast.makeText(MainActivity.this, str, 1).show();
            }
        });
    }

    void message(String str, String str2) {
        if (!isFinishing()) {
            Sheet sheet = new Sheet(this, str);
            TextView textViewText = sheet.text(str2.trim().length() == 0 ? "No details." : str2.trim(), 34, -1);
            textViewText.setTextIsSelectable(true);
            sheet.add(textViewText).button("OK", null).show();
        }
    }

    void confirm(String str, String str2, Runnable runnable) {
        new Sheet(this, str).button("Cancel", null).button(str2, runnable).show();
    }

    void prompt(String str, String str2, boolean z, final Text text) {
        final EditText editTextField = field("", str2);
        if (z) {
            editTextField.setInputType(129);
        }
        new Sheet(this, str).add(editTextField).button("Cancel", null).button("OK", new Runnable() { // from class: com.x4d.archiver.MainActivity.4
            @Override // java.lang.Runnable
            public void run() {
                text.got(editTextField.getText().toString());
            }
        }).show();
    }

    /* JADX WARN: Type inference failed for: r1v6, types: [com.x4d.archiver.MainActivity$5] */
    void work(final String str, final Job job) {
        Sheet sheet = new Sheet(this, str + "...");
        sheet.add(new ProgressBar(this));
        Clock.work(this, sheet);
        final Dialog dialogShow = sheet.show();
        dialogShow.setCancelable(false);
        new Thread() { // from class: com.x4d.archiver.MainActivity.5
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() {
                final String strRun = job.run();
                MainActivity.this.ui.post(new Runnable() { // from class: com.x4d.archiver.MainActivity.5.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (!MainActivity.this.isDestroyed()) {
                            dialogShow.dismiss();
                            if (!MainActivity.this.inSettings) {
                                MainActivity.this.refresh();
                            }
                            if (strRun != null) {
                                MainActivity.this.message(str, strRun);
                            }
                        }
                    }
                });
            }
        }.start();
    }

    void startTask(String str, String str2, boolean z, String str3, String str4, Task.Done done) {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != 0) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 4);
        }
        if (Task.start(this, str, str2, z, str3, str4, done)) {
            showProgress();
        } else {
            toast("Wait for the current task to finish");
        }
    }

    void finished(int i, String str, String str2) {
        String strDone = Clock.done(i, str2);
        if (!isDestroyed()) {
            closeCard();
            if (!this.inSettings) {
                refresh();
            }
            if (i != -2) {
                if (i == 0) {
                    if (!str.contains("Skipped, already exists")) {
                        toast(strDone);
                        return;
                    } else {
                        message(strDone, str);
                        return;
                    }
                }
                message("Task failed", str.trim() + "\n\nError code " + i);
                return;
            }
            toast("Cancelled. Check for partial files.");
            return;
        }
        Context applicationContext = getApplicationContext();
        if (i != 0) {
            strDone = "Task did not finish";
        }
        Toast.makeText(applicationContext, strDone, 1).show();
    }

    void closeCard() {
        if (this.progressCard != null && this.progressCard.isShowing()) {
            this.progressCard.dismiss();
        }
        this.progressCard = null;
        this.cardOpen = false;
        keepScreen(false);
        if (this.mini != null) {
            this.mini.setVisibility(8);
        }
    }

    void keepScreen(boolean z) {
        if (!z) {
            getWindow().clearFlags(128);
        } else {
            getWindow().addFlags(128);
        }
    }

    boolean keepWanted() {
        return Adb.prefs(this).getBoolean("keepOn", false);
    }

    void showProgress() {
        if (Task.running) {
            this.cardOpen = true;
            if (this.mini != null) {
                this.mini.setVisibility(8);
            }
            Sheet sheet = new Sheet(this, Task.title);
            final ProgressBar progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
            progressBar.setMax(100);
            final TextView textViewText = text(64, -1);
            final TextView textViewText2 = text(30, -4610352);
            textViewText2.setSingleLine(true);
            textViewText2.setEllipsize(TextUtils.TruncateAt.MIDDLE);
            CheckBox checkBoxCheck = check("Keep screen on");
            checkBoxCheck.setChecked(keepWanted());
            checkBoxCheck.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.x4d.archiver.MainActivity.6
                @Override // android.widget.CompoundButton.OnCheckedChangeListener
                public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                    Adb.prefs(MainActivity.this).edit().putBoolean("keepOn", z).apply();
                    MainActivity.this.keepScreen(z);
                    if (MainActivity.this.progressCard != null) {
                        if (!z) {
                            MainActivity.this.progressCard.getWindow().clearFlags(128);
                        } else {
                            MainActivity.this.progressCard.getWindow().addFlags(128);
                        }
                    }
                }
            });
            sheet.add(textViewText).add(progressBar).add(textViewText2).add(checkBoxCheck);
            Clock.card(this, sheet);
            sheet.button("Cancel task", new Runnable() { // from class: com.x4d.archiver.MainActivity.8
                @Override // java.lang.Runnable
                public void run() {
                    Task.cancel();
                    MainActivity.this.hidden();
                }
            }).button("Hide", new Runnable() { // from class: com.x4d.archiver.MainActivity.7
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.this.hidden();
                }
            });
            final Dialog dialogShow = sheet.show();
            dialogShow.setCancelable(false);
            this.progressCard = dialogShow;
            keepScreen(keepWanted());
            if (keepWanted()) {
                dialogShow.getWindow().addFlags(128);
            }
            this.ui.post(new Runnable() { // from class: com.x4d.archiver.MainActivity.9
                @Override // java.lang.Runnable
                public void run() {
                    if (dialogShow.isShowing() && Task.running) {
                        progressBar.setIndeterminate(Task.percent < 0);
                        progressBar.setProgress(Math.max(0, Task.percent));
                        textViewText.setText(Task.percent < 0 ? "Working..." : Task.percent + "%");
                        textViewText2.setText(Task.detail);
                        MainActivity.this.ui.postDelayed(this, 300L);
                    }
                }
            });
        }
    }

    void hidden() {
        boolean z = false;
        this.progressCard = null;
        this.cardOpen = false;
        if (keepWanted() && Task.running) {
            z = true;
        }
        keepScreen(z);
        pollMini();
    }

    void pollMini() {
        this.ui.removeCallbacks(this.miniTick);
        this.ui.post(this.miniTick);
    }

    Button tool(String str, View.OnClickListener onClickListener) {
        Button button = button(str, onClickListener);
        button.setPadding(0, 0, 0, 0);
        button.setMinWidth(0);
        button.setMinimumWidth(0);
        button.setTextSize(0, px(32));
        button.setMinHeight(px(120));
        return button;
    }

    int px(int i) {
        DisplayMetrics displayMetrics = getResources().getDisplayMetrics();
        return Math.round((Math.min(displayMetrics.widthPixels, displayMetrics.heightPixels) * i) / 1080.0f);
    }

    TextView text(int i, int i2) {
        TextView textView = new TextView(this);
        textView.setTextSize(0, px(i));
        textView.setTextColor(i2);
        textView.setShadowLayer(4.0f, 0.0f, 1.0f, -872415232);
        return textView;
    }

    ImageView glyph(Icon icon, int i, View.OnClickListener onClickListener) {
        ImageView imageView = new ImageView(this);
        imageView.setImageDrawable(icon);
        imageView.setPadding(px(i), px(i), px(i), px(i));
        TypedValue typedValue = new TypedValue();
        getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, typedValue, true);
        imageView.setBackgroundResource(typedValue.resourceId);
        imageView.setOnClickListener(onClickListener);
        return imageView;
    }

    void showFiles() {
        this.inSettings = false;
        this.page.removeAllViews();
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setGravity(16);
        linearLayout.setBackgroundColor(-300150240);
        linearLayout.setPadding(px(8), px(12), px(8), px(12));
        linearLayout.addView(glyph(new Icon(20, ""), 30, new View.OnClickListener() { // from class: com.x4d.archiver.MainActivity.10
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.onBackPressed();
            }
        }), new LinearLayout.LayoutParams(px(128), px(128)));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.setPadding(px(12), 0, 0, 0);
        this.titleText = text(52, -1);
        this.path = text(34, -2504449);
        this.titleText.setSingleLine(true);
        this.path.setSingleLine(true);
        this.path.setEllipsize(TextUtils.TruncateAt.START);
        linearLayout2.addView(this.titleText);
        linearLayout2.addView(this.path);
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        this.shellIcon = new Icon(26, "");
        linearLayout.addView(glyph(this.shellIcon, 28, new View.OnClickListener() { // from class: com.x4d.archiver.MainActivity.11
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.showRoot();
            }
        }), new LinearLayout.LayoutParams(px(116), px(128)));
        linearLayout.addView(glyph(new Icon(21, ""), 28, new View.OnClickListener() { // from class: com.x4d.archiver.MainActivity.12
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.prompt("Search this folder", MainActivity.this.filter, false, new Text() { // from class: com.x4d.archiver.MainActivity.12.1
                    @Override // com.x4d.archiver.MainActivity.Text
                    public void got(String str) {
                        MainActivity.this.filter = str.trim().toLowerCase();
                        MainActivity.this.refresh();
                    }
                });
            }
        }), new LinearLayout.LayoutParams(px(116), px(128)));
        linearLayout.addView(glyph(new Icon(22, ""), 28, new View.OnClickListener() { // from class: com.x4d.archiver.MainActivity.13
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.chooseSort();
            }
        }), new LinearLayout.LayoutParams(px(116), px(128)));
        linearLayout.addView(glyph(new Icon(23, ""), 28, new View.OnClickListener() { // from class: com.x4d.archiver.MainActivity.14
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (MainActivity.this.arc == null) {
                    if (MainActivity.this.picked.size() == MainActivity.this.items.size()) {
                        MainActivity.this.picked.clear();
                    } else {
                        Iterator<Item> it = MainActivity.this.items.iterator();
                        while (it.hasNext()) {
                            MainActivity.this.picked.add(it.next().name);
                        }
                    }
                    MainActivity.this.redraw();
                }
            }
        }), new LinearLayout.LayoutParams(px(116), px(128)));
        linearLayout.addView(glyph(new Icon(24, ""), 28, new View.OnClickListener() { // from class: com.x4d.archiver.MainActivity.15
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.menu();
            }
        }), new LinearLayout.LayoutParams(px(96), px(128)));
        this.page.addView(linearLayout);
        Fold.add(this);
        ListView listView = new ListView(this);
        listView.setDivider(null);
        listView.setClipToPadding(false);
        listView.setPadding(0, 0, 0, px(200));
        listView.setFastScrollEnabled(true);
        this.adapter = new BaseAdapter() { // from class: com.x4d.archiver.MainActivity.16
            @Override // android.widget.Adapter
            public int getCount() {
                return MainActivity.this.items.size();
            }

            @Override // android.widget.Adapter
            public Object getItem(int i) {
                return MainActivity.this.items.get(i);
            }

            @Override // android.widget.Adapter
            public long getItemId(int i) {
                return i;
            }

            @Override // android.widget.Adapter
            public View getView(int i, View view, ViewGroup viewGroup) {
                return MainActivity.this.row(MainActivity.this.items.get(i), view);
            }
        };
        listView.setAdapter((ListAdapter) this.adapter);
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.x4d.archiver.MainActivity.17
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long j) {
                Item item = MainActivity.this.items.get(i);
                if (MainActivity.this.arc != null) {
                    if (!MainActivity.this.picked.isEmpty()) {
                        MainActivity.this.toggle(item.name);
                        return;
                    }
                    if (!item.dir) {
                        MainActivity.this.openEntry(item.name);
                        return;
                    }
                    StringBuilder sb = new StringBuilder();
                    MainActivity mainActivity = MainActivity.this;
                    mainActivity.arcPrefix = sb.append(mainActivity.arcPrefix).append(item.name).append("/").toString();
                    MainActivity.this.refresh();
                    return;
                }
                if (MainActivity.this.picked.isEmpty()) {
                    if (!item.dir) {
                        MainActivity.this.fileMenu(item);
                        return;
                    }
                    MainActivity.this.dir = new File(MainActivity.this.dir, item.name);
                    MainActivity.this.filter = "";
                    MainActivity.this.refresh();
                    return;
                }
                MainActivity.this.toggle(item.name);
            }
        });
        listView.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() { // from class: com.x4d.archiver.MainActivity.18
            @Override // android.widget.AdapterView.OnItemLongClickListener
            public boolean onItemLongClick(AdapterView<?> adapterView, View view, int i, long j) {
                if (MainActivity.this.arc == null) {
                    if (MainActivity.this.picked.isEmpty()) {
                        MainActivity.this.itemMenu(MainActivity.this.items.get(i));
                        return true;
                    }
                    MainActivity.this.toggle(MainActivity.this.items.get(i).name);
                    return true;
                }
                if (MainActivity.this.picked.isEmpty()) {
                    MainActivity.this.entryMenu(MainActivity.this.items.get(i).name);
                    return true;
                }
                MainActivity.this.toggle(MainActivity.this.items.get(i).name);
                return true;
            }
        });
        FrameLayout frameLayout = new FrameLayout(this);
        frameLayout.addView(listView);
        this.fab = glyph(new Icon(25, ""), 44, new View.OnClickListener() { // from class: com.x4d.archiver.MainActivity.19
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.create();
            }
        });
        GradientDrawable gradientDrawable = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{-3908353, -9816631});
        gradientDrawable.setShape(1);
        this.fab.setBackground(gradientDrawable);
        this.fab.setElevation(px(16));
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(px(156), px(156), 85);
        layoutParams.setMargins(0, 0, px(44), px(40));
        frameLayout.addView(this.fab, layoutParams);
        this.page.addView(frameLayout, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        this.bottom = new LinearLayout(this);
        this.bottom.setOrientation(1);
        this.bottom.setBackgroundColor(-300150240);
        this.page.addView(this.bottom);
        this.mini = text(34, -1);
        this.mini.setBackgroundColor(-10869626);
        this.mini.setPadding(px(36), px(24), px(36), px(24));
        this.mini.setVisibility(8);
        this.mini.setOnClickListener(new View.OnClickListener() { // from class: com.x4d.archiver.MainActivity.20
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.showProgress();
            }
        });
        this.page.addView(this.mini);
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setBackgroundColor(-233566696);
        linearLayout3.setPadding(px(10), px(10), px(10), px(10));
        this.footLeft = text(32, -1582849);
        this.footRight = text(32, -1582849);
        linearLayout3.addView(this.footLeft, new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout3.addView(this.footRight, new LinearLayout.LayoutParams(0, -2, 1.0f));
        this.page.addView(linearLayout3);
        linearLayout3.setVisibility(flag("footer") ? 0 : 8);
        refresh();
        pollMini();
    }

    static class Holder {
        TextView date;
        ImageView icon;
        TextView info;
        TextView name;

        Holder() {
        }
    }

    /* JADX WARN: Code duplicated, block: B:18:0x00f8  */
    /* JADX WARN: Code duplicated, block: B:20:0x00fc  */
    /* JADX WARN: Code duplicated, block: B:22:0x0100  */
    /* JADX WARN: Code duplicated, block: B:24:0x0104  */
    /* JADX WARN: Code duplicated, block: B:26:0x0127  */
    /* JADX WARN: Code duplicated, block: B:28:0x012b  */
    /* JADX WARN: Code duplicated, block: B:31:0x0135  */
    /* JADX WARN: Code duplicated, block: B:51:0x01d3  */
    /* JADX WARN: Code duplicated, block: B:52:0x01d6  */
    View row(Item item, View view) {
        Holder holder;
        View view2;
        String fileSize;
        Drawable drawable;
        Thumbs.Preview preview;
        Drawable drawable2;
        if (view == null) {
            Holder holder2 = new Holder();
            LinearLayout linearLayout = new LinearLayout(this);
            linearLayout.setGravity(16);
            linearLayout.setPadding(px(30), sz(16), px(28), sz(16));
            linearLayout.setMinimumHeight(sz(164));
            holder2.icon = new ImageView(this);
            linearLayout.addView(holder2.icon, new LinearLayout.LayoutParams(sz(120), sz(120)));
            LinearLayout linearLayout2 = new LinearLayout(this);
            linearLayout2.setOrientation(1);
            linearLayout2.setPadding(px(34), 0, 0, 0);
            holder2.name = text((textScale() * 43) / 100, -1);
            holder2.name.setMaxLines(2);
            holder2.name.setEllipsize(TextUtils.TruncateAt.MIDDLE);
            linearLayout2.addView(holder2.name);
            LinearLayout linearLayout3 = new LinearLayout(this);
            holder2.info = text((textScale() * 31) / 100, -3555114);
            holder2.date = text((textScale() * 31) / 100, -3555114);
            linearLayout3.addView(holder2.info, new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayout3.addView(holder2.date);
            linearLayout2.addView(linearLayout3);
            linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayout.setTag(holder2);
            holder = holder2;
            view2 = linearLayout;
        } else {
            holder = (Holder) view.getTag();
            view2 = view;
        }
        Icon iconForFile = Icon.forFile(item.name, item.dir);
        if (item.dir) {
            fileSize = "Folder";
        } else {
            fileSize = item.size < 0 ? "" : Formatter.formatFileSize(this, item.size);
        }
        holder.icon.setTag(null);
        if ((flag("previews") && iconForFile.type == 6) || iconForFile.type == 8 || iconForFile.type == 5) {
            drawable = iconForFile;
            if (!item.dir) {
                drawable = iconForFile;
                if (this.arc == null) {
                    drawable = iconForFile;
                    if (!this.viaShell) {
                        File file = new File(this.dir, item.name);
                        Thumbs.load(getApplicationContext(), file, iconForFile.type, px(120), holder.icon, new Runnable() { // from class: com.x4d.archiver.MainActivity.21
                            @Override // java.lang.Runnable
                            public void run() {
                                MainActivity.this.adapter.notifyDataSetChanged();
                            }
                        });
                        preview = Thumbs.get(file);
                        drawable = iconForFile;
                        if (preview != null) {
                            if (preview.icon != null) {
                                drawable2 = preview.icon;
                            } else {
                                drawable2 = iconForFile;
                            }
                            if (preview.info.length() > 0) {
                                fileSize = fileSize + "   •   " + preview.info;
                                drawable = drawable2;
                            } else {
                                drawable = drawable2;
                            }
                        }
                    }
                }
            }
        } else {
            int i = iconForFile.type;
            drawable = iconForFile;
            if (i == 2) {
                drawable = iconForFile;
                if (!item.dir) {
                    drawable = iconForFile;
                    if (this.arc == null) {
                        drawable = iconForFile;
                        if (!this.viaShell) {
                            File file2 = new File(this.dir, item.name);
                            Thumbs.load(getApplicationContext(), file2, iconForFile.type, px(120), holder.icon, new Runnable() { // from class: com.x4d.archiver.MainActivity.21
                                @Override // java.lang.Runnable
                                public void run() {
                                    MainActivity.this.adapter.notifyDataSetChanged();
                                }
                            });
                            preview = Thumbs.get(file2);
                            drawable = iconForFile;
                            if (preview != null) {
                                if (preview.icon != null) {
                                    drawable2 = preview.icon;
                                } else {
                                    drawable2 = iconForFile;
                                }
                                if (preview.info.length() > 0) {
                                    fileSize = fileSize + "   •   " + preview.info;
                                    drawable = drawable2;
                                } else {
                                    drawable = drawable2;
                                }
                            }
                        }
                    }
                }
            }
        }
        holder.icon.setImageDrawable(drawable);
        final String str = item.name;
        holder.icon.setOnClickListener(new View.OnClickListener() { // from class: com.x4d.archiver.MainActivity.22
            @Override // android.view.View.OnClickListener
            public void onClick(View view3) {
                MainActivity.this.toggle(str);
            }
        });
        holder.icon.setClickable(true);
        holder.icon.setFocusable(false);
        float f = item.name.startsWith(".") ? 0.6f : 1.0f;
        holder.icon.setAlpha(f);
        holder.name.setAlpha(f);
        holder.name.setText(item.name);
        holder.info.setText(fileSize);
        holder.date.setText((item.time <= 0 || !flag("dates")) ? "" : DateFormat.getDateFormat(this).format(new Date(item.time)));
        view2.setBackgroundColor(this.picked.contains(item.name) ? -1434767448 : 0);
        return view2;
    }

    void footer() {
        if (this.footLeft != null) {
            long j = 0;
            for (Item item : this.items) {
                if (!item.dir && item.size > 0) {
                    j += item.size;
                }
                j = j;
            }
            String str = "-";
            try {
                StatFs statFs = new StatFs(this.root.getPath());
                str = Formatter.formatFileSize(this, statFs.getAvailableBytes()) + " / " + Formatter.formatFileSize(this, statFs.getTotalBytes());
            } catch (Exception e) {
            }
            this.footLeft.setText("Items: " + this.items.size() + "\nFree: " + str);
            this.footRight.setText("Shell: " + Adb.name() + "\nFiles here: " + Formatter.formatFileSize(this, j));
        }
    }

    void redraw() {
        this.adapter.notifyDataSetChanged();
        drawBottom();
    }

    void toggle(String str) {
        if (!this.picked.remove(str)) {
            this.picked.add(str);
        }
        redraw();
    }

    void drawBottom() {
        if (this.bottom != null) {
            this.bottom.removeAllViews();
            this.fab.setVisibility((this.arc == null && this.picked.isEmpty() && this.clip.isEmpty() && this.arcClip.isEmpty()) ? 0 : 8);
            footer();
            if (this.arc != null && this.picked.isEmpty() && this.clip.isEmpty() && this.arcClip.isEmpty()) {
                this.bottom.addView(bar(button("Extract all here", new View.OnClickListener() { // from class: com.x4d.archiver.MainActivity.23
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        MainActivity.this.extract(MainActivity.this.arc, MainActivity.this.arc.getParentFile(), MainActivity.this.arcPw);
                    }
                }), button("Extract to folder", new View.OnClickListener() { // from class: com.x4d.archiver.MainActivity.24
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        MainActivity.this.extract(MainActivity.this.arc, MainActivity.this.folderFor(MainActivity.this.arc), MainActivity.this.arcPw);
                    }
                })));
                return;
            }
            if (this.arc != null && !this.picked.isEmpty()) {
                drawEntryTools();
                return;
            }
            if (!this.picked.isEmpty()) {
                this.bottom.addView(text(34, -1));
                ((TextView) this.bottom.getChildAt(0)).setText("  " + this.picked.size() + " selected");
                this.bottom.addView(bar(tool("Copy", new View.OnClickListener() { // from class: com.x4d.archiver.MainActivity.25
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        MainActivity.this.toClip(false);
                    }
                }), tool("Cut", new View.OnClickListener() { // from class: com.x4d.archiver.MainActivity.26
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        MainActivity.this.toClip(true);
                    }
                }), tool("Delete", new View.OnClickListener() { // from class: com.x4d.archiver.MainActivity.27
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        MainActivity.this.confirmDelete();
                    }
                }), tool("Compress", new View.OnClickListener() { // from class: com.x4d.archiver.MainActivity.28
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        MainActivity.this.createArchive();
                    }
                }), tool("More", new View.OnClickListener() { // from class: com.x4d.archiver.MainActivity.29
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        MainActivity.this.more();
                    }
                })));
            } else if (!this.clip.isEmpty() || !this.arcClip.isEmpty()) {
                LinearLayout linearLayout = this.bottom;
                Button[] buttonArr = new Button[2];
                buttonArr[0] = button((this.cutting ? "Move " : "Paste ") + (this.clip.size() + this.arcClip.size()) + " here", new View.OnClickListener() { // from class: com.x4d.archiver.MainActivity.30
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        MainActivity.this.paste();
                    }
                });
                buttonArr[1] = button("Cancel", new View.OnClickListener() { // from class: com.x4d.archiver.MainActivity.31
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        MainActivity.this.clip.clear();
                        MainActivity.this.arcClip.clear();
                        MainActivity.this.drawBottom();
                    }
                });
                linearLayout.addView(bar(buttonArr));
            }
        }
    }

    boolean restricted(String str) {
        String path = this.root.getPath();
        if (str.startsWith(path + "/Android/data") || str.startsWith(path + "/Android/obb")) {
            return true;
        }
        return (str.equals(path) || str.startsWith(new StringBuilder().append(path).append("/").toString()) || str.startsWith("/sdcard") || str.startsWith(getCacheDir().getPath())) ? false : true;
    }

    /* JADX WARN: Type inference failed for: r0v25, types: [com.x4d.archiver.MainActivity$32] */
    void refresh() {
        String name;
        if (this.adapter != null && !this.inSettings) {
            if (this.shellIcon != null) {
                this.shellIcon.dot = Adb.ready() ? -12717942 : -8949633;
                this.shellIcon.invalidateSelf();
            }
            TextView textView = this.titleText;
            if (this.arc != null) {
                name = this.arc.getName();
            } else if (this.dir.equals(this.root)) {
                name = "Storage";
            } else {
                name = this.dir.getName().length() == 0 ? "Root /" : this.dir.getName();
            }
            textView.setText(name);
            if (this.arc == null) {
                final File file = this.dir;
                if (!file.getPath().equals(this.lastDir)) {
                    this.picked.clear();
                    this.lastDir = file.getPath();
                }
                this.path.setText(this.filter.length() > 0 ? "Search: " + this.filter : file.getPath());
                File[] fileArrListFiles = file.listFiles();
                this.viaShell = Adb.ready() && (fileArrListFiles == null || restricted(file.getPath()));
                if (this.viaShell) {
                    new Thread() { // from class: com.x4d.archiver.MainActivity.32
                        @Override // java.lang.Thread, java.lang.Runnable
                        public void run() {
                            Run runShell = Adb.shell(MainActivity.this, "cd " + Adb.quote(file.getPath() + "/") + " && find . -maxdepth 1 -mindepth 1 -exec stat -L -c '%F|%s|%Y|%n' {} +");
                            final ArrayList arrayList = new ArrayList();
                            for (String str : runShell.out.split("\n")) {
                                String[] strArrSplit = str.replace("\r", "").split("\\|", 4);
                                if (strArrSplit.length >= 4 && strArrSplit[3].startsWith("./")) {
                                    try {
                                        boolean zEquals = strArrSplit[0].equals("directory");
                                        arrayList.add(new Item(strArrSplit[3].substring(2), zEquals, zEquals ? -1L : Long.parseLong(strArrSplit[1]), Long.parseLong(strArrSplit[2]) * 1000));
                                    } catch (NumberFormatException e) {
                                    }
                                }
                            }
                            MainActivity.this.ui.post(new Runnable() { // from class: com.x4d.archiver.MainActivity.32.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    if (file.equals(MainActivity.this.dir) && MainActivity.this.arc == null) {
                                        MainActivity.this.fill(arrayList);
                                    }
                                }
                            });
                        }
                    }.start();
                    return;
                } else {
                    Lister.go(this, file, fileArrListFiles);
                    return;
                }
            }
            fillArchive();
        }
    }

    void fill(List<Item> list) {
        if (!Adb.prefs(this).getBoolean("hidden", true)) {
            Iterator<Item> it = list.iterator();
            while (it.hasNext()) {
                if (it.next().name.startsWith(".")) {
                    it.remove();
                }
            }
        }
        if (this.filter.length() > 0 && this.arc == null) {
            Iterator<Item> it2 = list.iterator();
            while (it2.hasNext()) {
                if (!it2.next().name.toLowerCase().contains(this.filter)) {
                    it2.remove();
                }
            }
        }
        Collections.sort(list, new Comparator<Item>() { // from class: com.x4d.archiver.MainActivity.33
            @Override // java.util.Comparator
            public int compare(Item item, Item item2) {
                int iCompareToIgnoreCase;
                boolean zStartsWith = item.name.startsWith(".");
                if (zStartsWith != item2.name.startsWith(".")) {
                    return zStartsWith ? -1 : 1;
                }
                if (item.dir != item2.dir) {
                    return item.dir ? -1 : 1;
                }
                if (MainActivity.this.sort == 1 && item.size != item2.size) {
                    return item.size > item2.size ? -1 : 1;
                }
                if (MainActivity.this.sort == 3 && item.time != item2.time) {
                    return item.time > item2.time ? -1 : 1;
                }
                if (MainActivity.this.sort != 2 || (iCompareToIgnoreCase = MainActivity.ext(item.name).compareTo(MainActivity.ext(item2.name))) == 0) {
                    iCompareToIgnoreCase = item.name.compareToIgnoreCase(item2.name);
                }
                return iCompareToIgnoreCase;
            }
        });
        this.items.clear();
        this.items.addAll(list);
        redraw();
    }

    static String ext(String str) {
        return str.substring(str.lastIndexOf(46) + 1).toLowerCase();
    }

    void chooseSort() {
        final int i = 0;
        Sheet sheet = new Sheet(this, "Sort by");
        String[] strArr = {"Name", "Size", "Type", "Newest"};
        while (i < strArr.length) {
            sheet.item(this.sort == i ? 23 : 22, strArr[i], new Runnable() { // from class: com.x4d.archiver.MainActivity.34
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.this.sort = i;
                    Adb.prefs(MainActivity.this).edit().putInt("sort", i).apply();
                    MainActivity.this.refresh();
                }
            });
            i++;
        }
        sheet.show();
    }

    void go(File file) {
        this.dir = file;
        this.arc = null;
        this.filter = "";
        refresh();
    }

    void menu() {
        new Sheet(this, null).item(42, "Home", new Runnable() { // from class: com.x4d.archiver.MainActivity.38
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.go(MainActivity.this.root);
            }
        }).item(43, "Downloads", new Runnable() { // from class: com.x4d.archiver.MainActivity.37
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.go(new File(MainActivity.this.root, "Download"));
            }
        }).item(44, "Refresh", new Runnable() { // from class: com.x4d.archiver.MainActivity.36
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.refresh();
            }
        }).item(45, "Settings", new Runnable() { // from class: com.x4d.archiver.MainActivity.35
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.showSettings();
            }
        }).show();
    }

    Run cmd(String str, boolean z) {
        return (z && Adb.ready()) ? Adb.shell(this, str) : Run.sh(3600, new String[]{"/system/bin/sh", "-c", str});
    }

    static String q(String str) {
        return Adb.quote(str);
    }

    void command(String str, final String str2, final boolean z) {
        work(str, new Job() { // from class: com.x4d.archiver.MainActivity.39
            @Override // com.x4d.archiver.MainActivity.Job
            public String run() {
                Run runCmd = MainActivity.this.cmd(str2, z);
                if (runCmd.code == 0 && runCmd.out.trim().length() == 0) {
                    return null;
                }
                return runCmd.out;
            }
        });
    }

    static boolean badName(String str) {
        return str.length() == 0 || str.contains("/") || str.equals(".") || str.equals("..");
    }

    void create() {
        if (this.arc == null) {
            new Sheet(this, "Create").item(46, "New folder", new Runnable() { // from class: com.x4d.archiver.MainActivity.41
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.this.make(true);
                }
            }).item(47, "New file", new Runnable() { // from class: com.x4d.archiver.MainActivity.40
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.this.make(false);
                }
            }).item(47, "Send (NFC & Hotspot)", new TransferLaunch(this, true)).item(46, "Receive (NFC & QR)", new TransferLaunch(this, false)).show();
        }
    }

    void make(final boolean z) {
        prompt(z ? "New folder" : "New file", "", false, new Text() { // from class: com.x4d.archiver.MainActivity.42
            @Override // com.x4d.archiver.MainActivity.Text
            public void got(String str) {
                if (!MainActivity.badName(str)) {
                    String strQ = MainActivity.q(new File(MainActivity.this.dir, str).getPath());
                    MainActivity.this.command("Creating", "if [ -e " + strQ + " ]; then echo 'Already exists'; else " + (z ? "mkdir " : "touch ") + strQ + "; fi", MainActivity.this.restricted(MainActivity.this.dir.getPath()));
                } else {
                    MainActivity.this.toast("Invalid name");
                }
            }
        });
    }

    void toClip(boolean z) {
        this.clip.clear();
        this.arcClip.clear();
        Iterator<String> it = this.picked.iterator();
        while (it.hasNext()) {
            this.clip.add(new File(this.dir, it.next()).getPath());
        }
        this.cutting = z;
        this.picked.clear();
        redraw();
    }

    /* JADX INFO: renamed from: com.x4d.archiver.MainActivity$43, reason: invalid class name */
    class AnonymousClass43 implements Task.Done {
        AnonymousClass43() {
        }

        @Override // com.x4d.archiver.Task.Done
        public void done(final int i, final String str) {
            MainActivity.this.ui.post(new Runnable() { // from class: com.x4d.archiver.MainActivity.43.1
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.this.finished(i, str, "Done");
                }
            });
        }
    }

    String engine() {
        return getApplicationInfo().nativeLibraryDir + "/libx4dz.so";
    }

    String scratch() {
        return new File(getCacheDir(), "edit/" + System.currentTimeMillis()).getPath();
    }

    List<String> pickedEntries() {
        ArrayList arrayList = new ArrayList();
        Iterator<String> it = this.picked.iterator();
        while (it.hasNext()) {
            arrayList.add(this.arcPrefix + it.next());
        }
        return arrayList;
    }

    boolean inArchive(String str) {
        for (Item item : this.arcAll) {
            if (item.name.equals(str) || item.name.startsWith(str + "/")) {
                return true;
            }
        }
        return false;
    }

    void editArchive(final Runnable runnable) {
        final File file = this.arc;
        if (Task.running) {
            toast("Wait for the current task to finish");
            return;
        }
        if (!ArcOps.editable(file.getName())) {
            message("Read only", "This type of archive can be opened, copied from and extracted, but not changed. Editing works on zip, 7z, rar, tar, jar and apk.");
        } else if (restricted(file.getPath()) || !file.canWrite()) {
            message("Read only", "Move this archive to normal storage first.");
        } else {
            unlock(file, this.arcPw, null, new Text() { // from class: com.x4d.archiver.MainActivity.44
                @Override // com.x4d.archiver.MainActivity.Text
                public void got(String str) {
                    MainActivity.this.arcPw = str;
                    String lowerCase = file.getName().toLowerCase();
                    if (lowerCase.endsWith(".apk") || lowerCase.endsWith(".jar")) {
                        MainActivity.this.toast("Changing this file breaks its signature");
                    }
                    runnable.run();
                }
            });
        }
    }

    void runEdit(String str, String str2, String str3, final String str4) {
        final String str5 = this.arcPrefix;
        startTask(str, ArcOps.cleanup(str2, str3), false, null, null, new Task.Done() { // from class: com.x4d.archiver.MainActivity.45
            @Override // com.x4d.archiver.Task.Done
            public void done(final int i, final String str6) {
                MainActivity.this.ui.post(new Runnable() { // from class: com.x4d.archiver.MainActivity.45.1
                    @Override // java.lang.Runnable
                    public void run() {
                        MainActivity.this.finished(i, str6, "Done");
                        if (str4.length() > 0 && !MainActivity.this.isDestroyed()) {
                            MainActivity.this.message("Skipped", str4);
                        }
                        if (!MainActivity.this.isDestroyed() && MainActivity.this.arc != null) {
                            MainActivity.this.reopenPrefix = str5;
                            MainActivity.this.viewArchive(MainActivity.this.arc, MainActivity.this.arcPw);
                        }
                    }
                });
            }
        });
    }

    void entryMenu(final String str) {
        new Sheet(this, str).item(36, "Copy", new Runnable() { // from class: com.x4d.archiver.MainActivity.50
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.only(str);
                MainActivity.this.clipEntries(false);
            }
        }).item(37, "Cut", new Runnable() { // from class: com.x4d.archiver.MainActivity.49
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.only(str);
                MainActivity.this.clipEntries(true);
            }
        }).item(38, "Delete", new Runnable() { // from class: com.x4d.archiver.MainActivity.48
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.only(str);
                MainActivity.this.redraw();
                MainActivity.this.deleteEntries();
            }
        }).item(39, "Rename", new Runnable() { // from class: com.x4d.archiver.MainActivity.47
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.renameEntry(str);
            }
        }).item(23, "Select more", new Runnable() { // from class: com.x4d.archiver.MainActivity.46
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.only(str);
                MainActivity.this.redraw();
            }
        }).show();
    }

    void drawEntryTools() {
        TextView textViewText = text(34, -1);
        textViewText.setText("  " + this.picked.size() + " selected");
        this.bottom.addView(textViewText);
        this.bottom.addView(bar(tool("Copy", new View.OnClickListener() { // from class: com.x4d.archiver.MainActivity.51
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.clipEntries(false);
            }
        }), tool("Cut", new View.OnClickListener() { // from class: com.x4d.archiver.MainActivity.52
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.clipEntries(true);
            }
        }), tool("Delete", new View.OnClickListener() { // from class: com.x4d.archiver.MainActivity.53
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.deleteEntries();
            }
        }), tool("Rename", new View.OnClickListener() { // from class: com.x4d.archiver.MainActivity.54
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (MainActivity.this.picked.size() == 1) {
                    MainActivity.this.renameEntry(MainActivity.this.picked.iterator().next());
                } else {
                    MainActivity.this.toast("Select one item to rename");
                }
            }
        })));
    }

    void clipEntries(boolean z) {
        this.clip.clear();
        this.arcClip.clear();
        this.arcClip.addAll(pickedEntries());
        this.clipArc = this.arc;
        this.clipPw = this.arcPw;
        this.clipHidden = this.arcHidden;
        this.cutting = z;
        this.picked.clear();
        redraw();
    }

    void deleteEntries() {
        final List<String> listPickedEntries = pickedEntries();
        confirm("Permanently delete " + (listPickedEntries.size() == 1 ? ArcOps.name(listPickedEntries.get(0)) : listPickedEntries.size() + " items") + " from this archive?", "Delete", new Runnable() { // from class: com.x4d.archiver.MainActivity.55
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.editArchive(new Runnable() { // from class: com.x4d.archiver.MainActivity.55.1
                    @Override // java.lang.Runnable
                    public void run() {
                        MainActivity.this.picked.clear();
                        MainActivity.this.runEdit("Deleting", ArcOps.delete(MainActivity.this.engine(), MainActivity.this.arc.getPath(), MainActivity.this.arcPw, MainActivity.this.arcHidden, listPickedEntries), MainActivity.this.scratch(), "");
                    }
                });
            }
        });
    }

    void renameEntry(final String str) {
        final String str2 = this.arcPrefix;
        prompt("Rename", str, false, new Text() { // from class: com.x4d.archiver.MainActivity.56
            @Override // com.x4d.archiver.MainActivity.Text
            public void got(final String str3) {
                if (MainActivity.badName(str3)) {
                    MainActivity.this.toast("Invalid name");
                } else if (MainActivity.this.inArchive(str2 + str3)) {
                    MainActivity.this.toast("Already exists");
                } else {
                    MainActivity.this.editArchive(new Runnable() { // from class: com.x4d.archiver.MainActivity.56.1
                        @Override // java.lang.Runnable
                        public void run() {
                            MainActivity.this.picked.clear();
                            MainActivity.this.runEdit("Renaming", ArcOps.rename(MainActivity.this.engine(), MainActivity.this.arc.getPath(), MainActivity.this.arcPw, MainActivity.this.arcHidden, Arrays.asList(str2 + str, str2 + str3)), MainActivity.this.scratch(), "");
                        }
                    });
                }
            }
        });
    }

    void pasteIntoArchive() {
        editArchive(new Runnable() { // from class: com.x4d.archiver.MainActivity.57
            @Override // java.lang.Runnable
            public void run() {
                if (MainActivity.this.arcClip.isEmpty()) {
                    MainActivity.this.addToArchive();
                } else if (MainActivity.this.clipArc.equals(MainActivity.this.arc)) {
                    MainActivity.this.copyEntries(MainActivity.this.arcPw);
                } else {
                    MainActivity.this.unlock(MainActivity.this.clipArc, MainActivity.this.clipPw, null, new Text() { // from class: com.x4d.archiver.MainActivity.57.1
                        @Override // com.x4d.archiver.MainActivity.Text
                        public void got(String str) {
                            MainActivity.this.copyEntries(str);
                        }
                    });
                }
            }
        });
    }

    void addToArchive() {
        ArrayList arrayList = new ArrayList();
        StringBuilder sb = new StringBuilder();
        for (String str : this.clip) {
            if (restricted(str)) {
                message("Paste", "Copy these files to normal storage first.");
                return;
            } else if ((this.arc.getPath() + "/").startsWith(str + "/")) {
                message("Paste", "Cannot add an archive to itself.");
                return;
            } else if (inArchive(this.arcPrefix + ArcOps.name(str))) {
                sb.append("Already exists: ").append(ArcOps.name(str)).append('\n');
            } else {
                arrayList.add(str);
            }
        }
        if (arrayList.isEmpty()) {
            message("Skipped", sb.toString().trim());
            return;
        }
        String strScratch = scratch();
        String strAddFiles = Engine.addFiles(engine(), arrayList, this.arc.getPath(), this.arcPw, this.arcHidden, this.arcPrefix, this.cutting, strScratch);
        this.clip.clear();
        drawBottom();
        runEdit(this.cutting ? "Moving" : "Adding", strAddFiles, strScratch, sb.toString().trim());
    }

    void copyEntries(String str) {
        boolean zEquals = this.clipArc.equals(this.arc);
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        StringBuilder sb = new StringBuilder();
        for (String str2 : this.arcClip) {
            String str3 = this.arcPrefix + ArcOps.name(str2);
            if (zEquals && this.arcPrefix.startsWith(str2 + "/")) {
                message("Paste", "Cannot paste a folder into itself.");
                return;
            } else if (inArchive(str3)) {
                sb.append("Already exists: ").append(ArcOps.name(str2)).append('\n');
            } else {
                arrayList.add(str2);
                arrayList2.add(str3);
            }
        }
        if (arrayList.isEmpty()) {
            message("Skipped", sb.toString().trim());
            return;
        }
        String strScratch = scratch();
        String strTransfer = ArcOps.transfer(engine(), this.clipArc.getPath(), str, this.clipHidden, arrayList, this.arc.getPath(), this.arcPw, this.arcHidden, arrayList2, this.cutting, strScratch);
        this.arcClip.clear();
        drawBottom();
        runEdit(this.cutting ? "Moving" : "Copying", strTransfer, strScratch, sb.toString().trim());
    }

    void pasteFromArchive() {
        final File file = this.clipArc;
        final File file2 = this.dir;
        if (Task.running) {
            toast("Wait for the current task to finish");
            return;
        }
        if (restricted(file2.getPath()) || restricted(file.getPath())) {
            message("Paste", "Use a folder in normal storage.");
        } else if (this.cutting && !ArcOps.editable(file.getName())) {
            message("Read only", "You can copy out of this archive, but not move files from it. Use Copy instead.");
        } else {
            unlock(file, this.clipPw, null, new Text() { // from class: com.x4d.archiver.MainActivity.58
                @Override // com.x4d.archiver.MainActivity.Text
                public void got(String str) {
                    PasteGuard.extract(MainActivity.this, file, file2, str);
                }
            });
        }
    }

    void confirmDelete() {
        final ArrayList arrayList = new ArrayList(this.picked);
        confirm("Permanently delete " + (arrayList.size() == 1 ? (String) arrayList.get(0) : arrayList.size() + " items") + "?", "Delete", new Runnable() { // from class: com.x4d.archiver.MainActivity.59
            @Override // java.lang.Runnable
            public void run() {
                StringBuilder sb = new StringBuilder("rm -rf --");
                Iterator it = arrayList.iterator();
                while (it.hasNext()) {
                    sb.append(' ').append(MainActivity.q(new File(MainActivity.this.dir, (String) it.next()).getPath()));
                }
                MainActivity.this.picked.clear();
                MainActivity.this.command("Deleting", sb.toString(), MainActivity.this.restricted(MainActivity.this.dir.getPath()));
            }
        });
    }

    void rename(final File file) {
        prompt("Rename", file.getName(), false, new Text() { // from class: com.x4d.archiver.MainActivity.60
            @Override // com.x4d.archiver.MainActivity.Text
            public void got(String str) {
                if (!MainActivity.badName(str)) {
                    String strQ = MainActivity.q(new File(MainActivity.this.dir, str).getPath());
                    MainActivity.this.picked.clear();
                    MainActivity.this.command("Renaming", "if [ -e " + strQ + " ]; then echo 'Already exists'; else mv " + MainActivity.q(file.getPath()) + " " + strQ + "; fi", MainActivity.this.restricted(MainActivity.this.dir.getPath()));
                    return;
                }
                MainActivity.this.toast("Invalid name");
            }
        });
    }

    void info(File file) {
        command("Information", "ls -ld " + q(file.getPath()) + "; du -sh " + q(file.getPath()), restricted(file.getPath()));
    }

    void share(File file) {
        if (file.isFile() && !restricted(file.getPath())) {
            Intent type = new Intent("android.intent.action.SEND").setType(Files.mime(file.getName()));
            type.putExtra("android.intent.extra.STREAM", Files.uri(file)).addFlags(1);
            type.setClipData(ClipData.newRawUri("", Files.uri(file)));
            startActivity(Intent.createChooser(type, "Share"));
            return;
        }
        toast("Only normal files can be shared");
    }

    void more() {
        Sheet sheet = new Sheet(this, this.picked.size() + " selected");
        if (this.picked.size() == 1) {
            final File file = new File(this.dir, this.picked.iterator().next());
            sheet.item(35, "Information", new Runnable() { // from class: com.x4d.archiver.MainActivity.63
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.this.info(file);
                }
            }).item(39, "Rename", new Runnable() { // from class: com.x4d.archiver.MainActivity.62
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.this.rename(file);
                }
            }).item(40, "Share", new Runnable() { // from class: com.x4d.archiver.MainActivity.61
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.this.share(file);
                }
            });
        }
        sheet.item(23, "Select all", new Runnable() { // from class: com.x4d.archiver.MainActivity.65
            @Override // java.lang.Runnable
            public void run() {
                Iterator<Item> it = MainActivity.this.items.iterator();
                while (it.hasNext()) {
                    MainActivity.this.picked.add(it.next().name);
                }
                MainActivity.this.redraw();
            }
        }).item(20, "Clear selection", new Runnable() { // from class: com.x4d.archiver.MainActivity.64
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.picked.clear();
                MainActivity.this.redraw();
            }
        }).show();
    }

    void only(String str) {
        this.picked.clear();
        this.picked.add(str);
    }

    void itemMenu(final Item item) {
        final File file = new File(this.dir, item.name);
        new Sheet(this, item.name).item(36, "Copy", new Runnable() { // from class: com.x4d.archiver.MainActivity.73
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.only(item.name);
                MainActivity.this.toClip(false);
            }
        }).item(37, "Cut", new Runnable() { // from class: com.x4d.archiver.MainActivity.72
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.only(item.name);
                MainActivity.this.toClip(true);
            }
        }).item(38, "Delete", new Runnable() { // from class: com.x4d.archiver.MainActivity.71
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.only(item.name);
                MainActivity.this.redraw();
                MainActivity.this.confirmDelete();
            }
        }).item(39, "Rename", new Runnable() { // from class: com.x4d.archiver.MainActivity.70
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.rename(file);
            }
        }).item(34, "Compress...", new Runnable() { // from class: com.x4d.archiver.MainActivity.69
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.only(item.name);
                MainActivity.this.redraw();
                MainActivity.this.createArchive();
            }
        }).item(40, "Share", new Runnable() { // from class: com.x4d.archiver.MainActivity.68
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.share(file);
            }
        }).item(35, "Information", new Runnable() { // from class: com.x4d.archiver.MainActivity.67
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.info(file);
            }
        }).item(23, "Select more", new Runnable() { // from class: com.x4d.archiver.MainActivity.66
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.only(item.name);
                MainActivity.this.redraw();
            }
        }).show();
    }

    static boolean isArchive(String str) {
        return str.toLowerCase().matches(".*\\.(zip|7z|rar|tar|gz|tgz|bz2|xz|zst|apk|apks|xapk|apkm|jar|iso|cab)(\\.001)?");
    }

    void open(File file) {
        if (Compile.menu(this, file) || Opener.open(this, file)) {
            return;
        }
        Intent intent = new Intent("android.intent.action.VIEW");
        intent.setDataAndType(Files.uri(file), Files.mime(file.getName()));
        intent.addFlags(1);
        try {
            startActivity(Intent.createChooser(intent, "Open with"));
        } catch (Exception e) {
            toast("No app can open this file");
        }
    }

    File folderFor(File file) {
        String name = file.getName();
        int iLastIndexOf = name.lastIndexOf(46);
        return new File(file.getParentFile(), iLastIndexOf > 0 ? name.substring(0, iLastIndexOf) : name + "_out");
    }

    void external(File file, boolean z) {
        if (restricted(file.getPath())) {
            File file2 = new File(this.root, "Download/" + file.getName());
            command("Copying to Download", "if [ -e " + q(file2.getPath()) + " ]; then echo 'Already in Download. Open it from there.'; else cp " + q(file.getPath()) + " " + q(file2.getPath()) + " && echo 'Copied to Download. Open it from there.'; fi", true);
        } else if (!z) {
            open(file);
        } else {
            install(file);
        }
    }

    void fileMenu(final Item item) {
        final File file = new File(this.dir, item.name);
        boolean zIsPackage = Compile.isPackage(item.name.toLowerCase());
        if (isArchive(item.name)) {
            Sheet sheet = new Sheet(this, item.name);
            if (zIsPackage) {
                sheet.item(30, "Install", new Runnable() { // from class: com.x4d.archiver.MainActivity.74
                    @Override // java.lang.Runnable
                    public void run() {
                        Compile.install(MainActivity.this, file);
                    }
                });
                Compile.add(sheet, this, file);
            }
            sheet.item(31, "View", new Runnable() { // from class: com.x4d.archiver.MainActivity.81
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.this.viewArchive(file, "");
                }
            }).item(32, "Extract here", new Runnable() { // from class: com.x4d.archiver.MainActivity.80
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.this.extract(file, file.getParentFile(), "");
                }
            }).item(32, "Extract to ./" + folderFor(file).getName() + "/", new Runnable() { // from class: com.x4d.archiver.MainActivity.79
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.this.extract(file, MainActivity.this.folderFor(file), "");
                }
            }).item(32, "Extract...", new Runnable() { // from class: com.x4d.archiver.MainActivity.78
                @Override // java.lang.Runnable
                public void run() {
                    DestPick.start(MainActivity.this, file);
                }

                /* JADX INFO: renamed from: com.x4d.archiver.MainActivity$78$1, reason: invalid class name */
                class AnonymousClass1 implements Text {
                    AnonymousClass1() {
                    }

                    @Override // com.x4d.archiver.MainActivity.Text
                    public void got(String str) {
                        if (str.startsWith("/")) {
                            MainActivity.this.extract(file, new File(str), "");
                        } else {
                            MainActivity.this.toast("Enter a full path");
                        }
                    }
                }
            }).item(33, "Test", new Runnable() { // from class: com.x4d.archiver.MainActivity.77
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.this.test(file, "");
                }
            }).item(34, "Compress...", new Runnable() { // from class: com.x4d.archiver.MainActivity.76
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.this.only(item.name);
                    MainActivity.this.redraw();
                    MainActivity.this.createArchive();
                }
            }).item(41, "Open with", new Runnable() { // from class: com.x4d.archiver.MainActivity.75
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.this.external(file, false);
                }
            }).show();
            return;
        }
        external(file, false);
    }

    void test(final File file, final String str) {
        work("Testing", new Job() { // from class: com.x4d.archiver.MainActivity.82
            @Override // com.x4d.archiver.MainActivity.Job
            public String run() {
                Run runCmd = MainActivity.this.cmd(MainActivity.this.sz(Arrays.asList("t", "-p" + str, "--", file.getPath())), MainActivity.this.restricted(file.getPath()));
                if (runCmd.code == 0 || !MainActivity.needsPassword(runCmd.out)) {
                    return runCmd.code == 0 ? "No errors found." : MainActivity.failure(runCmd);
                }
                MainActivity.this.askPassword(file.getName(), str.length() > 0, new Text() { // from class: com.x4d.archiver.MainActivity.82.1
                    @Override // com.x4d.archiver.MainActivity.Text
                    public void got(String str2) {
                        MainActivity.this.test(file, str2);
                    }
                });
                return null;
            }
        });
    }

    static String failure(Run run) {
        return run.out.trim() + "\n\nError code " + run.code;
    }

    String sz(List<String> list) {
        StringBuilder sb = new StringBuilder(q(getApplicationInfo().nativeLibraryDir + "/libx4dz.so"));
        Iterator<String> it = list.iterator();
        while (it.hasNext()) {
            sb.append(' ').append(q(it.next()));
        }
        return sb.append(" </dev/null").toString();
    }

    static boolean needsPassword(String str) {
        return str.contains("Wrong password") || str.contains("Can not open encrypted") || str.contains("Enter password");
    }

    void askPassword(final String str, final boolean z, final Text text) {
        this.ui.post(new Runnable() { // from class: com.x4d.archiver.MainActivity.83
            @Override // java.lang.Runnable
            public void run() {
                if (!MainActivity.this.isFinishing() && !MainActivity.this.isDestroyed()) {
                    PasswordSheet.show(MainActivity.this, str, z, text);
                }
            }
        });
    }

    void viewArchive(final File file, final String str) {
        work("Reading", new Job() { // from class: com.x4d.archiver.MainActivity.84
            @Override // com.x4d.archiver.MainActivity.Job
            public String run() {
                Run runCmd = MainActivity.this.cmd(MainActivity.this.sz(Arrays.asList("l", "-slt", "-ba", "-p" + str, "--", file.getPath())), MainActivity.this.restricted(file.getPath()));
                if (runCmd.code != 0 && MainActivity.needsPassword(runCmd.out)) {
                    MainActivity.this.askPassword(file.getName(), str.length() > 0, new Text() { // from class: com.x4d.archiver.MainActivity.84.1
                        @Override // com.x4d.archiver.MainActivity.Text
                        public void got(String str2) {
                            MainActivity.this.viewArchive(file, str2);
                        }
                    });
                    return null;
                }
                if (runCmd.code != 0) {
                    return MainActivity.failure(runCmd);
                }
                final boolean z = str.length() > 0 && MainActivity.this.cmd(MainActivity.this.sz(Arrays.asList("l", "-p", "--", file.getPath())), MainActivity.this.restricted(file.getPath())).code != 0;
                final ArrayList arrayList = new ArrayList();
                String strSubstring = null;
                long j = 0;
                boolean z2 = false;
                for (String str2 : (runCmd.out + "\n\n").split("\n", -1)) {
                    String strReplace = str2.replace("\r", "");
                    if (strReplace.startsWith("Path = ")) {
                        strSubstring = strReplace.substring(7);
                    } else if (strReplace.startsWith("Size = ")) {
                        try {
                            j = Long.parseLong(strReplace.substring(7));
                        } catch (NumberFormatException e) {
                        }
                    } else if (strReplace.equals("Folder = +") || strReplace.startsWith("Attributes = D")) {
                        z2 = true;
                    } else if (strReplace.length() == 0) {
                        if (strSubstring != null) {
                            arrayList.add(new Item(strSubstring, z2, j, 0L));
                        }
                        strSubstring = null;
                        j = 0;
                        z2 = false;
                    }
                }
                MainActivity.this.ui.post(new Runnable() { // from class: com.x4d.archiver.MainActivity.84.2
                    @Override // java.lang.Runnable
                    public void run() {
                        MainActivity.this.arc = file;
                        MainActivity.this.arcPw = str;
                        MainActivity.this.arcPrefix = MainActivity.this.reopenPrefix;
                        MainActivity.this.reopenPrefix = "";
                        MainActivity.this.arcHidden = z;
                        MainActivity.this.picked.clear();
                        MainActivity.this.arcAll.clear();
                        MainActivity.this.arcAll.addAll(arrayList);
                        MainActivity.this.refresh();
                    }
                });
                return null;
            }
        });
    }

    void fillArchive() {
        this.path.setText(this.arc.getName() + " : /" + this.arcPrefix);
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        for (Item item : this.arcAll) {
            if (item.name.startsWith(this.arcPrefix)) {
                String strSubstring = item.name.substring(this.arcPrefix.length());
                if (strSubstring.length() != 0) {
                    int iIndexOf = strSubstring.indexOf(47);
                    if (iIndexOf >= 0) {
                        strSubstring = strSubstring.substring(0, iIndexOf);
                    }
                    boolean z = iIndexOf >= 0 || item.dir;
                    if (!linkedHashMap.containsKey(strSubstring)) {
                        linkedHashMap.put(strSubstring, new Item(strSubstring, z, z ? -1L : item.size, 0L));
                    }
                }
            }
        }
        fill(new ArrayList(linkedHashMap.values()));
    }

    void openEntry(final String str) {
        final String str2 = this.arcPrefix + str;
        final File file = this.arc;
        if (restricted(file.getPath())) {
            message("Opening", "Extract this archive first.");
        } else {
            unlock(file, this.arcPw, str2, new Text() { // from class: com.x4d.archiver.MainActivity.85
                @Override // com.x4d.archiver.MainActivity.Text
                public void got(String str3) {
                    MainActivity.this.arcPw = str3;
                    MainActivity.this.viewEntry(file, str, str2, str3);
                }
            });
        }
    }

    void viewEntry(final File file, final String str, final String str2, final String str3) {
        work("Opening", new Job() { // from class: com.x4d.archiver.MainActivity.86
            @Override // com.x4d.archiver.MainActivity.Job
            public String run() {
                File file2 = new File(MainActivity.this.getCacheDir(), "view/" + System.currentTimeMillis());
                file2.mkdirs();
                Run runZip = Run.zip(MainActivity.this, "e", "-y", "-spd", "-p" + str3, "-o" + file2.getPath(), "--", file.getPath(), str2);
                final File file3 = new File(file2, str);
                if (runZip.code != 0 || !file3.exists()) {
                    return runZip.out;
                }
                MainActivity.this.ui.post(new Runnable() { // from class: com.x4d.archiver.MainActivity.86.1
                    @Override // java.lang.Runnable
                    public void run() {
                        MainActivity.this.open(file3);
                    }
                });
                return null;
            }
        });
    }

    void unlock(final File file, final String str, final String str2, final Text text) {
        work("Checking", new Job() { // from class: com.x4d.archiver.MainActivity.87
            @Override // com.x4d.archiver.MainActivity.Job
            public String run() {
                boolean zRestricted = MainActivity.this.restricted(file.getPath());
                Run runCmd = MainActivity.this.cmd(MainActivity.this.sz(Arrays.asList("l", "-slt", "-ba", "-p" + str, "--", file.getPath())), zRestricted);
                Text text2 = new Text() { // from class: com.x4d.archiver.MainActivity.87.1
                    @Override // com.x4d.archiver.MainActivity.Text
                    public void got(String str3) {
                        MainActivity.this.unlock(file, str3, str2, text);
                    }
                };
                if (runCmd.code != 0) {
                    if (MainActivity.needsPassword(runCmd.out)) {
                        MainActivity.this.askPassword(file.getName(), str.length() > 0, text2);
                        return null;
                    }
                    return MainActivity.failure(runCmd);
                }
                String strLockedEntry = MainActivity.lockedEntry(runCmd.out, str2);
                if (strLockedEntry != null) {
                    if (str.length() == 0) {
                        MainActivity.this.askPassword(file.getName(), false, text2);
                        return null;
                    }
                    Run runCmd2 = MainActivity.this.cmd(MainActivity.this.sz(Arrays.asList("t", "-spd", "-p" + str, "--", file.getPath(), strLockedEntry)), zRestricted);
                    if (runCmd2.code != 0) {
                        if (MainActivity.needsPassword(runCmd2.out) || runCmd2.out.contains("in encrypted file")) {
                            MainActivity.this.askPassword(file.getName(), true, text2);
                            return null;
                        }
                        return MainActivity.failure(runCmd2);
                    }
                }
                MainActivity.this.ui.post(new Runnable() { // from class: com.x4d.archiver.MainActivity.87.2
                    @Override // java.lang.Runnable
                    public void run() {
                        text.got(str);
                    }
                });
                return null;
            }
        });
    }

    static String lockedEntry(String str, String str2) {
        String str3 = null;
        String strSubstring = null;
        long j = 0;
        long j2 = Long.MAX_VALUE;
        boolean z = false;
        for (String str4 : (str + "\n\n").split("\n", -1)) {
            String strReplace = str4.replace("\r", "");
            if (strReplace.startsWith("Path = ")) {
                strSubstring = strReplace.substring(7);
            } else if (strReplace.startsWith("Size = ")) {
                try {
                    j = Long.parseLong(strReplace.substring(7));
                } catch (NumberFormatException e) {
                }
            } else if (strReplace.equals("Encrypted = +")) {
                z = true;
            } else if (strReplace.length() == 0) {
                if (strSubstring != null && z && (str2 == null || str2.equals(strSubstring))) {
                    long j3 = j > 0 ? j : 9223372036854775806L;
                    if (j3 < j2) {
                        j2 = j3;
                        str3 = strSubstring;
                    }
                }
                strSubstring = null;
                j = 0;
                z = false;
            }
        }
        return str3;
    }

    void extract(final File file, final File file2, String str) {
        if ((restricted(file.getPath()) || restricted(file2.getPath())) && !Adb.ready()) {
            toast("Connect Root access first");
        } else {
            unlock(file, str, null, new Text() { // from class: com.x4d.archiver.MainActivity.88
                @Override // com.x4d.archiver.MainActivity.Text
                public void got(String str2) {
                    if (MainActivity.this.arc != null && MainActivity.this.arc.equals(file)) {
                        MainActivity.this.arc = null;
                        MainActivity.this.refresh();
                    }
                    MainActivity.this.runExtract(file, file2, str2);
                }
            });
        }
    }

    void runExtract(File file, File file2, String str) {
        boolean z = restricted(file.getPath()) || restricted(file2.getPath());
        if (!z || Adb.ready()) {
            startTask("Extracting " + file.getName(), sz(Arrays.asList("x", "-y", "-aou", "-bsp1", "-p" + str, "-o" + file2.getPath(), "--", file.getPath())), z, null, null, new C0013AnonymousClass71(file, file2));
        } else {
            toast("Connect Root access first");
        }
    }

    /* JADX INFO: renamed from: com.x4d.archiver.MainActivity$AnonymousClass71, reason: case insensitive filesystem */
    class C0013AnonymousClass71 implements Task.Done {
        final File val$a;
        final File val$to;

        C0013AnonymousClass71(File file, File file2) {
            this.val$a = file;
            this.val$to = file2;
        }

        @Override // com.x4d.archiver.Task.Done
        public void done(final int i, final String str) {
            MainActivity.this.ui.post(new Runnable() { // from class: com.x4d.archiver.MainActivity.AnonymousClass71.1
                @Override // java.lang.Runnable
                public void run() {
                    if (i != 0 && i != -2 && MainActivity.needsPassword(str)) {
                        MainActivity.this.closeCard();
                        MainActivity.this.askPassword(C0013AnonymousClass71.this.val$a.getName(), true, new Text() { // from class: com.x4d.archiver.MainActivity.AnonymousClass71.1.1
                            @Override // com.x4d.archiver.MainActivity.Text
                            public void got(String str2) {
                                MainActivity.this.extract(C0013AnonymousClass71.this.val$a, C0013AnonymousClass71.this.val$to, str2);
                            }
                        });
                    } else {
                        MainActivity mainActivity = MainActivity.this;
                        mainActivity.finished(i, str, "Extracted");
                        AfterExtract.offer(mainActivity, C0013AnonymousClass71.this.val$a, i);
                    }
                }
            });
        }
    }

    Spinner spinner(String[] strArr, int i) {
        Spinner spinner = new Spinner(this);
        setOptions(spinner, strArr, i);
        spinner.getBackground().setColorFilter(-1582849, PorterDuff.Mode.SRC_ATOP);
        spinner.setPopupBackgroundDrawable(new ColorDrawable(-14016460));
        return spinner;
    }

    void setOptions(Spinner spinner, String[] strArr, int i) {
        spinner.setAdapter((SpinnerAdapter) new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, strArr) { // from class: com.x4d.archiver.MainActivity.89
            @Override // android.widget.ArrayAdapter, android.widget.Adapter
            public View getView(int i2, View view, ViewGroup viewGroup) {
                return style((TextView) super.getView(i2, view, viewGroup), 8);
            }

            @Override // android.widget.ArrayAdapter, android.widget.BaseAdapter, android.widget.SpinnerAdapter
            public View getDropDownView(int i2, View view, ViewGroup viewGroup) {
                return style((TextView) super.getDropDownView(i2, view, viewGroup), 36);
            }

            TextView style(TextView textView, int i2) {
                textView.setTextColor(-1);
                textView.setTextSize(0, MainActivity.this.px(40));
                textView.setPadding(MainActivity.this.px(i2), MainActivity.this.px(22), MainActivity.this.px(i2), MainActivity.this.px(22));
                return textView;
            }
        });
        spinner.setSelection(i);
    }

    LinearLayout column(String str, View view) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        TextView textViewText = text(32, -4610352);
        textViewText.setText(str);
        linearLayout.addView(textViewText);
        linearLayout.addView(view, new LinearLayout.LayoutParams(-1, -2));
        return linearLayout;
    }

    CheckBox check(String str) {
        CheckBox checkBox = new CheckBox(this);
        checkBox.setText(str);
        checkBox.setTextColor(-1);
        checkBox.setTextSize(0, px(36));
        return checkBox;
    }

    void pickFolder(final File file, final File[] fileArr, final TextView textView) {
        Sheet sheet = new Sheet(this, file.getPath());
        if (file.getParentFile() != null && !file.equals(this.root)) {
            sheet.item(20, "Up", new Runnable() { // from class: com.x4d.archiver.MainActivity.90
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.this.pickFolder(file.getParentFile(), fileArr, textView);
                }
            });
        }
        File[] fileArrListFiles = file.listFiles();
        if (fileArrListFiles != null) {
            Arrays.sort(fileArrListFiles);
            for (final File file2 : fileArrListFiles) {
                if (file2.isDirectory()) {
                    sheet.item(46, file2.getName(), new Runnable() { // from class: com.x4d.archiver.MainActivity.91
                        @Override // java.lang.Runnable
                        public void run() {
                            MainActivity.this.pickFolder(file2, fileArr, textView);
                        }
                    });
                }
            }
        }
        sheet.button("Cancel", null).button("Select", new Runnable() { // from class: com.x4d.archiver.MainActivity.92
            @Override // java.lang.Runnable
            public void run() {
                fileArr[0] = file;
                textView.setText("Save to: " + file.getPath());
            }
        }).show();
    }

    void createArchive() {
        String name;
        ArrayList arrayList = new ArrayList();
        Iterator<String> it = this.picked.iterator();
        while (it.hasNext()) {
            arrayList.add(new File(this.dir, it.next()).getPath());
        }
        if (!arrayList.isEmpty()) {
            final File[] fileArr = {this.dir};
            if (arrayList.size() == 1) {
                name = new File((String) arrayList.get(0)).getName();
            } else {
                name = this.dir.equals(this.root) ? "Storage" : this.dir.getName();
            }
            if (name.length() == 0) {
                name = "archive";
            }
            Sheet sheet = new Sheet(this, "Create archive");
            final EditText editTextField = field("Archive name", name + ".zip");
            final TextView textViewText = text(30, -4610352);
            textViewText.setText("Save to: " + this.dir.getPath());
            Button olVar = tool("...", new View.OnClickListener() { // from class: com.x4d.archiver.MainActivity.93
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    MainActivity.this.pickFolder(fileArr[0], fileArr, textViewText);
                }
            });
            LinearLayout linearLayout = new LinearLayout(this);
            linearLayout.addView(editTextField, new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayout.addView(olVar, new LinearLayout.LayoutParams(px(130), px(120)));
            sheet.add(column("Archive:", linearLayout));
            sheet.add(textViewText);
            final String[] strArr = {"zip", "7z", "rar", "tar", "tar.gz", "tar.xz"};
            Spinner spinner = spinner(strArr, 0);
            final Spinner spinner2 = spinner(new String[]{"Store", "Fastest", "Fast", "Normal", "Maximum", "Ultra"}, 2);
            LinearLayout linearLayout2 = new LinearLayout(this);
            linearLayout2.addView(column("Archive format:", spinner), new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayout2.addView(column("Compression level:", spinner2), new LinearLayout.LayoutParams(0, -2, 1.0f));
            sheet.add(linearLayout2);
            final Spinner spinner3 = spinner(new String[]{"Data (ZipCrypto)", "Data (AES-256)"}, 0);
            sheet.add(column("Encryption:", spinner3));
            final EditText editTextField2 = field("Enter password (optional)", "");
            editTextField2.setInputType(129);
            LinearLayout linearLayout3 = new LinearLayout(this);
            linearLayout3.addView(editTextField2, new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayout3.addView(glyph(new Icon(31, ""), 26, new View.OnClickListener() { // from class: com.x4d.archiver.MainActivity.94
                boolean visible;

                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    this.visible = !this.visible;
                    editTextField2.setInputType(this.visible ? 145 : 129);
                    editTextField2.setSelection(editTextField2.length());
                }
            }), new LinearLayout.LayoutParams(px(120), px(120)));
            sheet.add(column("Password:", linearLayout3));
            final Spinner spinner4 = spinner(new String[]{"No", "10 MB", "100 MB", "700 MB", "4000 MB"}, 0);
            sheet.add(column("Split into volumes:", spinner4));
            CheckBox checkBoxCheck = check("Delete source files after compression");
            CheckBox checkBoxCheck2 = check("Create separate archives");
            sheet.add(checkBoxCheck);
            sheet.add(checkBoxCheck2);
            spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() { // from class: com.x4d.archiver.MainActivity.95
                int last = 0;

                @Override // android.widget.AdapterView.OnItemSelectedListener
                public void onItemSelected(AdapterView<?> adapterView, View view, int i, long j) {
                    String[] strArr2;
                    if (i != this.last) {
                        this.last = i;
                        String string = editTextField.getText().toString();
                        for (String str : strArr) {
                            if (string.endsWith("." + str)) {
                                string = string.substring(0, (string.length() - str.length()) - 1);
                            }
                        }
                        editTextField.setText(string + "." + strArr[i]);
                        MainActivity mainActivity = MainActivity.this;
                        Spinner spinner5 = spinner3;
                        if (i == 0) {
                            strArr2 = new String[]{"Data (ZipCrypto)", "Data (AES-256)"};
                        } else {
                            strArr2 = i == 1 ? new String[]{"Data (AES-256)", "Data and file names"} : new String[]{"Not available"};
                        }
                        mainActivity.setOptions(spinner5, strArr2, 0);
                        editTextField2.setEnabled(i != 2);
                        spinner2.setEnabled(i != 2);
                        spinner4.setEnabled(i != 2);
                    }
                }

                @Override // android.widget.AdapterView.OnItemSelectedListener
                public void onNothingSelected(AdapterView<?> adapterView) {
                }
            });
            checkBoxCheck2.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.x4d.archiver.MainActivity.96
                @Override // android.widget.CompoundButton.OnCheckedChangeListener
                public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                    editTextField.setEnabled(!z);
                }
            });
            sheet.button("Cancel", null).button("OK", new RunnableC0014AnonymousClass80(strArr, spinner, editTextField, checkBoxCheck2, editTextField2, spinner2, spinner3, new String[]{"", "10m", "100m", "700m", "4000m"}, spinner4, checkBoxCheck, fileArr, arrayList)).show();
        }
    }

    /* JADX INFO: renamed from: com.x4d.archiver.MainActivity$AnonymousClass80, reason: case insensitive filesystem */
    class RunnableC0014AnonymousClass80 implements Runnable {
        final CheckBox val$delete;
        final Spinner val$encryption;
        final Spinner val$format;
        final String[] val$formats;
        final Spinner val$level;
        final EditText val$name;
        final EditText val$password;
        final CheckBox val$separate;
        final List val$sources;
        final Spinner val$split;
        final File[] val$target;
        final String[] val$volumes;

        RunnableC0014AnonymousClass80(String[] strArr, Spinner spinner, EditText editText, CheckBox checkBox, EditText editText2, Spinner spinner2, Spinner spinner3, String[] strArr2, Spinner spinner4, CheckBox checkBox2, File[] fileArr, List list) {
            this.val$formats = strArr;
            this.val$format = spinner;
            this.val$name = editText;
            this.val$separate = checkBox;
            this.val$password = editText2;
            this.val$level = spinner2;
            this.val$encryption = spinner3;
            this.val$volumes = strArr2;
            this.val$split = spinner4;
            this.val$delete = checkBox2;
            this.val$target = fileArr;
            this.val$sources = list;
        }

        @Override // java.lang.Runnable
        public void run() {
            String str = this.val$formats[this.val$format.getSelectedItemPosition()];
            String strTrim = this.val$name.getText().toString().trim();
            if (this.val$separate.isChecked() || !MainActivity.badName(strTrim)) {
                boolean zEquals = str.equals("tar");
                ArrayList arrayList = new ArrayList(Arrays.asList("a", "-y", "-bsp1", "-t" + str));
                String string = zEquals ? "" : this.val$password.getText().toString();
                if (!zEquals) {
                    arrayList.add("-mx=" + new int[]{0, 1, 3, 5, 7, 9}[this.val$level.getSelectedItemPosition()]);
                }
                if (string.length() > 0) {
                    arrayList.add("-p" + string);
                    int selectedItemPosition = this.val$encryption.getSelectedItemPosition();
                    if (str.equals("zip")) {
                        arrayList.add(selectedItemPosition == 0 ? "-mem=ZipCrypto" : "-mem=AES256");
                    } else if (selectedItemPosition == 1) {
                        arrayList.add("-mhe=on");
                    }
                }
                String str2 = zEquals ? "" : this.val$volumes[this.val$split.getSelectedItemPosition()];
                if (str2.length() > 0) {
                    arrayList.add("-v" + str2);
                }
                if (this.val$delete.isChecked()) {
                    arrayList.add("-sdel");
                }
                StringBuilder sb = new StringBuilder("fail=0; ");
                boolean z = MainActivity.this.restricted(this.val$target[0].getPath()) || MainActivity.this.restricted(MainActivity.this.dir.getPath());
                if (!z || Adb.ready()) {
                    int size = this.val$separate.isChecked() ? this.val$sources.size() : 1;
                    for (int i = 0; i < size; i++) {
                        String str3 = this.val$separate.isChecked() ? new File((String) this.val$sources.get(i)).getName() + "." + str : strTrim;
                        File file = new File(this.val$target[0], str3);
                        ArrayList arrayList2 = new ArrayList(arrayList);
                        arrayList2.add("--");
                        arrayList2.add(file.getPath());
                        if (this.val$separate.isChecked()) {
                            arrayList2.add((String) this.val$sources.get(i));
                        } else {
                            arrayList2.addAll(this.val$sources);
                        }
                        sb.append("if [ -e ").append(MainActivity.q(file.getPath())).append(" ] || [ -e ").append(MainActivity.q(file.getPath() + ".001")).append(" ]; then echo ").append(MainActivity.q("Already exists: " + str3)).append("; fail=1; else ").append(MainActivity.this.sz(arrayList2)).append(" || fail=1; fi; ");
                    }
                    sb.append("exit $fail");
                    if (!Task.running) {
                        MainActivity.this.picked.clear();
                        MainActivity.this.redraw();
                        MainActivity.this.startTask("Compressing", sb.toString(), z, null, null, new Task.Done() { // from class: com.x4d.archiver.MainActivity.AnonymousClass80.1
                            @Override // com.x4d.archiver.Task.Done
                            public void done(final int i2, final String str4) {
                                MainActivity.this.ui.post(new Runnable() { // from class: com.x4d.archiver.MainActivity.AnonymousClass80.1.1
                                    @Override // java.lang.Runnable
                                    public void run() {
                                        MainActivity.this.finished(i2, str4, "Archive created");
                                    }
                                });
                            }
                        });
                        return;
                    }
                    MainActivity.this.toast("Wait for the current task to finish");
                    return;
                }
                MainActivity.this.toast("Connect Root access first");
                return;
            }
            MainActivity.this.toast("Invalid archive name");
        }
    }

    int scale() {
        return Adb.prefs(this).getInt("scale", 100);
    }

    int textScale() {
        return Math.max(78, scale());
    }

    int sz(int i) {
        return px((scale() * i) / 100);
    }

    boolean flag(String str) {
        return Adb.prefs(this).getBoolean(str, true);
    }

    LinearLayout openPage(String str, final Runnable runnable) {
        this.inSettings = true;
        this.picked.clear();
        this.page.removeAllViews();
        this.bottom = null;
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setGravity(16);
        linearLayout.setBackgroundColor(-300150240);
        linearLayout.setPadding(px(8), px(12), px(8), px(12));
        linearLayout.addView(glyph(new Icon(20, ""), 30, new View.OnClickListener() { // from class: com.x4d.archiver.MainActivity.97
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                runnable.run();
            }
        }), new LinearLayout.LayoutParams(px(128), px(128)));
        TextView textViewText = text(52, -1);
        textViewText.setText(str);
        textViewText.setPadding(px(12), 0, 0, 0);
        linearLayout.addView(textViewText);
        this.page.addView(linearLayout);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.setPadding(px(30), px(10), px(30), px(60));
        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(linearLayout2);
        this.page.addView(scrollView);
        return linearLayout2;
    }

    void section(LinearLayout linearLayout, String str) {
        TextView textViewText = text(34, -3908353);
        textViewText.setText(str);
        textViewText.setPadding(px(20), px(34), 0, px(14));
        linearLayout.addView(textViewText);
    }

    LinearLayout card(LinearLayout linearLayout) {
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(-652405212);
        gradientDrawable.setCornerRadius(px(36));
        gradientDrawable.setStroke(Math.max(1, px(2)), 872415231);
        linearLayout2.setBackground(gradientDrawable);
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, -2));
        return linearLayout2;
    }

    LinearLayout line(LinearLayout linearLayout, String str, String str2, final Runnable runnable) {
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setGravity(16);
        linearLayout2.setPadding(px(40), px(32), px(32), px(32));
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        TextView textViewText = text(42, -1);
        textViewText.setText(str);
        linearLayout3.addView(textViewText);
        if (str2 != null) {
            TextView textViewText2 = text(31, -3555114);
            textViewText2.setText(str2);
            linearLayout3.addView(textViewText2);
        }
        linearLayout2.addView(linearLayout3, new LinearLayout.LayoutParams(0, -2, 1.0f));
        if (runnable != null) {
            Sheet.ripple(this, linearLayout2);
            linearLayout2.setOnClickListener(new View.OnClickListener() { // from class: com.x4d.archiver.MainActivity.98
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    runnable.run();
                }
            });
        }
        linearLayout.addView(linearLayout2);
        return linearLayout2;
    }

    void toggleLine(LinearLayout linearLayout, String str, String str2, final String str3) {
        final Switch r0 = new Switch(this);
        r0.setChecked(flag(str3));
        r0.setClickable(false);
        line(linearLayout, str, str2, new Runnable() { // from class: com.x4d.archiver.MainActivity.99
            @Override // java.lang.Runnable
            public void run() {
                r0.toggle();
                Adb.prefs(MainActivity.this).edit().putBoolean(str3, r0.isChecked()).apply();
            }
        }).addView(r0);
    }

    void showSettings() {
        LinearLayout linearLayoutCard = card(openPage("Settings", new Runnable() { // from class: com.x4d.archiver.MainActivity.100
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.showFiles();
            }
        }));
        line(linearLayoutCard, "Interface", "Item size, previews, background", new Runnable() { // from class: com.x4d.archiver.MainActivity.101
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.showInterface();
            }
        });
        line(linearLayoutCard, "Root access", "Shell: " + Adb.name(), new Runnable() { // from class: com.x4d.archiver.MainActivity.102
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.showRoot();
            }
        });
        line(linearLayoutCard, "Open source licenses", "Rust libraries and adb", new Runnable() { // from class: com.x4d.archiver.MainActivity.103
            @Override // java.lang.Runnable
            public void run() {
                try {
                    Scanner scannerUseDelimiter = new Scanner(MainActivity.this.getAssets().open("licenses.txt"), "UTF-8").useDelimiter("\\A");
                    MainActivity.this.message("Licenses", scannerUseDelimiter.next());
                    scannerUseDelimiter.close();
                } catch (IOException e) {
                    MainActivity.this.toast(e.toString());
                }
            }
        });
        ShareSettings.add(this, linearLayoutCard);
    }

    void showInterface() {
        LinearLayout linearLayoutOpenPage = openPage("Interface", new Runnable() { // from class: com.x4d.archiver.MainActivity.104
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.showSettings();
            }
        });
        section(linearLayoutOpenPage, "Item size");
        LinearLayout linearLayout = new LinearLayout(this);
        CharSequence[] charSequenceArr = {"Extra small", "Small", "Medium", "Large"};
        int[] iArr = {70, 85, 100, 118};
        for (int i = 0; i < iArr.length; i++) {
            final int i2 = iArr[i];
            TextView textViewText = text(34, -1);
            textViewText.setText(charSequenceArr[i]);
            textViewText.setGravity(17);
            textViewText.setPadding(0, px(30), 0, px(30));
            textViewText.setBackground(glass(scale() == i2 ? -8704088 : -652405212));
            textViewText.setOnClickListener(new View.OnClickListener() { // from class: com.x4d.archiver.MainActivity.105
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    Adb.prefs(MainActivity.this).edit().putInt("scale", i2).apply();
                    MainActivity.this.showInterface();
                }
            });
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
            layoutParams.setMargins(px(6), 0, px(6), 0);
            linearLayout.addView(textViewText, layoutParams);
        }
        linearLayoutOpenPage.addView(linearLayout);
        section(linearLayoutOpenPage, "File list");
        LinearLayout linearLayoutCard = card(linearLayoutOpenPage);
        toggleLine(linearLayoutCard, "Hidden files", "Names starting with a dot, listed first", "hidden");
        toggleLine(linearLayoutCard, "Previews", "Images, videos, PDFs and APK icons", "previews");
        toggleLine(linearLayoutCard, "Dates", null, "dates");
        toggleLine(linearLayoutCard, "Bottom info bar", null, "footer");
        toggleLine(linearLayoutCard, "Transfer speed in MB/s", "Turn off to show KB/s (copy and move)", "speed_mb");
        section(linearLayoutOpenPage, "Background");
        LinearLayout linearLayoutCard2 = card(linearLayoutOpenPage);
        line(linearLayoutCard2, "Choose image", null, new Runnable() { // from class: com.x4d.archiver.MainActivity.106
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.startActivityForResult(new Intent("android.intent.action.OPEN_DOCUMENT").setType("image/*").addCategory("android.intent.category.OPENABLE"), 2);
            }
        });
        line(linearLayoutCard2, "Restore default", null, new Runnable() { // from class: com.x4d.archiver.MainActivity.107
            @Override // java.lang.Runnable
            public void run() {
                new File(MainActivity.this.getFilesDir(), "bg").delete();
                MainActivity.this.loadBackground();
                MainActivity.this.toast("Default background restored");
            }
        });
    }

    void showRoot() {
        LinearLayout linearLayoutOpenPage = openPage("Root access", new Runnable() { // from class: com.x4d.archiver.MainActivity.108
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.showSettings();
            }
        });
        TextView textViewLabel = label(Adb.ready() ? "Connected: " + Adb.name() : "" + (Adb.last.length() > 0 ? Adb.last : "Not connected"), 14, -2504449);
        Art.status(textViewLabel);
        textViewLabel.setBackground(glass(-1726738408));
        linearLayoutOpenPage.addView(textViewLabel);
        linearLayoutOpenPage.addView(label("Order: real root if the phone is rooted, then local ADB, then Shizuku. ADB and Shizuku give shell access, not true root.", 12, -2041620));
        RadioGroup radioGroup = new RadioGroup(this);
        String[] strArr = {"Off", "Manual (tap Connect)", "Automatic on every open"};
        for (int i = 0; i < 3; i++) {
            RadioButton radioButton = new RadioButton(this);
            radioButton.setId(i + 100);
            radioButton.setText(strArr[i]);
            radioButton.setTextColor(-1);
            radioGroup.addView(radioButton);
        }
        radioGroup.check(Adb.mode(this) + 100);
        linearLayoutOpenPage.addView(radioGroup);
        DebugSwitches.add(this, linearLayoutOpenPage);
        radioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() { // from class: com.x4d.archiver.MainActivity.109
            @Override // android.widget.RadioGroup.OnCheckedChangeListener
            public void onCheckedChanged(RadioGroup radioGroup2, int i2) {
                Adb.prefs(MainActivity.this).edit().putInt("mode", i2 - 100).apply();
                if (i2 == 100) {
                    MainActivity.this.work("Turning off", new Job() { // from class: com.x4d.archiver.MainActivity.109.1
                        @Override // com.x4d.archiver.MainActivity.Job
                        public String run() {
                            Adb.disconnect(MainActivity.this);
                            return null;
                        }
                    });
                }
            }
        });
        CheckBox checkBox = new CheckBox(this);
        checkBox.setText("Keep working without Wi-Fi (opens ADB port 5555 until reboot; avoid public Wi-Fi)");
        checkBox.setTextColor(-1);
        checkBox.setChecked(Adb.offline(this));
        checkBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.x4d.archiver.MainActivity.110
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                Adb.prefs(MainActivity.this).edit().putBoolean("offline", z).apply();
                if (!z && Adb.via == 2) {
                    MainActivity.this.work("Closing port", new Job() { // from class: com.x4d.archiver.MainActivity.110.1
                        @Override // com.x4d.archiver.MainActivity.Job
                        public String run() {
                            Adb.adb(MainActivity.this, "-s", Adb.serial, "usb");
                            Adb.via = 0;
                            return "Port 5555 closed.";
                        }
                    });
                }
            }
        });
        linearLayoutOpenPage.addView(checkBox);
        linearLayoutOpenPage.addView(button("Connect", new ViewOnClickListenerC0015AnonymousClass95()));
        linearLayoutOpenPage.addView(button("Start pairing (first time, Wi-Fi)", new View.OnClickListener() { // from class: com.x4d.archiver.MainActivity.111
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.startPairing();
            }
        }));
        linearLayoutOpenPage.addView(button("Use Shizuku", new View.OnClickListener() { // from class: com.x4d.archiver.MainActivity.112
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                int iState = ShizukuHelper.state();
                if (iState != 1) {
                    if (iState == 2) {
                        if (Adb.mode(MainActivity.this) != 0) {
                            Adb.via = 3;
                            MainActivity.this.showRoot();
                            return;
                        } else {
                            MainActivity.this.toast("Choose Manual or Automatic, then tap Connect");
                            return;
                        }
                    }
                    if (!ShizukuHelper.openShizuku(MainActivity.this)) {
                        MainActivity.this.toast("Shizuku is not installed or running");
                        return;
                    }
                    return;
                }
                ShizukuHelper.requestPermission();
            }
        }));
        final EditText editTextField = field("Shell command, e.g. id", "");
        linearLayoutOpenPage.addView(editTextField);
        linearLayoutOpenPage.addView(button("Run command", new View.OnClickListener() { // from class: com.x4d.archiver.MainActivity.113
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                final String string = editTextField.getText().toString();
                MainActivity.this.work("Output", new Job() { // from class: com.x4d.archiver.MainActivity.113.1
                    @Override // com.x4d.archiver.MainActivity.Job
                    public String run() {
                        return Adb.shell(MainActivity.this, string).out;
                    }
                });
            }
        }));
        linearLayoutOpenPage.addView(button("Browse system root /", new View.OnClickListener() { // from class: com.x4d.archiver.MainActivity.114
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (Adb.ready()) {
                    MainActivity.this.dir = new File("/");
                    MainActivity.this.arc = null;
                    MainActivity.this.showFiles();
                    return;
                }
                MainActivity.this.toast("Connect first");
            }
        }));
    }

    /* JADX INFO: renamed from: com.x4d.archiver.MainActivity$AnonymousClass95, reason: case insensitive filesystem */
    class ViewOnClickListenerC0015AnonymousClass95 implements View.OnClickListener {
        ViewOnClickListenerC0015AnonymousClass95() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (Adb.mode(MainActivity.this) != 0) {
                MainActivity.this.work("Connecting", new Job() { // from class: com.x4d.archiver.MainActivity.AnonymousClass95.1
                    @Override // com.x4d.archiver.MainActivity.Job
                    public String run() {
                        Adb.connect(MainActivity.this);
                        MainActivity.this.ui.post(new Runnable() { // from class: com.x4d.archiver.MainActivity.AnonymousClass95.1.1
                            @Override // java.lang.Runnable
                            public void run() {
                                MainActivity.this.showRoot();
                            }
                        });
                        return Adb.last;
                    }
                });
            } else {
                MainActivity.this.toast("Choose Manual or Automatic first");
            }
        }
    }

    void startPairing() {
        if (Build.VERSION.SDK_INT >= 30) {
            if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != 0) {
                requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 3);
                toast("Allow notifications, then tap Start pairing again");
                return;
            }
            PairReceiver.notify(this, "Open the pairing popup, then enter the code here", true);
            toast("Turn on Wireless debugging, tap Pair device with pairing code, then type the code in the notification");
            try {
                startActivity(new Intent("android.settings.APPLICATION_DEVELOPMENT_SETTINGS"));
                return;
            } catch (Exception e) {
                toast("Open Developer options manually");
                return;
            }
        }
        toast("Pairing needs Android 11 or newer");
    }

    @Override // android.app.Activity
    protected void onActivityResult(int i, int i2, Intent intent) {
        if (i == 2 && i2 == -1 && intent != null) {
            try {
                InputStream inputStreamOpenInputStream = getContentResolver().openInputStream(intent.getData());
                FileOutputStream fileOutputStream = new FileOutputStream(new File(getFilesDir(), "bg"));
                byte[] bArr = new byte[65536];
                while (true) {
                    int i3 = inputStreamOpenInputStream.read(bArr);
                    if (i3 <= 0) {
                        inputStreamOpenInputStream.close();
                        fileOutputStream.close();
                        loadBackground();
                        return;
                    }
                    fileOutputStream.write(bArr, 0, i3);
                }
            } catch (Exception e) {
                toast(e.toString());
            }
        }
    }

    void loadBackground() {
        File file = new File(getFilesDir(), "bg");
        if (file.exists()) {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(file.getPath(), options);
            options.inSampleSize = 1;
            while (Math.max(options.outWidth, options.outHeight) / options.inSampleSize > 2400) {
                options.inSampleSize *= 2;
            }
            options.inJustDecodeBounds = false;
            Bitmap bitmapDecodeFile = BitmapFactory.decodeFile(file.getPath(), options);
            if (bitmapDecodeFile != null) {
                this.bg.setImageBitmap(bitmapDecodeFile);
                return;
            }
        }
        this.bg.setImageResource(R.drawable.bg);
    }
}
