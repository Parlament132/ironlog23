package ru.ironlog.app

import android.Manifest
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import ru.ironlog.app.data.*
import kotlinx.coroutines.launch
import java.time.LocalDate

private val Lime = Color(0xFFB6F23A)
private val Background = Color(0xFF101211)
private val Panel = Color(0xFF1B201D)

class MainActivity : ComponentActivity(), SensorEventListener {
    private lateinit var db: IronDatabase
    private lateinit var sensorManager: SensorManager
    private var stepsToday by mutableLongStateOf(0L)
    private var sensorMissing by mutableStateOf(false)
    private var activityItems by mutableStateOf<List<ActivityEntry>>(emptyList())
    private var exerciseItems by mutableStateOf<List<ExerciseTemplate>>(emptyList())
    private var selectedTab by mutableStateOf("Обзор")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = IronDatabase.get(this)
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        sensorMissing = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) == null
        lifecycleScope.launch {
            db.activityDao().observeAll().collect { activityItems = it }
        }
        lifecycleScope.launch {
            db.exerciseDao().observeTemplates().collect { exerciseItems = it }
        }
        setContent {
            val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
                if (granted) registerStepSensor()
            }
            LaunchedEffect(Unit) {
                if (android.os.Build.VERSION.SDK_INT < 29 || ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED) {
                    registerStepSensor()
                } else permissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
            }
            IronLogApp(
                tab = selectedTab,
                onTab = { selectedTab = it },
                steps = stepsToday,
                sensorMissing = sensorMissing,
                activities = activityItems,
                exercises = exerciseItems,
                onAddExercise = { name -> lifecycleScope.launch { db.exerciseDao().saveTemplate(ExerciseTemplate(name = name.trim())) } },
                onDeleteExercise = { item -> lifecycleScope.launch { db.exerciseDao().deleteTemplate(item) } },
                onSaveWalk = { kind -> lifecycleScope.launch { db.activityDao().insert(ActivityEntry(startedAt = System.currentTimeMillis(), durationSeconds = 0, kind = kind)) } },
                onDeleteActivity = { item -> lifecycleScope.launch { db.activityDao().delete(item) } }
            )
        }
    }

    private fun registerStepSensor() {
        val sensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        if (sensor == null) { sensorMissing = true; return }
        sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_NORMAL)
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type != Sensor.TYPE_STEP_COUNTER || event.values.isEmpty()) return
        val raw = event.values[0].toLong().coerceAtLeast(0)
        val prefs = getSharedPreferences("step_state", MODE_PRIVATE)
        val today = LocalDate.now().toString()
        val savedDay = prefs.getString("day", null)
        var baseline = prefs.getLong("baseline", -1L)
        if (savedDay != today || baseline < 0 || raw < baseline) {
            baseline = raw
            prefs.edit().putString("day", today).putLong("baseline", baseline).apply()
        }
        val count = (raw - baseline).coerceAtLeast(0)
        stepsToday = count
        lifecycleScope.launch { db.stepDao().put(StepDay(today, count, baseline, System.currentTimeMillis())) }
    }
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
    override fun onDestroy() { sensorManager.unregisterListener(this); super.onDestroy() }
}

@Composable
private fun IronLogApp(
    tab: String, onTab: (String) -> Unit, steps: Long, sensorMissing: Boolean,
    activities: List<ActivityEntry>, exercises: List<ExerciseTemplate>,
    onAddExercise: (String) -> Unit, onDeleteExercise: (ExerciseTemplate) -> Unit,
    onSaveWalk: (String) -> Unit, onDeleteActivity: (ActivityEntry) -> Unit
) {
    MaterialTheme(colorScheme = darkColorScheme(primary = Lime, background = Background, surface = Panel, onPrimary = Color.Black)) {
        Scaffold(containerColor = Background, bottomBar = {
            NavigationBar(containerColor = Panel) {
                listOf("Обзор", "История", "Упражнения", "Ещё").forEach { label ->
                    NavigationBarItem(selected = tab == label, onClick = { onTab(label) }, icon = {}, label = { Text(label) })
                }
            }
        }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp)) {
                Text("IRON LOG", color = Lime, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(top = 18.dp))
                Text("ТВОЯ РАБОТА. ТВОЙ ПРОГРЕСС.", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                Spacer(Modifier.height(20.dp))
                when (tab) {
                    "Обзор" -> Dashboard(steps, sensorMissing, activities.size, onSaveWalk)
                    "История" -> History(activities, onDeleteActivity)
                    "Упражнения" -> Exercises(exercises, onAddExercise, onDeleteExercise)
                    else -> MoreInfo()
                }
            }
        }
    }
}

