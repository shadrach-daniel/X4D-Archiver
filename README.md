<p align="center">
  <a href="docs/x4d-archiver-ad.mp4">
    <img src="docs/x4d-preview.gif" width="100%" alt="X4D Archiver preview">
  </a>
</p>
<p align="center"><a href="docs/x4d-archiver-ad.mp4"></a></p>


# X4D Archiver

<p align="center"><img src="docs/logo.png" width="180" alt="X4D Archiver logo"></p>

<h3 align="center">Tired of juggling multiple apps and tools? Need faster file processing?</h3>

<p align="center"><b>Manage, compress, install and share files from one small app.</b><br>
No more switching between a file manager, an archiver, an XAPK installer and a sharing app.</p>

**Version 24.2.0** · Android 8.0+ (API 26) · arm64-v8a · package `com.x4d.archiver`

## Contents
- [Built for backups](#built-for-backups)
- [Features](#features)
- [Sharing phone to phone](#sharing-phone-to-phone)
- [Binary tools](#binary-tools)
- [Why Rust](#why-rust)
- [Install](#install)
- [Using it](#using-it)
- [Permissions](#permissions)
- [How it works](#how-it-works)
- [Tests](#tests)
- [Performance](#performance)
- [License and third-party software](#license-and-third-party-software)

## Built for backups

Pack photos, documents, projects and app files into one archive that is easier to store and move.

| Need | What to use |
|---|---|
| Smallest archive | **7z** or **tar.xz** at a high level, such as **Ultra** |
| Fastest backup | **Store**, ideal for videos, photos and music that are already compressed |
| Privacy | **AES-256** password, with file-name encryption on supported formats |
| Size limits | Split into 10, 100, 700 or 4000 MB volumes |
| Peace of mind | **Test** the archive before you delete the originals |

How much space you save depends on your files. Keep your password safe, because you need it to open the backup.

## Features

### Archives
- Create **zip, 7z, rar, tar, tar.gz, tar.xz**
- Open and extract zip, 7z, rar, tar, gz, bz2, xz, zst, jar, apk, iso, cab and `.001` volumes
- Edit zip, 7z, rar, tar, jar and apk in place (editing an APK or JAR breaks its signature)
- Six compression levels, from Store to Ultra
- ZipCrypto or AES-256 passwords, including file-name encryption for supported formats
- Split into 10, 100, 700 or 4000 MB volumes
- Test an archive, or delete the source files after compression

### File management
- Copy and move with live speed in MB/s or KB/s
- Previews for images, videos, PDFs and APK icons
- Search, sorting and hidden files
- Four item sizes, custom background and optional bottom info bar
- Hands `.apk` files to Android's installer
- Root, local ADB (LADB) or Shizuku for restricted folders (ADB and Shizuku give shell access, not root)

### APK family
| Type | What X4D Archiver does |
|---|---|
| APK | **X4D Installer** shows version, API levels, size, processor, permissions and signature before installing |
| APKS, XAPK, APKM | **Install** the split packages, or **Compile to APK** to merge them into one file |
| OBB game data | Saves it to `Android/obb/<package name>`, since it cannot go inside an APK |

**Signature check:** the installer compares the SHA-256 of the package with the installed app, and warns when they differ.

**Compile to APK** signs the result with a new key, so uninstall the original app before installing it. Uninstalling removes that app's data.

## Sharing phone to phone

### Wireless (NFC or QR, over a hotspot)
1. On the sender, select files and choose **Send (NFC & Hotspot)**.
2. On the receiver, open **Receive (NFC & QR)**.
3. Hold the phones back to back, or scan the sender's QR code.
4. The receiver joins the sender's local hotspot and the files are saved to `Download/X4D Transfer`.

No internet connection or router is needed. The sender can also **Use same Wi-Fi instead**. Turn off your normal hotspot or tethering first, and keep Location on. Turn on **Auto-accept sender's network** to join without tapping Connect. It needs a one-time ADB pairing (Android 11 or newer) or Shizuku.

### Wired (USB cable)
1. Connect the two phones with a USB cable or OTG adapter.
2. Unlock the other phone and set its USB mode to **File transfer**.
3. Open it in X4D Archiver to browse, copy, move and delete its files.

This uses Android's MTP, so it shows only the storage the other phone exposes, such as internal shared storage and an SD card. Very large files cannot be renamed over USB, and neither can folders.

## Binary tools

Look inside firmware, boot images, native libraries and other binary files, and edit them on your phone.

### Hex editor
- Tap a row to edit its bytes. The file size stays the same.
- Find text or hex, such as `7F 45 4C 46`, and jump to any offset.
- List and filter the text strings in a file, and edit them within their length limit.
- Undo changes before saving. A copy of the original is kept when you save.

### Parts
- Scan a file for parts inside it, such as ZIP, ELF, PNG, GZIP or SQLite data.
- Extract the parts to a folder, edit them, then put them back. Each part must keep its size.

### Code view
- Read ARM and ARM64 code as **Assembly**, or use **Decompile to C** for C-like code.
- Browse the functions found in a file.
- Works on files up to 64 MB. The C output is a reconstruction, not the original source.

## Install
1. Download the APK from this repository's Releases page.
2. Open it and allow your browser or file manager to install apps.
3. Start X4D Archiver and allow **All files access**.

## Using it
| Goal | What to do |
|---|---|
| Make an archive | Select files, tap **Compress**, choose format, level and password |
| Extract | Open the archive's menu, then **Extract here** or **Extract to folder** |
| Receive files | Open **Receive (NFC & QR)**, then tap the phones' backs or scan |
| Send files | Select files, then **Send (NFC & Hotspot)** |

**Which level?** Use **Store** for videos, photos and music, which barely shrink. Use a higher level for text and documents.

**Which password type?** AES-256 is much stronger. ZipCrypto is weak and only worth using for compatibility or when security matters little.

## Permissions
| Permission | Used for |
|---|---|
| All files access | Browsing and archiving your files |
| Install and delete packages, query all packages | APK handling |
| Location, nearby Wi-Fi devices, Wi-Fi state | Hotspot transfers |
| NFC, camera | Tap to connect and QR scanning |
| Notifications, foreground service, wake lock | Long tasks in the background |
| Internet, network state | Local connections between devices and ADB |
| Secure settings, Shizuku | Optional restricted-folder access |

## How it works
The interface is Java. Heavy work runs in native binaries:

| File | Role |
|---|---|
| `libx4dz.so` | X4D's Rust archive engine |
| `libx4dx.so` | On-device copy and move |
| `libx4dm.so` | Merges split APK packages |
| `libadb.so` | Local ADB connection |
| `libx4ddec.so` | Disassembles and decompiles ARM and ARM64 code |

## Why Rust
- **Native speed:** the engine compiles to machine code, with no garbage collector pausing it.
- **Safer parsing:** archives are untrusted input, and safe Rust prevents many memory bugs such as buffer overflows.
- **Multiple cores:** Rust's checks make parallel work, such as extracting many files at once, safer to write.
- **One small engine:** a single self-contained binary handles the archive formats.

Rust does not make every job faster. Storage speed and ciphers such as ZipCrypto still set limits.

## Tests

### Engine round-trip, version 24.0.2
**30 of 30 checks passed.** The test creates archives from random data, text, an empty file and a non-English file name, extracts them and compares every byte.

| Area | Covered |
|---|---|
| ZIP | Levels 0, 1, 5 and 9 |
| Other formats | 7z, rar, tar, tar.gz, tar.xz |
| Passwords | ZipCrypto, AES-256, 7z AES, wrong password rejected |
| Compatibility | 7-Zip reads the ZIP and 7z output |

Run it with `qemu-aarch64` and `7z` installed:

```sh
sh tests/roundtrip.sh path/to/libx4dz.so
```

These ran under ARM emulation on a computer. They do not cover the app's screens, sharing, split volumes, editing archives or speed.

## Performance
Developer's own timings on one phone with one 4.79 GB MKV, ZipCrypto.

Version 9.2, Fast mode, five runs:

| Run | 1 | 2 | 3 | 4 | 5 | Average |
|---|---|---|---|---|---|---|
| Compress (s) | 25 | 26 | 29 | 26 | 28 | 26.8 |
| Extract (s) | 27 | 31 | 22 | 29 | 24 | 26.6 |

Version 10 (internal build turbo7), single run:

| Operation | Time |
|---|---|
| Plain file copy (reference) | 25 s |
| Store, compress | 22 s |
| Store, extract | 19 s |

The two tables use different modes and run counts, so they are not a like-for-like comparison. Version 24.0.2 has not been re-timed.

## License and third-party software
Copyright (c) 2026 X4D. All rights reserved.

The app uses open-source components that keep their own licenses. See `assets/licenses.txt` in the APK.

RAR and WinRAR are trademarks of their owner. This project is not affiliated with RARLAB.
