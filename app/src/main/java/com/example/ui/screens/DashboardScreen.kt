package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AttendanceSession
import com.example.data.model.Teacher
import com.example.ui.theme.*
import com.example.ui.viewmodel.AttendFloViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: AttendFloViewModel,
    modifier: Modifier = Modifier
) {
    val teachers by viewModel.allTeachers.collectAsStateWithLifecycle()
    val activeTeacher by viewModel.activeTeacher.collectAsStateWithLifecycle()
    val activeSessions by viewModel.activeSessions.collectAsStateWithLifecycle()
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val currentYear by viewModel.currentYear.collectAsStateWithLifecycle()
    val currentMonth by viewModel.currentMonth.collectAsStateWithLifecycle()

    var showAddTeacherDialog by remember { mutableStateOf(false) }
    var showConfirmDeleteDialog by remember { mutableStateOf<Teacher?>(null) }
    var showConfirmClearDialog by remember { mutableStateOf(false) }
    var showOptionsMenu by remember { mutableStateOf(false) }
    var showEditTeacherDialog by remember { mutableStateOf(false) }

    val todayStr = AttendFloViewModel.getTodayDateString()
    val isTodayLogged = activeSessions.any { it.date == todayStr }

    // Resolve active teacher's theme color
    val teacherColorHex = activeTeacher?.colorHex ?: "#6750A4"
    val teacherColor = remember(teacherColorHex) {
        try {
            Color(android.graphics.Color.parseColor(teacherColorHex))
        } catch (e: Exception) {
            MinPrimary
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "STUDENT PORTAL",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 1.5.sp,
                            color = teacherColor
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${getMonthName(currentMonth)} $currentYear",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                },
                actions = {
                    activeTeacher?.let { teacher ->
                        Box {
                            IconButton(
                                onClick = { showOptionsMenu = true },
                                modifier = Modifier.testTag("more_options_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "More options",
                                    tint = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            DropdownMenu(
                                expanded = showOptionsMenu,
                                onDismissRequest = { showOptionsMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Edit Teacher Details") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    },
                                    onClick = {
                                        showOptionsMenu = false
                                        showEditTeacherDialog = true
                                    },
                                    modifier = Modifier.testTag("edit_teacher_menu_button")
                                )
                                DropdownMenuItem(
                                    text = { Text("Reset Logs for ${teacher.name}") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    },
                                    onClick = {
                                        showOptionsMenu = false
                                        showConfirmClearDialog = true
                                    },
                                    modifier = Modifier.testTag("clear_logs_button")
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            // Horizontal list of teachers (calendars)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "My Calendars",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )
                    
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(teachers) { teacher ->
                            val isSelected = activeTeacher?.id == teacher.id
                            val capsuleColor = remember(teacher.colorHex) {
                                try {
                                    Color(android.graphics.Color.parseColor(teacher.colorHex))
                                } catch (e: Exception) {
                                    MinPrimary
                                }
                            }
                            
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(
                                        if (isSelected) capsuleColor.copy(alpha = 0.15f)
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                    )
                                    .border(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) capsuleColor else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(20.dp)
                                    )
                                    .clickable { viewModel.selectTeacher(teacher.id) }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                                    .testTag("teacher_capsule_${teacher.id}"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(capsuleColor)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = teacher.name,
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                                    )
                                    if (teacher.subject.isNotEmpty()) {
                                        Text(
                                            text = teacher.subject,
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                                        )
                                    }
                                }
                                if (teachers.size > 1) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Delete Calendar",
                                        tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f),
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clickable { showConfirmDeleteDialog = teacher }
                                    )
                                }
                            }
                        }

                        // Add teacher action pill
                        item {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                                    .border(
                                        1.dp,
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                        RoundedCornerShape(20.dp)
                                    )
                                    .clickable { showAddTeacherDialog = true }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                                    .testTag("add_teacher_button"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Add Teacher",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Add Teacher",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            // Central Simple Statistics Bubble
            item {
                activeTeacher?.let { teacher ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        TeacherStatsBubble(
                            teacher = teacher,
                            sessions = activeSessions,
                            themeColor = teacherColor
                        )
                    }
                }
            }

            // Payment Reminder Card
            item {
                activeTeacher?.let { teacher ->
                    val unpaidSessionsCount = activeSessions.count { !it.isPaid }
                    val isCycleReached = activeSessions.size > 0 && activeSessions.size % 12 == 0
                    val shouldShowReminder = (isCycleReached && unpaidSessionsCount > 0) || (unpaidSessionsCount >= 12)

                    AnimatedVisibility(visible = shouldShowReminder) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    2.dp,
                                    MaterialTheme.colorScheme.error.copy(alpha = 0.5f),
                                    RoundedCornerShape(20.dp)
                                ),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f)
                            ),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = "Payment Reminder",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                    Text(
                                        text = "Payment Reminder!",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }

                                val amountDue = unpaidSessionsCount * teacher.ratePerSession
                                Text(
                                    text = "You have completed a cycle of 12 classes with ${teacher.name}. " +
                                           "Currently, there are $unpaidSessionsCount unpaid class(es) totaling $${String.format("%,.0f", amountDue)}. " +
                                           "Please pay your teacher to clear the balance.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Button(
                                    onClick = { viewModel.markAllUnpaidAsPaid() },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = teacherColor,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("mark_cycle_paid_button"),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Mark Cycle ($unpaidSessionsCount Classes) as Paid",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Quick Log Button
            item {
                val buttonColor by animateColorAsState(
                    targetValue = if (isTodayLogged) MaterialTheme.colorScheme.secondaryContainer else teacherColor,
                    label = "buttonColor"
                )
                val textColor by animateColorAsState(
                    targetValue = if (isTodayLogged) MaterialTheme.colorScheme.onSecondaryContainer else Color.White,
                    label = "textColor"
                )

                Button(
                    onClick = { viewModel.toggleAttendance(todayStr) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = buttonColor,
                        contentColor = textColor
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("quick_log_button"),
                    shape = RoundedCornerShape(16.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (isTodayLogged) Icons.Default.CheckCircle else Icons.Default.AddTask,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isTodayLogged) "Today's Attendance Logged ✓" else "Log Today's Class",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }

            // Minimal Monthly Calendar Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                            RoundedCornerShape(24.dp)
                        ),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        CalendarHeader(
                            year = currentYear,
                            month = currentMonth,
                            onPrev = { viewModel.prevMonth() },
                            onNext = { viewModel.nextMonth() }
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        CalendarGrid(
                            year = currentYear,
                            month = currentMonth,
                            activeSessions = activeSessions,
                            selectedDate = selectedDate,
                            onDateSelect = { viewModel.selectDate(it) },
                            activeColor = teacherColor
                        )
                    }
                }
            }

            // Selected Date Panel
            item {
                AnimatedVisibility(visible = selectedDate.isNotEmpty()) {
                    SelectedDatePanel(
                        dateStr = selectedDate,
                        sessions = activeSessions,
                        activeColor = teacherColor,
                        onToggleAttendance = { viewModel.toggleAttendance(selectedDate) },
                        onUpdateSessionDetails = { notes, rate ->
                            viewModel.updateSessionDetails(selectedDate, notes, rate)
                        }
                    )
                }
            }

            // Ledger / Tuition Calculator details
            item {
                activeTeacher?.let { teacher ->
                    LedgerOverviewCard(
                        teacher = teacher,
                        sessions = activeSessions,
                        themeColor = teacherColor,
                        onTogglePaid = { viewModel.toggleSessionPaid(it) },
                        onSessionClick = { session ->
                            viewModel.selectDateAndNavigate(session.date)
                        }
                    )
                }
            }
        }
    }

    // Add Teacher Dialog
    if (showAddTeacherDialog) {
        AddTeacherDialog(
            onDismiss = { showAddTeacherDialog = false },
            onConfirm = { name, subject, rate, colorHex ->
                viewModel.addTeacher(name, subject, rate, colorHex)
                showAddTeacherDialog = false
            }
        )
    }

    // Edit Teacher Dialog
    if (showEditTeacherDialog) {
        activeTeacher?.let { teacher ->
            EditTeacherDialog(
                teacher = teacher,
                onDismiss = { showEditTeacherDialog = false },
                onConfirm = { name, subject, rate, colorHex ->
                    viewModel.updateTeacher(teacher.id, name, subject, rate, colorHex)
                    showEditTeacherDialog = false
                }
            )
        }
    }

    // Delete Teacher Confirmation Dialog
    showConfirmDeleteDialog?.let { teacher ->
        AlertDialog(
            onDismissRequest = { showConfirmDeleteDialog = null },
            title = { Text("Delete Calendar?") },
            text = { Text("Are you sure you want to delete the calendar for ${teacher.name}? All attendance sessions logged for this teacher will be permanently deleted.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = {
                        viewModel.deleteTeacher(teacher)
                        showConfirmDeleteDialog = null
                    }
                ) {
                    Text("Delete", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDeleteDialog = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Reset Logs Confirmation Dialog
    if (showConfirmClearDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmClearDialog = false },
            title = { Text("Reset Logs?") },
            text = { Text("Do you want to delete all attendance logs for ${activeTeacher?.name}? This cannot be undone.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = {
                        viewModel.clearAllSessionsForActiveTeacher()
                        showConfirmClearDialog = false
                    }
                ) {
                    Text("Reset", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmClearDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun TeacherStatsBubble(
    teacher: Teacher,
    sessions: List<AttendanceSession>,
    themeColor: Color
) {
    val sessionsCount = sessions.size
    val currentCycleProgress = if (sessionsCount == 0) 0 else if (sessionsCount % 12 == 0) 12 else (sessionsCount % 12)
    val isCycleComplete = sessionsCount > 0 && sessionsCount % 12 == 0

    Box(
        modifier = Modifier
            .size(240.dp),
        contentAlignment = Alignment.Center
    ) {
        val trackColor = themeColor.copy(alpha = 0.12f)

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp)
        ) {
            // Draw clean circle track
            drawCircle(
                color = trackColor,
                style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
            )

            // Dynamic progress arc (shows nice visual sweep based on session count up to some standard, say 12 classes)
            val limit = 12f
            val rawProgress = (currentCycleProgress.toFloat() / limit).coerceIn(0f, 1f)
            drawArc(
                color = if (isCycleComplete) themeColor else themeColor.copy(alpha = 0.8f),
                startAngle = -90f,
                sweepAngle = rawProgress * 360f,
                useCenter = false,
                style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(32.dp)
        ) {
            Text(
                text = "Total Classes",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            )

            Text(
                text = String.format("%02d", sessionsCount),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 64.sp,
                    fontWeight = FontWeight.Light
                ),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(vertical = 2.dp)
            )

            Text(
                text = "${teacher.name}",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = themeColor
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = if (isCycleComplete) "🎉 Cycle Complete!" else "Cycle: $currentCycleProgress/12",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = if (isCycleComplete) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                )
            )
        }
    }
}

@Composable
fun CalendarHeader(
    year: Int,
    month: Int,
    onPrev: () -> Unit,
    onNext: () -> Unit
) {
    val monthName = getMonthName(month)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = monthName,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "$year",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
            )
        }

        Row {
            IconButton(
                onClick = onPrev,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f))
                    .testTag("prev_month_button")
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronLeft,
                    contentDescription = "Previous Month",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = onNext,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f))
                    .testTag("next_month_button")
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Next Month",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun CalendarGrid(
    year: Int,
    month: Int,
    activeSessions: List<AttendanceSession>,
    selectedDate: String,
    onDateSelect: (String) -> Unit,
    activeColor: Color
) {
    val weekDays = listOf("Su", "Mo", "Tu", "We", "Th", "Fr", "Sa")

    val cal = GregorianCalendar(year, month - 1, 1)
    val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
    val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val leadingSpaces = firstDayOfWeek - 1

    Column {
        Row(modifier = Modifier.fillMaxWidth()) {
            weekDays.forEach { day ->
                Text(
                    text = day,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        var currentDay = 1
        val totalCells = leadingSpaces + maxDays
        val rows = (totalCells + 6) / 7

        for (r in 0 until rows) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (c in 0..6) {
                    val cellIndex = r * 7 + c
                    if (cellIndex < leadingSpaces || currentDay > maxDays) {
                        Box(modifier = Modifier.weight(1f))
                    } else {
                        val dayVal = currentDay
                        val dateStr = String.format("%04d-%02d-%02d", year, month, dayVal)
                        val hasSession = activeSessions.any { s -> s.date == dateStr }
                        val isSelected = selectedDate == dateStr
                        
                        val todayStr = AttendFloViewModel.getTodayDateString()
                        val isToday = todayStr == dateStr

                        val cellBgColor by animateColorAsState(
                            targetValue = when {
                                hasSession -> activeColor
                                isToday -> activeColor.copy(alpha = 0.2f)
                                else -> Color.Transparent
                            },
                            label = "cellBgColor"
                        )
                        val cellTextColor by animateColorAsState(
                            targetValue = when {
                                hasSession -> Color.White
                                isToday || isSelected -> activeColor
                                else -> MaterialTheme.colorScheme.onBackground
                            },
                            label = "cellTextColor"
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .padding(2.dp)
                                .clip(CircleShape)
                                .background(cellBgColor)
                                .border(
                                    width = if (isSelected) 2.dp else 0.dp,
                                    color = if (isSelected) activeColor else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { onDateSelect(dateStr) }
                                .testTag("date_cell_$dayVal"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "$dayVal",
                                    fontSize = 15.sp,
                                    fontWeight = if (hasSession || isToday || isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = cellTextColor
                                )
                                if (hasSession) {
                                    Box(
                                        modifier = Modifier
                                            .size(4.dp)
                                            .clip(CircleShape)
                                            .background(Color.White)
                                    )
                                }
                            }
                        }
                        currentDay++
                    }
                }
            }
        }
    }
}

@Composable
fun SelectedDatePanel(
    dateStr: String,
    sessions: List<AttendanceSession>,
    activeColor: Color,
    onToggleAttendance: () -> Unit,
    onUpdateSessionDetails: (String, Double) -> Unit
) {
    val session = sessions.find { it.date == dateStr }
    val hasSession = session != null
    var notesText by remember(dateStr, session?.notes) { mutableStateOf(session?.notes ?: "") }
    var rateText by remember(dateStr, session?.sessionValue) { mutableStateOf(session?.sessionValue?.toString() ?: "1000") }
    var isEditing by remember(dateStr) { mutableStateOf(false) }

    val formattedDate = formatDatePretty(dateStr)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                RoundedCornerShape(20.dp)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Today,
                        contentDescription = null,
                        tint = activeColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = formattedDate,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                Switch(
                    checked = hasSession,
                    onCheckedChange = { onToggleAttendance() },
                    modifier = Modifier.testTag("attendance_switch"),
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = activeColor,
                        checkedTrackColor = activeColor.copy(alpha = 0.5f)
                    )
                )
            }

            Text(
                text = if (hasSession) "Teacher came on this day." else "No attendance logged for this date.",
                style = MaterialTheme.typography.bodySmall,
                color = if (hasSession) activeColor else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
            )

            if (hasSession) {
                Divider(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f))

                if (isEditing) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = notesText,
                            onValueChange = { notesText = it },
                            label = { Text("Topics Covered / Notes") },
                            placeholder = { Text("e.g. Algebra Chapter 2, homework review...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("notes_input"),
                            shape = RoundedCornerShape(12.dp)
                        )

                        OutlinedTextField(
                            value = rateText,
                            onValueChange = { rateText = it },
                            label = { Text("Session Fee / Rate ($)") },
                            placeholder = { Text("e.g. 1000") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("rate_input"),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(onClick = { isEditing = false }) {
                                Text("Cancel")
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    val rateVal = rateText.toDoubleOrNull() ?: (session?.sessionValue ?: 1000.0)
                                    onUpdateSessionDetails(notesText, rateVal)
                                    isEditing = false
                                },
                                modifier = Modifier.testTag("save_notes_button")
                            ) {
                                Text("Save")
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isEditing = true }
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Topics Covered",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Rate: $${String.format("%,.0f", session?.sessionValue ?: 0.0)}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = activeColor
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = notesText.ifEmpty { "Tap to add description of what was taught..." },
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (notesText.isEmpty()) MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f) else MaterialTheme.colorScheme.onBackground,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        IconButton(
                            onClick = { isEditing = true },
                            modifier = Modifier.testTag("edit_notes_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Notes",
                                tint = activeColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LedgerOverviewCard(
    teacher: Teacher,
    sessions: List<AttendanceSession>,
    themeColor: Color,
    onTogglePaid: (AttendanceSession) -> Unit,
    onSessionClick: (AttendanceSession) -> Unit
) {
    val totalAmount = sessions.sumOf { it.sessionValue }
    val paidSessions = sessions.filter { it.isPaid }
    val paidCount = paidSessions.size
    val unpaidCount = sessions.size - paidCount
    val totalUnpaid = sessions.filter { !it.isPaid }.sumOf { it.sessionValue }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                themeColor.copy(alpha = 0.08f),
                RoundedCornerShape(24.dp)
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Tuition & Payment Ledger",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )

            // Dynamic Stats Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Total Due Card
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = themeColor.copy(alpha = 0.05f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Total Tracked",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                        Text(
                            text = "$${String.format("%,.0f", totalAmount)}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = themeColor
                        )
                    }
                }

                // Unpaid Due Card
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (totalUnpaid > 0) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.1f)
                        else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.2f)
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Unpaid Balance",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                        Text(
                            text = "$${String.format("%,.0f", totalUnpaid)}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (totalUnpaid > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Simple teacher rate detail
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Rate per class: $${String.format("%,.0f", teacher.ratePerSession)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
                Text(
                    text = "$paidCount Paid / $unpaidCount Unpaid",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }

            // Ledger List
            if (sessions.isNotEmpty()) {
                Divider(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f))
                Text(
                    text = "Dates Ledger (Tap to select & edit)",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
                )
                
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    sessions.reversed().take(10).forEach { session ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSessionClick(session) }
                                .background(
                                    if (session.isPaid) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.1f)
                                    else themeColor.copy(alpha = 0.02f),
                                    RoundedCornerShape(12.dp)
                                )
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = formatDatePretty(session.date),
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = "($${String.format("%,.0f", session.sessionValue)})",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = themeColor
                                    )
                                }
                                if (session.notes.isNotEmpty()) {
                                    Text(
                                        text = session.notes,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (session.isPaid) "PAID" else "UNPAID",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (session.isPaid) themeColor else MaterialTheme.colorScheme.error
                                )
                                Checkbox(
                                    checked = session.isPaid,
                                    onCheckedChange = { onTogglePaid(session) },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = themeColor
                                    ),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTeacherDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, Double, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var rateText by remember { mutableStateOf("1000") }
    
    // Theme selection presets
    val colors = listOf(
        Pair("Deep Purple", "#6750A4"),
        Pair("Teal Green", "#00796B"),
        Pair("Ocean Blue", "#1976D2"),
        Pair("Sunset Coral", "#D84315"),
        Pair("Forest Green", "#2E7D32")
    )
    var selectedColorIndex by remember { mutableStateOf(0) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Add New Teacher",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Teacher's Name (e.g. Mr. Smith)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("teacher_name_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Subject / Class Name (e.g. Math)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("teacher_subject_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = rateText,
                    onValueChange = { rateText = it },
                    label = { Text("Rate per class ($)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("teacher_rate_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Choose Theme Color",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )
                    
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        colors.forEachIndexed { index, pair ->
                            val hex = pair.second
                            val color = remember(hex) { Color(android.graphics.Color.parseColor(hex)) }
                            val isSelected = selectedColorIndex == index
                            
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(
                                        width = if (isSelected) 3.dp else 0.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.onBackground else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { selectedColorIndex = index },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.isNotBlank()) {
                                val rate = rateText.toDoubleOrNull() ?: 1000.0
                                val chosenColorHex = colors[selectedColorIndex].second
                                onConfirm(name, subject, rate, chosenColorHex)
                            }
                        },
                        enabled = name.isNotBlank(),
                        modifier = Modifier.testTag("confirm_add_teacher_button")
                    ) {
                        Text("Create")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTeacherDialog(
    teacher: Teacher,
    onDismiss: () -> Unit,
    onConfirm: (String, String, Double, String) -> Unit
) {
    var name by remember(teacher) { mutableStateOf(teacher.name) }
    var subject by remember(teacher) { mutableStateOf(teacher.subject) }
    var rateText by remember(teacher) { mutableStateOf(teacher.ratePerSession.toString()) }
    
    // Theme selection presets
    val colors = listOf(
        Pair("Deep Purple", "#6750A4"),
        Pair("Teal Green", "#00796B"),
        Pair("Ocean Blue", "#1976D2"),
        Pair("Sunset Coral", "#D84315"),
        Pair("Forest Green", "#2E7D32")
    )
    
    var selectedColorIndex by remember(teacher) {
        val index = colors.indexOfFirst { it.second.lowercase() == teacher.colorHex.lowercase() }
        mutableStateOf(if (index != -1) index else 0)
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Edit Teacher Details",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Teacher's Name (e.g. Mr. Smith)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_teacher_name_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Subject / Class Name (e.g. Math)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_teacher_subject_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = rateText,
                    onValueChange = { rateText = it },
                    label = { Text("Rate per class ($)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_teacher_rate_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Choose Theme Color",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )
                    
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        colors.forEachIndexed { index, pair ->
                            val hex = pair.second
                            val color = remember(hex) { Color(android.graphics.Color.parseColor(hex)) }
                            val isSelected = selectedColorIndex == index
                            
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(
                                        width = if (isSelected) 3.dp else 0.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.onBackground else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { selectedColorIndex = index },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.isNotBlank()) {
                                val rate = rateText.toDoubleOrNull() ?: teacher.ratePerSession
                                val chosenColorHex = colors[selectedColorIndex].second
                                onConfirm(name, subject, rate, chosenColorHex)
                            }
                        },
                        enabled = name.isNotBlank(),
                        modifier = Modifier.testTag("confirm_edit_teacher_button")
                    ) {
                        Text("Save")
                    }
                }
            }
        }
    }
}

// Helpers
fun getMonthName(month: Int): String {
    val cal = Calendar.getInstance()
    cal.set(Calendar.MONTH, month - 1)
    val sdf = SimpleDateFormat("MMMM", Locale.getDefault())
    return sdf.format(cal.time)
}

fun formatDatePretty(dateStr: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val date = inputFormat.parse(dateStr) ?: return dateStr
        val outputFormat = SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault())
        outputFormat.format(date)
    } catch (e: Exception) {
        dateStr
    }
}
