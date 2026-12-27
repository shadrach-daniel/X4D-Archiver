package com.x4d.archiver;

import android.mtp.MtpDevice;
import android.mtp.MtpObjectInfo;
import android.mtp.MtpStorageInfo;
import android.os.ParcelFileDescriptor;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/* JADX INFO: loaded from: classes3.dex */
final class Mover {
    static final int FOLDER = 12289;
    static final int ROOT = -1;
    int count;
    long done;
    int files;
    final MtpDevice mtp;
    private final Progress p;
    Reporter report;
    private final File temp;
    long total;
    static final Object WIRE = new Object();
    static final long BIG = 4294967295L;
    static long splitAt = BIG;
    static long partSize = 1073741824;
    final List<String> errors = new ArrayList();
    final List<String> split = new ArrayList();
    final List<File> written = new ArrayList();
    final List<File> removed = new ArrayList();

    interface Progress {
        boolean cancelled();

        void update(long j, long j2, String str);
    }

    interface Reporter {
        void file(boolean z, Node node, String str, long j, int i, int i2, long j2, long j3);

        String folderOf(Node node);

        void join(String str, String str2, List<String> list, List<Long> list2) throws Exception;
    }

    private void readUnknown(Node node, File file) throws IOException {
        FileOutputStream fileOutputStream = new FileOutputStream(file);
        long j = 0;
        try {
            byte[] bArr = new byte[1048576];
            while (!this.p.cancelled()) {
                long partialObject64 = this.mtp.getPartialObject64(node.handle, j, 1048576L, bArr);
                if (partialObject64 >= 0) {
                    int i = (int) partialObject64;
                    fileOutputStream.write(bArr, 0, i);
                    j += partialObject64;
                    if (i != 1048576) {
                        if (j >= BIG) {
                            fileOutputStream.close();
                            return;
                        }
                    }
                }
                throw new IOException("Download stopped early");
            }
            throw new IOException("Cancelled");
        } catch (Throwable th) {
            fileOutputStream.close();
            throw th;
        }
    }

    static final class Node {
        final boolean dir;
        final int handle;
        final String name;
        final long size;
        final int storage;
        final long time;

        Node(int i, int i2, String str, boolean z, long j, long j2) {
            this.storage = i;
            this.handle = i2;
            this.name = str;
            this.dir = z;
            this.size = j;
            this.time = j2;
        }
    }

    Mover(MtpDevice mtpDevice, File file, Progress progress) {
        this.mtp = mtpDevice;
        this.temp = file;
        this.p = progress;
    }

    Node node(int i, int i2) {
        Node node;
        synchronized (WIRE) {
            node = readNode(i, i2);
        }
        return node;
    }

    /* JADX WARN: Code duplicated, block: B:20:0x0047 A[PHI: r0
      0x0047: PHI (r0v3 long) = (r0v2 long), (r0v2 long), (r0v6 long) binds: [B:10:0x001e, B:12:0x0022, B:15:0x0030] A[DONT_GENERATE, DONT_INLINE]] */
    private Node readNode(int i, int i2) {
        long j;
        MtpObjectInfo objectInfo = this.mtp.getObjectInfo(i2);
        if (objectInfo == null) {
            return null;
        }
        boolean z = objectInfo.getFormat() == FOLDER;
        long compressedSizeLong = objectInfo.getCompressedSizeLong();
        if (!z && compressedSizeLong >= BIG) {
            try {
                compressedSizeLong = this.mtp.getObjectSizeLong(i2, objectInfo.getFormat());
            } catch (IOException | NoSuchMethodError e) {
                compressedSizeLong = -1;
            }
            j = compressedSizeLong >= BIG ? compressedSizeLong : -1L;
        }
        return new Node(i, i2, objectInfo.getName(), z, j, objectInfo.getDateModified());
    }

    List<Node> children(Node node) throws IOException {
        int[] objectHandles;
        synchronized (WIRE) {
            objectHandles = this.mtp.getObjectHandles(node.storage, 0, node.handle);
        }
        if (objectHandles == null) {
            throw new IOException("Cannot read " + node.name + " on the other phone");
        }
        ArrayList arrayList = new ArrayList(objectHandles.length);
        for (int i : objectHandles) {
            Node node2 = node(node.storage, i);
            if (node2 == null) {
                throw new IOException("Cannot read an item in " + node.name);
            }
            arrayList.add(node2);
        }
        return arrayList;
    }

