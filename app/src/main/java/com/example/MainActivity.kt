package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.*
import com.example.ui.MedShieldApp
import com.example.ui.screens.PublicWebsiteScreen
import com.example.ui.theme.MedShieldPalette
import com.example.ui.theme.MedShieldTheme
import com.example.ui.viewmodel.MedShieldAiViewModel
import com.example.ui.viewmodel.MedShieldViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

private fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    trySend(currentUser)
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Must install Firebase App Check immediately before any AI/Firebase calls
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        setContent {
            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            val themeStore = remember(context.applicationContext) {
                ThemePreferenceStore(context.applicationContext)
            }
            val storedTheme by themeStore.themeFlow.collectAsState(initial = ThemeChoice())
            var activePalette by remember { mutableStateOf(MedShieldPalette.CLINICAL_BLUE) }
            var activeDarkMode by remember { mutableStateOf(false) }

            LaunchedEffect(storedTheme) {
                activePalette = storedTheme.palette
                activeDarkMode = storedTheme.darkMode
            }

            val credentialManager = remember(context) { CredentialManager.create(context) }
            val currentUser by remember { Firebase.auth.authStateFlow() }
                .collectAsState(initial = Firebase.auth.currentUser)

            var attemptedAutoSignIn by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                if (!attemptedAutoSignIn && currentUser == null) {
                    attemptedAutoSignIn = true
                    attemptAutoSignIn(
                        context = context,
                        credentialManager = credentialManager,
                        scope = scope,
                        onAuthSuccess = {},
                        onUnauthenticated = {}
                    )
                }
            }

            MedShieldTheme(palette = activePalette, darkMode = activeDarkMode) {
                val user = currentUser
                if (user == null) {
                    PublicWebsiteScreen(
                        settings = InstituteSettings(),
                        isAuthenticatedPreview = false,
                        onSignInSuccess = {}
                    )
                } else {
                    val databaseId = remember(context) {
                        context.getString(R.string.firestore_database_id)
                    }
                    val repo = remember(databaseId) {
                        MedShieldRepository(FirebaseFirestore.getInstance(databaseId))
                    }
                    val aiRepo = remember { MedShieldAiRepository() }

                    key(user.uid) {
                        val mainVm: MedShieldViewModel = viewModel(
                            key = "main_${user.uid}",
                            factory = viewModelFactory {
                                initializer {
                                    MedShieldViewModel(
                                        repo = repo,
                                        aiRepo = aiRepo,
                                        themeStore = themeStore,
                                        currentUserId = user.uid,
                                        initialDisplayName = user.displayName ?: "",
                                        initialEmail = user.email ?: "",
                                        onThemeApplied = { palette, isDark ->
                                            activePalette = palette
                                            activeDarkMode = isDark
                                        }
                                    )
                                }
                            }
                        )
                        val aiVm: MedShieldAiViewModel = viewModel(
                            key = "ai_${user.uid}",
                            factory = viewModelFactory {
                                initializer {
                                    MedShieldAiViewModel(
                                        repo = repo,
                                        aiRepo = aiRepo,
                                        currentUserId = user.uid
                                    )
                                }
                            }
                        )

                        MedShieldApp(
                            viewModel = mainVm,
                            aiViewModel = aiVm,
                            activePalette = activePalette,
                            darkMode = activeDarkMode,
                            authEmail = user.email ?: "",
                            onSignOut = {
                                signOutUser(
                                    credentialManager = credentialManager,
                                    scope = scope
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}
