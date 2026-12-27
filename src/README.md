# X4D Archiver 24.0.2 package

| Path | Contents |
|---|---|
| `AndroidManifest.xml` | Permissions, activities and services |
| `src/com/x4d/archiver/` | Java code, decompiled from the release APK |
| `res/` | Icons, background and XML resources |
| `assets/` | Open-source licenses |
| `lib/arm64-v8a/` | Compiled engines: `libx4dz.so` (archive), `libx4dx.so` (copy and move), `libx4dm.so` (APK merge), `libadb.so` (local ADB) |

The Java was decompiled, so it has no comments and is not expected to compile as is.
`Transfer.offer()` did not decompile. The engines are compiled binaries; their Rust source is not here.
Third-party Java libraries (ZXing, Shizuku) are not copied into `src/`.
