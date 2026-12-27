package com.x4d.archiver;

import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/* JADX INFO: loaded from: classes11.dex */
final class PasteGuard {
    static final String MERGE = "m(){ if [ -d \"$2\" ] && [ ! -L \"$2\" ]; then [ -d \"$1\" ] || { echo \"Not replaced, a folder has this name: $2\"; return 1; }; for f in \"$1\"/* \"$1\"/.[!.]* \"$1\"/..?*; do [ -e \"$f\" ] || [ -L \"$f\" ] || continue; m \"$f\" \"$2/${f##*/}\" || return 1; done; rmdir \"$1\"; elif [ -d \"$1\" ] && [ -e \"$2\" ]; then echo \"Not replaced, a file has this name: $2\"; return 1; else mv -f \"$1\" \"$2\"; fi; }; ";

    private interface Chosen {
        void go(List<Item> list);
    }

    PasteGuard() {
    }

    static final class Item {
        final String from;
        boolean replace;
        String to;

        Item(String str, String str2) {
            this.from = str;
            this.to = str2;
        }
    }

    static void local(MainActivity mainActivity) {
        if (Task.running) {
            mainActivity.toast("Wait for the current task to finish");
            return;
        }
        File file = mainActivity.dir;
        boolean z = mainActivity.cutting;
        boolean zRestricted = mainActivity.restricted(file.getPath());
        ArrayList<String> arrayList = new ArrayList(mainActivity.clip);
        for (String str : arrayList) {
            if ((file.getPath() + "/").startsWith(str + "/")) {
                mainActivity.toast("Cannot paste a folder into itself");
                return;
            }
            zRestricted |= mainActivity.restricted(str);
        }
        if (zRestricted && !Adb.ready()) {
            mainActivity.toast("Connect Root access first");
        } else {
            ask(mainActivity, file, arrayList, arrayList, z, zRestricted, new AnonymousClass1(mainActivity, file, z, zRestricted));
        }
    }

    /* JADX INFO: renamed from: com.x4d.archiver.PasteGuard$1, reason: invalid class name */
    class AnonymousClass1 implements Chosen {
        final /* synthetic */ File val$dir;
        final /* synthetic */ MainActivity val$m;
        final /* synthetic */ boolean val$move;
        final /* synthetic */ boolean val$viaShell;

        AnonymousClass1(MainActivity mainActivity, File file, boolean z, boolean z2) {
            this.val$m = mainActivity;
            this.val$dir = file;
            this.val$move = z;
            this.val$viaShell = z2;
        }

