package com.codehelper.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject

private val Bg = Color(0xFF101116)
private val Panel = Color(0xFF1B1D26)
private val Accent = Color(0xFF8B78FF)
private val White = Color(0xFFF4F3FA)
private val Muted = Color(0xFF9A9AAA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = Bg,
                    surface = Panel,
                    primary = Accent
                )
            ) {
                CodeHelperApp()
            }
        }
    }
}

@Composable
fun CodeHelperApp() {
    var page by remember { mutableStateOf("Главная") }
    val pages = listOf("Главная", "AI Чат", "Редактор", "Инструменты", "Обучение", "Проекты", "Настройки")

    Scaffold(
        containerColor = Bg,
        bottomBar = {
            NavigationBar(containerColor = Panel) {
                val icons = listOf(
                    Icons.Default.Home,
                    Icons.Default.Chat,
                    Icons.Default.Code,
                    Icons.Default.Build,
                    Icons.Default.School,
                    Icons.Default.Folder,
                    Icons.Default.Settings
                )
                pages.forEachIndexed { index, name ->
                    NavigationBarItem(
                        selected = page == name,
                        onClick = { page = name },
                        icon = { Icon(icons[index], contentDescription = name) },
                        label = { Text(name, fontSize = 9.sp) }
                    )
                }
            }
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(18.dp)
        ) {
            when (page) {
                "Главная" -> HomeScreen { page = it }
                "AI Чат" -> ChatScreen()
                "Редактор" -> EditorScreen()
                "Инструменты" -> ToolsScreen { page = "AI Чат" }
                "Обучение" -> LearningScreen()
                "Проекты" -> ProjectsScreen()
                "Настройки" -> SettingsScreen()
            }
        }
    }
}

@Composable
fun Header(title: String, subtitle: String = "") {
    Text(title, color = White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
    if (subtitle.isNotEmpty()) {
        Spacer(Modifier.height(5.dp))
        Text(subtitle, color = Muted, fontSize = 14.sp)
    }
    Spacer(Modifier.height(20.dp))
}

@Composable
fun HomeScreen(open: (String) -> Unit) {
    Header("Code Helper", "Твой помощник в программировании")
    CardBlock {
        Text("👋 Привет, разработчик!", color = White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Text("Создавай проекты, изучай языки и исправляй ошибки.", color = Muted)
        Spacer(Modifier.height(12.dp))
        Button(onClick = { open("AI Чат") }, modifier = Modifier.fillMaxWidth()) {
            Text("Открыть AI помощника")
        }
    }
    Spacer(Modifier.height(16.dp))
    Text("Возможности", color = White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(10.dp))
    listOf(
        "AI Чат" to "Задавай вопросы о программировании",
        "Редактор" to "Пиши и копируй свой код",
        "Инструменты" to "Генерация и анализ кода",
        "Обучение" to "Изучай языки программирования",
        "Проекты" to "Сохраняй свои идеи и код"
    ).forEach { (name, desc) ->
        CardBlock(Modifier.fillMaxWidth().padding(bottom = 9.dp).clickable { open(name) }) {
            Text(name, color = White, fontWeight = FontWeight.Bold)
            Text(desc, color = Muted, fontSize = 13.sp)
        }
    }
}

@Composable
fun CardBlock(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(Modifier.padding(16.dp), content = content)
    }
}

@Composable
fun EditorScreen() {
    var language by remember { mutableStateOf("Kotlin") }
    var code by remember { mutableStateOf("// Напиши свой код здесь") }
    val context = androidx.compose.ui.platform.LocalContext.current
    Header("Редактор кода", "Пиши и копируй программы")
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }) { Text(language) }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            listOf("Python", "Java", "JavaScript", "HTML", "CSS", "C++", "Kotlin", "PHP", "C#").forEach {
                DropdownMenuItem(text = { Text(it) }, onClick = { language = it; expanded = false })
            }
        }
    }
    Spacer(Modifier.height(12.dp))
    OutlinedTextField(
        value = code,
        onValueChange = { code = it },
        modifier = Modifier.fillMaxWidth().weight(1f),
        label = { Text("Код") },
        minLines = 12
    )
    Button(
        onClick = {
            val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
            clipboard.setPrimaryClip(android.content.ClipData.newPlainText("code", code))
        },
        modifier = Modifier.fillMaxWidth()
    ) { Text("Копировать код") }
}

