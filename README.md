# EyeCare

A digital eye-health companion for Android. EyeCare helps users assess their digital eye-habit risk, follow a personalized eye-care plan, and stay on top of screen time — with rest timers, usage reports, and a points/rewards system.

## Features

- **Eye-habit assessment** and a personalized eye-care plan
- **Rest timers** with break reminders and notifications
- **Screen-time tracking** and usage reports (daily / weekly / monthly / yearly, with charts and a calendar heatmap)
- **Points & rewards**: earn points and redeem virtual rewards, with premium membership / subscription
- **Accounts**: register, log in, and manage multiple user accounts
- **Localization**: multi-language support

## Screenshots

<!--
Drop screenshots into `screenshots/` and uncomment (or add) the lines below:

![Today](screenshots/today.png)
![Report](screenshots/report.png)
![Assessment](screenshots/assessment.png)
![Rewards](screenshots/rewards.png)
-->

## Tech

- Kotlin + Jetpack Compose
- Room (local database, with migrations)
- Gradle (Kotlin DSL)

## Getting started

1. Open the project in Android Studio (or IntelliJ IDEA with the Android plugin).
2. Configure `JAVA_HOME` and the Android SDK.
3. Sync Gradle, then run the `app` configuration on an emulator or device.

Or build from the command line:

```powershell
.\gradlew.bat assembleDebug
```

## Build requirements

- JDK installed and `JAVA_HOME` configured.
- Android SDK and build-tools available.
- A legitimate local release keystore configured outside the source tree through `keystore.properties` or equivalent local Gradle/user properties.

## Verification

```powershell
.\gradlew.bat clean
.\gradlew.bat testDebugUnitTest
.\gradlew.bat lintDebug
.\gradlew.bat assembleDebug
.\gradlew.bat assembleRelease
.\gradlew.bat connectedDebugAndroidTest
```

Release APK verification must be performed with `apksigner verify --verbose --print-certs` on a freshly signed release artifact.