    private static File[] list(File file) throws IOException {
        File[] fileArrListFiles = file.listFiles();
        if (fileArrListFiles == null) {
            throw new IOException("Cannot read " + file.getPath());
        }
        return fileArrListFiles;
    }

    long measure(Node node) {
        if (this.p.cancelled()) {
            return 0L;
        }
        if (!node.dir) {
            this.count++;
            return Math.max(0L, node.size);
        }
        try {
            Iterator<Node> it = children(node).iterator();
            long jMeasure = 0;
            while (it.hasNext()) {
                try {
                    jMeasure += measure(it.next());
                } catch (IOException e) {
                    return jMeasure;
                }
            }
            return jMeasure;
        } catch (IOException e2) {
            return 0L;
        }
    }

    long measure(File file) {
        if (!file.isDirectory()) {
            this.count++;
            return file.length();
        }
        long jMeasure = 0;
        File[] fileArrListFiles = file.listFiles();
        if (fileArrListFiles == null) {
            return 0L;
        }
        for (File file2 : fileArrListFiles) {
            jMeasure += measure(file2);
        }
        return jMeasure;
    }

    private Set<String> names(Node node) throws IOException {
        HashSet hashSet = new HashSet();
        Iterator<Node> it = children(node).iterator();
        while (it.hasNext()) {
            hashSet.add(it.next().name.toLowerCase(Locale.ROOT));
        }
        return hashSet;
    }

    private static Set<String> names(File file) throws IOException {
        HashSet hashSet = new HashSet();
        for (File file2 : list(file)) {
            hashSet.add(file2.getName().toLowerCase(Locale.ROOT));
        }
        return hashSet;
    }

    static String unique(String str, Set<String> set) {
        int iLastIndexOf = str.lastIndexOf(46);
        String strSubstring = iLastIndexOf > 0 ? str.substring(0, iLastIndexOf) : str;
        String strSubstring2 = iLastIndexOf > 0 ? str.substring(iLastIndexOf) : "";
        int i = 2;
        while (!set.add(str.toLowerCase(Locale.ROOT))) {
            str = strSubstring + " (" + i + ")" + strSubstring2;
            i++;
        }
        return str;
    }

    private static String safe(String str) {
        String strReplace = str.replace('/', '_').replace((char) 0, '_');
        return (strReplace.length() == 0 || strReplace.equals(".") || strReplace.equals("..")) ? "file" : strReplace;
    }

    void send(List<File> list, Node node, boolean z) {
        Iterator<File> it = list.iterator();
        while (it.hasNext()) {
            this.total += measure(it.next());
        }
        try {
            Set<String> setNames = names(node);
            for (File file : list) {
                if (!this.p.cancelled()) {
                    send(file, node, unique(file.getName(), setNames), z);
                } else {
                    return;
                }
            }
        } catch (IOException e) {
            this.errors.add(e.getMessage());
        }
    }

    private boolean send(File file, Node node, String str, boolean z) {
        boolean zSend = true;
        if (this.p.cancelled()) {
            return false;
        }
        try {
            if (file.isDirectory()) {
                File[] list = list(file);
                Node nodeMkdir = mkdir(node, str);
                HashSet hashSet = new HashSet();
                for (File file2 : list) {
                    zSend &= send(file2, nodeMkdir, unique(file2.getName(), hashSet), z);
                }
                if (z && zSend && file.delete()) {
                    this.removed.add(file);
                }
                return zSend;
            }
            boolean z2 = file.length() >= splitAt;
            upload(file, node, str);
            this.files++;
            if (z && !z2) {
                if (file.delete()) {
                    this.removed.add(file);
                } else {
                    this.errors.add(file.getName() + ": copied, but could not remove the original");
                }
            }
            return true;
        } catch (Exception e) {
            fail(file.getName(), e);
            return false;
        }
    }

    void receive(List<Node> list, File file, boolean z) {
        Iterator<Node> it = list.iterator();
        while (it.hasNext()) {
            this.total += measure(it.next());
        }
        try {
            Set<String> setNames = names(file);
            for (Node node : list) {
                if (!this.p.cancelled()) {
                    receive(node, new File(file, unique(safe(node.name), setNames)), z);
                } else {
                    return;
                }
            }
        } catch (IOException e) {
            this.errors.add(e.getMessage());
        }
    }

