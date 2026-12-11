# Privacy Policy – USB Photo Transfer

Last updated: December 11, 2026

## 1. Controller

Daniel Sichler (Darexsh)

Email: sichler.daniel@gmail.com

## 2. Scope

This policy applies to the USB Photo Transfer Android app (`com.darexsh.usb_otg_gallery`) distributed through this repository and its APK releases.

## 3. Information the app accesses

**Phone media.** After you grant Android media access, the app reads photos and videos from the phone's primary built-in shared-storage volume through MediaStore. Removable SD cards are not included in the phone gallery. You can browse media on a removable card or USB drive by selecting its folder in the USB gallery through Android's Storage Access Framework (SAF). The app reads information used to list, sort, search, preview, and transfer accessible items, such as file names, sizes, dates, media types, dimensions when available, and album names. On Android versions with partial media access, the app can access only the items Android exposes to it. Thumbnails and previews are processed locally and may use temporary app cache.

**USB media and selected folders.** You choose folders through Android's Storage Access Framework (SAF). The app can read supported photos and videos and folder names within the USB folder you select and its visible subfolders. It does not scan USB storage outside that selected folder tree. For a transfer, you also choose or configure the destination folder. The app creates `Photos` and `Videos` subfolders in each transfer destination and writes selected media to the matching folder. If you select USB media for deletion, the app deletes only those selected files within the folder access Android granted.

**Video playback.** If you ask to play a video, Android opens it in an installed video app and grants that app read access to the selected video. The other app's handling of the video is governed by its own privacy practices.

## 4. How media is used

The app uses media access to show the galleries and to copy or delete only items you explicitly select. Copies can go from the phone to USB or from USB to the phone, into the destination you choose. Copying does not edit, resize, compress, or convert the source; it copies the original file contents and format. The app permanently deletes selected source media only after you confirm the in-app prompt. Android may display an additional confirmation before deleting phone media. If a destination already contains a file with the same name, the default copy action is to skip it; renaming or replacing a destination copy requires an explicit choice. Replacing a destination file does not change the source file.

Browsing and file transfers are processed locally on the phone and storage devices. They do not require the app's network connection.

## 5. App data, folder access, and Android backup

The app stores settings on the device, including theme, language, sorting, gallery column count, duplicate-file behavior, and whether to remember the USB destination. When that option is enabled, the app stores the selected USB folder reference so it can reopen that folder when Android still grants access. A phone destination selected for a USB-to-phone copy is not saved as the app's remembered destination.

Android may retain the SAF access permissions you grant for selected folders so the app can complete transfers and reopen the remembered USB folder. You can manage app permissions in Android; uninstalling the app removes its app data and grants.

The app allows Android system backup. Depending on your device's backup settings and configured backup service, Android may back up private app data such as settings, the remembered USB folder reference, and cached copies of the privacy policy and license. This system-managed backup concerns app-private data; source media remains in the MediaStore or SAF locations you selected. Android's backup behavior is separate from the app's transfers; see [Android Auto Backup](https://developer.android.com/identity/data/autobackup).

## 6. Permissions

Depending on your Android version and the features you use, the app uses:

- photo and video media access so you can browse items on the phone; Android may limit access to the items you select
- read and write access to folders you choose through Android's Storage Access Framework so the app can browse or copy media there
- Android's per-operation consent to delete selected phone media; USB deletion is limited to the folder access you granted through SAF
- notification permission on supported Android versions so transfer progress can appear in the notification shade
- the Android internet permission to fetch the privacy policy or license when you open either document in About

The app does not request `MANAGE_EXTERNAL_STORAGE` or root access. You can review and revoke media permissions in Android settings. Persisted SAF folder grants remain available until Android revokes them or the app is uninstalled. Removing media or folder access may prevent the app from showing media or completing transfers.

## 7. Network, analytics, and external services

Media browsing and copying do not use the app's network connection or a backend. When you open Privacy Policy or License from About, the app requests that document from `raw.githubusercontent.com` in this public GitHub repository. GitHub may receive ordinary connection information, such as your IP address and request headers, under its [Privacy Statement](https://docs.github.com/en/site-policy/privacy-policies/github-privacy-statement). These requests do not include your photos, videos, media metadata, app preferences, or folder contents. The app saves the last successfully fetched document locally for offline reading.

The app does not include third-party analytics, advertising, tracking, or crash-reporting SDKs.

If you open a developer or support link in About, Android opens the external app or website you selected. Those services may receive ordinary information such as your network address and process it under their own privacy policies. The app does not attach your photos, videos, media metadata, or preferences to those links. Video playback is also handed to an installed video app as described above; that app may have its own network or data practices.

## 8. Sharing and disclosure

The app does not send your photos, videos, or media metadata to the developer or an online service. A selected item is copied only to the destination you choose, either on the phone or on USB. A selected item is deleted only after you confirm the deletion. Android and the relevant storage provider control access to those locations. The app does not share app preferences with the developer. Video playback is handed to an installed player only when you choose to open a video, as described above.

## 9. Data retention and your choices

Source media remains in its original location unless you explicitly select it for deletion and confirm. Copies remain in the destination folder until you remove them. Preferences and cached legal documents remain in app data until they are cleared or the app is uninstalled; Android system backup may retain private app data according to your device settings. Android folder permissions can be revoked where the system provides that option, and uninstalling the app removes its app data and grants.

## 10. Children's privacy

The app does not knowingly collect personal information from children or anyone else. It has no account system or data collection service.

## 11. Changes to this policy

This policy may be updated when the app's functionality or applicable requirements change. The latest version is published as `PRIVACY_POLICY.md` in this repository and its update date is shown above.
