# Tap Challenge Android starter

A simple offline tap game with no login, OTP, phone number, or backend.

## Ads included
- Banner ad on the main game screen.
- Interstitial ad after every second completed round (a natural break).
- Google test ad unit IDs are intentionally used during development.

## Before publishing
1. Build and test with the Google test IDs first.
2. In AdMob, make sure the app is registered and ready to serve ads.
3. Replace `bannerId` and `interstitialId` in `MainActivity.kt` with your live ad unit IDs only after testing.
4. Keep the App ID in `AndroidManifest.xml` as your registered AdMob App ID.
5. Complete the applicable privacy/consent disclosures and Play Console requirements.

AdMob App ID currently configured: `ca-app-pub-8965105498398600~1801160964`

Your live units (not activated in this starter until you replace test IDs):
- Banner: `ca-app-pub-8965105498398600/3748667451`
- Interstitial: `ca-app-pub-8965105498398600/8519767507`
- Rewarded interstitial: `ca-app-pub-8965105498398600/1619317233`

## Build
Open this folder in Android Studio and let Gradle sync, then Build > Build APK(s).
