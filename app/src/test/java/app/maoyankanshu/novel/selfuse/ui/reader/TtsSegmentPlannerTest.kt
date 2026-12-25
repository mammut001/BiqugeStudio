package app.maoyankanshu.novel.selfuse.ui.reader

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/** JVM tests for [TtsSegmentPlanner] with fake analyzers. */
class TtsSegmentPlannerTest {

    private data class Call(val from: Int, val to: Int, val names: Set<String>)

    private class FakeAnalyzer(private val spans: List<TtsRoleSpan> = emptyList()) {
        val calls = ArrayList<Call>()

        fun analyze(text: String, from: Int, to: Int, knownNames: Set<String>): List<TtsRoleSpan> {
            assertTrue(from >= 0 && from <= to && to <= text.length)
            calls.add(Call(from, to, knownNames))
            return spans
        }
    }

    private val roles = TtsVoicePlan(enabled = true)
    private val narrator = TtsVoicePlan.NARRATOR

    private fun planner(
        fake: FakeAnalyzer,
        window: (String, Int) -> IntRange = { text, _ -> 0 until text.length },
    ) = TtsSegmentPlanner(fake::analyze, window)

    private fun narration(start: Int, end: Int) =
        TtsRoleSpan(start, end, TtsSpeechKind.NARRATION)

    private fun male(start: Int, end: Int, speaker: String? = null) =
        TtsRoleSpan(start, end, TtsSpeechKind.DIALOGUE, speaker, TtsGender.MALE)

    private fun female(start: Int, end: Int) =
        TtsRoleSpan(start, end, TtsSpeechKind.DIALOGUE, null, TtsGender.FEMALE)

    private fun drain(planner: TtsSegmentPlanner, text: String, plan: TtsVoicePlan): List<TtsSegment> {
        val out = ArrayList<TtsSegment>()
        var offset = 0
        while (out.size <= text.length) {
            val segment = planner.next(text, offset, plan) ?: return out
            assertTrue("offset must advance", segment.endExclusive > offset)
            out.add(segment)
            offset = segment.endExclusive
        }
        fail("planner did not finish")
        return out
    }

    private fun ranges(segments: List<TtsSegment>) = segments.map { it.start to it.endExclusive }

    @Test
    fun disabledPlanReturnsWholeChunksAndNeverAnalyzes() {
        val planner = TtsSegmentPlanner(
            { _, _, _, _ -> throw AssertionError("analyze must not run") },
            { _, _ -> throw AssertionError("window must not run") },
        )
        val text = "天亮了。\n他推开门。"
        assertEquals(
            listOf(
                TtsSegment(0, 5, 0, 4, 0, narrator, TtsSpeechKind.NARRATION, null),
                TtsSegment(5, 10, 5, 10, 5, narrator, TtsSpeechKind.NARRATION, null),
            ),
            drain(planner, text, TtsVoicePlan()),
        )
    }

    @Test
    fun resumingInsideAChunkKeepsItsStartUntilReset() {
        val planner = planner(FakeAnalyzer())
        val text = "一二三四五。"
        assertEquals(0, planner.next(text, 0, TtsVoicePlan())?.chunkStart)

        val resumed = planner.next(text, 2, TtsVoicePlan())
        assertEquals(2, resumed?.start)
        assertEquals(0, resumed?.chunkStart)

        planner.reset()
        assertEquals(2, planner.next(text, 2, TtsVoicePlan())?.chunkStart)
    }

    @Test
    fun punctuationOnlyTextIsSkippedInBothModes() {
        val text = "……\n？！\n好的。\n——"
        val expected = listOf(
            TtsSegment(6, 10, 6, 9, 6, narrator, TtsSpeechKind.NARRATION, null),
        )
        assertEquals(expected, drain(planner(FakeAnalyzer()), text, TtsVoicePlan()))

        val fake = FakeAnalyzer()
        assertEquals(expected, drain(planner(fake), text, roles))
        assertEquals(1, fake.calls.size)
    }

    @Test
    fun nothingLeftGivesNull() {
        val planner = planner(FakeAnalyzer())
        assertNull(planner.next("", 0, roles))
        assertNull(planner.next("好。", 2, roles))
        assertNull(planner.next("好。", 99, roles))
        assertNull(planner.next("  \n　　", 0, roles))
    }

    @Test
    fun differentVoicesSplitAChunk() {
        val text = "他说。“走吧。”“好的。”她点头。"
        val fake = FakeAnalyzer(listOf(narration(0, 3), male(3, 8), female(8, 13), narration(13, 17)))
        val segments = drain(planner(fake), text, roles)

        assertEquals(listOf(0 to 3, 3 to 8, 8 to 13, 13 to 17), ranges(segments))
        assertEquals(listOf(narrator, roles.male, roles.female, narrator), segments.map { it.voice })
        assertEquals(listOf(0, 0, 0, 0), segments.map { it.chunkStart })
        assertEquals(TtsSpeechKind.DIALOGUE, segments[1].kind)
        assertEquals(1, fake.calls.size)
    }

    @Test
    fun followingSpansWithTheSameVoiceMerge() {
        val text = "他说。“走吧。”“好的。”她点头。"
        val fake = FakeAnalyzer(listOf(narration(0, 3), male(3, 8), male(8, 13), narration(13, 17)))
        val segments = drain(planner(fake), text, roles)

        assertEquals(listOf(0 to 3, 3 to 13, 13 to 17), ranges(segments))
    }

