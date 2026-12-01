package com.rafikfreetalk

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { FreeTalkApp() } }
    }
}

private data class Person(val uid: String, val name: String, val username: String)
private data class ActiveCall(val id: String, val otherUid: String, val otherName: String, val incoming: Boolean)

@Composable
private fun FreeTalkApp() {
    val auth = remember { FirebaseAuth.getInstance() }
    val db = remember { FirebaseFirestore.getInstance() }
    var signedInUid by remember { mutableStateOf(auth.currentUser?.uid) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var registerMode by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var people by remember { mutableStateOf(emptyList<Person>()) }
    var activeCall by remember { mutableStateOf<ActiveCall?>(null) }
    var incoming by remember { mutableStateOf<ActiveCall?>(null) }
    var message by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }

    DisposableEffect(signedInUid) {
        val uid = signedInUid
        if (uid == null) return@DisposableEffect onDispose { }
        val registration: ListenerRegistration = db.collection("calls")
            .whereEqualTo("receiverUid", uid)
            .whereEqualTo("status", "ringing")
            .addSnapshotListener { snapshot, error ->
                if (error != null) { message = "ইনকামিং কল দেখা যায়নি: ${error.localizedMessage}"; return@addSnapshotListener }
                val doc = snapshot?.documents?.firstOrNull()
                incoming = doc?.let {
                    ActiveCall(it.id, it.getString("callerUid") ?: return@let null,
                        it.getString("callerName") ?: "ব্যবহারকারী", true)
                }
            }
        onDispose { registration.remove() }
    }

    DisposableEffect(activeCall?.id) {
        val callId = activeCall?.id
        if (callId == null) return@DisposableEffect onDispose { }
        val registration = db.collection("calls").document(callId).addSnapshotListener { snapshot, error ->
            if (error != null) { message = "কলের অবস্থা পাওয়া যায়নি: ${error.localizedMessage}"; return@addSnapshotListener }
            when (snapshot?.getString("status")) {
                "accepted" -> message = "কল গ্রহণ করা হয়েছে। অডিও সংযোগের জন্য WebRTC/TURN কনফিগারেশন এখনো বাকি।"
                "rejected" -> { message = "অপর ব্যবহারকারী কলটি গ্রহণ করেননি।"; activeCall = null }
                "ended" -> { message = "কল শেষ হয়েছে।"; activeCall = null }
            }
        }
        onDispose { registration.remove() }
    }

    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("রফিক ফ্রি-টক", style = MaterialTheme.typography.headlineMedium)
        Text("ইন্টারনেটভিত্তিক অ্যাপ-টু-অ্যাপ কল")
        if (signedInUid == null) {
            Text(if (registerMode) "নতুন অ্যাকাউন্ট" else "লগইন", style = MaterialTheme.typography.titleLarge)
            if (registerMode) OutlinedTextField(displayName, { displayName = it }, label = { Text("আপনার নাম") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(email, { email = it }, label = { Text("ইমেইল") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(password, { password = it }, label = { Text("পাসওয়ার্ড (কমপক্ষে ৮ অক্ষর)") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
            Button(enabled = !busy, onClick = {
                busy = true; message = ""
                val cleanEmail = email.trim().lowercase()
                if (registerMode) {
                    if (displayName.trim().length < 2 || password.length < 8) {
                        busy = false; message = "নাম কমপক্ষে ২ অক্ষর এবং পাসওয়ার্ড কমপক্ষে ৮ অক্ষর দিন"
                    } else auth.createUserWithEmailAndPassword(cleanEmail, password)
                        .addOnSuccessListener { result ->
                            val user = result.user
                            if (user == null) { busy = false; message = "অ্যাকাউন্ট তৈরি হয়নি"; return@addOnSuccessListener }
                            val username = cleanEmail.substringBefore("@")
                            val privateProfile = mapOf(
                                "uid" to user.uid, "email" to cleanEmail, "createdAt" to System.currentTimeMillis(),
                                "online" to true
                            )
                            val publicProfile = mapOf(
                                "uid" to user.uid, "username" to username,
                                "displayName" to displayName.trim()
                            )
                            db.batch()
                                .set(db.collection("users").document(user.uid), privateProfile)
                                .set(db.collection("publicProfiles").document(user.uid), publicProfile)
                                .commit()
                                .addOnSuccessListener { signedInUid = user.uid; busy = false }
                                .addOnFailureListener {
                                    auth.signOut(); busy = false
                                    message = "প্রোফাইল সংরক্ষণ হয়নি। আবার নিবন্ধন করুন: ${it.localizedMessage}"
                                }
                        }.addOnFailureListener { busy = false; message = "রেজিস্ট্রেশন ব্যর্থ: ${it.localizedMessage}" }
                } else auth.signInWithEmailAndPassword(cleanEmail, password)
                    .addOnSuccessListener { signedInUid = it.user?.uid; busy = false }
                    .addOnFailureListener { busy = false; message = "লগইন ব্যর্থ: ${it.localizedMessage}" }
            }, modifier = Modifier.fillMaxWidth()) { Text(if (busy) "অপেক্ষা করুন…" else if (registerMode) "অ্যাকাউন্ট তৈরি" else "লগইন") }
            TextButton(onClick = { registerMode = !registerMode; message = "" }) {
                Text(if (registerMode) "আগে অ্যাকাউন্ট আছে? লগইন" else "নতুন অ্যাকাউন্ট খুলুন")
            }
            if (message.isNotBlank()) Text(message, color = MaterialTheme.colorScheme.error)
        } else {
            Text("লগইন করা আছে")
            if (incoming != null && activeCall == null) {
                Card {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("${incoming!!.otherName} আপনাকে কল করছেন")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = {
                                val call = incoming!!
                                db.collection("calls").document(call.id).update("status", "accepted")
                                    .addOnSuccessListener { activeCall = call.copy(incoming = true); incoming = null }
                                    .addOnFailureListener { message = "কল গ্রহণ করা যায়নি: ${it.localizedMessage}" }
                            }) { Text("গ্রহণ") }
                            OutlinedButton(onClick = {
                                db.collection("calls").document(incoming!!.id).update("status", "rejected")
                                incoming = null
                            }) { Text("বাতিল") }
                        }
                    }
                }
            }
            if (activeCall == null) {
                OutlinedTextField(query, { query = it }, label = { Text("নাম বা ইউজারনেম খুঁজুন") }, modifier = Modifier.fillMaxWidth())
                Button(onClick = {
                    val q = query.trim().lowercase()
                    if (q.length < 2) { message = "কমপক্ষে ২ অক্ষর লিখুন"; return@Button }
                    db.collection("publicProfiles").whereGreaterThanOrEqualTo("username", q)
                        .whereLessThanOrEqualTo("username", q + "\uf8ff").limit(20).get()
                        .addOnSuccessListener { snap ->
                            people = snap.documents.mapNotNull { d ->
                                val uid = d.getString("uid") ?: d.id
                                if (uid == signedInUid) null else Person(uid,
                                    d.getString("displayName") ?: "ব্যবহারকারী",
                                    d.getString("username") ?: "")
                            }
                            message = if (people.isEmpty()) "কাউকে পাওয়া যায়নি" else ""
                        }.addOnFailureListener { message = "সার্চ ব্যর্থ: ${it.localizedMessage}" }
                }, modifier = Modifier.fillMaxWidth()) { Text("খুঁজুন") }
                LazyColumn(Modifier.weight(1f)) {
                    items(people) { person ->
                        ListItem(headlineContent = { Text(person.name) },
                            supportingContent = { Text("@${person.username}") },
                            trailingContent = {
                                Button(onClick = {
                                    val uid = signedInUid ?: return@Button
                                    db.collection("publicProfiles").document(uid).get().addOnSuccessListener { me ->
                                        val ref = db.collection("calls").document()
                                        ref.set(mapOf("callerUid" to uid, "callerName" to (me.getString("displayName") ?: "ব্যবহারকারী"),
                                            "receiverUid" to person.uid, "receiverName" to person.name,
                                            "status" to "ringing", "type" to "audio", "createdAt" to System.currentTimeMillis()))
                                            .addOnSuccessListener { activeCall = ActiveCall(ref.id, person.uid, person.name, false) }
                                            .addOnFailureListener { message = "কল শুরু করা যায়নি: ${it.localizedMessage}" }
                                    }
                                }) { Text("কল") }
                            })
                        HorizontalDivider()
                    }
                }
            } else {
                Text(activeCall!!.otherName, style = MaterialTheme.typography.headlineSmall)
                Text("কলের সিগন্যাল পাঠানো হয়েছে। এই সংস্করণে লাইভ অডিও/WebRTC এখনো সংযুক্ত নয়।")
                Button(onClick = {
                    db.collection("calls").document(activeCall!!.id).update(
                        mapOf("status" to "ended", "endedAt" to System.currentTimeMillis())
                    ).addOnCompleteListener { activeCall = null }
                }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) { Text("কল শেষ") }
            }
            if (message.isNotBlank()) Text(message)
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = {
                db.collection("users").document(signedInUid!!).update("online", false)
                auth.signOut(); signedInUid = null; activeCall = null; incoming = null
            }) { Text("লগআউট") }
        }
    }
}
