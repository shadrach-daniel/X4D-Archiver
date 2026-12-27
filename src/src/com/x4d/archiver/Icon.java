package com.x4d.archiver;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;

/* JADX INFO: loaded from: classes.dex */
public class Icon extends Drawable {
    static final int APK = 2;
    static final int ARCHIVE = 1;
    static final int AUDIO = 7;
    static final int BACK = 20;
    static final int COMPRESS = 34;
    static final int COPY = 36;
    static final int CUT = 37;
    static final int DELETE = 38;
    static final int DOWNLOAD = 43;
    static final int EXTRACT = 32;
    static final int FILE = 3;
    static final int FOLDER = 0;
    static final int GEAR = 45;
    static final int HOME = 42;
    static final int IMAGE = 6;
    static final int INFO = 35;
    static final int INSTALL = 30;
    static final int MORE = 24;
    static final int NEWFILE = 47;
    static final int NEWFOLDER = 46;
    static final int OPEN = 41;
    static final int PDF = 5;
    static final int PLUS = 25;
    static final int REFRESH = 44;
    static final int RENAME = 39;
    static final int SCRIPT = 9;
    static final int SEARCH = 21;
    static final int SELECT = 23;
    static final int SHARE = 40;
    static final int SHELL = 26;
    static final int SORT = 22;
    static final int TEST = 33;
    static final int TEXT = 4;
    static final int VIDEO = 8;
    static final int VIEW = 31;
    int dot;
    private final Paint p = new Paint(1);
    final String tag;
    final int type;

    Icon(int i, String str) {
        this.type = i;
        this.tag = str;
    }

    static Icon forFile(String str, boolean z) {
        if (z) {
            return new Icon(0, "");
        }
        String lowerCase = str.indexOf(NEWFOLDER) < 0 ? "" : str.substring(str.lastIndexOf(NEWFOLDER) + 1).toLowerCase();
        String upperCase = lowerCase.toUpperCase();
        if (lowerCase.equals("apk") || lowerCase.equals("apks") || lowerCase.equals("xapk")) {
            return new Icon(2, "APK");
        }
        if (lowerCase.matches("zip|7z|rar|tar|gz|tgz|bz2|xz|zst|jar|iso|cab|001")) {
            return new Icon(1, upperCase);
        }
        if (lowerCase.matches("txt|log|md|json|xml|ini|cfg|conf|prop|csv|html")) {
            return new Icon(TEXT, "");
        }
        if (lowerCase.equals("pdf")) {
            return new Icon(PDF, "PDF");
        }
        if (lowerCase.matches("jpg|jpeg|png|webp|gif|bmp|heic")) {
            return new Icon(6, "");
        }
        if (lowerCase.matches("mp3|m4a|wav|flac|ogg|aac|opus")) {
            return new Icon(AUDIO, "");
        }
        if (lowerCase.matches("mp4|mkv|webm|3gp|avi|mov")) {
            return new Icon(8, "");
        }
        if (lowerCase.matches("sh|py|js|java|smali")) {
            return new Icon(SCRIPT, upperCase);
        }
        return new Icon(FILE, upperCase.length() > TEXT ? "" : upperCase);
    }