@Composable private fun Dashboard(steps: Long, sensorMissing: Boolean, workoutCount: Int, onSave: (String) -> Unit) {
    Text("СЕГОДНЯ", color = Color.LightGray, style = MaterialTheme.typography.titleMedium)
    Spacer(Modifier.height(10.dp))
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp)) {
            Text("ШАГИ", color = Color.Gray)
            Text(if (sensorMissing) "—" else steps.toString(), color = Lime, style = MaterialTheme.typography.displayLarge)
            Text(if (sensorMissing) "На устройстве нет аппаратного шагомера" else "Данные аппаратного датчика", color = Color.Gray)
        }
    }
    Spacer(Modifier.height(14.dp))
    Card(colors = CardDefaults.cardColors(containerColor = Panel), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp)) {
            Text("ТРЕНИРОВКИ", color = Color.Gray)
            Text(workoutCount.toString(), color = Color.White, style = MaterialTheme.typography.headlineLarge)
            Text("Сохранённых записей", color = Color.Gray)
        }
    }
    Spacer(Modifier.height(18.dp))
    Text("БЫСТРАЯ ЗАПИСЬ", color = Color.LightGray)
    Spacer(Modifier.height(8.dp))
    listOf("Бег", "Кросс", "Ходьба", "Поход").forEach { kind ->
        OutlinedButton(onClick = { onSave(kind) }, modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) { Text("Добавить: $kind") }
    }
    Text("Быстрая запись сохраняет тип активности. Полноценный GPS-таймер ещё не подключён.", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
}

@Composable private fun History(items: List<ActivityEntry>, onDelete: (ActivityEntry) -> Unit) {
    Text("ИСТОРИЯ", color = Color.LightGray, style = MaterialTheme.typography.titleMedium)
    if (items.isEmpty()) Text("Записей пока нет", color = Color.Gray, modifier = Modifier.padding(top = 20.dp))
    LazyColumn { items(items, key = { it.id }) { item ->
        Card(colors = CardDefaults.cardColors(containerColor = Panel), modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) { Text(item.kind, color = Color.White); Text(java.text.DateFormat.getDateTimeInstance().format(java.util.Date(item.startedAt)), color = Color.Gray) }
                TextButton(onClick = { onDelete(item) }) { Text("Удалить", color = Lime) }
            }
        }
    } }
}

@Composable private fun Exercises(items: List<ExerciseTemplate>, onAdd: (String) -> Unit, onDelete: (ExerciseTemplate) -> Unit) {
    var showDialog by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    Row(verticalAlignment = Alignment.CenterVertically) { Text("УПРАЖНЕНИЯ", color = Color.LightGray, modifier = Modifier.weight(1f)); Button(onClick = { showDialog = true }) { Text("Добавить") } }
    if (items.isEmpty()) Text("Создайте первое упражнение", color = Color.Gray, modifier = Modifier.padding(top = 20.dp))
    LazyColumn { items(items, key = { it.id }) { item ->
        Card(colors = CardDefaults.cardColors(containerColor = Panel), modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) { Text(item.name, color = Color.White, modifier = Modifier.weight(1f)); TextButton(onClick = { onDelete(item) }) { Text("Удалить", color = Lime) } }
        }
    } }
    if (showDialog) AlertDialog(onDismissRequest = { showDialog = false }, title = { Text("Новое упражнение") }, text = { OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Название") }) }, confirmButton = { TextButton(onClick = { if (name.isNotBlank()) onAdd(name); name = ""; showDialog = false }) { Text("Сохранить") } }, dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Отмена") } })
}

@Composable private fun MoreInfo() {
    Text("РАЗДЕЛЫ", color = Color.LightGray, style = MaterialTheme.typography.titleMedium)
    listOf("Программы тренировок", "Напоминания", "Статистика", "Личные рекорды", "Резервная копия", "Настройки").forEach { label ->
        Card(colors = CardDefaults.cardColors(containerColor = Panel), modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)) { Text(label, color = Color.White, modifier = Modifier.padding(16.dp)) }
    }
    Text("Эти разделы обозначены в навигации, но пока не реализованы в данной сборке.", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
}
