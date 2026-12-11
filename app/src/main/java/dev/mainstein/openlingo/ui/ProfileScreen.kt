@file:OptIn(ExperimentalLayoutApi::class)

package dev.mainstein.openlingo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.os.Build
import dev.mainstein.openlingo.Reminder
import androidx.compose.ui.unit.dp
import dev.mainstein.openlingo.data.LEVELS
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ProfileScreen() {
    val env = LocalEnv.current
    val s = env.store
    val tick = s.tick
    val xp = remember(tick) { s.xpByDay() }
    val cards = remember(tick) { s.cards().toList() }
    val done = remember(tick) { s.doneIds() }
    var confirmReset by remember { mutableStateOf(false) }
    val ctx = LocalContext.current
    var remindOn by remember { mutableStateOf(Reminder.enabled(ctx)) }
    var remindHour by remember { mutableIntStateOf(Reminder.hour(ctx)) }
    val askPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        remindOn = granted; Reminder.set(ctx, granted, remindHour)
    }
    val tr = Locale.forLanguageTag("tr")

    Screen("Profil", back = false) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Stat("${s.streak()}", "Gün serisi", Icons.Rounded.LocalFireDepartment, Accent, Modifier.weight(1f))
                Stat("${xp.values.sum()}", "Toplam XP", Icons.Rounded.Bolt, MaterialTheme.colorScheme.primary, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Stat("${cards.size}", "Kelime", Icons.Rounded.Translate, MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                Stat("${done.count { !it.startsWith("exam:") && it != "placement" }}", "Ders/okuma", Icons.Rounded.School, Good, Modifier.weight(1f))
                Stat("${s.bestStreak()}", "En iyi seri", Icons.Rounded.EmojiEvents, Accent, Modifier.weight(1f))
            }
        }
        item {
            Panel {
                Text("Son 7 gün", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(12.dp))
                val days = (6 downTo 0).map { LocalDate.now().minusDays(it.toLong()) }
                val max = (days.maxOf { xp[it.toString()] ?: 0 }).coerceAtLeast(s.dailyGoal)
                Row(Modifier.fillMaxWidth().height(140.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                    days.forEach { d ->
                        val v = xp[d.toString()] ?: 0
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("$v", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Box(
                                Modifier.padding(top = 4.dp).width(22.dp).height((100f * v / max).roundToInt().coerceAtLeast(4).dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (v >= s.dailyGoal) Good else if (v > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                            )
                            Text(d.dayOfWeek.getDisplayName(TextStyle.SHORT, tr), style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }
        item {
            Panel {
                Text("Seviye ilerlemesi", style = MaterialTheme.typography.titleMedium)
                LEVELS.forEach { l ->
                    val ids = env.content.words(l).map { it.id }.toSet()
                    val n = cards.count { it.id in ids }
                    Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        LevelBadge(l, 28); Spacer(Modifier.width(10.dp))
                        LinearProgressIndicator(progress = { if (ids.isEmpty()) 0f else n / ids.size.toFloat() }, Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(4.dp)), color = levelColor(l), drawStopIndicator = {})
                        Spacer(Modifier.width(10.dp))
                        Text(if ("exam:$l" in done) "✓" else "$n/${ids.size}", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
        item { SectionTitle("Ayarlar") }
        item {
            Panel {
                Text("Seviyem", style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LEVELS.forEach { l -> FilterChip(selected = s.level == l, onClick = { s.level = l }, label = { Text(l) }) }
                }
                Spacer(Modifier.height(12.dp))
                Text("Günlük hedef", style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(10 to "Rahat", 30 to "Normal", 50 to "Ciddi", 100 to "Yoğun").forEach { (g, n) ->
                        FilterChip(selected = s.dailyGoal == g, onClick = { s.dailyGoal = g }, label = { Text("$n · $g XP") })
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("Telaffuz aksanı", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = s.accent == "US", onClick = { s.accent = "US"; env.say("Hello, how are you?") }, label = { Text("Amerikan") })
                    FilterChip(selected = s.accent == "UK", onClick = { s.accent = "UK"; env.say("Hello, how are you?") }, label = { Text("İngiliz") })
                }
                Spacer(Modifier.height(12.dp))
                Text("Konuşma hızı: ${"%.1f".format(s.rate)}x", style = MaterialTheme.typography.titleMedium)
                Slider(value = s.rate, onValueChange = { s.rate = (it * 10).roundToInt() / 10f }, valueRange = 0.5f..1.3f, steps = 7,
                    onValueChangeFinished = { env.say("This is how fast I will speak.") })
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Kelimeleri otomatik seslendir", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                    Switch(checked = s.autoPlay, onCheckedChange = { s.autoPlay = it })
                }
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Günlük hatırlatma", style = MaterialTheme.typography.titleMedium)
                        Text("Hedefini tamamlamadıysan bildirim gönderir", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = remindOn, onCheckedChange = { on ->
                        if (on && Build.VERSION.SDK_INT >= 33) askPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                        else { remindOn = on; Reminder.set(ctx, on, remindHour) }
                    })
                }
                if (remindOn) FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(9, 13, 18, 20, 22).forEach { h ->
                        FilterChip(selected = remindHour == h, onClick = { remindHour = h; Reminder.set(ctx, true, h) }, label = { Text("%02d:00".format(h)) })
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("Tema", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Sistem", "Açık", "Koyu").forEachIndexed { i, n -> FilterChip(selected = s.theme == i, onClick = { s.theme = i }, label = { Text(n) }) }
                }
            }
        }
        item {
            Panel(color = MaterialTheme.colorScheme.surfaceVariant) {
                Text("Ses çalışmıyor mu?", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Telaffuz, telefonunun metin okuma motorunu kullanır. Ayarlar > Erişilebilirlik > Metin okuma çıkışı bölümünden İngilizce ses paketinin yüklü olduğundan emin ol. Paket bir kez indirildikten sonra internetsiz çalışır.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item {
            OutlinedButton(onClick = { confirmReset = true }, Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = Bad)) {
                Text("Tüm ilerlemeyi sıfırla")
            }
        }
        item {
            Text("Open Lingo · Mainstein\nTamamen çevrimdışı, reklamsız, veri toplamaz.", Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    if (confirmReset) AlertDialog(
        onDismissRequest = { confirmReset = false },
        title = { Text("İlerleme sıfırlansın mı?") },
        text = { Text("Kelime destesi, XP, seri ve tamamlanan dersler silinir. Bu işlem geri alınamaz.") },
        confirmButton = { TextButton(onClick = { s.reset(); Reminder.schedule(ctx); remindOn = false; confirmReset = false; env.nav.navigate("welcome") { popUpTo(0) } }) { Text("Sıfırla", color = Bad) } },
        dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Vazgeç") } }
    )
}
