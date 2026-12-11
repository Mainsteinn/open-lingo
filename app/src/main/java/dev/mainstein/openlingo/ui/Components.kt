@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package dev.mainstein.openlingo.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import dev.mainstein.openlingo.data.Content
import dev.mainstein.openlingo.data.Speech
import dev.mainstein.openlingo.data.Store

class Env(val content: Content, val store: Store, val speech: Speech, val nav: NavHostController) {
    fun say(text: String, queue: Boolean = false) = speech.speak(text, store.accent, store.rate, queue)
    fun go(route: String) = nav.navigate(route) { launchSingleTop = true }
    fun back() {
        speech.stop()
        // A root screen (e.g. the first placement test) has nothing to go back to: go home instead of a blank screen.
        if (nav.previousBackStackEntry == null) nav.navigate("home") { popUpTo(0) { inclusive = true } }
        else nav.popBackStack()
    }
}

val LocalEnv = staticCompositionLocalOf<Env> { error("Env missing") }

@Composable
fun Screen(
    title: String,
    subtitle: String? = null,
    back: Boolean = true,
    actions: @Composable RowScope.() -> Unit = {},
    body: LazyListScope.() -> Unit
) {
    val env = LocalEnv.current
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(title, maxLines = 1, style = MaterialTheme.typography.titleLarge)
                        if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                    }
                },
                navigationIcon = {
                    if (back) IconButton(onClick = { env.back() }) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Geri") }
                },
                actions = actions,
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { pad ->
        LazyColumn(
            Modifier.fillMaxSize().padding(pad).wrapContentWidth(Alignment.CenterHorizontally).widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = body
        )
    }
}

