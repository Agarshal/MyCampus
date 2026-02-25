package com.example.academicreminder

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.example.academicreminder.ui.calendar.CalendarScreen
import com.example.academicreminder.ui.login.LoginScreen
import com.example.academicreminder.ui.profile.ProfileSetupScreen
import com.example.academicreminder.ui.theme.AcademicReminderAppTheme
import com.example.academicreminder.data.UserProfileRepository
import com.example.academicreminder.model.UserProfile
import com.example.academicreminder.R
import com.example.academicreminder.model.User
import com.example.academicreminder.notifications.NotificationHelper
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import com.google.firebase.FirebaseApp

class MainActivity : ComponentActivity() {

    private val requestNotificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                Log.d("MainActivity", "POST_NOTIFICATIONS permission granted")
            } else {
                Log.d("MainActivity", "POST_NOTIFICATIONS permission denied")
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestNotificationPermissionIfNeeded()

        // Initialize Firebase if not already initialized
        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this)
        }

        // Ensure notification channel is created
        NotificationHelper.ensureChannel(this)

        setContent {
            // Respect system light/dark mode; dark theme colors are tuned for readability
            AcademicReminderAppTheme {
                var currentUser by remember { mutableStateOf<User?>(null) }
                var authChecked by remember { mutableStateOf(false) }
                var showProfile by remember { mutableStateOf(false) }
                var profileLoaded by remember { mutableStateOf(false) }
                var hasProfile by remember { mutableStateOf(false) }
                var userProfile by remember { mutableStateOf<UserProfile?>(null) }
                var isSavingProfile by remember { mutableStateOf(false) }
                var profileError by remember { mutableStateOf<String?>(null) }
                val scope = rememberCoroutineScope()

                // Restore session if user is already signed in (e.g. after app restart)
                LaunchedEffect(Unit) {
                    if (!authChecked) {
                        val firebaseUser = FirebaseAuth.getInstance().currentUser
                        if (firebaseUser != null) {
                            val profile = UserProfileRepository.getProfile(firebaseUser.uid)
                            val role = profile?.role?.takeIf { it.isNotBlank() } ?: "student"
                            currentUser = User(
                                id = firebaseUser.uid,
                                name = firebaseUser.displayName ?: "User",
                                email = firebaseUser.email ?: "",
                                role = role
                            )
                        }
                        authChecked = true
                    }
                }

                if (!authChecked) {
                    Box(modifier = Modifier.fillMaxSize()) {}
                } else if (currentUser == null) {
                    LoginScreen { user ->
                        currentUser = user
                        showProfile = false
                        profileLoaded = false
                        hasProfile = false
                        userProfile = null
                        profileError = null
                    }
                } else if (!profileLoaded) {
                    LaunchedEffect(currentUser!!.id) {
                        val profile = UserProfileRepository.getProfile(currentUser!!.id)
                        userProfile = profile
                        hasProfile = if (profile != null) {
                            if (currentUser!!.role == "student") {
                                profile.phoneNumber.isNotBlank() &&
                                    profile.department.isNotBlank() &&
                                    profile.year.isNotBlank() &&
                                    profile.semester.isNotBlank()
                            } else {
                                profile.phoneNumber.isNotBlank() &&
                                    profile.department.isNotBlank()
                            }
                        } else {
                            false
                        }
                        profileLoaded = true
                    }
                    // No visible loading UI; this state should be brief.
                    Box(modifier = Modifier.fillMaxSize()) {}
                } else if (!hasProfile) {
                    ProfileSetupScreen(
                        user = currentUser!!,
                        isSaving = isSavingProfile,
                        errorMessage = profileError,
                        onSave = { profile ->
                            isSavingProfile = true
                            profileError = null
                            scope.launch {
                                val result = UserProfileRepository.saveProfile(profile)
                                isSavingProfile = false
                                if (result.isSuccess) {
                                    userProfile = profile
                                    hasProfile = true
                                } else {
                                    val msg = result.exceptionOrNull()?.message
                                    profileError = if (!msg.isNullOrBlank()) "Failed to save: $msg" else "Failed to save profile. Please try again."
                                }
                            }
                        }
                    )
                } else if (showProfile) {
                    BackHandler { showProfile = false }
                    com.example.academicreminder.ui.profile.ProfileScreen(
                        user = currentUser!!,
                        profile = userProfile,
                        onSignOut = {
                            FirebaseAuth.getInstance().signOut()
                            val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                                .requestIdToken(getString(R.string.default_web_client_id))
                                .requestEmail()
                                .build()
                            GoogleSignIn.getClient(this@MainActivity, gso).signOut()
                            currentUser = null
                            showProfile = false
                            profileLoaded = false
                            hasProfile = false
                            userProfile = null
                        },
                        onBack = {
                            showProfile = false
                        },
                        onProfileUpdated = { updated ->
                            userProfile = updated
                        }
                    )
                } else {
                    // CRITICAL: Double-check FirebaseAuth before showing CalendarScreen
                    val firebaseUser = FirebaseAuth.getInstance().currentUser
                    if (firebaseUser == null) {
                        // Auth state lost, redirect to login
                        currentUser = null
                        authChecked = false
                        profileLoaded = false
                        hasProfile = false
                        userProfile = null
                    } else {
                        CalendarScreen(
                            role = currentUser!!.role,
                            onProfileClick = {
                                showProfile = true
                            }
                        )
                    }
                }
            }
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return
        }

        val hasPermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED

        if (hasPermission) {
            return
        }

        requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
}
