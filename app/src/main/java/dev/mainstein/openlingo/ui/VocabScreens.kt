package dev.mainstein.openlingo.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.mainstein.openlingo.data.Word

fun vocabItems(words: List<Word>, pool: List<Word>): List<QuizItem> {
    val others = pool.ifEmpty { words }
    fun distract(w: Word, f: (Word) -> String): List<String> =
        others.asSequence().filter { f(it) != f(w) }.map(f).distinct().shuffled().take(3).toList() + f(w)
    return words.mapIndexed { i, w ->
        val blank = Regex("\\b" + Regex.escape(w.en) + "\\b", RegexOption.IGNORE_CASE)
        when (if (i % 5 == 4 && !blank.containsMatchIn(w.example)) 0 else i % 5) {
            1 -> QuizItem.Choice(w.id, w.tr, "İngilizcesi hangisi?", w.en, distract(w) { it.en })
            2 -> QuizItem.Choice(w.id, "Duyduğun kelime hangisi?", "Dinle", w.en, distract(w) { it.en }, speak = w.en)
            3 -> QuizItem.Typing(w.id, w.tr, "İngilizcesini yaz", w.en)
            4 -> QuizItem.Choice(w.id, w.example.replace(blank, "_____"), "Boşluğu doldur", w.en, distract(w) { it.en })
            else -> QuizItem.Choice(w.id, w.en, "Türkçesi hangisi?", w.tr, distract(w) { it.tr }, speak = w.en)
        }
    }
}

@Composable
fun TopicScreen(level: String, index: Int) {
    val env = LocalEnv.current
    val topic = env.content.topics[level]?.getOrNull(index) ?: return
    val tick = env.store.tick
    val known = remember(tick) { env.store.cardIds().toSet() }
    Screen(topic.name, subtitle = "$level · ${topic.words.size} kelime") {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = { env.go("cards/$level/$index") }, Modifier.weight(1f).heightIn(min = 52.dp)) {
                    Icon(Icons.Rounded.Style, null); Spacer(Modifier.width(8.dp)); Text("Öğren")
                }
                FilledTonalButton(onClick = { env.go("quiz/$level/$index") }, Modifier.weight(1f).heightIn(min = 52.dp)) {
                    Icon(Icons.Rounded.Bolt, null); Spacer(Modifier.width(8.dp)); Text("Test et")
                }
            }
        }
        items(topic.words, key = { it.id }) { w -> WordRow(w, w.id in known) }
    }
}

