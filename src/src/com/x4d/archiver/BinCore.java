package com.x4d.archiver;

import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.zip.CRC32;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;

/* JADX INFO: loaded from: classes13.dex */
final class BinCore {
    static final String MANIFEST = "parts.x4d";
    private final File file;
    private final RandomAccessFile in;
    private final long length;
    private final TreeMap<Long, Byte> edits = new TreeMap<>();
    private final ArrayList<TreeMap<Long, Byte>> undo = new ArrayList<>();

    BinCore(File file) throws IOException {
        this.file = file;
        this.in = new RandomAccessFile(file, "r");
        this.length = this.in.length();
    }

    void close() {
        try {
            this.in.close();
        } catch (IOException e) {
        }
    }

    long length() {
        return this.length;
    }

    File file() {
        return this.file;
    }

    synchronized boolean dirty() {
        return !this.edits.isEmpty();
    }

    synchronized int changes() {
        return this.edits.size();
    }

    synchronized boolean edited(long j) {
        return this.edits.containsKey(Long.valueOf(j));
    }

    /* JADX WARN: Code duplicated, block: B:8:0x000f A[Catch: all -> 0x0069, TRY_LEAVE, TryCatch #0 {, blocks: (B:5:0x0007, B:12:0x0015, B:13:0x0044, B:15:0x004a, B:8:0x000f), top: B:21:0x0007 }] */
    synchronized byte[] read(long j, int i) throws IOException {
        byte[] bArr;
        if (j < 0) {
            bArr = new byte[0];
        } else if (j >= this.length || i <= 0) {
            bArr = new byte[0];
        } else {
            byte[] bArr2 = new byte[(int) Math.min(i, this.length - j)];
            this.in.seek(j);
            this.in.readFully(bArr2);
            for (Map.Entry<Long, Byte> entry : this.edits.subMap(Long.valueOf(j), true, Long.valueOf(((long) bArr2.length) + j), false).entrySet()) {
                bArr2[(int) (entry.getKey().longValue() - j)] = entry.getValue().byteValue();
            }
            bArr = bArr2;
        }
        return bArr;
    }

    synchronized void write(long j, byte[] bArr) throws IOException {
        if (j >= 0) {
            if (((long) bArr.length) + j <= this.length) {
                byte[] bArr2 = read(j, bArr.length);
                TreeMap<Long, Byte> treeMap = new TreeMap<>();
                for (int i = 0; i < bArr.length; i++) {
                    if (bArr2[i] != bArr[i]) {
                        treeMap.put(Long.valueOf(((long) i) + j), this.edits.get(Long.valueOf(((long) i) + j)));
                        this.edits.put(Long.valueOf(((long) i) + j), Byte.valueOf(bArr[i]));
                    }
                }
                if (!treeMap.isEmpty()) {
                    this.undo.add(treeMap);
                }
            }
        }
        throw new IOException("Past the end of the file");
    }

    synchronized long undo() {
        long jLongValue;
        if (this.undo.isEmpty()) {
            jLongValue = -1;
        } else {
            TreeMap<Long, Byte> treeMapRemove = this.undo.remove(this.undo.size() - 1);
            for (Map.Entry<Long, Byte> entry : treeMapRemove.entrySet()) {
                if (entry.getValue() == null) {
                    this.edits.remove(entry.getKey());
                } else {
                    this.edits.put(entry.getKey(), entry.getValue());
                }
            }
            jLongValue = treeMapRemove.firstKey().longValue();
        }
        return jLongValue;
    }

    synchronized void save() throws IOException {
        RandomAccessFile randomAccessFile = new RandomAccessFile(this.file, "rw");
        try {
            for (Map.Entry<Long, Byte> entry : this.edits.entrySet()) {
                randomAccessFile.seek(entry.getKey().longValue());
                randomAccessFile.write(entry.getValue().byteValue());
            }
            randomAccessFile.getFD().sync();
            randomAccessFile.close();
            this.edits.clear();
            this.undo.clear();
        } catch (Throwable th) {
            randomAccessFile.close();
            throw th;
        }
    }

    private static int lower(int i) {
        return (i < 65 || i > 90) ? i : i + 32;
    }

