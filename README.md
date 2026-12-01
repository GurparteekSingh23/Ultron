# Ultron Flutter Android Assistant

Ultron is a privacy-minded multilingual Flutter assistant for Android:

- **Voice and text** requests in English, Hindi, Punjabi, French, Spanish, and German (availability depends on installed Android speech services)
- **Open installed apps** by voice after your confirmation
- **Web search** by voice/text after confirmation
- **Accessibility-gated controls**: Home, Back, Recents, Notifications — only after you enable Ultron in Android Settings → Accessibility and approve each action
- **App / website starter plans** from your idea
- No API keys are embedded in the app

## Device-control boundaries

Android does not allow an app to silently take full control of a device. Ultron's Accessibility Service must be enabled by you in **Settings → Accessibility**, and Ultron asks for confirmation before every action. It deliberately does not capture screen content, keystrokes, passwords, or other app data.

## Build the APK

Flutter's `aapt2` build binary is x86_64 and cannot run on this ARM64 phone, so use the GitHub Actions workflow:

1. Push this repository to GitHub.
2. Open **Actions → Build Flutter Android APK → Run workflow**.
3. When it succeeds, download the `ultron-debug-apk` artifact.

Workflow: `.github/workflows/flutter-apk.yml`

For local builds, install the Flutter SDK and run:

```sh
flutter pub get
flutter build apk --debug
```

The debug APK will be at:

```text
build/app/outputs/flutter-apk/app-debug.apk
```

## Privacy

Never embed Google/Gemini or GitHub keys in the app. An APK can be reverse engineered. Connect AI calls to your own authenticated server and store provider keys there.