/** Full-screen container without a list, used by quizzes and flashcards. */
@Composable
fun PlainScreen(title: String, subtitle: String? = null, content: @Composable ColumnScope.() -> Unit) {
    val env = LocalEnv.current
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(title, maxLines = 1, style = MaterialTheme.typography.titleLarge)
                        if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                navigationIcon = { IconButton(onClick = { env.back() }) { Icon(Icons.Rounded.Close, "Kapat") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { pad ->
        Column(
            Modifier.fillMaxSize().padding(pad).wrapContentWidth(Alignment.CenterHorizontally)
                .widthIn(max = 640.dp).padding(horizontal = 16.dp),
            content = content
        )
    }
}

@Composable
fun SpeakButton(text: String, modifier: Modifier = Modifier, big: Boolean = false) {
    val env = LocalEnv.current
    if (big) {
        FilledIconButton(onClick = { env.say(text) }, modifier = modifier.size(72.dp)) {
            Icon(Icons.AutoMirrored.Rounded.VolumeUp, "Dinle", Modifier.size(36.dp))
        }
    } else {
        IconButton(onClick = { env.say(text) }, modifier = modifier) {
            Icon(Icons.AutoMirrored.Rounded.VolumeUp, "Dinle", tint = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
fun LevelBadge(level: String, size: Int = 40) {
    Box(
        Modifier.size(size.dp).clip(RoundedCornerShape((size / 3.5).dp)).background(levelColor(level)),
        contentAlignment = Alignment.Center
    ) { Text(level, color = Color.White, fontWeight = FontWeight.Bold, fontSize = (size / 2.6).sp) }
}

@Composable
fun Panel(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, color: Color = MaterialTheme.colorScheme.surface, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    val m = modifier.fillMaxWidth()
    if (onClick != null) {
        Card(onClick = onClick, modifier = m, shape = shape, colors = CardDefaults.cardColors(containerColor = color)) {
            Column(Modifier.padding(16.dp), content = content)
        }
    } else {
        Card(modifier = m, shape = shape, colors = CardDefaults.cardColors(containerColor = color)) {
            Column(Modifier.padding(16.dp), content = content)
        }
    }
}

/** Bento tile: a large-radius card whose content column can stretch to the row height. */
@Composable
fun Bento(modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.surface, onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(24.dp)
    val colors = CardDefaults.cardColors(containerColor = color)
    val inner = Modifier.fillMaxWidth().fillMaxHeight().padding(16.dp)
    if (onClick != null) Card(onClick = onClick, modifier = modifier.fillMaxWidth(), shape = shape, colors = colors) { Column(inner, content = content) }
    else Card(modifier = modifier.fillMaxWidth(), shape = shape, colors = colors) { Column(inner, content = content) }
}

@Composable
fun RowItem(
    title: String, subtitle: String? = null, icon: ImageVector? = null, lead: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null, progress: Float? = null, onClick: () -> Unit
) {
    Panel(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (lead != null) { lead(); Spacer(Modifier.width(14.dp)) }
            else if (icon != null) {
                Box(Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.width(14.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (progress != null) {
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(progress = { progress.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape), drawStopIndicator = {})
                }
            }
            if (trailing != null) { Spacer(Modifier.width(8.dp)); trailing() }
        }
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
fun Stat(value: String, label: String, icon: ImageVector, tint: Color, modifier: Modifier = Modifier) {
    Panel(modifier) {
        Icon(icon, null, tint = tint)
        Spacer(Modifier.height(6.dp))
        Text(value, style = MaterialTheme.typography.headlineSmall)
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// ------------------------------------------------------------------ quiz engine

sealed class QuizItem {
    abstract val key: String
    abstract val answer: String

    /** Multiple choice. [speak] is played and shown as a listen button (listening tasks). */
    data class Choice(
        override val key: String, val prompt: String, val hint: String? = null,
        override val answer: String, val options: List<String>, val speak: String? = null, val hidePrompt: Boolean = false
    ) : QuizItem()

    /** Put the shuffled words of a sentence in the right order. */
    data class Order(
        override val key: String, val prompt: String, val hint: String? = null,
        override val answer: String, val speak: String? = null
    ) : QuizItem() {
        val tokens: List<String> = answer.split(" ").filter { it.isNotBlank() }
    }

    /** Free typing, compared loosely (case, punctuation and extra spaces ignored). */
    data class Typing(
        override val key: String, val prompt: String, val hint: String? = null,
        override val answer: String, val speak: String? = null
    ) : QuizItem()
}

fun normalize(s: String) = s.lowercase().replace("’", "'").replace(Regex("[^a-z0-9' ]"), " ").replace(Regex("\\s+"), " ").trim()

@Composable
fun QuizRunner(
    items: List<QuizItem>,
    xpPerCorrect: Int = 2,
    onAnswer: (QuizItem, Boolean) -> Unit = { _, _ -> },
    onFinish: (correct: Int, total: Int) -> Unit = { _, _ -> },
    finishExtra: @Composable ColumnScope.() -> Unit = {}
) {
    val env = LocalEnv.current
    var index by rememberSaveable { mutableIntStateOf(0) }
    var correct by rememberSaveable { mutableIntStateOf(0) }
    var picked by rememberSaveable(index) { mutableStateOf<String?>(null) }
    var typed by rememberSaveable(index) { mutableStateOf("") }
    var finished by rememberSaveable { mutableStateOf(false) }

    if (items.isEmpty()) {
        Text("Bu bölümde henüz soru yok.", Modifier.padding(16.dp)); return
    }
    if (finished) {
        ResultView(correct, items.size, correct * xpPerCorrect, finishExtra)
        return
    }
    val item = items[index]
    val shuffled = remember(index, items) { (item as? QuizItem.Choice)?.options?.distinct()?.shuffled() ?: emptyList() }
    val speakText = when (item) { is QuizItem.Choice -> item.speak; is QuizItem.Typing -> item.speak; is QuizItem.Order -> item.speak }
    val order = remember(index, items) { mutableStateListOf<Int>() }
    val orderPool = remember(index, items) { (item as? QuizItem.Order)?.tokens?.indices?.shuffled() ?: emptyList() }
    LaunchedEffect(index) { if (speakText != null && env.store.autoPlay) env.say(speakText) }

    fun submit(value: String) {
        if (picked != null) return
        picked = value
        val ok = isCorrect(item, value)
        if (ok) { correct++; env.store.addXp(xpPerCorrect) }
        onAnswer(item, ok)
    }

    val fold = LocalFold.current
    val header: @Composable ColumnScope.() -> Unit = {
    LinearProgressIndicator(
            progress = { index / items.size.toFloat() },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape), drawStopIndicator = {}
        )
        Spacer(Modifier.height(4.dp))
        Text("${index + 1} / ${items.size}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    val prompt = when (item) { is QuizItem.Choice -> item.prompt; is QuizItem.Typing -> item.prompt; is QuizItem.Order -> item.prompt }
            val hint = when (item) { is QuizItem.Choice -> item.hint; is QuizItem.Typing -> item.hint; is QuizItem.Order -> item.hint }
            if (hint != null) Text(hint, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            if (speakText != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SpeakButton(speakText, big = true)
                    Spacer(Modifier.width(16.dp))
                    Text(prompt, style = MaterialTheme.typography.titleLarge)
                }
            } else {
                Text(prompt, style = MaterialTheme.typography.headlineSmall)
            }
    }
    val controls: @Composable ColumnScope.() -> Unit = {
    when (item) {
                is QuizItem.Choice -> shuffled.forEach { opt ->
                    OptionButton(opt, when {
                        picked == null -> OptState.Idle
                        opt == item.answer -> OptState.Right
                        opt == picked -> OptState.Wrong
                        else -> OptState.Dim
                    }) { submit(opt) }
                }
                is QuizItem.Order -> {
                    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp)) {
                        FlowRow(Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            order.toList().forEach { ti ->
                                AssistChip(onClick = { if (picked == null) order.remove(ti) }, label = { Text(item.tokens[ti]) })
                            }
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        orderPool.filter { it !in order }.forEach { ti ->
                            SuggestionChip(onClick = { if (picked == null) order.add(ti) }, label = { Text(item.tokens[ti], style = MaterialTheme.typography.bodyLarge) })
                        }
                    }
                    if (picked == null) Button(
                        onClick = { submit(order.joinToString(" ") { item.tokens[it] }) },
                        enabled = order.size == item.tokens.size, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                    ) { Text("Kontrol et") }
                }
                is QuizItem.Typing -> {
                    OutlinedTextField(
                        value = typed, onValueChange = { if (picked == null) typed = it },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        label = { Text("Cevabını yaz") },
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.None, autoCorrectEnabled = false, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { if (typed.isNotBlank()) submit(typed) })
                    )
                    if (picked == null) Button(onClick = { submit(typed) }, enabled = typed.isNotBlank(), modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Kontrol et") }
                }
            }
    }
    val feedbackPanel: @Composable ColumnScope.() -> Unit = {
    if (picked != null) {
            // Plain if (no exit animation): an animated exit kept rendering the panel with the next question's answer.
    
            val ok = picked?.let { isCorrect(item, it) } ?: false
            Column(
                Modifier.fillMaxWidth().padding(bottom = 16.dp).clip(RoundedCornerShape(20.dp))
                    .background((if (ok) Good else Bad).copy(alpha = 0.14f)).padding(16.dp)
            ) {
                Text(if (ok) "Doğru! +$xpPerCorrect XP" else "Doğru cevap: ${item.answer}", color = if (ok) Good else Bad, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        if (index + 1 >= items.size) { finished = true; onFinish(correct, items.size) } else index++
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = if (ok) Good else Bad)
                ) { Text(if (index + 1 >= items.size) "Bitir" else "Devam") }
            }
        }
    }
    when {
        // Foldable half-open like a laptop: question on the upper half, answers on the lower half.
        fold.tabletop -> Column(Modifier.fillMaxSize()) {
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp), content = header)
            Spacer(Modifier.height(fold.hingeDp))
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) { controls(); feedbackPanel() }
        }
        // Half-open like a book (or a separating vertical hinge): question left, answers right.
        fold.book -> Row(Modifier.fillMaxSize()) {
            Column(Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp), content = header)
            Spacer(Modifier.width(fold.hingeDp + 16.dp))
            Column(Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) { controls(); feedbackPanel() }
        }
        else -> Column(Modifier.fillMaxSize()) {
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                header(); Spacer(Modifier.height(6.dp)); controls()
            }
            feedbackPanel()
        }
    }
}

fun isCorrect(item: QuizItem, value: String): Boolean = when (item) {
    is QuizItem.Choice -> value == item.answer
    is QuizItem.Typing -> normalize(value) == normalize(item.answer) ||
        item.answer.split("/").any { normalize(it) == normalize(value) }
    is QuizItem.Order -> normalize(value) == normalize(item.answer)
}

enum class OptState { Idle, Right, Wrong, Dim }

@Composable
fun OptionButton(text: String, state: OptState, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val border = when (state) { OptState.Right -> Good; OptState.Wrong -> Bad; else -> c.outlineVariant }
    val bg = when (state) { OptState.Right -> Good.copy(alpha = 0.12f); OptState.Wrong -> Bad.copy(alpha = 0.12f); else -> c.surface }
    Surface(
        onClick = onClick, enabled = state == OptState.Idle,
        shape = RoundedCornerShape(16.dp), color = bg, border = BorderStroke(2.dp, border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(text, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge,
                color = if (state == OptState.Dim) c.onSurfaceVariant else c.onSurface)
            if (state == OptState.Right) Icon(Icons.Rounded.CheckCircle, null, tint = Good)
            if (state == OptState.Wrong) Icon(Icons.Rounded.Cancel, null, tint = Bad)
        }
    }
}

@Composable
fun ResultView(correct: Int, total: Int, xp: Int, extra: @Composable ColumnScope.() -> Unit = {}) {
    val env = LocalEnv.current
    val pct = if (total == 0) 0 else correct * 100 / total
    CenteredScroll(Modifier.fillMaxSize()) {
        Icon(if (pct >= 70) Icons.Rounded.EmojiEvents else Icons.Rounded.Refresh, null, Modifier.size(84.dp), tint = if (pct >= 70) Accent else MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(12.dp))
        Text(when { pct >= 90 -> "Mükemmel!"; pct >= 70 -> "Harika iş!"; pct >= 50 -> "İyi gidiyorsun"; else -> "Biraz daha pratik" }, style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(6.dp))
        Text("$correct / $total doğru · %$pct", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("+$xp XP", style = MaterialTheme.typography.titleLarge, color = Accent, modifier = Modifier.padding(top = 8.dp))
        Spacer(Modifier.height(24.dp))
        extra()
        Button(onClick = { env.back() }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Tamam") }
    }
}

@Composable
fun EmptyNote(text: String) {
    Text(text, Modifier.fillMaxWidth().padding(24.dp), textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

/** A column that centres its content vertically but scrolls when the screen is too short (landscape, large fonts). */
@Composable
fun CenteredScroll(modifier: Modifier = Modifier, padding: Dp = 16.dp, content: @Composable ColumnScope.() -> Unit) {
    BoxWithConstraints(modifier) {
        val h = maxHeight
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = h).padding(padding),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center, content = content
        )
    }
}
