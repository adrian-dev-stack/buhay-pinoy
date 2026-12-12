package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.PinoyAudioManager
import com.example.firebase.configureAppCheck
import com.example.ui.MainGameScreen
import com.example.ui.auth.AuthScreen
import com.example.ui.theme.BuhayPinoyTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent BEFORE UI, ViewModels, or Firebase calls
        configureAppCheck(this, intent)

        // STEP 2: Initialize game audio engine (BGM + SFX)
        PinoyAudioManager.init(this)

        // STEP 3: Enable full edge-to-edge display
        enableEdgeToEdge()

        setContent {
            val darkOverride by PinoyAudioManager.darkModeOverride.collectAsStateWithLifecycle()
            val isDark = darkOverride ?: androidx.compose.foundation.isSystemInDarkTheme()
            BuhayPinoyTheme(darkTheme = isDark) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        PinoyAudioManager.onForeground()
    }

    override fun onPause() {
        PinoyAudioManager.onBackground()
        super.onPause()
    }
}

private fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

@Composable
fun AppNavigation(auth: FirebaseAuth = Firebase.auth) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { /* AuthStateListener drives navigation reactively */ })
    } else {
        key(user.uid) {
            MainGameScreen(
                currentUserId = user.uid,
                userDisplayName = user.displayName ?: user.email.orEmpty()
            )
        }
    }
}
