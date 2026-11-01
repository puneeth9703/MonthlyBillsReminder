# BillMate — Bill Reminder & Tracker

Android Java/WebView app with swipe-to-pay, recurring monthly bills, and local daily notifications at approximately 9 AM.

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
