$ErrorActionPreference = "Stop"
flutter create --platforms=android --org com.dynamicisland --project-name plus .
Copy-Item "android_custom/AndroidManifest.xml" "android/app/src/main/AndroidManifest.xml" -Force
$dest = "android/app/src/main/kotlin/com/dynamicisland/plus"
New-Item -ItemType Directory -Force -Path $dest | Out-Null
Copy-Item "android_custom/MainActivity.kt" "$dest/MainActivity.kt" -Force
Copy-Item "android_custom/IslandOverlayService.kt" "$dest/IslandOverlayService.kt" -Force
Copy-Item "android_custom/IslandNotificationListener.kt" "$dest/IslandNotificationListener.kt" -Force
