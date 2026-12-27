package com.x4d.archiver;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbDeviceConnection;
import android.hardware.usb.UsbInterface;
import android.hardware.usb.UsbManager;
import android.media.MediaScannerConnection;
import android.mtp.MtpDevice;
import android.mtp.MtpStorageInfo;
import android.os.Build;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.text.format.Formatter;
import android.view.View;
import android.widget.TextView;
import java.io.File;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/* JADX INFO: loaded from: classes3.dex */
public class Home extends MainActivity {
    private static final String PERM = "com.x4d.archiver.USB";
    private static final String TOP = "/@phone";
    private static int clipSession;
    private static MtpDevice mtp;
    private static int session;
    private boolean asking;
    private boolean enterStorage;
    private int generation;
    private TextView phoneTab;
    private Status status;
    private int storages;
    private boolean wantOpen;
    private static String deviceName = "Phone";
    private static String deviceKey = "";
    private static final Map<String, Mover.Node> nodes = new HashMap();
    private static final List<Mover.Node> phoneClip = new ArrayList();
    private static String clipFolder = "";
    private final SlaveCard slaveCard = new SlaveCard(this);
    private String free = "-";
    private final BroadcastReceiver usbEvents = new BroadcastReceiver() { // from class: com.x4d.archiver.Home.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (Home.PERM.equals(action)) {
                Home.this.asking = false;
                if (intent.getBooleanExtra("permission", false) && Home.this.wantOpen) {
                    Home.this.openPhone();
                }
                Home.this.wantOpen = false;
            } else if ("android.hardware.usb.action.USB_DEVICE_DETACHED".equals(action) && Home.this.find() == null) {
                Home.this.disconnect();
            }
            Home.this.updatePhoneTab();
        }
    };

    private interface Work {
        void go(Mover mover);
    }

    @Override // android.app.Activity
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        OpenWith.handle(this, intent);
    }

    @Override // com.x4d.archiver.MainActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        OpenWith.created(this, bundle);
        IntentFilter intentFilter = new IntentFilter(PERM);
        intentFilter.addAction("android.hardware.usb.action.USB_DEVICE_ATTACHED");
        intentFilter.addAction("android.hardware.usb.action.USB_DEVICE_DETACHED");
        if (Build.VERSION.SDK_INT < 33) {
            registerReceiver(this.usbEvents, intentFilter);
        } else {
            registerReceiver(this.usbEvents, intentFilter, 2);
        }
    }

    @Override // com.x4d.archiver.MainActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        if (mtp != null && !samePhone(find())) {
            disconnect();
        }
        updatePhoneTab();
        this.slaveCard.start();
    }

    @Override // android.app.Activity
    protected void onPause() {
        this.slaveCard.stop();
        super.onPause();
    }

    @Override // com.x4d.archiver.MainActivity, android.app.Activity
    protected void onDestroy() {
        this.slaveCard.close();
        unregisterReceiver(this.usbEvents);
        super.onDestroy();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public UsbDevice find() {
        UsbManager usbManager = (UsbManager) getSystemService("usb");
        if (usbManager == null) {
            return null;
        }
        Iterator<UsbDevice> it = usbManager.getDeviceList().values().iterator();
        while (it.hasNext()) {
            UsbDevice next = it.next();
            for (int i = 0; i < next.getInterfaceCount(); i++) {
                UsbInterface usbInterface = next.getInterface(i);
                boolean z = usbInterface.getInterfaceClass() == 6 && usbInterface.getInterfaceSubclass() == 1;
                boolean z2 = usbInterface.getInterfaceClass() == 255 && "MTP".equals(usbInterface.getName());
                if (z || z2) {
                    return next;
                }
            }
        }
        return null;
    }

    private static boolean samePhone(UsbDevice usbDevice) {
        return usbDevice != null && usbDevice.getDeviceName().equals(deviceKey);
    }

    void bindPhoneTab(TextView textView) {
        this.phoneTab = textView;
        updatePhoneTab();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updatePhoneTab() {
        if (this.phoneTab != null) {
            UsbDevice usbDeviceFind = find();
            this.phoneTab.setVisibility(usbDeviceFind == null ? 8 : 0);
            if (usbDeviceFind != null) {
                TextView textView = this.phoneTab;
                textView.setText("" + (usbDeviceFind.getProductName() == null ? "Phone" : usbDeviceFind.getProductName()));
                Art.phone(textView);
                this.phoneTab.setBackground(glass(-864340279));
            }
        }
    }

    void openPhone() {
        UsbDevice usbDeviceFind = find();
        if (usbDeviceFind != null) {
            if (mtp != null && !samePhone(usbDeviceFind)) {
                disconnect();
            }
            if (mtp == null) {
                UsbManager usbManager = (UsbManager) getSystemService("usb");
                if (!usbManager.hasPermission(usbDeviceFind)) {
                    this.wantOpen = true;
                    if (!this.asking) {
                        this.asking = true;
                        usbManager.requestPermission(usbDeviceFind, PendingIntent.getBroadcast(this, 0, new Intent(PERM).setPackage(getPackageName()), Build.VERSION.SDK_INT >= 31 ? 33554432 : 0));
                        return;
                    }
                    return;
                }
                UsbDeviceConnection usbDeviceConnectionOpenDevice = usbManager.openDevice(usbDeviceFind);
                MtpDevice mtpDevice = new MtpDevice(usbDeviceFind);
                if (usbDeviceConnectionOpenDevice != null && mtpDevice.open(usbDeviceConnectionOpenDevice)) {
                    mtp = mtpDevice;
                    deviceKey = usbDeviceFind.getDeviceName();
                    session++;
                    nodes.clear();
                    deviceName = usbDeviceFind.getProductName() == null ? "Phone" : usbDeviceFind.getProductName().replace('/', ' ');
                } else {
                    toast("Could not open the phone. Replug the cable.");
                    return;
                }
            }
            this.lastDir = "";
            this.enterStorage = true;
            go(new File(TOP));
            return;
        }
        toast("No phone found. Check the cable.");
        updatePhoneTab();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Type inference failed for: r1v5, types: [com.x4d.archiver.Home$2] */
    public void disconnect() {
        if (mtp != null) {
            final MtpDevice mtpDevice = mtp;
            mtp = null;
            session++;
            nodes.clear();
            phoneClip.clear();
            new Thread() { // from class: com.x4d.archiver.Home.2
                @Override // java.lang.Thread, java.lang.Runnable
                public void run() {
                    mtpDevice.close();
                }
            }.start();
            toast("Phone disconnected");
            if (!isPhone(this.dir)) {
                if (!this.inSettings) {
                    drawBottom();
                    return;
                }
                return;
            }
            go(this.root);
        }
    }

    private static boolean isPhone(File file) {
        return file.getPath().equals(TOP) || file.getPath().startsWith("/@phone/");
    }

    private boolean onPhone() {
        return this.arc == null && isPhone(this.dir);
    }

    private boolean atTop() {
        return this.arc == null && this.dir.getPath().equals(TOP);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String pretty(File file) {
        return deviceName + file.getPath().substring(TOP.length());
    }

    private Mover.Node here() {
        return nodes.get(this.dir.getPath());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public Mover.Node child(String str) {
        return nodes.get(this.dir.getPath() + "/" + str);
    }

    /* JADX WARN: Type inference failed for: r0v12, types: [com.x4d.archiver.Home$3] */
    @Override // com.x4d.archiver.MainActivity
    void refresh() {
        if (this.adapter != null && !this.inSettings) {
            if (onPhone()) {
                final int i = this.generation + 1;
                this.generation = i;
                final File file = this.dir;
                final MtpDevice mtpDevice = mtp;
                if (mtpDevice != null) {
                    this.titleText.setText(atTop() ? deviceName : this.dir.getName());
                    if (!file.getPath().equals(this.lastDir)) {
                        this.picked.clear();
                        this.lastDir = file.getPath();
                        this.items.clear();
                    }
                    this.viaShell = true;
                    this.path.setText("Loading…");
                    redraw();
                    final Mover.Node nodeHere = here();
                    new Thread() { // from class: com.x4d.archiver.Home.3
                        @Override // java.lang.Thread, java.lang.Runnable
                        public void run() {
                            final String message;
                            final String str;
                            MtpStorageInfo storageInfo;
                            String str2;
                            int[] storageIds;
                            MtpStorageInfo storageInfo2;
                            final ArrayList arrayList = new ArrayList();
                            final HashMap map = new HashMap();
                            String str3 = null;
                            try {
                                if (file.getPath().equals(Home.TOP)) {
                                    synchronized (Mover.WIRE) {
                                        storageIds = mtpDevice.getStorageIds();
                                    }
                                    if (storageIds != null) {
                                        for (int i2 : storageIds) {
                                            synchronized (Mover.WIRE) {
                                                storageInfo2 = mtpDevice.getStorageInfo(i2);
                                            }
                                            if (storageInfo2 != null) {
                                                String strReplace = storageInfo2.getDescription().replace('/', ' ');
                                                arrayList.add(new MainActivity.Item(strReplace, true, -1L, 0L));
                                                map.put("/@phone/" + strReplace, new Mover.Node(i2, -1, strReplace, true, 0L, 0L));
                                            }
                                        }
                                    }
                                    str2 = "-";
                                    str3 = arrayList.isEmpty() ? "Unlock the other phone and set its USB to \"File transfer\", then tap Refresh in the menu." : null;
                                } else if (nodeHere == null) {
                                    str3 = "That folder is gone.";
                                    str2 = "-";
                                } else {
                                    for (Mover.Node node : new Mover(mtpDevice, null, null).children(nodeHere)) {
                                        if (!node.name.equals(".x4d-usb")) {
                                            arrayList.add(new MainActivity.Item(node.name, node.dir, node.dir ? -1L : node.size, node.time));
                                            map.put(file.getPath() + "/" + node.name, node);
                                        }
                                    }
                                    synchronized (Mover.WIRE) {
                                        storageInfo = mtpDevice.getStorageInfo(nodeHere.storage);
                                    }
                                    str2 = storageInfo != null ? Formatter.formatFileSize(Home.this, storageInfo.getFreeSpace()) + " / " + Formatter.formatFileSize(Home.this, storageInfo.getMaxCapacity()) : "-";
                                }
                                str = str2;
                                message = str3;
                            } catch (Exception e) {
                                message = e.getMessage();
                                str = "-";
                            }
                            Home.this.ui.post(new Runnable() { // from class: com.x4d.archiver.Home.3.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    if (i == Home.this.generation && !Home.this.isDestroyed() && !Home.this.inSettings && file.equals(Home.this.dir)) {
                                        Home.nodes.putAll(map);
                                        if (file.getPath().equals(Home.TOP)) {
                                            Home.this.storages = arrayList.size();
                                        }
                                        Home.this.free = str;
                                        if (file.getPath().equals(Home.TOP) && Home.this.enterStorage) {
                                            Home.this.enterStorage = false;
                                            if (arrayList.size() == 1) {
                                                Home.this.go(new File(file, ((MainActivity.Item) arrayList.get(0)).name));
                                                return;
                                            }
                                        }
                                        Home.this.path.setText(Home.this.filter.length() > 0 ? "Search: " + Home.this.filter : Home.pretty(file));
                                        Home.this.fill(arrayList);
                                        if (message != null) {
                                            Home.this.message(Home.deviceName, message);
                                        }
                                    }
                                }
                            });
                        }
                    }.start();
                    return;
                }
                go(this.root);
                return;
            }
            this.generation++;
            super.refresh();
        }
    }

    @Override // com.x4d.archiver.MainActivity
    void up() {
        boolean z = true;
        if (onPhone()) {
            this.picked.clear();
            this.filter = "";
            File parentFile = this.dir.getParentFile();
            if (!this.dir.getPath().equals(TOP) && (!parentFile.getPath().equals(TOP) || this.storages != 1)) {
                z = false;
            }
            if (z) {
                parentFile = this.root;
            }
            this.dir = parentFile;
            refresh();
            return;
        }
        super.up();
    }

    @Override // com.x4d.archiver.MainActivity
    void footer() {
        if (onPhone()) {
            if (this.footLeft != null) {
                long j = 0;
                for (MainActivity.Item item : this.items) {
                    if (!item.dir && item.size > 0) {
                        j += item.size;
                    }
                    j = j;
                }
                this.footLeft.setText("Items: " + this.items.size() + "\nFree: " + this.free);
                this.footRight.setText("On: " + deviceName + "\nFiles here: " + Formatter.formatFileSize(this, j));
                return;
            }
            return;
        }
        super.footer();
    }

    @Override // com.x4d.archiver.MainActivity
    void toggle(String str) {
        if (!atTop()) {
            super.toggle(str);
        }
    }

    @Override // com.x4d.archiver.MainActivity
    void drawBottom() {
        if (DestPick.draw(this)) {
            return;
        }
        if (atTop()) {
            this.picked.clear();
        }
        super.drawBottom();
        if (this.bottom != null) {
            if (onPhone() && !this.picked.isEmpty()) {
                this.bottom.removeAllViews();
                TextView textViewText = text(34, -1);
                textViewText.setText("  " + this.picked.size() + " selected");
                this.bottom.addView(textViewText);
                this.bottom.addView(bar(tool("Copy", new View.OnClickListener() { // from class: com.x4d.archiver.Home.4
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        Home.this.toClip(false);
                    }
                }), tool("Cut", new View.OnClickListener() { // from class: com.x4d.archiver.Home.5
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        Home.this.toClip(true);
                    }
                }), tool("Delete", new View.OnClickListener() { // from class: com.x4d.archiver.Home.6
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        Home.this.confirmDelete();
                    }
                }), tool("More", new View.OnClickListener() { // from class: com.x4d.archiver.Home.7
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        Home.this.more();
                    }
                })));
            } else if (this.picked.isEmpty() && !phoneClip.isEmpty()) {
                this.fab.setVisibility(8);
                this.bottom.removeAllViews();
                this.bottom.addView(bar(button((this.cutting ? "Move " : "Paste ") + phoneClip.size() + " here", new View.OnClickListener() { // from class: com.x4d.archiver.Home.8
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        Home.this.paste();
                    }
                }), button("Cancel", new View.OnClickListener() { // from class: com.x4d.archiver.Home.9
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        Home.phoneClip.clear();
                        Home.this.drawBottom();
                    }
                })));
            }
            if (atTop()) {
                this.fab.setVisibility(8);
            }
        }
    }

    @Override // com.x4d.archiver.MainActivity
    void toClip(boolean z) {
        if (onPhone()) {
            phoneClip.clear();
            Iterator<String> it = this.picked.iterator();
            while (it.hasNext()) {
                Mover.Node nodeChild = child(it.next());
                if (nodeChild != null) {
                    phoneClip.add(nodeChild);
                }
            }
            this.clip.clear();
            this.arcClip.clear();
            clipSession = session;
            this.cutting = z;
            clipFolder = this.dir.getPath();
            this.picked.clear();
            redraw();
            return;
        }
        phoneClip.clear();
        super.toClip(z);
    }

    @Override // com.x4d.archiver.MainActivity
    void clipEntries(boolean z) {
        phoneClip.clear();
        super.clipEntries(z);
    }

    @Override // com.x4d.archiver.MainActivity
    void paste() {
        final Mover.Node nodeHere;
        if (!phoneClip.isEmpty() || onPhone()) {
            if (!Task.running) {
                if (mtp != null) {
                    if (this.arc == null) {
                        if (!atTop()) {
                            final boolean z = this.cutting;
                            if (!phoneClip.isEmpty()) {
                                if (clipSession == session) {
                                    final ArrayList<Mover.Node> arrayList = new ArrayList(phoneClip);
                                    if (onPhone()) {
                                        final Mover.Node nodeHere2 = here();
                                        if (nodeHere2 != null) {
                                            if (!z || !clipFolder.equals(this.dir.getPath())) {
                                                for (Mover.Node node : arrayList) {
                                                    String str = clipFolder + "/" + node.name;
                                                    if (node.dir && (this.dir.getPath() + "/").startsWith(str + "/")) {
                                                        toast("Cannot paste a folder into itself");
                                                        return;
                                                    }
                                                }
                                                phoneClip.clear();
                                                run(z ? "Moving on phone" : "Copying on phone", new Work() { // from class: com.x4d.archiver.Home.10
                                                    @Override // com.x4d.archiver.Home.Work
                                                    public void go(Mover mover) {
                                                        mover.copyOnPhone(arrayList, nodeHere2, z);
                                                    }
                                                });
                                            } else {
                                                toast("Already in this folder");
                                                return;
                                            }
                                        } else {
                                            return;
                                        }
                                    } else {
                                        final File file = this.dir;
                                        if (!this.viaShell && file.canWrite()) {
                                            phoneClip.clear();
                                            run(z ? "Moving from phone" : "Copying from phone", new Work() { // from class: com.x4d.archiver.Home.11
                                                @Override // com.x4d.archiver.Home.Work
                                                public void go(Mover mover) {
                                                    mover.receive(arrayList, file, z);
                                                }
                                            });
                                        } else {
                                            toast("Choose a normal folder such as Download");
                                            return;
                                        }
                                    }
                                } else {
                                    phoneClip.clear();
                                    drawBottom();
                                    toast("Copy it again, the phone was replugged");
                                    return;
                                }
                            } else if (this.arcClip.isEmpty()) {
                                if (!this.clip.isEmpty() && (nodeHere = here()) != null) {
                                    final ArrayList arrayList2 = new ArrayList();
                                    Iterator<String> it = this.clip.iterator();
                                    while (it.hasNext()) {
                                        File file2 = new File(it.next());
                                        if (file2.canRead()) {
                                            arrayList2.add(file2);
                                        } else {
                                            toast("Cannot read " + file2.getName() + ". Copy it to Download first.");
                                            return;
                                        }
                                    }
                                    this.clip.clear();
                                    run(z ? "Moving to phone" : "Sending to phone", new Work() { // from class: com.x4d.archiver.Home.12
                                        @Override // com.x4d.archiver.Home.Work
                                        public void go(Mover mover) {
                                            mover.send(arrayList2, nodeHere, z);
                                        }
                                    });
                                } else {
                                    return;
                                }
                            } else {
                                toast("Extract those files first, then copy them to the phone");
                                return;
                            }
                            drawBottom();
                            return;
                        }
                        toast("Open a storage first");
                        return;
                    }
                    toast("Paste into a normal folder, not inside an archive");
                    return;
                }
                toast("The other phone is not connected");
                return;
            }
            toast("Wait for the current task to finish");
            return;
        }
        super.paste();
    }

    @Override // com.x4d.archiver.MainActivity
    void confirmDelete() {
        if (onPhone()) {
            final ArrayList arrayList = new ArrayList();
            Iterator<String> it = this.picked.iterator();
            while (it.hasNext()) {
                Mover.Node nodeChild = child(it.next());
                if (nodeChild != null) {
                    arrayList.add(nodeChild);
                }
            }
            if (!arrayList.isEmpty()) {
                confirm("Permanently delete " + (arrayList.size() == 1 ? ((Mover.Node) arrayList.get(0)).name : arrayList.size() + " items") + " from " + deviceName + "?", "Delete", new Runnable() { // from class: com.x4d.archiver.Home.13
                    @Override // java.lang.Runnable
                    public void run() {
                        Home.this.picked.clear();
                        Home.this.run("Deleting from phone", new Work() { // from class: com.x4d.archiver.Home.13.1
                            @Override // com.x4d.archiver.Home.Work
                            public void go(Mover mover) {
                                int i = 0;
                                for (Mover.Node node : arrayList) {
                                    if (!Task.cancelled) {
                                        Task.detail = node.name;
                                        i++;
                                        Home.this.status.note("deleting", node.name, i, arrayList.size());
                                        if (mover.delete(node)) {
                                            mover.files++;
                                        } else {
                                            mover.errors.add(node.name + ": could not delete");
                                        }
                                    } else {
                                        return;
                                    }
                                }
                            }
                        });
                    }
                });
                return;
            }
            return;
        }
        super.confirmDelete();
    }

    @Override // com.x4d.archiver.MainActivity
    void make(final boolean z) {
        if (onPhone()) {
            final Mover.Node nodeHere = here();
            if (nodeHere != null) {
                prompt(z ? "New folder" : "New file", "", false, new MainActivity.Text() { // from class: com.x4d.archiver.Home.14
                    @Override // com.x4d.archiver.MainActivity.Text
                    public void got(final String str) {
                        if (!MainActivity.badName(str)) {
                            if (Home.this.child(str) == null) {
                                Home.this.run("Creating on phone", new Work() { // from class: com.x4d.archiver.Home.14.1
                                    @Override // com.x4d.archiver.Home.Work
                                    public void go(Mover mover) {
                                        try {
                                            if (z) {
                                                mover.mkdir(nodeHere, str);
                                            } else {
                                                File file = new File(Home.this.getCacheDir(), "empty.tmp");
                                                file.delete();
                                                file.createNewFile();
                                                mover.upload(file, nodeHere, str);
                                                file.delete();
                                            }
                                            mover.files++;
                                        } catch (Exception e) {
                                            mover.errors.add(str + ": " + e.getMessage());
                                        }
                                    }
                                });
                                return;
                            } else {
                                Home.this.toast("Already exists");
                                return;
                            }
                        }
                        Home.this.toast("Invalid name");
                    }
                });
                return;
            }
            return;
        }
        super.make(z);
    }

    @Override // com.x4d.archiver.MainActivity
    void rename(File file) {
        if (isPhone(file)) {
            final Mover.Node node = nodes.get(file.getPath());
            final Mover.Node node2 = nodes.get(file.getParent());
            if (node != null && node2 != null) {
                if (!node.dir) {
                    prompt("Rename", node.name, false, new MainActivity.Text() { // from class: com.x4d.archiver.Home.15
                        @Override // com.x4d.archiver.MainActivity.Text
                        public void got(final String str) {
                            if (!MainActivity.badName(str)) {
                                if (!str.equals(node.name)) {
                                    Home.this.picked.clear();
                                    Home.this.run("Renaming on phone", new Work() { // from class: com.x4d.archiver.Home.15.1
                                        @Override // com.x4d.archiver.Home.Work
                                        public void go(Mover mover) {
                                            try {
                                                mover.rename(node, node2, str);
                                                mover.files++;
                                            } catch (Exception e) {
                                                mover.errors.add(node.name + ": " + e.getMessage());
                                            }
                                        }
                                    });
                                    return;
                                }
                                return;
                            }
                            Home.this.toast("Invalid name");
                        }
                    });
                    return;
                } else {
                    toast("Folders on the other phone cannot be renamed over USB");
                    return;
                }
            }
            return;
        }
        super.rename(file);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void info(Mover.Node node) {
        String str = "Name: " + node.name + "\nType: " + (node.dir ? "Folder" : "File");
        if (!node.dir) {
            str = str + "\nSize: " + Formatter.formatFileSize(this, node.size) + " (" + node.size + " bytes)";
        }
        if (node.time > 0) {
            str = str + "\nModified: " + DateFormat.getDateFormat(this).format(new Date(node.time));
        }
        message("Information", str);
    }

    @Override // com.x4d.archiver.MainActivity
    void more() {
        final Mover.Node nodeChild;
        if (onPhone()) {
            Sheet sheet = new Sheet(this, this.picked.size() + " selected");
            if (this.picked.size() == 1 && (nodeChild = child(this.picked.iterator().next())) != null) {
                sheet.item(35, "Information", new Runnable() { // from class: com.x4d.archiver.Home.16
                    @Override // java.lang.Runnable
                    public void run() {
                        Home.this.info(nodeChild);
                    }
                });
                if (!nodeChild.dir) {
                    sheet.item(39, "Rename", new Runnable() { // from class: com.x4d.archiver.Home.17
                        @Override // java.lang.Runnable
                        public void run() {
                            Home.this.rename(new File(Home.this.dir, nodeChild.name));
                        }
                    });
                }
            }
            sheet.item(43, "Save to Download", new Runnable() { // from class: com.x4d.archiver.Home.18
                @Override // java.lang.Runnable
                public void run() {
                    Home.this.saveToDownload();
                }
            });
            sheet.show();
            return;
        }
        super.more();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void saveToDownload() {
        final ArrayList arrayList = new ArrayList();
        Iterator<String> it = this.picked.iterator();
        while (it.hasNext()) {
            Mover.Node nodeChild = child(it.next());
            if (nodeChild != null) {
                arrayList.add(nodeChild);
            }
        }
        this.picked.clear();
        redraw();
        final File file = new File(this.root, "Download");
        file.mkdirs();
        run("Copying from phone", new Work() { // from class: com.x4d.archiver.Home.19
            @Override // com.x4d.archiver.Home.Work
            public void go(Mover mover) {
                mover.receive(arrayList, file, false);
            }
        });
    }

    @Override // com.x4d.archiver.MainActivity
    void itemMenu(MainActivity.Item item) {
        if (DestPick.block(this)) {
            return;
        }
        if (onPhone()) {
            if (!atTop()) {
                menuFor(item, false);
                return;
            }
            return;
        }
        super.itemMenu(item);
    }

    @Override // com.x4d.archiver.MainActivity
    void fileMenu(MainActivity.Item item) {
        if (PickPackage.take(this, item) || DestPick.block(this)) {
            return;
        }
        if (onPhone()) {
            menuFor(item, true);
        } else {
            super.fileMenu(item);
        }
    }

    private void menuFor(final MainActivity.Item item, boolean z) {
        final Mover.Node nodeChild = child(item.name);
        if (nodeChild != null) {
            Sheet sheet = new Sheet(this, item.name);
            if (z) {
                sheet.item(41, "Open", new Runnable() { // from class: com.x4d.archiver.Home.20
                    @Override // java.lang.Runnable
                    public void run() {
                        Home.this.openFromPhone(nodeChild);
                    }
                });
            }
            sheet.item(36, "Copy", new Runnable() { // from class: com.x4d.archiver.Home.21
                @Override // java.lang.Runnable
                public void run() {
                    Home.this.only(item.name);
                    Home.this.toClip(false);
                }
            });
            sheet.item(37, "Cut", new Runnable() { // from class: com.x4d.archiver.Home.22
                @Override // java.lang.Runnable
                public void run() {
                    Home.this.only(item.name);
                    Home.this.toClip(true);
                }
            });
            sheet.item(38, "Delete", new Runnable() { // from class: com.x4d.archiver.Home.23
                @Override // java.lang.Runnable
                public void run() {
                    Home.this.only(item.name);
                    Home.this.redraw();
                    Home.this.confirmDelete();
                }
            });
            if (!nodeChild.dir) {
                sheet.item(39, "Rename", new Runnable() { // from class: com.x4d.archiver.Home.24
                    @Override // java.lang.Runnable
                    public void run() {
                        Home.this.rename(new File(Home.this.dir, item.name));
                    }
                });
            }
            sheet.item(43, "Save to Download", new Runnable() { // from class: com.x4d.archiver.Home.25
                @Override // java.lang.Runnable
                public void run() {
                    Home.this.only(item.name);
                    Home.this.saveToDownload();
                }
            });
            sheet.item(35, "Information", new Runnable() { // from class: com.x4d.archiver.Home.26
                @Override // java.lang.Runnable
                public void run() {
                    Home.this.info(nodeChild);
                }
            });
            if (!z) {
                sheet.item(23, "Select more", new Runnable() { // from class: com.x4d.archiver.Home.27
                    @Override // java.lang.Runnable
                    public void run() {
                        Home.this.toggle(item.name);
                    }
                });
            }
            sheet.show();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openFromPhone(final Mover.Node node) {
        File file = new File(getCacheDir(), "from_phone");
        file.mkdirs();
        File[] fileArrListFiles = file.listFiles();
        if (fileArrListFiles != null) {
            for (File file2 : fileArrListFiles) {
                file2.delete();
            }
        }
        final File file3 = new File(file, node.name.replace('/', '_'));
        run("Opening", new Work() { // from class: com.x4d.archiver.Home.28
            @Override // com.x4d.archiver.Home.Work
            public void go(Mover mover) {
                try {
                    mover.total = Math.max(0L, node.size);
                    mover.download(node, file3);
                    Home.this.ui.post(new Runnable() { // from class: com.x4d.archiver.Home.28.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (!Home.this.isDestroyed()) {
                                if (!node.name.toLowerCase().endsWith(".apk")) {
                                    Home.this.open(file3);
                                } else {
                                    Home.this.install(file3);
                                }
                            }
                        }
                    });
                } catch (Exception e) {
                    mover.errors.add(node.name + ": " + e.getMessage());
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Type inference failed for: r0v11, types: [com.x4d.archiver.Home$31] */
    public void run(final String str, final Work work) {
        if (!Task.running) {
            MtpDevice mtpDevice = mtp;
            if (mtpDevice != null) {
                Task.running = true;
                Clock.begin();
                Task.cancelled = false;
                Task.title = str;
                Task.detail = "Preparing...";
                Task.percent = -1;
                forgetOldShellJob();
                final Context applicationContext = getApplicationContext();
                try {
                    applicationContext.startForegroundService(new Intent(applicationContext, (Class<?>) TaskService.class));
                } catch (Exception e) {
                }
                showProgress();
                File file = new File(applicationContext.getExternalCacheDir() == null ? applicationContext.getCacheDir() : applicationContext.getExternalCacheDir(), "usb");
                final Rate rate = new Rate();
                final Mover mover = new Mover(mtpDevice, file, new Mover.Progress() { // from class: com.x4d.archiver.Home.29
                    @Override // com.x4d.archiver.Mover.Progress
                    public boolean cancelled() {
                        return Task.cancelled;
                    }

                    @Override // com.x4d.archiver.Mover.Progress
                    public void update(long j, long j2, String str2) {
                        Task.percent = j2 > 0 ? (int) Math.min(99L, (100 * j) / j2) : -1;
                        String strAdd = rate.add(j, System.currentTimeMillis());
                        StringBuilder sbAppend = new StringBuilder().append(strAdd.length() > 0 ? strAdd + "  •  " : "").append(Formatter.formatFileSize(applicationContext, j)).append(" / ").append(Formatter.formatFileSize(applicationContext, j2)).append("  •  ");
                        if (str2.length() > 18) {
                            str2 = str2.substring(0, 17) + "…";
                        }
                        Task.detail = sbAppend.append(str2).toString();
                    }
                });
                final Status status = new Status(new Mover(mtpDevice, file, new Mover.Progress() { // from class: com.x4d.archiver.Home.30
                    @Override // com.x4d.archiver.Mover.Progress
                    public boolean cancelled() {
                        return false;
                    }

                    @Override // com.x4d.archiver.Mover.Progress
                    public void update(long j, long j2, String str2) {
                    }
                }), file, Build.MODEL, str.replace(" phone", ""));
                this.status = status;
                new Thread() { // from class: com.x4d.archiver.Home.31
                    @Override // java.lang.Thread, java.lang.Runnable
                    public void run() {
                        String str2;
                        status.open();
                        mover.report = status;
                        try {
                            work.go(mover);
                        } catch (Throwable th) {
                            mover.errors.add(String.valueOf(th.getMessage()));
                        }
                        final boolean z = Task.cancelled;
                        Status status2 = status;
                        if (z) {
                            str2 = "stopped";
                        } else {
                            str2 = mover.errors.isEmpty() ? "done" : "failed";
                        }
                        status2.finish(str2, mover.files, mover.errors.size());
                        Task.running = false;
                        ArrayList arrayList = new ArrayList();
                        Iterator<File> it = mover.written.iterator();
                        while (it.hasNext()) {
                            arrayList.add(it.next().getPath());
                        }
                        Iterator<File> it2 = mover.removed.iterator();
                        while (it2.hasNext()) {
                            arrayList.add(it2.next().getPath());
                        }
                        if (!arrayList.isEmpty()) {
                            MediaScannerConnection.scanFile(applicationContext, (String[]) arrayList.toArray(new String[0]), null, null);
                        }
                        Home.this.ui.post(new Runnable() { // from class: com.x4d.archiver.Home.31.1
                            @Override // java.lang.Runnable
                            public void run() {
                                if (!Home.this.isDestroyed()) {
                                    Home.this.closeCard();
                                    if (!Home.this.inSettings) {
                                        Home.this.refresh();
                                    }
                                    if (!z) {
                                        if (!mover.errors.isEmpty()) {
                                            StringBuilder sb = new StringBuilder();
                                            int i = 0;
                                            while (true) {
                                                int i2 = i;
                                                if (i2 >= mover.errors.size() || i2 >= 20) {
                                                    break;
                                                }
                                                sb.append(mover.errors.get(i2)).append('\n');
                                                i = i2 + 1;
                                            }
                                            if (mover.errors.size() > 20) {
                                                sb.append("and ").append(mover.errors.size() - 20).append(" more");
                                            }
                                            Home.this.message(str + ": some items failed", sb.toString());
                                            return;
                                        }
                                        if (!mover.split.isEmpty()) {
                                            Home.this.message("One more step on the other phone", "The big file was sent in pieces. Keep X4D Archiver open on the other phone and it joins them." + (str.startsWith("Moving") ? "\n\nThe original was not deleted. Delete it after the other phone shows Done." : ""));
                                            return;
                                        } else {
                                            Home.this.toast("Done");
                                            return;
                                        }
                                    }
                                    Home.this.toast("Stopped. Finished files were kept.");
                                }
                            }
                        });
                    }
                }.start();
                return;
            }
            toast("The other phone is not connected");
            return;
        }
        toast("Wait for the current task to finish");
    }

    private static void forgetOldShellJob() {
        try {
            Field declaredField = Task.class.getDeclaredField("pid");
            declaredField.setAccessible(true);
            declaredField.set(null, null);
        } catch (Exception e) {
        }
    }
}
