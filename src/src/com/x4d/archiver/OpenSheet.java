package com.x4d.archiver;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.ColorDrawable;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.util.List;

/* JADX INFO: loaded from: classes11.dex */
final class OpenSheet {
    OpenSheet() {
    }

    static void show(final Activity activity, File file) {
        final Intent intentAddFlags = new Intent("android.intent.action.VIEW").setDataAndType(Files.uri(file), "application/vnd.android.package-archive").addFlags(1);
        intentAddFlags.setClipData(ClipData.newRawUri(file.getName(), intentAddFlags.getData()));
        PackageManager packageManager = activity.getPackageManager();
        List<ResolveInfo> listQueryIntentActivities = packageManager.queryIntentActivities(intentAddFlags, 65536);
        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(1);
        LinearLayout linearLayout = new LinearLayout(activity);
        linearLayout.setOrientation(1);
        linearLayout.setBackground(Ui.box(activity, -14740173, 28.0f));
        int iDp = Ui.dp(activity, 20.0f);
        linearLayout.setPadding(iDp, iDp, iDp, Ui.dp(activity, 14.0f));
        TextView textViewText = Ui.text(activity, "Open with", 19.0f, -922625, true);
        textViewText.setGravity(17);
        linearLayout.addView(textViewText);
        TextView textViewText2 = Ui.text(activity, file.getName(), 12.0f, -6516808, false);
        textViewText2.setGravity(17);
        textViewText2.setSingleLine(true);
        textViewText2.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        textViewText2.setPadding(0, Ui.dp(activity, 4.0f), 0, Ui.dp(activity, 14.0f));
        linearLayout.addView(textViewText2);
        GridLayout gridLayout = new GridLayout(activity);
        int iMin = Math.min(activity.getResources().getDisplayMetrics().widthPixels, Ui.dp(activity, 420.0f));
        int iDp2 = ((iMin - Ui.dp(activity, 24.0f)) - (iDp * 2)) / 4;
        gridLayout.setColumnCount(4);
        int i = 0;
        while (true) {
            int i2 = i;
            if (i2 < 2) {
                for (ResolveInfo resolveInfo : listQueryIntentActivities) {
                    final ActivityInfo activityInfo = resolveInfo.activityInfo;
                    boolean zEquals = activityInfo.packageName.equals(activity.getPackageName());
                    if (zEquals == (i2 == 0) && (activityInfo.exported || zEquals)) {
                        LinearLayout linearLayout2 = new LinearLayout(activity);
                        linearLayout2.setOrientation(1);
                        linearLayout2.setGravity(1);
                        linearLayout2.setPadding(Ui.dp(activity, 4.0f), Ui.dp(activity, 10.0f), Ui.dp(activity, 4.0f), Ui.dp(activity, 10.0f));
                        linearLayout2.setBackground(Ui.press(activity, 0, 16.0f));
                        ImageView imageView = new ImageView(activity);
                        imageView.setImageDrawable(resolveInfo.loadIcon(packageManager));
                        linearLayout2.addView(imageView, new LinearLayout.LayoutParams(Ui.dp(activity, 52.0f), Ui.dp(activity, 52.0f)));
                        TextView textViewText3 = Ui.text(activity, String.valueOf(resolveInfo.loadLabel(packageManager)), 12.0f, -922625, false);
                        textViewText3.setGravity(17);
                        textViewText3.setMaxLines(2);
                        textViewText3.setPadding(0, Ui.dp(activity, 6.0f), 0, 0);
                        linearLayout2.addView(textViewText3);
                        linearLayout2.setOnClickListener(new View.OnClickListener() { // from class: com.x4d.archiver.OpenSheet.1
                            @Override // android.view.View.OnClickListener
                            public void onClick(View view) {
                                dialog.dismiss();
                                try {
                                    activity.startActivity(new Intent(intentAddFlags).setComponent(new ComponentName(activityInfo.packageName, activityInfo.name)));
                                } catch (Exception e) {
                                    Toast.makeText(activity, "That app could not open the file", 0).show();
                                }
                            }
                        });
                        gridLayout.addView(linearLayout2, new ViewGroup.LayoutParams(iDp2, -2));
                    }
                }
                i = i2 + 1;
            } else {
                ScrollView scrollView = new ScrollView(activity);
                scrollView.addView(gridLayout);
                linearLayout.addView(scrollView, new LinearLayout.LayoutParams(-1, -2, 1.0f));
                TextView textViewText4 = Ui.text(activity, "Cancel", 15.0f, -922625, true);
                textViewText4.setGravity(17);
                textViewText4.setBackground(Ui.press(activity, -13359793, 24.0f));
                textViewText4.setOnClickListener(new View.OnClickListener() { // from class: com.x4d.archiver.OpenSheet.2
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        dialog.dismiss();
                    }
                });
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, Ui.dp(activity, 48.0f));
                layoutParams.topMargin = Ui.dp(activity, 10.0f);
                linearLayout.addView(textViewText4, layoutParams);
                dialog.setContentView(linearLayout);
                Window window = dialog.getWindow();
                window.setBackgroundDrawable(new ColorDrawable(0));
                window.setGravity(80);
                dialog.show();
                window.setLayout(iMin - Ui.dp(activity, 24.0f), -2);
                WindowManager.LayoutParams attributes = window.getAttributes();
                attributes.y = Ui.dp(activity, 24.0f);
                window.setAttributes(attributes);
                return;
            }
        }
    }
}
