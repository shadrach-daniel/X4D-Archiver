package com.x4d.archiver;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.pdf.PdfRenderer;
import android.media.MediaMetadataRetriever;
import android.media.ThumbnailUtils;
import android.os.Handler;
import android.os.Looper;
import android.os.ParcelFileDescriptor;
import android.util.LruCache;
import android.widget.ImageView;
import java.io.File;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/* JADX INFO: loaded from: classes.dex */
public class Thumbs {
    static final LruCache<String, Preview> cache = new LruCache<>(150);
    static final ExecutorService pool = Executors.newFixedThreadPool(2);
    static final Handler ui = new Handler(Looper.getMainLooper());

    static class Preview {
        Drawable icon;
        String info = "";

        Preview() {
        }
    }

    static void load(final Context context, final File file, final int i, final int i2, final ImageView imageView, final Runnable runnable) {
        final String str = file.getPath() + "|" + file.lastModified() + "|" + file.length();
        imageView.setTag(str);
        if (cache.get(str) == null) {
            pool.execute(new Runnable() { // from class: com.x4d.archiver.Thumbs.1
                @Override // java.lang.Runnable
                public void run() {
                    if (str.equals(imageView.getTag()) && Thumbs.cache.get(str) == null) {
                        Preview preview = new Preview();
                        try {
                            Thumbs.make(context, file, i, i2, preview);
                        } catch (Throwable th) {
                        }
                        Thumbs.cache.put(str, preview);
                        if (preview.icon != null || preview.info.length() > 0) {
                            Thumbs.ui.post(runnable);
                        }
                    }
                }
            });
        }
    }

    static Preview get(File file) {
        return cache.get(file.getPath() + "|" + file.lastModified() + "|" + file.length());
    }

    static void make(Context context, File file, int i, int i2, Preview preview) throws Exception {
        Bitmap bitmapCreateBitmap;
        if (i == 6) {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(file.getPath(), options);
            if (options.outWidth > 0) {
                preview.info = options.outWidth + "x" + options.outHeight;
                options.inSampleSize = 1;
                while (Math.min(options.outWidth, options.outHeight) / (options.inSampleSize * 2) >= i2) {
                    options.inSampleSize *= 2;
                }
                options.inJustDecodeBounds = false;
                bitmapCreateBitmap = BitmapFactory.decodeFile(file.getPath(), options);
            } else {
                return;
            }
        } else if (i == 8) {
            MediaMetadataRetriever mediaMetadataRetriever = new MediaMetadataRetriever();
            try {
                mediaMetadataRetriever.setDataSource(file.getPath());
                bitmapCreateBitmap = mediaMetadataRetriever.getFrameAtTime();
                mediaMetadataRetriever.release();
            } catch (Throwable th) {
                mediaMetadataRetriever.release();
                throw th;
            }
        } else if (i == 5) {
            ParcelFileDescriptor parcelFileDescriptorOpen = ParcelFileDescriptor.open(file, 268435456);
            PdfRenderer pdfRenderer = new PdfRenderer(parcelFileDescriptorOpen);
            PdfRenderer.Page pageOpenPage = pdfRenderer.openPage(0);
            bitmapCreateBitmap = Bitmap.createBitmap(i2, i2, Bitmap.Config.ARGB_8888);
            bitmapCreateBitmap.eraseColor(-1);
            pageOpenPage.render(bitmapCreateBitmap, null, null, 1);
            pageOpenPage.close();
            pdfRenderer.close();
            parcelFileDescriptorOpen.close();
        } else {
            if (i == 2) {
                PackageManager packageManager = context.getPackageManager();
                PackageInfo packageArchiveInfo = packageManager.getPackageArchiveInfo(file.getPath(), 0);
                if (packageArchiveInfo != null) {
                    packageArchiveInfo.applicationInfo.sourceDir = file.getPath();
                    packageArchiveInfo.applicationInfo.publicSourceDir = file.getPath();
                    preview.info = packageArchiveInfo.versionName == null ? "" : packageArchiveInfo.versionName;
                    preview.icon = packageArchiveInfo.applicationInfo.loadIcon(packageManager);
                } else {
                    return;
                }
            }
            bitmapCreateBitmap = null;
        }
        if (bitmapCreateBitmap != null) {
            preview.icon = new BitmapDrawable(context.getResources(), ThumbnailUtils.extractThumbnail(bitmapCreateBitmap, i2, i2));
        }
    }
}
