package com.rafikfreetalk

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

object CallRepository {
    private val db get() = FirebaseFirestore.getInstance()

    fun startCall(receiverUid: String) {
        val caller = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val ref = db.collection("calls").document()
        ref.set(mapOf(
            "callId" to ref.id, "callerUid" to caller, "receiverUid" to receiverUid,
            "status" to "ringing", "createdAt" to FieldValue.serverTimestamp(),
            "type" to "audio"
        ))
    }

    fun endCall(callId: String) {
        db.collection("calls").document(callId).update(
            mapOf("status" to "ended", "endedAt" to FieldValue.serverTimestamp())
        )
    }
}
