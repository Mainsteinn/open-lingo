package dev.mainstein.openlingo.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import dev.mainstein.openlingo.data.Content
import dev.mainstein.openlingo.data.Speech
import dev.mainstein.openlingo.data.Store
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class NavTab(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

private val TABS = listOf(
    NavTab("home", "Bugün", Icons.Rounded.Home),
    NavTab("learn", "Öğren", Icons.Rounded.School),
    NavTab("review", "Tekrar", Icons.Rounded.Style),
    NavTab("profile", "Profil", Icons.Rounded.Person)
)

@Composable
fun App(store: Store, speech: Speech) {
    val ctx = LocalContext.current
    val content by produceState<Content?>(null) { value = withContext(Dispatchers.IO) { store.warmUp(); Content.load(ctx) } }
    LingoTheme(store.theme) {
        val c = content
        if (c == null) {
            Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                Box(contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            }
            return@LingoTheme
        }
        val nav = rememberNavController()
        val env = remember(c, nav) { Env(c, store, speech, nav) }
        val fold = rememberFoldState()
        val wide = LocalConfiguration.current.screenWidthDp >= 600
        CompositionLocalProvider(LocalEnv provides env, LocalFold provides fold) {
            val entry by nav.currentBackStackEntryAsState()
            val current = entry?.destination?.route
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets(0),
                bottomBar = {
                    if (!wide && TABS.any { it.route == current }) {
                        PillNavBar(current) { route ->
                            nav.navigate(route) {
                                popUpTo("home") { saveState = true }
                                launchSingleTop = true; restoreState = true
                            }
                        }
                    }
                }
            ) { pad ->
              // Tablets and unfolded foldables get a side rail instead of a bottom bar.
              Row(Modifier.padding(pad)) {
                if (wide && TABS.any { it.route == current }) {
                    NavigationRail(Modifier.fillMaxHeight().systemBarsPadding(), containerColor = MaterialTheme.colorScheme.surface) {
                        Spacer(Modifier.weight(1f))
                        TABS.forEach { tab ->
                            NavigationRailItem(
                                selected = current == tab.route,
                                onClick = {
                                    nav.navigate(tab.route) { popUpTo("home") { saveState = true }; launchSingleTop = true; restoreState = true }
                                },
                                icon = { Icon(tab.icon, null) },
                                label = { Text(tab.label) }
                            )
                        }
                        Spacer(Modifier.weight(1f))
                    }
                }
                NavHost(nav, startDestination = if (store.onboarded) "home" else "welcome", modifier = Modifier.weight(1f)) {
                    composable("welcome") { WelcomeScreen() }
                    composable("home") { HomeScreen() }
                    composable("learn") { LearnScreen() }
                    composable("review") { ReviewScreen() }
                    composable("profile") { ProfileScreen() }
                    composable("level/{lvl}") { LevelScreen(it.arguments?.getString("lvl") ?: "A1") }
                    composable("topic/{lvl}/{i}", listOf(navArgument("i") { type = NavType.IntType })) {
                        TopicScreen(it.arguments?.getString("lvl") ?: "A1", it.arguments?.getInt("i") ?: 0)
                    }
                    composable("cards/{lvl}/{i}", listOf(navArgument("i") { type = NavType.IntType })) {
                        FlashcardScreen(it.arguments?.getString("lvl") ?: "A1", it.arguments?.getInt("i") ?: 0)
                    }
                    composable("quiz/{lvl}/{i}", listOf(navArgument("i") { type = NavType.IntType })) {
                        VocabQuizScreen(it.arguments?.getString("lvl") ?: "A1", it.arguments?.getInt("i") ?: -1)
                    }
                    composable("listen/{lvl}") { ListeningScreen(it.arguments?.getString("lvl") ?: "A1") }
                    composable("lesson/{id}") { LessonScreen(it.arguments?.getString("id") ?: "") }
                    composable("lessonquiz/{id}") { LessonQuizScreen(it.arguments?.getString("id") ?: "") }
                    composable("reading/{id}") { ReadingScreen(it.arguments?.getString("id") ?: "") }
                    composable("readingquiz/{id}") { ReadingQuizScreen(it.arguments?.getString("id") ?: "") }
                    composable("reviewsession") { ReviewSession() }
                    composable("placement") { PlacementScreen() }
                    composable("dictionary") { DictionaryScreen() }
                    composable("phrases") { PhrasesScreen() }
                    composable("phrases/{i}", listOf(navArgument("i") { type = NavType.IntType })) { PhraseCategoryScreen(it.arguments?.getInt("i") ?: 0) }
                    composable("irregular") { IrregularScreen() }
                    composable("irregularquiz") { IrregularQuizScreen() }
                    composable("order/{lvl}") { SentenceOrderScreen(it.arguments?.getString("lvl") ?: "A1") }
                    composable("mistakes") { MistakesScreen() }
                    composable("levelquiz/{lvl}") { LevelExamScreen(it.arguments?.getString("lvl") ?: "A1") }
                }
              }
            }
        }
    }
}

/** Floating capsule navigation: the selected tab expands into a filled pill with its label. */
@Composable
private fun PillNavBar(current: String?, onSelect: (String) -> Unit) {
    val store = LocalEnv.current.store
    val cs = MaterialTheme.colorScheme
    Box(Modifier.fillMaxWidth().navigationBarsPadding().padding(start = 16.dp, end = 16.dp, bottom = 12.dp, top = 4.dp), contentAlignment = Alignment.Center) {
        Surface(shape = CircleShape, color = cs.surface, shadowElevation = 6.dp, tonalElevation = 0.dp, modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth()) {
            Row(Modifier.padding(6.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                TABS.forEach { tab ->
                    val selected = current == tab.route
                    val bg by animateColorAsState(if (selected) cs.onSurface else Color.Transparent, label = "pill")
                    val fg = if (selected) cs.surface else cs.onSurfaceVariant
                    Row(
                        Modifier.clip(CircleShape).background(bg)
                            .selectable(selected = selected, role = Role.Tab, onClick = { onSelect(tab.route) })
                            .heightIn(min = 48.dp).padding(horizontal = if (selected) 18.dp else 14.dp)
                            .animateContentSize(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val icon = @Composable { Icon(tab.icon, if (selected) null else tab.label, tint = fg) }
                        if (tab.route == "review") {
                            val due = remember(store.tick) { store.dueCount() }
                            BadgedBox(badge = { if (due > 0 && !selected) Badge { Text(if (due > 99) "99+" else "$due") } }) { icon() }
                        } else icon()
                        if (selected) {
                            Spacer(Modifier.width(8.dp))
                            Text(tab.label, color = fg, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}
