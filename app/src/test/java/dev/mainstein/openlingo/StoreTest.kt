package dev.mainstein.openlingo

import androidx.test.core.app.ApplicationProvider
import dev.mainstein.openlingo.data.Card
import dev.mainstein.openlingo.data.Srs
import dev.mainstein.openlingo.data.Store
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class StoreTest {
    private val fresh = Card("w", 2.5, 0, 0, 0, 0)

    @Test fun srsIntervalsGrowAndResetOnFail() {
        val a = Srs.next(fresh, 2, 0)
        val b = Srs.next(a, 2, 0)
        val c = Srs.next(b, 2, 0)
        assertEquals(1, a.ivl); assertEquals(6, b.ivl); assertTrue(c.ivl > b.ivl)
        val failed = Srs.next(c, 0, 0)
        assertEquals(0, failed.ivl); assertEquals(0, failed.reps); assertEquals(1, failed.lapses)
        assertTrue(failed.ease >= 1.3)
    }

    @Test fun easeNeverDropsBelowFloor() {
        var card = fresh
        repeat(20) { card = Srs.next(card, 0, 0) }
        assertEquals(1.3, card.ease, 1e-9)
    }

    @Test fun xpStreakAndMistakes() {
        val store = Store(ApplicationProvider.getApplicationContext())
        store.warmUp()
        store.reset()
        assertEquals(0, store.streak())
        store.addXp(10); store.addXp(5); store.addXp(-3)
        assertEquals(15, store.todayXp())
        assertEquals(1, store.streak())
        store.addCard("x")
        store.markWrong("x")
        assertEquals(1, store.dueCount(System.currentTimeMillis() + 1))
        store.level = "Z9"
        assertTrue(store.level in dev.mainstein.openlingo.data.LEVELS)
        store.dailyGoal = 100_000
        assertEquals(500, store.dailyGoal)
    }
}
