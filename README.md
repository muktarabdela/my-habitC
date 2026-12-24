# My Habits
Offline Kotlin/Compose habit tracker with Room and native RemoteViews widget. Rules calculates streaks and percentages from date-only records.

Open in Android Studio with SDK 35. The wrapper JAR could not be bundled: install Gradle 8.9 and run `gradle wrapper --gradle-version 8.9`, then `./gradlew testDebugUnitTest assembleDebug`. GitHub Actions installs Gradle automatically.

Push to GitHub; open Actions → Android → completed run → Artifacts → My-Habits-Debug. Unzip and install the APK. Long press home screen → Widgets → My Habits.

Release: run `keytool -genkeypair -v -keystore release.jks -alias myhabits -keyalg RSA -keysize 2048 -validity 10000`. Encode with `base64 -w0 release.jks`. Add repository secrets KEYSTORE_BASE64, KEYSTORE_PASSWORD, KEY_ALIAS, KEY_PASSWORD. Never commit the keystore.
