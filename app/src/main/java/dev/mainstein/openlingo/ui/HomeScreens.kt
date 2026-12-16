package dev.mainstein.openlingo.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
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
import androidx.compose.ui.res.painterResource
import dev.mainstein.openlingo.R
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun WelcomeScreen() {
    val env = LocalEnv.current
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.fillMaxSize().systemBarsPadding().verticalScroll(rememberScrollState())
                .wrapContentWidth(Alignment.CenterHorizontally).widthIn(max = 560.dp).padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Image(painterResource(R.drawable.ic_logo), contentDescription = "Open Lingo", modifier = Modifier.size(72.dp))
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

    val week = remember(tick) {
        val xp = s.xpByDay(); val now = LocalDate.now()
        (6 downTo 0).map { xp[now.minusDays(it.toLong()).toString()] ?: 0 }
    }
    val lesson = remember(tick, level) { env.content.lessons[level].orEmpty().firstOrNull { it.id !in done } }
    val topic = remember(tick, level) { env.content.topics[level].orEmpty().firstOrNull { t -> t.words.any { it.id !in known } } }
    val levelProgress = remember(tick, level) {
        val w = env.content.words(level); val l = env.content.lessons[level].orEmpty()
        val total = w.size + l.size
        if (total == 0) 0f else (w.count { it.id in known } + l.count { it.id in done }) / total.toFloat()
    }
    val dateLabel = remember { LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE · d MMMM", Locale.forLanguageTag("tr"))) }
    val goalPct = (today.toFloat() / s.dailyGoal).coerceIn(0f, 1f)

    Screen("Bugün", subtitle = dateLabel, back = false, actions = {
        Box(Modifier.padding(end = 12.dp)) { LevelBadge(level, 34) }
    }) {
        // Hero: the next step, one tap away.
        item {
            val (kicker, title, meta, route) = when {
                topic != null -> listOf("SIRADAKİ KELİMELER · $level", topic.name,
                    "${topic.words.count { it.id in known }}/${topic.words.size} öğrenildi", "topic/$level/${topic.index}")
                lesson != null -> listOf("SIRADAKİ DERS · $level", lesson.titleTr.ifEmpty { lesson.titleEn }, lesson.titleEn, "lesson/${lesson.id}")
                else -> listOf("SEVİYE SINAVI · $level", "$level seviyesini bitirdin", "Sınava gir, bir üst seviyeye geç", "levelquiz/$level")
            }
            Bento(color = MaterialTheme.colorScheme.primary, onClick = { env.go(route) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(kicker, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f))
                        Spacer(Modifier.height(4.dp))
                        Text(title, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onPrimary, maxLines = 2)
                        Spacer(Modifier.height(2.dp))
                        Text(meta, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f), maxLines = 1)
                    }
                    Spacer(Modifier.width(12.dp))
                    Box(Modifier.size(52.dp).clip(CircleShape).background(MaterialTheme.colorScheme.onPrimary), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.PlayArrow, "Başla", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                    }
                }
            }
        }
        if (topic != null && lesson != null) item {
            RowItem("Gramer: ${lesson.titleTr.ifEmpty { lesson.titleEn }}", "$level · ${lesson.titleEn}", icon = Icons.AutoMirrored.Rounded.MenuBook) { env.go("lesson/${lesson.id}") }
        }
        item {
            Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Bento(Modifier.weight(1f).fillMaxHeight()) {
                    TileLabel("Günlük hedef")
                    Spacer(Modifier.height(10.dp))
                    Box(contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            progress = { goalPct }, modifier = Modifier.size(64.dp), strokeWidth = 7.dp,
                            color = MaterialTheme.colorScheme.secondary, trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                        Text("${(goalPct * 100).toInt()}%", style = MaterialTheme.typography.labelLarge)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("$today / ${s.dailyGoal} XP", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Bento(Modifier.weight(1f).fillMaxHeight()) {
                    TileLabel("Seri")
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("$streak", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.Rounded.LocalFireDepartment, null, tint = if (streak > 0) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline)
                    }
                    Text(if (streak > 0) "gün üst üste" else "bugün başla", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.weight(1f))
                    Spacer(Modifier.height(8.dp))
                    WeekBars(week, Modifier.fillMaxWidth().height(36.dp))
                }
            }
        }
        item {
            Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Bento(Modifier.weight(1f).fillMaxHeight(), onClick = { env.go(if (due > 0) "reviewsession" else "review") }) {
                    TileLabel("Tekrar")
                    Spacer(Modifier.height(4.dp))
                    Text("$due", style = MaterialTheme.typography.displaySmall)
                    Text(if (due > 0) "Başla →" else "Bekleyen yok", style = MaterialTheme.typography.labelLarge,
                        color = if (due > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Bento(Modifier.weight(1f).fillMaxHeight(), onClick = { env.go("level/$level") }) {
                    TileLabel("Seviye")
                    Spacer(Modifier.height(4.dp))
                    Text(level, style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { levelProgress }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                        color = MaterialTheme.colorScheme.primary, trackColor = MaterialTheme.colorScheme.surfaceVariant, drawStopIndicator = {}
                    )
                    Spacer(Modifier.height(4.dp))
                    Text("%${(levelProgress * 100).toInt()} tamamlandı", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        if (wotd != null) item {
            Bento {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        TileLabel("Günün kelimesi")
                        Spacer(Modifier.height(4.dp))
                        Text(wotd.en, style = MaterialTheme.typography.headlineSmall)
                        Text(wotd.tr, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    FilledTonalIconButton(onClick = { env.say(wotd.en) }, modifier = Modifier.size(48.dp), shape = RoundedCornerShape(14.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, "Dinle")
                    }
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
                Triple("Zor kelimeler", Icons.Rounded.Psychology, "mistakes")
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
private fun TileLabel(text: String) =
    Text(text, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

/** Seven-day XP bars; today is highlighted with the accent colour. */
@Composable
private fun WeekBars(values: List<Int>, modifier: Modifier) {
    val max = (values.maxOrNull() ?: 0).coerceAtLeast(1)
    val base = MaterialTheme.colorScheme.surfaceVariant
    val hi = MaterialTheme.colorScheme.secondary
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.Bottom) {
        values.forEachIndexed { i, v ->
            Box(
                Modifier.weight(1f).fillMaxHeight((v / max.toFloat()).coerceAtLeast(0.12f))
                    .clip(RoundedCornerShape(4.dp)).background(if (i == values.lastIndex) hi else base)
            )
        }
    }
}

@Composable
private fun QuickTile(label: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Bento(modifier, onClick = onClick) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(10.dp))
        Text(label, style = MaterialTheme.typography.titleMedium, maxLines = 1)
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
                items(topics, key = { it.index }) { t ->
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
                items(rs, key = { it.id }) { r ->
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
