# iOS Emoji Changer (starter APK project)

Android app starter: choose a picture, pick an emoji sticker, export PNG, and share it to WhatsApp/TikTok/Instagram.

## Important limitation
This app adds an emoji as part of an image. It does **not** replace Android's system emoji font, and it cannot force emoji text in other apps to render as Apple/iOS emoji. The displayed sticker glyph currently comes from the Android device font. For authentic Apple-style artwork, provide licensed/allowed PNG sticker assets and replace the text-rendering step with image assets.

## Build APK
Open this project in Android Studio and sync Gradle, or push it to GitHub. The workflow at `.github/workflows/build-apk.yml` builds a debug APK automatically on push or manual run. Download the artifact `ios-emoji-changer-debug-apk` from the GitHub Actions run.

## Share support
The current source uses AndroidX FileProvider; add the dependency and provider configuration below before building:

In `app/build.gradle.kts`, add:
`implementation("androidx.core:core-ktx:1.15.0")`

Inside `<application>` in `AndroidManifest.xml`, add:
```xml
<provider
    android:name="androidx.core.content.FileProvider"
    android:authorities="${applicationId}.provider"
    android:exported="false"
    android:grantUriPermissions="true">
    <meta-data
        android:name="android.support.FILE_PROVIDER_PATHS"
        android:resource="@xml/file_paths" />
</provider>
```
Create `app/src/main/res/xml/file_paths.xml`:
```xml
<paths><cache-path name="shared_images" path="."/></paths>
```
