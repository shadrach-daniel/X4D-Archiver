package com.x4d.archiver;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.SystemClock;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/* JADX INFO: loaded from: classes11.dex */
final class Cascade extends Dialog {
    private final TextView label;

    private Cascade(Activity activity, String str) {
        super(activity, android.R.style.Theme.DeviceDefault.Dialog.Alert);
        requestWindowFeature(1);
        LinearLayout linearLayout = new LinearLayout(activity);
        linearLayout.setOrientation(1);
        linearLayout.setGravity(17);
        linearLayout.setPadding(Ui.dp(activity, 40.0f), Ui.dp(activity, 28.0f), Ui.dp(activity, 40.0f), Ui.dp(activity, 24.0f));
        linearLayout.addView(new Boxes(activity), new LinearLayout.LayoutParams(Ui.dp(activity, 96.0f), Ui.dp(activity, 110.0f)));
        this.label = Ui.text(activity, str, 14.0f, -922625, true);
        this.label.setGravity(17);
        linearLayout.addView(this.label);
        setContentView(linearLayout);
        setCanceledOnTouchOutside(false);
    }

    static Cascade open(Activity activity, String str) {
        Cascade cascade = new Cascade(activity, str);
        cascade.show();
        return cascade;
    }

    void set(String str) {
        this.label.setText(str);
    }

    private static final class Boxes extends View {
        private final Paint p;

        Boxes(Context context) {
            super(context);
            this.p = new Paint(1);
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            float width = getWidth() / 3.0f;
            float fUptimeMillis = (SystemClock.uptimeMillis() % 1500) / 1500.0f;
            int i = 0;
            while (true) {
                int i2 = i;
                if (i2 < 3) {
                    int i3 = 0;
                    while (true) {
                        int i4 = i3;
                        if (i4 < 3) {
                            float f = ((fUptimeMillis - ((i2 + i4) * 0.11f)) + 1.0f) % 1.0f;
                            float fMin = Math.min(1.0f, f / 0.25f);
                            float fMax = Math.max(0.0f, (f - 0.65f) / 0.25f);
                            this.p.setColor(-3629825);
                            this.p.setAlpha((int) (Math.max(0.0f, fMin - fMax) * 255.0f));
                            float f2 = 3.0f + (i4 * width);
                            float f3 = ((i2 * width) + 14.0f) - ((1.0f - fMin) * 14.0f);
                            canvas.drawRoundRect(f2, f3, (f2 + width) - 6.0f, (f3 + width) - 6.0f, 6.0f, 6.0f, this.p);
                            i3 = i4 + 1;
                        }
                    }
                    i = i2 + 1;
                } else {
                    postInvalidateOnAnimation();
                    return;
                }
            }
        }
    }
}
