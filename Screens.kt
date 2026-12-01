package com.rafikfreetalk.ui

import androidx.activity.ComponentActivity

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.hsv
import androidx.compose.ui.platform.LocalContext
import com.rafikfreetalk.ThemeController
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun WelcomeScreen(onLogin: () -> Unit, onRegister: () -> Unit) {
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text("রফিক ফ্রি-টক", style = MaterialTheme.typography.headlineLarge)
        Text("ইন্টারনেটে অ্যাপ ব্যবহারকারীদের মধ্যে ফ্রি অডিও কল")
        Spacer(Modifier.height(28.dp))
        Button(onClick = onLogin, modifier = Modifier.fillMaxWidth()) { Text("লগইন") }
        OutlinedButton(onClick = onRegister, modifier = Modifier.fillMaxWidth()) { Text("নতুন অ্যাকাউন্ট খুলুন") }
    }
}

@Composable
fun AuthScreen(
    title: String,
    emailLabel: String,
    passLabel: String,
    isRegister: Boolean = false,
    onSubmit: (String, String, (String?) -> Unit) -> Unit,
    onForgotPassword: ((String, (String?) -> Unit) -> Unit)? = null,
    onBack: () -> Unit,
    onSuccess: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text(title, style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(
            value = email, onValueChange = { email = it; message = "" },
            label = { Text(emailLabel) }, modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true
        )
        OutlinedTextField(
            value = pass, onValueChange = { pass = it; message = "" },
            label = { Text(passLabel) }, modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility, contentDescription = if (passwordVisible) "Hide password" else "Show password")
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )
        if (message.isNotBlank()) Text(message, color = MaterialTheme.colorScheme.error)
        Button(
            enabled = !busy,
            onClick = {
                message = ""
                busy = true
                onSubmit(email, pass) { err ->
                    busy = false
                    if (err == null) onSuccess() else message = err
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (busy) "অপেক্ষা করুন…" else title) }
        if (!isRegister && onForgotPassword != null) {
            TextButton(
                enabled = !busy,
                onClick = {
                    message = ""
                    busy = true
                    onForgotPassword(email) { err ->
                        busy = false
                        message = err ?: "পাসওয়ার্ড রিসেটের ইমেইল পাঠানো হয়েছে। ইনবক্স দেখুন।"
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("পাসওয়ার্ড ভুলে গেছেন?") }
        }
        TextButton(onClick = onBack, enabled = !busy) { Text("ফিরে যান") }
    }
}

@Composable
fun HomeScreen(onSearch: () -> Unit, onHistory: () -> Unit, onSettings: () -> Unit, onLogout: () -> Unit) {
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Rafik FreeTalk", style = MaterialTheme.typography.headlineMedium)
        Text("যাকে কল করতে চান, তাকে খুঁজুন")
        Button(onClick = onSearch, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Search, null); Spacer(Modifier.width(8.dp)); Text("ইউজার খুঁজুন ও কল করুন")
        }
        OutlinedButton(onClick = onHistory, modifier = Modifier.fillMaxWidth()) { Text("কল হিস্ট্রি") }
        OutlinedButton(onClick = onSettings, modifier = Modifier.fillMaxWidth()) { Text("সেটিংস") }
        TextButton(onClick = onLogout) { Text("লগআউট") }
    }
}

@Composable
fun SearchScreen(onCall: (String, String) -> Unit, onBack: () -> Unit) {
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf(listOf<Pair<String, String>>()) }
    var status by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(16.dp)) {
        Text("ব্যবহারকারী খুঁজুন", style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(query, { query = it }, label = { Text("ইউজারনেম লিখুন") }, modifier = Modifier.fillMaxWidth())
        Button(onClick = {
            if (query.trim().length < 2) { status = "কমপক্ষে ২ অক্ষর লিখুন"; return@Button }
            FirebaseFirestore.getInstance().collection("users")
                .whereGreaterThanOrEqualTo("username", query.trim().lowercase())
                .whereLessThanOrEqualTo("username", query.trim().lowercase() + "\uf8ff")
                .limit(20).get()
                .addOnSuccessListener { snap ->
                    results = snap.documents.mapNotNull { d ->
                        val uid = d.getString("uid") ?: d.id
                        val name = d.getString("displayName") ?: d.getString("username") ?: "ব্যবহারকারী"
                        if (uid == FirebaseAuth.getInstance().currentUser?.uid) null else uid to name
                    }
                    status = if (results.isEmpty()) "কাউকে পাওয়া যায়নি" else ""
                }.addOnFailureListener { status = "সার্চ ব্যর্থ: ${it.localizedMessage}" }
        }) { Text("খুঁজুন") }
        if (status.isNotBlank()) Text(status)
        LazyColumn {
            items(results) { (uid, name) ->
                ListItem(headlineContent = { Text(name) }, supportingContent = { Text(uid) },
                    trailingContent = { Button(onClick = { onCall(uid, name) }) { Text("কল") } })
                Divider()
            }
        }
        TextButton(onClick = onBack) { Text("ফিরে যান") }
    }
}