    @Override // android.graphics.drawable.Drawable
    public void draw(Canvas canvas) {
        int[] iArr;
        Rect bounds = getBounds();
        float fMin = Math.min(bounds.width(), bounds.height()) / 100.0f;
        canvas.save();
        canvas.translate(bounds.centerX() - (50.0f * fMin), bounds.centerY() - (50.0f * fMin));
        canvas.scale(fMin, fMin);
        this.p.setShader(null);
        this.p.setStyle(Paint.Style.FILL);
        this.p.setStrokeCap(Paint.Cap.ROUND);
        this.p.setStrokeJoin(Paint.Join.ROUND);
        if (this.type >= BACK) {
            glyph(canvas);
        } else if (this.type == 0) {
            fill(-10802554, -13297841);
            canvas.drawPath(path(8.0f, 20.0f, 40.0f, 20.0f, 50.0f, 30.0f, 92.0f, 30.0f, 92.0f, 82.0f, 8.0f, 82.0f), this.p);
            fill(-3908353, -9816631);
            canvas.drawRoundRect(new RectF(8.0f, 38.0f, 92.0f, 84.0f), 8.0f, 8.0f, this.p);
            this.p.setShader(null);
            this.p.setColor(-856494849);
            star(canvas, 50.0f, 61.0f, 17.0f);
        } else {
            if (this.type == 1) {
                iArr = new int[]{-5223184, -10871146};
            } else if (this.type == PDF) {
                iArr = new int[]{-45702, -6090177};
            } else if (this.type == 2) {
                iArr = new int[]{-13641552, -15762824};
            } else if (this.type == 6) {
                iArr = new int[]{-11553025, -14397256};
            } else if (this.type == AUDIO) {
                iArr = new int[]{-29992, -6083172};
            } else if (this.type == 8) {
                iArr = new int[]{-7701249, -12899416};
            } else {
                iArr = this.type == SCRIPT ? new int[]{-11910312, -14607316} : new int[]{-1447950, -5659204};
            }
            fill(iArr[0], iArr[1]);
            canvas.drawPath(path(16.0f, 6.0f, 64.0f, 6.0f, 86.0f, 28.0f, 86.0f, 94.0f, 16.0f, 94.0f), this.p);
            this.p.setShader(null);
            this.p.setColor(2013265919);
            canvas.drawPath(path(64.0f, 6.0f, 86.0f, 28.0f, 64.0f, 28.0f), this.p);
            this.p.setColor((this.type == TEXT || this.type == FILE) ? -10791824 : -1);
            if (this.type == 1) {
                for (int i = 0; i < 6; i++) {
                    canvas.drawRect(i % 2 == 0 ? 36.0f : 45.0f, (i * SCRIPT) + 8, i % 2 == 0 ? 45.0f : 54.0f, (i * SCRIPT) + 17, this.p);
                }
            } else if (this.type == TEXT) {
                int i2 = 0;
                while (true) {
                    int i3 = i2;
                    if (i3 >= PDF) {
                        break;
                    }
                    canvas.drawRect(29.0f, (i3 * 10) + DELETE, i3 == TEXT ? 55.0f : 73.0f, (i3 * 10) + DOWNLOAD, this.p);
                    i2 = i3 + 1;
                }
            } else if (this.type == 6) {
                canvas.drawCircle(37.0f, 42.0f, 8.0f, this.p);
                canvas.drawPath(path(24.0f, 80.0f, 44.0f, 56.0f, 56.0f, 70.0f, 65.0f, 60.0f, 78.0f, 80.0f), this.p);
            } else if (this.type == AUDIO) {
                canvas.drawCircle(40.0f, 72.0f, 10.0f, this.p);
                canvas.drawRect(46.0f, 36.0f, 52.0f, 72.0f, this.p);
                canvas.drawPath(path(46.0f, 36.0f, 70.0f, 44.0f, 70.0f, 54.0f, 52.0f, 48.0f), this.p);
            } else if (this.type == 8) {
                canvas.drawPath(path(38.0f, 40.0f, 70.0f, 58.0f, 38.0f, 76.0f), this.p);
            } else if (this.type == SCRIPT) {
                line(canvas, 6.0f, 30.0f, 42.0f, 44.0f, 52.0f, 30.0f, 62.0f);
                line(canvas, 6.0f, 50.0f, 64.0f, 70.0f, 64.0f);
            } else if (this.type == 2 || (this.type == FILE && this.tag.length() == 0)) {
                star(canvas, 51.0f, this.type != 2 ? 58.0f : 45.0f, 20.0f);
            }
            if (this.tag.length() > 0 && this.type != SCRIPT) {
                this.p.setTextAlign(Paint.Align.CENTER);
                this.p.setTypeface(Typeface.DEFAULT_BOLD);
                this.p.setTextSize(this.tag.length() > FILE ? 20.0f : 24.0f);
                canvas.drawText(this.tag, 51.0f, 84.0f, this.p);
            }
        }
        canvas.restore();
    }

