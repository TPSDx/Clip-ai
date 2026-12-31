package com.tpsd.clipai

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF08070D)
private val Panel = Color(0xFF15121E)
private val Raised = Color(0xFF21192D)
private val Purple = Color(0xFFB36BFF)
private val Violet = Color(0xFF7542E8)
private val Muted = Color(0xFF9B95A9)
private val Line = Color(0xFF342A43)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ClipAiApp() }
    }
}

@Composable
private fun ClipAiApp() {
    var page by remember { mutableStateOf("Главная") }
    var url by remember { mutableStateOf("") }
    var lastUrl by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var template by remember { mutableStateOf("STREAM PRO") }

    MaterialTheme(colorScheme = darkColorScheme(background = Bg, surface = Panel, primary = Purple,
        secondary = Violet, onBackground = Color.White, onSurface = Color.White)) {
        Scaffold(
            containerColor = Bg,
            bottomBar = {
                NavigationBar(containerColor = Color(0xFF100E17), tonalElevation = 0.dp) {
                    listOf("Главная", "Проекты", "Шаблоны", "Настройки").forEach { name ->
                        val icon = when (name) {
                            "Главная" -> Icons.Default.Home
                            "Проекты" -> Icons.Default.FolderOpen
                            "Шаблоны" -> Icons.Default.Dashboard
                            else -> Icons.Default.Settings
                        }
                        NavigationBarItem(
                            selected = page == name, onClick = { page = name },
                            icon = { Icon(icon, null) }, label = { Text(name, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Purple, selectedTextColor = Purple,
                                indicatorColor = Color(0xFF2A1D3D),
                                unselectedIconColor = Muted, unselectedTextColor = Muted
                            )
                        )
                    }
                }
            }
        ) { inset ->
            Column(Modifier.fillMaxSize().padding(inset)) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 19.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(39.dp).clip(RoundedCornerShape(13.dp))
                        .background(Brush.linearGradient(listOf(Purple, Violet))), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.ContentCut, null, tint = Color.White)
                    }
                    Spacer(Modifier.width(11.dp))
                    Column(Modifier.weight(1f)) {
                        Text("CLIP AI", fontSize = 19.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                        Text("STREAM HIGHLIGHT STUDIO", color = Muted, fontSize = 8.sp, letterSpacing = 1.4.sp)
                    }
                    Surface(color = Color(0xFF251A35), shape = RoundedCornerShape(30.dp)) {
                        Text("BETA", color = Purple, fontSize = 9.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp))
                    }
                }
                when (page) {
                    "Главная" -> HomePage({ page = "Анализ" }, { page = "Проекты" })
                    "Анализ" -> AnalyzePage(url, { url = it; message = "" }, message, {
                        val uri = runCatching { Uri.parse(url.trim()) }.getOrNull()
                        val segments = uri?.pathSegments.orEmpty()
                        val isTwitch = uri?.host?.lowercase() in setOf("twitch.tv", "www.twitch.tv", "m.twitch.tv")
                        // Twitch uses both the canonical /videos/ID URL and the older /channel/v/ID VOD URL.
                        val canonicalVod = segments.size >= 2 && segments[0] == "videos" &&
                            segments[1].all { it.isDigit() }
                        val legacyVod = segments.size >= 3 && segments[1] == "v" &&
                            segments[2].all { it.isDigit() }
                        val valid = isTwitch && (canonicalVod || legacyVod)
                        if (!valid) message = "Не удалось распознать ссылку. Подойдут twitch.tv/videos/ID и twitch.tv/канал/v/ID."
                        else {
                            lastUrl = url.trim()
                            message = "Ссылка распознана. Подключение Twitch и AI-анализа ещё впереди."
                        }
                    }, { page = "Моменты" })
                    "Моменты" -> MomentsPage { page = "Редактор" }
                    "Редактор" -> EditorPage(template)
                    "Проекты" -> ProjectsPage(lastUrl)
                    "Шаблоны" -> TemplatesPage(template) { template = it }
                    "Настройки" -> SettingsPage()
                }
            }
        }
    }
}

