package dev.mainstein.openlingo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.mainstein.openlingo.data.LEVELS
import dev.mainstein.openlingo.data.LEVEL_INFO
import java.time.LocalDate

@Composable
fun WelcomeScreen() {
    val env = LocalEnv.current
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.fillMaxSize().systemBarsPadding().verticalScroll(rememberScrollState())
                .wrapContentWidth(Alignment.CenterHorizontally).widthIn(max = 560.dp).padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Box(Modifier.size(72.dp).clip(RoundedCornerShape(22.dp)).background(Brand), contentAlignment = Alignment.Center) {
                Text("Ab", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(24.dp))
            Text("İngilizceyi kendi hızında öğren", style = MaterialTheme.typography.headlineLarge)
            Spacer(Modifier.height(12.dp))
            Text(
                "A1'den C2'ye kelimeler, Türkçe anlatımlı gramer dersleri, okuma ve dinleme. İnternet gerekmez, her şey telefonunda.",
                style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(32.dp))
            Button(onClick = { env.store.onboarded = true; env.nav.navigate("placement") { popUpTo("welcome") { inclusive = true } } },
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) { Text("Seviyemi belirle (5 dk)") }
            Spacer(Modifier.height(12.dp))
            Text("ya da seviyeni seç:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LEVELS.forEach { l ->
                    Surface(
                        onClick = {
                            env.store.level = l; env.store.onboarded = true
                            env.nav.navigate("home") { popUpTo("welcome") { inclusive = true } }
                        },
                        shape = RoundedCornerShape(14.dp), color = levelColor(l), modifier = Modifier.weight(1f).height(48.dp)
                    ) { Box(contentAlignment = Alignment.Center) { Text(l, color = Color.White, fontWeight = FontWeight.Bold) } }
                }
            }
        }
    }
}

