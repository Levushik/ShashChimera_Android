# build_engines.sh

Cross-compilation script for Alexander and ShashChess for Android. Runs once before building the APK.

## Running

```bash
export ANDROID_NDK_ROOT=/path/to/android-ndk-r27c
bash android/scripts/build_engines.sh
```

## What it does

1. Checks `$ANDROID_NDK_ROOT` and the presence of the toolchain (`toolchains/llvm/prebuilt/{host}/bin`)
2. Adds NDK bin to `$PATH` (clang++, strip, etc.)
3. Builds each engine twice: `ARCH=armv8` (arm64-v8a) and `ARCH=armv7` (armeabi-v7a)
4. Downloads NNUE `nn-37f18f62d772.nnue` if missing (curl or wget)
5. Copies `.avt` files from `Alexander/examples/` to assets

## Resulting files

```
android/app/src/main/assets/
├── engines/
│   ├── arm64-v8a/
│   │   ├── libalexander.so
│   │   └── libshashchess.so
│   └── armeabi-v7a/
│       ├── libalexander.so
│       └── libshashchess.so
├── networks/
│   └── nn-37f18f62d772.nnue
└── avatars/
    └── *.avt
```

## Functions

### `build_engine(name, src, binary, arch, out_dir)`
- `make objclean` — cleans object files from the previous ABI (mandatory, otherwise linking fails)
- `make -j build ARCH=... COMP=ndk` — cross-compilation via NDK Clang
- `make strip` — removes debug symbols (~50–70% size savings)
- Renames `alexander` → `libalexander.so` (Android requires `.so` in `lib/`)

### `download_nnue()`
Downloads `nn-37f18f62d772.nnue` (3.4 MB). Tries the main URL, on error — GitHub mirror. Skips if the file already exists.

### `copy_avatars()`
Copies all `.avt` files from `Alexander/examples/` to assets. Warns if the directory is missing.

## Technical details

- `COMP=ndk` — special mode in Alexander/ShashChess Makefile for Android NDK
- API level: hardcoded 29 in compiler names (`aarch64-linux-android29-clang++`)
- Flags: `-fPIE -pie` (mandatory for Android 5+), `-static-libstdc++`
- Livebook/curl is disabled automatically on Android (condition in Makefile)
- ELF binaries are renamed to `.so` — Android APK requires this format in `lib/`

## Requirements

- macOS or Linux (host machine)
- Android NDK r27c+
- `curl` or `wget`
- internet for downloading NNUE (or preload manually)
