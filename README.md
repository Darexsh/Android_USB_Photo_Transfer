# USB Photo Transfer

USB Photo Transfer is an offline-first Android app for choosing photos and videos stored on a phone and copying their original files to a folder selected on a USB OTG drive. Media browsing and transfers run locally; the privacy policy and license are fetched from GitHub only when opened. The app never edits or deletes source files.

## Architecture

- **Gallery:** `PhotoRepository` queries both image and video collections in `MediaStore` on an IO dispatcher. The Compose lazy grid loads image thumbnails through Coil and extracts cached video frame thumbnails; albums are grouped from MediaStore metadata.
- **Selection and settings:** `GalleryViewModel` owns selection, gallery, destination, and settings state using `StateFlow`. Small pure Kotlin domain helpers handle selection totals, duplicate names, and buffered stream copying.
- **Destination access:** The Android Storage Access Framework directory picker grants the app access to the chosen folder. The app persists that URI permission when Android allows it and the remember-destination option is enabled.
- **Transfer:** `TransferService` runs a user-started foreground data-sync service. It copies into temporary destination files, checks byte counts when MediaStore provides a source size, then renames completed files. Failed or cancelled partial files are removed where the provider allows it. Existing files are skipped by default; the user can choose to keep both or replace.
- **UI:** Jetpack Compose and Material 3 provide the gallery, photo preview, video playback handoff, settings, conflict prompts, and transfer summary. English, German, and Russian strings are kept in Android resources.

## Build

The project uses Kotlin DSL, Android Gradle Plugin 9.5.3, Kotlin built-in support from AGP, and the Android SDK 37 platform.

```bash
./gradlew :app:assembleDebug
```

The debug APK is written to:

```text
app/build/outputs/apk/debug/app-debug.apk
```

For a signed release APK, configure a signing key in Android Studio or through a private Gradle configuration, then run `./gradlew :app:assembleRelease`. Do not commit signing keys or credentials.

## Required permissions

- Android 10–12: read access to shared storage for MediaStore photos and videos.
- Android 13+: separate image and video media access. Android 14 and later also support Android's selected-photos-and-videos access mode.
- Android 13+: notification permission is requested when a transfer starts so transfer progress can appear in the notification shade. Declining it does not grant the app any additional photo or file access.
- Foreground service permissions support transfers while the app is minimized.
- The destination folder is accessed through SAF URI permissions. The app does not request `MANAGE_EXTERNAL_STORAGE` or root access. Internet access is used only when you open the privacy policy or license; both documents are fetched from this public GitHub repository and cached for offline reading.

## Use with USB OTG

1. Connect the USB flash drive to the phone with an OTG adapter.
2. Grant media access and select photos or videos to copy. Long-press a photo thumbnail to preview it; videos open in an installed video player. Swipe to move between photo previews and pinch or double-tap to zoom.
3. Choose a destination folder through the system folder picker. Select the USB drive in that picker; Android and the device manufacturer determine which attached filesystems are exposed.
4. Start the copy and leave the drive connected until the result screen reports completion.

The original files stay on the phone. For duplicate names, the initial action is Skip; Rename and Replace require an explicit choice. Replace preserves the old destination file as a temporary backup until the new copy is finalized.

## License

Copyright (C) 2026 Daniel Sichler. USB Photo Transfer is licensed under the GNU General Public License version 3 (GPL-3.0-only). See [LICENSE](LICENSE) for the full text. The About screen fetches the privacy policy and license from this public repository when requested and keeps the last successfully fetched copies for offline viewing.

## Known limitations

- The app does not independently detect USB hardware. SAF is the source of truth for available storage locations and write access, so the user must choose the USB drive in Android's picker.
- Free capacity is shown as unavailable because SAF providers do not consistently expose reliable capacity information. A write failure is reported in the transfer summary.
- A device or filesystem provider may reject directory permissions, file creation, or rename operations. In that case the copy is reported as failed, and the app attempts to remove incomplete temporary files or restore a replaced destination file.
- Android places a runtime limit on data-sync foreground services on newer versions. The app cancels safely when that limit is reached; unusually long transfers may need to be retried. See [Android foreground-service timeouts](https://developer.android.com/develop/background-work/services/fgs/timeout).
- Album names and partial-media access depend on MediaStore and Android permissions. Only photos and videos visible to the app are listed. Video playback uses an installed app that supports the video's format.
- SAF and USB filesystem behavior varies by Android version and phone manufacturer. The transfer path must be exercised with physical USB OTG devices before release.
- Automatic backup, cloud features, image editing, and deletion of source files are out of scope.

## Tests and verification

Run JVM tests for selection logic, duplicate naming, and stream-copy verification:

```bash
./gradlew :app:testDebugUnitTest
```

Run the app launch instrumentation test on a connected Android device or emulator:

```bash
./gradlew :app:connectedDebugAndroidTest
```

Automated tests cover pure selection and file-copy helpers plus a basic app launch. They do not verify MediaStore video thumbnails, SAF provider behavior, USB disconnection, destination capacity, or real flash-drive writes. Those cases require physical-device testing with OTG hardware.
