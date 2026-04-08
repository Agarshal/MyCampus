package com.example.academicreminder.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.academicreminder.data.EventRepository
import com.example.academicreminder.model.CalendarEvent
import com.example.academicreminder.notifications.AlarmNotificationScheduler
import com.example.academicreminder.ui.components.ErrorBanner
import com.example.academicreminder.ui.components.LoadingOverlay
import com.example.academicreminder.ui.components.SectionHeader
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun AdminAddEventScreen(
    onEventSaved: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("academic") }

    var studentVisible by remember { mutableStateOf(false) }
    var facultyVisible by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {

            Text(
                text = "Admin - Add Academic Event",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(10.dp))

            ErrorBanner(message = errorMessage)

            successMessage?.let { success ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    Text(
                        text = success,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    SectionHeader(title = "Event details")
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Event Title") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        label = { Text("Date (DD/MM/YYYY)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    SectionHeader(title = "Category")
                    val categories = listOf("holiday", "academic", "unit", "institute")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categories.forEach { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat.replaceFirstChar { it.uppercase() }) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    SectionHeader(title = "Visible to")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = studentVisible,
                            onClick = { studentVisible = !studentVisible },
                            label = { Text("Student") }
                        )
                        FilterChip(
                            selected = facultyVisible,
                            onClick = { facultyVisible = !facultyVisible },
                            label = { Text("Faculty") }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading && title.isNotBlank() && date.isNotBlank(),
                onClick = {
                    // Validate inputs
                    if (title.isBlank()) {
                        errorMessage = "Title is required"
                        return@Button
                    }
                    if (date.isBlank()) {
                        errorMessage = "Date is required"
                        return@Button
                    }

                    val normalizedDate = try {
                        val raw = date.trim()
                        if (raw.contains("/")) {
                            // user entered DD/MM/YYYY → store as yyyy-MM-dd
                            val parsed = LocalDate.parse(raw, DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                            parsed.format(DateTimeFormatter.ISO_LOCAL_DATE)
                        } else {
                            // allow ISO input too
                            val parsed = LocalDate.parse(raw, DateTimeFormatter.ISO_LOCAL_DATE)
                            parsed.format(DateTimeFormatter.ISO_LOCAL_DATE)
                        }
                    } catch (_: Exception) {
                        errorMessage = "Invalid date. Use DD/MM/YYYY (e.g., 29/01/2026)."
                        return@Button
                    }
                    if (!studentVisible && !facultyVisible) {
                        errorMessage = "Select at least one visibility option"
                        return@Button
                    }

                    val visibleTo = mutableListOf<String>()
                    if (studentVisible) visibleTo.add("student")
                    if (facultyVisible) visibleTo.add("faculty")

                    val event = CalendarEvent(
                        title = title.trim(),
                        description = description.trim(),
                        date = normalizedDate,
                        category = category,
                        visibleTo = visibleTo
                    )

                    isLoading = true
                    errorMessage = null
                    successMessage = null

                    scope.launch {
                        val result = EventRepository.addEvent(event)
                        isLoading = false

                        result.fold(
                            onSuccess = { eventId ->
                                // Schedule alarm notifications for the new event
                                val eventWithId = event.copy(id = eventId)
                                AlarmNotificationScheduler.scheduleEventReminders(context, eventWithId)

                                successMessage = "Event saved successfully! Reminders scheduled."
                                // Clear fields for bulk entry
                                title = ""
                                description = ""
                                date = ""
                                studentVisible = false
                                facultyVisible = false
                                onEventSaved()
                            },
                            onFailure = { exception ->
                                errorMessage = "Failed to save event: ${exception.message}"
                            }
                        )
                    }
                }
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Save Event")
                }
            }
        }

        LoadingOverlay(isLoading = isLoading)
    }
}
