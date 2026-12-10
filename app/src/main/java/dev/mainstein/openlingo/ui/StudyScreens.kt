package dev.mainstein.openlingo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.mainstein.openlingo.data.Block
import dev.mainstein.openlingo.data.LEVELS
import dev.mainstein.openlingo.data.Srs

// ------------------------------------------------------------------ review (spaced repetition)

@Composable
fun ReviewScreen() {
    val env = LocalEnv.current
    val tick = env.store.tick
    val cards = remember(tick) { env.store.cards().toList() }
    val now = System.currentTimeMillis()
    val due = cards.count { it.due <= now }
    val mastered = cards.count { it.ivl >= 21 }
    Screen("Tekrar", back = false) {
        item {
            Panel(color = MaterialTheme.colorScheme.primaryContainer) {
                Text("$due", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.Bold)
                Text("kartın tekrar zamanı geldi", color = MaterialTheme.colorScheme.onPrimaryContainer)
                Spacer(Modifier.height(14.dp))
                Button(onClick = { env.go("reviewsession") }, enabled = due > 0, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                    Text(if (due > 0) "Tekrara başla" else "Şimdilik hepsi tamam")
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Stat("${cards.size}", "Destede", Icons.Rounded.Style, MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                Stat("${cards.size - mastered}", "Öğreniliyor", Icons.Rounded.Psychology, Accent, Modifier.weight(1f))
                Stat("$mastered", "Kalıcı", Icons.Rounded.Verified, Good, Modifier.weight(1f))
            }
        }
        val hard = cards.count { it.lapses > 0 }
        if (hard > 0) item {
            RowItem("Zor kelimelerim", "$hard kelimede en az bir kez yanıldın, özel pratik yap", icon = Icons.Rounded.Psychology) { env.go("mistakes") }
        }
        item {
            SectionTitle("Seviyelere göre deste")
        }
        items(LEVELS) { l ->
            val ids = env.content.words(l).map { it.id }.toSet()
            val n = cards.count { it.id in ids }
            if (ids.isNotEmpty()) RowItem("$l kelimeleri", "$n / ${ids.size} destede", lead = { LevelBadge(l, 36) }, progress = n / ids.size.toFloat()) { env.go("level/$l") }
        }
        item {
            Panel(color = MaterialTheme.colorScheme.surfaceVariant) {
                Text("Aralıklı tekrar nasıl çalışır?", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Her kelimeyi ne kadar iyi hatırladığını işaretlersin. Zorlandığın kelimeler kısa süre sonra, kolay olanlar günler hatta aylar sonra yeniden karşına çıkar. Böylece unutmak üzere olduğun anda tekrar edersin ve kelimeler kalıcı hafızaya geçer. 21 günden uzun aralığa ulaşan kartlar \"kalıcı\" sayılır.",
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun ReviewSession() {
    val env = LocalEnv.current
    val queue: SnapshotStateList<String> = remember {
        env.store.dueCards().map { it.id }.filter { it in env.content.wordById }.take(60).toMutableStateList()
    }
    var pos by remember { mutableIntStateOf(0) }
    var shown by remember(pos) { mutableStateOf(false) }
    var reviewed by remember { mutableIntStateOf(0) }
    val reverse = remember(pos) { pos % 3 == 2 } // every third card: Turkish → English
    PlainScreen("Tekrar", if (pos < queue.size) "${queue.size - pos} kart kaldı" else null) {
        if (pos >= queue.size) {
            ResultView(reviewed, reviewed, reviewed * 2)
            return@PlainScreen
        }
        val w = env.content.wordById[queue[pos]] ?: return@PlainScreen
        val card = env.store.card(w.id) ?: return@PlainScreen
        LaunchedEffect(pos, shown) { if (env.store.autoPlay && (!reverse || shown)) env.say(w.en) }
        LinearProgressIndicator(progress = { pos / queue.size.toFloat() }, Modifier.fillMaxWidth(), drawStopIndicator = {})
        Spacer(Modifier.height(16.dp))
        Card(Modifier.fillMaxWidth().weight(1f), shape = RoundedCornerShape(28.dp)) {
            CenteredScroll(Modifier.fillMaxSize(), padding = 24.dp) {
                LevelBadge(w.level, 30)
                Spacer(Modifier.height(16.dp))
                Text(if (reverse) w.tr else w.en, style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
                if (!reverse) SpeakButton(w.en)
                if (shown) {
                    HorizontalDivider(Modifier.padding(vertical = 20.dp))
                    Text(if (reverse) w.en else w.tr, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center)
                    if (reverse) SpeakButton(w.en)
                    if (w.example.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        Text(w.example, textAlign = TextAlign.Center, fontStyle = FontStyle.Italic, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        if (!shown) {
            Button(onClick = { shown = true }, Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(bottom = 0.dp)) { Text("Cevabı göster") }
            Spacer(Modifier.height(16.dp))
        } else {
            val grades = listOf("Tekrar" to Bad, "Zor" to Accent, "İyi" to MaterialTheme.colorScheme.primary, "Kolay" to Good)
            Row(Modifier.padding(bottom = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                grades.forEachIndexed { g, (label, color) ->
                    Button(
                        onClick = {
                            env.store.saveCard(Srs.next(card, g))
                            env.store.addXp(2); reviewed++
                            if (g == 0) queue.add(w.id)
                            pos++
                        },
                        Modifier.weight(1f).heightIn(min = 64.dp), contentPadding = PaddingValues(4.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = color), shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(label, color = Color.White)
                            Text(Srs.label(card, g), style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                        }
                    }
                }
            }
        }
    }
}

// ------------------------------------------------------------------ grammar

@Composable
fun LessonScreen(id: String) {
    val env = LocalEnv.current
    val lesson = env.content.lesson(id) ?: return
    Screen(lesson.titleTr.ifEmpty { lesson.titleEn }, subtitle = "${lesson.level} · ${lesson.titleEn}") {
        items(lesson.blocks) { b ->
            when (b) {
                is Block.Heading -> Text(b.text, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 8.dp))
                is Block.Para -> Text(b.text, style = MaterialTheme.typography.bodyLarge)
                is Block.Bullet -> Row {
                    Text("•  ", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary)
                    Text(b.text, style = MaterialTheme.typography.bodyLarge)
                }
                is Block.Example -> Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)).padding(start = 14.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(b.en, style = MaterialTheme.typography.titleMedium)
                        if (b.tr.isNotEmpty()) Text(b.tr, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    SpeakButton(b.en)
                }
            }
        }
        if (lesson.questions.isNotEmpty()) item {
            Spacer(Modifier.height(8.dp))
            Button(onClick = { env.go("lessonquiz/$id") }, Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
                Text("Alıştırmalara geç (${lesson.questions.size} soru)"); Spacer(Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, null)
            }
        }
    }
}

@Composable
fun LessonQuizScreen(id: String) {
    val env = LocalEnv.current
    val lesson = env.content.lesson(id) ?: return
    val items = remember(id) { lesson.questions.mapIndexed { i, q -> QuizItem.Choice("$id#$i", q.prompt, "Doğru seçeneği bul", q.answer, q.options) } }
    PlainScreen(lesson.titleTr.ifEmpty { lesson.titleEn }, "Alıştırma") {
        QuizRunner(items, xpPerCorrect = 3, onFinish = { c, t ->
            env.store.markDone(id, c * 100 / t); env.store.addXp(5)
        })
    }
}

// ------------------------------------------------------------------ reading

@Composable
fun ReadingScreen(id: String) {
    val env = LocalEnv.current
    val r = env.content.reading(id) ?: return
    var playing by remember { mutableStateOf(false) }
    var showTr by rememberSaveable { mutableStateOf(false) }
    DisposableEffect(Unit) { onDispose { env.speech.stop() } }
    val glossary = remember(id) {
        val text = " " + normalize(r.paragraphs.joinToString(" ")) + " "
        val tokens = text.split(' ').toHashSet()
        env.content.allWords.asSequence()
            .filter { it.level >= r.level && it.en.length > 3 }
            .filter { w -> val e = normalize(w.en); if (' ' in e) text.contains(" $e ") else e in tokens }
            .distinctBy { it.en }.take(16).toList()
    }
    Screen(r.title, subtitle = "${r.level} · ${r.titleTr}", actions = {
        IconButton(onClick = {
            if (playing) env.speech.stop() else r.paragraphs.forEachIndexed { i, p -> env.say(p, queue = i > 0) }
            playing = !playing
        }) { Icon(if (playing) Icons.Rounded.Stop else Icons.Rounded.PlayArrow, "Sesli oku") }
    }) {
        item {
            Text("Bir paragrafa dokunursan sesli okunur. Üstteki oynat düğmesi tüm metni okur.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        items(r.paragraphs) { p ->
            Panel(onClick = { env.say(p) }) { Text(p, style = MaterialTheme.typography.bodyLarge) }
        }
        if (glossary.isNotEmpty()) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SectionTitle("Metindeki kelimeler")
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { showTr = !showTr }) { Text(if (showTr) "Anlamları gizle" else "Anlamları göster") }
                }
            }
            items(glossary) { w ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(w.en, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                    Text(if (showTr) w.tr else "•••", color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                    IconButton(onClick = { env.store.addCard(w.id) }) { Icon(Icons.Rounded.AddCircleOutline, "Desteye ekle") }
                }
            }
        }
        if (r.questions.isNotEmpty()) item {
            Button(onClick = { env.go("readingquiz/$id") }, Modifier.fillMaxWidth().heightIn(min = 56.dp)) { Text("Anlama soruları (${r.questions.size})") }
        }
    }
}

@Composable
fun ReadingQuizScreen(id: String) {
    val env = LocalEnv.current
    val r = env.content.reading(id) ?: return
    val items = remember(id) { r.questions.mapIndexed { i, q -> QuizItem.Choice("$id#$i", q.prompt, "Metne göre", q.answer, q.options) } }
    PlainScreen(r.title, "Anlama soruları") {
        QuizRunner(items, xpPerCorrect = 3, onFinish = { c, t -> env.store.markDone(id, c * 100 / t); env.store.addXp(5) })
    }
}

// ------------------------------------------------------------------ placement & level exams

@Composable
fun PlacementScreen() {
    val env = LocalEnv.current
    val items = remember {
        env.content.placement.groupBy { it.level }.let { g ->
            LEVELS.flatMap { l -> g[l].orEmpty().shuffled().take(6) }
        }
    }
    val quiz = remember { items.mapIndexed { i, p -> QuizItem.Choice("p$i:${p.level}", p.q.prompt, "Seviye ${p.level} sorusu", p.q.answer, p.q.options) } }
    val right = remember { mutableStateMapOf<String, Int>() }
    var result by remember { mutableStateOf<String?>(null) }
    PlainScreen("Seviye belirleme", "${quiz.size} soru · bilmiyorsan tahmin etme, en yakınını seç") {
        QuizRunner(
            quiz, xpPerCorrect = 1,
            onAnswer = { item, ok -> if (ok) { val l = item.key.substringAfter(":"); right[l] = (right[l] ?: 0) + 1 } },
            onFinish = { _, _ ->
                val per = items.groupBy { it.level }.mapValues { it.value.size }
                var lvl = "A1"
                for (l in LEVELS) {
                    val n = per[l] ?: continue
                    if ((right[l] ?: 0) * 100 / n >= 60) lvl = l else break
                }
                // Start at the first level not yet mastered
                val idx = LEVELS.indexOf(lvl)
                val start = if ((right[lvl] ?: 0) * 100 / (per[lvl] ?: 1) >= 60 && idx < LEVELS.size - 1) LEVELS[idx + 1] else lvl
                result = start
                env.store.level = start
                env.store.markDone("placement", 100)
            },
            finishExtra = {
                result?.let {
                    Text("Önerilen başlangıç seviyen", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    LevelBadge(it, 64)
                    Spacer(Modifier.height(24.dp))
                }
            }
        )
    }
}

@Composable
fun LevelExamScreen(level: String) {
    val env = LocalEnv.current
    val quiz = remember(level) {
        val grammar = env.content.lessons[level].orEmpty().flatMap { l -> l.questions.map { l.id to it } }.shuffled().take(12)
            .mapIndexed { i, (lid, q) -> QuizItem.Choice("$lid#$i", q.prompt, "Gramer", q.answer, q.options) }
        val words = env.content.words(level)
        val vocab = vocabItems(words.shuffled().take(8), words)
        (grammar + vocab).shuffled()
    }
    var passed by remember { mutableStateOf<Boolean?>(null) }
    PlainScreen("$level seviye sınavı", "${quiz.size} soru · geçmek için %70") {
        QuizRunner(quiz, xpPerCorrect = 2, onFinish = { c, t ->
            val pct = c * 100 / t
            passed = pct >= 70
            if (pct >= 70) {
                env.store.markDone("exam:$level", pct); env.store.addXp(20)
                val i = LEVELS.indexOf(level)
                if (env.store.level == level && i < LEVELS.size - 1) env.store.level = LEVELS[i + 1]
            }
        }, finishExtra = {
            when (passed) {
                true -> Text(if (level == "C2") "Tüm seviyeleri tamamladın!" else "Tebrikler, ${LEVELS.getOrElse(LEVELS.indexOf(level) + 1) { level }} seviyesi açıldı.", color = Good, fontWeight = FontWeight.Bold)
                false -> Text("Geçmek için %70 gerekli. Dersleri gözden geçirip tekrar dene.", color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                null -> {}
            }
            Spacer(Modifier.height(20.dp))
        })
    }
}