    private long scan(byte[] bArr, long j, long j2, boolean z) throws IOException {
        while (j < j2) {
            byte[] bArr2 = read(j, (bArr.length + 262144) - 1);
            if (bArr2.length < bArr.length) {
                break;
            }
            for (int i = 0; bArr.length + i <= bArr2.length && i < 262144 && ((long) i) + j < j2; i++) {
                int i2 = 0;
                while (i2 < bArr.length) {
                    if (z) {
                        if (lower(bArr2[i + i2]) != lower(bArr[i2])) {
                            break;
                        }
                        i2++;
                    } else {
                        if (bArr2[i + i2] != bArr[i2]) {
                            break;
                        }
                        i2++;
                    }
                }
                if (i2 == bArr.length) {
                    return ((long) i) + j;
                }
            }
            j += 262144;
        }
        return -1L;
    }

    long find(byte[] bArr, long j, boolean z) throws IOException {
        if (bArr.length == 0) {
            return -1L;
        }
        long jScan = scan(bArr, Math.max(0L, j), this.length, z);
        return jScan < 0 ? scan(bArr, 0L, Math.min(j, this.length), z) : jScan;
    }

    static byte[] parseHex(String str) {
        String strReplaceAll = str.replaceAll("\\s+", "");
        if (strReplaceAll.length() == 0 || strReplaceAll.length() % 2 != 0 || !strReplaceAll.matches("[0-9a-fA-F]+")) {
            return null;
        }
        byte[] bArr = new byte[strReplaceAll.length() / 2];
        for (int i = 0; i < bArr.length; i++) {
            bArr[i] = (byte) Integer.parseInt(strReplaceAll.substring(i * 2, (i * 2) + 2), 16);
        }
        return bArr;
    }

    static final class Text {
        final long off;
        final String value;

        Text(long j, String str) {
            this.off = j;
            this.value = str;
        }
    }

    List<Text> strings(String str, int i) throws IOException {
        ArrayList arrayList = new ArrayList();
        String lowerCase = str.toLowerCase(Locale.ROOT);
        StringBuilder sb = new StringBuilder();
        long j = 0;
        long length = 0;
        while (length < this.length && arrayList.size() < i) {
            byte[] bArr = read(length, 65536);
            for (int i2 = 0; i2 < bArr.length && arrayList.size() < i; i2++) {
                int i3 = bArr[i2] & 255;
                boolean z = i3 >= 32 && i3 < 127;
                if (z) {
                    if (sb.length() == 0) {
                        j = ((long) i2) + length;
                    }
                    sb.append((char) i3);
                }
                if ((!z && sb.length() > 0) || sb.length() >= 512 || (z && ((long) i2) + length == this.length - 1)) {
                    if (sb.length() >= 4 && sb.toString().toLowerCase(Locale.ROOT).contains(lowerCase)) {
                        arrayList.add(new Text(j, sb.toString()));
                    }
                    sb.setLength(0);
                }
            }
            length += (long) bArr.length;
        }
        return arrayList;
    }

    static final class Part {
        final String name;
        final long off;
        final long size;

        Part(long j, long j2, String str) {
            this.off = j;
            this.size = j2;
            this.name = str;
        }
    }

    private long num(long j, int i, boolean z) throws IOException {
        byte[] bArr = read(j, i);
        if (bArr.length != i) {
            throw new IOException("Truncated");
        }
        long j2 = 0;
        for (int i2 = 0; i2 < i; i2++) {
            j2 = (j2 << 8) | ((long) (bArr[z ? (i - 1) - i2 : i2] & 255));
        }
        return j2;
    }

    private boolean fits(long j, long j2) {
        return j >= 0 && j2 > 0 && j <= this.length && j2 <= this.length - j;
    }

    private boolean magic(long j, String str) throws IOException {
        byte[] bArr = read(j, str.length());
        if (bArr.length != str.length()) {
            return false;
        }
        for (int i = 0; i < bArr.length; i++) {
            if ((bArr[i] & 255) != str.charAt(i)) {
                return false;
            }
        }
        return true;
    }

