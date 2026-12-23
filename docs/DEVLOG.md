# Development log

## 0.1.0-dev.1 — December 23, 2026

Initial Android foundation: native UI for artist/album/song creation and local metadata; local atomic JSON autosave, clipboard handoff for lyrics and style notes, Oboe diagnostic with sample-clocked low-level pulses and lifecycle stop. No unimplemented production tabs or AI services are displayed.

Verification in local host: C++ pulse-clock test passed at 48 kHz, 120 BPM with variable callback block lengths, stereo channel agreement, output amplitude bounds and four beat onsets. Java project-model checks and full Android assemble/lint are configured in CI; the local environment has no Android SDK/Gradle/JDK compiler.

Remaining: CI result and APK installation; Galaxy A26 latency and route changes; rotation, interrupted saves, input recording, real audio graph, arrange and export. Do not treat native probe output as measured round-trip latency. No third-party media bundled.

CI attempt 1: both Java model and native pulse-clock tests passed. The runner Android setup action requested obsolete SDK package `tools` and failed before compiling. Removed that setup action in favor of the preinstalled SDK manager; retry pending.

CI attempt 2: SDK installation, Java and C++ compilation and assembleDebug succeeded. Lint rejected windowLightNavigationBar (API 27) with minSdk 26; removed only the incompatible theme attribute. Rerun requested with lint still enforced.

CI attempt 3: SUCCESS. Java project model and native C++ pulse-clock checks passed; Android :app:assembleDebug and :app:lintDebug succeeded. Exact built commit: 5dfb12c90924281e8d8477f611f2b33fe9b2abf8. [Actions run 3](https://github.com/purdygeorgeedward-dev/Audio-Everything-Studio-Pro/actions/runs/51345602773) uploaded the unsigned-for-production debug APK artifact. This is an engineering preview, not a Play release.

### Device acceptance checklist

- Install the debug APK on Galaxy A26. Create an artist, album and song; edit the title, tempo, lyrics and style notes; restart the app and confirm persistence, including valid changes after rotation.
- Open Audio Lab, tap Start output test, listen for steady quiet pulses, record displayed sample rate, frames per burst, buffer frames and performance mode. Verify Stop works, then verify output stops when navigating away or backgrounding.
- Check portrait and landscape readability and keyboard interaction. Report any crash or unexpected loss of data.

The output probe does not measure round-trip delay, and audio recording, multitrack mixing, instruments and export are not yet implemented. Do not publish this preview to Google Play.
