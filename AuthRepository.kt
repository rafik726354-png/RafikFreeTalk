package com.rafikfreetalk

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object AuthRepository {
    private val auth get() = FirebaseAuth.getInstance()
    private val db get() = FirebaseFirestore.getInstance()

    fun login(email: String, password: String, done: (String?) -> Unit) {
        auth.signInWithEmailAndPassword(email.trim(), password)
            .addOnSuccessListener { done(null) }
            .addOnFailureListener { done(it.localizedMessage ?: "লগইন হয়নি") }
    }

    fun register(email: String, password: String, done: (String?) -> Unit) {
        if (password.length < 6) { done("পাসওয়ার্ড কমপক্ষে ৬ অক্ষরের হতে হবে"); return }
        auth.createUserWithEmailAndPassword(email.trim(), password)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid ?: run { done("অ্যাকাউন্ট তৈরি হয়নি"); return@addOnSuccessListener }
                db.collection("users").document(uid).set(
                    mapOf("uid" to uid, "email" to email.trim(), "displayName" to email.substringBefore("@"),
                        "username" to email.substringBefore("@").lowercase(), "createdAt" to System.currentTimeMillis(),
                        "online" to true)
                ).addOnSuccessListener { done(null) }.addOnFailureListener {
                    done("প্রোফাইল তৈরি হয়নি: ${it.localizedMessage}")
                }
            }.addOnFailureListener { done(it.localizedMessage ?: "রেজিস্ট্রেশন হয়নি") }
    }
}
