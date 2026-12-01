# Rafik FreeTalk
Android APK build starter using Kotlin and Jetpack Compose.

GitHub Actions workflow: Build Rafik FreeTalk APK. On a successful run, download the RafikFreeTalk-debug-apk artifact.

IMPORTANT: This build is an installable UI prototype, not a finished calling service. Live WebRTC audio, SDP/ICE signaling, TURN server, Firebase production configuration, incoming call delivery, rewarded ads and server-verified coin balances are not implemented in this APK. Ordinary SIM-number calls require a lawful PSTN/VoIP provider and incur provider costs. The placeholder Firebase config is only for CI build and does not connect to a real Firebase project.
APK workflow SDK setup corrected; build is running on the feature branch.

Build pipeline: Android SDK packages now explicitly selected to avoid deprecated tools package.

SDK package list format corrected for CI.

CI Android SDK bootstrap updated.
