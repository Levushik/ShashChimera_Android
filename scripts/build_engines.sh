#!/usr/bin/env bash
# build_engines.sh — сборка Alexander и ShashChess для Android (arm64-v8a, armeabi-v7a)
# Запускать из корня проекта: bash android/scripts/build_engines.sh

set -euo pipefail

# ── Конфигурация ──────────────────────────────────────────────────────────────
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/../.." && pwd)"

ALEXANDER_SRC="$PROJECT_ROOT/Alexander/src"
SHASHCHESS_SRC="$PROJECT_ROOT/ShashChess/src"

ASSETS_DIR="$PROJECT_ROOT/android/app/src/main/assets"
ENGINES_ARM64="$ASSETS_DIR/engines/arm64-v8a"
ENGINES_ARM32="$ASSETS_DIR/engines/armeabi-v7a"
NETWORKS_DIR="$ASSETS_DIR/networks"
AVATARS_DIR="$ASSETS_DIR/avatars"

NNUE_FILE="nn-37f18f62d772.nnue"
NNUE_URL="https://tests.stockfishchess.org/api/nn/$NNUE_FILE"

# ── Проверка NDK ──────────────────────────────────────────────────────────────
if [[ -z "${ANDROID_NDK_ROOT:-}" ]]; then
    echo "ERROR: ANDROID_NDK_ROOT не задан."
    echo "Пример: export ANDROID_NDK_ROOT=/path/to/android-ndk-r27c"
    exit 1
fi

NDK_TOOLCHAIN="$ANDROID_NDK_ROOT/toolchains/llvm/prebuilt"

# Определяем хост-платформу
case "$(uname -s)" in
    Darwin) HOST="darwin-x86_64" ;;
    Linux)  HOST="linux-x86_64"  ;;
    *)      echo "ERROR: Неподдерживаемая платформа: $(uname -s)"; exit 1 ;;
esac

TOOLCHAIN_BIN="$NDK_TOOLCHAIN/$HOST/bin"

if [[ ! -d "$TOOLCHAIN_BIN" ]]; then
    echo "ERROR: Тулчейн не найден: $TOOLCHAIN_BIN"
    echo "Проверьте версию NDK (нужен r27c+) и значение ANDROID_NDK_ROOT."
    exit 1
fi

export PATH="$TOOLCHAIN_BIN:$PATH"
echo "NDK toolchain: $TOOLCHAIN_BIN"

# ── Вспомогательные функции ───────────────────────────────────────────────────
build_engine() {
    local name="$1"      # Alexander | ShashChess
    local src="$2"       # путь к src/
    local binary="$3"    # имя бинаря (alexander | shashchess)
    local arch="$4"      # armv8 | armv7
    local out_dir="$5"   # ENGINES_ARM64 | ENGINES_ARM32

    echo ""
    echo "▶ Собираю $name ($arch)..."

    pushd "$src" > /dev/null

    # Очистка объектных файлов предыдущей архитектуры
    make objclean 2>/dev/null || true

    # Сборка
    make -j"$(nproc 2>/dev/null || sysctl -n hw.ncpu)" \
        build \
        ARCH="$arch" \
        COMP=ndk \
        2>&1 | tail -5

    # Стрип (уменьшаем размер)
    make strip ARCH="$arch" COMP=ndk 2>/dev/null || true

    # Переименовываем и копируем
    mkdir -p "$out_dir"
    cp "$binary" "$out_dir/lib${binary}.so"
    echo "✓ $name ($arch) → $out_dir/lib${binary}.so ($(du -sh "$out_dir/lib${binary}.so" | cut -f1))"

    popd > /dev/null
}

# ── NNUE ──────────────────────────────────────────────────────────────────────
download_nnue() {
    mkdir -p "$NETWORKS_DIR"
    local dest="$NETWORKS_DIR/$NNUE_FILE"

    if [[ -f "$dest" ]]; then
        echo "✓ NNUE уже есть: $dest ($(du -sh "$dest" | cut -f1))"
        return
    fi

    echo "▶ Скачиваю NNUE $NNUE_FILE ..."

    if command -v curl &>/dev/null; then
        curl -fL --progress-bar -o "$dest" "$NNUE_URL" || {
            # Запасной URL
            curl -fL --progress-bar -o "$dest" \
                "https://github.com/official-stockfish/networks/raw/master/$NNUE_FILE"
        }
    elif command -v wget &>/dev/null; then
        wget -q --show-progress -O "$dest" "$NNUE_URL" || \
        wget -q --show-progress -O "$dest" \
            "https://github.com/official-stockfish/networks/raw/master/$NNUE_FILE"
    else
        echo "ERROR: нет curl и wget. Установите один из них."
        exit 1
    fi

    echo "✓ NNUE → $dest ($(du -sh "$dest" | cut -f1))"
}

# ── Аватары (.avt) ────────────────────────────────────────────────────────────
copy_avatars() {
    local examples="$PROJECT_ROOT/Alexander/examples"
    mkdir -p "$AVATARS_DIR"

    if [[ ! -d "$examples" ]]; then
        echo "WARN: $examples не найден, аватары не скопированы."
        return
    fi

    local count=0
    for f in "$examples"/*.avt; do
        [[ -f "$f" ]] || continue
        cp "$f" "$AVATARS_DIR/"
        count=$((count + 1))
    done

    echo "✓ Аватары ($count шт.) → $AVATARS_DIR/"
}

# ── Основной поток ────────────────────────────────────────────────────────────
echo "=== Chess Royale: Android Engine Build ==="
echo "NDK:     $ANDROID_NDK_ROOT"
echo "Project: $PROJECT_ROOT"
echo ""

# Alexander — arm64-v8a
build_engine "Alexander"  "$ALEXANDER_SRC"  "alexander"  "armv8" "$ENGINES_ARM64"

# Alexander — armeabi-v7a
build_engine "Alexander"  "$ALEXANDER_SRC"  "alexander"  "armv7" "$ENGINES_ARM32"

# ShashChess — arm64-v8a
build_engine "ShashChess" "$SHASHCHESS_SRC" "shashchess" "armv8" "$ENGINES_ARM64"

# ShashChess — armeabi-v7a
build_engine "ShashChess" "$SHASHCHESS_SRC" "shashchess" "armv7" "$ENGINES_ARM32"

# NNUE
download_nnue

# Аватары
copy_avatars

echo ""
echo "=== Готово ==="
echo ""
echo "Файлы:"
find "$ASSETS_DIR" -type f | sort | sed 's|.*/assets/|  assets/|'
