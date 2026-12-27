package com.x4d.archiver;

import android.app.Dialog;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

/* JADX INFO: loaded from: classes.dex */
final class PasswordSheet {
    PasswordSheet() {
    }

    static void show(MainActivity mainActivity, String str, boolean z, final MainActivity.Text text) {
        final Dialog dialog = new Dialog(mainActivity);
        dialog.requestWindowFeature(1);
        LinearLayout linearLayout = new LinearLayout(mainActivity);
        linearLayout.setOrientation(1);
        linearLayout.setGravity(1);
        linearLayout.setPadding(mainActivity.px(56), mainActivity.px(56), mainActivity.px(56), mainActivity.px(44));
        GradientDrawable gradientDrawable = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{-97903555, -99348707});
        gradientDrawable.setCornerRadius(mainActivity.px(60));
        gradientDrawable.setStroke(Math.max(1, mainActivity.px(2)), 1724349951);
        linearLayout.setBackground(gradientDrawable);
        TextView textViewLabel = label(mainActivity, "", 62, -1);
        Art.lock(textViewLabel);
        textViewLabel.setGravity(17);
        textViewLabel.setBackground(shape(mainActivity, 866670071, -2000192001, 100));
        linearLayout.addView(textViewLabel, new LinearLayout.LayoutParams(mainActivity.px(160), mainActivity.px(160)));
        TextView textViewLabel2 = label(mainActivity, "Password required", 48, -1);
        textViewLabel2.setTypeface(Typeface.DEFAULT_BOLD);
        textViewLabel2.setGravity(17);
        textViewLabel2.setPadding(0, mainActivity.px(30), 0, mainActivity.px(8));
        linearLayout.addView(textViewLabel2);
        TextView textViewLabel3 = label(mainActivity, str, 34, -4609840);
        textViewLabel3.setGravity(17);
        textViewLabel3.setSingleLine(true);
        textViewLabel3.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        linearLayout.addView(textViewLabel3);
        LinearLayout linearLayout2 = new LinearLayout(mainActivity);
        linearLayout2.setGravity(16);
        linearLayout2.setPadding(mainActivity.px(36), mainActivity.px(6), mainActivity.px(12), mainActivity.px(6));
        linearLayout2.setBackground(shape(mainActivity, 587202559, z ? -38006 : 1724349951, 32));
        final EditText editTextField = mainActivity.field("Password", "");
        editTextField.setBackground(null);
        editTextField.setInputType(129);
        editTextField.setImeOptions(6);
        linearLayout2.addView(editTextField, new LinearLayout.LayoutParams(0, -2, 1.0f));
        final TextView textViewLabel4 = label(mainActivity, "Show", 34, -3703297);
        textViewLabel4.setPadding(mainActivity.px(24), mainActivity.px(30), mainActivity.px(24), mainActivity.px(30));
        textViewLabel4.setOnClickListener(new View.OnClickListener() { // from class: com.x4d.archiver.PasswordSheet.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                boolean z2 = editTextField.getTransformationMethod() instanceof PasswordTransformationMethod;
                editTextField.setTransformationMethod(z2 ? HideReturnsTransformationMethod.getInstance() : PasswordTransformationMethod.getInstance());
                editTextField.setSelection(editTextField.length());
                textViewLabel4.setText(z2 ? "Hide" : "Show");
            }
        });
        linearLayout2.addView(textViewLabel4);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = mainActivity.px(40);
        linearLayout.addView(linearLayout2, layoutParams);
        final TextView textViewLabel5 = label(mainActivity, "Wrong password. Try again.", 32, -38006);
        textViewLabel5.setPadding(mainActivity.px(12), mainActivity.px(16), 0, 0);
        textViewLabel5.setVisibility(z ? 0 : 8);
        linearLayout.addView(textViewLabel5, new LinearLayout.LayoutParams(-1, -2));
        LinearLayout linearLayout3 = new LinearLayout(mainActivity);
        TextView textViewPill = pill(mainActivity, "Cancel", shape(mainActivity, 352321535, 872415231, 100));
        final TextView textViewPill2 = pill(mainActivity, "Unlock", shape(mainActivity, -5745161, -3703297, 100));
        textViewPill2.setAlpha(0.45f);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams2.rightMargin = mainActivity.px(24);
        linearLayout3.addView(textViewPill, layoutParams2);
        linearLayout3.addView(textViewPill2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams3.topMargin = mainActivity.px(40);
        linearLayout.addView(linearLayout3, layoutParams3);
        final Runnable runnable = new Runnable() { // from class: com.x4d.archiver.PasswordSheet.2
            @Override // java.lang.Runnable
            public void run() {
                String string = editTextField.getText().toString();
                if (string.length() > 0 && dialog.isShowing()) {
                    dialog.dismiss();
                    text.got(string);
                }
            }
        };
        textViewPill.setOnClickListener(new View.OnClickListener() { // from class: com.x4d.archiver.PasswordSheet.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        textViewPill2.setOnClickListener(new View.OnClickListener() { // from class: com.x4d.archiver.PasswordSheet.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                runnable.run();
            }
        });
        editTextField.setOnEditorActionListener(new TextView.OnEditorActionListener() { // from class: com.x4d.archiver.PasswordSheet.5
            @Override // android.widget.TextView.OnEditorActionListener
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                runnable.run();
                return true;
            }
        });
        editTextField.addTextChangedListener(new TextWatcher() { // from class: com.x4d.archiver.PasswordSheet.6
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
                textViewPill2.setAlpha(charSequence.length() > 0 ? 1.0f : 0.45f);
                textViewLabel5.setVisibility(8);
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
            }
        });
        dialog.setContentView(linearLayout);
        dialog.setCanceledOnTouchOutside(false);
        Window window = dialog.getWindow();
        window.setBackgroundDrawable(new ColorDrawable(0));
        editTextField.requestFocus();
        window.setSoftInputMode(4);
        dialog.show();
        window.setLayout(mainActivity.px(920), -2);
    }

    private static TextView label(MainActivity mainActivity, String str, int i, int i2) {
        TextView textView = new TextView(mainActivity);
        textView.setText(str);
        textView.setTextSize(0, mainActivity.px(i));
        textView.setTextColor(i2);
        return textView;
    }

    private static TextView pill(MainActivity mainActivity, String str, GradientDrawable gradientDrawable) {
        TextView textViewLabel = label(mainActivity, str, 40, -1);
        textViewLabel.setGravity(17);
        textViewLabel.setPadding(0, mainActivity.px(34), 0, mainActivity.px(34));
        textViewLabel.setBackground(gradientDrawable);
        return textViewLabel;
    }

    private static GradientDrawable shape(MainActivity mainActivity, int i, int i2, int i3) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(i);
        gradientDrawable.setCornerRadius(mainActivity.px(i3));
        gradientDrawable.setStroke(Math.max(1, mainActivity.px(2)), i2);
        return gradientDrawable;
    }
}
