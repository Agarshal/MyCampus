package com.example.academicreminder.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.academicreminder.model.User
import com.example.academicreminder.model.UserProfile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSetupScreen(
    user: User,
    isSaving: Boolean,
    errorMessage: String?,
    onSave: (UserProfile) -> Unit
) {
    var name by remember { mutableStateOf(user.name) }
    var phoneDigits by remember { mutableStateOf("") }
    var department by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }
    var semester by remember { mutableStateOf("") }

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

    var deptExpanded by remember { mutableStateOf(false) }
    var yearExpanded by remember { mutableStateOf(false) }
    var semExpanded by remember { mutableStateOf(false) }

    val isStudent = user.role == "student"

    val canSave = if (isStudent) {
        name.isNotBlank() &&
            user.email.isNotBlank() &&
            phoneDigits.isNotBlank() &&
            department.isNotBlank() &&
            year.isNotBlank() &&
            semester.isNotBlank()
    } else {
        name.isNotBlank() &&
            user.email.isNotBlank() &&
            phoneDigits.isNotBlank() &&
            department.isNotBlank()
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Complete your profile") }) }
    ) { paddingValues: PaddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(20.dp),
            verticalArrangement = Arrangement.Top
        ) {
            Spacer(modifier = Modifier.height(8.dp))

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
                onValueChange = { input ->
                    // keep only digits
                    phoneDigits = input.filter { it.isDigit() }
                },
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
                    trailingIcon = { Icon(Icons.Filled.ArrowDropDown, contentDescription = "Open") }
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
            Spacer(modifier = Modifier.height(12.dp))

            if (isStudent) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = year,
                        onValueChange = {},
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Year") },
                        readOnly = true,
                        singleLine = true,
                        trailingIcon = { Icon(Icons.Filled.ArrowDropDown, contentDescription = "Open") }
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
                        trailingIcon = { Icon(Icons.Filled.ArrowDropDown, contentDescription = "Open") }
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

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    errorMessage,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = {
                    val normalizedPhone =
                        if (phoneDigits.startsWith("91") && phoneDigits.length > 10) {
                            "+$phoneDigits"
                        } else {
                            "+91$phoneDigits"
                        }
                    onSave(
                        UserProfile(
                            userId = user.id,
                            name = name.trim(),
                            email = user.email.trim(),
                            phoneNumber = normalizedPhone,
                            department = department.trim(),
                            year = if (isStudent) year.trim() else "",
                            semester = if (isStudent) semester.trim() else "",
                            role = user.role
                        )
                    )
                },
                enabled = canSave && !isSaving,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isSaving) "Saving…" else "Continue")
            }
        }
    }
}

