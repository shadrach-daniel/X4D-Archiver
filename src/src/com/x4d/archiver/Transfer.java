package com.x4d.archiver;

import android.app.Activity;
import android.content.ComponentName;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.ConnectivityManager;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.net.RouteInfo;
import android.net.Uri;
import android.net.wifi.WifiManager;
import android.net.wifi.WifiNetworkSpecifier;
import android.nfc.NdefMessage;
import android.nfc.NdefRecord;
import android.nfc.NfcAdapter;
import android.nfc.Tag;
import android.nfc.cardemulation.CardEmulation;
import android.nfc.tech.IsoDep;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.NetworkInterface;
import java.net.ServerSocket;
import java.net.Socket;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes4.dex */
public class Transfer extends Activity {
    static final int MAGIC = 1479820338;
    static final int PORT = 8988;
    boolean asking;
    ProgressBar bar;
    LinearLayout box;
    volatile boolean busy;
    ConnectivityManager.NetworkCallback callback;
    volatile boolean dead;
    int generation;
    TextView hint;
    boolean noShell;
    Uri offered;
    volatile boolean openedByTap;
    ImageView qr;
    boolean quieted;
    LinearLayout results;
    boolean send;
    ServerSocket server;
    volatile String shellSsid;
    Socket sock;
    WifiManager.LocalOnlyHotspotReservation spot;
    TextView status;
    final Handler ui = new Handler(Looper.getMainLooper());
    boolean hotspot = true;
    final List<Uri> files = new ArrayList();
    final List<String> names = new ArrayList();
    final List<Long> sizes = new ArrayList();

    void connect(Uri uri) {
        Net.connect(this, uri);
    }

    void shellJoin(Uri uri, String str, String str2, String str3) {
        Net.shellJoin(this, uri, str, str2, str3);
    }

    @Override // android.app.Activity
    public void onCreate(Bundle bundle) {
        boolean z = true;
        super.onCreate(bundle);
        getWindow().addFlags(128);
        getWindow().setStatusBarColor(-16054256);
        getWindow().setNavigationBarColor(-16054256);
        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(-16054256);
        scrollView.setFitsSystemWindows(true);
        this.box = new LinearLayout(this);
        this.box.setOrientation(1);
        this.box.setPadding(dp(18.0f), dp(24.0f), dp(18.0f), dp(24.0f));
        scrollView.addView(this.box);
        setContentView(scrollView);
        ArrayList arrayList = new ArrayList(Arrays.asList("android.permission.ACCESS_FINE_LOCATION", "android.permission.ACCESS_COARSE_LOCATION"));
        if (Build.VERSION.SDK_INT >= 33) {
            arrayList.add("android.permission.NEARBY_WIFI_DEVICES");
        }
        if (checkSelfPermission((String) arrayList.get(0)) != 0 || (Build.VERSION.SDK_INT >= 33 && checkSelfPermission((String) arrayList.get(2)) != 0)) {
            z = false;
        }
        if (!z) {
            requestPermissions((String[]) arrayList.toArray(new String[0]), 2);
        }
        handle(getIntent(), z);
        if (bundle == null && this.send && this.files.isEmpty() && getIntent().getBooleanExtra("send", false)) {
            browse();
        }
    }

