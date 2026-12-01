package com.rafikfreetalk

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.navigation.compose.*
import com.google.firebase.auth.FirebaseAuth
import com.rafikfreetalk.ui.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme()) {
                FreeTalkApp()
            }
        }
    }
}

@Composable
fun FreeTalkApp() {
    val nav = rememberNavController()
    val auth = remember { FirebaseAuth.getInstance() }
    val currentRoute by nav.currentBackStackEntryAsState()
    DisposableEffect(auth, nav) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            val target = if (firebaseAuth.currentUser != null) "home" else "welcome"
            if (currentRoute?.destination?.route != target) {
                nav.navigate(target) {
                    popUpTo(nav.graph.startDestinationId) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }
    NavHost(navController = nav, startDestination = if (auth.currentUser != null) "home" else "welcome") {
        composable("welcome") { WelcomeScreen(
            onLogin = { nav.navigate("login") },
            onRegister = { nav.navigate("register") }
        ) }
        composable("login") { AuthScreen(
            title = "লগইন", emailLabel = "ইমেইল", passLabel = "পাসওয়ার্ড",
            onSubmit = { email, pass, done -> AuthRepository.login(email, pass, done) },
            onForgotPassword = { email, done -> AuthRepository.sendPasswordReset(email, done) },
            onBack = { nav.popBackStack() },
            onSuccess = { nav.navigate("home") { popUpTo("welcome") { inclusive = true } } }
        ) }
        composable("register") { AuthScreen(
            title = "নতুন অ্যাকাউন্ট", emailLabel = "ইমেইল", passLabel = "পাসওয়ার্ড",
            isRegister = true,
            onSubmit = { email, pass, done -> AuthRepository.register(email, pass, done) },
            onBack = { nav.popBackStack() },
            onSuccess = { nav.navigate("home") { popUpTo("welcome") { inclusive = true } } }
        ) }
        composable("home") { HomeScreen(
            onSearch = { nav.navigate("search") },
            onHistory = { nav.navigate("history") },
            onSettings = { nav.navigate("settings") },
            onLogout = { AuthRepository.signOut() }
        ) }
        composable("search") { SearchScreen(
            onCall = { uid, name -> nav.navigate("outgoing/$uid/$name") },
            onBack = { nav.popBackStack() }
        ) }
        composable("outgoing/{uid}/{name}") { entry ->
            val uid = entry.arguments?.getString("uid").orEmpty()
            val name = entry.arguments?.getString("name").orEmpty()
            CallScreen(name, "কল করা হচ্ছে…", onEnd = { nav.popBackStack() },
                onStart = { CallRepository.startCall(uid) })
        }
        composable("history") { HistoryScreen { nav.popBackStack() } }
        composable("settings") { SettingsScreen { nav.popBackStack() } }
    }
}
