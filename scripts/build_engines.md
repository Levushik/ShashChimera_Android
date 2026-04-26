# build_engines.sh

Скрипт кросс-компиляции Alexander и ShashChess для Android. Запускается один раз перед сборкой APK.

## Запуск

```bash
export ANDROID_NDK_ROOT=/path/to/android-ndk-r27c
bash android/scripts/build_engines.sh
```

## Что делает

1. Проверяет `$ANDROID_NDK_ROOT` и наличие тулчейна (`toolchains/llvm/prebuilt/{host}/bin`)
2. Добавляет NDK bin в `$PATH` (clang++, strip и др.)
3. Собирает каждый движок дважды: `ARCH=armv8` (arm64-v8a) и `ARCH=armv7` (armeabi-v7a)
4. Скачивает NNUE `nn-37f18f62d772.nnue` если отсутствует (curl или wget)
5. Копирует `.avt`-файлы из `Alexander/examples/` в assets

## Результирующие файлы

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

## Функции

### `build_engine(name, src, binary, arch, out_dir)`
- `make objclean` — очищает объектные файлы предыдущего ABI (обязательно, иначе линковка падает)
- `make -j build ARCH=... COMP=ndk` — кросс-компиляция через NDK Clang
- `make strip` — удаляет debug-символы (~50–70% экономии размера)
- Переименовывает `alexander` → `libalexander.so` (Android требует `.so` в `lib/`)

### `download_nnue()`
Скачивает `nn-37f18f62d772.nnue` (3.4 MB). Пробует основной URL, при ошибке — GitHub-зеркало. Пропускает если файл уже есть.

### `copy_avatars()`
Копирует все `.avt`-файлы из `Alexander/examples/` в assets. Предупреждает если директория отсутствует.

## Технические детали

- `COMP=ndk` — специальный режим в Makefile Alexander/ShashChess для Android NDK
- API level: hardcoded 29 в именах компиляторов (`aarch64-linux-android29-clang++`)
- Флаги: `-fPIE -pie` (обязательно для Android 5+), `-static-libstdc++`
- Livebook/curl отключается автоматически на Android (условие в Makefile)
- Бинари ELF переименовываются в `.so` — Android APK требует этот формат в `lib/`

## Требования

- macOS или Linux (хост-машина)
- Android NDK r27c+
- `curl` или `wget`
- интернет для скачивания NNUE (или предзагрузить вручную)
