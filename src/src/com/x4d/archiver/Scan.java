package com.x4d.archiver;

import android.app.Activity;
import android.content.Intent;
import android.hardware.Camera;
import android.os.Bundle;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.ViewGroup;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.PlanarYUVLuminanceSource;
import com.google.zxing.ReaderException;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.qrcode.QRCodeReader;

/* JADX INFO: loaded from: classes4.dex */
public class Scan extends Activity implements SurfaceHolder.Callback, Camera.PreviewCallback {
    Camera cam;
    boolean found;
    SurfaceView view;

    @Override // android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.view = new SurfaceView(this);
        this.view.getHolder().addCallback(this);
        setContentView(this.view);
        setTitle("Scan the receiver's QR");
        if (checkSelfPermission("android.permission.CAMERA") != 0) {
            requestPermissions(new String[]{"android.permission.CAMERA"}, 1);
        }
    }

    @Override // android.app.Activity
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        if (iArr.length <= 0 || iArr[0] != 0) {
            finish();
        } else {
            open();
        }
    }

    void open() {
        if (this.cam == null && this.view.getHolder().getSurface().isValid() && checkSelfPermission("android.permission.CAMERA") == 0) {
            try {
                this.cam = Camera.open();
                this.cam.setDisplayOrientation(90);
                Camera.Parameters parameters = this.cam.getParameters();
                if (parameters.getSupportedFocusModes().contains("continuous-picture")) {
                    parameters.setFocusMode("continuous-picture");
                }
                this.cam.setParameters(parameters);
                Camera.Size previewSize = parameters.getPreviewSize();
                ViewGroup.LayoutParams layoutParams = this.view.getLayoutParams();
                layoutParams.width = this.view.getRootView().getWidth();
                layoutParams.height = (layoutParams.width * previewSize.width) / previewSize.height;
                this.view.setLayoutParams(layoutParams);
                this.cam.setPreviewDisplay(this.view.getHolder());
                this.cam.setPreviewCallback(this);
                this.cam.startPreview();
            } catch (Exception e) {
                finish();
            }
        }
    }

    @Override // android.hardware.Camera.PreviewCallback
    public void onPreviewFrame(byte[] bArr, Camera camera) {
        if (!this.found) {
            Camera.Size previewSize = camera.getParameters().getPreviewSize();
            try {
                String text = new QRCodeReader().decode(new BinaryBitmap(new HybridBinarizer(new PlanarYUVLuminanceSource(bArr, previewSize.width, previewSize.height, 0, 0, previewSize.width, previewSize.height, false)))).getText();
                if (text.startsWith("x4dshare://")) {
                    this.found = true;
                    setResult(-1, new Intent().putExtra("qr", text));
                    finish();
                }
            } catch (ReaderException e) {
            }
        }
    }

    void close() {
        if (this.cam != null) {
            this.cam.setPreviewCallback(null);
            this.cam.release();
            this.cam = null;
        }
    }

    @Override // android.app.Activity
    protected void onPause() {
        close();
        super.onPause();
    }

    @Override // android.view.SurfaceHolder.Callback
    public void surfaceCreated(SurfaceHolder surfaceHolder) {
        open();
    }

    @Override // android.view.SurfaceHolder.Callback
    public void surfaceChanged(SurfaceHolder surfaceHolder, int i, int i2, int i3) {
    }

    @Override // android.view.SurfaceHolder.Callback
    public void surfaceDestroyed(SurfaceHolder surfaceHolder) {
        close();
    }
}
