# Monthly Bills — Android app
This is an Android Studio source project, **not a prebuilt APK**.
## Build and install
1. Install Android Studio (recent version, with Android SDK 35).
2. Open the `MonthlyBillsAndroid` folder, wait for Gradle sync.
3. Connect Android phone with USB debugging enabled and press Run; alternatively Build > Build APK(s), then transfer and install the generated `app-debug.apk` (allow installation from that source).
4. Open the app, add bills, tap 🔔 Alerts, and allow notifications.
5. Android Settings > Apps > Monthly Bills > Notifications: enable. Battery settings: choose Unrestricted if available for more reliable alarms.
## Behavior
The app sends a local Android notification **approximately 9 AM each day** listing all unpaid bills for the current month. Swiping a bill marks it paid; the reminder omits it. On the first day of a new month the same recurring bills become unpaid again. No cloud server needed.
## Caveats
Android Doze, manufacturer battery optimization and notification permissions can delay/suppress alerts. This uses inexact alarms, so 9 AM is not guaranteed. Uninstalling or clearing app storage deletes saved bills. Existing browser-PWA data is not automatically migrated into this native app.
