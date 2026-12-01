package com.rafikfreetalk

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object AuthRepository {
    private val auth get() = FirebaseAuth.getInstance()
    private val db get() = FirebaseFirestore.getInstance()

    fun login(email: String, password: String, done: (String?) -> Unit) {
        val normalizedEmail = email.trim().lowercase()
        if (normalizedEmail.isBlank() || password.isBlank()) {
            done("ইমেইল ও পাসওয়ার্ড লিখুন")
            return
        }
        auth.signInWithEmailAndPassword(normalizedEmail, password)
            .addOnSuccessListener { done(null) }
            .addOnFailureListener { done("ইমেইল অথবা পাসওয়ার্ড সঠিক নয়") }
    }

    fun register(email: String, password: String, done: (String?) -> Unit) {
        val normalizedEmail = email.trim().lowercase()
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(normalizedEmail).matches()) {
            done("সঠিক ইমেইল লিখুন")
            return
        }
        if (password.length < 8) {
            done("পাসওয়ার্ড কমপক্ষে ৮ অক্ষরের হতে হবে")
            return
        }
        auth.createUserWithEmailAndPassword(normalizedEmail, password)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid
                if (uid.isNullOrBlank()) {
                    done("অ্যাকাউন্ট তৈরি হয়নি")
                    return@addOnSuccessListener
                }
                val username = normalizedEmail.substringBefore("@").lowercase()
                db.collection("users").document(uid).set(
                    mapOf(
                        "uid" to uid,
                        "email" to normalizedEmail,
                        "displayName" to normalizedEmail.substringBefore("@"),
                        "username" to username,
                        "createdAt" to System.currentTimeMillis(),
                        "online" to true
                    )
                ).addOnSuccessListener { done(null) }
                    .addOnFailureListener { done("প্রোফাইল তৈরি হয়নি। আবার চেষ্টা করুন।") }
            }
            .addOnFailureListener { done("অ্যাকাউন্ট তৈরি করা যায়নি। ইমেইলটি আগে ব্যবহৃত হয়ে থাকলে লগইন করুন।") }
    }

    fun sendPasswordReset(email: String, done: (String?) -> Unit) {
        val normalizedEmail = email.trim().lowercase()
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(normalizedEmail).matches()) {
            done("পাসওয়ার্ড রিসেট করতে সঠিক ইমেইল লিখুন")
            return
        }
        auth.sendPasswordResetEmail(normalizedEmail)
            .addOnSuccessListener { done(null) }
            .addOnFailureListener { done("রিসেট ইমেইল পাঠানো যায়নি। পরে আবার চেষ্টা করুন।") }
    }

    fun signOut() {
        auth.signOut()
    }
}
