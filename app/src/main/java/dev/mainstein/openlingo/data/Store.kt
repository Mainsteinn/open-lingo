package dev.mainstein.openlingo.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import java.time.LocalDate
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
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

/**
 * Progress storage. All reads are served from an in-memory cache that is loaded once on a
 * background thread ([warmUp]); writes update the cache immediately and are persisted to SQLite
 * on a single background thread, so the UI thread never touches the disk after start-up.
 * Every SQL statement uses bound arguments.
 */
class Store(ctx: Context) : SQLiteOpenHelper(ctx.applicationContext, "lingo.db", null, 1) {
    private val prefs = ctx.applicationContext.getSharedPreferences("settings", Context.MODE_PRIVATE)
    private val io = Executors.newSingleThreadExecutor()
    private val cardCache = ConcurrentHashMap<String, Card>()
    private val xpCache = ConcurrentHashMap<String, Int>()
    private val doneCache = ConcurrentHashMap<String, Int>()
    @Volatile private var loaded = false

    /** Bumped on every write so composables re-read. */
    var tick by mutableIntStateOf(0)
        private set

    private fun changed() { tick++ }

    init { setWriteAheadLoggingEnabled(true) }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE cards(id TEXT PRIMARY KEY, ease REAL, ivl INTEGER, reps INTEGER, lapses INTEGER, due INTEGER)")
        db.execSQL("CREATE TABLE xp(day TEXT PRIMARY KEY, amount INTEGER)")
        db.execSQL("CREATE TABLE done(id TEXT PRIMARY KEY, score INTEGER, ts INTEGER)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}

    /** Loads the whole progress database into memory. Call off the main thread. */
    @Synchronized
    fun warmUp() {
        if (loaded) return
        val db = readableDatabase
        db.rawQuery("SELECT id,ease,ivl,reps,lapses,due FROM cards", null).use { c ->
            while (c.moveToNext()) cardCache[c.getString(0)] = Card(c.getString(0), c.getDouble(1), c.getInt(2), c.getInt(3), c.getInt(4), c.getLong(5))
        }
        db.rawQuery("SELECT day,amount FROM xp", null).use { c -> while (c.moveToNext()) xpCache[c.getString(0)] = c.getInt(1) }
        db.rawQuery("SELECT id,score FROM done", null).use { c -> while (c.moveToNext()) doneCache[c.getString(0)] = c.getInt(1) }
        loaded = true
    }

    private fun persist(block: (SQLiteDatabase) -> Unit) {
        io.execute { try { block(writableDatabase) } catch (_: Exception) { } }
    }

    // ---------- settings ----------
    var onboarded: Boolean
        get() = prefs.getBoolean("onboarded", false)
        set(v) { prefs.edit().putBoolean("onboarded", v).apply(); changed() }
    var level: String
        get() = prefs.getString("level", "A1")?.takeIf { it in LEVELS } ?: "A1"
        set(v) { if (v in LEVELS) { prefs.edit().putString("level", v).apply(); changed() } }
    var dailyGoal: Int
        get() = prefs.getInt("goal", 30).coerceIn(5, 500)
        set(v) { prefs.edit().putInt("goal", v).apply(); changed() }
    var accent: String
        get() = if (prefs.getString("accent", "US") == "UK") "UK" else "US"
        set(v) { prefs.edit().putString("accent", v).apply(); changed() }
    var rate: Float
        get() = prefs.getFloat("rate", 0.9f).coerceIn(0.5f, 1.5f)
        set(v) { prefs.edit().putFloat("rate", v).apply(); changed() }
    /** 0 system, 1 light, 2 dark. Backed by its own state so only the theme recomposes when it changes. */
    private var themeState by mutableIntStateOf(prefs.getInt("theme", 0).coerceIn(0, 2))
    var theme: Int
        get() = themeState
        set(v) { themeState = v.coerceIn(0, 2); prefs.edit().putInt("theme", themeState).apply(); changed() }
    var autoPlay: Boolean
        get() = prefs.getBoolean("autoplay", true)
        set(v) { prefs.edit().putBoolean("autoplay", v).apply(); changed() }

    // ---------- cards ----------
    fun card(id: String): Card? = cardCache[id]
    fun cards(): Collection<Card> = cardCache.values
    fun cardIds(): Set<String> = cardCache.keys
    fun dueCards(now: Long = System.currentTimeMillis()): List<Card> = cardCache.values.filter { it.due <= now }.sortedBy { it.due }
    fun dueCount(now: Long = System.currentTimeMillis()): Int = cardCache.values.count { it.due <= now }

    fun saveCard(c: Card) {
        cardCache[c.id] = c
        changed()
        persist { db ->
            db.insertWithOnConflict("cards", null, ContentValues().apply {
                put("id", c.id); put("ease", c.ease); put("ivl", c.ivl)
                put("reps", c.reps); put("lapses", c.lapses); put("due", c.due)
            }, SQLiteDatabase.CONFLICT_REPLACE)
        }
    }

    /** Adds a new word to the review deck (due now) unless it already exists. */
    fun addCard(id: String, known: Boolean = false) {
        if (cardCache.containsKey(id)) return
        val now = System.currentTimeMillis()
        saveCard(if (known) Card(id, 2.6, 30, 3, 0, now + 30 * Srs.DAY) else Card(id, 2.5, 0, 0, 0, now))
    }

    /** Marks a word as answered wrongly: it becomes due now and is tagged as a mistake. */
    fun markWrong(id: String) {
        val c = cardCache[id] ?: Card(id, 2.5, 0, 0, 0, 0)
        saveCard(c.copy(due = System.currentTimeMillis(), lapses = c.lapses + 1, ivl = 0, reps = 0, ease = max(1.3, c.ease - 0.2)))
    }

    // ---------- xp & streak ----------
    fun addXp(amount: Int) {
        if (amount <= 0) return
        val day = LocalDate.now().toString()
        val total = (xpCache[day] ?: 0) + amount
        xpCache[day] = total
        changed()
        persist { db -> db.insertWithOnConflict("xp", null, ContentValues().apply { put("day", day); put("amount", total) }, SQLiteDatabase.CONFLICT_REPLACE) }
    }

    fun xpByDay(): Map<String, Int> = xpCache
    fun todayXp(): Int = xpCache[LocalDate.now().toString()] ?: 0
    fun totalXp(): Int = xpCache.values.sum()

    fun streak(): Int {
        var d = LocalDate.now()
        if ((xpCache[d.toString()] ?: 0) <= 0) d = d.minusDays(1)
        var n = 0
        while ((xpCache[d.toString()] ?: 0) > 0) { n++; d = d.minusDays(1) }
        return n
    }

    fun bestStreak(): Int {
        val days = xpCache.filterValues { it > 0 }.keys.mapNotNull { runCatching { LocalDate.parse(it) }.getOrNull() }.sorted()
        var best = 0; var cur = 0; var prev: LocalDate? = null
        for (d in days) {
            cur = if (prev != null && prev.plusDays(1) == d) cur + 1 else 1
            best = max(best, cur); prev = d
        }
        return best
    }

    // ---------- completed lessons/readings/tests ----------
    fun markDone(id: String, score: Int) {
        val best = max(doneCache[id] ?: -1, score)
        doneCache[id] = best
        changed()
        persist { db ->
            db.insertWithOnConflict("done", null, ContentValues().apply {
                put("id", id); put("score", best); put("ts", System.currentTimeMillis())
            }, SQLiteDatabase.CONFLICT_REPLACE)
        }
    }

    fun doneScore(id: String): Int? = doneCache[id]
    fun doneIds(): Set<String> = doneCache.keys

    fun reset() {
        cardCache.clear(); xpCache.clear(); doneCache.clear()
        prefs.edit().clear().apply()
        themeState = 0
        changed()
        persist { db -> db.execSQL("DELETE FROM cards"); db.execSQL("DELETE FROM xp"); db.execSQL("DELETE FROM done") }
    }
}