    private boolean receive(Node node, File file, boolean z) {
        if (this.p.cancelled()) {
            return false;
        }
        try {
            if (node.dir) {
                List<Node> listChildren = children(node);
                if (!file.mkdir()) {
                    throw new IOException("Cannot create folder");
                }
                HashSet hashSet = new HashSet();
                boolean zReceive = true;
                for (Node node2 : listChildren) {
                    zReceive &= receive(node2, new File(file, unique(safe(node2.name), hashSet)), z);
                }
                if (z && zReceive) {
                    removeIfEmpty(node);
                }
                return zReceive;
            }
            download(node, file);
            this.files++;
            this.written.add(file);
            if (!z) {
                return true;
            }
            if (node.size < 0) {
                this.errors.add("Copied a 4 GB+ file, but kept the original because its size could not be checked");
                return true;
            }
            if (this.mtp.deleteObject(node.handle)) {
                return true;
            }
            this.errors.add(node.name + ": copied, but could not remove the original");
            return true;
        } catch (Exception e) {
            fail(node.name, e);
            return false;
        }
    }

    void copyOnPhone(List<Node> list, Node node, boolean z) {
        Iterator<Node> it = list.iterator();
        while (it.hasNext()) {
            this.total += measure(it.next()) * 2;
        }
        try {
            Set<String> setNames = names(node);
            for (Node node2 : list) {
                if (!this.p.cancelled()) {
                    copy(node2, node, unique(node2.name, setNames), z);
                } else {
                    return;
                }
            }
        } catch (IOException e) {
            this.errors.add(e.getMessage());
        }
    }

    private boolean copy(Node node, Node node2, String str, boolean z) {
        if (this.p.cancelled()) {
            return false;
        }
        try {
            if (node.dir) {
                List<Node> listChildren = children(node);
                Node nodeMkdir = mkdir(node2, str);
                HashSet hashSet = new HashSet();
                boolean zCopy = true;
                for (Node node3 : listChildren) {
                    zCopy &= copy(node3, nodeMkdir, unique(node3.name, hashSet), z);
                }
                if (z && zCopy) {
                    removeIfEmpty(node);
                }
                return zCopy;
            }
            File fileTempFile = tempFile(node);
            try {
                download(node, fileTempFile);
                boolean z2 = fileTempFile.length() >= splitAt;
                upload(fileTempFile, node2, str);
                fileTempFile.delete();
                this.files++;
                if (!z || z2 || this.mtp.deleteObject(node.handle)) {
                    return true;
                }
                this.errors.add(node.name + ": copied, but could not remove the original");
                return true;
            } catch (Throwable th) {
                fileTempFile.delete();
                throw th;
            }
        } catch (Exception e) {
            fail(node.name, e);
            return false;
        }
    }

    private void fail(String str, Exception exc) {
        if (!this.p.cancelled()) {
            this.errors.add(str + ": " + exc.getMessage());
        }
    }

    private void removeIfEmpty(Node node) {
        int[] objectHandles = this.mtp.getObjectHandles(node.storage, 0, node.handle);
        if (objectHandles == null || objectHandles.length != 0) {
            return;
        }
        this.mtp.deleteObject(node.handle);
    }

    boolean delete(Node node) {
        if (this.mtp.deleteObject(node.handle)) {
            return true;
        }
        if (!node.dir) {
            return false;
        }
        try {
            for (Node node2 : children(node)) {
                if (this.p.cancelled()) {
                    return false;
                }
                delete(node2);
            }
            return this.mtp.deleteObject(node.handle);
        } catch (IOException e) {
            return false;
        }
    }

    void rename(Node node, Node node2, String str) throws Exception {
        if (node.dir) {
            throw new IOException("Folders on the other phone cannot be renamed over USB");
        }
        if (names(node2).contains(str.toLowerCase(Locale.ROOT))) {
            throw new IOException("That name is already used");
        }
        long j = node.size;
        if (j < 0 || j >= splitAt) {
            throw new IOException("Files this big cannot be renamed over USB");
        }
        this.total = Math.max(0L, node.size) * 2;
        File fileTempFile = tempFile(node);
        try {
            download(node, fileTempFile);
            upload(fileTempFile, node2, str);
            fileTempFile.delete();
            if (!this.mtp.deleteObject(node.handle)) {
                throw new IOException("New copy made, but the old file could not be removed");
            }
        } catch (Throwable th) {
            fileTempFile.delete();
            throw th;
        }
    }