    private void elfSections(List<Part> list) throws IOException {
        boolean z = num(4L, 1, true) == 2;
        boolean z2 = num(5L, 1, true) != 2;
        long jNum = num(z ? 40L : 32L, z ? 8 : 4, z2);
        int iNum = (int) num(z ? 58L : 46L, 2, z2);
        int iNum2 = (int) num(z ? 60L : 48L, 2, z2);
        int iNum3 = (int) num(z ? 62L : 50L, 2, z2);
        if (iNum2 != 0) {
            if (iNum >= (z ? 64 : 40) && fits(jNum, ((long) iNum) * ((long) iNum2)) && iNum3 < iNum2) {
                long jNum2 = num((((long) iNum3) * ((long) iNum)) + jNum + ((long) (z ? 24 : 16)), z ? 8 : 4, z2);
                int i = 1;
                while (true) {
                    int i2 = i;
                    if (i2 < iNum2) {
                        long j = jNum + (((long) i2) * ((long) iNum));
                        if (num(4 + j, 4, z2) != 8) {
                            long jNum3 = num(((long) (z ? 24 : 16)) + j, z ? 8 : 4, z2);
                            long jNum4 = num(((long) (z ? 32 : 20)) + j, z ? 8 : 4, z2);
                            if (fits(jNum3, jNum4)) {
                                byte[] bArr = read(num(j, 4, z2) + jNum2, 64);
                                StringBuilder sb = new StringBuilder();
                                for (int i3 = 0; i3 < bArr.length && bArr[i3] != 0; i3++) {
                                    char c = (char) (bArr[i3] & 255);
                                    if (!Character.isLetterOrDigit(c) && c != '.' && c != '_' && c != '-') {
                                        c = '_';
                                    }
                                    sb.append(c);
                                }
                                list.add(new Part(jNum3, jNum4, String.format(Locale.ROOT, "%02d%s.bin", Integer.valueOf(i2), sb.toString())));
                            }
                        }
                        i = i2 + 1;
                    } else {
                        return;
                    }
                }
            }
        }
    }

    private boolean bootImage(List<Part> list) throws IOException {
        String[] strArr;
        long[] jArr;
        if (!magic(0L, "ANDROID!")) {
            return false;
        }
        long jNum = num(40L, 4, true);
        long jNum2 = (jNum < 3 || jNum > 4) ? num(36L, 4, true) : 4096L;
        if (jNum2 < 512 || jNum2 > 65536) {
            return false;
        }
        if (jNum >= 3 && jNum <= 4) {
            strArr = new String[]{"kernel.bin", "ramdisk.bin"};
            jArr = new long[]{num(8L, 4, true), num(12L, 4, true)};
        } else {
            strArr = new String[]{"kernel.bin", "ramdisk.bin", "second.bin"};
            jArr = new long[]{num(8L, 4, true), num(16L, 4, true), num(24L, 4, true)};
        }
        long j = jNum2;
        for (int i = 0; i < jArr.length; i++) {
            if (fits(j, jArr[i])) {
                list.add(new Part(j, jArr[i], strArr[i]));
            }
            j += (((jArr[i] + jNum2) - 1) / jNum2) * jNum2;
        }
        return true;
    }

    private long pngSize(long j) throws IOException {
        long j2 = 8 + j;
        while (j2 + 12 <= this.length) {
            long jNum = num(j2, 4, false);
            boolean zMagic = magic(4 + j2, "IEND");
            j2 += jNum + 12;
            if (zMagic) {
                if (j2 <= this.length) {
                    return j2 - j;
                }
                return -1L;
            }
        }
        return -1L;
    }

    private long zipSize(long j) throws IOException {
        byte[] bArr = {80, 75, 5, 6};
        long j2 = j;
        while (true) {
            long jScan = scan(bArr, j2, this.length, false);
            if (jScan < 0 || jScan + 22 > this.length) {
                break;
            }
            if (num(12 + jScan, 4, true) + num(16 + jScan, 4, true) + j == jScan) {
                return ((jScan + 22) + num(jScan + 20, 2, true)) - j;
            }
            j2 = jScan + 4;
        }
        return -1L;
    }

    private long gzipSize(long j) throws IOException {
        int iNum = (int) num(3 + j, 1, true);
        if ((iNum & 224) != 0) {
            return -1L;
        }
        long jNum = 10 + j;
        if ((iNum & 4) != 0) {
            jNum += 2 + num(jNum, 2, true);
        }
        for (int i = 8; i <= 16; i += 8) {
            if ((iNum & i) != 0) {
                while (num(jNum, 1, true) != 0) {
                    jNum++;
                }
                jNum++;
            }
        }
        if ((iNum & 2) != 0) {
            jNum += 2;
        }
        Inflater inflater = new Inflater(true);
        try {
            byte[] bArr = new byte[65536];
            long j2 = 0;
            long length = jNum;
            while (!inflater.finished()) {
                if (inflater.needsInput()) {
                    byte[] bArr2 = read(length, 65536);
                    if (bArr2.length == 0) {
                        return -1L;
                    }
                    inflater.setInput(bArr2);
                    length += (long) bArr2.length;
                }
                int iInflate = inflater.inflate(bArr);
                j2 += (long) iInflate;
                if (j2 > 1073741824 || (iInflate == 0 && inflater.needsDictionary())) {
                    return -1L;
                }
            }
            return ((jNum + inflater.getBytesRead()) + 8) - j;
        } catch (DataFormatException e) {
            return -1L;
        } finally {
            inflater.end();
        }
    }

