package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cloud.CloudSaveRepository
import com.example.cloud.GoogleAuthManager
import com.example.cloud.GoogleAuthManager.authStateFlow
import com.example.game.GameViewModel
import com.example.i18n.GameLanguage
import com.example.save.LocalSaveRepository
import com.example.save.SaveDatabase
import com.example.ui.screens.EternalRiftGameShell
import com.example.ui.screens.TitleSplashScreen
import com.example.ui.theme.EternalRiftTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.flow.flowOf

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EternalRiftRoot()
        }
    }
}

@Composable
fun EternalRiftRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val authFlow = remember {
        try {
            Firebase.auth.authStateFlow()
        } catch (_: Exception) {
            flowOf<FirebaseUser?>(null)
        }
    }
    val initialUser = remember {
        try {
            Firebase.auth.currentUser
        } catch (_: Exception) {
            null
        }
    }
    val currentUser by authFlow.collectAsStateWithLifecycle(initialValue = initialUser)

    var enteredGame by remember { mutableStateOf(false) }
    var titleLanguage by remember { mutableStateOf(GameLanguage.TR) }
    var authError by remember { mutableStateOf<String?>(null) }

    // Attempt silent auto-sign-in only if authorized Google account already exists
    LaunchedEffect(Unit) {
        try {
            GoogleAuthManager.attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { authError = null },
                onUnauthenticated = { /* Stay on title screen or guest option */ },
                scope = scope
            )
        } catch (_: Exception) {
            // Safe fallback to offline guest mode
        }
    }

    val triggerGoogleSignIn: () -> Unit = {
        authError = null
        GoogleAuthManager.onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                authError = null
                enteredGame = true
            },
            onAuthError = { msg -> authError = msg },
            onAuthCancelled = { /* User dismissed sheet safely */ },
            scope = scope
        )
    }

    val triggerSignOut: () -> Unit = {
        GoogleAuthManager.signOut(
            credentialManager = credentialManager,
            scope = scope,
            onSignOutComplete = { authError = null }
        )
    }

    if (!enteredGame) {
        EternalRiftTheme {
            TitleSplashScreen(
                language = titleLanguage,
                isSignedIn = currentUser != null,
                userEmail = currentUser?.email,
                authError = authError,
                onGoogleSignIn = triggerGoogleSignIn,
                onContinuePlay = { enteredGame = true },
                onToggleLanguage = {
                    titleLanguage = if (titleLanguage == GameLanguage.TR) GameLanguage.EN else GameLanguage.TR
                }
            )
        }
    } else {
        // Key by UID (or "guest") so Firestore repository is strictly gated behind Google Sign-In
        val sessionKey = currentUser?.uid?.takeIf { it.isNotBlank() } ?: "guest"
        key(sessionKey) {
            val localRepo = remember(context) {
                LocalSaveRepository(SaveDatabase.getInstance(context).saveSlotDao())
            }
            val cloudRepo: CloudSaveRepository? = remember(sessionKey) {
                if (sessionKey != "guest") CloudSaveRepository(context) else null
            }
            val factory = remember(sessionKey) {
                object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return GameViewModel(
                            localRepo = localRepo,
                            cloudRepo = cloudRepo,
                            authenticatedUserId = if (sessionKey != "guest") sessionKey else null
                        ) as T
                    }
                }
            }
            val viewModel: GameViewModel = viewModel(key = "vm_$sessionKey", factory = factory)
            val state by viewModel.state.collectAsStateWithLifecycle()

            // Sync initial language preference from Title Screen on first entry if untouched
            LaunchedEffect(Unit) {
                if (state.stats.totalPlayTimeSeconds == 0L && state.settings.language != titleLanguage) {
                    viewModel.updateSettings { it.copy(language = titleLanguage) }
                }
            }

            // Lifecycle observer for automatic safe local save on background
            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner, viewModel) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                        viewModel.onAppBackgrounded()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            EternalRiftTheme(
                highContrast = state.settings.highContrast,
                reducedMotion = state.settings.reducedMotion,
                colorblindIndicators = state.settings.colorblindIndicators
            ) {
                EternalRiftGameShell(
                    viewModel = viewModel,
                    isSignedIn = currentUser != null,
                    userEmail = currentUser?.email,
                    onGoogleSignIn = triggerGoogleSignIn,
                    onSignOut = triggerSignOut
                )
            }
        }
    }
}
