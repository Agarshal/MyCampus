package com.example.academicreminder.ui.calendar
import androidx.compose.foundation.background
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.activity.compose.BackHandler
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.academicreminder.model.CalendarEvent
import com.example.academicreminder.notifications.AlarmNotificationScheduler
import com.example.academicreminder.ui.admin.AdminAddEventScreen
import com.example.academicreminder.viewmodel.CalendarViewModel
import com.example.academicreminder.viewmodel.CalendarViewModelFactory
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun CalendarScreen(
    role: String,
    onProfileClick: () -> Unit
) {

    val vm: CalendarViewModel = viewModel(
        factory = CalendarViewModelFactory(role)
    )

    val allEvents by vm.events.collectAsState()
    val error by vm.error.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }
    var showAddEventScreen by remember { mutableStateOf(false) }
    var expandedDate by remember { mutableStateOf<LocalDate?>(null) }
    var dragOffset by remember { mutableStateOf(0f) }

    // Filter events based on role visibility
    val filteredEvents by remember(allEvents, role) {
        val normalizedRole = role.lowercase()
        val effectiveRoles = when (normalizedRole) {
            "admin" -> listOf("student", "faculty", "admin")
            else -> listOf(normalizedRole)
        }
        mutableStateOf(
            allEvents.filter { event ->
                if (event.visibleTo.isEmpty()) {
                    true
                } else {
                    event.visibleTo.any { visRole ->
                        effectiveRoles.any { eff -> visRole.equals(eff, ignoreCase = true) }
                    }
                }
            }
        )
    }

    // Reschedule alarms when events are loaded or updated
    LaunchedEffect(filteredEvents) {
        if (filteredEvents.isNotEmpty()) {
            AlarmNotificationScheduler.rescheduleAllReminders(context, filteredEvents)
        }
    }

    // Get events for selected date
    val selectedDateEvents = remember(selectedDate, filteredEvents) {
        selectedDate?.let { date ->
            filteredEvents.filter { event ->
                try {
                    LocalDate.parse(event.date) == date
                } catch (e: Exception) {
                    false
                }
            }
        } ?: emptyList()
    }

    // Get upcoming events (next 7 days)
    val upcomingEvents = remember(filteredEvents) {
        val today = LocalDate.now()
        filteredEvents.filter { event ->
            try {
                val eventDate = LocalDate.parse(event.date)
                eventDate.isAfter(today) || eventDate.isEqual(today)
            } catch (e: Exception) {
                false
            }
        }.sortedBy { event ->
            try {
                LocalDate.parse(event.date)
            } catch (e: Exception) {
                LocalDate.MAX
            }
        }.take(10)
    }

    val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.getDefault())

    if (showAddEventScreen) {
        BackHandler { showAddEventScreen = false }
        AdminAddEventScreen(
            onEventSaved = {
                showAddEventScreen = false
            }
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .pointerInput(Unit) {
                    detectVerticalDragGestures(
                        onDragEnd = {
                            if (dragOffset < -100 && selectedDate != null) {
                                expandedDate = if (expandedDate == selectedDate) null else selectedDate
                            }
                            dragOffset = 0f
                        }
                    ) { change, _ ->
                        dragOffset += change.positionChange().y
                    }
                }
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "MyCampus",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                   horizontalArrangement = Arrangement.spacedBy(8.dp) 
                ) {
                    if (role == "admin" || role == "faculty") {
                        FloatingActionButton(
                            onClick = { showAddEventScreen = true },
                            modifier = Modifier.size(40.dp),
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add Event")
                        }
                    }
                    
                    FloatingActionButton(
                        onClick = onProfileClick,
                        modifier = Modifier.size(40.dp),
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    ) {
                        Icon(Icons.Default.Person, contentDescription = "Profile")
                    }
                }
            }

            // Error display
            AnimatedVisibility(
                visible = error != null,
                enter = slideInVertically(
                    initialOffsetY = { -it },
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                ) + fadeIn(
                    animationSpec = tween(300, easing = FastOutSlowInEasing)
                ),
                exit = slideOutVertically(
                    targetOffsetY = { -it },
                    animationSpec = tween(200, easing = FastOutLinearInEasing)
                ) + fadeOut(animationSpec = tween(200))
            ) {
                error?.let { errorMsg ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = errorMsg,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            // Calendar Grid
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                CalendarGrid(
                    events = filteredEvents,
                    selectedDate = selectedDate,
                    onDateSelected = { date ->
                        selectedDate = date
                        expandedDate = if (expandedDate == date) null else date
                    },
                    modifier = Modifier.padding(16.dp)
                )
            }

            // Selected Date Events (Expandable)
            AnimatedVisibility(
                visible = expandedDate != null && selectedDateEvents.isNotEmpty(),
                enter = expandVertically(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    ),
                    expandFrom = Alignment.Top
                ) + fadeIn(
                    animationSpec = tween(
                        durationMillis = 300,
                        easing = FastOutSlowInEasing
                    )
                ),
                exit = shrinkVertically(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    shrinkTowards = Alignment.Top
                ) + fadeOut(
                    animationSpec = tween(
                        durationMillis = 200,
                        easing = FastOutLinearInEasing
                    )
                )
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Events on ${expandedDate?.format(dateFormatter)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        selectedDateEvents.forEachIndexed { index, event ->
                            AnimatedVisibility(
                                visible = true,
                                enter = slideInHorizontally(
                                    initialOffsetX = { -it },
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessLow
                                    )
                                ) + fadeIn(
                                    animationSpec = tween(
                                        durationMillis = 300,
                                        delayMillis = index * 80,
                                        easing = FastOutSlowInEasing
                                    )
                                ),
                                exit = slideOutHorizontally(
                                    targetOffsetX = { -it },
                                    animationSpec = tween(250, easing = FastOutLinearInEasing)
                                ) + fadeOut(animationSpec = tween(200))
                            ) {
                                EventCard(
                                    event = event,
                                    role = role,
                                    onMarkCompleted = { eventToUpdate ->
                                        scope.launch {
                                            val updatedEvent = eventToUpdate.copy(isCompleted = true)
                                            vm.updateEvent(updatedEvent)
                                            // Cancel alarms for completed event
                                            AlarmNotificationScheduler.cancelEventReminders(context, updatedEvent)
                                        }
                                    }
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }

            // Upcoming Events Section
            if (upcomingEvents.isNotEmpty()) {
                Text(
                    text = "Upcoming Events",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    itemsIndexed(
                        items = upcomingEvents,
                        key = { _, event -> event.id }
                    ) { index, event ->
                        AnimatedVisibility(
                            visible = true,
                            enter = slideInVertically(
                                initialOffsetY = { it },
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessLow
                                )
                            ) + fadeIn(
                                animationSpec = tween(
                                    durationMillis = 400,
                                    delayMillis = index * 50,
                                    easing = FastOutSlowInEasing
                                )
                            ),
                            exit = slideOutVertically(
                                targetOffsetY = { it },
                                animationSpec = tween(300, easing = FastOutLinearInEasing)
                            ) + fadeOut(animationSpec = tween(200))
                        ) {
                            EventCard(
                                event = event,
                                role = role,
                                onMarkCompleted = { eventToUpdate ->
                                    scope.launch {
                                        val updatedEvent = eventToUpdate.copy(isCompleted = true)
                                        vm.updateEvent(updatedEvent)
                                        // Cancel alarms for completed event
                                        AlarmNotificationScheduler.cancelEventReminders(context, updatedEvent)
                                    }
                                }
                            )
                        }
                    }
                }
            } else if (filteredEvents.isEmpty() && error == null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No upcoming events",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun EventCard(
    event: CalendarEvent,
    role: String = "student",
    onMarkCompleted: ((CalendarEvent) -> Unit)? = null
) {
    val displayDate = remember(event.date) {
        try {
            LocalDate.parse(event.date).format(DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.getDefault()))
        } catch (_: Exception) {
            event.date
        }
    }
    
    val isFaculty = role == "faculty" || role == "admin"
    val canMarkCompleted = isFaculty && event.visibleTo.contains("faculty") && !event.isCompleted
    
    // Animate card state changes
    val cardAlpha by animateFloatAsState(
        targetValue = if (event.isCompleted) 0.6f else 1f,
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "cardAlpha"
    )
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = cardAlpha),
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = animateDpAsState(
                targetValue = if (event.isCompleted) 0.dp else 1.dp,
                animationSpec = tween(300, easing = FastOutSlowInEasing),
                label = "elevation"
            ).value
        )
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                if (event.isCompleted) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Completed",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Completed",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = displayDate,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (event.description.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = event.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = event.category,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
                if (canMarkCompleted && onMarkCompleted != null) {
                    TextButton(
                        onClick = { onMarkCompleted(event) }
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Mark as Completed",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "Mark Completed",
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
