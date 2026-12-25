# AI Equalizer (Android prototype)

A Kotlin + Jetpack Compose starter project for live microphone analysis and manual 10-band EQ recommendations.

## Open and build
1. Install Android Studio (current stable) and Android SDK Platform 35.
2. Open this folder in Android Studio.
3. Let Gradle sync.
4. Connect an Android device (or use an emulator with microphone input).
5. Run the `app` configuration.

## What works in this starter
- Dark Compose interface.
- 10-band manual gain controls (-12 dB to +12 dB).
- Microphone permission and live microphone capture.
- Lightweight spectral feature extraction (RMS, spectral centroid, low/high band energy).
- Heuristic genre *estimates* for DJ/EDM, Dangdut/Koplo, Pop/Rock, Reggae-like and unknown.
- AI Auto EQ button that fills suggested values while keeping the controls manual.

## Important limitations
- Genre labels in this starter are rule-based estimates, not a trained AI model. Confidence values are illustrative heuristics, not calibrated probabilities.
- Microphone analysis measures room/device output acoustically and can include noise, echo and feedback. Use headphones or low speaker volume during tests.
- The "Audio internal" button is a placeholder. Android playback capture requires a MediaProjection consent flow and only captures audio from apps that allow capture. Capturing another app's audio does **not** automatically let this app modify that app's output.
- The sliders currently store recommended gain values in the UI. A production EQ needs an audio playback path owned by this app (or supported device/app AudioEffect routing) and DSP filters applied to PCM frames. Android does not provide a universal, guaranteed global equalizer for every app/device.
- The current DFT implementation is intentionally simple for a starter; replace with an optimized FFT and a trained, validated genre classifier (e.g. TensorFlow Lite) for production.

## Suggested production milestones
1. Add MediaProjection + AudioPlaybackCaptureService with explicit user consent.
2. Add an owned music player pipeline and apply peaking biquad filters to PCM.
3. Replace heuristic genre rules with a TensorFlow Lite model trained on licensed, diverse DJ, Dangdut, Koplo and other music clips.
4. Add device/headphone profiles, limiter, clipping detection and persistent presets.
5. Profile CPU, latency, battery and audio quality on real Android devices.

## Privacy
Microphone capture is started only after the user taps the analysis button and grants Android permission. Do not upload audio to an AI service without a separate, explicit consent flow.

## Build APK directly with GitHub (no Android Studio)

1. Create a new **public or private** repository on GitHub, for example `AI-Equalizer`.
2. Extract this ZIP on your phone or computer.
3. Upload the **contents** of the extracted `AIEqualizer` folder to the repository root (including the hidden `.github` folder). Do not upload the ZIP as a single file.
4. Open the repository's **Actions** tab. If GitHub asks, enable Actions.
5. Choose **Build AI Equalizer APK** and press **Run workflow**. A push to `main` also starts a build automatically.
6. When the run finishes with a green check, open that run, scroll to **Artifacts**, and download `AI-Equalizer-debug-apk`.
7. Extract the downloaded artifact ZIP. It contains `app-debug.apk`. Open it on Android and allow installation from that source if Android asks.

The workflow uses GitHub-hosted Ubuntu runners, Java 17, Android SDK 35 and Gradle 8.9. It builds a debug APK for testing, not a Play Store release.

If the build fails, open the failed workflow run and copy the first red error section from the log so it can be diagnosed.