@Composable
private fun HomePage(onAnalyze: () -> Unit, onProjects: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(25.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF402360), Color(0xFF1C1629), Color(0xFF111019))))
            .border(1.dp, Color(0xFF59377D), RoundedCornerShape(25.dp))) {
            Column(Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(7.dp).background(Color(0xFF70E1B2), CircleShape))
                    Spacer(Modifier.width(7.dp))
                    Text("AI CLIP WORKSPACE", color = Color(0xFFD8B8FF), fontSize = 9.sp, letterSpacing = 1.8.sp)
                }
                Spacer(Modifier.height(16.dp))
                Text("ТВОЙ СТРИМ.\nТВОИ ЛУЧШИЕ МОМЕНТЫ.", fontSize = 25.sp, lineHeight = 30.sp,
                    fontWeight = FontWeight.Black, letterSpacing = (-0.5).sp)
                Spacer(Modifier.height(9.dp))
                Text("Находи яркие эпизоды и превращай их в вертикальные клипы.",
                    color = Color(0xFFC1B8D0), fontSize = 12.sp, lineHeight = 18.sp)
                Spacer(Modifier.height(18.dp))
                Button(onClick = onAnalyze, modifier = Modifier.fillMaxWidth().height(51.dp),
                    shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = Purple)) {
                    Icon(Icons.Default.AutoAwesome, null); Spacer(Modifier.width(8.dp))
                    Text("НАЙТИ МОМЕНТЫ В TWITCH", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(Modifier.weight(1f)); Icon(Icons.Default.ArrowForward, null)
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("ТВОЙ WORKSPACE", color = Muted, fontSize = 10.sp, letterSpacing = 1.6.sp, modifier = Modifier.weight(1f))
            Text("UI PREVIEW", color = Color(0xFF786D89), fontSize = 9.sp)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("Twitch VOD", "Источник", Icons.Default.LiveTv, Modifier.weight(1f))
            StatCard("9:16", "1080 × 1920", Icons.Default.CropPortrait, Modifier.weight(1f))
        }
        Text("КАК ЭТО РАБОТАЕТ", color = Muted, fontSize = 10.sp, letterSpacing = 1.6.sp)
        StepCard("01", "Вставь ссылку на VOD", "Укажи запись Twitch, которую разрешено обрабатывать.", Icons.Default.Link)
        StepCard("02", "Выбери лучшие моменты", "AI предложит фрагменты, а финальный выбор останется за тобой.", Icons.Default.AutoAwesome)
        StepCard("03", "Оформи свой клип", "Лицо сверху, игра снизу и динамические субтитры.", Icons.Default.Movie)
        OutlinedButton(onClick = onProjects, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(13.dp)) {
            Icon(Icons.Default.FolderOpen, null); Spacer(Modifier.width(8.dp)); Text("МОИ ПРОЕКТЫ")
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun AnalyzePage(url: String, onUrl: (String) -> Unit, message: String, onCheck: () -> Unit, onDemo: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        PageHeading("Новый анализ", "Вставь ссылку на запись Twitch. Импорт видеофайла убран.")
        Surface(color = Panel, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Link, null, tint = Purple)
                    Spacer(Modifier.width(8.dp))
                    Text("ССЫЛКА НА TWITCH VOD", fontSize = 10.sp, letterSpacing = 1.1.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedTextField(value = url, onValueChange = onUrl, modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("https://www.twitch.tv/videos/…", fontSize = 12.sp) },
                    singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    shape = RoundedCornerShape(13.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Purple,
                        unfocusedBorderColor = Line, cursorColor = Purple))
                Button(onClick = onCheck, enabled = url.isNotBlank(), modifier = Modifier.fillMaxWidth().height(49.dp),
                    shape = RoundedCornerShape(13.dp), colors = ButtonDefaults.buttonColors(containerColor = Purple)) {
                    Icon(Icons.Default.Search, null); Spacer(Modifier.width(8.dp))
                    Text("ПРОВЕРИТЬ ССЫЛКУ", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                if (message.isNotBlank()) Text(message,
                    color = if (message.startsWith("Ссылка распознана")) Color(0xFF75D9AC) else Color(0xFFFF8B9B),
                    fontSize = 11.sp, lineHeight = 16.sp)
            }
        }
        Notice("ВАЖНО", "Сейчас приложение проверяет только формат Twitch-ссылки. Получение видео, проверка доступа и настоящий AI-анализ ещё не подключены. Используй записи, на обработку которых есть разрешение.")
        Text("ДАЛЬШЕ", color = Muted, fontSize = 10.sp, letterSpacing = 1.5.sp)
        StepCard("A", "Поиск эпизодов", "Реакции, игровые события и яркие моменты.", Icons.Default.Bolt)
        StepCard("B", "Ручной отбор", "Ты сам решаешь, какие моменты отправить в редактор.", Icons.Default.CheckCircle)
        OutlinedButton(onClick = onDemo, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(13.dp)) {
            Text("Посмотреть демонстрацию моментов")
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun MomentsPage(onEdit: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PageHeading("Моменты", "Демонстрационные карточки — не результаты AI-анализа.")
        listOf("Неожиданная реакция" to "00:42 — 00:58", "Напряжённый момент" to "03:18 — 03:34",
            "Кульминация игры" to "07:51 — 08:09").forEachIndexed { index, item ->
            Surface(color = Panel, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(Raised), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.PlayArrow, null, tint = Purple)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(item.first, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text(item.second, color = Muted, fontSize = 10.sp)
                    }
                    Text("0" + (index + 1), color = Purple, fontWeight = FontWeight.Bold)
                }
            }
        }
        Button(onClick = onEdit, modifier = Modifier.fillMaxWidth().height(49.dp)) { Text("ОТКРЫТЬ РЕДАКТОР") }
    }
}

@Composable
private fun EditorPage(template: String) {
    var frame by remember { mutableStateOf("Камера сверху") }
    var captions by remember { mutableStateOf("Слово за словом") }
    var title by remember { mutableStateOf("Контрастный") }
    var colour by remember { mutableStateOf("Как в записи") }
    var particles by remember { mutableStateOf("Нет") }
    var saved by remember { mutableStateOf(false) }

    val previewTint = when (colour) {
        "Сочный" -> Color(0xFF3B8A48)
        "Глубокий" -> Color(0xFF263D75)
        "Ч/Б" -> Color(0xFF55545A)
        "Плёнка" -> Color(0xFF8A6848)
        else -> Color(0xFF49305F)
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)) {
        PageHeading("Редактор клипа", "Настрой внешний вид и проверь композицию в предпросмотре.")

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("ПРЕДПРОСМОТР", color = Muted, fontSize = 9.sp, letterSpacing = 1.5.sp)
                Text(template, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Surface(color = Color(0xFF251A35), shape = RoundedCornerShape(20.dp)) {
                Text("9:16 · 1080p", color = Purple, fontSize = 9.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp))
            }
        }

        Box(Modifier.fillMaxWidth().padding(horizontal = 43.dp).aspectRatio(9f / 16f)
            .clip(RoundedCornerShape(22.dp)).border(1.dp, Line, RoundedCornerShape(22.dp))) {
            Column(Modifier.fillMaxSize()) {
                if (frame == "Камера сверху" || frame == "Двое") {
                    Box(Modifier.weight(if (frame == "Двое") 0.9f else 0.82f).fillMaxWidth()
                        .background(Brush.linearGradient(listOf(Color(0xFF33435C), Color(0xFF171923)))),
                        contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Person, null, modifier = Modifier.size(36.dp))
                            Text("КАМЕРА СТРИМЕРА", fontSize = 8.sp, color = Color.White)
                        }
                    }
                }
                if (frame != "Весь экран" && frame != "Квадрат") {
                    Box(Modifier.weight(1.35f).fillMaxWidth()
                        .background(Brush.linearGradient(listOf(previewTint, Color(0xFF111019)))),
                        contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.SportsEsports, null, tint = Color.White, modifier = Modifier.size(39.dp))
                            Text("GAMEPLAY", color = Color.White, fontSize = 9.sp, letterSpacing = 1.5.sp)
                        }
                    }
                } else {
                    Box(Modifier.weight(1f).fillMaxWidth()
                        .background(Brush.linearGradient(listOf(previewTint, Color(0xFF111019)))),
                        contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Movie, null, tint = Color.White, modifier = Modifier.size(43.dp))
                            Text(if (frame == "Квадрат") "КВАДРАТНЫЙ КАДР" else "ПОЛНЫЙ ЭКРАН",
                                color = Color.White, fontSize = 9.sp)
                        }
                    }
                }
            }
            if (frame == "Камера снизу") {
                Surface(color = Color(0xCC20202B), shape = RoundedCornerShape(9.dp),
                    modifier = Modifier.align(Alignment.BottomCenter).padding(8.dp)) {
                    Text("КАМЕРА СТРИМЕРА", fontSize = 8.sp, modifier = Modifier.padding(7.dp))
                }
            }
            if (title != "Нет") {
                Surface(color = when (title) {
                    "Жёлтый" -> Color(0xFFFFD83D)
                    "Фиолетовый" -> Violet
                    else -> Color(0xFF09090D)
                }, shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.align(Alignment.Center).padding(horizontal = 7.dp)) {
                    Text("ЭТО БЫЛО НЕОЖИДАННО", color = if (title == "Жёлтый") Color.Black else Color.White,
                        fontSize = 9.sp, fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp))
                }
            }
            if (captions != "Нет") {
                Surface(color = Color(0xE6000000), shape = RoundedCornerShape(5.dp),
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 15.dp)) {
                    Text(if (captions == "Слово за словом") "ВОТ ЭТО ПОВОРОТ" else "ВОТ ЭТО ПОВОРОТ!",
                        color = if (captions == "Жёлтый акцент") Color(0xFFFFD83D) else Color.White,
                        fontSize = 11.sp, fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                }
            }
            if (particles != "Нет") {
                Text("✦   ·    ✧", color = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 25.dp))
            }
            Surface(color = Color(0xCC0C0A12), shape = RoundedCornerShape(7.dp),
                modifier = Modifier.align(Alignment.TopEnd).padding(7.dp)) {
                Text("PREVIEW", color = Purple, fontSize = 8.sp, modifier = Modifier.padding(6.dp))
            }
        }

        Text("Кадр", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        EditorChoiceRow(listOf("Камера сверху", "Камера снизу", "Весь экран", "Квадрат", "Крупно", "Вписать", "Двое"), frame) {
            frame = it; saved = false
        }

        Text("Субтитры", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        EditorChoiceRow(listOf("Нет", "Слово за словом", "Жёлтый акцент", "Выделенная строка", "Прыгающее слово"), captions) {
            captions = it; saved = false
        }

        Text("Заголовок", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        EditorChoiceRow(listOf("Нет", "Контрастный", "Жёлтый", "Фиолетовый"), title) {
            title = it; saved = false
        }

        Text("Цвет и обработка", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        EditorChoiceRow(listOf("Как в записи", "Сочный", "Глубокий", "Ч/Б", "Плёнка"), colour) {
            colour = it; saved = false
        }

        Text("Частицы", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        EditorChoiceRow(listOf("Нет", "Снег", "Искры", "Пыль", "Боке", "Конфетти"), particles) {
            particles = it; saved = false
        }

        Button(onClick = { saved = true }, modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(13.dp), colors = ButtonDefaults.buttonColors(containerColor = Purple)) {
            Icon(Icons.Default.Check, null); Spacer(Modifier.width(8.dp))
            Text(if (saved) "НАСТРОЙКИ СОХРАНЕНЫ" else "СОХРАНИТЬ НАСТРОЙКИ", fontWeight = FontWeight.Bold)
        }
        Notice("ВАЖНО", "Это первый интерактивный макет редактора: переключатели меняют предпросмотр. Реальная обработка исходного видео, аудио, анимация субтитров и экспорт MP4 подключаются отдельно.")
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun EditorChoiceRow(options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { option ->
            Surface(
                color = if (selected == option) Color(0xFF2A1D3D) else Panel,
                shape = RoundedCornerShape(11.dp),
                modifier = Modifier.border(1.dp, if (selected == option) Purple else Line, RoundedCornerShape(11.dp))
                    .clickable { onSelect(option) }
            ) {
                Text(option, color = if (selected == option) Color.White else Muted,
                    fontSize = 11.sp, fontWeight = if (selected == option) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 12.dp))
            }
        }
    }
}

@Composable
private fun TemplatesPage(selected: String, onSelect: (String) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp)) {
        PageHeading("Шаблоны", "Выбери стиль будущего вертикального клипа.")
        listOf(
            Triple("STREAM PRO", "Камера сверху, игра снизу, яркие слова.", Icons.Default.AutoAwesome),
            Triple("STORY MODE", "Крупные жёлтые субтитры для историй.", Icons.Default.Subtitles),
            Triple("GAMEPLAY", "Игровой процесс и компактное окно камеры.", Icons.Default.SportsEsports),
            Triple("DYNAMIC", "Акцентные слова, приближения и переходы.", Icons.Default.Bolt)
        ).forEach { (name, description, icon) ->
            Surface(color = if (selected == name) Color(0xFF251A35) else Panel,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, if (selected == name) Purple else Line, RoundedCornerShape(16.dp))
                    .clickable { onSelect(name) }) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(icon, null, tint = Purple, modifier = Modifier.size(25.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(name, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(description, color = Muted, fontSize = 10.sp, lineHeight = 15.sp)
                    }
                    if (selected == name) Icon(Icons.Default.CheckCircle, null, tint = Purple)
                }
            }
        }
    }
}

