# BillMate — Bill Reminder & Tracker

Android Java/WebView app with swipe-to-pay, recurring monthly bills, and local daily notifications at your selected daily time (9 AM by default).

## GitHub Actions build
Upload the **contents** of this folder to the root of your GitHub repository (including `.github/workflows/build-apk.yml`). Commit to `main` to trigger the build, or use Actions > Build BillMate APK > Run workflow. Download the `BillMate-Android-APK` artifact, extract `app-debug.apk`, and install it on your phone.

## Enable reminders
Open BillMate, add bills, tap **Alerts**, and grant notification permission. Android battery optimizations may delay reminders.

## Branding
`app/src/main/assets/billmate-branding.png` is the full brand artwork.
`app/src/main/assets/billmate-icon.png` is the cropped icon displayed in the app.
`app/src/main/res/mipmap-*/ic_launcher.png` provides Android launcher icons.

## Notes
This is source code, not a compiled APK. No Android build was executed here. The project keeps its original application ID to allow upgrades over previous builds; existing data should be backed up before reinstalling. 

## Daily reminder time
Open BillMate and choose the time under **Daily reminder time**, then tap **Save time**. Tap **Alerts** to grant notification permission. The selected local clock time repeats daily; Android may delay delivery because alarms are inexact.

## Uninstall / reinstall data protection
- Android Auto Backup is enabled for native SharedPreferences (`data.xml`), containing bills, payment status, reminder time and alert-enabled flag.
- On eligible devices, Android/Google may restore the backup during reinstall using the same Google account and matching application ID/signing identity. **Restore is not guaranteed.** Backup must be enabled on the phone and can take time.
- WebView starts by reading restored native data BEFORE syncing back to Android, avoiding accidental overwrite with an empty bill list.
- For reliable user-controlled protection, use **Export backup** and save the JSON outside the app (for example Google Drive); after reinstall use **Restore backup**.
- Android notification permission may need to be granted again after reinstall. Device backups do not guarantee alarm scheduling or delivery.
- Do not uninstall the old app until you have exported your bills. Installing an APK signed with a different key may require uninstall and lose local data.

## Full-size launcher icon update
Android 8+ now uses an adaptive launcher icon (`mipmap-anydpi-v26/ic_launcher.xml`) with a purple background and properly inset foreground. Legacy PNG icons are also regenerated with purple edge-to-edge artwork, avoiding the old white padding. The app header icon is updated too.
Build a **new** APK from the latest commit and install it. If the launcher caches the old icon, remove its old home-screen shortcut and add it again. Keep an external backup of bills before uninstalling.

## Latest branding
The launcher and in-app logo now use the minimal rounded purple receipt/rupee/bell/clock artwork. Android adaptive icons use a purple background with a safe inset for system masks. Build the latest commit's APK to see changes.

## APK filename
The GitHub Actions build renames the compiled debug APK to `BillMate.apk` and uploads it inside the `BillMate-APK` artifact ZIP. This changes only the filename, not the app ID, signing, or installed app name.
