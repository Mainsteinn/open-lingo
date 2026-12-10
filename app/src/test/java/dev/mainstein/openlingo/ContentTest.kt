package dev.mainstein.openlingo

import dev.mainstein.openlingo.data.Content
import dev.mainstein.openlingo.data.LEVELS
import dev.mainstein.openlingo.data.Question
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Checks that every bundled content file parses and every question is answerable. */
class ContentTest {
    private val root = listOf("src/main/assets/content", "app/src/main/assets/content").map(::File).first { it.exists() }
    private fun lines(path: String) = File(root, path).readLines()

    private fun check(where: String, q: Question) {
        assertTrue("$where: answer missing from options: ${q.prompt}", q.answer in q.options)
        assertTrue("$where: needs 3+ distinct options: ${q.prompt}", q.options.distinct().size >= 3)
    }

    @Test fun allContentParses() {
        for (l in LEVELS) {
            val topics = Content.parseVocab(l, lines("vocab/$l.txt"))
            assertTrue("$l vocab", topics.sumOf { it.words.size } >= 60)
            assertTrue("$l duplicate words", topics.flatMap { it.words }.groupBy { it.id }.all { it.value.size == 1 })
            val lessons = Content.parseLessons(l, lines("grammar/$l.txt"))
            assertTrue("$l lessons", lessons.size >= 5)
            lessons.forEach { les ->
                assertTrue("${les.id} has questions", les.questions.size >= 3)
                les.questions.forEach { check(les.id, it) }
            }
            val readings = Content.parseReadings(l, lines("reading/$l.txt"))
            assertTrue("$l readings", readings.size >= 2)
            readings.forEach { r -> r.questions.forEach { check(r.id, it) } }
        }
        assertTrue(Content.parsePhrases(lines("phrases.txt")).size > 50)
    }
}