    @Override // android.app.Activity
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        if (i == 2 && this.send && !this.files.isEmpty()) {
            offer();
        }
    }

    @Override // android.app.Activity
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (Net.have(intent.getData())) {
            return;
        }
        if ("android.nfc.action.TECH_DISCOVERED".equals(intent.getAction())) {
            if (!this.busy && !this.asking && !this.send) {
                handle(intent, true);
                return;
            }
            return;
        }
        if (!this.busy && !this.asking && intent.getData() != null) {
            stop();
            this.send = false;
            receivePage();
            connect(intent.getData());
        }
    }

    void handle(Intent intent, boolean z) {
        String action = intent.getAction();
        if ("android.nfc.action.TECH_DISCOVERED".equals(action)) {
            this.send = false;
            this.openedByTap = true;
            receivePage();
            say("Keep the phones together…");
            Net.tech(this, intent);
            return;
        }
        if ("android.nfc.action.NDEF_DISCOVERED".equals(action)) {
            receivePage();
            if (intent.getData() != null) {
                connect(intent.getData());
                return;
            }
            return;
        }
        if ("android.intent.action.SEND".equals(action) || "android.intent.action.SEND_MULTIPLE".equals(action)) {
            this.send = true;
            ArrayList arrayList = new ArrayList();
            if ("android.intent.action.SEND_MULTIPLE".equals(action)) {
                ArrayList parcelableArrayListExtra = intent.getParcelableArrayListExtra("android.intent.extra.STREAM");
                if (parcelableArrayListExtra != null) {
                    arrayList.addAll(parcelableArrayListExtra);
                }
            } else {
                Uri uri = (Uri) intent.getParcelableExtra("android.intent.extra.STREAM");
                if (uri != null) {
                    arrayList.add(uri);
                }
            }
            load(arrayList);
            if (!this.files.isEmpty()) {
                if (z) {
                    offer();
                    return;
                }
                return;
            }
            header("Nothing to send", "Only files can be sent, not text or links.");
            return;
        }
        this.send = intent.getBooleanExtra("send", false);
        if (this.send) {
            pickPage();
        } else {
            receivePage();
        }
    }

    int dp(float f) {
        return (int) ((getResources().getDisplayMetrics().density * f) + 0.5f);
    }

    GradientDrawable round(int i, int i2, int i3) {
        GradientDrawable gradientDrawable = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{i, i2});
        gradientDrawable.setCornerRadius(dp(20.0f));
        if (i3 != 0) {
            gradientDrawable.setStroke(dp(1.0f), i3);
        }
        return gradientDrawable;
    }

    void add(View view, ViewGroup viewGroup) {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = dp(10.0f);
        viewGroup.addView(view, layoutParams);
    }

    LinearLayout card() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setGravity(1);
        linearLayout.setPadding(dp(16.0f), dp(10.0f), dp(16.0f), dp(16.0f));
        linearLayout.setBackground(round(-15265505, -15265505, 867396607));
        add(linearLayout, this.box);
        return linearLayout;
    }

    TextView text(ViewGroup viewGroup, String str, int i, int i2) {
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextSize(i);
        textView.setTextColor(i2);
        textView.setGravity(1);
        add(textView, viewGroup);
        return textView;
    }

    Button button(ViewGroup viewGroup, String str, boolean z, final Runnable runnable) {
        Button button = new Button(this);
        button.setText(str);
        button.setAllCaps(false);
        button.setTextSize(15.0f);
        button.setTextColor(-1);
        button.setStateListAnimator(null);
        button.setMinHeight(dp(52.0f));
        button.setBackground(z ? round(-7651841, -4174862, 0) : round(-14476752, -14476752, 1152609279));
        button.setOnClickListener(new View.OnClickListener() { // from class: com.x4d.archiver.Transfer.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                runnable.run();
            }
        });
        add(button, viewGroup);
        return button;
    }

    void header(String str, String str2) {
        this.box.removeAllViews();
        this.results = null;
        this.qr = null;
        text(this.box, str, 28, -923905).setTypeface(Typeface.DEFAULT_BOLD);
        text(this.box, str2, 14, -6452299);
    }

    void progressCard(String str) {
        LinearLayout linearLayoutCard = card();
        this.status = text(linearLayoutCard, str, 15, -1782529);
        ProgressBar progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        this.bar = progressBar;
        Clock.under(progressBar);
        this.bar.setMax(100);
        this.bar.setVisibility(8);
        add(this.bar, linearLayoutCard);
    }

    void say(final String str) {
        ShareProgress.said(this, str);
        Net.said(this, str);
        this.ui.post(new Runnable() { // from class: com.x4d.archiver.Transfer.2
            @Override // java.lang.Runnable
            public void run() {
                if (Transfer.this.status != null) {
                    Transfer.this.status.setText(str);
                }
            }
        });
    }

    void openButtons(List<Uri> list, List<String> list2) {
        if (this.results != null) {
            this.box.removeView(this.results);
        }
        this.results = new LinearLayout(this);
        this.results.setOrientation(1);
        add(this.results, this.box);
        int i = 0;
        while (true) {
            int i2 = i;
            if (i2 < list.size() && i2 < 30) {
                final Uri uri = list.get(i2);
                final String str = list2.get(i2);
                Art.lead(button(this.results, "Open " + str, true, new Runnable() { // from class: com.x4d.archiver.Transfer.3
                    @Override // java.lang.Runnable
                    public void run() {
                        Transfer.this.openFile(uri, str);
                    }
                }), 6, 1.1f);
                i = i2 + 1;
            } else {
                return;
            }
        }
    }

    void openFile(Uri uri, String str) {
        Intent intent = new Intent("android.intent.action.VIEW");
        intent.setDataAndType(uri, Files.mime(str));
        intent.addFlags(1);
        try {
            if (str.toLowerCase().endsWith(".apk")) {
                startActivity(intent);
            } else {
                startActivity(Intent.createChooser(intent, "Open with"));
            }
        } catch (Exception e) {
            Toast.makeText(this, "No app can open this file", 1).show();
        }
    }

    void quiet() {
        if (this.send && !this.quieted && !this.dead) {
            this.quieted = true;
            reader(true);
            if (this.status != null && !this.busy) {
                this.status.setText("The other phone got the details. NFC is paused.");
            }
            final Button button = button(this.box, "Allow another tap", false, new Runnable() { // from class: com.x4d.archiver.Transfer.4
                @Override // java.lang.Runnable
                public void run() {
                }
            });
            button.setOnClickListener(new View.OnClickListener() { // from class: com.x4d.archiver.Transfer.5
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    Transfer.this.quieted = false;
                    Tap.trace = "";
                    Transfer.this.reader(false);
                    Transfer.this.claim(true);
                    Transfer.this.box.removeView(button);
                    Transfer.this.status.setText("Waiting for the other phone");
                }
            });
        }
    }

    void pickPage() {
        header("X4D Share", "Choose what to send");
        Art.lead(button(this.box, "Choose files", true, new Runnable() { // from class: com.x4d.archiver.Transfer.6
            @Override // java.lang.Runnable
            public void run() {
                Transfer.this.browse();
            }
        }), 1, 1.5f);
    }

    void browse() {
        startActivityForResult(new Intent(this, (Class<?>) Pick.class), 1);
    }

    void choose(boolean z) {
        try {
            startActivityForResult((z ? new Intent("android.intent.action.GET_CONTENT").setType("image/*").putExtra("android.intent.extra.MIME_TYPES", new String[]{"image/*", "video/*"}) : new Intent("android.intent.action.OPEN_DOCUMENT").addCategory("android.intent.category.OPENABLE").setType("*/*")).putExtra("android.intent.extra.ALLOW_MULTIPLE", true), 1);
        } catch (Exception e) {
            Toast.makeText(this, "No app can pick that", 0).show();
        }
    }

    @Override // android.app.Activity
    protected void onActivityResult(int i, int i2, Intent intent) {
        if (i2 == -1 && intent != null) {
            if (i != 3) {
                ArrayList arrayList = new ArrayList();
                if (intent.getClipData() != null) {
                    for (int i3 = 0; i3 < intent.getClipData().getItemCount(); i3++) {
                        arrayList.add(intent.getClipData().getItemAt(i3).getUri());
                    }
                } else if (intent.getData() != null) {
                    arrayList.add(intent.getData());
                }
                load(arrayList);
                if (!this.files.isEmpty()) {
                    offer();
                    return;
                }
                return;
            }
            connect(Uri.parse(intent.getStringExtra("qr")));
        }
    }

    void load(List<Uri> list) {
        String string;
        long j;
        this.files.clear();
        this.names.clear();
        this.sizes.clear();
        for (Uri uri : list) {
            if (uri != null && "content".equals(uri.getScheme())) {
                String strValueOf = String.valueOf(uri.getPath());
                if (!"com.x4d.archiver.files".equals(uri.getAuthority()) || (!strValueOf.contains("..") && !strValueOf.startsWith("/data/"))) {
                    try {
                        Cursor cursorQuery = getContentResolver().query(uri, null, null, null, null);
                        if (cursorQuery != null) {
                            if (cursorQuery.moveToFirst()) {
                                int columnIndex = cursorQuery.getColumnIndex("_display_name");
                                int columnIndex2 = cursorQuery.getColumnIndex("_size");
                                string = (columnIndex < 0 || cursorQuery.isNull(columnIndex)) ? "file" : cursorQuery.getString(columnIndex);
                                j = (columnIndex2 < 0 || cursorQuery.isNull(columnIndex2)) ? -1L : cursorQuery.getLong(columnIndex2);
                            } else {
                                string = "file";
                                j = -1;
                            }
                            cursorQuery.close();
                        } else {
                            string = "file";
                            j = -1;
                        }
                        if (j >= 0) {
                            this.files.add(uri);
                            this.names.add(string);
                            this.sizes.add(Long.valueOf(j));
                        } else {
                            Toast.makeText(this, "Skipped, size unknown: " + string, 1).show();
                        }
                    } catch (Exception e) {
                        Toast.makeText(this, "Cannot read a file", 1).show();
                    }
                }
            }
        }
    }

    /* JADX WARN: Unreachable blocks removed: 4, instructions: 13 */
    /*  JADX ERROR: NullPointerException in pass: BlockProcessor
        java.lang.NullPointerException: Cannot invoke "jadx.core.dex.nodes.BlockNode.getPredecessors()" because "to" is null
        	at jadx.core.dex.visitors.blocks.BlockSplitter.removeConnection(BlockSplitter.java:166)
        	at jadx.core.dex.visitors.blocks.BlockExceptionHandler.removeExcHandler(BlockExceptionHandler.java:325)
        	at jadx.core.dex.visitors.blocks.BlockExceptionHandler.lambda$prepareTryBlocks$2(BlockExceptionHandler.java:208)
        	at java.base/java.util.ArrayList.forEach(ArrayList.java:1596)
        	at jadx.core.dex.visitors.blocks.BlockExceptionHandler.prepareTryBlocks(BlockExceptionHandler.java:208)
        	at jadx.core.dex.visitors.blocks.BlockExceptionHandler.process(BlockExceptionHandler.java:61)
        	at jadx.core.dex.visitors.blocks.BlockProcessor.independentBlockTreeMod(BlockProcessor.java:422)
        	at jadx.core.dex.visitors.blocks.BlockProcessor.processBlocksTree(BlockProcessor.java:57)
        	at jadx.core.dex.visitors.blocks.BlockProcessor.visit(BlockProcessor.java:50)
        */
    void offer() {
        /*
            Method dump skipped, instruction units count: 325
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.x4d.archiver.Transfer.offer():void");
    }

    /* JADX WARN: Type inference failed for: r1v13, types: [com.x4d.archiver.Transfer$10] */
    void serve(String str, String str2) {
        final String hexString = Long.toHexString(new SecureRandom().nextLong());
        String hostAddress = "";
        StringBuilder sb = new StringBuilder();
        try {
            for (NetworkInterface networkInterface : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (networkInterface.getName().startsWith("wlan") || networkInterface.getName().startsWith("ap") || networkInterface.getName().startsWith("swlan")) {
                    for (InetAddress inetAddress : Collections.list(networkInterface.getInetAddresses())) {
                        if ((inetAddress instanceof Inet4Address) && inetAddress.isSiteLocalAddress()) {
                            if (sb.length() > 0) {
                                sb.append(',');
                            }
                            sb.append(inetAddress.getHostAddress());
                        }
                        hostAddress = (hostAddress.length() == 0 && (inetAddress instanceof Inet4Address) && inetAddress.isSiteLocalAddress()) ? inetAddress.getHostAddress() : hostAddress;
                    }
                }
            }
            this.server = new ServerSocket(PORT);
            if (this.hotspot || hostAddress.length() != 0) {
                Uri.Builder builderAppendQueryParameter = new Uri.Builder().scheme("x4dshare").authority("g").appendQueryParameter("s", str).appendQueryParameter("p", str2).appendQueryParameter("k", hexString);
                if (this.hotspot) {
                    hostAddress = "";
                }
                builderAppendQueryParameter.appendQueryParameter("h", hostAddress);
                if (!this.hotspot) {
                    builderAppendQueryParameter.appendQueryParameter("a", sb.toString());
                }
                Iterator<Long> it = this.sizes.iterator();
                long jLongValue = 0;
                while (it.hasNext()) {
                    jLongValue = it.next().longValue() + jLongValue;
                }
                String str3 = this.names.isEmpty() ? "file" : this.names.get(0);
                if (str3.length() > 40) {
                    str3 = str3.substring(0, 37) + "...";
                }
                builderAppendQueryParameter.appendQueryParameter("n", String.valueOf(this.files.size()));
                builderAppendQueryParameter.appendQueryParameter("z", String.valueOf(jLongValue));
                builderAppendQueryParameter.appendQueryParameter("f", str3);
                String string = builderAppendQueryParameter.build().toString();
                showQr(string);
                Tap.ndef = new NdefMessage(new NdefRecord[]{NdefRecord.createUri(string), NdefRecord.createApplicationRecord(getPackageName())}).toByteArray();
                NfcAdapter defaultAdapter = NfcAdapter.getDefaultAdapter(this);
                this.hint.setText((defaultAdapter == null || !defaultAdapter.isEnabled()) ? "NFC is off or missing: scan this code" : "On the other phone open Receive, then tap the backs or scan");
                Tap.trace = "";
                Tap.seen = new Runnable() { // from class: com.x4d.archiver.Transfer.9
                    @Override // java.lang.Runnable
                    public void run() {
                        if (Tap.trace.contains("EE0000")) {
                            Tap.trace = "";
                            Transfer.this.quiet();
                        } else if (!Transfer.this.quieted) {
                            if (Tap.trace.length() > 100) {
                                Tap.trace = "";
                            }
                            if (!Transfer.this.busy) {
                                Transfer.this.status.setText("Tap detected\nNFC log: " + Tap.trace);
                            }
                        }
                    }
                };
                claim(true);
                Nfc.update(this);
                if (defaultAdapter != null) {
                    try {
                        if (defaultAdapter.isEnabled() && !CardEmulation.getInstance(defaultAdapter).isDefaultServiceForAid(new ComponentName(this, (Class<?>) Tap.class), "F0583444534852")) {
                            this.hint.setText("Another app or the SIM may be answering NFC taps. Scanning the code still works.");
                        }
                    } catch (Exception e) {
                    }
                }
                final ServerSocket serverSocket = this.server;
                new Thread() { // from class: com.x4d.archiver.Transfer.10
                    @Override // java.lang.Thread, java.lang.Runnable
                    public void run() {
                        while (!Transfer.this.dead && !serverSocket.isClosed()) {
                            try {
                                Socket socketAccept = serverSocket.accept();
                                Transfer.this.sock = socketAccept;
                                try {
                                    socketAccept.setSoTimeout(30000);
                                    DataInputStream dataInputStream = new DataInputStream(socketAccept.getInputStream());
                                    DataOutputStream dataOutputStream = new DataOutputStream(new BufferedOutputStream(socketAccept.getOutputStream()));
                                    if (dataInputStream.readInt() == Transfer.MAGIC && dataInputStream.readUTF().equals(hexString)) {
                                        Transfer.this.busy = true;
                                        Transfer.this.ui.post(new Runnable() { // from class: com.x4d.archiver.Transfer.10.1
                                            @Override // java.lang.Runnable
                                            public void run() {
                                                Transfer.this.quiet();
                                            }
                                        });
                                        dataOutputStream.writeInt(Transfer.this.files.size());
                                        for (int i = 0; i < Transfer.this.files.size(); i++) {
                                            dataOutputStream.writeUTF(Transfer.this.names.get(i));
                                            dataOutputStream.writeLong(Transfer.this.sizes.get(i).longValue());
                                            InputStream inputStreamOpenInputStream = Transfer.this.getContentResolver().openInputStream(Transfer.this.files.get(i));
                                            try {
                                                Transfer.this.copy(inputStreamOpenInputStream, dataOutputStream, Transfer.this.sizes.get(i).longValue(), Transfer.this.names.get(i));
                                                inputStreamOpenInputStream.close();
                                            } catch (Throwable th) {
                                                inputStreamOpenInputStream.close();
                                                throw th;
                                            }
                                        }
                                        dataOutputStream.flush();
                                        Transfer.this.say(dataInputStream.readBoolean() ? "Sent " + Transfer.this.files.size() + " file(s)" : "The other phone did not confirm");
                                        Transfer.this.busy = false;
                                        socketAccept.close();
                                    } else {
                                        Transfer.this.busy = false;
                                        socketAccept.close();
                                    }
                                } catch (Throwable th2) {
                                    Transfer.this.busy = false;
                                    socketAccept.close();
                                    throw th2;
                                }
                            } catch (IOException e2) {
                                if (!Transfer.this.dead && !serverSocket.isClosed()) {
                                    Transfer.this.say("Failed: " + e2.getMessage());
                                }
                            }
                        }
                    }
                }.start();
                return;
            }
            this.hint.setText("This phone is not on Wi-Fi.");
        } catch (IOException e2) {
            this.hint.setText("Cannot start: " + e2.getMessage());
        }
    }

    void showQr(String str) {
        try {
            BitMatrix bitMatrixEncode = new QRCodeWriter().encode(str, BarcodeFormat.QR_CODE, 480, 480);
            int[] iArr = new int[230400];
            for (int i = 0; i < 480; i++) {
                for (int i2 = 0; i2 < 480; i2++) {
                    iArr[(i * 480) + i2] = bitMatrixEncode.get(i2, i) ? -15464161 : -1;
                }
            }
            this.qr.setImageBitmap(Bitmap.createBitmap(iArr, 480, 480, Bitmap.Config.ARGB_8888));
        } catch (Exception e) {
            this.hint.setText("Cannot draw the code");
        }
    }

    void receivePage() {
        ShareProgress.ask(this);
        header("Receive files", "Tap the sender's phone, or scan its code");
        button(this.box, "Scan QR code", true, new Runnable() { // from class: com.x4d.archiver.Transfer.11
            @Override // java.lang.Runnable
            public void run() {
                if (!Transfer.this.busy) {
                    Transfer.this.startActivityForResult(new Intent(Transfer.this, (Class<?>) Scan.class), 3);
                }
            }
        });
        progressCard("Waiting for a tap or a scan");
        text(this.box, "Saved to Download/X4D Transfer", 13, -6452299);
    }

    /* JADX INFO: renamed from: com.x4d.archiver.Transfer$13, reason: invalid class name */
    class AnonymousClass13 implements DialogInterface.OnClickListener {
        final /* synthetic */ Uri val$uri;

        AnonymousClass13(Uri uri) {
            this.val$uri = uri;
        }

        @Override // android.content.DialogInterface.OnClickListener
        public void onClick(DialogInterface dialogInterface, int i) {
            Transfer.this.asking = false;
            Transfer.this.noShell = false;
            Transfer.this.offered = this.val$uri;
            Transfer.this.join(this.val$uri);
        }
    }

    /* JADX INFO: renamed from: com.x4d.archiver.Transfer$12, reason: invalid class name */
    class AnonymousClass12 implements DialogInterface.OnClickListener {
        AnonymousClass12() {
        }

        @Override // android.content.DialogInterface.OnClickListener
        public void onClick(DialogInterface dialogInterface, int i) {
            Transfer.this.asking = false;
            Transfer.this.say("Declined. Waiting for a tap or a scan.");
        }
    }

    /* JADX INFO: renamed from: com.x4d.archiver.Transfer$14, reason: invalid class name */
    class AnonymousClass14 extends Thread {
        final /* synthetic */ String val$key;
        final /* synthetic */ String val$pass;
        final /* synthetic */ String val$ssid;
        final /* synthetic */ Uri val$uri;

        AnonymousClass14(String str, String str2, String str3, Uri uri) {
            this.val$ssid = str;
            this.val$pass = str2;
            this.val$key = str3;
            this.val$uri = uri;
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
            boolean z;
            try {
                if (!Adb.ready() && Adb.mode(Transfer.this) != 0) {
                    Adb.connect(Transfer.this);
                }
                if (Adb.ready()) {
                    ((WifiManager) Transfer.this.getApplicationContext().getSystemService("wifi")).setWifiEnabled(true);
                    Run runShell = Adb.shell(Transfer.this, "cmd wifi connect-network " + Adb.quote(this.val$ssid) + " wpa2 " + Adb.quote(this.val$pass));
                    String lowerCase = runShell.out.toLowerCase();
                    z = (runShell.code != 0 || lowerCase.contains("exception") || lowerCase.contains("unknown command") || lowerCase.contains("error")) ? false : true;
                } else {
                    z = false;
                }
            } catch (Exception e) {
                z = false;
            }
            if (z) {
                Transfer.this.shellSsid = this.val$ssid;
                Transfer.this.download(null, this.val$key, null);
            } else {
                Transfer.this.ui.post(new Runnable() { // from class: com.x4d.archiver.Transfer.14.1
                    @Override // java.lang.Runnable
                    public void run() {
                        Transfer.this.noShell = true;
                        Transfer.this.busy = false;
                        Transfer.this.join(AnonymousClass14.this.val$uri);
                    }
                });
            }
        }
    }

    void forget() {
        String str = this.shellSsid;
        if (str != null) {
            this.shellSsid = null;
            try {
                Run runShell = Adb.shell(this, "cmd wifi list-networks");
                if (runShell.code != 0 && Adb.connect(this)) {
                    runShell = Adb.shell(this, "cmd wifi list-networks");
                }
                for (String str2 : runShell.out.split("\n")) {
                    String[] strArrSplit = str2.trim().split("\\s+");
                    if (strArrSplit.length > 1 && strArrSplit[0].matches("[0-9]+") && str2.contains(str)) {
                        Adb.shell(this, "cmd wifi forget-network " + strArrSplit[0]);
                    }
                }
            } catch (Exception e) {
            }
        }
        AutoReceive.restore(this);
    }

    String gateways() {
        StringBuilder sb = new StringBuilder();
        ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService("connectivity");
        for (Network network : connectivityManager.getAllNetworks()) {
            NetworkCapabilities networkCapabilities = connectivityManager.getNetworkCapabilities(network);
            LinkProperties linkProperties = connectivityManager.getLinkProperties(network);
            if (networkCapabilities != null && linkProperties != null && networkCapabilities.hasTransport(1)) {
                Inet4Address dhcpServerAddress = Build.VERSION.SDK_INT >= 30 ? linkProperties.getDhcpServerAddress() : null;
                if (dhcpServerAddress != null) {
                    sb.append(dhcpServerAddress.getHostAddress()).append(',');
                }
                for (RouteInfo routeInfo : linkProperties.getRoutes()) {
                    if ((routeInfo.getGateway() instanceof Inet4Address) && !routeInfo.getGateway().isAnyLocalAddress()) {
                        sb.append(routeInfo.getGateway().getHostAddress()).append(',');
                    }
                }
            }
        }
        return sb.toString();
    }

    void join(Uri uri) {
        if (!this.busy && uri != null && "x4dshare".equals(uri.getScheme())) {
            String queryParameter = uri.getQueryParameter("s");
            String queryParameter2 = uri.getQueryParameter("p");
            final String queryParameter3 = uri.getQueryParameter("k");
            String queryParameter4 = uri.getQueryParameter("h");
            if (queryParameter != null && queryParameter2 != null && queryParameter3 != null && queryParameter4 != null) {
                this.busy = true;
                if (queryParameter.length() != 0) {
                    if (!this.noShell && ShareSettings.auto(this)) {
                        shellJoin(uri, queryParameter, queryParameter2, queryParameter3);
                        return;
                    }
                    if (Build.VERSION.SDK_INT >= 29) {
                        try {
                            ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService("connectivity");
                            if (this.callback != null) {
                                connectivityManager.unregisterNetworkCallback(this.callback);
                                this.callback = null;
                            }
                            NetworkRequest networkRequestBuild = new NetworkRequest.Builder().addTransportType(1).removeCapability(12).setNetworkSpecifier(new WifiNetworkSpecifier.Builder().setSsid(queryParameter).setWpa2Passphrase(queryParameter2).build()).build();
                            say("Joining the sender's hotspot…\nTap Connect if Android asks.");
                            this.callback = new ConnectivityManager.NetworkCallback() { // from class: com.x4d.archiver.Transfer.15
                                boolean started;

                                @Override // android.net.ConnectivityManager.NetworkCallback
                                public void onLinkPropertiesChanged(Network network, LinkProperties linkProperties) {
                                    InetAddress inetAddress;
                                    if (!this.started) {
                                        InetAddress dhcpServerAddress = Build.VERSION.SDK_INT >= 30 ? linkProperties.getDhcpServerAddress() : null;
                                        Iterator<RouteInfo> it = linkProperties.getRoutes().iterator();
                                        while (true) {
                                            inetAddress = dhcpServerAddress;
                                            if (!it.hasNext()) {
                                                break;
                                            }
                                            RouteInfo next = it.next();
                                            dhcpServerAddress = (inetAddress == null && (next.getGateway() instanceof Inet4Address) && !next.getGateway().isAnyLocalAddress()) ? next.getGateway() : inetAddress;
                                        }
                                        if (inetAddress != null) {
                                            this.started = true;
                                            Transfer.this.download(inetAddress.getHostAddress(), queryParameter3, network);
                                        }
                                    }
                                }

                                @Override // android.net.ConnectivityManager.NetworkCallback
                                public void onUnavailable() {
                                    Transfer.this.busy = false;
                                    Transfer.this.say("Could not join the hotspot. Scan the QR code, or press Allow another tap on the sender.");
                                }
                            };
                            connectivityManager.requestNetwork(networkRequestBuild, this.callback, 60000);
                            return;
                        } catch (Exception e) {
                            this.busy = false;
                            say("Cannot join: " + e.getMessage());
                            return;
                        }
                    }
                    this.busy = false;
                    say("Join \"" + queryParameter + "\" in Wi-Fi settings, password " + queryParameter2 + ", then scan again.");
                    return;
                }
                String queryParameter5 = uri.getQueryParameter("a");
                if (queryParameter5 == null || queryParameter5.length() <= 0) {
                    queryParameter5 = queryParameter4;
                }
                download(queryParameter5, queryParameter3, null);
            }
        }
    }

    Socket open(String str, Network network) throws IOException {
        int i = str == null ? 8 : 3;
        for (int i2 = 0; i2 < i && !this.dead; i2++) {
            String strGateways = str == null ? gateways() : str;
            ArrayList<Network> arrayList = new ArrayList();
            if (network != null) {
                arrayList.add(network);
            } else {
                ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService("connectivity");
                for (Network network2 : connectivityManager.getAllNetworks()) {
                    NetworkCapabilities networkCapabilities = connectivityManager.getNetworkCapabilities(network2);
                    if (networkCapabilities != null && networkCapabilities.hasTransport(1)) {
                        arrayList.add(network2);
                    }
                }
                arrayList.add(null);
            }
            String[] strArrSplit = strGateways.split(",");
            for (String str2 : strArrSplit) {
                if (str2.length() != 0) {
                    for (Network network3 : arrayList) {
                        Socket socket = new Socket();
                        this.sock = socket;
                        if (network3 != null) {
                            try {
                                network3.bindSocket(socket);
                            } catch (IOException e) {
                                try {
                                    socket.close();
                                } catch (IOException e2) {
                                }
                            }
                        }
                        socket.connect(new InetSocketAddress(str2, PORT), 3000);
                        return socket;
                    }
                }
            }
            try {
                Thread.sleep(700L);
            } catch (InterruptedException e3) {
            }
        }
        if (network != null) {
            throw new IOException("Joined the hotspot but the sender did not answer. Keep its share screen open and scan the QR code.");
        }
        throw new IOException("The phones are not on the same network. On the sender tap \"Use hotspot instead\", then scan the QR code.");
    }

    /* JADX WARN: Type inference failed for: r0v0, types: [com.x4d.archiver.Transfer$16] */
    void download(final String str, final String str2, final Network network) {
        new Thread() { // from class: com.x4d.archiver.Transfer.16
            boolean fallBack;

            @Override // java.lang.Thread, java.lang.Runnable
            public void run() {
                try {
                    try {
                        Transfer.this.say("Connecting…");
                        try {
                            Socket socketOpen = Transfer.this.open(str, network);
                            socketOpen.setSoTimeout(30000);
                            DataOutputStream dataOutputStream = new DataOutputStream(socketOpen.getOutputStream());
                            DataInputStream dataInputStream = new DataInputStream(new BufferedInputStream(socketOpen.getInputStream()));
                            dataOutputStream.writeInt(Transfer.MAGIC);
                            dataOutputStream.writeUTF(str2);
                            dataOutputStream.flush();
                            File file = new File(Environment.getExternalStorageDirectory(), "Download/X4D Transfer");
                            if (!file.isDirectory() && !file.mkdirs()) {
                                throw new IOException("Allow all files access for X4D Archiver");
                            }
                            int i = dataInputStream.readInt();
                            final ArrayList arrayList = new ArrayList();
                            final ArrayList arrayList2 = new ArrayList();
                            for (int i2 = 0; i2 < i; i2++) {
                                String name = new File(dataInputStream.readUTF()).getName();
                                long j = dataInputStream.readLong();
                                if (name.length() == 0 || name.equals(".") || name.equals("..")) {
                                    name = "file";
                                }
                                int i3 = 2;
                                File file2 = new File(file, name);
                                while (file2.exists()) {
                                    File file3 = new File(file, "(" + i3 + ") " + name);
                                    i3++;
                                    file2 = file3;
                                }
                                File fileCreateTempFile = File.createTempFile("x4d", ".part", file);
                                FileOutputStream fileOutputStream = new FileOutputStream(fileCreateTempFile);
                                try {
                                    Transfer.this.copy(dataInputStream, fileOutputStream, j, name);
                                    fileOutputStream.close();
                                    if (!fileCreateTempFile.renameTo(file2)) {
                                        throw new IOException("Cannot save " + name);
                                    }
                                    fileOutputStream.close();
                                    fileCreateTempFile.delete();
                                    arrayList.add(Files.uri(file2));
                                    arrayList2.add(file2.getName());
                                    Transfer.this.ui.post(new Runnable() { // from class: com.x4d.archiver.Transfer.16.1
                                        @Override // java.lang.Runnable
                                        public void run() {
                                            Transfer.this.openButtons(new ArrayList(arrayList), new ArrayList(arrayList2));
                                        }
                                    });
                                } catch (Throwable th) {
                                    fileOutputStream.close();
                                    fileCreateTempFile.delete();
                                    throw th;
                                }
                            }
                            dataOutputStream.writeBoolean(true);
                            dataOutputStream.flush();
                            Transfer.this.say("Received " + i + " file(s)");
                            try {
                                Transfer.this.sock.close();
                            } catch (Exception e) {
                            }
                            Transfer.this.forget();
                            Transfer.this.busy = false;
                            if (this.fallBack) {
                                Transfer.this.ui.post(new Runnable() { // from class: com.x4d.archiver.Transfer.16.2
                                    @Override // java.lang.Runnable
                                    public void run() {
                                        ShareProgress.lost(Transfer.this);
                                        Transfer.this.noShell = true;
                                        Transfer.this.join(Transfer.this.offered);
                                    }
                                });
                            }
                        } catch (IOException e2) {
                            if (str != null) {
                                throw e2;
                            }
                            this.fallBack = true;
                            try {
                                Transfer.this.sock.close();
                            } catch (Exception e3) {
                            }
                            Transfer.this.forget();
                            Transfer.this.busy = false;
                            if (this.fallBack) {
                                Transfer.this.ui.post(new Runnable() { // from class: com.x4d.archiver.Transfer.16.2
                                    @Override // java.lang.Runnable
                                    public void run() {
                                        ShareProgress.lost(Transfer.this);
                                        Transfer.this.noShell = true;
                                        Transfer.this.join(Transfer.this.offered);
                                    }
                                });
                            }
                        }
                    } catch (Exception e4) {
                        Transfer.this.say("Failed: " + e4.getMessage());
                        try {
                            Transfer.this.sock.close();
                        } catch (Exception e5) {
                        }
                        Transfer.this.forget();
                        Transfer.this.busy = false;
                        if (this.fallBack) {
                            Transfer.this.ui.post(new Runnable() { // from class: com.x4d.archiver.Transfer.16.2
                                @Override // java.lang.Runnable
                                public void run() {
                                    ShareProgress.lost(Transfer.this);
                                    Transfer.this.noShell = true;
                                    Transfer.this.join(Transfer.this.offered);
                                }
                            });
                        }
                    }
                } catch (Throwable th2) {
                    try {
                        Transfer.this.sock.close();
                    } catch (Exception e6) {
                    }
                    Transfer.this.forget();
                    Transfer.this.busy = false;
                    if (!this.fallBack) {
                        throw th2;
                    }
                    Transfer.this.ui.post(new Runnable() { // from class: com.x4d.archiver.Transfer.16.2
                        @Override // java.lang.Runnable
                        public void run() {
                            ShareProgress.lost(Transfer.this);
                            Transfer.this.noShell = true;
                            Transfer.this.join(Transfer.this.offered);
                        }
                    });
                    throw th2;
                }
            }
        }.start();
    }

    void copy(InputStream inputStream, OutputStream outputStream, long j, String str) throws IOException {
        byte[] bArr = new byte[262144];
        long j2 = 0;
        long jCurrentTimeMillis = 0;
        while (j2 < j) {
            int i = inputStream.read(bArr, 0, (int) Math.min(bArr.length, j - j2));
            if (i < 0) {
                throw new IOException("Connection lost");
            }
            outputStream.write(bArr, 0, i);
            j2 += (long) i;
            if (j2 == j || System.currentTimeMillis() - jCurrentTimeMillis > 250) {
                jCurrentTimeMillis = System.currentTimeMillis();
                final int i2 = (int) ((100 * j2) / j);
                final String str2 = str + "\n" + i2 + "%  ·  " + (j2 >> 20) + " / " + (j >> 20) + " MB";
                this.ui.post(new Runnable() { // from class: com.x4d.archiver.Transfer.17
                    @Override // java.lang.Runnable
                    public void run() {
                        Transfer.this.status.setText(str2);
                        Transfer.this.bar.setVisibility(0);
                        Transfer.this.bar.setProgress(i2);
                        ShareProgress.update(Transfer.this, str2, i2);
                    }
                });
            }
        }
    }

    void claim(boolean z) {
        try {
            NfcAdapter defaultAdapter = NfcAdapter.getDefaultAdapter(this);
            if (defaultAdapter != null) {
                CardEmulation cardEmulation = CardEmulation.getInstance(defaultAdapter);
                if (z) {
                    cardEmulation.setPreferredService(this, new ComponentName(this, (Class<?>) Tap.class));
                } else {
                    cardEmulation.unsetPreferredService(this);
                }
            }
        } catch (Exception e) {
        }
    }

    void reader(boolean z) {
        try {
            NfcAdapter defaultAdapter = NfcAdapter.getDefaultAdapter(this);
            if (defaultAdapter != null) {
                if (!z) {
                    defaultAdapter.disableReaderMode(this);
                    Nfc.reader(this, z);
                } else {
                    Nfc.reader(this, z);
                    defaultAdapter.enableReaderMode(this, new NfcAdapter.ReaderCallback() { // from class: com.x4d.archiver.Transfer.18
                        @Override // android.nfc.NfcAdapter.ReaderCallback
                        public void onTagDiscovered(Tag tag) {
                            Transfer.this.tapped(tag);
                        }
                    }, 131, null);
                }
            }
        } catch (Exception e) {
        }
    }

    static byte[] apdu(IsoDep isoDep, int... iArr) throws IOException {
        byte[] bArr = new byte[iArr.length];
        for (int i = 0; i < iArr.length; i++) {
            bArr[i] = (byte) iArr[i];
        }
        return isoDep.transceive(bArr);
    }

    static boolean ok(byte[] bArr) {
        return bArr.length >= 2 && (bArr[bArr.length + (-2)] & 255) == 144 && bArr[bArr.length + (-1)] == 0;
    }

    static String code(byte[] bArr) {
        return bArr.length < 2 ? "none" : String.format("%02X%02X", Integer.valueOf(bArr[bArr.length - 2] & 255), Integer.valueOf(bArr[bArr.length - 1] & 255));
    }

    static Uri fetch(IsoDep isoDep) throws IOException {
        byte[] bArrApdu = apdu(isoDep, 0, 164, 4, 0, 7, 240, 88, 52, 68, 83, 72, 82, 0);
        if (!ok(bArrApdu)) {
            bArrApdu = apdu(isoDep, 0, 164, 4, 0, 7, 210, 118, 0, 0, 133, 1, 1, 0);
        }
        if (!ok(bArrApdu)) {
            throw new IOException("X4D did not answer, code " + code(bArrApdu));
        }
        byte[] bArrApdu2 = apdu(isoDep, 0, 164, 0, 12, 2, 225, 4);
        if (!ok(bArrApdu2)) {
            throw new IOException("sender has nothing ready, code " + code(bArrApdu2));
        }
        byte[] bArrApdu3 = apdu(isoDep, 0, 176, 0, 0, 2);
        if (!ok(bArrApdu3) || bArrApdu3.length < 4) {
            throw new IOException("bad reply, code " + code(bArrApdu3));
        }
        int i = ((bArrApdu3[0] & 255) << 8) | (bArrApdu3[1] & 255);
        if (i < 1 || i > 4096) {
            throw new IOException("bad length " + i);
        }
        byte[] bArr = new byte[i];
        int i2 = 0;
        while (i2 < i) {
            int i3 = i2 + 2;
            byte[] bArrApdu4 = apdu(isoDep, 0, 176, i3 >> 8, i3 & 255, Math.min(200, i - i2));
            if (!ok(bArrApdu4) || bArrApdu4.length < 3) {
                throw new IOException("read stopped, code " + code(bArrApdu4));
            }
            int iMin = Math.min(bArrApdu4.length - 2, i - i2);
            System.arraycopy(bArrApdu4, 0, bArr, i2, iMin);
            i2 += iMin;
        }
        try {
            Uri uri = new NdefMessage(bArr).getRecords()[0].toUri();
            try {
                apdu(isoDep, 0, 238, 0, 0, 0);
            } catch (IOException e) {
            }
            return uri;
        } catch (Exception e2) {
            throw new IOException("unreadable data");
        }
    }

    void tapped(Tag tag) {
        if (this.send || this.busy) {
            return;
        }
        IsoDep isoDep = IsoDep.get(tag);
        try {
            if (isoDep == null) {
                say("That tap did not find a phone. Move the backs around slowly and hold them together.");
                return;
            }
            try {
                isoDep.connect();
                isoDep.setTimeout(2000);
                final Uri uriFetch = fetch(isoDep);
                this.openedByTap = false;
                this.ui.post(new Runnable() { // from class: com.x4d.archiver.Transfer.19
                    @Override // java.lang.Runnable
                    public void run() {
                        Transfer.this.connect(uriFetch);
                    }
                });
                try {
                    isoDep.close();
                } catch (Exception e) {
                }
            } catch (Exception e2) {
                if (this.openedByTap && String.valueOf(e2.getMessage()).startsWith("X4D did not answer")) {
                    this.ui.post(new Runnable() { // from class: com.x4d.archiver.Transfer.20
                        @Override // java.lang.Runnable
                        public void run() {
                            Toast.makeText(Transfer.this, "Nothing to receive from that tap", 0).show();
                            Transfer.this.finish();
                        }
                    });
                    try {
                        isoDep.close();
                    } catch (Exception e3) {
                    }
                } else {
                    TapIn.failed(this, e2);
                    try {
                        isoDep.close();
                    } catch (Exception e4) {
                    }
                }
            }
        } catch (Throwable th) {
            try {
                isoDep.close();
            } catch (Exception e5) {
            }
            throw th;
        }
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        Hotspot.resume(this);
        if (Tap.ndef != null) {
            claim(true);
        }
        if ((!this.send || this.quieted) && !TapIn.reading) {
            reader(true);
        }
        Nfc.update(this);
    }

    @Override // android.app.Activity
    protected void onPause() {
        claim(false);
        if (!TapIn.reading) {
            reader(false);
            Nfc.off(this);
        }
        super.onPause();
    }

    void stop() {
        ShareProgress.stop();
        this.generation++;
        Tap.ndef = null;
        Tap.seen = null;
        this.busy = false;
        try {
            if (this.server != null) {
                this.server.close();
            }
            if (this.sock != null) {
                this.sock.close();
            }
        } catch (IOException e) {
        }
        if (this.spot != null) {
            this.spot.close();
            this.spot = null;
        }
        if (this.callback != null) {
            try {
                ((ConnectivityManager) getSystemService("connectivity")).unregisterNetworkCallback(this.callback);
            } catch (Exception e2) {
            }
            this.callback = null;
        }
        Nfc.off(this);
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        this.dead = true;
        stop();
        super.onDestroy();
    }
}
