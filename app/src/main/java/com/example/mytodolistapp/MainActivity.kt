package com.example.mytodolistapp

import android.app.DatePickerDialog
import android.content.ContentValues
import android.content.Context
import androidx.compose.runtime.LaunchedEffect

import android.os.Bundle
import android.provider.CalendarContract
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.border
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mytodolistapp.ui.theme.MyTodoListAppTheme
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    private val manager = TaskListManager()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyTodoListAppTheme {
                TodoApp(manager)
            }
        }
    }
}

@Composable
fun TodoApp(manager: TaskListManager) {
    var selectedTab by remember { mutableStateOf(0) }
    var allTasks by remember { mutableStateOf(manager.getAllTasks()) }
    var doneTasks by remember { mutableStateOf(manager.getAllTasks().filter { it.isCompleted }) }
    var importantTasks by remember { mutableStateOf(manager.getAllTasks().filter { it.isImportant }) }
    var totalCount by remember { mutableStateOf(manager.getTotalCount()) }
    var completedCount by remember { mutableStateOf(manager.getCompletedCount()) }

    var refreshTrigger by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        try {
            val serverTasks = ApiFactory.apiService.loadAllTasks()
            manager.setAllTasks(serverTasks)
        } catch (e: Exception) {
            android.util.Log.e("NETWORK_ERROR", "Запрос не прошел", e)
        }
    }

    DisposableEffect(manager) {
        val listener = object : TaskListManager.TaskListChangeListener {
            override fun onTaskListChanged() {
                val all = manager.getAllTasks()
                allTasks = all
                doneTasks = all.filter { it.isCompleted }
                importantTasks = all.filter { it.isImportant }
                totalCount = manager.getTotalCount()
                completedCount = manager.getCompletedCount()
                refreshTrigger++
            }
        }
        manager.addChangeListener(listener)
        onDispose { manager.removeChangeListener(listener) }
    }
    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF2B2A4A)) {
                val items = listOf(
                    Triple(0, Icons.Default.List, "All"),
                    Triple(1, Icons.Default.Check, "Done"),
                    Triple(2, Icons.Default.Star, "Important"),
                    Triple(3, Icons.Default.DateRange, "Info")
                )
                items.forEach { (index, icon, label) ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(icon, label) },
                        label = { Text(label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = Color.White,
                            indicatorColor = Color(0xFF6C63FF),
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray
                        )
                    )
                }
            }
        },
        containerColor = Color.Transparent
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF2B2A4A), Color(0xFF4A3F6B))))
                .padding(padding)
        ) {
            if (selectedTab == 3) {
                StatsAndCalendarScreen(manager, totalCount, completedCount, refreshTrigger)
            } else {
                val listToShow = when (selectedTab) {
                    0 -> allTasks
                    1 -> doneTasks
                    else -> importantTasks
                }

                val headerTitle = when (selectedTab) {
                    0 -> "All Tasks"
                    1 -> "Completed"
                    else -> "Important"
                }

                Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    Text(text = headerTitle, style = MaterialTheme.typography.headlineMedium.copy(color = Color.White, fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.height(12.dp))

                    var inputText by remember { mutableStateOf("") }
                    var selectedDateForTask by remember { mutableStateOf<Long?>(null) }
                    val context = LocalContext.current

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            label = { Text(if(selectedDateForTask != null) "Task for date..." else "New Task", color = Color.White) },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                                focusedBorderColor = if(selectedDateForTask != null) Color(0xFF6C63FF) else Color.White,
                                unfocusedBorderColor = if(selectedDateForTask != null) Color(0xFF6C63FF) else Color.LightGray
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))

                        IconButton(onClick = {
                            val calendar = Calendar.getInstance()
                            DatePickerDialog(
                                context,
                                { _, year, month, day ->
                                    val cal = Calendar.getInstance()
                                    cal.set(year, month, day)
                                    selectedDateForTask = cal.timeInMillis
                                },
                                calendar.get(Calendar.YEAR),
                                calendar.get(Calendar.MONTH),
                                calendar.get(Calendar.DAY_OF_MONTH)
                            ).show()
                        }) {
                            Icon(
                                Icons.Default.DateRange,
                                contentDescription = "Pick Date",
                                tint = if (selectedDateForTask != null) Color(0xFFFFD54F) else Color.Gray
                            )
                        }

                        Button(
                            onClick = {
                                if (inputText.isNotBlank()) {
                                    if (selectedDateForTask != null) {
                                        manager.addTaskWithDate(inputText.trim(), selectedDateForTask!!)
                                        selectedDateForTask = null
                                    } else {
                                        manager.addTask(inputText.trim())
                                    }
                                    inputText = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6C63FF))
                        ) { Icon(Icons.Default.Add, "Add") }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (listToShow.isEmpty()) {
                        EmptyStateView(tabIndex = selectedTab)
                    } else {
                        Text("${listToShow.size} tasks", color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(bottom = 8.dp))
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(listToShow, key = { it.id }) { task ->
                                TaskCard(
                                    task = task,
                                    manager = manager,
                                    onToggleComplete = { manager.toggleTaskCompleted(task.id) },
                                    onToggleImportant = { manager.toggleTaskImportant(task.id) },
                                    onDelete = { manager.removeTask(task.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TaskCard(
    task: Task,
    manager: TaskListManager? = null,
    onToggleComplete: () -> Unit,
    onToggleImportant: () -> Unit,
    onDelete: () -> Unit
) {
    var localCompleted by remember(task.id) { mutableStateOf(task.isCompleted) }
    var localImportant by remember(task.id) { mutableStateOf(task.isImportant) }
    var localDeadline by remember(task.id, task.deadline) { mutableLongStateOf(task.deadline) }

    LaunchedEffect(task.isCompleted, task.isImportant, task.deadline) {
        localCompleted = task.isCompleted
        localImportant = task.isImportant
        localDeadline = task.deadline
    }

    val backgroundColor = if (localImportant) Color(0xFF3E2F5B) else Color(0xAA2F2857)
    val context = LocalContext.current

    Card(
        modifier = Modifier.fillMaxWidth().animateContentSize().graphicsLayer(alpha = if (localCompleted) 0.5f else 1f),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = localCompleted,
                onCheckedChange = {
                    localCompleted = it
                    onToggleComplete()
                }
            )

            Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                Text(
                    text = task.text,
                    color = Color.White,
                    textDecoration = if (localCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    fontSize = 16.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .clickable {
                            if (manager != null) {
                                val calendar = Calendar.getInstance()
                                if (localDeadline > 0) calendar.timeInMillis = localDeadline

                                DatePickerDialog(
                                    context,
                                    { _, year, month, day ->
                                        val cal = Calendar.getInstance()
                                        cal.set(year, month, day)
                                        val newDate = cal.timeInMillis

                                        localDeadline = newDate
                                        manager.updateTaskDate(task.id, newDate)
                                    },
                                    calendar.get(Calendar.YEAR),
                                    calendar.get(Calendar.MONTH),
                                    calendar.get(Calendar.DAY_OF_MONTH)
                                ).show()
                            }
                        }
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Icon(Icons.Default.DateRange, null, tint = Color(0xFF6C63FF), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    val dateText = if (localDeadline > 0) {
                        SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(localDeadline))
                    } else {
                        "Set date"
                    }
                    Text(text = dateText, color = Color.LightGray, fontSize = 12.sp)
                }
            }

            IconButton(onClick = {
                localImportant = !localImportant
                onToggleImportant()
            }) {
                Icon(Icons.Default.Star, null, tint = if (localImportant) Color(0xFFFFD54F) else Color.Gray)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, null, tint = Color(0xFFFF6B6B))
            }
        }
    }
}

@Composable
fun StatsAndCalendarScreen(manager: TaskListManager, totalCount: Int, completedCount: Int, refreshTrigger: Int) {
    val pendingCount = totalCount - completedCount
    val scrollState = rememberScrollState()
    var selectedDateMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    var tasksForDate by remember { mutableStateOf(manager.getTasksForDate(selectedDateMillis)) }

    LaunchedEffect(manager, selectedDateMillis, refreshTrigger) {
        tasksForDate = manager.getTasksForDate(selectedDateMillis)
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(scrollState)) {
        Text("Statistics", style = MaterialTheme.typography.headlineMedium.copy(color = Color.White, fontWeight = FontWeight.Bold))
        Spacer(modifier = Modifier.height(16.dp))

        Card(colors = CardDefaults.cardColors(containerColor = Color(0x552F2857)), modifier = Modifier.fillMaxWidth().height(180.dp)) {
            Row(modifier = Modifier.fillMaxSize().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly) {
                PieChart(completed = completedCount, pending = pendingCount, modifier = Modifier.size(120.dp))
                Column {
                    Text("Total: $totalCount", color = Color.White)
                    Text("Done: $completedCount", color = Color(0xFF8BC34A), fontWeight = FontWeight.Bold)
                    Text("Pending: $pendingCount", color = Color(0xFFFFB74D), fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text("Weekly Completion", style = MaterialTheme.typography.headlineSmall.copy(color = Color.White, fontWeight = FontWeight.Bold))
        Spacer(modifier = Modifier.height(8.dp))

        WeeklyStatsBarChart(manager, selectedDateMillis, refreshTrigger)

        Spacer(modifier = Modifier.height(24.dp))
        Text("Calendar", style = MaterialTheme.typography.headlineMedium.copy(color = Color.White, fontWeight = FontWeight.Bold))
        Spacer(modifier = Modifier.height(8.dp))

        CalendarView(selectedDate = selectedDateMillis, onDateSelected = { selectedDateMillis = it })

        Spacer(modifier = Modifier.height(16.dp))
        val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.US)
        Text(text = "Tasks for ${dateFormat.format(Date(selectedDateMillis))}:", color = Color.White, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(8.dp))
        var newTaskText by remember { mutableStateOf("") }
        Row {
            OutlinedTextField(value = newTaskText, onValueChange = { newTaskText = it }, placeholder = { Text("Task for this day", color = Color.Gray) }, modifier = Modifier.weight(1f), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, cursorColor = Color.White, focusedBorderColor = Color(0xFF6C63FF), unfocusedBorderColor = Color.Gray))
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = {
                if (newTaskText.isNotBlank()) {
                    manager.addTaskWithDate(newTaskText, selectedDateMillis)
                    newTaskText = ""
                    tasksForDate = manager.getTasksForDate(selectedDateMillis)
                }
            }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6C63FF))) {
                Icon(Icons.Default.Add, null)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        if (tasksForDate.isEmpty()) {
            Text("No tasks for this day", color = Color.Gray, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
        } else {
            tasksForDate.forEach { task ->
                TaskCardWithSync(task, manager)
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
        Spacer(modifier = Modifier.height(60.dp))
    }
}

@Composable
fun WeeklyStatsBarChart(manager: TaskListManager, selectedDate: Long, refreshTrigger: Int) {
    var weekOffset by remember { mutableStateOf(0) }

    LaunchedEffect(selectedDate) {
        weekOffset = 0
    }

    val weeklyData = remember(selectedDate, weekOffset, refreshTrigger) {
        val data = mutableListOf<Pair<String, Int>>()
        val cal = Calendar.getInstance().apply {
            timeInMillis = selectedDate
            firstDayOfWeek = Calendar.MONDAY
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            add(Calendar.WEEK_OF_YEAR, weekOffset)
        }

        val dayFormat = SimpleDateFormat("EE", Locale.US)
        for (i in 0 until 7) {
            data.add(dayFormat.format(cal.time) to manager.getCompletedCountForDate(cal.timeInMillis))
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        data
    }

    val weekTitle = remember(selectedDate, weekOffset) {
        val cal = Calendar.getInstance().apply {
            timeInMillis = selectedDate
            firstDayOfWeek = Calendar.MONDAY
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
            add(Calendar.WEEK_OF_YEAR, weekOffset)
        }
        val start = SimpleDateFormat("d MMM", Locale.US).format(cal.time)
        cal.add(Calendar.DAY_OF_YEAR, 6)
        "$start — ${SimpleDateFormat("d MMM", Locale.US).format(cal.time)}"
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1D36).copy(alpha = 0.8f)),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(width = 1.dp, color = Color.White.copy(alpha = 0.1f), shape = RoundedCornerShape(24.dp))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { weekOffset-- }, modifier = Modifier.background(Color.White.copy(alpha = 0.05f), CircleShape)) {
                    Icon(Icons.Default.ArrowBack, "Prev", tint = Color.White, modifier = Modifier.size(20.dp))
                }
                Text(weekTitle, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                IconButton(onClick = { weekOffset++ }, modifier = Modifier.background(Color.White.copy(alpha = 0.05f), CircleShape)) {
                    Icon(Icons.Default.ArrowForward, "Next", tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Box(modifier = Modifier.fillMaxWidth().height(180.dp)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val maxCount = weeklyData.maxOfOrNull { it.second } ?: 0
                    val safeMax = if (maxCount < 5) 5 else maxCount
                    val barWidth = size.width / 7
                    val paddingHorizontal = 25f

                    val gridLines = 3
                    for (i in 0..gridLines) {
                        val y = size.height - (i * (size.height / gridLines)) - 40f
                        if (y > 0) {
                            drawLine(
                                color = Color.White.copy(alpha = 0.05f),
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = 2f
                            )
                        }
                    }

                    weeklyData.forEachIndexed { index, (_, count) ->
                        val x = index * barWidth + paddingHorizontal
                        val barHeight = (count.toFloat() / safeMax.toFloat()) * (size.height - 60f)

                        val gradient = Brush.verticalGradient(
                            colors = listOf(Color(0xFF81FBB8), Color(0xFF28C76F))
                        )

                        if (count > 0) {
                            drawRoundRect(
                                brush = gradient,
                                topLeft = Offset(x, size.height - barHeight - 40f),
                                size = Size(barWidth - (paddingHorizontal * 2), barHeight),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(12f, 12f)
                            )

                            drawCircle(
                                color = Color(0xFF81FBB8),
                                radius = 4f,
                                center = Offset(x + (barWidth - (paddingHorizontal * 2)) / 2, size.height - barHeight - 55f)
                            )
                        } else {
                            drawRoundRect(
                                color = Color.White.copy(alpha = 0.03f),
                                topLeft = Offset(x, 0f),
                                size = Size(barWidth - (paddingHorizontal * 2), size.height - 40f),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(12f, 12f)
                            )
                        }
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                weeklyData.forEach { (day, count) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text(text = if (count > 0) count.toString() else "", color = Color(0xFF28C76F), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(day, color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

@Composable
fun TaskCardWithSync(task: Task, manager: TaskListManager) {
    var localCompleted by remember(task.id) { mutableStateOf(task.isCompleted) }
    var localDeadline by remember(task.id, task.deadline) { mutableLongStateOf(task.deadline) }

    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        if (it) addToDeviceCalendar(context, task)
    }

    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFF2F2857))) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = localCompleted,
                    onCheckedChange = {
                        localCompleted = it
                        manager.toggleTaskCompleted(task.id)
                    }
                )
                Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                    Text(task.text, color = Color.White, textDecoration = if (localCompleted) TextDecoration.LineThrough else null)

                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .clickable {
                                val calendar = Calendar.getInstance()
                                if (localDeadline > 0) calendar.timeInMillis = localDeadline
                                DatePickerDialog(
                                    context,
                                    { _, year, month, day ->
                                        val cal = Calendar.getInstance()
                                        cal.set(year, month, day)
                                        val newDate = cal.timeInMillis
                                        localDeadline = newDate
                                        manager.updateTaskDate(task.id, newDate)
                                    },
                                    calendar.get(Calendar.YEAR),
                                    calendar.get(Calendar.MONTH),
                                    calendar.get(Calendar.DAY_OF_MONTH)
                                ).show()
                            }
                            .padding(2.dp)
                    ) {
                        Icon(Icons.Default.DateRange, null, tint = Color(0xFF6C63FF), modifier = Modifier.size(12.dp))
                        Spacer(Modifier.width(4.dp))
                        val dText = if (localDeadline > 0) SimpleDateFormat("dd MMM", Locale.US).format(Date(localDeadline)) else "No date"
                        Text(dText, color = Color.Gray, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}
@Composable
fun CalendarView(selectedDate: Long, onDateSelected: (Long) -> Unit) {
    var currentDisplayMonth by remember {
        mutableStateOf(Calendar.getInstance().apply {
            timeInMillis = selectedDate
            set(Calendar.DAY_OF_MONTH, 1)
        })
    }
    val monthYearFormat = SimpleDateFormat("MMMM yyyy", Locale.US)
    val daysInMonth = currentDisplayMonth.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstDayOffset = (currentDisplayMonth.get(Calendar.DAY_OF_WEEK) - 2 + 7) % 7

    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1D36)), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = {
                    val newCal = (currentDisplayMonth.clone() as Calendar).apply { add(Calendar.MONTH, -1) }
                    currentDisplayMonth = newCal
                }) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) }
                Text(text = monthYearFormat.format(currentDisplayMonth.time), color = Color.White, fontWeight = FontWeight.Bold)
                IconButton(onClick = {
                    val newCal = (currentDisplayMonth.clone() as Calendar).apply { add(Calendar.MONTH, 1) }
                    currentDisplayMonth = newCal
                }) { Icon(Icons.Default.ArrowForward, null, tint = Color.White) }
            }
            Row(Modifier.fillMaxWidth()) {
                listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach {
                    Text(it, color = Color.Gray, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 12.sp)
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            val totalCells = daysInMonth + firstDayOffset
            val rows = (totalCells / 7) + if (totalCells % 7 > 0) 1 else 0
            for (row in 0 until rows) {
                Row(Modifier.fillMaxWidth()) {
                    for (col in 0 until 7) {
                        val index = row * 7 + col
                        val dayNum = index - firstDayOffset + 1
                        if (dayNum in 1..daysInMonth) {
                            val cellCal = (currentDisplayMonth.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, dayNum) }
                            val selectedCal = Calendar.getInstance().apply { timeInMillis = selectedDate }
                            val isSelected = cellCal.get(Calendar.YEAR) == selectedCal.get(Calendar.YEAR) &&
                                    cellCal.get(Calendar.DAY_OF_YEAR) == selectedCal.get(Calendar.DAY_OF_YEAR)
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.weight(1f).aspectRatio(1f).padding(2.dp).clip(CircleShape)
                                    .background(if (isSelected) Color(0xFF6C63FF) else Color.Transparent)
                                    .clickable { onDateSelected(cellCal.timeInMillis) }
                            ) { Text(text = dayNum.toString(), color = Color.White, fontSize = 14.sp) }
                        } else { Spacer(modifier = Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyStateView(tabIndex: Int) {
    val (icon, message) = when (tabIndex) {
        1 -> Icons.Default.CheckCircle to "No completed tasks yet."
        2 -> Icons.Default.Star to "No important tasks."
        else -> Icons.Default.List to "No tasks here."
    }
    Column(modifier = Modifier.fillMaxSize().padding(bottom = 50.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = Color(0xFF6C63FF).copy(alpha = 0.5f), modifier = Modifier.size(100.dp))
        Spacer(modifier = Modifier.height(16.dp))
        Text(message, color = Color.White.copy(alpha = 0.6f), textAlign = TextAlign.Center, fontSize = 18.sp)
    }
}

@Composable
fun PieChart(completed: Int, pending: Int, modifier: Modifier = Modifier) {
    val total = completed + pending
    val sweepAngle = if (total == 0) 0f else (completed.toFloat() / total.toFloat()) * 360f
    Canvas(modifier = modifier) {
        drawArc(Color(0xFFFFB74D), 0f, 360f, true)
        drawArc(Color(0xFF8BC34A), -90f, sweepAngle, true)
    }
}

fun addToDeviceCalendar(context: Context, task: Task) {
    try {
        val start = if (task.deadline > 0) task.deadline else System.currentTimeMillis()
        val values = ContentValues().apply {
            put(CalendarContract.Events.DTSTART, start); put(CalendarContract.Events.DTEND, start + 3600000)
            put(CalendarContract.Events.TITLE, task.text); put(CalendarContract.Events.CALENDAR_ID, 1)
            put(CalendarContract.Events.EVENT_TIMEZONE, TimeZone.getDefault().id)
        }
        context.contentResolver.insert(CalendarContract.Events.CONTENT_URI, values)
        Toast.makeText(context, "Added!", Toast.LENGTH_SHORT).show()
    } catch (e: Exception) { Toast.makeText(context, "Error", Toast.LENGTH_SHORT).show() }
}