    private File tempFile(Node node) throws IOException {
        this.temp.mkdirs();
        if (this.temp.getUsableSpace() < node.size + 16777216) {
            throw new IOException("Not enough free space on this phone for a temporary copy");
        }
        return new File(this.temp, "move.tmp");
    }

    Node mkdir(Node node, String str) throws IOException {
        MtpObjectInfo mtpObjectInfoSendObjectInfo = this.mtp.sendObjectInfo(new MtpObjectInfo.Builder().setStorageId(node.storage).setParent(node.handle).setFormat(FOLDER).setAssociationType(1).setName(str).setCompressedSize(0L).build());
        if (mtpObjectInfoSendObjectInfo == null) {
            throw new IOException("The other phone refused to create folder " + str);
        }
        return new Node(node.storage, mtpObjectInfoSendObjectInfo.getObjectHandle(), str, true, 0L, 0L);
    }

    void download(final Node node, File file) throws IOException {
        if (node.size < 0) {
        }
        File parentFile = file.getAbsoluteFile().getParentFile();
        if (parentFile.getUsableSpace() > 0 && parentFile.getUsableSpace() < node.size) {
            throw new IOException("Not enough free space on this phone");
        }
        final File file2 = new File(file.getPath() + ".part");
        final boolean[] zArr = {false};
        final long j = this.done;
        Thread thread = new Thread() { // from class: com.x4d.archiver.Mover.1
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() {
                while (!zArr[0]) {
                    Mover.this.p.update(j + file2.length(), Mover.this.total, node.name);
                    try {
                        Thread.sleep(300L);
                    } catch (InterruptedException e) {
                        return;
                    }
                }
            }
        };
        thread.start();
        if (this.report != null) {
            this.report.file(false, null, node.name, node.size, this.files + 1, this.count, j, this.total);
        }
        try {
            long j2 = node.size;
            long j3 = splitAt;
            if (j2 < 0 || j2 >= splitAt) {
                readInChunks(node, file2);
            } else if (!this.mtp.importFile(node.handle, file2.getAbsolutePath())) {
                throw new IOException("Download failed");
            }
            file2.length();
            long j4 = node.size;
            if (j4 >= 0 && file2.length() != j4) {
                throw new IOException("Incomplete download");
            }
            if (!file2.renameTo(file)) {
                throw new IOException("Cannot save here");
            }
            zArr[0] = true;
            thread.interrupt();
            try {
                thread.join();
            } catch (InterruptedException e) {
            }
            this.done = Math.max(0L, node.size) + j;
        } catch (Throwable th) {
            zArr[0] = true;
            thread.interrupt();
            try {
                thread.join();
            } catch (InterruptedException e2) {
            }
            file2.delete();
            throw th;
        }
    }

    private void readInChunks(Node node, File file) throws IOException {
        if (node.size < 0) {
            readUnknown(node, file);
            return;
        }
        FileOutputStream fileOutputStream = new FileOutputStream(file);
        try {
            byte[] bArr = new byte[1048576];
            long j = 0;
            while (j < node.size) {
                if (this.p.cancelled()) {
                    throw new IOException("Cancelled");
                }
                long partialObject64 = this.mtp.getPartialObject64(node.handle, j, Math.min(bArr.length, node.size - j), bArr);
                if (partialObject64 <= 0) {
                    throw new IOException("Download stopped early");
                }
                fileOutputStream.write(bArr, 0, (int) partialObject64);
                j += partialObject64;
            }
            fileOutputStream.close();
        } catch (Throwable th) {
            fileOutputStream.close();
            throw th;
        }
    }

