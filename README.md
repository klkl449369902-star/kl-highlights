# KL Highlights (Android MVP scaffold)

This is the initial Android Studio project scaffold for a vertical 9:16 esports news video maker.

## Current scaffold
- Dark custom esports-themed Compose UI
- Headline field and editable brand placeholder
- Multi-file media picker
- Narrator audio picker
- Initial style controls and Generate button validation
- Media3 Transformer dependencies included for the rendering implementation

## Important
This is a starter source project, **not a finished APK**. The actual rendering pipeline still needs to be implemented and tested: arranging still images/video clips to narration duration, transitions, audio ducking/mixing, caption timing, branded intro/outro, preview, and MP4 export.

## Build
1. Install Android Studio (current stable) and Android SDK Platform 35.
2. Open this folder as a project.
3. Allow Gradle sync to finish.
4. Build > Build Bundle(s) / APK(s) > Build APK(s).

The resulting debug APK is normally at `app/build/outputs/apk/debug/app-debug.apk`.

## Next engineering milestone
Implement a render timeline using AndroidX Media3 Transformer, with generated scene durations, portrait crop, narration track, transition effects, caption overlays, and export progress/error handling.

## GitHub Actions cloud build (no Android Studio on your PC)

The repository includes `.github/workflows/android-apk.yml`. Upload the project to a GitHub repository on the `main` branch. The workflow runs on GitHub-hosted Ubuntu, builds `:app:assembleDebug`, and uploads `app-debug.apk` as the artifact named `KL-Highlights-debug-apk`. You can also start it manually from the Actions tab using **Build KL Highlights APK** > **Run workflow**.

This workflow is a build pipeline for the current starter app. A successful APK build does not mean the planned automatic video editing/rendering features are implemented yet.