    private long elfSize(long j) throws IOException {
        boolean z = num(4 + j, 1, true) == 2;
        boolean z2 = num(5 + j, 1, true) != 2;
        return (num(((long) (z ? 60 : 48)) + j, 2, z2) * num(((long) (z ? 58 : 46)) + j, 2, z2)) + num(((long) (z ? 40 : 32)) + j, z ? 8 : 4, z2);
    }

    /* JADX WARN: Code duplicated, block: B:48:0x00d4  */
    /* JADX WARN: Code duplicated, block: B:55:0x00f9  */
    /* JADX WARN: Code duplicated, block: B:57:0x00fd  */
    /* JADX WARN: Code duplicated, block: B:64:0x011e  */
    /* JADX WARN: Code duplicated, block: B:66:0x0122 A[Catch: IOException -> 0x0183, TryCatch #0 {IOException -> 0x0183, blocks: (B:34:0x0084, B:36:0x008e, B:50:0x00d8, B:52:0x00e2, B:59:0x0101, B:61:0x010b, B:63:0x0119, B:66:0x0122, B:68:0x012c, B:71:0x013b, B:73:0x0145, B:76:0x0154, B:78:0x015e, B:81:0x0172), top: B:89:0x0084 }] */
    /* JADX WARN: Code duplicated, block: B:69:0x0137  */
    /* JADX WARN: Code duplicated, block: B:71:0x013b A[Catch: IOException -> 0x0183, TryCatch #0 {IOException -> 0x0183, blocks: (B:34:0x0084, B:36:0x008e, B:50:0x00d8, B:52:0x00e2, B:59:0x0101, B:61:0x010b, B:63:0x0119, B:66:0x0122, B:68:0x012c, B:71:0x013b, B:73:0x0145, B:76:0x0154, B:78:0x015e, B:81:0x0172), top: B:89:0x0084 }] */
    /* JADX WARN: Code duplicated, block: B:74:0x0150  */
    /* JADX WARN: Code duplicated, block: B:76:0x0154 A[Catch: IOException -> 0x0183, TryCatch #0 {IOException -> 0x0183, blocks: (B:34:0x0084, B:36:0x008e, B:50:0x00d8, B:52:0x00e2, B:59:0x0101, B:61:0x010b, B:63:0x0119, B:66:0x0122, B:68:0x012c, B:71:0x013b, B:73:0x0145, B:76:0x0154, B:78:0x015e, B:81:0x0172), top: B:89:0x0084 }] */
    /* JADX WARN: Code duplicated, block: B:87:0x0194  */
    /* JADX WARN: Code duplicated, block: B:88:0x0197 A[PHI: r6 r12
      0x0197: PHI (r6v15 java.lang.String) = (r6v14 java.lang.String), (r6v18 java.lang.String) binds: [B:62:0x0117, B:53:0x00f3] A[DONT_GENERATE, DONT_INLINE]
      0x0197: PHI (r12v17 long) = (r12v16 long), (r12v19 long) binds: [B:62:0x0117, B:53:0x00f3] A[DONT_GENERATE, DONT_INLINE]] */
    List<Part> parts() throws IOException {
        long j;
        long j2;
        long jPngSize;
        String str;
        ArrayList arrayList = new ArrayList();
        if (magic(0L, "\u007fELF")) {
            elfSections(arrayList);
            return arrayList;
        }
        if (bootImage(arrayList)) {
            return arrayList;
        }
        long j3 = 0;
        long j4 = 0;
        while (true) {
            long j5 = j3;
            if (j5 >= this.length || arrayList.size() >= 500) {
                break;
            }
            byte[] bArr = read(j5, 262160);
            int i = 0;
            while (true) {
                int i2 = i;
                if (i2 >= Math.min(bArr.length, 262144) || arrayList.size() >= 500) {
                    break;
                }
                int i3 = bArr[i2] & 255;
                if (i3 == 137 || i3 == 100 || i3 == 80 || i3 == 31 || i3 == 127 || i3 == 83) {
                    long j6 = ((long) i2) + j5;
                    String str2 = null;
                    if (i3 != 137) {
                        if (i3 != 100) {
                            if (i3 != 80) {
                                if (i3 != 31) {
                                    if (i3 != 127) {
                                        if (i3 == 83) {
                                            jPngSize = -1;
                                        } else {
                                            jPngSize = -1;
                                        }
                                    } else if (i3 == 83) {
                                        jPngSize = -1;
                                    } else {
                                        jPngSize = -1;
                                    }
                                } else if (i3 != 127) {
                                    if (i3 == 83) {
                                        jPngSize = -1;
                                    } else {
                                        jPngSize = -1;
                                    }
                                } else if (i3 == 83) {
                                    jPngSize = -1;
                                } else {
                                    jPngSize = -1;
                                }
                            } else if (i3 != 31) {
                                if (i3 != 127) {
                                    if (i3 == 83) {
                                        jPngSize = -1;
                                    } else {
                                        jPngSize = -1;
                                    }
                                } else if (i3 == 83) {
                                    jPngSize = -1;
                                } else {
                                    jPngSize = -1;
                                }
                            } else if (i3 != 127) {
                                if (i3 == 83) {
                                    jPngSize = -1;
                                } else {
                                    jPngSize = -1;
                                }
                            } else if (i3 == 83) {
                                jPngSize = -1;
                            } else {
                                jPngSize = -1;
                            }
                        } else if (i3 != 80) {
                            if (i3 != 31) {
                                if (i3 != 127) {
                                    if (i3 == 83) {
                                        jPngSize = -1;
                                    } else {
                                        jPngSize = -1;
                                    }
                                } else if (i3 == 83) {
                                    jPngSize = -1;
                                } else {
                                    jPngSize = -1;
                                }
                            } else if (i3 != 127) {
                                if (i3 == 83) {
                                    jPngSize = -1;
                                } else {
                                    jPngSize = -1;
                                }
                            } else if (i3 == 83) {
                                jPngSize = -1;
                            } else {
                                jPngSize = -1;
                            }
                        } else if (i3 != 31) {
                            if (i3 != 127) {
                                if (i3 == 83) {
                                    jPngSize = -1;
                                } else {
                                    jPngSize = -1;
                                }
                            } else if (i3 == 83) {
                                jPngSize = -1;
                            } else {
                                jPngSize = -1;
                            }
                        } else if (i3 != 127) {
                            if (i3 == 83) {
                                jPngSize = -1;
                            } else {
                                jPngSize = -1;
                            }
                        } else if (i3 == 83) {
                            jPngSize = -1;
                        } else {
                            jPngSize = -1;
                        }
                    } else {
                        try {
                            if (magic(j6, "\u0089PNG\r\n\u001a\n")) {
                                jPngSize = pngSize(j6);
                                str2 = "png";
                            } else if (i3 != 100 && magic(j6, "dex\n0")) {
                                jPngSize = num(32 + j6, 4, true);
                                str = "dex";
                                if (jPngSize < 112) {
                                    jPngSize = -1;
                                    str2 = "dex";
                                } else {
                                    str2 = str;
                                }
                            } else if (i3 != 80 && j6 >= j4 && magic(j6, "PK\u0003\u0004")) {
                                jPngSize = zipSize(j6);
                                str = "zip";
                                if (jPngSize > 0) {
                                    j4 = j6 + jPngSize;
                                    str2 = "zip";
                                } else {
                                    str2 = str;
                                }
                            } else if (i3 != 31 && magic(j6, "\u001f\u008b\b")) {
                                jPngSize = gzipSize(j6);
                                str2 = "gz";
                            } else if (i3 != 127 && magic(j6, "\u007fELF")) {
                                jPngSize = elfSize(j6);
                                str2 = "so";
                            } else if (i3 == 83 || !magic(j6, "SQLite format 3\u0000")) {
                                jPngSize = -1;
                            } else {
                                long jNum = num(16 + j6, 2, false);
                                if (jNum == 1) {
                                    jNum = 65536;
                                }
                                jPngSize = num(28 + j6, 4, false) * jNum;
                                str2 = "db";
                            }
                        } catch (IOException e) {
                            j = -1;
                            j2 = j4;
                        }
                    }
                    j = jPngSize;
                    j2 = j4;
                    if (str2 != null && fits(j6, j) && (j6 != 0 || j != this.length)) {
                        arrayList.add(new Part(j6, j, String.format(Locale.ROOT, "%08X.%s", Long.valueOf(j6), str2)));
                    }
                    j4 = j2;
                }
                i = i2 + 1;
            }
            j3 = 262144 + j5;
        }
        return arrayList;
    }

