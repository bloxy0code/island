# Dynamic Island+

Flutter + Kotlin Android starter for a real floating island overlay.

## Package
`com.dynamicisland.plus`

## Build APK without installing Flutter locally
1. Create a GitHub repository and upload the contents of this folder.
2. Push the `main` branch.
3. Open the repository's **Actions** tab.
4. Select **Build Dynamic Island+ APK** and run it (or let the push trigger it).
5. Open the completed workflow run and download the `dynamic-island-plus-release` artifact.
6. Extract the artifact ZIP to get `app-release.apk`.

## Install
Transfer the APK to your Android phone, allow installation from that source, and install it.
Open the app and grant **Display over other apps** and **Notification access**.
Tap **Enable Dynamic Island**.

## Current implementation
- Floating, draggable black pill overlay.
- Tap to expand/collapse.
- Notification listener permission flow and basic incoming notification preview.
- Active media-session lookup and play/pause transport control when Android exposes a session.
- Battery receiver and charging state in the expanded pill.
- Flutter setup screen and GitHub Actions APK build.

## Important limitations
This is an initial functional build, not a polished commercial release. Android/OEM background restrictions can stop or limit overlays. Some media apps do not expose controllable media sessions. Notification previews are basic; per-app filtering, richer layouts, and notification actions still need further integration. Test on your device before relying on it.

The Android scaffold is generated during the workflow using the current stable Flutter SDK, then the native Kotlin integration files are copied into it.
