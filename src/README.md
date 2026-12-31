# X4D Archiver 24.2.0 package

| Path | Contents |
|---|---|
| `AndroidManifest.xml` | Permissions, activities and services |
| `src/com/x4d/archiver/` | Java code, decompiled from the release APK |
| `res/` | Icons, background and XML resources |
| `assets/` | Open-source licenses and processor specs for the decompiler |
| `lib/arm64-v8a/` | Compiled engines: `libx4dz.so` (archive), `libx4dx.so` (copy and move), `libx4dm.so` (APK merge), `libadb.so` (local ADB), `libx4ddec.so` (decompiler) |

The Java was decompiled, so it has no comments and is not expected to compile as is.
Part of `Transfer.java` did not decompile. The engines are compiled binaries; their Rust source is not here.
Third-party Java libraries (ZXing, Shizuku) are not copied into `src/`.
