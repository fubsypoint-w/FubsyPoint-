package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.cache.ImageCacheConfig
import com.example.data.firebase.FirestoreProvider
import com.example.data.firebase.NetworkMonitor
import com.example.data.firebase.configureAppCheck
import com.example.data.firebase.signOutUser
import com.example.data.repository.FubsyRepository
import com.example.ui.FubsyPointApp
import com.example.ui.components.SplashOverlay
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.PreviewDashboardScreen
import com.example.ui.theme.FubsyPointTheme
import com.example.ui.viewmodel.FubsyViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Must configure App Check before any Firebase / ViewModel / Compose UI initialization
        configureAppCheck(this, intent)
        ImageCacheConfig.ensureConfigured(this)
        enableEdgeToEdge()
        setContent {
            FubsyPointTheme {
                FubsyRoot()
            }
        }
    }
}

@Composable
private fun FubsyRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val networkMonitor = remember(context) { NetworkMonitor(context) }
    val isOnline by networkMonitor.isOnline.collectAsStateWithLifecycle()

    DisposableEffect(networkMonitor) {
        onDispose { networkMonitor.release() }
    }

    var showSplash by remember { mutableStateOf(true) }
    var showPreview by remember { mutableStateOf(false) }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
            if (auth.currentUser != null) {
                showPreview = false
            }
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        val user = currentUser
        if (user == null) {
            if (showPreview) {
                PreviewDashboardScreen(
                    onBackToAuth = { showPreview = false },
                    onSignInRequested = { showPreview = false },
                )
            } else {
                AuthScreen(
                    onAuthSuccess = {
                        showPreview = false
                        currentUser = Firebase.auth.currentUser
                    },
                    onPreviewClick = { showPreview = true },
                )
            }
        } else {
            val uid = user.uid
            key(uid) {
                val vm: FubsyViewModel = viewModel(
                    key = uid,
                    factory = viewModelFactory {
                        initializer {
                            val app = checkNotNull(this[APPLICATION_KEY]) {
                                "APPLICATION_KEY missing from CreationExtras"
                            }
                            val db = FirestoreProvider.getDatabase(app)
                            FubsyViewModel(
                                repository = FubsyRepository(db),
                                currentUserId = uid,
                            )
                        }
                    },
                )
                FubsyPointApp(
                    viewModel = vm,
                    authDisplayName = user.displayName.orEmpty(),
                    authEmail = user.email.orEmpty(),
                    isOnline = isOnline,
                    onSignOut = {
                        signOutUser(credentialManager = credentialManager, scope = scope)
                    },
                )
            }
        }

        SplashOverlay(
            visible = showSplash,
            onFinished = { showSplash = false },
        )
    }
}
