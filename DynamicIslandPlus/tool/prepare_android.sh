#!/usr/bin/env bash
set -euo pipefail
# Generate the standard Android host project using the installed Flutter SDK.
flutter create --platforms=android --org com.dynamicisland --project-name plus .
# Replace generated Android app entry point and manifest with this project's native integration.
cp android_custom/AndroidManifest.xml android/app/src/main/AndroidManifest.xml
mkdir -p android/app/src/main/kotlin/com/dynamicisland/plus
cp android_custom/MainActivity.kt android/app/src/main/kotlin/com/dynamicisland/plus/MainActivity.kt
cp android_custom/IslandOverlayService.kt android/app/src/main/kotlin/com/dynamicisland/plus/IslandOverlayService.kt
cp android_custom/IslandNotificationListener.kt android/app/src/main/kotlin/com/dynamicisland/plus/IslandNotificationListener.kt
