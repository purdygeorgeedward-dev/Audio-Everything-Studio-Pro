# Development log

## 0.1.0-dev.1 — December 23, 2026

Initial Android foundation: native UI for artist/album/song creation and local metadata; local atomic JSON autosave, clipboard handoff for lyrics and style notes, Oboe diagnostic with sample-clocked low-level pulses and lifecycle stop. No unimplemented production tabs or AI services are displayed.

Verification in local host: C++ pulse-clock test passed at 48 kHz, 120 BPM with variable callback block lengths, stereo channel agreement, output amplitude bounds and four beat onsets. Java project-model checks and full Android assemble/lint are configured in CI; the local environment has no Android SDK/Gradle/JDK compiler.

Remaining: CI result and APK installation; Galaxy A26 latency and route changes; rotation, interrupted saves, input recording, real audio graph, arrange and export. Do not treat native probe output as measured round-trip latency. No third-party media bundled.

CI attempt 1: both Java model and native pulse-clock tests passed. The runner Android setup action requested obsolete SDK package `tools` and failed before compiling. Removed that setup action in favor of the preinstalled SDK manager; retry pending.

CI attempt 2: SDK installation, Java and C++ compilation and assembleDebug succeeded. Lint rejected windowLightNavigationBar (API 27) with minSdk 26; removed only the incompatible theme attribute. Rerun requested with lint still enforced.
