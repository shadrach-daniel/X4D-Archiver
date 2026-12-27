package com.x4d.archiver;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageInfo;
import android.content.pm.PackageInstaller;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.format.Formatter;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.io.File;
import java.io.FileInputStream;
import java.io.OutputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/* JADX INFO: loaded from: classes11.dex */
public final class ApkInstall extends Activity {
    private TextView appId;
    private TextView appName;
    private boolean busy;
    private LinearLayout details;
    private boolean done;
    private Signers fresh;
    private ImageView icon;
    private TextView install;
    private TextView installedValue;
    private Cascade loader;
    private TextView open;
    private TextView permissionList;
    private TextView permissionTitle;
    private LinearLayout permissions;
    private String pkg;
    private TextView remove;
    private String seen;
    private TextView signText;
    private TextView signTitle;
    private LinearLayout signing;
    private TextView status;
    private boolean waiting;
    private final String result = "com.x4d.archiver.INSTALL_" + UUID.randomUUID();
    private final BroadcastReceiver receiver = new BroadcastReceiver() { // from class: com.x4d.archiver.ApkInstall.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            ApkInstall.this.status(intent);
        }
    };
    private final List<File> parts = new ArrayList();
    private long newCode = -1;
    private String blocker = "";

    private static final class Signers {
        boolean multiple;
        final List<String> sha;

        private Signers() {
            this.sha = new ArrayList();
        }
    }

    /* JADX WARN: Type inference failed for: r1v10, types: [com.x4d.archiver.ApkInstall$8] */
    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(this.receiver, new IntentFilter(this.result), 4);
        } else {
            registerReceiver(this.receiver, new IntentFilter(this.result));
        }
        getWindow().setStatusBarColor(-15594721);
        getWindow().setNavigationBarColor(-15594721);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setBackgroundColor(-15594721);
        linearLayout.setFitsSystemWindows(true);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setGravity(16);
        linearLayout2.setPadding(Ui.dp(this, 6.0f), Ui.dp(this, 8.0f), Ui.dp(this, 16.0f), Ui.dp(this, 8.0f));
        linearLayout2.addView(Ui.icon(this, 0, -922625, new View.OnClickListener() { // from class: com.x4d.archiver.ApkInstall.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ApkInstall.this.finish();
            }
        }), new LinearLayout.LayoutParams(Ui.dp(this, 48.0f), Ui.dp(this, 48.0f)));
        TextView textViewText = Ui.text(this, "X4D Installer", 18.0f, -922625, true);
        textViewText.setPadding(Ui.dp(this, 6.0f), 0, 0, 0);
        linearLayout2.addView(textViewText);
        linearLayout.addView(linearLayout2);
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        linearLayout3.setPadding(Ui.dp(this, 16.0f), 0, Ui.dp(this, 16.0f), Ui.dp(this, 16.0f));
        LinearLayout linearLayoutCard = card();
        linearLayoutCard.setGravity(1);
        this.icon = new ImageView(this);
        this.icon.setImageDrawable(new Ui.Glyph(9, -3629825));
        linearLayoutCard.addView(this.icon, new LinearLayout.LayoutParams(Ui.dp(this, 84.0f), Ui.dp(this, 84.0f)));
        this.appName = Ui.text(this, "", 21.0f, -922625, true);
        this.appName.setGravity(17);
        this.appName.setPadding(0, Ui.dp(this, 12.0f), 0, Ui.dp(this, 2.0f));
        linearLayoutCard.addView(this.appName);
        this.appId = Ui.text(this, "", 12.0f, -6516808, false);
        this.appId.setGravity(17);
        this.appId.setTextIsSelectable(true);
        linearLayoutCard.addView(this.appId);
        add(linearLayout3, linearLayoutCard);
        this.status = Ui.text(this, "", 14.0f, -15770, false);
        this.status.setGravity(17);
        this.status.setPadding(0, Ui.dp(this, 12.0f), 0, 0);
        linearLayout3.addView(this.status);
        this.details = card();
        this.details.setVisibility(8);
        add(linearLayout3, this.details);
        this.signing = card();
        this.signing.setVisibility(8);
        this.signTitle = Ui.text(this, "", 15.0f, -3629825, true);
        this.signText = Ui.text(this, "", 12.0f, -6516808, false);
        this.signText.setPadding(0, Ui.dp(this, 8.0f), 0, 0);
        this.signText.setTextIsSelectable(true);
        this.signing.addView(this.signTitle);
        this.signing.addView(this.signText);
        this.remove = pill("Uninstall", -13359793);
        this.remove.setVisibility(8);
        this.remove.setOnClickListener(new View.OnClickListener() { // from class: com.x4d.archiver.ApkInstall.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ApkInstall.this.confirmUninstall();
            }
        });
        add(linearLayout3, this.signing);
        this.permissions = card();
        this.permissions.setVisibility(8);
        this.permissionTitle = Ui.text(this, "", 15.0f, -3629825, true);
        this.permissionList = Ui.text(this, "", 13.0f, -6516808, false);
        this.permissionList.setVisibility(8);
        this.permissionList.setPadding(0, Ui.dp(this, 10.0f), 0, 0);
        this.permissions.addView(this.permissionTitle);
        this.permissions.addView(this.permissionList);
        this.permissions.setOnClickListener(new View.OnClickListener() { // from class: com.x4d.archiver.ApkInstall.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ApkInstall.this.permissionList.setVisibility(ApkInstall.this.permissionList.getVisibility() == 0 ? 8 : 0);
            }
        });
        add(linearLayout3, this.permissions);
        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(linearLayout3);
        linearLayout.addView(scrollView, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        LinearLayout linearLayout4 = new LinearLayout(this);
        linearLayout4.setPadding(Ui.dp(this, 16.0f), Ui.dp(this, 10.0f), Ui.dp(this, 16.0f), Ui.dp(this, 16.0f));
        TextView textViewPill = pill("Close", -13359793);
        textViewPill.setOnClickListener(new View.OnClickListener() { // from class: com.x4d.archiver.ApkInstall.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ApkInstall.this.finish();
            }
        });
        linearLayout4.addView(textViewPill, new LinearLayout.LayoutParams(0, Ui.dp(this, 52.0f), 1.0f));
        this.install = pill("Install", -6464272);
        enable(false);
        this.install.setOnClickListener(new View.OnClickListener() { // from class: com.x4d.archiver.ApkInstall.6
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ApkInstall.this.install();
            }
        });
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, Ui.dp(this, 52.0f), 1.4f);
        layoutParams.leftMargin = Ui.dp(this, 10.0f);
        linearLayout4.addView(this.install, layoutParams);
        this.open = pill("Open app", -6464272);
        this.open.setVisibility(8);
        this.open.setOnClickListener(new View.OnClickListener() { // from class: com.x4d.archiver.ApkInstall.7
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Intent launchIntentForPackage = ApkInstall.this.getPackageManager().getLaunchIntentForPackage(ApkInstall.this.pkg);
                if (launchIntentForPackage != null) {
                    ApkInstall.this.startActivity(launchIntentForPackage);
                }
            }
        });
        linearLayout4.addView(this.open, layoutParams);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, Ui.dp(this, 52.0f), 1.0f);
        layoutParams2.leftMargin = Ui.dp(this, 10.0f);
        linearLayout4.addView(this.remove, 1, layoutParams2);
        linearLayout.addView(linearLayout4);
        setContentView(linearLayout);
        this.status.setText("Reading package…");
        final Intent intent = getIntent();
        new Thread() { // from class: com.x4d.archiver.ApkInstall.8
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() {
                try {
                    ApkInstall.this.read(Opener.fetch(ApkInstall.this, intent));
                } catch (Exception e) {
                    ApkInstall.this.say("Cannot read this package: " + e.getMessage());
                }
            }
        }.start();
    }

    private LinearLayout card() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setBackground(Ui.box(this, -14740173, 22.0f));
        int iDp = Ui.dp(this, 18.0f);
        linearLayout.setPadding(iDp, iDp, iDp, iDp);
        return linearLayout;
    }

    private void add(LinearLayout linearLayout, View view) {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = Ui.dp(this, 12.0f);
        linearLayout.addView(view, layoutParams);
    }

    private TextView pill(String str, int i) {
        TextView textViewText = Ui.text(this, str, 15.0f, -922625, true);
        textViewText.setGravity(17);
        textViewText.setBackground(Ui.press(this, i, 26.0f));
        textViewText.setClickable(true);
        return textViewText;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void enable(boolean z) {
        this.install.setEnabled(z);
        this.install.setAlpha(z ? 1.0f : 0.4f);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void fact(String str, String str2) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setPadding(0, Ui.dp(this, 6.0f), 0, Ui.dp(this, 6.0f));
        linearLayout.addView(Ui.text(this, str, 13.0f, -6516808, false), new LinearLayout.LayoutParams(0, -2, 2.0f));
        TextView textViewText = Ui.text(this, str2, 13.0f, -922625, false);
        textViewText.setGravity(8388613);
        linearLayout.addView(textViewText, new LinearLayout.LayoutParams(0, -2, 3.0f));
        this.details.addView(linearLayout);
        if (str.equals("Installed")) {
            this.installedValue = textViewText;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void say(final String str) {
        runOnUiThread(new Runnable() { // from class: com.x4d.archiver.ApkInstall.9
            @Override // java.lang.Runnable
            public void run() {
                ApkInstall.this.status.setText(str);
            }
        });
    }

    private String engine(String... strArr) throws Exception {
        Run runZip = Run.zip(this, strArr);
        if (runZip.code != 0) {
            throw new Exception(runZip.out.trim());
        }
        return runZip.out;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void read(File file) throws Exception {
        if (!"apk".equals(Opener.ext(file.getName()))) {
            File file2 = new File(getCacheDir(), "splits");
            Opener.clear(file2);
            file2.mkdirs();
            engine("x", "-y", "-o" + file2.getPath(), "--", file.getPath());
            collect(file2);
            file = null;
        } else {
            this.parts.add(file);
        }
        ArrayList arrayList = new ArrayList();
        String[] strArr = Build.SUPPORTED_ABIS;
        for (File file3 : this.parts) {
            if (!has(engine("apkinfo", "--", file3.getPath()), "split")) {
                file = file3;
            }
            String lowerCase = file3.getName().toLowerCase();
            boolean z = !(lowerCase.contains("arm64_v8a") || lowerCase.contains("armeabi") || lowerCase.contains("x86"));
            for (String str : strArr) {
                if (lowerCase.contains(str.replace('-', '_') + ".apk")) {
                    z = true;
                }
            }
            if (z) {
                arrayList.add(file3);
            }
        }
        if (file == null) {
            throw new Exception("no base APK in this file");
        }
        this.parts.clear();
        this.parts.addAll(arrayList);
        describe(file, engine("apkinfo", "--", file.getPath()));
    }

    private static boolean has(String str, String str2) {
        return str.startsWith(new StringBuilder().append(str2).append("\t").toString()) || str.contains(new StringBuilder().append("\n").append(str2).append("\t").toString());
    }

    private void collect(File file) {
        File[] fileArrListFiles = file.listFiles();
        if (fileArrListFiles != null) {
            for (File file2 : fileArrListFiles) {
                if (file2.isDirectory()) {
                    collect(file2);
                } else if (file2.getName().toLowerCase().endsWith(".apk")) {
                    this.parts.add(file2);
                }
            }
        }
    }

    private void describe(File file, String str) throws Exception {
        String str2;
        String str3 = "";
        String str4 = "";
        String str5 = "";
        String str6 = "";
        StringBuilder sb = new StringBuilder();
        StringBuilder sb2 = new StringBuilder();
        boolean z = false;
        boolean z2 = false;
        String[] strArrSplit = str.split("\n");
        int length = strArrSplit.length;
        int i = 0;
        while (i < length) {
            String str7 = strArrSplit[i];
            int iIndexOf = str7.indexOf(9);
            if (iIndexOf < 0) {
                str2 = str6;
            } else {
                String strSubstring = str7.substring(0, iIndexOf);
                String strSubstring2 = str7.substring(iIndexOf + 1);
                if (strSubstring.equals("package")) {
                    this.pkg = strSubstring2;
                    str2 = str6;
                } else if (strSubstring.equals("versionName")) {
                    str2 = str6;
                    str3 = strSubstring2;
                } else if (strSubstring.equals("versionCode")) {
                    str2 = str6;
                    str4 = strSubstring2;
                } else if (strSubstring.equals("minSdk")) {
                    str2 = str6;
                    str5 = strSubstring2;
                } else if (strSubstring.equals("targetSdk")) {
                    str2 = strSubstring2;
                } else if (strSubstring.equals("permission")) {
                    sb2.append("\n• ").append(strSubstring2.replace("android.permission.", ""));
                    str2 = str6;
                } else {
                    if (strSubstring.equals("abi")) {
                        z = true;
                        sb.append(strSubstring2).append(' ');
                        for (String str8 : Build.SUPPORTED_ABIS) {
                            if (str8.equals(strSubstring2)) {
                                z2 = true;
                            }
                        }
                    }
                    str2 = str6;
                }
            }
            i++;
            str6 = str2;
        }
        if (this.pkg == null) {
            throw new Exception("no package name");
        }
        PackageManager packageManager = getPackageManager();
        final String strValueOf = this.pkg;
        final Drawable drawableLoadIcon = null;
        PackageInfo packageArchiveInfo = packageManager.getPackageArchiveInfo(file.getPath(), 0);
        if (packageArchiveInfo != null) {
            packageArchiveInfo.applicationInfo.sourceDir = file.getPath();
            packageArchiveInfo.applicationInfo.publicSourceDir = file.getPath();
            strValueOf = String.valueOf(packageArchiveInfo.applicationInfo.loadLabel(packageManager));
            drawableLoadIcon = packageArchiveInfo.applicationInfo.loadIcon(packageManager);
        }
        final String str9 = "";
        if (str5.matches("\\d+") && Integer.parseInt(str5) > Build.VERSION.SDK_INT) {
            str9 = "Needs a newer Android version (API " + str5 + ").";
        }
        if (z && !z2 && this.parts.size() == 1) {
            str9 = "Built for another processor: " + ((Object) sb);
        }
        long length2 = 0;
        Iterator<File> it = this.parts.iterator();
        while (it.hasNext()) {
            length2 += it.next().length();
        }
        final String[][] strArr = new String[5][];
        strArr[0] = new String[]{"Version", str3 + " (" + str4 + ")"};
        strArr[1] = new String[]{"Installed", ""};
        strArr[2] = new String[]{"Android API", str5 + " minimum, " + str6 + " target"};
        String[] strArr2 = new String[2];
        strArr2[0] = "Size";
        strArr2[1] = Formatter.formatFileSize(this, length2) + (this.parts.size() > 1 ? " in " + this.parts.size() + " parts" : "");
        strArr[3] = strArr2;
        String[] strArr3 = new String[2];
        strArr3[0] = "Processor";
        strArr3[1] = z ? sb.toString().trim() : "Any";
        strArr[4] = strArr3;
        final String strTrim = sb2.toString().trim();
        final Signers signersArchiveSigners = archiveSigners(file.getPath());
        final long j = str4.matches("\\d+") ? Long.parseLong(str4) : -1L;
        runOnUiThread(new Runnable() { // from class: com.x4d.archiver.ApkInstall.10
            @Override // java.lang.Runnable
            public void run() {
                ApkInstall.this.appName.setText(strValueOf);
                ApkInstall.this.appId.setText(ApkInstall.this.pkg);
                for (String[] strArr4 : strArr) {
                    ApkInstall.this.fact(strArr4[0], strArr4[1]);
                }
                ApkInstall.this.details.setVisibility(0);
                if (strTrim.length() > 0) {
                    ApkInstall.this.permissionTitle.setText("Permissions (" + strTrim.split("\n").length + ")  -  tap to show");
                    ApkInstall.this.permissionList.setText(strTrim);
                    ApkInstall.this.permissions.setVisibility(0);
                }
                ApkInstall.this.fresh = signersArchiveSigners;
                ApkInstall.this.newCode = j;
                ApkInstall.this.blocker = str9;
                ApkInstall.this.compare();
                if (drawableLoadIcon != null) {
                    ApkInstall.this.icon.setImageDrawable(drawableLoadIcon);
                }
                ApkInstall.this.enable(true);
            }
        });
    }

    private static long codeOf(PackageInfo packageInfo) {
        return Build.VERSION.SDK_INT >= 28 ? packageInfo.getLongVersionCode() : packageInfo.versionCode;
    }

    private static int signFlags() {
        return Build.VERSION.SDK_INT >= 28 ? 134217728 : 64;
    }

    private PackageInfo installedInfo() {
        try {
            return getPackageManager().getPackageInfo(this.pkg, signFlags());
        } catch (PackageManager.NameNotFoundException e) {
            return null;
        }
    }

    private Signers archiveSigners(String str) {
        PackageManager packageManager = getPackageManager();
        Signers signers = signers(packageManager.getPackageArchiveInfo(str, signFlags()));
        return signers.sha.isEmpty() ? signers(packageManager.getPackageArchiveInfo(str, 64)) : signers;
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r0v0, types: [com.x4d.archiver.ApkInstall$1] */
    /* JADX WARN: Type inference failed for: r0v1 */
    /* JADX WARN: Type inference failed for: r0v24 */
    /* JADX WARN: Type inference failed for: r0v25 */
    /* JADX WARN: Type inference failed for: r0v26 */
    /* JADX WARN: Type inference failed for: r0v5, types: [android.content.pm.Signature] */
    /* JADX WARN: Type inference failed for: r4v1 */
    /* JADX WARN: Type inference failed for: r4v2 */
    /* JADX WARN: Type inference failed for: r4v5 */
    private static Signers signers(PackageInfo packageInfo) {
        ?? r4;
        ?? apkContentsSigners = 0;
        apkContentsSigners = 0;
        Signers signers = new Signers();
        if (packageInfo == null) {
            return signers;
        }
        if (Build.VERSION.SDK_INT >= 28 && packageInfo.signingInfo != null) {
            signers.multiple = packageInfo.signingInfo.hasMultipleSigners();
            apkContentsSigners = signers.multiple ? packageInfo.signingInfo.getApkContentsSigners() : packageInfo.signingInfo.getSigningCertificateHistory();
        }
        if (apkContentsSigners == 0) {
            Signature[] signatureArr = packageInfo.signatures;
            signers.multiple = signatureArr != null && signatureArr.length > 1;
            r4 = signatureArr;
        } else {
            r4 = apkContentsSigners;
        }
        if (r4 == 0) {
            return signers;
        }
        try {
            for (?? r0 : r4) {
                StringBuilder sb = new StringBuilder();
                byte[] bArrDigest = MessageDigest.getInstance("SHA-256").digest(r0.toByteArray());
                for (byte b : bArrDigest) {
                    sb.append(String.format(Locale.US, "%02X", Integer.valueOf(b & 255)));
                }
                signers.sha.add(sb.toString());
            }
        } catch (NoSuchAlgorithmException e) {
            signers.sha.clear();
        }
        return signers;
    }

    private static boolean matches(Signers signers, Signers signers2) {
        return (signers.multiple || signers2.multiple) ? new HashSet(signers.sha).equals(new HashSet(signers2.sha)) : signers2.sha.contains(signers.sha.get(signers.sha.size() - 1));
    }

    private static String show(Signers signers) {
        if (signers.sha.isEmpty()) {
            return "unavailable";
        }
        if (!signers.multiple) {
            return signers.sha.get(signers.sha.size() - 1);
        }
        StringBuilder sb = new StringBuilder();
        Iterator<String> it = signers.sha.iterator();
        while (it.hasNext()) {
            sb.append(sb.length() > 0 ? "\n" : "").append(it.next());
        }
        return sb.toString();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:71:0x01b0  */
    public void compare() {
        boolean z;
        int i;
        String str;
        String str2;
        String str3;
        PackageInfo packageInfoInstalledInfo = installedInfo();
        this.seen = packageInfoInstalledInfo == null ? "" : String.valueOf(packageInfoInstalledInfo.lastUpdateTime);
        String str4 = "Install";
        String str5 = this.blocker;
        String str6 = "Signing certificate (not installed yet)";
        String str7 = "APK SHA-256\n" + show(this.fresh);
        if (this.installedValue != null) {
            this.installedValue.setText(packageInfoInstalledInfo == null ? "Not installed" : packageInfoInstalledInfo.versionName + " (" + codeOf(packageInfoInstalledInfo) + ")");
        }
        if (packageInfoInstalledInfo == null) {
            z = false;
            i = -3629825;
            str = str7;
        } else {
            long jCodeOf = codeOf(packageInfoInstalledInfo);
            Signers signers = signers(packageInfoInstalledInfo);
            boolean z2 = (signers.sha.isEmpty() || this.fresh.sha.isEmpty()) ? false : true;
            boolean z3 = z2 && matches(signers, this.fresh);
            boolean z4 = this.newCode >= 0 && this.newCode < jCodeOf;
            if (z4) {
                str2 = "Downgrade";
            } else {
                str2 = this.newCode == jCodeOf ? "Reinstall" : "Update";
            }
            str = str7 + "\n\nInstalled SHA-256\n" + show(signers);
            if (!z2) {
                str6 = "Could not check the signature";
                i = -3629825;
                str3 = str5;
            } else if (z3) {
                str6 = "✓ SHA-256 matches the installed app";
                i = -3629825;
                str3 = str5;
            } else {
                str6 = "✗ SHA-256 does not match";
                i = -15770;
                str3 = "Signed with a different key, so this will most likely not install over the existing app.";
            }
            if (z4 && (z3 || !z2)) {
                str3 = "Older than the installed version. Android will refuse a downgrade.";
            }
            boolean z5 = !this.pkg.equals(getPackageName()) && (packageInfoInstalledInfo.applicationInfo.flags & 1) == 0;
            if (z4 || (z2 && !z3)) {
                boolean z6 = (packageInfoInstalledInfo.applicationInfo.flags & 1) != 0;
                if (this.pkg.equals(getPackageName())) {
                    z = z5;
                    str5 = str3 + " X4D Archiver cannot replace itself by uninstalling here.";
                    str4 = str2;
                } else if (z6) {
                    z = z5;
                    str5 = str3 + " This is a system app and cannot be fully uninstalled.";
                    str4 = str2;
                } else {
                    z = z5;
                    str5 = str3;
                    str4 = str2;
                }
            } else {
                z = z5;
                str5 = str3;
                str4 = str2;
            }
        }
        this.signTitle.setText(str6);
        this.signTitle.setTextColor(i);
        this.signText.setText(str);
        this.signing.setVisibility(0);
        this.remove.setVisibility(z ? 0 : 8);
        this.install.setText(str4);
        this.status.setText(str5);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void confirmUninstall() {
        new AlertDialog.Builder(this, android.R.style.Theme.DeviceDefault.Dialog.Alert).setTitle("Uninstall existing app?").setMessage("This removes " + ((Object) this.appName.getText()) + " and deletes its data and settings on this phone. Back up anything you need first.").setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).setPositiveButton("Uninstall", new DialogInterface.OnClickListener() { // from class: com.x4d.archiver.ApkInstall.11
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                try {
                    ApkInstall.this.startActivity(new Intent("android.intent.action.DELETE", Uri.parse("package:" + ApkInstall.this.pkg)));
                } catch (Exception e) {
                    ApkInstall.this.status.setText("Cannot open the uninstaller: " + e.getMessage());
                }
            }
        }).show();
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        if (this.waiting && !this.done) {
            this.loader = Cascade.open(this, "Installing");
        }
        this.waiting = false;
        if (this.fresh != null && !this.busy && !this.done) {
            PackageInfo packageInfoInstalledInfo = installedInfo();
            if (!(packageInfoInstalledInfo == null ? "" : String.valueOf(packageInfoInstalledInfo.lastUpdateTime)).equals(this.seen)) {
                compare();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Type inference failed for: r2v2, types: [com.x4d.archiver.ApkInstall$12] */
    public void install() {
        if (!this.busy) {
            if (!getPackageManager().canRequestPackageInstalls()) {
                this.status.setText("Allow X4D Archiver to install apps, then come back and tap " + ((Object) this.install.getText()) + ".");
                startActivity(new Intent("android.settings.MANAGE_UNKNOWN_APP_SOURCES", Uri.parse("package:" + getPackageName())));
                return;
            }
            this.busy = true;
            enable(false);
            this.loader = Cascade.open(this, "Preparing");
            long length = 0;
            Iterator<File> it = this.parts.iterator();
            while (true) {
                long j = length;
                if (!it.hasNext()) {
                    final long jMax = Math.max(1L, j);
                    new Thread() { // from class: com.x4d.archiver.ApkInstall.12
                        @Override // java.lang.Thread, java.lang.Runnable
                        public void run() {
                            Exception e;
                            PackageInstaller.Session session = null;
                            try {
                                PackageInstaller packageInstaller = ApkInstall.this.getPackageManager().getPackageInstaller();
                                int iCreateSession = packageInstaller.createSession(new PackageInstaller.SessionParams(1));
                                PackageInstaller.Session sessionOpenSession = packageInstaller.openSession(iCreateSession);
                                long j2 = 0;
                                int i = -1;
                                try {
                                    byte[] bArr = new byte[65536];
                                    int i2 = 0;
                                    for (File file : ApkInstall.this.parts) {
                                        FileInputStream fileInputStream = new FileInputStream(file);
                                        int i3 = i2 + 1;
                                        OutputStream outputStreamOpenWrite = sessionOpenSession.openWrite("part" + i2, 0L, file.length());
                                        int i4 = i;
                                        long j3 = j2;
                                        while (true) {
                                            int i5 = fileInputStream.read(bArr);
                                            if (i5 > 0) {
                                                outputStreamOpenWrite.write(bArr, 0, i5);
                                                j3 += (long) i5;
                                                final int i6 = (int) ((100 * j3) / jMax);
                                                if (i6 != i4) {
                                                    ApkInstall.this.runOnUiThread(new Runnable() { // from class: com.x4d.archiver.ApkInstall.12.1
                                                        @Override // java.lang.Runnable
                                                        public void run() {
                                                            ApkInstall.this.loader.set("Copying " + i6 + "%");
                                                        }
                                                    });
                                                } else {
                                                    i6 = i4;
                                                }
                                                i4 = i6;
                                            }
                                        }
                                        sessionOpenSession.fsync(outputStreamOpenWrite);
                                        outputStreamOpenWrite.close();
                                        fileInputStream.close();
                                        i = i4;
                                        j2 = j3;
                                        i2 = i3;
                                    }
                                    sessionOpenSession.commit(PendingIntent.getBroadcast(ApkInstall.this, iCreateSession, new Intent(ApkInstall.this.result).setPackage(ApkInstall.this.getPackageName()), (Build.VERSION.SDK_INT >= 31 ? 33554432 : 0) | 134217728).getIntentSender());
                                    sessionOpenSession.close();
                                } catch (Exception e2) {
                                    e = e2;
                                    session = sessionOpenSession;
                                    if (session != null) {
                                        session.abandon();
                                    }
                                    ApkInstall.this.finished("Install failed: " + e.getMessage(), false);
                                }
                            } catch (Exception e3) {
                                e = e3;
                            }
                        }
                    }.start();
                    return;
                }
                length = it.next().length() + j;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void finished(final String str, final boolean z) {
        runOnUiThread(new Runnable() { // from class: com.x4d.archiver.ApkInstall.13
            @Override // java.lang.Runnable
            public void run() {
                ApkInstall.this.busy = false;
                ApkInstall.this.waiting = false;
                if (ApkInstall.this.loader != null) {
                    ApkInstall.this.loader.dismiss();
                }
                ApkInstall.this.done = z;
                if (z) {
                    ApkInstall.this.remove.setVisibility(8);
                }
                ApkInstall.this.status.setText(str);
                ApkInstall.this.enable(!z);
                if (z) {
                    ApkInstall.this.install.setVisibility(8);
                }
                if (z && ApkInstall.this.getPackageManager().getLaunchIntentForPackage(ApkInstall.this.pkg) != null) {
                    ApkInstall.this.open.setVisibility(0);
                }
            }
        });
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        unregisterReceiver(this.receiver);
        super.onDestroy();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void status(Intent intent) {
        int intExtra = intent.getIntExtra("android.content.pm.extra.STATUS", 1);
        if (intExtra == -1) {
            Intent intent2 = (Intent) intent.getParcelableExtra("android.intent.extra.INTENT");
            if (this.loader != null) {
                this.loader.dismiss();
            }
            this.waiting = true;
            if (intent2 != null) {
                startActivity(intent2);
            }
            this.busy = false;
            enable(true);
            this.status.setText("Confirm the install in the system dialog.");
            return;
        }
        if (intExtra == 0) {
            finished("Installed", true);
        } else {
            finished("Install failed: " + intent.getStringExtra("android.content.pm.extra.STATUS_MESSAGE"), false);
        }
    }
}