@Composable
fun CallScreen(name: String, state: String, onEnd: () -> Unit, onStart: () -> Unit) {
    var started by remember { mutableStateOf(false) }
    var muted by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { if (!started) { started = true; onStart() } }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text(name, style = MaterialTheme.typography.headlineMedium)
        Text(state)
        Text("কল সিগন্যাল পাঠানো হয়েছে। অপর ব্যবহারকারী গ্রহণ না করা পর্যন্ত অডিও সংযুক্ত নয়।")
        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = { muted = !muted }) { Text(if (muted) "মাইক চালু" else "মিউট") }
            Button(onClick = onEnd, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
                Text("কল শেষ")
            }
        }
    }
}

private data class CallHistoryItem(
    val id: String,
    val otherUid: String,
    val status: String,
    val createdAt: Long,
    val outgoing: Boolean
)

@Composable
fun HistoryScreen(onBack: () -> Unit) {
    val uid = FirebaseAuth.getInstance().currentUser?.uid
    var items by remember { mutableStateOf(emptyList<CallHistoryItem>()) }
    var message by remember { mutableStateOf("") }

    DisposableEffect(uid) {
        if (uid == null) {
            message = "কলের ইতিহাস দেখতে লগইন করুন।"
            onDispose { }
        } else {
            val db = FirebaseFirestore.getInstance()
            var outgoing = emptyList<CallHistoryItem>()
            var incoming = emptyList<CallHistoryItem>()
            fun updateList() {
                items = (outgoing + incoming).distinctBy { it.id }.sortedByDescending { it.createdAt }
            }
            val outListener = db.collection("calls").whereEqualTo("callerUid", uid)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) message = "কলের ইতিহাস লোড করা যায়নি।"
                    else {
                        outgoing = snapshot?.documents.orEmpty().mapNotNull { doc ->
                            val other = doc.getString("receiverUid") ?: return@mapNotNull null
                            CallHistoryItem(doc.id, other, doc.getString("status") ?: "unknown",
                                doc.getTimestamp("createdAt")?.toDate()?.time ?: 0L, true)
                        }
                        updateList()
                    }
                }
            val inListener = db.collection("calls").whereEqualTo("receiverUid", uid)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) message = "কলের ইতিহাস লোড করা যায়নি।"
                    else {
                        incoming = snapshot?.documents.orEmpty().mapNotNull { doc ->
                            val other = doc.getString("callerUid") ?: return@mapNotNull null
                            CallHistoryItem(doc.id, other, doc.getString("status") ?: "unknown",
                                doc.getTimestamp("createdAt")?.toDate()?.time ?: 0L, false)
                        }
                        updateList()
                    }
                }
            onDispose { outListener.remove(); inListener.remove() }
        }
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(20.dp)) {
        Text("কল হিস্ট্রি", style = MaterialTheme.typography.headlineMedium)
        if (message.isNotBlank()) Text(message, color = MaterialTheme.colorScheme.error)
        if (items.isEmpty() && message.isBlank()) Text("এখনো কোনো কলের রেকর্ড নেই।")
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(items, key = { it.id }) { item ->
                val statusLabel = when (item.status.lowercase()) {
                    "ringing" -> "কল হচ্ছে"
                    "accepted", "connected" -> "সংযুক্ত"
                    "rejected" -> "প্রত্যাখ্যাত"
                    "ended" -> "শেষ হয়েছে"
                    "missed" -> "মিসড কল"
                    else -> item.status
                }
                val timeLabel = if (item.createdAt > 0L)
                    java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", java.util.Locale.getDefault()).format(java.util.Date(item.createdAt))
                    else "সময় অজানা"
                ListItem(
                    headlineContent = { Text(if (item.outgoing) "আপনি কল করেছিলেন" else "আপনাকে কল করা হয়েছিল") },
                    supportingContent = { Text("ব্যবহারকারী: ${item.otherUid.take(8)}…\n$statusLabel • $timeLabel") },
                    leadingContent = { Icon(if (item.outgoing) Icons.Default.CallMade else Icons.Default.CallReceived, contentDescription = null) }
                )
                Divider()
            }
        }
        TextButton(onClick = onBack) { Text("ফিরে যান") }
    }
}

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var hue by remember { mutableFloatStateOf(ThemeController.hue) }
    var bgHue by remember { mutableFloatStateOf(ThemeController.backgroundHue) }
    var textHue by remember { mutableFloatStateOf(ThemeController.textHue) }
    var dark by remember { mutableStateOf(ThemeController.dark) }
    val currentUser = FirebaseAuth.getInstance().currentUser
    var displayName by remember { mutableStateOf("") }
    var profileMessage by remember { mutableStateOf("") }
    LaunchedEffect(currentUser?.uid) {
        currentUser?.uid?.let { uid ->
            FirebaseFirestore.getInstance().collection("users").document(uid).get()
                .addOnSuccessListener { doc -> displayName = doc.getString("displayName") ?: "" }
                .addOnFailureListener { profileMessage = "প্রোফাইল লোড করা যায়নি।" }
        }
    }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("প্রোফাইল", style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(
            value = displayName,
            onValueChange = { displayName = it; profileMessage = "" },
            label = { Text("আপনার নাম") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Button(
            enabled = displayName.trim().isNotEmpty() && currentUser != null,
            onClick = {
                val uid = currentUser?.uid ?: return@Button
                FirebaseFirestore.getInstance().collection("users").document(uid)
                    .update("displayName", displayName.trim())
                    .addOnSuccessListener { profileMessage = "নাম আপডেট হয়েছে।" }
                    .addOnFailureListener { profileMessage = "নাম আপডেট করা যায়নি।" }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("নাম সেভ করুন") }
        if (profileMessage.isNotBlank()) Text(profileMessage)
        Text("রং ও থিম", style = MaterialTheme.typography.headlineMedium)
        Text("প্রাইমারি, ব্যাকগ্রাউন্ড ও লেখার রং আলাদা করে বেছে নিন")
        Surface(color = hsv(hue, 0.78f, 0.82f), shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth().height(64.dp)) {
            Box(contentAlignment = androidx.compose.ui.Alignment.Center) { Text("রঙের প্রিভিউ", color = Color.White) }
        }
        Slider(value = hue, onValueChange = {
            hue = it; ThemeController.hue = it
            ThemeController.save(context as ComponentActivity)
        }, valueRange = 0f..360f)
        Text("প্রাইমারি রং")
        Text("ব্যাকগ্রাউন্ডের রং")
        Slider(value = bgHue, onValueChange = { bgHue = it; ThemeController.backgroundHue = it; ThemeController.save(context as ComponentActivity) }, valueRange = 0f..360f)
        Text("লেখার রং")
        Slider(value = textHue, onValueChange = { textHue = it; ThemeController.textHue = it; ThemeController.save(context as ComponentActivity) }, valueRange = 0f..360f)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("লাল"); Text("হলুদ"); Text("সবুজ"); Text("নীল"); Text("বেগুনি") }
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Text("ডার্ক মোড", modifier = Modifier.weight(1f))
            Switch(checked = dark, onCheckedChange = {
                dark = it; ThemeController.dark = it; ThemeController.save(context as ComponentActivity)
            })
        }
        OutlinedButton(onClick = {
            hue = 215f; bgHue = 215f; textHue = 215f; dark = false; ThemeController.hue = hue; ThemeController.backgroundHue = bgHue; ThemeController.textHue = textHue; ThemeController.dark = false
            ThemeController.save(context as ComponentActivity)
        }, modifier = Modifier.fillMaxWidth()) { Text("ডিফল্ট থিম ফিরিয়ে আনুন") }
        Text("রং ও থিম আপনার ফোনে সেভ থাকবে।")
        Text("ভাষা: বাংলা")
        Text("অডিও কলের জন্য মাইক্রোফোন অনুমতি প্রয়োজন।")
        TextButton(onClick = onBack) { Text("ফিরে যান") }
    }
}
