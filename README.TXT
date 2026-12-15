====================================================================
PINKORA – LADIES DAILY ASSISTANT (RELEASE & SUBMISSION README)
====================================================================

1. PROJECT & PACKAGE DETAILS
--------------------------------------------------------------------
App Name (Launcher): Pinkora
Play Store Title   : Pinkora: Daily Organizer
Package Name       : com.aistudio.pinkora.vqlmrx
Namespace (Code)   : com.example
Version Code       : 1
Version Name       : 1.0.0
Min SDK            : 26 (Android 8.0 Oreo)
Target/Compile SDK : 36
UI Stack           : Kotlin + Jetpack Compose + Material 3
Database           : Room (local SQLite) + DataStore Preferences
Languages          : English (LTR) + Urdu (RTL)

2. RELEASE SIGNING KEYSTORE & CREDENTIALS
--------------------------------------------------------------------
Keystore File      : my-upload-key.jks (project root)
Key Alias          : upload
Keystore Password  : PinkoraUpload#2026
Key Password       : PinkoraUpload#2026
Algorithm          : RSA 2048-bit (SHA384withRSA), Validity: 10,000 days
Certificate Owner  : CN=Pinkora Release, OU=Mobile, O=Pinkora, L=Lahore, ST=Punjab, C=PK
SHA-1 Fingerprint  : 41:D5:DC:FB:A6:B6:EC:CA:D7:89:E4:61:E3:3E:2F:82:A4:C1:6A:6A
SHA-256 Fingerprint: D1:F8:4C:57:12:DA:9D:1F:1F:13:DE:FF:22:5D:6B:D0:64:AE:9D:A1:DE:34:CC:ED:73:38:A2:E4:C7:D8:0A:B0

IMPORTANT:
- Store `my-upload-key.jks` and these passwords in a secure backup vault.
  Google Play requires the same upload key for all future app updates.
- Do NOT commit `my-upload-key.jks` to public repositories.

3. SEPARATE .KTS FILES & HOW TO BUILD FUTURE RELEASES
--------------------------------------------------------------------
Gradle Kotlin DSL files are preserved separately in the project and backed up in:
  - build.gradle.kts
  - app/build.gradle.kts
  - settings.gradle.kts
  - gradle/libs.versions.toml
  - Copies for reference: play-store-assets/gradle-scripts/

To build a future signed Release APK and Play Store AAB:
1) Increment `versionCode` and `versionName` in `app/build.gradle.kts`.
2) Run:
   STORE_PASSWORD='PinkoraUpload#2026' KEY_PASSWORD='PinkoraUpload#2026' ./gradlew :app:assembleRelease :app:bundleRelease

Generated outputs (and ready-to-download copies):
  - Signed APK : app/build/outputs/apk/release/app-release.apk
                 play-store-assets/release/pinkora-v1.0.0-release.apk
  - Signed AAB : app/build/outputs/bundle/release/app-release.aab
                 play-store-assets/release/pinkora-v1.0.0-release.aab

4. ZERO-PERMISSION AUDIT RESULTS
--------------------------------------------------------------------
Verified via merged release manifest (`app/build/intermediates/merged_manifests/release/processReleaseManifest/AndroidManifest.xml`)
and `aapt2 dump permissions app/build/outputs/apk/release/app-release.apk`:

- Requested Android system/user permissions: NONE (0)
- No INTERNET, ACCESS_NETWORK_STATE, CAMERA, RECORD_AUDIO, LOCATION,
  CONTACTS, SMS, PHONE, CALENDAR, or STORAGE permissions exist.
- Only AndroidX's internal signature isolation permission
  (`com.aistudio.pinkora.vqlmrx.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`) is present.
- `android:allowBackup="false"` and `backup_rules.xml` / `data_extraction_rules.xml`
  exclude all databases and preferences from cloud backup.

5. SECURITY & PRIVACY IMPLEMENTATION
--------------------------------------------------------------------
- Private Diary encryption: AES-256-GCM (`AndroidKeyStore`, alias `pinkora_diary_aes_key_v1`)
- PIN storage: Salted PBKDF2WithHmacSHA256 (120,000 iterations, 16-byte SecureRandom salt, constant-time verification)
- Diary screen protection: `WindowManager.LayoutParams.FLAG_SECURE` prevents screenshots and recents preview while viewing Private Diary
- Auto-lock: Lifecycle observer locks Private Diary automatically after configured background timeout (Immediate / 1m / 5m / 15m)
- Data deletion: `Settings -> Erase All Local Data` wipes Room tables & DataStore preferences; uninstalling removes all app storage.

6. PLAY CONSOLE DECLARATION SELECTIONS (GUIDE)
--------------------------------------------------------------------
Use these exact selections when submitting in Google Play Console:
- App Category          : Lifestyle (or Productivity)
- Free or Paid          : Free
- Ads                   : No, my app does not contain ads
- App Access            : All functionality is available without special access
                          (Note: Diary PIN is user-created locally on device)
- Data Safety           :
    * Does your app collect or share any of the required user data types? -> NO
    * Note: All data stays strictly on the user's device; zero permissions, no servers.
- Health Apps Declaration:
    * Select informational/personal tracking / lifestyle self-organization (no medical advice/diagnosis).
- Privacy Policy URL    : Host `play-store-assets/privacy_policy.html` on HTTPS and paste URL in Play Console.
- Store Graphics Ready  :
    * App Icon (512x512 PNG)      : play-store-assets/icon-512x512.png
    * Feature Graphic (1024x500 PNG): play-store-assets/feature-graphic-1024x500.png
    * Listing Copy & Release Notes : play-store-assets/PLAY_STORE_LISTING.txt & RELEASE_NOTES.txt

7. TESTING & SCREENSHOT CAPTURE NOTES
--------------------------------------------------------------------
Executed in this environment:
- `:app:compileReleaseKotlin` / `:app:assembleRelease` / `:app:bundleRelease` : PASSED
- `:app:lintDebug` & `:app:lintVitalRelease` : PASSED (0 errors)
- `:app:testDebugUnitTest` (`ExampleUnitTest` - 5 JVM tests: AES-GCM roundtrip, PBKDF2 PIN verification, English/Urdu strings, habit streak math, zero-permission manifest) : PASSED (5/5)
- `ExampleRobolectricTest`: SKIPPED (the build container is offline and cannot download Robolectric's `android-all-36` jar from Maven Central).

Screenshots limitation & instructions:
- Because this build container has no Android Emulator or ADB runtime, no fake screenshots were created.
- Capture real screenshots on your Android device or Android Studio Emulator (1080x2400) before uploading to Play Console:
    adb exec-out screencap -p > screenshot_01_home.png
  Capture: Home Dashboard (EN & UR RTL), Budget, Shopping, Skincare, Habits, Recipes, Private Diary, Fashion, Wellness, Settings.

Note: Google Play approval and package-name availability depend on Google Play Console review at submission time and cannot be pre-verified offline.
