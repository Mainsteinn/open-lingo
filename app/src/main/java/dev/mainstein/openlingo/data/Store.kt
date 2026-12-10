package dev.mainstein.openlingo.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import java.time.LocalDate
import kotlin.math.max
import kotlin.math.roundToInt

data class Card(
    val id: String, val ease: Double, val ivl: Int, val reps: Int, val lapses: Int, val due: Long
)

/** Spaced repetition (SM-2 variant). grade: 0 again, 1 hard, 2 good, 3 easy */
object Srs {
    const val DAY = 86_400_000L
    fun next(c: Card, grade: Int, now: Long = System.currentTimeMillis()): Card {
        if (grade == 0) {
            return c.copy(ease = max(1.3, c.ease - 0.2), ivl = 0, reps = 0, lapses = c.lapses + 1, due = now + 10 * 60_000L)
        }
        val reps = c.reps + 1
        val ivl = when (reps) {
            1 -> if (grade == 3) 3 else 1
            2 -> when (grade) { 1 -> 3; 3 -> 8; else -> 6 }
            else -> max(c.ivl + 1, (c.ivl * c.ease * when (grade) { 1 -> 0.8; 3 -> 1.3; else -> 1.0 }).roundToInt())
        }
        val ease = max(1.3, c.ease + when (grade) { 1 -> -0.15; 3 -> 0.15; else -> 0.0 })
        return Card(c.id, ease, ivl, reps, c.lapses, now + ivl * DAY)
    }

    fun label(c: Card, grade: Int): String {
        val n = next(c, grade, 0)
        return if (n.ivl == 0) "10 dk" else if (n.ivl < 30) "${n.ivl} g" else "${n.ivl / 30} ay"
    }
}

class Store(ctx: Context) : SQLiteOpenHelper(ctx, "lingo.db", null, 1) {
    private val prefs = ctx.getSharedPreferences("settings", Context.MODE_PRIVATE)

    /** Bumped on every write so composables re-read. */
    var tick by mutableIntStateOf(0)
        private set

