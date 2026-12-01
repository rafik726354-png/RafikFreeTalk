package com.rafikfreetalk

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.hsv
import androidx.navigation.compose.*
import com.google.firebase.auth.FirebaseAuth
import com.rafikfreetalk.ui.*

object ThemeController {
    var hue by mutableFloatStateOf(215f)
    var backgroundHue by mutableFloatStateOf(215f)
    var textHue by mutableFloatStateOf(215f)
    var dark by mutableStateOf(false)
    val primary: Color get() = hsv(hue, 0.78f, 0.82f)
    val background: Color get() = hsv(backgroundHue, if (dark) 0.18f else 0.08f, if (dark) 0.12f else 0.98f)
    val surface: Color get() = hsv(backgroundHue, if (dark) 0.14f else 0.04f, if (dark) 0.20f else 1f)
    val text: Color get() = hsv(textHue, 0.12f, if (dark) 0.92f else 0.12f)
    val colors get() = if (dark) darkColorScheme(primary = primary, background = background, surface = surface, onSurface = text, onBackground = text)
        else lightColorScheme(primary = primary, background = background, surface = surface, onSurface = text, onBackground = text)
    fun load(activity: ComponentActivity) {
        val prefs = activity.getSharedPreferences("freetalk_theme", 0)
        hue = prefs.getFloat("hue", 215f); backgroundHue = prefs.getFloat("backgroundHue", 215f); textHue = prefs.getFloat("textHue", 215f); dark = prefs.getBoolean("dark", false)
    }
    fun save(activity: ComponentActivity) {
        activity.getSharedPreferences("freetalk_theme", 0).edit().putFloat("hue", hue).putFloat("backgroundHue", backgroundHue).putFloat("textHue", textHue).putBoolean("dark", dark).apply()
    }
}
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ThemeController.load(this)
        setContent { MaterialTheme(colorScheme = ThemeController.colors) { FreeTalkApp() } }
    }
}
@Composable
fun FreeTalkApp() {
    val nav = rememberNavController()
    val auth = remember { FirebaseAuth.getInstance() }
    DisposableEffect(auth, nav) {
        val listener = FirebaseAuth.AuthStateListener { fa ->
            val target = if (fa.currentUser != null) "home" else "welcome"
            if (nav.currentDestination?.route != target) nav.navigate(target) {
                popUpTo(nav.graph.startDestinationId) { inclusive = true }; launchSingleTop = true
            }
        }
        auth.addAuthStateListener(listener); onDispose { auth.removeAuthStateListener(listener) }
    }
    NavHost(navController = nav, startDestination = if (auth.currentUser != null) "home" else "welcome") {
        composable("welcome") { WelcomeScreen({ nav.navigate("login") }, { nav.navigate("register") }) }
        composable("login") { AuthScreen("লগইন", "ইমেইল", "পাসওয়ার্ড",
            onSubmit = { e, p, d -> AuthRepository.login(e, p, d) },
            onForgotPassword = { e, d -> AuthRepository.sendPasswordReset(e, d) },
            onBack = { nav.popBackStack() }, onSuccess = { nav.navigate("home") { popUpTo("welcome") { inclusive = true } } }) }
        composable("register") { AuthScreen("নতুন অ্যাকাউন্ট", "ইমেইল", "পাসওয়ার্ড", isRegister = true,
            onSubmit = { e, p, d -> AuthRepository.register(e, p, d) },
            onBack = { nav.popBackStack() }, onSuccess = { nav.navigate("home") { popUpTo("welcome") { inclusive = true } } }) }
        composable("home") { HomeScreen({ nav.navigate("search") }, { nav.navigate("history") }, { nav.navigate("settings") }, { AuthRepository.signOut() }) }
        composable("search") { SearchScreen({ uid, name -> nav.navigate("outgoing/$uid/$name") }, { nav.popBackStack() }) }
        composable("outgoing/{uid}/{name}") { entry ->
            val uid = entry.arguments?.getString("uid").orEmpty(); val name = entry.arguments?.getString("name").orEmpty()
            CallScreen(name, "কল করা হচ্ছে…", { nav.popBackStack() }, { CallRepository.startCall(uid) })
        }
        composable("history") { HistoryScreen { nav.popBackStack() } }
        composable("settings") { SettingsScreen { nav.popBackStack() } }
    }
}
