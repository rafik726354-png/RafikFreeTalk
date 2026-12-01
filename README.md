# Rafik FreeTalk

Kotlin + Jetpack Compose Android app for account-based internet calling.

## Current implementation
- Firebase Email/Password registration and login UI.
- Firestore user profiles and username search.
- Firestore audio-call request, incoming ringing listener, accept/reject/end status.

## Not yet implemented
- Live WebRTC microphone audio, SDP/ICE exchange and TURN relay.
- Background incoming-call notifications (FCM).
- Rewarded ads and a server-verified coin wallet.
- Calls to ordinary mobile/SIM numbers (requires a lawful paid PSTN/VoIP provider).

## Firebase setup
See [FIREBASE_SETUP_BN.md](FIREBASE_SETUP_BN.md). The Android application ID is `com.rafik.freetalk`.

**Important:** CI can build with the placeholder Firebase config, but login and Firestore will not work until a real `app/google-services.json` is supplied. This is not yet a production-ready voice-calling service.
