package com.x4d.archiver;

import android.app.AlertDialog;
import android.content.DialogInterface;

/* JADX INFO: loaded from: classes2.dex */
final class Resume {
    private static final String BIN_END = "libx4dx.so' ";

    private Resume() {
    }

    /* JADX INFO: renamed from: com.x4d.archiver.Resume$1, reason: invalid class name */
    class AnonymousClass1 extends Thread {
        final /* synthetic */ MainActivity val$a;
        final /* synthetic */ String val$after;
        final /* synthetic */ String val$before;
        final /* synthetic */ String val$command;
        final /* synthetic */ Task.Done val$done;
        final /* synthetic */ boolean val$shell;
        final /* synthetic */ String val$title;

        AnonymousClass1(MainActivity mainActivity, String str, boolean z, String str2, String str3, String str4, Task.Done done) {
            this.val$a = mainActivity;
            this.val$command = str;
            this.val$shell = z;
            this.val$title = str2;
            this.val$before = str3;
            this.val$after = str4;
            this.val$done = done;
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
            final String str = this.val$a.cmd(Resume.with(this.val$command, "check", ""), this.val$shell).out;
            this.val$a.ui.post(new Runnable() { // from class: com.x4d.archiver.Resume.1.1
                @Override // java.lang.Runnable
                public void run() {
                    if (!AnonymousClass1.this.val$a.isDestroyed()) {
                        StringBuilder sb = new StringBuilder();
                        for (String str2 : str.split("\n")) {
                            if (str2.startsWith("UNFINISHED ")) {
                                sb.append('\n').append(str2.substring(11).trim());
                            }
                        }
                        if (sb.length() == 0) {
                            AnonymousClass1.this.val$a.startTask(AnonymousClass1.this.val$title, AnonymousClass1.this.val$command, AnonymousClass1.this.val$shell, AnonymousClass1.this.val$before, AnonymousClass1.this.val$after, AnonymousClass1.this.val$done);
                        } else {
                            new AlertDialog.Builder(AnonymousClass1.this.val$a).setTitle("Unfinished copy found").setMessage("These did not finish last time:\n" + ((Object) sb)).setCancelable(false).setPositiveButton("Resume", pick("--resume")).setNegativeButton("Skip", pick("--skip-unfinished")).show();
                        }
                    }
                }

                private DialogInterface.OnClickListener pick(final String str2) {
                    return new DialogInterface.OnClickListener() { // from class: com.x4d.archiver.Resume.1.1.1
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialogInterface, int i) {
                            AnonymousClass1.this.val$a.startTask(AnonymousClass1.this.val$title, Resume.with(AnonymousClass1.this.val$command, AnonymousClass1.this.val$command.contains("libx4dx.so' mv") ? "mv" : "cp", " " + str2), AnonymousClass1.this.val$shell, AnonymousClass1.this.val$before, AnonymousClass1.this.val$after, AnonymousClass1.this.val$done);
                        }
                    };
                }
            });
        }
    }

    static void start(MainActivity mainActivity, String str, String str2, boolean z, String str3, String str4, Task.Done done) {
        new AnonymousClass1(mainActivity, str2, z, str, str3, str4, done).start();
    }

    static String with(String str, String str2, String str3) {
        int iIndexOf = str.indexOf(BIN_END) + BIN_END.length();
        return str.substring(0, iIndexOf) + str2 + str3 + str.substring(iIndexOf + 2);
    }
}
