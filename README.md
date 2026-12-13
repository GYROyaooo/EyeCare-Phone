# EyeCare Final Submission Source

This repaired source tree contains the final code pass attempted on 2026-07-26.

Build requirements:

- JDK installed and `JAVA_HOME` configured.
- Android SDK and build-tools available.
- A legitimate local release keystore configured outside the source tree through `keystore.properties` or equivalent local Gradle/user properties.

Required verification commands:

```powershell
.\gradlew.bat clean
.\gradlew.bat testDebugUnitTest
.\gradlew.bat lintDebug
.\gradlew.bat assembleDebug
.\gradlew.bat assembleRelease
.\gradlew.bat connectedDebugAndroidTest
```

Release APK verification must be performed with `apksigner verify --verbose --print-certs` on a freshly signed release artifact.
