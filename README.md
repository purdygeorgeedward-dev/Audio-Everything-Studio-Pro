# Audio Everything Studio Pro

A native Android music production studio: artist library, a non-destructive song project, and eventually one timeline and native audio graph.

**0.1.0-dev.1 is a foundation preview, not a complete DAW.** Current scope: local artist/album/song creation, saved lyrics and style notes, plus native Oboe output diagnostics. Unimplemented production workspaces are intentionally not represented as working controls.

- [Product design](docs/DESIGN.md)
- [Development log](docs/DEVLOG.md)
- [Android foundation CI](.github/workflows/android.yml)

## Build

JDK 17, Gradle 8.11.1, Android SDK 35, build tools 35.0.0, NDK 28.0.13004108, CMake 3.22.1. Run `gradle :app:assembleDebug :app:lintDebug` after installing those tools. GitHub Actions builds the debug APK artifact when CI passes. The app ID and debug signing are provisional, not a publishing configuration.

Native pulse-clock verification: `g++ -std=c++17 -O2 tests/pulse_clock_test.cpp -o /tmp/studio-clock-test && /tmp/studio-clock-test`.

The studio's offline composition, recording, arranging and mixing are the roadmap. AI generation is optional through user-initiated handoffs, not unofficial APIs. No artist artwork, samples or proprietary assets are bundled.