@Composable
private fun ProjectsPage(lastUrl: String) {
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PageHeading("Мои проекты", "История проектов появится после подключения хранения.")
        if (lastUrl.isBlank()) Notice("ПОКА ПУСТО", "Вставь Twitch VOD на экране анализа, чтобы начать.")
        else Notice("ПОСЛЕДНЯЯ ССЫЛКА", lastUrl)
        Text("В этой версии проекты не сохраняются после закрытия приложения.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun SettingsPage() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp)) {
        PageHeading("Настройки", "Параметры оформления и приложения.")
        Setting("Формат клипа", "Вертикальный • 9:16", Icons.Default.CropPortrait)
        Setting("Разрешение", "1080 × 1920", Icons.Default.HighQuality)
        Setting("Субтитры", "Появление по словам", Icons.Default.Subtitles)
        Setting("AI-модель", "Gemini • подключение впереди", Icons.Default.AutoAwesome)
        Setting("Версия", "0.2.0 • UI Preview", Icons.Default.Info)
    }
}

@Composable
private fun PageHeading(title: String, subtitle: String) {
    Column(Modifier.padding(top = 5.dp, bottom = 3.dp)) {
        Text(title, fontSize = 23.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(4.dp))
        Text(subtitle, color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
    }
}

@Composable
private fun StatCard(value: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Surface(color = Panel, shape = RoundedCornerShape(16.dp), modifier = modifier) {
        Column(Modifier.padding(14.dp)) {
            Icon(icon, null, tint = Purple, modifier = Modifier.size(19.dp))
            Spacer(Modifier.height(12.dp))
            Text(value, fontSize = 16.sp, fontWeight = FontWeight.Black)
            Text(subtitle, color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun StepCard(number: String, title: String, description: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(Panel).padding(13.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(38.dp).clip(RoundedCornerShape(11.dp)).background(Raised), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = Purple, modifier = Modifier.size(19.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("$number  $title", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text(description, color = Muted, fontSize = 10.sp, lineHeight = 15.sp)
        }
    }
}

@Composable
private fun Notice(title: String, message: String) {
    Surface(color = Color(0xFF171321), shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().border(1.dp, Line, RoundedCornerShape(14.dp))) {
        Column(Modifier.padding(13.dp)) {
            Text(title, color = Purple, fontWeight = FontWeight.Bold, fontSize = 9.sp, letterSpacing = 1.sp)
            Spacer(Modifier.height(5.dp))
            Text(message, color = Muted, fontSize = 10.sp, lineHeight = 15.sp)
        }
    }
}

@Composable
private fun Setting(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Panel).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Purple)
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text(value, color = Muted, fontSize = 10.sp)
        }
    }
}
