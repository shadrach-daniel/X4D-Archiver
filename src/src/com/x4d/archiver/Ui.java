package com.x4d.archiver;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/* JADX INFO: loaded from: classes11.dex */
final class Ui {
    static final int ACCENT = -6464272;
    static final int BACK = 0;
    static final int BG = -15594721;
    static final int CARD = -14740173;
    static final int COPY = 7;
    static final int DIM = -6516808;
    static final int FIND = 3;
    static final int INSTALL = 9;
    static final int LARGER = 6;
    static final int LIGHT = -3629825;
    static final int LINE = -13359793;
    static final int NEXT = 2;
    static final int OUT = 8;
    static final int PREV = 1;
    static final int SMALLER = 5;
    static final int TEXT = -922625;
    static final int WARN = -15770;
    static final int WRAP = 4;

    Ui() {
    }

    static int dp(Context context, float f) {
        return Math.round(context.getResources().getDisplayMetrics().density * f);
    }

    static GradientDrawable box(Context context, int i, float f) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(i);
        gradientDrawable.setCornerRadius(dp(context, f));
        return gradientDrawable;
    }

    static Drawable press(Context context, int i, float f) {
        return new RippleDrawable(ColorStateList.valueOf(1090519039), box(context, i, f), box(context, -1, f));
    }

    static TextView text(Context context, String str, float f, int i, boolean z) {
        TextView textView = new TextView(context);
        textView.setText(str);
        textView.setTextSize(2, f);
        textView.setTextColor(i);
        if (z) {
            textView.setTypeface(Typeface.DEFAULT_BOLD);
        }
        return textView;
    }

    static ImageView icon(Context context, int i, int i2, View.OnClickListener onClickListener) {
        ImageView imageView = new ImageView(context);
        imageView.setImageDrawable(new Glyph(i, i2));
        int iDp = dp(context, 12.0f);
        imageView.setPadding(iDp, iDp, iDp, iDp);
        imageView.setBackground(press(context, 0, 24.0f));
        imageView.setOnClickListener(onClickListener);
        return imageView;
    }

    static LinearLayout tool(Context context, int i, String str, View.OnClickListener onClickListener) {
        LinearLayout linearLayout = new LinearLayout(context);
        linearLayout.setOrientation(1);
        linearLayout.setGravity(17);
        linearLayout.setPadding(0, dp(context, 8.0f), 0, dp(context, 8.0f));
        ImageView imageView = new ImageView(context);
        imageView.setImageDrawable(new Glyph(i, LIGHT));
        linearLayout.addView(imageView, new LinearLayout.LayoutParams(dp(context, 24.0f), dp(context, 24.0f)));
        TextView textViewText = text(context, str, 11.0f, DIM, false);
        textViewText.setGravity(17);
        textViewText.setSingleLine(true);
        linearLayout.addView(textViewText);
        linearLayout.setBackground(press(context, 0, 14.0f));
        linearLayout.setOnClickListener(onClickListener);
        linearLayout.setContentDescription(str);
        return linearLayout;
    }

    static final class Glyph extends Drawable {
        private final int kind;
        private final Paint p = new Paint(1);

        Glyph(int i, int i2) {
            this.kind = i;
            this.p.setColor(i2);
            this.p.setStyle(Paint.Style.STROKE);
            this.p.setStrokeWidth(2.0f);
            this.p.setStrokeCap(Paint.Cap.ROUND);
            this.p.setStrokeJoin(Paint.Join.ROUND);
        }

        private void line(Canvas canvas, float... fArr) {
            Path path = new Path();
            path.moveTo(fArr[0], fArr[1]);
            for (int i = 2; i < fArr.length; i += 2) {
                path.lineTo(fArr[i], fArr[i + 1]);
            }
            canvas.drawPath(path, this.p);
        }

        @Override // android.graphics.drawable.Drawable
        public void draw(Canvas canvas) {
            float fMin = Math.min(getBounds().width(), getBounds().height()) / 24.0f;
            canvas.save();
            canvas.translate(getBounds().exactCenterX() - (12.0f * fMin), getBounds().exactCenterY() - (12.0f * fMin));
            canvas.scale(fMin, fMin);
            if (this.kind == 0) {
                line(canvas, 20.0f, 12.0f, 4.0f, 12.0f);
                line(canvas, 11.0f, 5.0f, 4.0f, 12.0f, 11.0f, 19.0f);
            } else if (this.kind == 1) {
                line(canvas, 15.0f, 5.0f, 8.0f, 12.0f, 15.0f, 19.0f);
            } else if (this.kind == 2) {
                line(canvas, 9.0f, 5.0f, 16.0f, 12.0f, 9.0f, 19.0f);
            } else if (this.kind == Ui.FIND) {
                canvas.drawCircle(10.5f, 10.5f, 6.5f, this.p);
                line(canvas, 15.5f, 15.5f, 21.0f, 21.0f);
            } else if (this.kind == Ui.WRAP) {
                line(canvas, 3.0f, 6.0f, 21.0f, 6.0f);
                line(canvas, 3.0f, 12.0f, 17.0f, 12.0f);
                canvas.drawArc(new RectF(14.0f, 12.0f, 20.0f, 18.0f), -90.0f, 180.0f, false, this.p);
                line(canvas, 17.0f, 18.0f, 12.0f, 18.0f);
                line(canvas, 14.0f, 16.0f, 12.0f, 18.0f, 14.0f, 20.0f);
                line(canvas, 3.0f, 18.0f, 8.0f, 18.0f);
            } else if (this.kind == Ui.SMALLER || this.kind == 6) {
                line(canvas, 3.0f, 19.0f, 8.5f, 5.0f, 14.0f, 19.0f);
                line(canvas, 5.0f, 14.0f, 12.0f, 14.0f);
                line(canvas, 16.0f, 8.0f, 22.0f, 8.0f);
                if (this.kind == 6) {
                    line(canvas, 19.0f, 5.0f, 19.0f, 11.0f);
                }
            } else if (this.kind == Ui.COPY) {
                canvas.drawRoundRect(new RectF(8.0f, 8.0f, 20.0f, 21.0f), 2.0f, 2.0f, this.p);
                line(canvas, 16.0f, 4.0f, 6.0f, 4.0f, 4.0f, 6.0f, 4.0f, 16.0f);
            } else if (this.kind == 8) {
                line(canvas, 14.0f, 4.0f, 20.0f, 4.0f, 20.0f, 10.0f);
                line(canvas, 20.0f, 4.0f, 11.0f, 13.0f);
                line(canvas, 10.0f, 6.0f, 5.0f, 6.0f, 4.0f, 7.0f, 4.0f, 19.0f, 5.0f, 20.0f, 17.0f, 20.0f, 18.0f, 19.0f, 18.0f, 14.0f);
            } else if (this.kind == Ui.INSTALL) {
                line(canvas, 12.0f, 3.0f, 12.0f, 15.0f);
                line(canvas, 7.0f, 10.0f, 12.0f, 15.0f, 17.0f, 10.0f);
                line(canvas, 4.0f, 17.0f, 4.0f, 21.0f, 20.0f, 21.0f, 20.0f, 17.0f);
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
}
