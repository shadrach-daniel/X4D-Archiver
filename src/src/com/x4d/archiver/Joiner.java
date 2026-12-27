package com.x4d.archiver;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.HashSet;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;

/* JADX INFO: loaded from: classes3.dex */
final class Joiner {

    interface Progress {
        void update(long j, long j2);
    }

    Joiner() {
    }

    static File next(File file, Set<String> set) {
        File[] fileArrListFiles = new File(file, "Download/.x4d-usb").listFiles();
        if (fileArrListFiles != null) {
            for (File file2 : fileArrListFiles) {
                if (file2.getName().startsWith("join-") && !set.contains(file2.getName()) && load(file2) != null) {
                    return file2;
                }
            }
        }
        return null;
    }

    static Properties load(File file) {
        try {
            Properties properties = new Properties();
            FileInputStream fileInputStream = new FileInputStream(file);
            try {
                properties.load(fileInputStream);
                fileInputStream.close();
                int i = Integer.parseInt(properties.getProperty("count"));
                long j = 0;
                for (int i2 = 0; i2 < i; i2++) {
                    if (properties.getProperty("part." + i2) == null) {
                        return null;
                    }
                    j += Long.parseLong(properties.getProperty("size." + i2));
                }
                if (properties.getProperty("name") == null || properties.getProperty("folder") == null || j != Long.parseLong(properties.getProperty("total"))) {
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

    static File join(File file, File file2, Progress progress) throws IOException {
        Properties propertiesLoad = load(file2);
        if (propertiesLoad == null) {
            throw new IOException("The instructions are incomplete");
        }
        File file3 = new File(file, propertiesLoad.getProperty("folder"));
        int i = Integer.parseInt(propertiesLoad.getProperty("count"));
        long j = Long.parseLong(propertiesLoad.getProperty("total"));
        File[] fileArr = new File[i];
        long[] jArr = new long[i];
        for (int i2 = 0; i2 < i; i2++) {
            fileArr[i2] = new File(file3, propertiesLoad.getProperty("part." + i2));
            jArr[i2] = Long.parseLong(propertiesLoad.getProperty("size." + i2));
        }
        File file4 = fileArr[0];
        if (!file4.exists()) {
            file2.delete();
            throw new IOException("The pieces of " + propertiesLoad.getProperty("name") + " are no longer there");
        }
        long j2 = 0;
        int i3 = 0;
        while (i3 < i) {
            if (!(i3 > 0 && fileArr[i3].exists() && fileArr[i3].length() == jArr[i3]) && file4.length() < jArr[i3] + j2) {
                throw new IOException("A piece of " + propertiesLoad.getProperty("name") + " is missing");
            }
            j2 += jArr[i3];
            i3++;
        }
        byte[] bArr = new byte[1048576];
        long j3 = jArr[0];
        for (int i4 = 1; i4 < i; i4++) {
            if (fileArr[i4].exists() && fileArr[i4].length() == jArr[i4]) {
                RandomAccessFile randomAccessFile = new RandomAccessFile(file4, "rw");
                try {
                    randomAccessFile.setLength(j3);
                    randomAccessFile.seek(j3);
                    FileInputStream fileInputStream = new FileInputStream(fileArr[i4]);
                    long j4 = j3;
                    while (true) {
                        try {
                            int i5 = fileInputStream.read(bArr);
                            if (i5 <= 0) {
                                break;
                            }
                            randomAccessFile.write(bArr, 0, i5);
                            j4 += (long) i5;
                            progress.update(j4, j);
                        } catch (Throwable th) {
                            fileInputStream.close();
                            throw th;
                        }
                        randomAccessFile.close();
                        throw th;
                    }
                    fileInputStream.close();
                    randomAccessFile.getFD().sync();
                    randomAccessFile.close();
                    if (file4.length() != jArr[i4] + j3) {
                        throw new IOException("Could not write the whole file. Check free space.");
                    }
                    fileArr[i4].delete();
                } catch (Throwable th2) {
                    randomAccessFile.close();
                    throw th2;
                }
            }
            j3 += jArr[i4];
        }
        if (file4.length() != j) {
            throw new IOException("The joined file has the wrong size");
        }
        HashSet hashSet = new HashSet();
        String[] list = file3.list();
        if (list != null) {
            for (String str : list) {
                hashSet.add(str.toLowerCase(Locale.ROOT));
            }
        }
        File file5 = new File(file3, Mover.unique(propertiesLoad.getProperty("name"), hashSet));
        if (!file4.renameTo(file5)) {
            throw new IOException("Could not name the joined file");
        }
        file2.delete();
        return file5;
    }
}
