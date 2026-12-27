package com.x4d.archiver;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.cert.Certificate;

/* JADX INFO: loaded from: classes11.dex */
final class V2Sign {
    V2Sign() {
    }

    static void sign(File file, File file2, PrivateKey privateKey, Certificate certificate) throws Exception {
        RandomAccessFile randomAccessFile = new RandomAccessFile(file, "r");
        try {
            long length = randomAccessFile.length() - 22;
            byte[] bArr = new byte[22];
            randomAccessFile.seek(length);
            randomAccessFile.readFully(bArr);
            long j = 4294967295L & ((long) ByteBuffer.wrap(bArr).order(ByteOrder.LITTLE_ENDIAN).getInt(16));
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            int i = 0;
            byte[] bArr2 = new byte[1048576];
            for (long[] jArr : new long[][]{new long[]{0, j}, new long[]{j, length}, new long[]{length, 22 + length}}) {
                for (long length2 = jArr[0]; length2 < jArr[1]; length2 += (long) bArr2.length) {
                    int iMin = (int) Math.min(bArr2.length, jArr[1] - length2);
                    randomAccessFile.seek(length2);
                    randomAccessFile.readFully(bArr2, 0, iMin);
                    messageDigest.update((byte) -91);
                    messageDigest.update(le(iMin, 4));
                    messageDigest.update(bArr2, 0, iMin);
                    byteArrayOutputStream.write(messageDigest.digest());
                    i++;
                }
            }
            messageDigest.update((byte) 90);
            messageDigest.update(le(i, 4));
            byte[] bArrJoin = join(lp(lp(le(259L, 4), lp(messageDigest.digest(byteArrayOutputStream.toByteArray())))), lp(lp(certificate.getEncoded())), lp(new byte[0][]));
            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initSign(privateKey);
            signature.update(bArrJoin);
            byte[] bArrLp = lp(lp(lp(bArrJoin), lp(lp(le(259L, 4), lp(signature.sign()))), lp(certificate.getPublicKey().getEncoded())));
            byte[] bArrJoin2 = join(le(bArrLp.length + 4, 8), le(1896449818L, 4), bArrLp);
            byte[] bArrLe = le(bArrJoin2.length + 24, 8);
            byte[] bArrJoin3 = join(bArrLe, bArrJoin2, bArrLe, "APK Sig Block 42".getBytes("US-ASCII"));
            FileOutputStream fileOutputStream = new FileOutputStream(file2);
            try {
                copy(randomAccessFile, fileOutputStream, 0L, j, bArr2);
                fileOutputStream.write(bArrJoin3);
                copy(randomAccessFile, fileOutputStream, j, length, bArr2);
                System.arraycopy(le(((long) bArrJoin3.length) + j, 4), 0, bArr, 16, 4);
                fileOutputStream.write(bArr);
                fileOutputStream.close();
                randomAccessFile.close();
            } catch (Throwable th) {
                fileOutputStream.close();
                throw th;
            }
        } catch (Throwable th2) {
            randomAccessFile.close();
            throw th2;
        }
    }

    private static void copy(RandomAccessFile randomAccessFile, OutputStream outputStream, long j, long j2, byte[] bArr) throws IOException {
        randomAccessFile.seek(j);
        while (j < j2) {
            int iMin = (int) Math.min(bArr.length, j2 - j);
            randomAccessFile.readFully(bArr, 0, iMin);
            outputStream.write(bArr, 0, iMin);
            j += (long) iMin;
        }
    }

    private static byte[] le(long j, int i) {
        byte[] bArr = new byte[i];
        for (int i2 = 0; i2 < i; i2++) {
            bArr[i2] = (byte) (j >>> (i2 * 8));
        }
        return bArr;
    }

    private static byte[] join(byte[]... bArr) throws IOException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        for (byte[] bArr2 : bArr) {
            byteArrayOutputStream.write(bArr2);
        }
        return byteArrayOutputStream.toByteArray();
    }

    private static byte[] lp(byte[]... bArr) throws IOException {
        byte[] bArrJoin = join(bArr);
        return join(le(bArrJoin.length, 4), bArrJoin);
    }
}