        @Override // com.x4d.archiver.PasteGuard.Chosen
        public void go(List<Item> list) {
            if (Task.running) {
                this.val$m.toast("Wait for the current task to finish");
                return;
            }
            String str = this.val$dir.getPath() + "/x4d-replacing-" + System.currentTimeMillis();
            StringBuilder sbStart = Engine.start(this.val$m, this.val$move);
            ArrayList arrayList = new ArrayList();
            for (Item item : list) {
                if (item.replace) {
                    arrayList.add(item);
                }
                Engine.add(sbStart, item.from, item.replace ? str + "/" + ArcOps.name(item.to) : item.to);
            }
            Task.Done done = new Task.Done() { // from class: com.x4d.archiver.PasteGuard.1.1
                @Override // com.x4d.archiver.Task.Done
                public void done(final int i, final String str2) {
                    AnonymousClass1.this.val$m.ui.post(new Runnable() { // from class: com.x4d.archiver.PasteGuard.1.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            AnonymousClass1.this.val$m.finished(i, str2, "Done");
                        }
                    });
                }
            };
            String str2 = this.val$move ? "Moving" : "Copying";
            if (arrayList.isEmpty()) {
                Resume.start(this.val$m, str2, sbStart.toString(), this.val$viaShell, null, null, done);
            } else {
                this.val$m.startTask(str2, "m(){ if [ -d \"$2\" ] && [ ! -L \"$2\" ]; then [ -d \"$1\" ] || { echo \"Not replaced, a folder has this name: $2\"; return 1; }; for f in \"$1\"/* \"$1\"/.[!.]* \"$1\"/..?*; do [ -e \"$f\" ] || [ -L \"$f\" ] || continue; m \"$f\" \"$2/${f##*/}\" || return 1; done; rmdir \"$1\"; elif [ -d \"$1\" ] && [ -e \"$2\" ]; then echo \"Not replaced, a file has this name: $2\"; return 1; else mv -f \"$1\" \"$2\"; fi; }; mkdir " + ArcOps.q(str) + " && " + ((Object) sbStart) + PasteGuard.replaceStep(str, arrayList), this.val$viaShell, null, null, done);
            }
            this.val$m.clip.clear();
            this.val$m.drawBottom();
        }
    }

    static void extract(final MainActivity mainActivity, final File file, final File file2, final String str) {
        final boolean z = mainActivity.cutting;
        ask(mainActivity, file2, new ArrayList(mainActivity.arcClip), null, z, false, new Chosen() { // from class: com.x4d.archiver.PasteGuard.2
            @Override // com.x4d.archiver.PasteGuard.Chosen
            public void go(List<Item> list) {
                if (Task.running) {
                    mainActivity.toast("Wait for the current task to finish");
                    return;
                }
                String strScratch = mainActivity.scratch();
                String str2 = file2.getPath() + "/x4d-replacing-" + System.currentTimeMillis();
                ArrayList arrayList = new ArrayList();
                Iterator<Item> it = list.iterator();
                while (it.hasNext()) {
                    arrayList.add(it.next().from);
                }
                String strEngine = mainActivity.engine();
                StringBuilder sb = new StringBuilder(PasteGuard.MERGE);
                ArrayList arrayList2 = new ArrayList();
                for (Item item : list) {
                    if (item.replace) {
                        arrayList2.add(item);
                    }
                }
                if (!arrayList2.isEmpty()) {
                    sb.append("mkdir ").append(ArcOps.q(str2)).append(" && ");
                }
                sb.append(ArcOps.unpack(strEngine, file.getPath(), str, arrayList, strScratch));
                sb.append(" && ").append(ArcOps.q(strEngine.substring(0, strEngine.lastIndexOf(47) + 1) + "libx4dx.so")).append(" mv --strict");
                for (Item item2 : list) {
                    Engine.add(sb, strScratch + "/out/" + item2.from, item2.replace ? str2 + "/" + ArcOps.name(item2.to) : item2.to);
                }
                if (!arrayList2.isEmpty()) {
                    sb.append(PasteGuard.replaceStep(str2, arrayList2));
                }
                if (z) {
                    sb.append(" && ").append(ArcOps.delete(strEngine, file.getPath(), str, mainActivity.clipHidden, arrayList));
                }
                mainActivity.arcClip.clear();
                mainActivity.drawBottom();
                mainActivity.runEdit(z ? "Moving" : "Copying", sb.toString(), strScratch, "");
            }
        });
    }

    static String replaceStep(String str, List<Item> list) {
        StringBuilder sb = new StringBuilder(" && { ");
        for (Item item : list) {
            sb.append("m ").append(ArcOps.q(str + "/" + ArcOps.name(item.to))).append(' ').append(ArcOps.q(item.to)).append(" && ");
        }
        sb.append("rmdir ").append(ArcOps.q(str)).append(" || { echo ").append(ArcOps.q("Some items were not replaced. Their new copies are in " + str)).append("; false; }; }");
        return sb.toString();
    }

    /* JADX WARN: Type inference failed for: r0v0, types: [com.x4d.archiver.PasteGuard$3] */
    private static void ask(final MainActivity mainActivity, final File file, final List<String> list, final List<String> list2, final boolean z, final boolean z2, final Chosen chosen) {
        new Thread() { // from class: com.x4d.archiver.PasteGuard.3
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() {
                StringBuilder sb = new StringBuilder("ls -A1 " + ArcOps.q(file.getPath()) + " && echo // ");
                if (list2 != null) {
                    for (String str : list2) {
                        sb.append("&& { [ ! -d ").append(ArcOps.q(str)).append(" ] || echo ").append(ArcOps.q(str)).append("; } ");
                    }
                }
                final Run runCmd = mainActivity.cmd(sb.toString(), z2);
                mainActivity.ui.post(new Runnable() { // from class: com.x4d.archiver.PasteGuard.3.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (!mainActivity.isDestroyed()) {
                            Objects.requireNonNull(runCmd);
                            PasteGuard.decide(mainActivity, file, list, runCmd.out, z, chosen);
                        }
                    }
                });
            }
        }.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void decide(final MainActivity mainActivity, File file, List<String> list, String str, boolean z, final Chosen chosen) {
        HashSet hashSet = new HashSet();
        final HashSet hashSet2 = new HashSet();
        boolean z2 = false;
        for (String str2 : str.split("\n")) {
            if (str2.equals("//")) {
                z2 = true;
            } else if (z2) {
                hashSet2.add(str2);
            } else {
                hashSet.add(str2.toLowerCase(Locale.ROOT));
            }
        }
        final HashSet hashSet3 = new HashSet(hashSet);
        Iterator<String> it = list.iterator();
        while (it.hasNext()) {
            hashSet3.add(ArcOps.name(it.next()).toLowerCase(Locale.ROOT));
        }
        final ArrayList arrayList = new ArrayList();
        final ArrayList arrayList2 = new ArrayList();
        StringBuilder sb = new StringBuilder();
        for (String str3 : list) {
            Item item = new Item(str3, file.getPath() + "/" + ArcOps.name(str3));
            if (hashSet.contains(ArcOps.name(str3).toLowerCase(Locale.ROOT))) {
                if (!z || !item.to.equals(str3)) {
                    arrayList2.add(item);
                    if (arrayList2.size() <= 8) {
                        sb.append('\n').append(ArcOps.name(str3));
                    }
                }
            } else {
                arrayList.add(item);
            }
        }
        if (arrayList2.isEmpty()) {
            if (!arrayList.isEmpty()) {
                chosen.go(arrayList);
                return;
            } else {
                mainActivity.toast("Already in this folder");
                return;
            }
        }
        if (arrayList2.size() > 8) {
            sb.append("\nand ").append(arrayList2.size() - 8).append(" more");
        }
        Sheet sheet = new Sheet(mainActivity, arrayList2.size() == 1 ? "File already exists" : arrayList2.size() + " items already exist");
        sheet.add(sheet.text(sb.toString().trim() + "\n\nAppend keeps both and adds a number to the new name.", 34, -1));
        final String path = file.getPath();
        sheet.button("Cancel", null);
        sheet.button("Append", new Runnable() { // from class: com.x4d.archiver.PasteGuard.4
            @Override // java.lang.Runnable
            public void run() {
                for (Item item2 : arrayList2) {
                    item2.to = path + "/" + PasteGuard.numbered(ArcOps.name(item2.from), hashSet2.contains(item2.from), hashSet3);
                    arrayList.add(item2);
                }
                chosen.go(arrayList);
            }
        });
        sheet.button("Overwrite", new Runnable() { // from class: com.x4d.archiver.PasteGuard.5
            @Override // java.lang.Runnable
            public void run() {
                for (Item item2 : arrayList2) {
                    if (!item2.to.equals(item2.from)) {
                        item2.replace = true;
                        arrayList.add(item2);
                    }
                }
                if (arrayList.isEmpty()) {
                    mainActivity.toast("That is the same file");
                } else {
                    chosen.go(arrayList);
                }
            }
        });
        sheet.show();
    }

    static String numbered(String str, boolean z, Set<String> set) {
        int iLastIndexOf = z ? -1 : str.lastIndexOf(46);
        String strSubstring = iLastIndexOf > 0 ? str.substring(0, iLastIndexOf) : str;
        String strSubstring2 = iLastIndexOf > 0 ? str.substring(iLastIndexOf) : "";
        int i = 2;
        while (set.contains(str.toLowerCase(Locale.ROOT))) {
            str = strSubstring + " (" + i + ")" + strSubstring2;
            i++;
        }
        set.add(str.toLowerCase(Locale.ROOT));
        return str;
    }
}
