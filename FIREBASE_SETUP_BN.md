# Firebase সেটআপ (বাংলা)

১. https://console.firebase.google.com/ খুলে নতুন Firebase project তৈরি করুন।
২. Android app যোগ করুন। Package name অবশ্যই `com.rafikfreetalk` দিন।
৩. Authentication > Sign-in method থেকে Email/Password চালু করুন।
৪. Firestore Database তৈরি করুন।
৫. Firebase থেকে আসল `google-services.json` ডাউনলোড করে `android/app/` ফোল্ডারে রাখুন।
৬. `firebase/firestore.rules` ডিপ্লয় করুন। প্রথমে Firebase CLI ইনস্টল করে লগইন করতে হবে।
৭. একই অ্যাপ দুইটি Android ফোনে ইনস্টল করে আলাদা অ্যাকাউন্ট তৈরি করুন।

সতর্কতা:
- `google-services.json.template` আসল কনফিগারেশন নয়।
- এই starter-এর Firestore rules production security audit-এর বিকল্প নয়।
- Incoming call push-এর জন্য trusted Cloud Functions/FCM sender backend প্রয়োজন।
- নির্ভরযোগ্য কলের জন্য TURN সার্ভার কনফিগার করতে হবে।


## এই ZIP-এ সম্পন্ন
- Firebase থেকে পাওয়া `google-services.json` `android/app/` ফোল্ডারে যোগ করা হয়েছে।
- Firebase কনফিগারেশনের package name `com.rafik.freetalk`-এর সঙ্গে Android `applicationId` মিলিয়ে দেওয়া হয়েছে।
- Kotlin namespace `com.rafikfreetalk` রাখা হয়েছে; এটি applicationId থেকে আলাদা হতে পারে।
- Project-level ও app-level Google Services Gradle plugin এবং Firebase Auth/Firestore dependencies আগে থেকেই ছিল।
