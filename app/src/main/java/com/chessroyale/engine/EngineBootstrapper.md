# EngineBootstrapper.kt

Extraction of engines and assets from APK to `filesDir` on first launch or update.

## Class `EngineBootstrapper`

Hilt `@Singleton`. Called from `Application.onCreate()` on `Dispatchers.IO`.

---

### `setup()`
Entry point. Compares `settings.assetVersion` with `CURRENT_VERSION`.
- Match → skips (files already in place)
- Differ → sequentially calls `extractEngines()`, `extractNetworks()`, `extractAvatars()`, `createProfilesDir()` → saves new version

Version needs to be changed manually in `CURRENT_VERSION` when any asset changes.

### `enginePath(binaryName) → String`
Returns absolute path to binary in `filesDir/engines/`. Used by `EngineManager` when starting `ProcessBuilder`.

### `extractEngines()` (private)
1. Determines ABI via `primaryAbi()`
2. Copies `libalexander.so` and `libshashchess.so` from `assets/engines/{abi}/`
3. Calls `setExecutable(true, false)` — equivalent to `chmod 755`, **no root**

### `extractNetworks()` (private)
Copies `nn-37f18f62d772.nnue` from `assets/networks/` to `filesDir/networks/`.

### `extractAvatars()` (private)
Lists all files in `assets/avatars/` via `context.assets.list()` and copies each.

### `createProfilesDir()` (private)
Creates `filesDir/profiles/` — directory for `experience.exp` (written by Alexander in runtime).

### `primaryAbi() → String` (private)
Determines primary ABI of device via `Build.SUPPORTED_ABIS[0]`.
Normalizes: `arm64-*` → `arm64-v8a`, `x86_64` → `x86_64`, else → `armeabi-v7a`.
Important: APK contains binaries for all ABI, select only needed.

### `extractAsset(assetPath, dest)` (private)
`context.assets.open(path)` → `dest.outputStream()` → `copyTo()`.
On error throws `RuntimeException` — engine cannot work without binary.

## Constants

| Constant | Value |
|-----------|---------|
| `CURRENT_VERSION` | `"1.0"` — change on asset update |
| `ALEXANDER_BINARY` | `"libalexander.so"` |
| `SHASHCHESS_BINARY` | `"libshashchess.so"` |
| `NNUE_FILE` | `"nn-37f18f62d772.nnue"` |
