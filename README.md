# USB Photo Transfer

USB Photo Transfer is an offline-first Android app for browsing photos and videos on a phone or a USB OTG drive, selecting individual items, and copying the originals between them. Users can also delete selected media after confirming the action. File operations run locally. The privacy policy and license are fetched from GitHub only when opened in About.

## Features

- Browse media from the phone's primary built-in shared-storage volume through Android MediaStore. Removable SD cards and USB drives appear in the USB gallery when their folders are selected through the Storage Access Framework (SAF).
- Switch between the phone and USB galleries. Each gallery has Photos, Videos, and Albums views, with search by filename or album name.
- Select individual items or all visible items, keep selections while browsing albums, and review their count and size.
- Preview photos full-screen with swipe and zoom gestures. Videos open in an installed video player.
- Copy selected media in either direction: phone to USB or USB to phone. Only explicitly selected items are copied.
- Delete selected phone or USB media with an in-app confirmation. Android may request an additional confirmation before deleting phone media.
- Automatically create `Photos` and `Videos` folders in each chosen destination and route each item to the matching folder.
- Skip duplicate names by default, or choose to keep both or replace a destination file. Transfers show progress, support cancellation, and report files that failed or were skipped.
- Refresh the galleries when phone media or the selected USB storage changes while the app is active.
- Use English, German, or Russian, with system language as the default. Settings also include theme, sorting, grid columns, duplicate behavior, and remembering the USB destination.

## Architecture

- **Phone media:** `PhotoRepository` queries the image and video collections in MediaStore on the primary built-in shared-storage volume on an IO dispatcher, using the media access Android grants. Removable volumes are excluded from the phone gallery.
- **USB media:** `UsbPhotoRepository` traverses the selected SAF folder and its visible subfolders, listing supported image and video files. It does not use custom USB drivers.
- **Selection and settings:** `GalleryViewModel` owns gallery, selection, destination, and settings state using `StateFlow`. Small Kotlin domain helpers handle selection totals, duplicate names, and buffered stream copying.
- **Transfers:** `TransferService` copies from MediaStore or SAF URIs into SAF destinations in the background. It uses temporary destination files, checks byte counts when available, and cleans up incomplete files where the provider allows it.
- **Compose UI:** `PhotoTransferApp` coordinates app navigation and screen state. Gallery, preview/transfer, settings/about, media deletion, and shared helpers are separated into focused UI files.
- **UI:** Jetpack Compose and Material 3 provide the gallery, photo preview, video playback handoff, settings, duplicate prompts, and transfer summary. User-facing strings are in Android resources.

## Requirements and build

- Minimum Android version: Android 10 (API 29).
- Target SDK: 37.
- The project uses Kotlin DSL, Android Gradle Plugin, Jetpack Compose, and the Android SDK configured in the development environment.

Build the debug APK:

```bash
./gradlew :app:assembleDebug
```

The APK is written to:

```text
app/build/outputs/apk/debug/app-debug.apk
```

For a signed release APK, configure a signing key in Android Studio or through a private Gradle configuration, then run `./gradlew :app:assembleRelease`. Do not commit signing keys or credentials.

## Permissions and privacy

- Android 10–12: read access to shared storage for phone photos and videos.
- Android 13+: separate image and video media access. Android 14 and later also support access to only the photos and videos selected in Android's permission dialog.
- SAF grants access only to folders the user selects. The app uses these grants to browse a USB source and to write to the chosen USB or phone destination. It does not request `MANAGE_EXTERNAL_STORAGE` or root access.
- Android 13+: notification permission is requested when a transfer starts so progress can appear in the notification shade. Declining it does not prevent the copy from starting.
- Foreground service permissions support transfers while the app is minimized.
- Internet access is used by the app to fetch the privacy policy or license from the public GitHub repository when the user opens either document. Media browsing and copying do not use the app's network connection. Android's system backup may include private app settings and cached legal documents according to device backup settings; see the [privacy policy](PRIVACY_POLICY.md) and [Android Auto Backup documentation](https://developer.android.com/identity/data/autobackup).
- The app has no account system or analytics, advertising, tracking, or crash-reporting SDKs.

## Use with USB OTG

### Set up and browse a USB drive

1. Connect the USB flash drive to the phone with an OTG adapter.
2. Switch to **USB** and choose a folder through Android's system folder picker. Grant access to that folder. Android and the phone manufacturer determine which attached filesystems are available.
3. The app creates `Photos` and `Videos` inside the chosen folder. The USB gallery shows supported media in that folder and its visible subfolders. The selected folder is also the USB destination for phone-to-USB copies.

### Copy from phone to USB

1. Grant access to the phone photos and videos you want to browse.
2. Switch to the phone gallery, select the items to copy, and tap **Copy to USB**. If no USB folder has been selected, choose one in the system picker first.
3. Photos are copied into `Photos`; videos are copied into `Videos` on the selected USB drive.

### Copy from USB to phone

1. Browse the USB gallery and select the photos or videos to copy.
2. Tap **Copy to Smartphone** and choose a folder on the phone in Android's system picker. The picker starts at internal phone storage, and the app rejects destinations Android identifies as removable storage.
3. The app creates `Photos` and `Videos` inside the chosen phone folder and copies each selected item to the matching folder. The phone destination is chosen when starting this direction of transfer.

Copying in either direction leaves the source files in place. Duplicate names are skipped by default; choosing Rename or Replace requires an explicit user choice. Replace affects only the destination copy.

To remove media, select the items in either gallery and tap **Delete**. The app asks for confirmation before deleting them. Deletion is permanent; deleting phone media may also open Android's system confirmation, while USB deletion uses the folder access you granted through SAF.

## License and legal documents

Copyright (C) 2026 Daniel Sichler. USB Photo Transfer is licensed under the GNU General Public License version 3 (GPL-3.0-only). See [LICENSE](LICENSE) for the full text. The About screen fetches the privacy policy and license from this public repository when requested and keeps the last successfully fetched copies for offline viewing.

## Known limitations

- The app relies on Android SAF and the phone's storage provider to expose USB folders and grant access. It cannot mount drives or add filesystem support that Android does not provide.
- Android media permissions and MediaStore determine which phone items appear. Partial photo/video access limits the gallery to the media Android makes available.
- Video playback requires an installed app that supports the video's format. Android passes that app read access to the video the user opens.
- Free capacity is shown as unavailable because SAF providers do not consistently expose reliable capacity information. A write failure is reported in the transfer summary.
- A device or filesystem provider may reject directory permissions, file creation, or rename operations. In that case the copy is reported as failed, and the app attempts to remove incomplete temporary files or restore a replaced destination file.
- Android places a runtime limit on data-sync foreground services on newer versions. The app cancels safely when that limit is reached; unusually long transfers may need to be retried. See [Android foreground-service timeouts](https://developer.android.com/develop/background-work/services/fgs/timeout).
- SAF and USB filesystem behavior varies by Android version and phone manufacturer. The transfer path must be exercised with physical USB OTG devices before release.
- Automatic backups, cloud synchronization, and image editing are outside the app's transfer workflow. Android system backups of private app data follow the device's backup settings.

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
