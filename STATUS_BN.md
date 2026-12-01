# বর্তমান অবস্থা

## এই পরিবর্তনে যুক্ত হয়েছে
- Firebase Email/Password দিয়ে অ্যাকাউন্ট তৈরি ও লগইন UI।
- নতুন অ্যাকাউন্টের জন্য Firestore user profile লেখা।
- username দিয়ে ব্যবহারকারী খোঁজা।
- Firestore-এ outgoing audio-call request তৈরি।
- incoming ringing call listener, গ্রহণ/বাতিল এবং call end status।
- কলের status পরিবর্তন realtime listener দিয়ে দেখা।
- Firestore rules-এ call participant ছাড়া অন্যদের access বন্ধ এবং caller/receiver state transition সীমাবদ্ধ করা হয়েছে।

## এখনো চালু নয়
- WebRTC peer connection, SDP offer/answer ও ICE exchange; তাই বাস্তব মাইক্রোফোন অডিও এখনো যায় না।
- TURN server ও secure TURN credential service।
- FCM background incoming-call notification।
- Rewarded ads এবং server-verified coin wallet।
- সাধারণ মোবাইল/SIM নম্বরে PSTN কল।

## চালু করতে যা লাগবে
- Firebase Console থেকে আসল `google-services.json` (package: `com.rafik.freetalk`)।
- Firebase Authentication-এ Email/Password enable।
- Firestore database এবং এই repository-র `firestore.rules` deploy।
- দুইটি Android ডিভাইসে আলাদা account দিয়ে end-to-end test।
- WebRTC/TURN ও FCM backend স্থাপন এবং বাস্তব ডিভাইসে পরীক্ষা।

CI-তে placeholder Firebase config দিয়ে APK build সফল হলেও সেটি Firebase backend-এ লগইন/ডেটাবেস সংযোগ করে না। এই সংস্করণকে এখনো সম্পূর্ণ voice-calling app বলা যাবে না।