    @Test
    fun castVoiceAndSpeakerReachTheSegment() {
        val text = "“走吧。”"
        val plan = TtsVoicePlan(
            enabled = true,
            cast = mapOf("阿青" to TtsCastMember("阿青", voiceName = "v1")),
        )
        val segment = planner(FakeAnalyzer(listOf(male(0, 5, "阿青")))).next(text, 0, plan)

        assertEquals(
            TtsSegment(0, 5, 0, 5, 0, TtsRoleVoice("v1", 1f), TtsSpeechKind.DIALOGUE, "阿青"),
            segment,
        )
    }

    @Test
    fun punctuationPiecesJoinTheSegmentWhateverTheirVoice() {
        val text = "“……”他笑了。“？！”“来。”"
        val fake = FakeAnalyzer(listOf(female(0, 4), narration(4, 8), female(8, 12), male(12, 16)))
        val segments = drain(planner(fake), text, roles)

        assertEquals(
            listOf(
                TtsSegment(0, 12, 0, 12, 0, narrator, TtsSpeechKind.NARRATION, null),
                TtsSegment(12, 16, 12, 16, 0, roles.male, TtsSpeechKind.DIALOGUE, null),
            ),
            segments,
        )
    }

    @Test
    fun segmentsNeverCrossANaturalChunk() {
        val text = "甲。\n乙。"
        val segments = drain(planner(FakeAnalyzer(listOf(male(0, 5)))), text, roles)

        assertEquals(
            listOf(
                TtsSegment(0, 3, 0, 2, 0, roles.male, TtsSpeechKind.DIALOGUE, null),
                TtsSegment(3, 5, 3, 5, 3, roles.male, TtsSpeechKind.DIALOGUE, null),
            ),
            segments,
        )
    }

    @Test
    fun gapsOverlapsAndBrokenSpansStillAdvance() {
        val text = "甲乙丙丁戊己庚辛"
        val fake = FakeAnalyzer(listOf(male(2, 5), female(3, 7), male(7, 6), male(40, 50)))
        val segments = drain(planner(fake), text, roles)

        assertEquals(listOf(0 to 2, 2 to 5, 5 to 7, 7 to 8), ranges(segments))
        assertEquals(listOf(narrator, roles.male, roles.female, narrator), segments.map { it.voice })
    }

    @Test
    fun emptyAnalysisReadsTheChunkAsNarration() {
        val segments = drain(planner(FakeAnalyzer()), "甲乙丙。", roles)

        assertEquals(
            listOf(TtsSegment(0, 4, 0, 4, 0, narrator, TtsSpeechKind.NARRATION, null)),
            segments,
        )
    }

    @Test
    fun surrogatePairsAreNeverSplit() {
        // U+20000 is a Han character outside the basic plane: two chars in a String.
        val rare = "\uD840\uDC00"
        val text = "甲" + rare + "乙"
        val segments = drain(planner(FakeAnalyzer(listOf(male(0, 2), female(2, 4)))), text, roles)
        assertEquals(listOf(0 to 3, 3 to 4), ranges(segments))

        val alone = drain(planner(FakeAnalyzer()), rare + "。", TtsVoicePlan())
        assertEquals(listOf(0 to 3), ranges(alone))
    }

    @Test
    fun windowIsReusedButMovedBeforeItsCutOffTail() {
        val text = "甲乙丙丁。\n".repeat(20) // 20 chunks of 6 chars
        val fake = FakeAnalyzer()
        val planner = planner(fake) { full, offset -> offset until minOf(full.length, offset + 60) }

        assertEquals(20, drain(planner, text, roles).size)
        assertEquals(listOf(0 to 60, 42 to 102, 84 to 120), fake.calls.map { it.from to it.to })

        // Going back to before the window analyzes again.
        planner.next(text, 0, roles)
        assertEquals(4, fake.calls.size)
    }

    @Test
    fun aSpeakersGenderSurvivesALaterWindowAndReset() {
        val text = "“走。”\n“好。”"
        var gender = TtsGender.MALE
        val planner = TtsSegmentPlanner(
            { _, from, to, _ -> listOf(TtsRoleSpan(from, to, TtsSpeechKind.DIALOGUE, "林动", gender)) },
            { full, offset -> offset until full.length },
        )
        assertEquals(roles.male, planner.next(text, 0, roles)?.voice)

        gender = TtsGender.UNKNOWN
        planner.reset()
        assertEquals(roles.male, planner.next(text, 4, roles)?.voice)

        // Another text starts afresh.
        assertEquals(roles.dialogue, planner.next(String(text.toCharArray()), 0, roles)?.voice)
    }

    @Test
    fun newTextInstanceCastNamesOrResetAnalyzeAgain() {
        val text = "甲说了话。"
        val copy = String(text.toCharArray())
        val fake = FakeAnalyzer()
        val planner = planner(fake)

        planner.next(text, 0, roles)
        planner.next(text, 0, roles)
        assertEquals(1, fake.calls.size)

        planner.next(copy, 0, roles)
        assertEquals(2, fake.calls.size)

        val named = TtsVoicePlan(enabled = true, cast = mapOf("阿青" to TtsCastMember("阿青")))
        planner.next(copy, 0, named)
        assertEquals(3, fake.calls.size)
        assertEquals(setOf("阿青"), fake.calls.last().names)

        // Same names with other settings: the spans are still good.
        val changed = TtsVoicePlan(
            enabled = true,
            cast = mapOf("阿青" to TtsCastMember("阿青", TtsGender.FEMALE)),
        )
        planner.next(copy, 0, changed)
        assertEquals(3, fake.calls.size)

        planner.reset()
        planner.next(copy, 0, changed)
        assertEquals(4, fake.calls.size)
    }
}