@Composable
fun ChatScreen() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("codehelper", 0) }
    var apiKey by remember { mutableStateOf(prefs.getString("key", "") ?: "") }
    var endpoint by remember { mutableStateOf(prefs.getString("endpoint", "https://api.openai.com/v1/chat/completions") ?: "") }
    var model by remember { mutableStateOf(prefs.getString("model", "gpt-4o-mini") ?: "") }
    var input by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf("Привет! Я помогу тебе с программированием. Введи API-ключ в настройках.") }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    Header("AI Помощник", "Объяснение, генерация и исправление кода")
    OutlinedTextField(value = apiKey, onValueChange = { apiKey = it }, label = { Text("API ключ") }, modifier = Modifier.fillMaxWidth())
    Spacer(Modifier.height(8.dp))
    CardBlock(Modifier.fillMaxWidth().weight(1f)) {
        LazyColumn { item { Text(answer, color = White) } }
    }
    Spacer(Modifier.height(8.dp))
    OutlinedTextField(
        value = input,
        onValueChange = { input = it },
        modifier = Modifier.fillMaxWidth(),
        label = { Text("Напиши вопрос...") }
    )
    Button(
        onClick = {
            if (input.isNotBlank() && apiKey.isNotBlank() && !loading) {
                val question = input
                input = ""
                loading = true
                scope.launch {
                    answer = withContext(Dispatchers.IO) {
                        try {
                            val conn = (URL(endpoint).openConnection() as HttpURLConnection)
                            conn.requestMethod = "POST"
                            conn.setRequestProperty("Content-Type", "application/json")
                            conn.setRequestProperty("Authorization", "Bearer $apiKey")
                            conn.doOutput = true
                            conn.connectTimeout = 15000
                            conn.readTimeout = 30000
                            val body = JSONObject().put("model", model)
                                .put("messages", org.json.JSONArray().put(JSONObject()
                                    .put("role", "user").put("content", question)))
                            conn.outputStream.use { it.write(body.toString().toByteArray()) }
                            val stream = if (conn.responseCode in 200..299) conn.inputStream else conn.errorStream
                            val result = stream.bufferedReader().use { it.readText() }
                            conn.disconnect()
                            val json = JSONObject(result)
                            if (json.has("error")) json.getJSONObject("error").optString("message", "Ошибка API")
                            else json.getJSONArray("choices").getJSONObject(0)
                                .getJSONObject("message").getString("content")
                        } catch (e: Exception) {
                            "Ошибка: ${e.message}"
                        }
                    }
                    loading = false
                }
            } else if (apiKey.isBlank()) {
                answer = "Сначала введи API-ключ. Его можно получить у выбранного AI-провайдера."
            }
        },
        enabled = !loading,
        modifier = Modifier.fillMaxWidth()
    ) { Text(if (loading) "Думаю..." else "Отправить") }
    Text("Ключ хранится локально на устройстве. Не передавай его другим.", color = Muted, fontSize = 11.sp)
}

@Composable
fun ToolsScreen(openChat: () -> Unit) {
    Header("Инструменты", "Быстрые задачи для разработчика")
    listOf(
        "Сгенерировать код",
        "Найти ошибку в коде",
        "Объяснить код простыми словами",
        "Оптимизировать программу",
        "Перевести код на Kotlin"
    ).forEach { tool ->
        CardBlock(Modifier.fillMaxWidth().padding(bottom = 10.dp).clickable { openChat() }) {
            Text(tool, color = White, fontWeight = FontWeight.Bold)
            Text("Открыть AI чат", color = Muted, fontSize = 12.sp)
        }
    }
}

@Composable
fun LearningScreen() {
    Header("Обучение", "Короткие заметки для начинающих")
    val lessons = listOf(
        "Python" to "print('Привет, мир!') — вывод текста на экран.",
        "HTML" to "<h1>Заголовок</h1> — главный заголовок страницы.",
        "CSS" to "color: red; — задаёт цвет текста.",
        "JavaScript" to "console.log('Hello'); — вывод в консоль.",
        "Kotlin" to "fun main() { println(\"Привет\") } — начало программы."
    )
    LazyColumn {
        items(lessons) { (name, description) ->
            CardBlock(Modifier.fillMaxWidth().padding(bottom = 9.dp)) {
                Text(name, color = Accent, fontWeight = FontWeight.Bold)
                Text(description, color = White)
            }
        }
    }
}

@Composable
fun ProjectsScreen() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("codehelper", 0) }
    var project by remember { mutableStateOf(prefs.getString("project", "") ?: "") }
    Header("Мои проекты", "Сохраняй свои идеи и фрагменты кода")
    OutlinedTextField(
        value = project,
        onValueChange = { project = it },
        modifier = Modifier.fillMaxWidth().weight(1f),
        label = { Text("Название и описание проекта") },
        minLines = 8
    )
    Button(onClick = { prefs.edit().putString("project", project).apply() }, modifier = Modifier.fillMaxWidth()) {
        Text("Сохранить проект")
    }
}

@Composable
fun SettingsScreen() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("codehelper", 0) }
    var endpoint by remember { mutableStateOf(prefs.getString("endpoint", "https://api.openai.com/v1/chat/completions") ?: "") }
    var model by remember { mutableStateOf(prefs.getString("model", "gpt-4o-mini") ?: "") }
    Header("Настройки", "Настрой подключение AI")
    OutlinedTextField(value = endpoint, onValueChange = { endpoint = it }, modifier = Modifier.fillMaxWidth(), label = { Text("API endpoint") })
    Spacer(Modifier.height(10.dp))
    OutlinedTextField(value = model, onValueChange = { model = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Модель") })
    Spacer(Modifier.height(15.dp))
    Button(onClick = {
        prefs.edit().putString("endpoint", endpoint).putString("model", model).apply()
    }, modifier = Modifier.fillMaxWidth()) { Text("Сохранить настройки") }
    Spacer(Modifier.height(20.dp))
    Text("Code Helper 1.0", color = Muted)
    Text("Для AI-чата нужен API-ключ совместимого провайдера.", color = Muted)
}