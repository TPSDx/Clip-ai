package com.tpsd.clipai

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF090713)
private val Panel = Color(0xFF171126)
private val Purple = Color(0xFF9B5CFF)
private val Muted = Color(0xFFAAA2BC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ClipAiApp() }
    }
}

@Composable
private fun ClipAiApp() {
    var page by remember { mutableStateOf("Главная") }
    var selectedVideo by remember { mutableStateOf<String?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        uri?.let { selectedVideo = it.lastPathSegment ?: "Видео выбрано"; page = "Анализ" }
    }
    MaterialTheme(colorScheme = darkColorScheme(background = Bg, surface = Panel, primary = Purple, onBackground = Color.White, onSurface = Color.White)) {
        Row(Modifier.fillMaxSize().background(Bg)) {
            NavigationRail(containerColor = Color(0xFF0E0A19), header = {
                Text("C", color = Purple, fontSize = 25.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(vertical = 22.dp))
            }) {
                listOf("Главная" to Icons.Default.Home, "Проекты" to Icons.Default.Folder,
                    "Шаблоны" to Icons.Default.Dashboard, "Настройки" to Icons.Default.Settings).forEach { (name, icon) ->
                    NavigationRailItem(selected = page == name, onClick = { page = name }, icon = { Icon(icon, null) }, label = { Text(name, fontSize = 9.sp) })
                }
            }
            Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                Row(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("CLIP AI", color = Color.White, fontWeight = FontWeight.Black, fontSize = 23.sp)
                        Text("CREATE • CUT • SHARE", color = Muted, fontSize = 9.sp, letterSpacing = 2.sp)
                    }
                    Surface(color = Panel, shape = RoundedCornerShape(50)) {
                        Text("BETA  0.1", color = Purple, fontSize = 10.sp, modifier = Modifier.padding(10.dp))
                    }
                }
                when (page) {
                    "Главная" -> HomeScreen({ picker.launch(arrayOf("video/*")) }, { page = "Анализ" }, { page = "Проекты" })
                    "Анализ" -> AnalysisScreen(selectedVideo, { picker.launch(arrayOf("video/*")) }, { page = "Моменты" })
                    "Моменты" -> MomentsScreen { page = "Редактор" }
                    "Редактор" -> EditorScreen()
                    "Шаблоны" -> TemplatesScreen()
                    "Настройки" -> SettingsScreen()
                    "Проекты" -> ProjectsScreen(selectedVideo)
                    "Экспорт" -> ExportScreen()
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(onImport: () -> Unit, onAnalyze: () -> Unit, onProjects: () -> Unit) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Box(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF38205F), Color(0xFF171126))), RoundedCornerShape(24.dp)).padding(20.dp)) {
                Column {
                    Text("ТВОИ ЛУЧШИЕ МОМЕНТЫ", color = Color(0xFFD8B8FF), fontSize = 10.sp, letterSpacing = 1.5.sp)
                    Spacer(Modifier.height(9.dp))
                    Text("Превращай стримы\nв яркие клипы.", fontSize = 26.sp, lineHeight = 31.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = onImport, colors = ButtonDefaults.buttonColors(containerColor = Purple)) {
                        Icon(Icons.Default.Add, null); Spacer(Modifier.width(6.dp)); Text("Импортировать видео")
                    }
                }
            }
        }
        item { SectionTitle("Быстрый старт") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ActionTile("Анализ VOD", "Найти интересные моменты", Icons.Default.AutoAwesome, onAnalyze, Modifier.weight(1f))
                ActionTile("Мои проекты", "Продолжить монтаж", Icons.Default.Folder, onProjects, Modifier.weight(1f))
            }
        }
        item { SectionTitle("Как это работает") }
        item { InfoCard("01", "Добавь запись", "Выбери видеофайл, на использование которого у тебя есть разрешение.") }
        item { InfoCard("02", "Найди моменты", "AI предложит фрагменты, а ты сам выберешь лучшие.") }
        item { InfoCard("03", "Собери клип", "Настрой вертикальный формат, субтитры и оформление.") }
        item { Text("Первая версия: импорт и интерфейс. AI-анализ и экспорт будут подключаться следующими этапами.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp) }
    }
}

@Composable
private fun AnalysisScreen(video: String?, onImport: () -> Unit, onMoments: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionTitle("Анализ Twitch VOD")
        InfoCard("ВИДЕО", video ?: "Файл ещё не выбран", "Поддерживается импорт локальной записи в формате видео.")
        Button(onClick = onImport, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Purple)) {
            Icon(Icons.Default.VideoLibrary, null); Spacer(Modifier.width(8.dp)); Text("Выбрать видео")
        }
        OutlinedButton(onClick = onMoments, modifier = Modifier.fillMaxWidth()) { Text("Открыть демонстрацию моментов") }
        Text("Демо-экран: реальные AI-результаты появятся после подключения серверного анализа. Используй только записи, на которые у тебя есть разрешение.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
    }
}

