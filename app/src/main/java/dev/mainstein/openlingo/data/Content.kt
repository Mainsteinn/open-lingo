package dev.mainstein.openlingo.data

import androidx.compose.runtime.Immutable
import android.content.Context

val LEVELS = listOf("A1", "A2", "B1", "B2", "C1", "C2")

val LEVEL_INFO = mapOf(
    "A1" to "Başlangıç: temel kelimeler, kendini tanıtma, basit cümleler.",
    "A2" to "Temel: günlük işler, alışveriş, geçmiş ve gelecek zaman.",
    "B1" to "Orta: seyahat, iş, fikir belirtme, bağlaçlar.",
    "B2" to "Orta üstü: tartışma, edilgen yapı, karmaşık cümleler.",
    "C1" to "İleri: akademik dil, deyimler, ince anlam farkları.",
    "C2" to "Ustalık: üslup, nüans, edebi ve resmi ifade."
)

@Immutable
data class Word(
    val id: String, val level: String, val topic: String,
    val en: String, val tr: String, val example: String
)

@Immutable
data class Topic(val level: String, val index: Int, val name: String, val words: List<Word>)

@Immutable
data class Question(val prompt: String, val answer: String, val options: List<String>)

@Immutable
sealed class Block {
    data class Para(val text: String) : Block()
    data class Bullet(val text: String) : Block()
    data class Example(val en: String, val tr: String) : Block()
    data class Heading(val text: String) : Block()
}

@Immutable
data class Lesson(
    val id: String, val level: String, val titleEn: String, val titleTr: String,
    val blocks: List<Block>, val questions: List<Question>
)

@Immutable
data class Reading(
    val id: String, val level: String, val title: String, val titleTr: String,
    val paragraphs: List<String>, val questions: List<Question>
)

@Immutable
data class Phrase(val category: String, val en: String, val tr: String)

@Immutable
data class Verb(val base: String, val past: String, val participle: String, val tr: String)

@Immutable
data class PlacementItem(val level: String, val q: Question)

class Content(
    val topics: Map<String, List<Topic>>,
    val lessons: Map<String, List<Lesson>>,
    val readings: Map<String, List<Reading>>,
    val phrases: List<Phrase>,
    val placement: List<PlacementItem>,
    val verbs: List<Verb>
) {
    val allWords: List<Word> = LEVELS.flatMap { l -> topics[l].orEmpty().flatMap { it.words } }
    val wordById: Map<String, Word> = allWords.associateBy { it.id }
    fun words(level: String) = topics[level].orEmpty().flatMap { it.words }
    fun lesson(id: String) = lessons.values.flatten().firstOrNull { it.id == id }
    fun reading(id: String) = readings.values.flatten().firstOrNull { it.id == id }

    companion object {
        fun load(ctx: Context): Content {
            val am = ctx.assets
            fun read(path: String): List<String> =
                try { am.open(path).bufferedReader().readLines() } catch (e: Exception) { emptyList() }

            val topics = LEVELS.associateWith { lvl -> parseVocab(lvl, read("content/vocab/$lvl.txt")) }
            val lessons = LEVELS.associateWith { lvl -> parseLessons(lvl, read("content/grammar/$lvl.txt")) }
            val readings = LEVELS.associateWith { lvl -> parseReadings(lvl, read("content/reading/$lvl.txt")) }
            val phrases = parsePhrases(read("content/phrases.txt"))
            val placement = read("content/placement.txt").mapNotNull { line ->
                val p = line.split("|").map { it.trim() }
                if (p.size >= 4 && p[0] in LEVELS) PlacementItem(p[0], Question(p[1], p[2], p.drop(2))) else null
            }
            val verbs = read("content/irregular.txt").mapNotNull { line ->
                val p = line.split("|").map { it.trim() }
                if (p.size >= 4) Verb(p[0], p[1], p[2], p[3]) else null
            }
            return Content(topics, lessons, readings, phrases, placement, verbs)
        }

        private fun question(line: String): Question? {
            val p = line.removePrefix("?").split("|").map { it.trim() }.filter { it.isNotEmpty() }
            return if (p.size >= 3) Question(p[0], p[1], p.drop(1)) else null
        }

        fun parseVocab(level: String, lines: List<String>): List<Topic> {
            val out = mutableListOf<Topic>()
            var name = "Genel"
            var words = mutableListOf<Word>()
            fun flush() {
                if (words.isNotEmpty()) out += Topic(level, out.size, name, words)
                words = mutableListOf()
            }
            for (raw in lines) {
                val line = raw.trim()
                if (line.isEmpty()) continue
                if (line.startsWith("#")) { flush(); name = line.trimStart('#').trim(); continue }
                val p = line.split("|").map { it.trim() }
                if (p.size >= 2) words += Word("$level:${p[0]}", level, name, p[0], p[1], p.getOrElse(2) { "" })
            }
            flush()
            return out
        }

        private fun headerParts(line: String) = line.removePrefix("##").split("|").map { it.trim() }

        fun parseLessons(level: String, lines: List<String>): List<Lesson> {
            val out = mutableListOf<Lesson>()
            var head: List<String>? = null
            var blocks = mutableListOf<Block>()
            var qs = mutableListOf<Question>()
            fun flush() {
                val h = head ?: return
                out += Lesson(h[0], level, h.getOrElse(1) { h[0] }, h.getOrElse(2) { "" }, blocks, qs)
                blocks = mutableListOf(); qs = mutableListOf()
            }
            for (raw in lines) {
                val line = raw.trim()
                if (line.isEmpty()) continue
                when {
                    line.startsWith("###") -> blocks += Block.Heading(line.removePrefix("###").trim())
                    line.startsWith("##") -> { flush(); head = headerParts(line) }
                    line.startsWith("?") -> question(line)?.let { qs += it }
                    line.startsWith(">") -> {
                        val t = line.removePrefix(">").trim()
                        val i = t.indexOf(" = ")
                        blocks += if (i > 0) Block.Example(t.substring(0, i).trim(), t.substring(i + 3).trim())
                        else Block.Example(t, "")
                    }
                    line.startsWith("- ") -> blocks += Block.Bullet(line.removePrefix("- ").trim())
                    else -> blocks += Block.Para(line)
                }
            }
            flush()
            return out
        }

        fun parseReadings(level: String, lines: List<String>): List<Reading> {
            val out = mutableListOf<Reading>()
            var head: List<String>? = null
            var paras = mutableListOf<String>()
            var qs = mutableListOf<Question>()
            fun flush() {
                val h = head ?: return
                out += Reading(h[0], level, h.getOrElse(1) { h[0] }, h.getOrElse(2) { "" }, paras, qs)
                paras = mutableListOf(); qs = mutableListOf()
            }
            for (raw in lines) {
                val line = raw.trim()
                if (line.isEmpty()) continue
                when {
                    line.startsWith("##") -> { flush(); head = headerParts(line) }
                    line.startsWith("?") -> question(line)?.let { qs += it }
                    else -> paras += line
                }
            }
            flush()
            return out
        }

        fun parsePhrases(lines: List<String>): List<Phrase> {
            var cat = "Genel"
            val out = mutableListOf<Phrase>()
            for (raw in lines) {
                val line = raw.trim()
                if (line.isEmpty()) continue
                if (line.startsWith("#")) { cat = line.trimStart('#').trim(); continue }
                val p = line.split("|").map { it.trim() }
                if (p.size >= 2) out += Phrase(cat, p[0], p[1])
            }
            return out
        }
    }
}
