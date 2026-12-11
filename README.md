* * *

<div align="center">

<!-- Showcase placeholder: replace this block with the finished app showcase when it is ready. -->
<div align="center">
  <b>USB Photo Transfer showcase</b><br>
  <sub>The app showcase will be added here.</sub>
</div>

<a href="https://git.io/typing-svg">
  <img src="https://readme-typing-svg.demolab.com/?lines=Your+photos%2C+ready+to+go.;Select+only+what+you+need.;Copy+originals+between+phone+and+USB.;Private+by+design.+Offline+by+nature.&center=true&width=760&color=2D7FF9&pause=1200&duration=3500&size=20" alt="USB Photo Transfer Features" />
</a>

![Projekt-Status](https://img.shields.io/badge/Status-Aktiv-brightgreen)
[![License: GNU GPL v3](https://img.shields.io/badge/License-GPL--3.0--only-blue)](LICENSE)
![Version](https://img.shields.io/badge/Version-1.0-orange)

[![Telegram Bot](https://img.shields.io/badge/Telegram-Bot-2AABEE?logo=telegram&logoColor=white)](https://t.me/darexsh_bot)
[![Buy Me a Coffee](https://img.shields.io/badge/Buy%20Me%20a%20Coffee-yellow?logo=buy-me-a-coffee)](https://buymeacoffee.com/darexsh)
<br><sub>Get release updates on Telegram.<br>If you want to support more apps, you can leave a small donation for a coffee.</sub>

</div>

* * *

## ✨ Authors

| Name | GitHub | Role | Contact | Contributions |
| --- | --- | --- | --- | --- |
| **[Darexsh by Daniel Sichler](https://github.com/Darexsh)** | [Link](https://github.com/Darexsh?tab=repositories) | Android App Development 📱🛠️, UI/UX Design 🎨 | 📧 [E-Mail](mailto:sichler.daniel@gmail.com) | Concept, Feature Implementation, Storage & Transfer Logic, UI Design |

* * *

## 🚀 Overview

**USB Photo Transfer** is an offline-first Android app for browsing photos and videos stored on a phone or a USB OTG drive, choosing exactly which items to move between them, and copying the originals directly.

The app brings a visual media gallery, album browsing, full-screen photo previews, USB folder access, and a reliable copy workflow together in one focused experience. It does not need an account, cloud storage, or an external server. Your source files stay where they are when copying; deletion is a separate action that always asks for confirmation.

### Why USB Photo Transfer feels different

* Browse phone and USB media in matching **Photos**, **Videos**, and **Albums** views
* Select individual items and review their count and combined file size before copying
* Copy original files between built-in phone storage and a user-selected USB destination
* Keep the transfer under your control with progress, duplicate choices, and cancellation
* Work offline for browsing and file operations, with no account, ads, or tracking

**Important note:** USB OTG and filesystem support depend on Android, the phone manufacturer, and the storage provider. The app can only use drives and folders that Android exposes through its system folder picker; it does not mount drives or install filesystem drivers.

* * *

## ✨ Feature Highlights

### Core Experience

* **Phone Gallery**: Browse photos and videos from the phone's primary built-in shared-storage volume in a lazy thumbnail grid. Removable SD cards and USB drives are not mixed into the phone gallery.
* **USB Gallery**: Browse supported photos and videos inside the folder selected for USB access, including visible subfolders. The USB gallery can also be used as the source when copying media back to the phone.
* **Photos, Videos & Albums**: Keep photos and videos in separate views and browse albums discovered from available media rather than from hardcoded folder names.
* **Search**: Search filenames and album names. Searching an album name from the Photos or Videos view shows matching media from that album; the Albums view filters the album list.
* **Individual Selection**: Select items one at a time or select all visible items, preserve selection while browsing albums, and review the number and total size selected. The app never starts a whole-library transfer automatically.
* **Photo Preview**: Open photos full-screen, swipe between images, and use pinch or double-tap gestures to zoom. The preview includes available file details.
* **Video Playback**: Browse video thumbnails and open a selected video in an installed app that supports its format.

### Copying & Media Management

* **Copy in Either Direction**: Copy only explicitly selected photos and videos from the phone to USB or from USB to the phone. The original source files remain untouched by copying.
* **Organized Destinations**: After a destination folder is chosen, the app creates `Photos` and `Videos` subfolders and routes each item to its matching folder. The displayed destination path follows the active Photos or Videos view.
* **Original File Contents**: Copy the source file contents without resizing, compression, or format conversion, preserving the original image or video data and embedded metadata.
* **Duplicate Handling**: Skip existing names by default, keep both by renaming the incoming copy, or replace a destination file after an explicit choice. Duplicate prompts support applying a choice to the remaining conflicts.
* **Transfer Progress**: Follow file and data progress, current filename, speed, and remaining time when available. Transfers run in a foreground service so they can continue while the app is minimized.
* **Safe Cancellation**: Cancel an active transfer. The app attempts to remove incomplete temporary destination files while leaving successfully copied files in place.
* **Transfer Results**: Review copied, skipped, and failed items, open the destination folder where Android supports it, or retry failed copies.
* **Delete with Confirmation**: Delete selected phone or USB media only after confirming the action. Android may request an additional system confirmation for phone media.

### Convenience & Personalization

* **Automatic Refresh**: Refresh phone media when Android reports library changes and monitor the selected USB folder and removable-storage availability while the gallery is open.
* **Destination Management**: Choose USB and phone folders through Android's system folder picker. The app remembers the USB destination when enabled and checks whether it is still available before transfers.
* **Settings**: Choose System, Light, or Dark appearance; set the default sort order, gallery columns, duplicate behavior, and whether to remember the USB destination.
* **Language Mode**: Choose **System Default**, English, German, or Russian.
* **About**: Open the app information, developer links, privacy policy, and GNU license from Settings. The legal documents are fetched from the public GitHub repository when opened and cached for offline reading.
* **Accessible Layout**: Use a responsive gallery grid, clear source switcher, visible selection state, and touch-friendly controls in light and dark themes.

### Privacy-First by Design

* **Local file operations**: Browsing, copying, and deletion happen on the device using Android storage APIs.
* **No cloud transfer**: Photos and videos are never uploaded by the app.
* **User-controlled actions**: The app copies only selected items and deletes media only after confirmation.
* **No accounts or tracking**: The app does not include advertising, analytics, or an account system.

* * *

## 📸 Screenshots

An overview of the current visual experience across the app:

<table>
  <tr>
    <td align="center"><b>Phone Photos</b><br><img src="Screenshots/Photos_internal.png" alt="Phone photos gallery" width="200" height="450"></td>
    <td align="center"><b>Phone Videos</b><br><img src="Screenshots/Videos_internal.png" alt="Phone videos gallery" width="200" height="450"></td>
    <td align="center"><b>USB Gallery</b><br><img src="Screenshots/USB.png" alt="USB media gallery" width="200" height="450"></td>
  </tr>
</table>

<table>
  <tr>
    <td align="center"><b>No USB Connected</b><br><img src="Screenshots/No_USB_connected.png" alt="USB gallery when no drive is connected" width="200" height="450"></td>
    <td align="center"><b>Transfer</b><br><img src="Screenshots/Transfer.png" alt="Media transfer progress" width="200" height="450"></td>
    <td align="center"><b>Settings</b><br><img src="Screenshots/Settings.png" alt="App settings" width="200" height="450"></td>
  </tr>
</table>

* * *

## 📥 Installation

### Build from source

1. Clone or download the repository:

   ```bash
   git clone https://github.com/Darexsh/Android_USB_Photo_Transfer.git
   ```

2. Open the project in **Android Studio**.
3. Sync Gradle and build the project.
4. Run the app on an Android device or emulator.

Build the debug APK from a terminal:

```bash
./gradlew :app:assembleDebug
```

The APK is written to:

```text
app/build/outputs/apk/debug/app-debug.apk
```

For a signed release APK, configure a signing key in Android Studio or through a private Gradle configuration, then run `./gradlew :app:assembleRelease`. Do not commit signing keys or credentials.

### Install via APK

1. Open the [project Releases page](https://github.com/Darexsh/Android_USB_Photo_Transfer/releases) and download a published APK when one is available.
2. Allow installation from unknown sources if Android prompts you.
3. Open the APK on your device and follow the installation steps.

* * *

## 📝 Using the App

### 1. Grant access to your media

* Open the app and allow access to the photos and videos you want to browse.
* Android may let you grant access to only selected media. The gallery shows only items that Android makes available to the app.
* Phone media comes from the built-in primary shared-storage volume. Removable storage is browsed through the USB source instead.

### 2. Browse photos, videos, and albums

* Use the bottom source switcher to choose **USB** or the phone source. The phone source is labeled **Handy** in German and **Телефон** in Russian.
* Choose **Photos**, **Videos**, or **Albums** to browse the selected source.
* Albums are discovered from accessible media. Selecting an album filters its photos or videos while keeping the selection available as you navigate.

### 3. Search for media or albums

* Type a filename or album name into the search bar.
* In **Photos** or **Videos**, searching an album name displays matching items from that album. In **Albums**, search narrows the album list.
* Clear the search text to return to the full view.

### 4. Select the items to copy or delete

* Tap a thumbnail to select or deselect it. Selected items are marked clearly in the grid.
* Use **Select All** for the visible items or clear the current selection with **Clear Selection**.
* Review the selected item count and combined size in the bottom action area before starting a copy or delete action.

### 5. Preview a photo or video

* Open a photo preview to inspect it full-screen, swipe between photos, and zoom with pinch or double-tap gestures.
* Videos open in an installed video player that supports the selected file.
* Return to the gallery to continue selecting items.

### 6. Connect and choose a USB folder

* Connect a USB flash drive with a compatible OTG adapter.
* Switch to **USB** and choose a folder using Android's system folder picker. Grant access when Android asks.
* The app creates `Photos` and `Videos` within the chosen folder. The USB gallery displays the full selected path and shows supported media in the selected folder and its visible subfolders.
* If the drive is disconnected or the chosen folder is no longer available, reconnect it or choose another directory.

### 7. Copy from the phone to USB

* Select photos or videos in the phone gallery and tap **Copy to USB**.
* Choose a USB destination first if one has not been configured or the saved folder is unavailable.
* Photos are copied to the USB `Photos` folder and videos to `Videos`. The original phone files remain in place. After successful copies, the phone selection is cleared.

### 8. Copy from USB to the phone

* Browse the USB gallery and select the items to copy.
* Tap **Copy to Smartphone** and choose a folder on built-in phone storage in Android's system picker. The app rejects destinations Android identifies as removable storage.
* The app creates `Photos` and `Videos` in the chosen phone folder and copies each selected item into the matching folder. The selected USB source files remain in place.

### 9. Resolve duplicate filenames

* Existing destination files are skipped by default, so they are not overwritten accidentally.
* When a conflict is shown, choose to skip it, keep both by renaming the incoming copy, or replace the destination file.
* Use **Apply to All** when the same choice should be used for the remaining conflicts in that transfer.

### 10. Follow or cancel a transfer

* The transfer screen shows overall progress, the current filename, completed and total files, transferred data, and speed or remaining time when available.
* A notification can show transfer status while the app is in the background. Notification permission is optional on Android versions that request it.
* Tap **Cancel Transfer** to stop. The app attempts to remove an incomplete file; successfully completed copies remain in the destination.
* When the transfer finishes, review the result summary and open the destination folder where supported.

### 11. Delete selected media

* Select the items in either gallery and tap **Delete**.
* Review the confirmation prompt before proceeding. Deletion is permanent; Android may show an additional confirmation for phone media.
* Deletion removes the selected source media. It is separate from copying, which leaves source files untouched.

### 12. Keep galleries up to date

* New phone photos and videos appear when Android reports media-library changes while the app is active.
* The USB gallery refreshes when its selected folder changes and checks whether removable storage remains available while you browse.
* If an item or folder was removed outside the app, refresh the source or select another destination if Android reports it is unavailable.

### 13. Personalize the app

* Open **Settings** to choose System, Light, or Dark theme, default sorting, gallery column count, duplicate handling, and whether to remember the last USB folder.
* Choose **System Default**, English, German, or Russian for the app language.

### 14. Read the privacy policy and license

* Open **Settings → About** and choose **Datenschutz / Privacy Policy** or **Lizenz / License**.
* The policy is provided in English. The app fetches the policy and GNU license text from the public GitHub repository when opened and saves the latest successful copies for offline viewing.

### Quick access

* Use the bottom **USB** / phone switcher to move between the two media sources.
* Use the Settings gear to change appearance, language, gallery behavior, and About information.

* * *

## 🔑 Permissions

* **Photos and Videos**: Used to show the phone media that Android grants the app access to. Android 10–12 use shared-storage read access; Android 13 and later use separate image and video permissions, with selected-media access supported on Android 14 and later.
* **Storage Access Framework (SAF)**: Android's system folder picker grants access to the USB folder and any chosen phone destination. The app uses the granted URI permissions to browse or write those folders.
* **Notifications**: Used to show transfer progress on Android versions that require notification permission. Declining notification access does not prevent a copy from starting.
* **Foreground Service**: Allows an active data-transfer operation to continue when the app is minimized or the screen is off, subject to Android's service limits.
* **Internet**: Used only to fetch the privacy policy and project license from GitHub when opened in About. Media browsing, copying, and deletion do not use the app's network connection.

The app does not request `MANAGE_EXTERNAL_STORAGE`, root access, camera access, or access to media beyond the Android permissions and folders the user grants.

* * *

## ⚙️ Technical Details

* Built with **Kotlin** using **Jetpack Compose**, **Material 3**, and an **MVVM** structure.
* Phone images and videos are queried through **MediaStore** on the primary built-in shared-storage volume. Android media permissions control which items are visible.
* USB and destination folders use Android's **Storage Access Framework (SAF)** and `DocumentFile`; the app does not include USB drivers or direct filesystem mounting.
* **Coil** loads gallery thumbnails asynchronously. Lazy grids and thumbnail requests avoid decoding the full-resolution library into memory for the gallery.
* **GalleryViewModel** exposes gallery, selection, destination, and settings state through **StateFlow**. Filtering and sorting work is moved off the UI thread for large media lists.
* **TransferService** performs buffered streaming copies in a foreground service. It writes temporary destination files, checks byte counts when available, and attempts to remove incomplete files on failure or cancellation.
* Settings and the remembered destination are stored locally with **SharedPreferences**. No account or app backend is required.
* The privacy policy and `LICENSE` are fetched as Markdown from the public GitHub repository when requested and cached locally for offline reading.
* UI strings are provided in English, German, and Russian. **System Default** follows the device locale where supported.
* The project uses Gradle Kotlin DSL, Android Gradle Plugin, and Compose. Minimum Android version is **Android 10 (API 29)**; target SDK is **37**.
* JVM tests cover selection logic, duplicate-name planning, and buffered stream copying. An instrumentation test covers basic app launch.

* * *

## 🔒 Privacy

* Privacy Policy: [PRIVACY_POLICY.md](PRIVACY_POLICY.md)

Browsing, copying, and deletion are initiated by the user and happen locally through Android storage APIs. The app does not upload media, include ads, or use analytics. Android device backup settings may include private app data; see the [Android Auto Backup documentation](https://developer.android.com/identity/data/autobackup).

* * *

📜 License
----------

Copyright (C) 2026 Daniel Sichler. USB Photo Transfer is licensed under the **GNU General Public License version 3 (GPL-3.0-only)**.

You are free to use, study, modify, and redistribute this software under the terms of GPL-3.0-only. The license requires preserving applicable notices and making source code available for distributed covered works under the license terms.

The full license is available in the [LICENSE](LICENSE) file.

* * *

## Known Limitations

* USB folder access depends on Android's SAF implementation and the phone manufacturer's storage provider. The app cannot mount drives or add filesystem support that Android does not expose.
* The phone gallery uses the primary built-in shared-storage volume. Android media permissions, including partial photo/video access, determine which files appear.
* Video playback requires an installed app that supports the file's format. Android hands that app read access to the video the user opens.
* Available USB capacity is not shown when the SAF provider does not expose reliable free-space information. Write failures are reported in the transfer summary.
* A storage provider may reject directory creation, file writing, rename, or delete operations. The app reports failures and attempts to clean up incomplete copies where the provider allows it.
* Android applies runtime limits to data-sync foreground services on newer versions. A transfer may be cancelled when a system limit is reached and can then be retried.
* USB OTG behavior and filesystem compatibility vary by device and Android version. Real USB flash-drive transfer behavior should be checked on physical hardware.

* * *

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

* * *

<div align="center"><sub>Created with ❤️ by Daniel Sichler</sub></div>
