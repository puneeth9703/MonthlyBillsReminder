# BillSwipe — Permanent APK Signing

This source ZIP retains the BillMate app, rounded logo, reminders, backup/restore and `BillSwipe.apk` output. **You must configure your own permanent signing key once.** The ZIP intentionally contains no private key.

## One-time setup (Windows / GitHub)

1. Install Java JDK 17 or later on your computer (or use an existing JDK). Open PowerShell in a private folder **outside your GitHub repository** and run:

   ```powershell
   keytool -genkeypair -v -keystore billmate-release.jks -storetype PKCS12 -alias billmate -keyalg RSA -keysize 3072 -validity 10000
   ```

   Choose and save the keystore password. For simplest setup use the same password for the key (PKCS12 generally uses the store password). Keep `billmate-release.jks` and passwords securely backed up **outside GitHub**. If lost, you cannot sign compatible updates with this identity.

2. In PowerShell, from the folder containing your `.jks`, create a single-line Base64 string:

   ```powershell
   [Convert]::ToBase64String([IO.File]::ReadAllBytes((Resolve-Path .\billmate-release.jks))) | Set-Clipboard
   ```

   The encoded key is now on your clipboard. Treat it as sensitive; do not paste it in chats or commit it.

3. Open your GitHub repository → **Settings → Secrets and variables → Actions → New repository secret**. Add these **four** secrets:

   | Secret | Value |
   | --- | --- |
   | `BILLMATE_KEYSTORE_BASE64` | Paste Base64 string from clipboard |
   | `BILLMATE_KEYSTORE_PASSWORD` | Password chosen for the keystore |
   | `BILLMATE_KEY_ALIAS` | `billmate` |
   | `BILLMATE_KEY_PASSWORD` | Password for the key (usually same as keystore) |

4. Upload **the contents** of the `BillMateAndroid` folder to your repository, including hidden `.github` directory. Commit to `main`. The workflow builds a **release APK signed with your own key**, names it `BillSwipe.apk`, and uploads a `BillSwipe-APK` artifact (ZIP containing the APK). You can also run it via Actions → Build BillMate Signed APK → Run workflow.

## Future updates

Use the **same GitHub Secrets / same `.jks` file** for every build. The workflow uses GitHub's increasing run number as Android `versionCode` and generates `BillSwipe.apk`. If you move to a new GitHub repository or reset the workflow's run numbering, ensure the next `versionCode` is higher than the one already installed (edit the workflow's `-PbillmateVersionCode` accordingly).

## Important: existing installations

A previously installed APK signed with a **different key** (such as a GitHub Actions debug key) cannot be upgraded in place, even though the package ID remains `com.example.monthlybills`. **First export bills to a file stored outside the app**, then uninstall the old version, install the new signed release, and restore the backup. After this one-time migration, future updates signed with the same key can install over the app without uninstalling. Never uninstall before checking the backup.

## Security

Never add your `.jks` or passwords to the ZIP or GitHub repository. Keep an offline copy of the key and passwords in a secure place. GitHub Secrets are used only during the workflow; the workflow does not upload the key. Do not share your signed key with others.

---

# BillSwipe — Bill Reminder & Tracker

Android Java/WebView app with swipe-to-pay, recurring monthly bills, and local daily notifications at your selected daily time (9 AM by default).

## GitHub Actions build
Upload the **contents** of this folder to the root of your GitHub repository (including `.github/workflows/build-apk.yml`). Commit to `main` to trigger the build, or use Actions > Build BillSwipe APK > Run workflow. After configuring signing secrets below, download the `BillSwipe-APK` artifact, extract `BillSwipe.apk`, and install it on your phone.

## Enable reminders
Open BillSwipe, add bills, tap **Alerts**, and grant notification permission. Android battery optimizations may delay reminders.

## Branding
`app/src/main/assets/billmate-branding.png` is the full brand artwork.
`app/src/main/assets/billmate-icon.png` is the cropped icon displayed in the app.
`app/src/main/res/mipmap-*/ic_launcher.png` provides Android launcher icons.

## Notes
This is source code, not a compiled APK. No Android build was executed here. The project keeps its original application ID to allow upgrades over previous builds; existing data should be backed up before reinstalling. 

## Daily reminder time
Open BillSwipe and choose the time under **Daily reminder time**, then tap **Save time**. Tap **Alerts** to grant notification permission. The selected local clock time repeats daily; Android may delay delivery because alarms are inexact.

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
The GitHub Actions build renames the compiled debug APK to `BillSwipe.apk` and uploads it inside the `BillSwipe-APK` artifact ZIP. This changes only the filename, not the app ID, signing, or installed app name.


### Pixel 4a / Pixel 10a responsive layout update

The WebView now respects CSS viewport sizing consistently. Bill rows use a grid that rearranges on narrow viewports; tabs, dialogs, sidebar, headers and settings respect available width and safe-area insets. If the display still looks wrong, confirm that the installed APK is the newly built version and send a screenshot with Android Display size and Font size settings.


## Android 15 / Pixel 10a display fix

This version handles Android 15+ edge-to-edge system bars in `MainActivity.java` using a native `FrameLayout` and `WindowInsets`. The WebView is laid out *inside* the status bar, camera cutout, and navigation bar safe area. CSS is then sized to the actual available viewport. No changes to package ID, signing key configuration, or bill storage are required.

**Test:** On a Pixel 10a, verify the status bar no longer overlaps the BillMate header, open the sidebar and bill dialog, rotate the device, and try increased Display size / Font size. The build has not been verified on a physical phone.


## BillSwipe branding update

App display name: **BillSwipe**. Tagline: **Swipe Bills. Stay on Track.**
The package/application ID, Android local storage keys, backup JSON format, signing environment variable names (`BILLMATE_*`) and keystore remain unchanged to preserve upgrades, existing user data, and GitHub Secrets. The APK artifact is now `BillSwipe.apk`. The original icon artwork is retained.
