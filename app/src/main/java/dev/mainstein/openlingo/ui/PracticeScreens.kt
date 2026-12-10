package dev.mainstein.openlingo.ui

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun IrregularScreen() {
    val env = LocalEnv.current
    var q by rememberSaveable { mutableStateOf("") }
    val list = remember(q) {
        val n = q.trim().lowercase()
        env.content.verbs.filter { n.isEmpty() || it.base.startsWith(n) || it.past.contains(n) || it.participle.contains(n) || it.tr.contains(n) }
    }
    Screen("Düzensiz fiiller", subtitle = "${env.content.verbs.size} fiil · V1 / V2 / V3") {
        item {
            Text("Bu fiiller geçmiş zamanda (V2) ve Present Perfect / edilgen yapıda (V3) -ed almaz, ezberlenmeleri gerekir. Bir satıra dokunarak üç halini dinleyebilirsin.",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(q, { q = it }, Modifier.weight(1f), singleLine = true, placeholder = { Text("Ara") },
                    leadingIcon = { Icon(Icons.Rounded.Search, null) }, shape = RoundedCornerShape(16.dp))
                Button(onClick = { env.go("irregularquiz") }, Modifier.heightIn(min = 52.dp)) { Text("Test et") }
            }
        }
        items(list, key = { it.base }) { v ->
            Panel(onClick = { env.say("${v.base}. ${v.past.replace("/", ", ")}. ${v.participle.replace("/", ", ")}.") }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(v.base, style = MaterialTheme.typography.titleMedium)
                        Text(v.tr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Column(Modifier.weight(1f)) {
                        Text(v.past, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                        Text(v.participle, color = Accent, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
fun IrregularQuizScreen() {
    val env = LocalEnv.current
    val items = remember {
        env.content.verbs.shuffled().take(12).mapIndexed { i, v ->
            if (i % 2 == 0) QuizItem.Typing("verb:${v.base}", "${v.base} (${v.tr})", "Geçmiş hali (V2) nedir?", v.past)
            else QuizItem.Typing("verb:${v.base}", "${v.base} (${v.tr})", "3. hali (V3) nedir?", v.participle)
        }
    }
    PlainScreen("Düzensiz fiil testi", "Yazarak cevapla") { QuizRunner(items, xpPerCorrect = 3) }
}

/** Builds word-order exercises from the example sentences of a level. */
@Composable
fun SentenceOrderScreen(level: String) {
    val env = LocalEnv.current
    val items = remember(level) {
        env.content.words(level)
            .filter { it.example.split(" ").size in 4..12 }
            .shuffled().take(8)
            .map { w -> QuizItem.Order(w.id, "Kelimeleri doğru sıraya diz", "İpucu: ${w.en} = ${w.tr}", w.example) }
    }
    PlainScreen("Cümle kurma", "$level · Kelimelere dokunarak cümleyi oluştur") {
        QuizRunner(items, xpPerCorrect = 3, onAnswer = { item, ok -> if (ok) env.say(item.answer) })
    }
}

/** Practice the words the learner got wrong most often. */
@Composable
fun MistakesScreen() {
    val env = LocalEnv.current
    val items = remember {
        val words = env.store.cards().filter { it.lapses > 0 }.sortedByDescending { it.lapses }
            .mapNotNull { env.content.wordById[it.id] }.take(15).shuffled()
        if (words.isEmpty()) emptyList() else vocabItems(words, words.flatMap { env.content.words(it.level) }.distinct())
    }
    PlainScreen("Zor kelimelerim", "En çok yanıldığın kelimeler") {
        if (items.isEmpty()) EmptyNote("Henüz yanlış yaptığın kelime yok. Testleri çözdükçe burada birikir.")
        else QuizRunner(items, onAnswer = { item, ok -> if (ok) env.store.addCard(item.key) else env.store.markWrong(item.key) })
    }
}