    int upload(File file, Node node, String str) throws Exception {
        long length = file.length();
        if (length < splitAt) {
            return send(file, 0L, length, node, str);
        }
        String strFolderOf = this.report == null ? null : this.report.folderOf(node);
        if (strFolderOf == null) {
            throw new IOException("Files of 4 GB or more can only go to the other phone's internal storage");
        }
        MtpStorageInfo storageInfo = this.mtp.getStorageInfo(node.storage);
        if (storageInfo != null && storageInfo.getFreeSpace() < partSize + length) {
            throw new IOException("Not enough free space on the other phone");
        }
        String strSubstring = str.length() > 60 ? str.substring(0, 60) : str;
        String string = Long.toString(System.currentTimeMillis(), 36);
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        ArrayList arrayList3 = new ArrayList();
        for (long j = 0; j < length; j += partSize) {
            try {
                if (this.p.cancelled()) {
                    throw new IOException("Cancelled");
                }
                long jMin = Math.min(partSize, length - j);
                String str2 = strSubstring + "." + string + ".x4dpart" + (arrayList.size() + 1);
                arrayList3.add(Integer.valueOf(send(file, j, jMin, node, str2)));
                arrayList.add(str2);
                arrayList2.add(Long.valueOf(jMin));
            } catch (Throwable th) {
                Iterator it = arrayList3.iterator();
                while (it.hasNext()) {
                    this.mtp.deleteObject(((Integer) it.next()).intValue());
                }
                throw th;
            }
        }
        this.report.join(strFolderOf, str, arrayList, arrayList2);
        this.split.add(str);
        return 0;
    }

    private int send(File file, long j, final long j2, Node node, final String str) throws Exception {
        MtpObjectInfo mtpObjectInfoSendObjectInfo;
        boolean z;
        final long j3 = this.done;
        if (this.report != null) {
            this.report.file(true, node, str, j2, this.files + 1, this.count, j3, this.total);
        }
        final FileInputStream fileInputStream = new FileInputStream(file);
        fileInputStream.getChannel().position(j);
        synchronized (WIRE) {
            mtpObjectInfoSendObjectInfo = this.mtp.sendObjectInfo(new MtpObjectInfo.Builder().setStorageId(node.storage).setParent(node.handle).setFormat(12288).setName(str).setCompressedSize(j2).build());
            if (mtpObjectInfoSendObjectInfo == null) {
                fileInputStream.close();
                throw new IOException("The other phone refused the file");
            }
            final ParcelFileDescriptor[] parcelFileDescriptorArrCreatePipe = ParcelFileDescriptor.createPipe();
            Thread thread = new Thread() { // from class: com.x4d.archiver.Mover.2
                @Override // java.lang.Thread, java.lang.Runnable
                public void run() {
                    int i;
                    try {
                        ParcelFileDescriptor.AutoCloseOutputStream autoCloseOutputStream = new ParcelFileDescriptor.AutoCloseOutputStream(parcelFileDescriptorArrCreatePipe[1]);
                        byte[] bArr = new byte[262144];
                        long j4 = 0;
                        long j5 = 0;
                        try {
                            long j6 = j2;
                            while (j6 > 0 && (i = fileInputStream.read(bArr, 0, (int) Math.min(bArr.length, j6))) > 0) {
                                j6 -= (long) i;
                                autoCloseOutputStream.write(bArr, 0, i);
                                j4 += (long) i;
                                if (System.currentTimeMillis() - j5 > 300) {
                                    long jCurrentTimeMillis = System.currentTimeMillis();
                                    Mover.this.p.update(j3 + j4, Mover.this.total, str);
                                    j5 = jCurrentTimeMillis;
                                }
                            }
                            autoCloseOutputStream.close();
                            fileInputStream.close();
                        } catch (Throwable th) {
                            autoCloseOutputStream.close();
                            fileInputStream.close();
                            throw th;
                        }
                    } catch (IOException e) {
                    }
                }
            };
            thread.start();
            boolean zSendObject = false;
            try {
                zSendObject = this.mtp.sendObject(mtpObjectInfoSendObjectInfo.getObjectHandle(), j2, parcelFileDescriptorArrCreatePipe[0]);
                if (zSendObject) {
                    MtpObjectInfo objectInfo = this.mtp.getObjectInfo(mtpObjectInfoSendObjectInfo.getObjectHandle());
                    z = objectInfo != null && objectInfo.getCompressedSizeLong() == j2;
                } else {
                    z = zSendObject;
                }
                parcelFileDescriptorArrCreatePipe[0].close();
                thread.join();
                if (!z) {
                    this.mtp.deleteObject(mtpObjectInfoSendObjectInfo.getObjectHandle());
                }
                if (!z) {
                    throw new IOException("Sending failed");
                }
            } catch (Throwable th) {
                parcelFileDescriptorArrCreatePipe[0].close();
                thread.join();
                if (!zSendObject) {
                    this.mtp.deleteObject(mtpObjectInfoSendObjectInfo.getObjectHandle());
                }
                throw th;
            }
        }
        this.done = j3 + j2;
        return mtpObjectInfoSendObjectInfo.getObjectHandle();
    }
}