@Composable
fun HomeScreen() {
    val env = LocalEnv.current
    val s = env.store
    val tick = s.tick
    val today = remember(tick) { s.todayXp() }
    val streak = remember(tick) { s.streak() }
    val due = remember(tick) { s.dueCount() }
    val done = remember(tick) { s.doneIds() }
    val known = remember(tick) { s.cardIds().toSet() }
    val level = s.level
    val wotd = remember(level) {
        val words = env.content.words(level)
        if (words.isEmpty()) null else words[(LocalDate.now().toEpochDay() % words.size).toInt()]
    }

    Screen("Bugün", back = false, actions = {
        Row(Modifier.padding(end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.LocalFireDepartment, null, tint = if (streak > 0) Accent else MaterialTheme.colorScheme.outline)
            Text("$streak", fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(10.dp))
            LevelBadge(level, 32)
        }
    }) {
        item {
            Panel(color = MaterialTheme.colorScheme.primary) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            progress = { (today.toFloat() / s.dailyGoal).coerceIn(0f, 1f) },
                            modifier = Modifier.size(76.dp), strokeWidth = 8.dp,
                            color = Accent, trackColor = Color.White.copy(alpha = 0.25f)
                        )
                        Text("${(today * 100 / s.dailyGoal).coerceAtMost(100)}%", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(18.dp))
                    Column {
                        Text("Günlük hedef", color = Color.White.copy(alpha = 0.8f))
                        Text("$today / ${s.dailyGoal} XP", color = Color.White, style = MaterialTheme.typography.headlineSmall)
                        Text(
                            if (today >= s.dailyGoal) "Hedef tamam, serin devam ediyor!" else if (streak > 0) "$streak günlük serini koru" else "Bugün ilk adımı at",
                            color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
        item {
            RowItem(
                "Tekrar zamanı", if (due > 0) "$due kart seni bekliyor" else "Bekleyen kart yok, harika!",
                icon = Icons.Rounded.Style,
                trailing = { if (due > 0) FilledTonalButton(onClick = { env.go("reviewsession") }) { Text("Başla") } }
            ) { env.go(if (due > 0) "reviewsession" else "review") }
        }
        item {
            val lesson = env.content.lessons[level].orEmpty().firstOrNull { it.id !in done }
            val topic = env.content.topics[level].orEmpty().firstOrNull { t -> t.words.any { it.id !in known } }
            SectionTitle("Kaldığın yerden devam et")
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (topic != null) RowItem(
                    "Kelimeler: ${topic.name}", "$level · ${topic.words.count { it.id in known }}/${topic.words.size} öğrenildi",
                    icon = Icons.Rounded.Translate,
                    progress = topic.words.count { it.id in known } / topic.words.size.toFloat()
                ) { env.go("topic/$level/${topic.index}") }
                if (lesson != null) RowItem("Gramer: ${lesson.titleTr.ifEmpty { lesson.titleEn }}", "$level · ${lesson.titleEn}", icon = Icons.AutoMirrored.Rounded.MenuBook) { env.go("lesson/${lesson.id}") }
                if (topic == null && lesson == null) RowItem("$level seviyesini bitirdin!", "Seviye sınavına gir ve bir üst seviyeye geç", icon = Icons.Rounded.EmojiEvents) { env.go("levelquiz/$level") }
            }
        }
        if (wotd != null) item {
            SectionTitle("Günün kelimesi")
            Spacer(Modifier.height(8.dp))
            Panel {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(wotd.en, style = MaterialTheme.typography.headlineSmall)
                        Text(wotd.tr, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
                    }
                    SpeakButton(wotd.en)
                }
                if (wotd.example.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    Text("“${wotd.example}”", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (wotd.id !in known) TextButton(onClick = { s.addCard(wotd.id) }, contentPadding = PaddingValues(0.dp)) { Text("+ Tekrar destesine ekle") }
            }
        }
        item {
            SectionTitle("Pratik")
            Spacer(Modifier.height(8.dp))
            val tiles = listOf(
                Triple("Sözlük", Icons.Rounded.Search, "dictionary"),
                Triple("Kalıplar", Icons.Rounded.Forum, "phrases"),
                Triple("Dinleme", Icons.Rounded.Headphones, "listen/$level"),
                Triple("Cümle kurma", Icons.Rounded.Extension, "order/$level"),
                Triple("Düzensiz fiiller", Icons.Rounded.TableChart, "irregular"),
                Triple("Seviye testi", Icons.Rounded.Quiz, "placement")
            )
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                tiles.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        row.forEach { (label, icon, route) -> QuickTile(label, icon, Modifier.weight(1f)) { env.go(route) } }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickTile(label: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Panel(modifier, onClick = onClick) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(10.dp))
        Text(label, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
fun LearnScreen() {
    val env = LocalEnv.current
    val tick = env.store.tick
    val known = remember(tick) { env.store.cardIds().toSet() }
    val done = remember(tick) { env.store.doneIds() }
    Screen("Öğren", back = false, actions = {
        IconButton(onClick = { env.go("dictionary") }) { Icon(Icons.Rounded.Search, "Sözlük") }
    }) {
        items(LEVELS) { l ->
            val words = env.content.words(l)
            val lessons = env.content.lessons[l].orEmpty()
            val readings = env.content.readings[l].orEmpty()
            val total = words.size + lessons.size + readings.size
            val got = words.count { it.id in known } + lessons.count { it.id in done } + readings.count { it.id in done }
            RowItem(
                title = "$l · " + when (l) { "A1" -> "Başlangıç"; "A2" -> "Temel"; "B1" -> "Orta"; "B2" -> "Orta üstü"; "C1" -> "İleri"; else -> "Ustalık" },
                subtitle = "${words.size} kelime · ${lessons.size} ders · ${readings.size} okuma" + if ("exam:$l" in done) " · Sınav geçildi" else "",
                lead = { LevelBadge(l, 46) },
                progress = if (total == 0) 0f else got / total.toFloat(),
                trailing = { if (l == env.store.level) AssistChip(onClick = { env.go("level/$l") }, label = { Text("Seviyen") }) }
            ) { env.go("level/$l") }
        }
        item {
            RowItem("Seviye belirleme testi", "Hangi seviyeden başlaman gerektiğini öğren", icon = Icons.Rounded.Quiz) { env.go("placement") }
        }
        item {
            RowItem("Günlük kalıplar", "${env.content.phrases.size} hazır ifade, kategorilere göre", icon = Icons.Rounded.Forum) { env.go("phrases") }
        }
        item {
            RowItem("Düzensiz fiiller", "${env.content.verbs.size} fiilin V1 / V2 / V3 halleri ve testi", icon = Icons.Rounded.TableChart) { env.go("irregular") }
        }
    }
}

@Composable
fun LevelScreen(level: String) {
    val env = LocalEnv.current
    val tick = env.store.tick
    val known = remember(tick) { env.store.cardIds().toSet() }
    val done = remember(tick) { env.store.doneIds() }
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf("Kelime", "Gramer", "Okuma", "Pratik")
    Screen("$level seviyesi", subtitle = LEVEL_INFO[level]) {
        item {
            TabRow(selectedTabIndex = tab, containerColor = MaterialTheme.colorScheme.background) {
                tabs.forEachIndexed { i, t -> Tab(selected = tab == i, onClick = { tab = i }, text = { Text(t) }) }
            }
        }
        when (tab) {
            0 -> {
                val topics = env.content.topics[level].orEmpty()
                if (topics.isEmpty()) item { EmptyNote("Bu seviyede kelime yok.") }
                items(topics) { t ->
                    val k = t.words.count { it.id in known }
                    RowItem(t.name, "${t.words.size} kelime · $k öğrenildi", icon = Icons.Rounded.Translate,
                        progress = k / t.words.size.toFloat(),
                        trailing = { if (k == t.words.size) Icon(Icons.Rounded.CheckCircle, null, tint = Good) }
                    ) { env.go("topic/$level/${t.index}") }
                }
            }
            1 -> {
                val lessons = env.content.lessons[level].orEmpty()
                if (lessons.isEmpty()) item { EmptyNote("Bu seviyede ders yok.") }
                items(lessons.size) { i ->
                    val l = lessons[i]
                    val score = if (l.id in done) env.store.doneScore(l.id) else null
                    RowItem(l.titleTr.ifEmpty { l.titleEn }, l.titleEn + (score?.let { " · %$it" } ?: ""),
                        lead = { NumberDot(i + 1, l.id in done) }
                    ) { env.go("lesson/${l.id}") }
                }
            }
            2 -> {
                val rs = env.content.readings[level].orEmpty()
                if (rs.isEmpty()) item { EmptyNote("Bu seviyede okuma yok.") }
                items(rs) { r ->
                    RowItem(r.title, r.titleTr + " · ${r.paragraphs.joinToString(" ").split(" ").size} kelime", icon = Icons.Rounded.AutoStories,
                        trailing = { if (r.id in done) Icon(Icons.Rounded.CheckCircle, null, tint = Good) }
                    ) { env.go("reading/${r.id}") }
                }
            }
            else -> {
                item { RowItem("Karışık kelime testi", "Seviyedeki tüm kelimelerden 15 soru", icon = Icons.Rounded.Bolt) { env.go("quiz/$level/-1") } }
                item { RowItem("Dinleme pratiği", "Duyduğunu seç ya da yaz", icon = Icons.Rounded.Headphones) { env.go("listen/$level") } }
                item { RowItem("Cümle kurma", "Karışık kelimelerden doğru cümleyi oluştur", icon = Icons.Rounded.Extension) { env.go("order/$level") } }
                item {
                    RowItem("$level seviye sınavı", if ("exam:$level" in done) "Geçildi · %${env.store.doneScore("exam:$level")}" else "%70 ile geç, sonraki seviyeyi aç",
                        icon = Icons.Rounded.EmojiEvents) { env.go("levelquiz/$level") }
                }
            }
        }
    }
}

@Composable
fun NumberDot(n: Int, done: Boolean) {
    Box(
        Modifier.size(42.dp).clip(CircleShape).background(if (done) Good else MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        if (done) Icon(Icons.Rounded.Check, null, tint = Color.White)
        else Text("$n", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center)
    }
}
