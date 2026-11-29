# Ultron Android MVP

Ultron is a privacy-minded Android assistant starter that:

- takes text or voice requests in English, Hindi, Punjabi, French, Spanish, and German (availability depends on installed Android speech services);
- opens installed launcher apps after confirmation;
- performs web searches after confirmation;
- exposes **Home**, **Back**, **Recents**, and **Notifications** only after the user deliberately enables its Accessibility Service;
- produces local app / website starter plans.

## Important boundaries

Android does not allow an app to silently take full control of a device. The Accessibility Service must be enabled by its owner in **Settings → Accessibility**, and Ultron asks for confirmation before every action. It deliberately does not capture screen content, keystrokes, passwords, or other app data.

Do **not** put Gemini/Google or GitHub keys in the source or APK. An APK can be reverse engineered. Put AI API calls behind an authenticated server endpoint and store provider keys only in that server's secret manager.

`QUERY_ALL_PACKAGES` is used only to resolve a requested installed app by name. Google Play restricts this permission; before a Play Store release, replace it with Android's package-visibility declarations or document a qualifying core-use case.

## Build an APK

This phone has the Android SDK packages installed, but Google's `aapt2` build binary is x86_64 and cannot run on the phone's ARM64 environment. Build in Android Studio on a computer or use the included GitHub Actions workflow.

### GitHub Actions (recommended from this phone)

After pushing the project to a GitHub repository, open **Actions → Build Android debug APK → Run workflow**. When it completes, download the `ultron-debug-apk` artifact. This build runs on GitHub's x86_64 Ubuntu runner.

The workflow is at `.github/workflows/android-debug.yml`. It uses the checked-in Gradle wrapper and does not need API keys or repository secrets.

### Android Studio / local x86_64 system

Open `Ultron/` in Android Studio (JDK 17, Android SDK 35), allow Gradle to sync, then run:

```sh
./gradlew assembleDebug
```

The installable debug APK will be at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

For a release, create your own signing key and use Android Studio's **Generate Signed Bundle / APK**. Never share that key or its password.
