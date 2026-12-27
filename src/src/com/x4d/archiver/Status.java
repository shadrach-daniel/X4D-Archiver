package com.x4d.archiver;

import android.mtp.MtpObjectInfo;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Properties;

/* JADX INFO: loaded from: classes3.dex */
final class Status implements Mover.Reporter {
    static final String FOLDER = ".x4d-usb";
    private Mover.Node box;
    private final String job = Long.toString(System.currentTimeMillis());
    private Properties last = new Properties();
    private long lastSent;
    private final String master;
    private int previous;
    private final Mover quiet;
    private long seq;
    private final File temp;
    private final String title;

    Status(Mover mover, File file, String str, String str2) {
        this.quiet = mover;
        this.temp = file;
        this.master = str;
        this.title = str2;
    }

    private static Mover.Node find(Mover mover, Mover.Node node, String str) throws IOException {
        for (Mover.Node node2 : mover.children(node)) {
            if (node2.dir && node2.name.equals(str)) {
                return node2;
            }
        }
        return mover.mkdir(node, str);
    }

    void open() {
        try {
            int[] storageIds = this.quiet.mtp.getStorageIds();
            if (storageIds != null && storageIds.length != 0) {
                this.box = find(this.quiet, find(this.quiet, new Mover.Node(storageIds[0], -1, "", true, 0L, 0L), "Download"), FOLDER);
                for (Mover.Node node : this.quiet.children(this.box)) {
                    if (node.name.startsWith("s-")) {
                        this.quiet.mtp.deleteObject(node.handle);
                    }
                }
            }
        } catch (Exception e) {
            this.box = null;
        }
    }

    private String where(Mover.Node node, String str) {
        if (this.box == null || node.storage != this.box.storage) {
            return "";
        }
        int parent = node.handle;
        String str2 = str;
        for (int i = 0; parent != -1 && parent != 0 && i < 40; i++) {
            MtpObjectInfo objectInfo = this.quiet.mtp.getObjectInfo(parent);
            if (objectInfo == null) {
                return "";
            }
            str2 = objectInfo.getName() + "/" + str2;
            parent = objectInfo.getParent();
        }
        return str2;
    }

    @Override // com.x4d.archiver.Mover.Reporter
    public String folderOf(Mover.Node node) {
        if (this.box == null || node.storage != this.box.storage) {
            return null;
        }
        if (node.handle == -1) {
            return "";
        }
        String strWhere = where(node, "");
        if (strWhere.length() != 0) {
            return strWhere;
        }
        return null;
    }

    @Override // com.x4d.archiver.Mover.Reporter
    public void join(String str, String str2, List<String> list, List<Long> list2) throws Exception {
        Properties properties = new Properties();
        properties.setProperty("folder", str);
        properties.setProperty("name", str2);
        properties.setProperty("count", Integer.toString(list.size()));
        long jLongValue = 0;
        int i = 0;
        while (true) {
            int i2 = i;
            if (i2 < list.size()) {
                properties.setProperty("part." + i2, list.get(i2));
                properties.setProperty("size." + i2, Long.toString(list2.get(i2).longValue()));
                jLongValue += list2.get(i2).longValue();
                i = i2 + 1;
            } else {
                properties.setProperty("total", Long.toString(jLongValue));
                this.temp.mkdirs();
                File file = new File(this.temp, "join.tmp");
                FileOutputStream fileOutputStream = new FileOutputStream(file);
                try {
                    properties.store(fileOutputStream, (String) null);
                    fileOutputStream.close();
                    this.quiet.upload(file, this.box, "join-" + System.currentTimeMillis());
                    return;
                } catch (Throwable th) {
                    fileOutputStream.close();
                    throw th;
                }
            }
        }
    }

