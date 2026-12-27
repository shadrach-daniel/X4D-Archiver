package com.x4d.archiver;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.text.SpannableString;
import android.text.style.ImageSpan;
import android.widget.TextView;

/* JADX INFO: loaded from: classes4.dex */
public class Art extends Drawable {
    static final int FILES = 1;
    static final int GALLERY = 0;
    static final int LOCK = 3;
    static final int OFFLINE = 5;
    static final int ONLINE = 4;
    static final int OPEN = 6;
    static final int PHONE = 2;
    private final Paint p = new Paint(1);
    private final int type;

    Art(int i) {
        this.type = i;
    }

    static void lead(TextView textView, int i, float f) {
        int textSize = (int) (textView.getTextSize() * f);
        Art art = new Art(i);
        art.setBounds(0, 0, textSize, textSize);
        SpannableString spannableString = new SpannableString("x  " + ((Object) textView.getText()));
        spannableString.setSpan(new ImageSpan(art, 0), 0, 1, 33);
        textView.setText(spannableString);
    }

    static void phone(TextView textView) {
        lead(textView, 2, 1.35f);
    }

    static void status(TextView textView) {
        lead(textView, textView.getText().toString().startsWith("Connected") ? ONLINE : OFFLINE, 1.1f);
    }

    static void lock(TextView textView) {
        textView.setText("");
        int i = (int) (textView.getResources().getDisplayMetrics().density * 72.0f);
        Art art = new Art(LOCK);
        art.setBounds(0, 0, i, i);
        textView.setCompoundDrawables(null, art, null, null);
    }

    private void fill(int i, int i2) {
        this.p.setStyle(Paint.Style.FILL);
        this.p.setShader(new LinearGradient(0.0f, 0.0f, 100.0f, 100.0f, i, i2, Shader.TileMode.CLAMP));
    }

    private void solid(int i) {
        this.p.setShader(null);
        this.p.setStyle(Paint.Style.FILL);
        this.p.setColor(i);
    }

    private void box(Canvas canvas, float f, float f2, float f3, float f4, float f5) {
        canvas.drawRoundRect(new RectF(f, f2, f3, f4), f5, f5, this.p);
    }

    private void shape(Canvas canvas, float... fArr) {
        Path path = new Path();
        path.moveTo(fArr[0], fArr[1]);
        for (int i = 2; i + 1 < fArr.length; i += 2) {
            path.lineTo(fArr[i], fArr[i + 1]);
        }
        path.close();
        canvas.drawPath(path, this.p);
    }

    private void star(Canvas canvas, float f, float f2, float f3) {
        Path path = new Path();
        path.moveTo(f, f2 - f3);
        path.quadTo(f, f2, f + f3, f2);
        path.quadTo(f, f2, f, f2 + f3);
        path.quadTo(f, f2, f - f3, f2);
        path.quadTo(f, f2, f, f2 - f3);
        canvas.drawPath(path, this.p);
    }

    @Override // android.graphics.drawable.Drawable
    public void draw(Canvas canvas) {
        Rect bounds = getBounds();
        float fMin = Math.min(bounds.width(), bounds.height()) / 100.0f;
        canvas.save();
        canvas.translate(bounds.centerX() - (50.0f * fMin), bounds.centerY() - (50.0f * fMin));
        canvas.scale(fMin, fMin);
        if (this.type == 0) {
            fill(-11552513, -14397256);
            box(canvas, 6.0f, 12.0f, 94.0f, 88.0f, 16.0f);
            solid(-1);
            shape(canvas, 14.0f, 78.0f, 38.0f, 46.0f, 52.0f, 63.0f, 64.0f, 50.0f, 86.0f, 78.0f);
            star(canvas, 70.0f, 31.0f, 15.0f);
        } else if (this.type == 1) {
            fill(-6653697, -10863928);
            box(canvas, 8.0f, 16.0f, 46.0f, 40.0f, 8.0f);
            box(canvas, 8.0f, 26.0f, 92.0f, 80.0f, 10.0f);
            fill(-1647361, -5730064);
            box(canvas, 8.0f, 40.0f, 92.0f, 86.0f, 10.0f);
            solid(-11850082);
            star(canvas, 50.0f, 63.0f, 18.0f);
        } else if (this.type == 2) {
            fill(-3957761, -8696352);
            box(canvas, 24.0f, 4.0f, 76.0f, 96.0f, 13.0f);
            solid(-15397086);
            box(canvas, 30.0f, 14.0f, 70.0f, 82.0f, 5.0f);
            solid(-1);
            star(canvas, 50.0f, 48.0f, 17.0f);
            box(canvas, 42.0f, 87.0f, 58.0f, 91.0f, 2.0f);
        } else if (this.type == LOCK) {
            this.p.setShader(null);
            this.p.setStyle(Paint.Style.STROKE);
            this.p.setStrokeWidth(10.0f);
            this.p.setColor(-3557633);
            canvas.drawArc(new RectF(29.0f, 8.0f, 71.0f, 58.0f), 180.0f, 180.0f, false, this.p);
            canvas.drawLine(29.0f, 33.0f, 29.0f, 50.0f, this.p);
            canvas.drawLine(71.0f, 33.0f, 71.0f, 50.0f, this.p);
            fill(-6653697, -11850082);
            box(canvas, 16.0f, 44.0f, 84.0f, 94.0f, 13.0f);
            solid(-1);
            star(canvas, 50.0f, 69.0f, 18.0f);
        } else if (this.type == ONLINE || this.type == OFFLINE) {
            solid(this.type == ONLINE ? 1430122656 : 872415231);
            canvas.drawCircle(50.0f, 50.0f, 46.0f, this.p);
            solid(this.type == ONLINE ? -12717920 : -4673589);
            canvas.drawCircle(50.0f, 50.0f, 28.0f, this.p);
        } else {
            solid(-1);
            box(canvas, 10.0f, 30.0f, 22.0f, 90.0f, 5.0f);
            box(canvas, 10.0f, 78.0f, 70.0f, 90.0f, 5.0f);
            box(canvas, 58.0f, 62.0f, 70.0f, 90.0f, 5.0f);
            box(canvas, 10.0f, 30.0f, 38.0f, 42.0f, 5.0f);
            shape(canvas, 52.0f, 10.0f, 90.0f, 10.0f, 90.0f, 48.0f, 77.0f, 35.0f, 50.0f, 62.0f, 38.0f, 50.0f, 65.0f, 23.0f);
        }
        canvas.restore();
    }

    @Override // android.graphics.drawable.Drawable
    public void setAlpha(int i) {
        this.p.setAlpha(i);
    }

    @Override // android.graphics.drawable.Drawable
    public void setColorFilter(ColorFilter colorFilter) {
        this.p.setColorFilter(colorFilter);
    }

    @Override // android.graphics.drawable.Drawable
    public int getOpacity() {
        return -3;
    }
}
