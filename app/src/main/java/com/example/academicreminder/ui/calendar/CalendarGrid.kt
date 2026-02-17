package com.example.academicreminder.ui.calendar

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.academicreminder.model.CalendarEvent
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.*

@Composable
fun CalendarGrid(
    events: List<CalendarEvent>,
    onDateSelected: (LocalDate) -> Unit,
    selectedDate: LocalDate? = null,
    modifier: Modifier = Modifier
) {
    var currentMonth by remember { mutableStateOf(YearMonth.now()) }
    var dragState by remember { mutableStateOf(0f) }
    var previousMonth by remember { mutableStateOf<YearMonth?>(null) }

    // Sync current month with selected date
    LaunchedEffect(selectedDate) {
        selectedDate?.let { date ->
            val dateMonth = YearMonth.from(date)
            if (dateMonth != currentMonth) {
                previousMonth = currentMonth
                currentMonth = dateMonth
            }
        }
    }

    // Handle month change based on drag
    LaunchedEffect(dragState) {
        if (dragState != 0f) {
            previousMonth = currentMonth
            currentMonth = if (dragState > 0) {
                currentMonth.plusMonths(1)
            } else {
                currentMonth.minusMonths(1)
            }
            dragState = 0f
        }
    }

    val monthFormatter = DateTimeFormatter.ofPattern("yyyy MMM", Locale.getDefault())

    val firstDayOfMonth = currentMonth.atDay(1)
    val firstDayOfWeek = firstDayOfMonth.dayOfWeek.value % 7 // Convert to Sunday = 0
    val daysInMonth = currentMonth.lengthOfMonth()

    // Get events for current month
    val monthEvents = events.filter { event ->
        try {
            val eventDate = LocalDate.parse(event.date)
            eventDate.year == currentMonth.year && eventDate.month == currentMonth.month
        } catch (e: Exception) {
            false
        }
    }

    // Group events by date
    val eventsByDate = monthEvents.groupBy { event ->
        try {
            LocalDate.parse(event.date)
        } catch (e: Exception) {
            null
        }
    }

    Column(modifier = modifier) {
        // Month header with navigation
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            var leftButtonScale by remember { mutableStateOf(1f) }
            var rightButtonScale by remember { mutableStateOf(1f) }
            
            IconButton(
                onClick = {
                    previousMonth = currentMonth
                    currentMonth = currentMonth.minusMonths(1)
                }
            ) {
                val scale by animateFloatAsState(
                    targetValue = leftButtonScale,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "leftButtonScale"
                )
                Icon(
                    Icons.Default.KeyboardArrowLeft,
                    contentDescription = "Previous month",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.scale(scale)
                )
            }

            AnimatedContent(
                targetState = currentMonth,
                transitionSpec = {
                    val isNext = previousMonth?.let { targetState.isAfter(it) } ?: false
                    if (isNext) {
                        slideInHorizontally(
                            initialOffsetX = { it },
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessLow
                            )
                        ) + fadeIn(
                            animationSpec = tween(300, easing = FastOutSlowInEasing)
                        ) togetherWith slideOutHorizontally(
                            targetOffsetX = { -it },
                            animationSpec = tween(250, easing = FastOutLinearInEasing)
                        ) + fadeOut(animationSpec = tween(200))
                    } else {
                        slideInHorizontally(
                            initialOffsetX = { -it },
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessLow
                            )
                        ) + fadeIn(
                            animationSpec = tween(300, easing = FastOutSlowInEasing)
                        ) togetherWith slideOutHorizontally(
                            targetOffsetX = { it },
                            animationSpec = tween(250, easing = FastOutLinearInEasing)
                        ) + fadeOut(animationSpec = tween(200))
                    }.using(
                        SizeTransform(clip = false)
                    )
                },
                label = "monthTransition"
            ) { month ->
                Text(
                    text = month.format(monthFormatter),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            IconButton(
                onClick = {
                    previousMonth = currentMonth
                    currentMonth = currentMonth.plusMonths(1)
                }
            ) {
                val scale by animateFloatAsState(
                    targetValue = rightButtonScale,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "rightButtonScale"
                )
                Icon(
                    Icons.Default.KeyboardArrowRight,
                    contentDescription = "Next month",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.scale(scale)
                )
            }
        }

        // Days of week header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            val daysOfWeek = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
            daysOfWeek.forEach { day ->
                Text(
                    text = day,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 8.dp),
                    textAlign = TextAlign.Center
                )
            }
        }

        // Calendar grid with swipe gesture
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .pointerInput(Unit) {
                    var accumulatedDrag = 0f
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (accumulatedDrag > 150) {
                                // Swipe right - go to previous month
                                dragState = -1f
                            } else if (accumulatedDrag < -150) {
                                // Swipe left - go to next month
                                dragState = 1f
                            }
                            accumulatedDrag = 0f
                        }
                    ) { change, _ ->
                        accumulatedDrag += change.positionChange().x
                    }
                }
        ) {
            // Calendar rows
            var dayCounter = 1
            var row = 0

            while (dayCounter <= daysInMonth || row < 6) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    for (col in 0..6) {
                        val dayIndex = row * 7 + col
                        val isCurrentMonth = dayIndex >= firstDayOfWeek && dayCounter <= daysInMonth

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .padding(2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isCurrentMonth) {
                                val date = firstDayOfMonth.plusDays((dayCounter - 1).toLong())
                                val dateEvents = eventsByDate[date] ?: emptyList()
                                val isSelected = selectedDate == date
                                val isToday = date == LocalDate.now()

                                // Animate selection state
                                val scale by animateFloatAsState(
                                    targetValue = if (isSelected) 1.1f else 1f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMedium
                                    ),
                                    label = "dateScale"
                                )

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .scale(scale)
                                        .clip(CircleShape)
                                        .background(
                                            color = animateColorAsState(
                                                targetValue = when {
                                                    isSelected -> MaterialTheme.colorScheme.primaryContainer
                                                    isToday -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f)
                                                    else -> Color.Transparent
                                                },
                                                animationSpec = tween(300, easing = FastOutSlowInEasing),
                                                label = "dateBackground"
                                            ).value
                                        )
                                        .clickable {
                                            onDateSelected(date)
                                        }
                                        .padding(4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = dayCounter.toString(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                                        color = when {
                                            isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
                                            isToday -> MaterialTheme.colorScheme.primary
                                            date.dayOfWeek.value == 6 || date.dayOfWeek.value == 7 -> MaterialTheme.colorScheme.error
                                            else -> MaterialTheme.colorScheme.onSurface
                                        }
                                    )

                                    // Event indicators
                                    if (dateEvents.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Row(
                                            horizontalArrangement = Arrangement.Center,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            repeat(minOf(dateEvents.size, 3)) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(4.dp)
                                                        .clip(CircleShape)
                                                        .background(MaterialTheme.colorScheme.primary)
                                                )
                                            }
                                        }
                                    }
                                }

                                dayCounter++
                            } else {
                                // Empty cell for days outside current month
                                Spacer(modifier = Modifier)
                            }
                        }
                    }
                }
                row++
                if (dayCounter > daysInMonth && row >= 5) break
            }
        }
    }
}