    @Override // com.x4d.archiver.Mover.Reporter
    public void file(boolean z, Mover.Node node, String str, long j, int i, int i2, long j2, long j3) {
        if (this.box != null) {
            if (j >= 2097152 || System.currentTimeMillis() - this.lastSent >= 700) {
                Properties propertiesBase = base(z ? "receiving" : "sending", str, i, i2, j2, j3);
                propertiesBase.setProperty("size", Long.toString(j));
                if (z) {
                    propertiesBase.setProperty("path", where(node, str));
                }
                send(propertiesBase);
            }
        }
    }

    void note(String str, String str2, int i, int i2) {
        if (this.box != null && System.currentTimeMillis() - this.lastSent >= 700) {
            send(base(str, str2, i, i2, i - 1, i2));
        }
    }

    void finish(String str, int i, int i2) {
        if (this.box != null) {
            Properties propertiesBase = base("finished", "", i, i, 1L, 1L);
            propertiesBase.setProperty("state", str);
            propertiesBase.setProperty("failed", Integer.toString(i2));
            send(propertiesBase);
        }
    }

    private Properties base(String str, String str2, int i, int i2, long j, long j2) {
        Properties properties = new Properties();
        properties.setProperty("job", this.job);
        properties.setProperty("master", this.master);
        properties.setProperty("title", this.title);
        properties.setProperty("doing", str);
        properties.setProperty("name", str2);
        properties.setProperty("state", "running");
        properties.setProperty("number", Integer.toString(i));
        properties.setProperty("count", Integer.toString(i2));
        properties.setProperty("done", Long.toString(j));
        properties.setProperty("total", Long.toString(j2));
        return properties;
    }

    private void send(Properties properties) {
        try {
            this.temp.mkdirs();
            File file = new File(this.temp, "status.tmp");
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            try {
                properties.store(fileOutputStream, (String) null);
                fileOutputStream.close();
                this.seq = Math.max(this.seq + 1, System.currentTimeMillis());
                int iUpload = this.quiet.upload(file, this.box, "s-" + this.seq);
                if (this.previous != 0) {
                    this.quiet.mtp.deleteObject(this.previous);
                }
                this.previous = iUpload;
                this.lastSent = System.currentTimeMillis();
            } catch (Throwable th) {
                fileOutputStream.close();
                throw th;
            }
        } catch (Exception e) {
        }
    }

    static File newest(File file) {
        File[] fileArrListFiles = new File(file, "Download/.x4d-usb").listFiles();
        File file2 = null;
        long j = -1;
        if (fileArrListFiles != null) {
            for (File file3 : fileArrListFiles) {
                if (file3.getName().startsWith("s-")) {
                    try {
                        long j2 = Long.parseLong(file3.getName().substring(2));
                        if (j2 <= j) {
                            j2 = j;
                            file3 = file2;
                        }
                        j = j2;
                        file2 = file3;
                    } catch (NumberFormatException e) {
                    }
                }
            }
        }
        return file2;
    }

    static Properties read(File file) {
        if (file == null) {
            return null;
        }
        try {
            FileInputStream fileInputStream = new FileInputStream(file);
            Properties properties = new Properties();
            try {
                properties.load(fileInputStream);
                fileInputStream.close();
                if (properties.getProperty("total") == null || properties.getProperty("job") == null) {
                    properties = null;
                }
                return properties;
            } catch (Throwable th) {
                fileInputStream.close();
                throw th;
            }
        } catch (Exception e) {
            return null;
        }
    }

    static long bytes(Properties properties, File file) {
        long j = Long.parseLong(properties.getProperty("done"));
        String property = properties.getProperty("path", "");
        return property.length() > 0 ? j + Math.min(new File(file, property).length(), Long.parseLong(properties.getProperty("size", "0"))) : j;
    }

    static int percent(Properties properties, File file) {
        try {
            long jBytes = bytes(properties, file);
            long j = Long.parseLong(properties.getProperty("total"));
            if (j > 0) {
                return (int) Math.max(0L, Math.min(99L, (jBytes * 100) / j));
            }
            return -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