@Composable
private fun MomentsScreen(onEdit: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle("Найденные моменты")
        Text("Примеры интерфейса — это не результаты анализа.", color = Muted, fontSize = 11.sp)
        listOf("Эмоциональная реакция • 00:42", "Напряжённый игровой момент • 03:18", "Неожиданный поворот • 07:51").forEachIndexed { index, title ->
            Surface(color = Panel, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("0" + (index + 1), color = Purple, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(12.dp)); Text(title, Modifier.weight(1f), fontSize = 13.sp)
                    Icon(Icons.Default.PlayCircle, null, tint = Purple)
                }
            }
        }
        Button(onClick = onEdit, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Purple)) { Text("Открыть редактор") }
    }
}

@Composable
private fun EditorScreen() {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionTitle("Редактор клипа")
        Box(Modifier.fillMaxWidth().aspectRatio(9f / 16f).padding(horizontal = 35.dp).background(Brush.linearGradient(listOf(Color(0xFF372052), Color(0xFF11101B))), RoundedCornerShape(20.dp)), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Person, null, tint = Color.White, modifier = Modifier.size(44.dp))
                Text("ЛИЦО СТРИМЕРА", color = Muted, fontSize = 9.sp)
                Spacer(Modifier.height(22.dp))
                Icon(Icons.Default.SportsEsports, null, tint = Purple, modifier = Modifier.size(48.dp))
                Text("GAMEPLAY", color = Muted, fontSize = 9.sp)
                Spacer(Modifier.height(18.dp))
                Text("Субтитры появятся здесь", color = Color.White, fontSize = 11.sp)
            }
        }
        Text("Формат 9:16 • 1080 × 1920", color = Muted, fontSize = 11.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = true, onClick = {}, label = { Text("STREAM PRO") })
            FilterChip(selected = false, onClick = {}, label = { Text("DYNAMIC") })
        }
        Text("Макет редактора. Рендеринг видео и анимированные субтитры подключаются следующим этапом.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun TemplatesScreen() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle("Шаблоны оформления")
        listOf("STREAM PRO" to "Лицо сверху, игра снизу, динамические слова.", "STORY MODE" to "Крупные субтитры для историй.", "GAMEPLAY" to "Игровой процесс с окном камеры.", "DYNAMIC" to "Акценты, приближения и переходы.").forEach { (name, desc) ->
            InfoCard(name, desc, "Вертикальный формат 9:16")
        }
    }
}

@Composable
private fun SettingsScreen() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle("Настройки")
        InfoCard("Качество экспорта", "1080 × 1920", "Целевой формат вертикальных клипов")
        InfoCard("Субтитры", "Анимация по словам", "Важные слова будут выделяться цветом")
        InfoCard("AI-провайдер", "Gemini", "Подключение будет выполняться безопасно через сервер")
        InfoCard("Версия", "0.1.0 • Prototype", "CLIP AI Android")
    }
}

@Composable
private fun ProjectsScreen(video: String?) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle("Мои проекты")
        if (video == null) InfoCard("Пока пусто", "Создай первый проект", "Импортируй разрешённый видеофайл на главной странице.")
        else InfoCard("Новый проект", video, "Файл выбран в текущем сеансе приложения.")
    }
}

@Composable
private fun ExportScreen() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle("Экспорт")
        InfoCard("MP4", "1080 × 1920 • 9:16", "Экспорт будет доступен после подключения видеорендерера.")
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(title, fontSize = 21.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 6.dp))
}

@Composable
private fun ActionTile(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(color = Panel, shape = RoundedCornerShape(18.dp), modifier = modifier.clickable(onClick = onClick)) {
        Column(Modifier.padding(14.dp)) {
            Icon(icon, null, tint = Purple, modifier = Modifier.size(25.dp))
            Spacer(Modifier.height(10.dp))
            Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(subtitle, color = Muted, fontSize = 10.sp, lineHeight = 14.sp)
        }
    }
}

@Composable
private fun InfoCard(title: String, headline: String, description: String) {
    Surface(color = Panel, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(15.dp)) {
            Text(title.uppercase(), color = Purple, fontSize = 9.sp, letterSpacing = 1.2.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(5.dp))
            Text(headline, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text(description, color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
        }
    }
}