    private fun changed() { tick++ }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE cards(id TEXT PRIMARY KEY, ease REAL, ivl INTEGER, reps INTEGER, lapses INTEGER, due INTEGER)")
        db.execSQL("CREATE TABLE xp(day TEXT PRIMARY KEY, amount INTEGER)")
        db.execSQL("CREATE TABLE done(id TEXT PRIMARY KEY, score INTEGER, ts INTEGER)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}

    // ---------- settings ----------
    var onboarded: Boolean
        get() = prefs.getBoolean("onboarded", false)
        set(v) { prefs.edit().putBoolean("onboarded", v).apply(); changed() }
    var level: String
        get() = prefs.getString("level", "A1") ?: "A1"
        set(v) { prefs.edit().putString("level", v).apply(); changed() }
    var dailyGoal: Int
        get() = prefs.getInt("goal", 30)
        set(v) { prefs.edit().putInt("goal", v).apply(); changed() }
    var accent: String
        get() = prefs.getString("accent", "US") ?: "US"
        set(v) { prefs.edit().putString("accent", v).apply(); changed() }
    var rate: Float
        get() = prefs.getFloat("rate", 0.9f)
        set(v) { prefs.edit().putFloat("rate", v).apply(); changed() }
    var theme: Int // 0 system, 1 light, 2 dark
        get() = prefs.getInt("theme", 0)
        set(v) { prefs.edit().putInt("theme", v).apply(); changed() }
    var autoPlay: Boolean
        get() = prefs.getBoolean("autoplay", true)
        set(v) { prefs.edit().putBoolean("autoplay", v).apply(); changed() }

    // ---------- cards ----------
    private fun cardFrom(c: android.database.Cursor) =
        Card(c.getString(0), c.getDouble(1), c.getInt(2), c.getInt(3), c.getInt(4), c.getLong(5))

    fun card(id: String): Card? = readableDatabase.rawQuery(
        "SELECT id,ease,ivl,reps,lapses,due FROM cards WHERE id=?", arrayOf(id)
    ).use { if (it.moveToFirst()) cardFrom(it) else null }

    fun cards(): List<Card> = readableDatabase.rawQuery(
        "SELECT id,ease,ivl,reps,lapses,due FROM cards", null
    ).use { c -> buildList { while (c.moveToNext()) add(cardFrom(c)) } }

    fun dueCards(now: Long = System.currentTimeMillis()): List<Card> = readableDatabase.rawQuery(
        "SELECT id,ease,ivl,reps,lapses,due FROM cards WHERE due<=? ORDER BY due", arrayOf(now.toString())
    ).use { c -> buildList { while (c.moveToNext()) add(cardFrom(c)) } }

    fun saveCard(c: Card) {
        writableDatabase.insertWithOnConflict("cards", null, ContentValues().apply {
            put("id", c.id); put("ease", c.ease); put("ivl", c.ivl)
            put("reps", c.reps); put("lapses", c.lapses); put("due", c.due)
        }, SQLiteDatabase.CONFLICT_REPLACE)
        changed()
    }

    /** Adds a new word to the review deck (due now) unless it already exists. */
    fun addCard(id: String, known: Boolean = false) {
        if (card(id) != null) return
        val now = System.currentTimeMillis()
        saveCard(if (known) Card(id, 2.6, 30, 3, 0, now + 30 * Srs.DAY) else Card(id, 2.5, 0, 0, 0, now))
    }

    // ---------- xp & streak ----------
    fun addXp(amount: Int) {
        if (amount <= 0) return
        val day = LocalDate.now().toString()
        val db = writableDatabase
        val cur = db.rawQuery("SELECT amount FROM xp WHERE day=?", arrayOf(day)).use { if (it.moveToFirst()) it.getInt(0) else 0 }
        db.insertWithOnConflict("xp", null, ContentValues().apply { put("day", day); put("amount", cur + amount) }, SQLiteDatabase.CONFLICT_REPLACE)
        changed()
    }

    fun xpByDay(): Map<String, Int> = readableDatabase.rawQuery("SELECT day,amount FROM xp", null)
        .use { c -> buildMap { while (c.moveToNext()) put(c.getString(0), c.getInt(1)) } }

    fun todayXp(): Int = xpByDay()[LocalDate.now().toString()] ?: 0
    fun totalXp(): Int = xpByDay().values.sum()

    fun streak(): Int {
        val days = xpByDay().filterValues { it > 0 }.keys
        var d = LocalDate.now()
        if (d.toString() !in days) d = d.minusDays(1)
        var n = 0
        while (d.toString() in days) { n++; d = d.minusDays(1) }
        return n
    }

    fun bestStreak(): Int {
        val days = xpByDay().filterValues { it > 0 }.keys.map { LocalDate.parse(it) }.sorted()
        var best = 0; var cur = 0; var prev: LocalDate? = null
        for (d in days) {
            cur = if (prev != null && prev.plusDays(1) == d) cur + 1 else 1
            best = max(best, cur); prev = d
        }
        return best
    }

    // ---------- completed lessons/readings/tests ----------
    fun markDone(id: String, score: Int) {
        val old = doneScore(id) ?: -1
        writableDatabase.insertWithOnConflict("done", null, ContentValues().apply {
            put("id", id); put("score", max(old, score)); put("ts", System.currentTimeMillis())
        }, SQLiteDatabase.CONFLICT_REPLACE)
        changed()
    }

    fun doneScore(id: String): Int? = readableDatabase.rawQuery("SELECT score FROM done WHERE id=?", arrayOf(id))
        .use { if (it.moveToFirst()) it.getInt(0) else null }

    fun doneIds(): Set<String> = readableDatabase.rawQuery("SELECT id FROM done", null)
        .use { c -> buildSet { while (c.moveToNext()) add(c.getString(0)) } }

    fun reset() {
        writableDatabase.execSQL("DELETE FROM cards")
        writableDatabase.execSQL("DELETE FROM xp")
        writableDatabase.execSQL("DELETE FROM done")
        prefs.edit().clear().apply()
        changed()
    }
}