    void export(List<Part> list, File file) throws IOException {
        if (!file.isDirectory() && !file.mkdirs()) {
            throw new IOException("Cannot create " + file.getPath());
        }
        StringBuilder sb = new StringBuilder("X4DPARTS\t" + this.length + "\n");
        for (Part part : list) {
            CRC32 crc32 = new CRC32();
            FileOutputStream fileOutputStream = new FileOutputStream(new File(file, part.name));
            long length = 0;
            while (length < part.size) {
                try {
                    byte[] bArr = read(part.off + length, (int) Math.min(65536L, part.size - length));
                    fileOutputStream.write(bArr);
                    crc32.update(bArr);
                    length += (long) bArr.length;
                } catch (Throwable th) {
                    fileOutputStream.close();
                    throw th;
                }
            }
            fileOutputStream.close();
            sb.append(part.off).append('\t').append(part.size).append('\t').append(crc32.getValue()).append('\t').append(part.name).append('\n');
        }
        FileOutputStream fileOutputStream2 = new FileOutputStream(new File(file, MANIFEST));
        try {
            fileOutputStream2.write(sb.toString().getBytes("UTF-8"));
        } finally {
            fileOutputStream2.close();
        }
    }

    String putBack(File file) throws IOException {
        int i = 0;
        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(new FileInputStream(new File(file, MANIFEST)), "UTF-8"));
        StringBuilder sb = new StringBuilder();
        try {
            String line = bufferedReader.readLine();
            if (line == null || !line.equals("X4DPARTS\t" + this.length)) {
                throw new IOException("These parts were extracted from a different file");
            }
            while (true) {
                String line2 = bufferedReader.readLine();
                if (line2 == null) {
                    break;
                }
                String[] strArrSplit = line2.split("\t");
                if (strArrSplit.length == 4) {
                    long j = Long.parseLong(strArrSplit[0]);
                    long j2 = Long.parseLong(strArrSplit[1]);
                    File file2 = new File(file, new File(strArrSplit[3]).getName());
                    if (file2.isFile() && fits(j, j2)) {
                        CRC32 crc32 = new CRC32();
                        FileInputStream fileInputStream = new FileInputStream(file2);
                        byte[] bArr = new byte[65536];
                        while (true) {
                            try {
                                int i2 = fileInputStream.read(bArr);
                                if (i2 <= 0) {
                                    break;
                                }
                                crc32.update(bArr, 0, i2);
                            } catch (Throwable th) {
                                fileInputStream.close();
                                throw th;
                            }
                            bufferedReader.close();
                            throw th;
                        }
                        fileInputStream.close();
                        if (crc32.getValue() == Long.parseLong(strArrSplit[2])) {
                            continue;
                        } else if (file2.length() != j2) {
                            sb.append(file2.getName()).append(": skipped, size changed from ").append(j2).append(" to ").append(file2.length()).append(" bytes\n");
                        } else if (j2 > 67108864) {
                            sb.append(file2.getName()).append(": skipped, larger than 64 MB\n");
                        } else {
                            byte[] bArr2 = new byte[(int) j2];
                            DataInputStream dataInputStream = new DataInputStream(new FileInputStream(file2));
                            try {
                                dataInputStream.readFully(bArr2);
                                dataInputStream.close();
                                write(j, bArr2);
                                i++;
                                sb.append(file2.getName()).append(": applied\n");
                            } catch (Throwable th2) {
                                dataInputStream.close();
                                throw th2;
                            }
                        }
                    }
                }
            }
            bufferedReader.close();
            if (sb.length() == 0) {
                return "No part has changed.";
            }
            return i > 0 ? sb.append("\nTap Save to keep the changes.").toString() : sb.toString();
        } catch (Throwable th3) {
            bufferedReader.close();
            throw th3;
        }
    }
}