    private void glyph(Canvas canvas) {
        this.p.setColor(-1);
        if (this.type != BACK) {
            if (this.type != SEARCH) {
                if (this.type != SORT) {
                    if (this.type != SELECT) {
                        if (this.type != MORE) {
                            if (this.type != PLUS) {
                                if (this.type < INSTALL) {
                                    line(canvas, 8.0f, 18.0f, 30.0f, 40.0f, 50.0f, 18.0f, 70.0f);
                                    line(canvas, 8.0f, 48.0f, 72.0f, 76.0f, 72.0f);
                                    this.p.setStyle(Paint.Style.FILL);
                                    this.p.setColor(this.dot);
                                    canvas.drawCircle(78.0f, 26.0f, 14.0f, this.p);
                                    return;
                                }
                                action(canvas);
                                return;
                            }
                            line(canvas, 9.0f, 24.0f, 50.0f, 76.0f, 50.0f);
                            line(canvas, 9.0f, 50.0f, 24.0f, 50.0f, 76.0f);
                            return;
                        }
                        for (int i = 0; i < FILE; i++) {
                            canvas.drawCircle(50.0f, (i * SHELL) + MORE, 7.0f, this.p);
                        }
                        return;
                    }
                    line(canvas, 9.0f, 10.0f, 52.0f, 30.0f, 72.0f, 70.0f, 28.0f);
                    line(canvas, 9.0f, 46.0f, 68.0f, 50.0f, 72.0f, 90.0f, 30.0f);
                    return;
                }
                line(canvas, 9.0f, 18.0f, 28.0f, 82.0f, 28.0f);
                line(canvas, 9.0f, 18.0f, 50.0f, 64.0f, 50.0f);
                line(canvas, 9.0f, 18.0f, 72.0f, 46.0f, 72.0f);
                return;
            }
            this.p.setStyle(Paint.Style.STROKE);
            this.p.setStrokeWidth(9.0f);
            canvas.drawCircle(43.0f, 43.0f, 24.0f, this.p);
            canvas.drawLine(61.0f, 61.0f, 82.0f, 82.0f, this.p);
            return;
        }
        line(canvas, 9.0f, 18.0f, 50.0f, 82.0f, 50.0f);
        line(canvas, 9.0f, 46.0f, 22.0f, 18.0f, 50.0f, 46.0f, 78.0f);
    }

