# Chess Royale

Chess Royale is an Android chess application featuring AI-powered analysis, training modes, and competitive gameplay. The app integrates two powerful chess engines (Alexander and ShashChess) to provide deep analysis, personalized coaching, and challenging opponents.

## Features

- **AI Analysis**: Real-time position evaluation with two engines for cross-verification
- **Sensei Mode**: Personalized chess coaching with guided moves and hints
- **Game Modes**: Play against AI opponents with adjustable difficulty
- **Position Import**: Load games from PGN files for analysis
- **Cross-Evaluation**: Compare engine evaluations side-by-side
- **Background Analysis**: Continue analysis even when the app is minimized
- **Offline-First**: Works without internet for core features

## Architecture

The app is built with modern Android development practices:

- **Language**: Kotlin
- **UI**: Fragments with Navigation Component, ViewModels, LiveData
- **Dependency Injection**: Hilt
- **Database**: Room for game history
- **Networking**: Retrofit for backend communication
- **Charts**: MPAndroidChart for statistics
- **Chess Logic**: ChessLib for move validation and game state

### Key Components

- **Engines**: Alexander (teaching-focused) and ShashChess (analysis-focused)
- **UI Modules**: Play, Analysis, Sensei, Puzzles, Profile
- **Services**: Background analysis service
- **Bridges**: High-level APIs for engine communication

## Documentation

Each class, component, and module in this project has detailed documentation in its own `.md` file. These files explain the purpose, implementation, and usage of each part:

- **Root level**: `build.md` (app configuration), `scripts/build_engines.md` (engine compilation)
- **Engine components**: `DualEngineController.md`, `EngineManager.md`, `UCIBridge.md`, etc.
- **UI components**: `AnalysisFragment.md`, `OracleViewModel.md`, etc.
- **All Java/Kotlin files** have corresponding `.md` files with comprehensive explanations

## Building the Project

### Prerequisites

- **Android Studio**: Arctic Fox or later
- **Android SDK**: API 26+ (minSdk 26)
- **Android NDK**: r27c+ (for engine compilation)
- **Java**: JDK 11+
- **Git**: For cloning repositories

### Setup

1. **Clone the repositories**:
   ```bash
   git clone https://github.com/your-repo/chess-variant.git
   cd chess-variant/android
   ```

2. **Build the chess engines**:
   ```bash
   export ANDROID_NDK_ROOT=/path/to/android-ndk-r27c
   bash scripts/build_engines.sh
   ```
   This compiles Alexander and ShashChess for Android ARM architectures.

3. **Open in Android Studio**:
   - Import the `android` directory as a project
   - Sync Gradle files
   - Build and run on device/emulator

### Build Configuration

Key settings in `app/build.gradle`:
- `minSdk 26`: Required for ProcessBuilder features
- `targetSdk 34`: Android 14
- `abiFilters`: arm64-v8a, armeabi-v7a, x86_64
- No compression for engine files (.so, .nnue, .avt)

## Running

- **Debug**: Uses localhost backend at `10.0.2.2:8000` (Android emulator)
- **Release**: Update `BASE_URL` in `build.gradle` for production backend

## Project Structure

```
android/
├── app/                          # Main application module
│   ├── build.md                  # App configuration docs
│   ├── src/main/
│   │   ├── AndroidManifest.md    # Permissions and components
│   │   ├── java/com/chessroyale/
│   │   │   ├── engine/           # Chess engine management
│   │   │   │   ├── DualEngineController.md
│   │   │   │   ├── EngineManager.md
│   │   │   │   ├── UCIBridge.md
│   │   │   │   └── ...
│   │   │   └── ui/               # User interface modules
│   │   │       ├── analysis/     # Analysis screens
│   │   │       ├── play/         # Game screens
│   │   │       └── ...
│   │   └── assets/               # Pre-built engines and data
│   └── build/                    # Generated build files
├── scripts/
│   └── build_engines.md          # Engine compilation guide
├── build.gradle                  # Root build file
└── settings.gradle
```

## Contributing

1. Each new class/component should have a corresponding `.md` documentation file
2. Follow the existing patterns for engine integration and UI architecture
3. Test on multiple Android versions and architectures

## License

[Add your license information here]

## Acknowledgments

- Alexander and ShashChess engines
- ChessLib for chess logic
- Various open-source libraries (see `app/build.gradle`)