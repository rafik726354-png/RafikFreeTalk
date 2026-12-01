package com.rafikfreetalk

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { FreeTalkHome() }
    }
}

@Composable
fun FreeTalkHome() {
    var screen by remember { mutableStateOf("home") }
    var number by remember { mutableStateOf("") }
    MaterialTheme {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Rafik FreeTalk", style = MaterialTheme.typography.headlineLarge)
            Text("বাংলা ইন্টারনেট কলিং অ্যাপ", style = MaterialTheme.typography.titleMedium)
            when (screen) {
                "home" -> {
                    Text("Wi-Fi অথবা মোবাইল ডাটা দিয়ে অ্যাপ ব্যবহারকারীদের কল করার পরিকল্পিত সেবা।")
                    Button(onClick = { screen = "dial" }, modifier = Modifier.fillMaxWidth()) { Text("নম্বর ডায়ালার") }
                    OutlinedButton(onClick = { screen = "credits" }, modifier = Modifier.fillMaxWidth()) { Text("বিজ্ঞাপন ও কয়েন") }
                    Text("এই বিল্ডে লাইভ কল ও বিজ্ঞাপন সক্রিয় নয়।")
                }
                "dial" -> {
                    OutlinedTextField(value = number, onValueChange = { number = it }, label = { Text("ফোন নম্বর") })
                    Text("সাধারণ SIM নম্বরে কলের জন্য VoIP/PSTN provider প্রয়োজন।")
                    Button(onClick = { screen = "home" }) { Text("ফিরে যান") }
                }
                else -> {
                    Text("Rewarded ads চালু করতে AdMob account ও অনুমোদিত ad unit লাগবে।")
                    Text("কোনো কয়েন এখনো দেওয়া হচ্ছে না।")
                    Button(onClick = { screen = "home" }) { Text("ফিরে যান") }
                }
            }
        }
    }
}