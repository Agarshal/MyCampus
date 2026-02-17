package com.example.academicreminder.ui.profile

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.academicreminder.data.UserProfileRepository
import com.example.academicreminder.model.User
import com.example.academicreminder.model.UserProfile
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    user: User,
    profile: UserProfile?,
    onSignOut: () -> Unit,
    onBack: () -> Unit,
    onProfileUpdated: (UserProfile) -> Unit
) {
    val isStudent = user.role == "student"

    val departmentOptions = listOf(
        "AI&DS",
        "IT",
        "ECE",
        "EEE",
        "MECH",
        "CIVIL",
        "CSE",
        "CSE(Cyber Security)",
        "CSE(AIML)"
    )
    val yearOptions = (1..4).map { it.toString() }
    val semesterOptions = (1..8).map { it.toString() }

    var isEditing by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    var name by remember { mutableStateOf(profile?.name ?: user.name) }
    var phoneDigits by remember { mutableStateOf((profile?.phoneNumber ?: "").filter { it.isDigit() }.takeLast(10)) }
    var department by remember { mutableStateOf(profile?.department ?: "") }
    var year by remember { mutableStateOf(profile?.year ?: "") }
    var semester by remember { mutableStateOf(profile?.semester ?: "") }

    var deptExpanded by remember { mutableStateOf(false) }
    var yearExpanded by remember { mutableStateOf(false) }
    var semExpanded by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    // Keep fields in sync if profile changes while not editing
    LaunchedEffect(profile?.userId, isEditing) {
        if (!isEditing) {
            name = profile?.name ?: user.name
            phoneDigits = (profile?.phoneNumber ?: "").filter { it.isDigit() }.takeLast(10)
            department = profile?.department ?: ""
            year = profile?.year ?: ""
            semester = profile?.semester ?: ""
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (!isEditing) {
                        IconButton(onClick = { isEditing = true }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Profile")
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Profile Icon with animation
            val iconScale by animateFloatAsState(
                targetValue = if (isEditing) 0.95f else 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                ),
                label = "iconScale"
            )

            Surface(
                modifier = Modifier
                    .size(100.dp)
                    .scale(iconScale)
                    .clip(CircleShape),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            AnimatedVisibility(
                visible = !isEditing,
                enter = fadeIn(animationSpec = tween(300, easing = FastOutSlowInEasing)) +
                        slideInVertically(
                            initialOffsetY = { it / 2 },
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessLow
                            )
                        ),
                exit = fadeOut(animationSpec = tween(200, easing = FastOutLinearInEasing)) +
                        slideOutVertically(
                            targetOffsetY = { -it / 2 },
                            animationSpec = tween(200)
                        )
            ) {
                // View mode
                ProfileItem(label = "Name", value = profile?.name ?: user.name)
                Spacer(modifier = Modifier.height(16.dp))
                ProfileItem(label = "Email", value = profile?.email ?: user.email)
                Spacer(modifier = Modifier.height(16.dp))
                ProfileItem(label = "Role", value = user.role.replaceFirstChar { it.uppercase() })
                Spacer(modifier = Modifier.height(16.dp))

                profile?.let { p ->
                    ProfileItem(label = "Department", value = p.department)
                    Spacer(modifier = Modifier.height(16.dp))

                    if (isStudent) {
                        ProfileItem(label = "Year", value = p.year)
                        Spacer(modifier = Modifier.height(16.dp))
                        ProfileItem(label = "Semester", value = p.semester)
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    ProfileItem(label = "Phone Number", value = p.phoneNumber)
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            AnimatedVisibility(
                visible = isEditing,
                enter = fadeIn(animationSpec = tween(300, easing = FastOutSlowInEasing)) +
                        slideInVertically(
                            initialOffsetY = { it / 2 },
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessLow
                            )
                        ),
                exit = fadeOut(animationSpec = tween(200, easing = FastOutLinearInEasing)) +
                        slideOutVertically(
                            targetOffsetY = { -it / 2 },
                            animationSpec = tween(200)
                        )
            ) {
                // Edit mode
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Name") },
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = user.email,
                    onValueChange = {},
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Email") },
                    singleLine = true,
                    readOnly = true
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = phoneDigits,
                    onValueChange = { input -> phoneDigits = input.filter { it.isDigit() }.take(10) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Phone number") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )
                Spacer(modifier = Modifier.height(12.dp))

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = department,
                        onValueChange = {},
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Department") },
                        readOnly = true,
                        singleLine = true,
                        trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = "Open") }
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { deptExpanded = true }
                    )
                    DropdownMenu(
                        expanded = deptExpanded,
                        onDismissRequest = { deptExpanded = false }
                    ) {
                        departmentOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    department = option
                                    deptExpanded = false
                                }
                            )
                        }
                    }
                }

                if (isStudent) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = year,
                            onValueChange = {},
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Year") },
                            readOnly = true,
                            singleLine = true,
                            trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = "Open") }
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable { yearExpanded = true }
                        )
                        DropdownMenu(
                            expanded = yearExpanded,
                            onDismissRequest = { yearExpanded = false }
                        ) {
                            yearOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        year = option
                                        yearExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = semester,
                            onValueChange = {},
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Semester") },
                            readOnly = true,
                            singleLine = true,
                            trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = "Open") }
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable { semExpanded = true }
                        )
                        DropdownMenu(
                            expanded = semExpanded,
                            onDismissRequest = { semExpanded = false }
                        ) {
                            semesterOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        semester = option
                                        semExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = error != null,
                    enter = slideInVertically(
                        initialOffsetY = { -it },
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    ) + fadeIn(animationSpec = tween(300, easing = FastOutSlowInEasing)),
                    exit = slideOutVertically(
                        targetOffsetY = { -it },
                        animationSpec = tween(200, easing = FastOutLinearInEasing)
                    ) + fadeOut(animationSpec = tween(200))
                ) {
                    error?.let {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = it, color = MaterialTheme.colorScheme.error)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            // Cancel: revert from profile
                            isEditing = false
                            error = null
                            name = profile?.name ?: user.name
                            phoneDigits = (profile?.phoneNumber ?: "").filter { it.isDigit() }.takeLast(10)
                            department = profile?.department ?: ""
                            year = profile?.year ?: ""
                            semester = profile?.semester ?: ""
                        },
                        modifier = Modifier.weight(1f),
                        enabled = !isSaving
                    ) {
                        Text("Cancel")
                    }

                    Button(
                        onClick = {
                            error = null
                            val canSave = if (isStudent) {
                                name.isNotBlank() &&
                                        phoneDigits.length == 10 &&
                                        department.isNotBlank() &&
                                        year.isNotBlank() &&
                                        semester.isNotBlank()
                            } else {
                                name.isNotBlank() &&
                                        phoneDigits.length == 10 &&
                                        department.isNotBlank()
                            }
                            if (!canSave) {
                                error = if (phoneDigits.length != 10) "Enter a valid 10-digit phone number." else "Please fill all required fields."
                                return@Button
                            }

                            val updated = UserProfile(
                                userId = user.id,
                                name = name.trim(),
                                email = user.email.trim(),
                                phoneNumber = "+91${phoneDigits.trim()}",
                                department = department.trim(),
                                year = if (isStudent) year.trim() else "",
                                semester = if (isStudent) semester.trim() else "",
                                role = profile?.role?.takeIf { it.isNotBlank() } ?: user.role
                            )

                            isSaving = true
                            scope.launch {
                                val result = UserProfileRepository.saveProfile(updated)
                                isSaving = false
                                if (result.isSuccess) {
                                    onProfileUpdated(updated)
                                    isEditing = false
                                } else {
                                    error = "Failed to update profile. Please try again."
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                        enabled = !isSaving
                    ) {
                        Text(if (isSaving) "Saving…" else "Save")
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Sign Out Button
            Button(
                onClick = onSignOut,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            ) {
                Text("Sign Out")
            }
        }
    }
}

@Composable
fun ProfileItem(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Divider(modifier = Modifier.padding(top = 8.dp))
    }
}