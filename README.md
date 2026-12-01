# Rafik FreeTalk

Native Android starter project for Bengali-first, app-to-app internet voice calls.

## Important status
This is a source project, not a prebuilt APK. Firebase credentials, Firebase deployment,
TURN credentials, and two-device end-to-end testing are required before real calls can work.
The app never calls ordinary mobile/landline numbers.

## Requirements
- Android Studio with JDK 17
- Android SDK 35
- Firebase project with Authentication (Email/Password), Firestore, Cloud Messaging
- `android/app/google-services.json` downloaded from your Firebase Android app
- For reliable calls across restrictive networks: a configured TURN server

## Build
1. Open the `android` folder in Android Studio.
2. Add your Firebase Android config at `android/app/google-services.json`.
3. Sync Gradle.
4. Build > Build APK(s), or run:
   `cd android && ./gradlew assembleDebug`

APK output:
`android/app/build/outputs/apk/debug/app-debug.apk`

## Firebase setup
See `docs/FIREBASE_SETUP_BN.md`. Deploy rules and indexes from `firebase/`.
Do not commit service-account keys or private TURN credentials.

## Current implementation scope
- Native Compose UI with Bengali labels and navigation.
- Firebase email/password authentication.
- Firestore user profile search and call request signaling.
- WebRTC audio peer connection scaffold with STUN configuration.
- Incoming/outgoing/active call UI and call state listeners.
- Call history scaffold.
- GitHub Actions Android build workflow.

Real incoming calls while the app is terminated require a deployed trusted notification backend
and Android background-delivery testing. This starter does not claim that behavior is verified.