@Composable
fun WordRow(w: Word, known: Boolean, showLevel: Boolean = false) {
    val env = LocalEnv.current
    Panel {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (showLevel) { LevelBadge(w.level, 30); Spacer(Modifier.width(12.dp)) }
            Column(Modifier.weight(1f)) {
                Text(w.en, style = MaterialTheme.typography.titleMedium)
                Text(w.tr, color = MaterialTheme.colorScheme.primary)
                if (w.example.isNotEmpty()) Text(w.example, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            SpeakButton(w.en)
            if (known) Icon(Icons.Rounded.CheckCircle, "Destede", tint = Good)
            else IconButton(onClick = { env.store.addCard(w.id) }) { Icon(Icons.Rounded.AddCircleOutline, "Desteye ekle") }
        }
    }
}

@Composable
fun FlashcardScreen(level: String, index: Int) {
    val env = LocalEnv.current
    val topic = env.content.topics[level]?.getOrNull(index) ?: return
    val words = topic.words
    var i by rememberSaveable { mutableIntStateOf(0) }
    var flipped by rememberSaveable(i) { mutableStateOf(false) }
    var learned by rememberSaveable { mutableIntStateOf(0) }
    PlainScreen(topic.name, "Kartlar · $level") {
        if (i >= words.size) {
            ResultView(learned, words.size, words.size) {
                OutlinedButton(onClick = { env.nav.navigate("quiz/$level/$index") { popUpTo("topic/$level/$index") } }, Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Şimdi test et") }
                Spacer(Modifier.height(12.dp))
            }
            return@PlainScreen
        }
        val w = words[i]
        LaunchedEffect(i) { if (env.store.autoPlay) env.say(w.en) }
        // A fresh animation per card: animating back from the previous card's flipped side would
        // briefly reveal the next word's meaning.
        val anim = remember(i) { Animatable(0f) }
        LaunchedEffect(i, flipped) { anim.animateTo(if (flipped) 180f else 0f, tween(350)) }
        val rot = anim.value
        LinearProgressIndicator(progress = { i / words.size.toFloat() }, Modifier.fillMaxWidth(), drawStopIndicator = {})
        Spacer(Modifier.height(16.dp))
        Card(
            Modifier.fillMaxWidth().weight(1f).graphicsLayer { rotationY = rot; cameraDistance = 12 * density }
                .clickable { flipped = !flipped },
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = if (rot > 90f) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
        ) {
            CenteredScroll(Modifier.fillMaxSize().graphicsLayer { rotationY = if (rot > 90f) 180f else 0f }, padding = 24.dp) {
                if (rot <= 90f) {
                    Text(w.en, style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(12.dp))
                    SpeakButton(w.en, big = true)
                    Spacer(Modifier.height(20.dp))
                    Text("Anlamını görmek için dokun", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    Text(w.tr, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Spacer(Modifier.height(16.dp))
                    if (w.example.isNotEmpty()) {
                        Text(w.example, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
                        SpeakButton(w.example)
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(Modifier.padding(bottom = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = { env.store.addCard(w.id, known = true); env.store.addXp(1); i++ }, Modifier.weight(1f).heightIn(min = 56.dp)) { Text("Zaten biliyorum") }
            Button(onClick = { env.store.addCard(w.id); env.store.addXp(1); learned++; i++ }, Modifier.weight(1f).heightIn(min = 56.dp)) { Text("Öğreneceğim") }
        }
    }
}

@Composable
fun VocabQuizScreen(level: String, index: Int) {
    val env = LocalEnv.current
    val pool = env.content.words(level)
    val topic = env.content.topics[level]?.getOrNull(index)
    val items = remember(level, index) {
        val src = topic?.words?.shuffled()?.take(12) ?: pool.shuffled().take(15)
        vocabItems(src, pool)
    }
    PlainScreen(topic?.name ?: "Karışık test", "$level · Kelime testi") {
        QuizRunner(items,
            onAnswer = { item, ok ->
                if (ok) env.store.addCard(item.key)
                else env.store.markWrong(item.key)
            },
            onFinish = { c, t -> if (c == t) env.store.addXp(5) }
        )
    }
}

@Composable
fun ListeningScreen(level: String) {
    val env = LocalEnv.current
    val items = remember(level) {
        val pool = env.content.words(level).filter { it.example.isNotEmpty() }
        pool.shuffled().take(10).mapIndexed { i, w ->
            if (i % 2 == 0) {
                val opts = pool.filter { it.example != w.example }.shuffled().take(3).map { it.example } + w.example
                QuizItem.Choice(w.id, "Duyduğun cümle hangisi?", "Dinle ve seç", w.example, opts, speak = w.example)
            } else QuizItem.Typing(w.id, "Duyduğun kelimeyi yaz", "Dikte", w.en, speak = w.en)
        }
    }
    PlainScreen("Dinleme pratiği", "$level · Hoparlöre dokunarak tekrar dinleyebilirsin") {
        QuizRunner(items, xpPerCorrect = 3, onAnswer = { item, ok -> if (ok) env.store.addCard(item.key) else env.store.markWrong(item.key) })
    }
}

@Composable
fun DictionaryScreen() {
    val env = LocalEnv.current
    var q by rememberSaveable { mutableStateOf("") }
    val tick = env.store.tick
    val known = remember(tick) { env.store.cardIds().toSet() }
    val results = remember(q) {
        val n = q.trim().lowercase()
        if (n.length < 1) emptyList() else env.content.allWords.filter {
            it.en.lowercase().contains(n) || it.tr.lowercase().contains(n)
        }.sortedBy { if (it.en.lowercase().startsWith(n) || it.tr.lowercase().startsWith(n)) 0 else 1 }.take(80)
    }
    Screen("Sözlük", subtitle = "${env.content.allWords.size} kelime, çevrimdışı") {
        item {
            OutlinedTextField(q, { q = it }, Modifier.fillMaxWidth(), singleLine = true,
                leadingIcon = { Icon(Icons.Rounded.Search, null) },
                placeholder = { Text("İngilizce ya da Türkçe ara") }, shape = RoundedCornerShape(16.dp))
        }
        if (q.isNotBlank() && results.isEmpty()) item { EmptyNote("Sonuç bulunamadı.") }
        items(results, key = { it.id }) { w -> WordRow(w, w.id in known, showLevel = true) }
    }
}

@Composable
fun PhrasesScreen() {
    val env = LocalEnv.current
    val cats = remember { env.content.phrases.map { it.category }.distinct() }
    Screen("Günlük kalıplar", subtitle = "Konuşmada en çok kullanılan ifadeler") {
        items(cats.size) { i ->
            val n = env.content.phrases.count { it.category == cats[i] }
            RowItem(cats[i], "$n ifade", icon = Icons.Rounded.Forum) { env.go("phrases/$i") }
        }
    }
}

@Composable
fun PhraseCategoryScreen(index: Int) {
    val env = LocalEnv.current
    val cat = remember { env.content.phrases.map { it.category }.distinct().getOrNull(index) } ?: return
    val list = env.content.phrases.filter { it.category == cat }
    Screen(cat) {
        items(list) { p ->
            Panel(onClick = { env.say(p.en) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(p.en, style = MaterialTheme.typography.titleMedium)
                        Text(p.tr, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    SpeakButton(p.en)
                }
            }
        }
    }
}
