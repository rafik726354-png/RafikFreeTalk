# বর্তমান অবস্থা

এই সোর্স প্রজেক্টে নেভিগেশন, বাংলা UI, Firebase email/password auth, user search query,
এবং call signaling document তৈরির প্রাথমিক কোড আছে।

এখনো সম্পূর্ণ হয়নি/যাচাই হয়নি:
- পূর্ণ SDP offer/answer ও ICE candidate exchange
- দুই ডিভাইসে end-to-end WebRTC অডিও
- FCM background incoming-call delivery
- TURN server deployment ও credential issuing
- APK build (এই প্যাকেজ তৈরির পরিবেশে Android SDK দিয়ে build চালানো হয়নি)

কল বাটন চাপলে বর্তমানে Firestore-এ ringing call document তৈরি করার চেষ্টা হয়।
এটি একা অডিও কল স্থাপন করে না।
