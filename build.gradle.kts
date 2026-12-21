plugins {
    id("com.android.application") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false
}
- name: Upload APK
  uses: actions/upload-artifact@v4
  with:
    name: vocal-fx-debug-apk
    path: app/build/outputs/apk/debug/*.apk
    if-no-files-found: error