    private void action(Canvas canvas) {
        if (this.type == INSTALL || this.type == OPEN) {
            line(canvas, 9.0f, 44.0f, 18.0f, 18.0f, 18.0f, 18.0f, 82.0f, 82.0f, 82.0f, 82.0f, 56.0f);
            line(canvas, 9.0f, 58.0f, 18.0f, 82.0f, 18.0f, 82.0f, 42.0f);
            line(canvas, 9.0f, 80.0f, 20.0f, 46.0f, 54.0f);
            return;
        }
        if (this.type == VIEW) {
            line(canvas, 8.0f, 8.0f, 50.0f, 28.0f, 28.0f, 50.0f, 22.0f, 72.0f, 28.0f, 92.0f, 50.0f, 72.0f, 72.0f, 50.0f, 78.0f, 28.0f, 72.0f, 8.0f, 50.0f);
            canvas.drawCircle(50.0f, 50.0f, 13.0f, this.p);
            return;
        }
        if (this.type == EXTRACT) {
            canvas.drawPath(path(50.0f, 10.0f, 78.0f, 40.0f, 61.0f, 40.0f, 61.0f, 68.0f, 39.0f, 68.0f, 39.0f, 40.0f, 22.0f, 40.0f), this.p);
            canvas.drawRect(20.0f, 78.0f, 80.0f, 88.0f, this.p);
            return;
        }
        if (this.type == COMPRESS || this.type == DOWNLOAD) {
            canvas.drawPath(path(50.0f, 68.0f, 78.0f, 38.0f, 61.0f, 38.0f, 61.0f, 10.0f, 39.0f, 10.0f, 39.0f, 38.0f, 22.0f, 38.0f), this.p);
            canvas.drawRect(20.0f, 78.0f, 80.0f, 88.0f, this.p);
            return;
        }
        if (this.type == TEST) {
            line(canvas, 9.0f, 82.0f, 48.0f, 82.0f, 84.0f, 16.0f, 84.0f, 16.0f, 18.0f, 62.0f, 18.0f);
            line(canvas, 9.0f, 32.0f, 46.0f, 50.0f, 64.0f, 86.0f, 22.0f);
            return;
        }
        if (this.type == INFO) {
            this.p.setStyle(Paint.Style.STROKE);
            this.p.setStrokeWidth(8.0f);
            canvas.drawCircle(50.0f, 50.0f, 38.0f, this.p);
            this.p.setStyle(Paint.Style.FILL);
            canvas.drawRect(45.0f, 44.0f, 55.0f, 72.0f, this.p);
            canvas.drawCircle(50.0f, 31.0f, 6.0f, this.p);
            return;
        }
        if (this.type == COPY) {
            line(canvas, 8.0f, 20.0f, 68.0f, 20.0f, 14.0f, 62.0f, 14.0f);
            canvas.drawRect(32.0f, 28.0f, 80.0f, 88.0f, this.p);
            return;
        }
        if (this.type == CUT) {
            line(canvas, 8.0f, 34.0f, 34.0f, 84.0f, 80.0f);
            line(canvas, 8.0f, 34.0f, 66.0f, 84.0f, 20.0f);
            this.p.setStyle(Paint.Style.STROKE);
            this.p.setStrokeWidth(8.0f);
            canvas.drawCircle(24.0f, 26.0f, 12.0f, this.p);
            canvas.drawCircle(24.0f, 74.0f, 12.0f, this.p);
            this.p.setStyle(Paint.Style.FILL);
            return;
        }
        if (this.type == DELETE) {
            canvas.drawRect(20.0f, 22.0f, 80.0f, 31.0f, this.p);
            canvas.drawRect(38.0f, 12.0f, 62.0f, 22.0f, this.p);
            canvas.drawPath(path(26.0f, 37.0f, 74.0f, 37.0f, 70.0f, 88.0f, 30.0f, 88.0f), this.p);
            return;
        }
        if (this.type == RENAME) {
            canvas.drawPath(path(16.0f, 66.0f, 62.0f, 20.0f, 80.0f, 38.0f, 34.0f, 84.0f, 16.0f, 84.0f), this.p);
            canvas.drawPath(path(67.0f, 15.0f, 75.0f, 7.0f, 93.0f, 25.0f, 85.0f, 33.0f), this.p);
            return;
        }
        if (this.type == SHARE) {
            canvas.drawPath(path(10.0f, 16.0f, 92.0f, 50.0f, 10.0f, 84.0f, 10.0f, 58.0f, 62.0f, 50.0f, 10.0f, 42.0f), this.p);
            return;
        }
        if (this.type == HOME) {
            canvas.drawPath(path(50.0f, 12.0f, 90.0f, 48.0f, 78.0f, 48.0f, 78.0f, 86.0f, 59.0f, 86.0f, 59.0f, 62.0f, 41.0f, 62.0f, 41.0f, 86.0f, 22.0f, 86.0f, 22.0f, 48.0f, 10.0f, 48.0f), this.p);
            return;
        }
        if (this.type == REFRESH) {
            this.p.setStyle(Paint.Style.STROKE);
            this.p.setStrokeWidth(9.0f);
            canvas.drawArc(new RectF(18.0f, 18.0f, 82.0f, 82.0f), 30.0f, 290.0f, false, this.p);
            this.p.setStyle(Paint.Style.FILL);
            canvas.drawPath(path(62.0f, 10.0f, 90.0f, 34.0f, 58.0f, 42.0f), this.p);
            return;
        }
        if (this.type == GEAR) {
            this.p.setStyle(Paint.Style.STROKE);
            this.p.setStrokeWidth(13.0f);
            canvas.drawCircle(50.0f, 50.0f, 22.0f, this.p);
            this.p.setStyle(Paint.Style.FILL);
            int i = 0;
            while (true) {
                int i2 = i;
                if (i2 < 8) {
                    canvas.drawRect(44.0f, 8.0f, 56.0f, 24.0f, this.p);
                    canvas.rotate(45.0f, 50.0f, 50.0f);
                    i = i2 + 1;
                } else {
                    return;
                }
            }
        } else if (this.type == NEWFOLDER) {
            line(canvas, 8.0f, 12.0f, 24.0f, 40.0f, 24.0f, 50.0f, 34.0f, 88.0f, 34.0f, 88.0f, 80.0f, 12.0f, 80.0f, 12.0f, 24.0f);
            line(canvas, 8.0f, 50.0f, 46.0f, 50.0f, 68.0f);
            line(canvas, 8.0f, 39.0f, 57.0f, 61.0f, 57.0f);
        } else {
            line(canvas, 8.0f, 24.0f, 12.0f, 60.0f, 12.0f, 78.0f, 30.0f, 78.0f, 88.0f, 24.0f, 88.0f, 24.0f, 12.0f);
            line(canvas, 8.0f, 51.0f, 44.0f, 51.0f, 70.0f);
            line(canvas, 8.0f, 38.0f, 57.0f, 64.0f, 57.0f);
        }
    }

    private void fill(int i, int i2) {
        this.p.setShader(new LinearGradient(0.0f, 0.0f, 100.0f, 100.0f, i, i2, Shader.TileMode.CLAMP));
    }

    private void line(Canvas canvas, float f, float... fArr) {
        this.p.setStyle(Paint.Style.STROKE);
        this.p.setStrokeWidth(f);
        Path path = new Path();
        path.moveTo(fArr[0], fArr[1]);
        for (int i = 2; i + 1 < fArr.length; i += 2) {
            path.lineTo(fArr[i], fArr[i + 1]);
        }
        canvas.drawPath(path, this.p);
        this.p.setStyle(Paint.Style.FILL);
    }

    private static Path path(float... fArr) {
        Path path = new Path();
        path.moveTo(fArr[0], fArr[1]);
        for (int i = 2; i + 1 < fArr.length; i += 2) {
            path.lineTo(fArr[i], fArr[i + 1]);
        }
        path.close();
        return path;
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
