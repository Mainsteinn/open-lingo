package dev.mainstein.openlingo.ui

import androidx.compose.foundation.layout.*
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
                        NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                            TABS.forEach { tab ->
                                NavigationBarItem(
                                    selected = current == tab.route,
                                    onClick = {
                                        nav.navigate(tab.route) {
                                            popUpTo("home") { saveState = true }
                                            launchSingleTop = true; restoreState = true
                                        }
                                    },
                                    icon = {
                                        if (tab.route == "review") {
                                            val due = remember(store.tick) { store.dueCount() }
                                            BadgedBox(badge = { if (due > 0) Badge { Text(if (due > 99) "99+" else "$due") } }) { Icon(tab.icon, null) }
                                        } else Icon(tab.icon, null)
                                    },
                                    label = { Text(tab.label) }
                                )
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
