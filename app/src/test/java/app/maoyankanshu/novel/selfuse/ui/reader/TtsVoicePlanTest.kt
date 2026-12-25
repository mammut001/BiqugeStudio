package app.maoyankanshu.novel.selfuse.ui.reader

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TtsVoicePlanTest {
    private fun dialogue(speaker: String? = null, gender: TtsGender = TtsGender.UNKNOWN) =
        TtsRoleSpan(0, 4, TtsSpeechKind.DIALOGUE, speaker, gender)

    private val plan = TtsVoicePlan(
        enabled = true,
        male = TtsRoleVoice("m-voice", 0.9f),
        female = TtsRoleVoice("f-voice", 1.1f),
        dialogue = TtsRoleVoice("", 1.05f),
    )

    @Test
    fun disabledPlanAlwaysUsesTheNarrator() {
        val off = plan.copy(enabled = false)
        assertEquals(TtsVoicePlan.NARRATOR, off.voiceFor(dialogue(gender = TtsGender.MALE)))
    }

    @Test
    fun narrationUsesTheNarratorAndDialogueFollowsGender() {
        assertEquals(TtsVoicePlan.NARRATOR, plan.voiceFor(TtsRoleSpan(0, 4, TtsSpeechKind.NARRATION)))
        assertEquals(plan.male, plan.voiceFor(dialogue(gender = TtsGender.MALE)))
        assertEquals(plan.female, plan.voiceFor(dialogue(gender = TtsGender.FEMALE)))
        assertEquals(plan.dialogue, plan.voiceFor(dialogue()))
    }

    @Test
    fun castGenderOverridesTheTextAndCastVoiceOverridesTheRole() {
        val withCast = plan.copy(
            cast = mapOf(
                "林小满" to TtsCastMember("林小满", gender = TtsGender.FEMALE),
                "老周" to TtsCastMember("老周", voiceName = "zhou", pitch = 0.75f),
                "阿青" to TtsCastMember("阿青", pitch = 1.35f),
            ),
        )
        assertEquals(plan.female, withCast.voiceFor(dialogue("林小满", TtsGender.MALE)))
        assertEquals(TtsRoleVoice("zhou", 0.75f), withCast.voiceFor(dialogue("老周", TtsGender.MALE)))
        assertEquals(TtsRoleVoice("m-voice", 1.35f), withCast.voiceFor(dialogue("阿青", TtsGender.MALE)))
    }

    @Test
    fun voicesMissingFromTheEngineKeepADistinctPitchOnTheNarratorVoice() {
        val picked = plan.copy(
            male = TtsRoleVoice("gone", 1f),
            female = TtsRoleVoice("here", 1f),
            dialogue = TtsRoleVoice("gone", 0.9f),
            cast = mapOf(
                "老周" to TtsCastMember("老周", voiceName = "gone", pitch = 1f),
                "阿青" to TtsCastMember("阿青", voiceName = "here", pitch = 1f),
            ),
        )
        val usable = picked.availableWhere { it == "here" }

        assertEquals(TtsRoleVoice("", TtsVoicePlan.DEFAULT_MALE_PITCH), usable.male)
        assertEquals(TtsRoleVoice("here", 1f), usable.female)
        assertEquals(TtsRoleVoice("", 0.9f), usable.dialogue)
        assertEquals(TtsCastMember("老周"), usable.cast["老周"])
        assertEquals(picked.cast["阿青"], usable.cast["阿青"])
        assertEquals(usable.male, usable.voiceFor(dialogue("老周", TtsGender.MALE)))
    }

    @Test
    fun pitchIsClampedToTheSupportedRange() {
        assertEquals(TtsVoicePlan.MIN_PITCH, TtsVoicePlan.clampPitch(0f), 0f)
        assertEquals(TtsVoicePlan.MAX_PITCH, TtsVoicePlan.clampPitch(9f), 0f)
        assertEquals(1f, TtsVoicePlan.clampPitch(Float.NaN), 0f)
    }

    @Test
    fun castScanCoversTheChapterAroundTheOffset() {
        val range = TtsVoicePlanStore.castScanRange(listOf(0, 100, 250), offset = 120, length = 400)
        assertEquals(100, range.first)
        assertEquals(249, range.last)
    }

    @Test
    fun castScanLimitsAHugeChapterAndToleratesEmptyText() {
        val range = TtsVoicePlanStore.castScanRange(listOf(0), offset = 500_000, length = 2_000_000)
        assertTrue(range.first <= 500_000 && range.last >= 500_000)
        assertTrue(range.last - range.first < 120_000)
        assertTrue(TtsVoicePlanStore.castScanRange(emptyList(), 0, 0).isEmpty())
    }
}
