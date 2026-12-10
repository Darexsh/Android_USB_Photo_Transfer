# Privacy Policy – USB Photo Transfer

Last updated: December 10, 2026

## 1. Controller

Daniel Sichler (Darexsh)

Email: sichler.daniel@gmail.com

## 2. Scope
This policy applies to the USB Photo Transfer Android app (`com.darexsh.usb_otg_gallery`) distributed through this repository and its APK releases.

## 3. Information the app accesses
The app accesses image files that Android makes available after you grant photo access. It reads image information needed to show the gallery, including file names, file sizes, dates, dimensions, image types, and album names.

On Android versions that support partial photo access, you can limit the app to the photos you select in Android's permission dialog. The app can only browse the images Android makes available to it.

For USB browsing and transfers, you choose a folder using Android's system folder picker. The app can read the selected folder and its visible subfolders to display image files, and can write files to the destination folder when Android grants write access. It does not scan USB storage outside the folders you choose.

## 4. How photos are used
The app uses photo access only to display images and let you select files for copying. It copies only the files you explicitly select, to the destination folder you choose.

Files are copied in their original format and contents. The app does not edit, resize, compress, convert, or delete your original photos. A copy remains on the destination drive after transfer; you can manage or delete that copy yourself using Android or another file manager.

## 5. Local storage and preferences
Photo browsing and transfers are processed locally on your device. The app does not upload photos, image metadata, or app settings to the developer.

The app stores your preferences on the device, such as the theme, sorting order, gallery column count, duplicate-file behavior, and whether to remember the last destination. If remembering the destination is enabled, the app stores the folder reference provided by Android and uses Android's persistable storage permission to reopen that folder when available. You can turn this option off in Settings or choose another folder.

## 6. Permissions
Depending on your Android version and the features you use, the app may request:
- photo or media access so you can browse images on your phone; Android may offer access to selected photos only
- access to a folder you select through Android's Storage Access Framework so the app can browse or write files there
- notification permission on supported Android versions so transfer progress can be shown in a notification

Permissions are used only for the features described in this policy. You can review or revoke app permissions in Android settings. Revoking access may prevent the app from displaying photos or using a previously selected USB folder.

## 7. Network, analytics, and external services
Photo browsing and transfers work offline and do not use a backend. If you open Privacy Policy or License from the About screen, the app requests that document from `raw.githubusercontent.com` in this public GitHub repository. GitHub may receive ordinary connection information, such as your IP address and request headers, under its [Privacy Statement](https://docs.github.com/en/site-policy/privacy-policies/github-privacy-statement). These requests do not include your photos, image metadata, app preferences, or USB folder reference. The app saves the last successfully fetched copy on your device and can display it if a later request cannot reach GitHub.

The app does not include third-party analytics, advertising, tracking, or crash-reporting SDKs.

If you choose an email, developer, or support link in the About screen, Android opens the external app or website you selected. Those services may receive ordinary information such as your network address when you use them and process it under their own privacy policies. The app does not attach your photos, photo metadata, or app preferences to these links.

## 8. Sharing and disclosure
The app does not send your photos or preferences to the developer or other parties. A selected photo is written only to the destination you choose for a transfer. Android and the USB storage provider handle access to that destination.

## 9. Data retention and your choices
Your photos remain in their original locations unless you manage them separately. Copies you transfer remain on the destination drive until you remove them. Preferences and the remembered folder reference can be removed by clearing the app's data or uninstalling the app; access permissions can also be revoked in Android settings.

## 10. Children's privacy
The app does not knowingly collect personal information from children or anyone else. It has no account system or data collection service.

## 11. Changes to this policy
This policy may be updated when the app's functionality or applicable requirements change. The latest version is published as `PRIVACY_POLICY.md` in this repository and its update date is shown above.
