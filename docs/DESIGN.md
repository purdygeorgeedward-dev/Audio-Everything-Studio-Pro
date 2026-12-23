# Audio Everything Studio Pro

## Product architecture

The application is one non-destructive production studio, not a bundle of disconnected tools. Think of editing audio as working on a canvas: tracks are layers, clips are selected regions, effects are reversible filters. Artist profiles and album/song projects are independent of any AI provider.

The intended six production workspaces are Artists, Arrange, Instruments, Record, Mix and Export. All use one song, transport and native audio graph. Task-focused portrait layouts and broad landscape timeline/mixer layouts share graphite panels, compact studio controls and cyan selection, with meter colors reserved for actual audio levels.

## Core data

`Artist -> Album -> Song -> Track -> Clip`. Each object has a stable identity. Audio assets are immutable imports; clips describe source positions, timeline offsets, duration, fades and editable gain. Songs carry tempo, key, meter, sections, lyrics and style notes. History is an edit transaction log. Save atomically and version the persisted format. Unknown or invalid schemas must preserve existing data and fail clearly.

## Engine contract

The target is native C++ Oboe with sample-clocked scheduling, stereo graph and realtime-safe DSP. UI communicates through bounded commands; I/O and analysis happen off callback threads. MIDI events, playback and exported audio must use a common timing model. Fail gracefully when device performance cannot support a feature.

Evaluate AMY (MIT, https://github.com/shorepine/amy) for synthesis, selected DaisySP MIT modules and audited Airwindows modules. Do not bundle DaisySP-LGPL modules, GPL/AGPL code, unlicensed recordings or unverified model binaries in the initial proprietary-release design.

External Suno, ACE Music and Perchance handoffs are manual, using local files and user-initiated browser actions. Provider automation, direct paid endpoints, on-device generative AI, AI singing, unverified vocoder and realtime pitch correction are excluded. Asset provenance is descriptive and does not certify commercial rights.

## Initial milestone

The first build exposes only Artists, Song, and Audio Lab. Local artist, album and song metadata use a versioned atomic snapshot, lyrics and style notes are editable, the audio lab tests native sample-clocked Oboe output (not recording or a full DAW). The six production tabs become visible only as their implementations land.

## Subsequent gates

1. Validate Android build and the real Galaxy A26 output route, underruns, heat, and actual latency. Implement safe input probe and measure round-trip timing.
2. Project media import, microphone recording, editable timeline, synchronized playback, undo and offline WAV export.
3. Drum machine, MIDI piano roll, AMY synth/sampler; benchmark polyphony and timing.
4. Working stereo mixing, metering, EQ, compressor/reverb, stems and MIDI export.
5. Asset references, mastering, provider handoff, extended export and user-supplied provenance.

Before release validate Android native 16 KB page support, all dependencies and every operation on actual devices. No release is signed or distributed until application ID, signing, licenses and feature benchmarks are confirmed.
