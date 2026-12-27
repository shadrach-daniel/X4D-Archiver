package com.x4d.archiver;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.View;
import android.view.Window;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/* JADX INFO: loaded from: classes.dex */
public class Sheet {
    final Activity a;
    final LinearLayout body;
    final LinearLayout buttons;
    final LinearLayout card;
    final Dialog d;

    Sheet(Activity activity, String str) {
        this.a = activity;
        this.d = new Dialog(activity);
        this.d.requestWindowFeature(1);
        this.card = new LinearLayout(activity);
        this.card.setOrientation(1);
        this.card.setPadding(0, px(26), 0, px(18));
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(-98757084);
        gradientDrawable.setCornerRadius(px(44));
        gradientDrawable.setStroke(Math.max(1, px(2)), 1438932223);
        this.card.setBackground(gradientDrawable);
        if (str != null) {
            TextView textViewText = text(str, 40, -2508545);
            textViewText.setMaxLines(2);
            textViewText.setEllipsize(TextUtils.TruncateAt.MIDDLE);
            textViewText.setPadding(px(52), px(10), px(52), px(20));
            this.card.addView(textViewText);
        }
        this.body = new LinearLayout(activity);
        this.body.setOrientation(1);
        ScrollView scrollView = new ScrollView(activity);
        scrollView.addView(this.body);
        this.card.addView(scrollView, new LinearLayout.LayoutParams(-1, -2, 1.0f));
        this.buttons = new LinearLayout(activity);
        this.buttons.setGravity(5);
        this.buttons.setPadding(px(24), 0, px(24), 0);
        this.card.addView(this.buttons);
    }

    int px(int i) {
        DisplayMetrics displayMetrics = this.a.getResources().getDisplayMetrics();
        return Math.round((Math.min(displayMetrics.widthPixels, displayMetrics.heightPixels) * i) / 1080.0f);
    }

    TextView text(String str, int i, int i2) {
        TextView textView = new TextView(this.a);
        textView.setText(str);
        textView.setTextSize(0, px(i));
        textView.setTextColor(i2);
        return textView;
    }

    static void ripple(Activity activity, View view) {
        TypedValue typedValue = new TypedValue();
        activity.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, typedValue, true);
        view.setBackgroundResource(typedValue.resourceId);
    }

    Sheet item(int i, String str, final Runnable runnable) {
        LinearLayout linearLayout = new LinearLayout(this.a);
        linearLayout.setGravity(16);
        linearLayout.setPadding(px(52), px(30), px(52), px(30));
        ripple(this.a, linearLayout);
        if (i >= 0) {
            ImageView imageView = new ImageView(this.a);
            imageView.setImageDrawable(Compile.icon(i, new Icon(i, "")));
            linearLayout.addView(imageView, new LinearLayout.LayoutParams(px(56), px(56)));
        }
        TextView textViewText = text(str, 42, -1);
        textViewText.setPadding(i >= 0 ? px(42) : 0, 0, 0, 0);
        linearLayout.addView(textViewText);
        linearLayout.setOnClickListener(new View.OnClickListener() { // from class: com.x4d.archiver.Sheet.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Sheet.this.d.dismiss();
                runnable.run();
            }
        });
        this.body.addView(linearLayout);
        return this;
    }

    Sheet add(View view) {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.setMargins(px(52), px(6), px(52), px(14));
        this.body.addView(view, layoutParams);
        return this;
    }

    Sheet button(String str, final Runnable runnable) {
        TextView textViewText = text(str, 40, -3908353);
        textViewText.setPadding(px(34), px(26), px(34), px(26));
        ripple(this.a, textViewText);
        textViewText.setOnClickListener(new View.OnClickListener() { // from class: com.x4d.archiver.Sheet.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Sheet.this.d.dismiss();
                if (runnable != null) {
                    runnable.run();
                }
            }
        });
        this.buttons.addView(textViewText);
        return this;
    }

    Dialog show() {
        this.d.setContentView(this.card);
        this.d.show();
        Window window = this.d.getWindow();
        window.setBackgroundDrawable(new ColorDrawable(0));
        window.setLayout(px(900), -2);
        return this.d;
    }
}
