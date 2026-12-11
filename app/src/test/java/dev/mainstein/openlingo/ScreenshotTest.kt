package dev.mainstein.openlingo

import android.content.Context
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.compose.ui.test.onAllNodesWithContentDescription
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders the main screens on a phone and a tablet so the UI can be reviewed without a device.
 * Run with: ./gradlew testDebugUnitTest -Proborazzi.test.record=true
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35])
class ScreenshotTest {
    @get:Rule val compose = createEmptyComposeRule()

    private fun launch(level: String = "A2") {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        ctx.getSharedPreferences("settings", Context.MODE_PRIVATE).edit()
            .putBoolean("onboarded", true).putString("level", level).commit()
        ActivityScenario.launch(MainActivity::class.java)
        waitFor("Bugün")
    }

    private fun byText(text: String) = compose.onAllNodesWithText(text, substring = true)
    private fun byDesc(text: String) = compose.onAllNodesWithContentDescription(text)

    private fun waitFor(text: String) = compose.waitUntil(15_000) {
        byText(text).fetchSemanticsNodes().isNotEmpty() || byDesc(text).fetchSemanticsNodes().isNotEmpty()
    }

    /** Taps a visible label, or an icon-only control (such as an unselected nav tab) by its description. */
    private fun tap(text: String) {
        waitFor(text)
        val nodes = if (byDesc(text).fetchSemanticsNodes().isNotEmpty()) byDesc(text) else byText(text)
        nodes.onFirst().performClick()
        compose.waitForIdle()
    }

    private fun shot(name: String) = compose.onRoot().captureRoboImage("build/outputs/roborazzi/$name.png")

    /** Captures what it can; a missing label only ends the walk early instead of failing the build. */
    private fun walk(prefix: String, vararg steps: String) {
        launch()
        shot("$prefix-00")
        steps.forEachIndexed { i, step ->
            val ok = runCatching { tap(step) }.isSuccess
            if (!ok) return
            shot("$prefix-%02d".format(i + 1))
        }
    }

    @Test @Config(qualifiers = "w393dp-h852dp-xxhdpi")
    fun phoneVocab() = walk("phone-vocab", "Öğren", "A2 · Temel", "Alışveriş", "Test et")

    @Test @Config(qualifiers = "w393dp-h852dp-night-xxhdpi")
    fun phoneHomeDark() = walk("phone-home-dark", "Profil")

    @Test @Config(qualifiers = "w393dp-h852dp-night-xxhdpi")
    fun phoneGrammarDark() = walk("phone-grammar", "Öğren", "A1 · Başlangıç", "Gramer", "Olmak", "Alıştırmalara geç")

    @Test @Config(qualifiers = "w393dp-h852dp-xxhdpi")
    fun phonePractice() = walk("phone-practice", "Profil", "Tekrar", "Öğren", "Düzensiz fiiller")

    @Test @Config(qualifiers = "w393dp-h852dp-xxhdpi")
    fun phoneReading() = walk("phone-reading", "Öğren", "B1 · Orta", "Okuma", "Working From Home")

    @Test @Config(qualifiers = "w840dp-h1280dp-xhdpi")
    fun tablet() = walk("tablet", "Öğren", "B2 · Orta üstü", "Pratik", "Cümle kurma")

    @Test @Config(qualifiers = "w780dp-h360dp-xxhdpi")
    fun phoneLandscape() = walk("landscape", "Öğren", "A1 · Başlangıç", "Selamlaşma", "Öğren")
}
