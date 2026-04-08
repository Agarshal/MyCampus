package com.example.academicreminder.ui.login

import android.app.Activity
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.academicreminder.R
import com.example.academicreminder.model.User
import com.example.academicreminder.notifications.FcmTokenManager
import com.example.academicreminder.ui.components.ErrorBanner
import com.example.academicreminder.ui.components.LoadingOverlay
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.messaging.FirebaseMessaging

@Composable
fun LoginScreen(
    onLoginSuccess: (User) -> Unit
) {
    val context = LocalContext.current
    val activity = context as Activity

    var selectedRole by remember { mutableStateOf("student") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val auth = remember { FirebaseAuth.getInstance() }

    val googleSignInClient = remember {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(context.getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        GoogleSignIn.getClient(context, gso)
    }

    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            val credential = GoogleAuthProvider.getCredential(account.idToken, null)

            isLoading = true
            errorMessage = null

            auth.signInWithCredential(credential)
                .addOnCompleteListener(activity) { authResult ->
                    isLoading = false
                    if (authResult.isSuccessful) {
                        // CRITICAL: Verify FirebaseAuth.currentUser is actually set before proceeding
                        val firebaseUser = auth.currentUser ?: run {
                            Log.e("LoginScreen", "Auth result successful but currentUser is null")
                            errorMessage = "Authentication failed. Please try again."
                            return@addOnCompleteListener
                        }
                        
                        val email = firebaseUser.email ?: ""

                        if (selectedRole == "faculty" && !email.lowercase().endsWith(".edu.in")) {
                            errorMessage =
                                "Faculty must sign in using their official .edu.in email address."
                            auth.signOut()
                            googleSignInClient.signOut()
                            return@addOnCompleteListener
                        }

                        // Double-check auth state is ready before navigation
                        if (auth.currentUser == null) {
                            Log.e("LoginScreen", "currentUser became null after verification")
                            errorMessage = "Authentication state error. Please try again."
                            return@addOnCompleteListener
                        }

                        // Fetch and store FCM token for the authenticated user
                        FirebaseMessaging.getInstance().token
                            .addOnCompleteListener { task ->
                                if (!task.isSuccessful) {
                                    Log.w("LoginScreen", "Fetching FCM registration token failed", task.exception)
                                    return@addOnCompleteListener
                                }

                                val token = task.result
                                Log.d("LoginScreen", "Fetched FCM token after login: $token")
                                FcmTokenManager.storeCurrentUserToken(token)
                            }

                        onLoginSuccess(
                            User(
                                id = firebaseUser.uid,
                                name = firebaseUser.displayName ?: "User",
                                email = email,
                                role = selectedRole
                            )
                        )
                    } else {
                        Log.e("LoginScreen", "Login failed", authResult.exception)
                        errorMessage = authResult.exception?.message ?: "Sign in failed. Please try again."
                    }
                }
        } catch (e: ApiException) {
            Log.e("LoginScreen", "Google sign-in error", e)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            border = ButtonDefaults.outlinedButtonBorder
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "MyCampus",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Sign in to continue",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(18.dp))
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        onClick = {
                            selectedRole = "student"
                            errorMessage = null
                        },
                        selected = selectedRole == "student"
                    ) { Text("Student") }
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        onClick = {
                            selectedRole = "faculty"
                            errorMessage = null
                        },
                        selected = selectedRole == "faculty"
                    ) { Text("Faculty") }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Use Google sign-in. Faculty must use official .edu.in email.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                ErrorBanner(
                    message = errorMessage,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        isLoading = true
                        googleSignInLauncher.launch(googleSignInClient.signInIntent)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    enabled = !isLoading
                ) {
                    Text("Continue with Google")
                }
            }
        }

        LoadingOverlay(isLoading = isLoading)
    }
}

@Composable
fun RoleCard(
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    // Animate selection state
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.05f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "roleCardScale"
    )
    
    val animatedColor by animateColorAsState(
        targetValue = if (selected)
            MaterialTheme.colorScheme.primaryContainer
        else
            MaterialTheme.colorScheme.surface,
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "roleCardColor"
    )
    
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = animatedColor,
            contentColor = if (selected)
                MaterialTheme.colorScheme.onPrimaryContainer
            else
                MaterialTheme.colorScheme.onSurface
        ),
        modifier = Modifier
            .size(140.dp, 100.dp)
            .scale(scale)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.Person, contentDescription = null)
            Spacer(modifier = Modifier.height(6.dp))
            Text(title)
        }
    }
}
 