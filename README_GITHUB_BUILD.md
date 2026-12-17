# WiFi Share Android — GitHub Actions build

This ZIP contains your uploaded Android project plus a GitHub Actions workflow.

## Build the APK

1. Extract this ZIP.
2. Upload the contents to the root of a GitHub repository. The repository root must contain:
   - `.github/workflows/build-android.yml`
   - `android/settings.gradle`
   - `android/build.gradle`
   - `android/app/build.gradle`
3. Commit and push to `main` or `master`, or open the repository's **Actions** tab.
4. Select **Build WiFi Share Android APK** and click **Run workflow**.
5. Open the completed workflow run.
6. Under **Artifacts**, download `WiFiShare-debug-apk`.
7. Extract the artifact ZIP; it contains `app-debug.apk`.

A push to `main`/`master` that changes files under `android/` also triggers a build.

## Build configuration

- Android Gradle Plugin: 8.7.3
- Gradle: 8.9
- JDK: 17
- Compile SDK: 35
- Minimum Android version: Android 6.0 (API 23)
- Output: debug APK (not a Play Store release-signed APK)

## Notes

- The workflow uses GitHub-hosted Ubuntu runners and does not require Android Studio on your PC.
- This workflow has been added; an actual GitHub Actions build still needs to be run in your repository.
- The current app uses a WebView and connects to the Windows PC by entering its local IP address.
