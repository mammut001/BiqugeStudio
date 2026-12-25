package app.maoyankanshu.novel.selfuse.ui.reader

import app.maoyankanshu.novel.selfuse.ReaderPreferences

/**
 * Builds the [TtsVoicePlan] from stored settings. Role voices are global (they
 * belong to the engine); the cast belongs to a book and is passed in.
 */
object TtsVoicePlanStore {
    fun load(preferences: ReaderPreferences, cast: List<TtsCastMember>): TtsVoicePlan =
        TtsVoicePlan(
            enabled = preferences.ttsMultiVoice(),
            male = roleVoice(preferences, TtsVoiceRole.MALE),
            female = roleVoice(preferences, TtsVoiceRole.FEMALE),
            dialogue = roleVoice(preferences, TtsVoiceRole.DIALOGUE),
            cast = cast.associateBy { it.name },
        )

    fun saveRole(preferences: ReaderPreferences, role: TtsVoiceRole, voice: TtsRoleVoice) {
        preferences.setTtsRoleVoiceName(key(role), voice.voiceName)
        preferences.setTtsRolePitch(key(role), voice.pitch)
    }

    /**
     * What to scan for speakers: the chapter around [offset], or a slice of it when
     * the "chapter" is huge (books without headings are one chapter).
     */
    fun castScanRange(chapterStarts: List<Int>, offset: Int, length: Int): IntRange {
        if (length <= 0) return IntRange.EMPTY
        val here = offset.coerceIn(0, length - 1)
        var start = 0
        var end = length
        for (chapterStart in chapterStarts) {
            if (chapterStart <= here) start = maxOf(start, chapterStart)
            if (chapterStart > here) end = minOf(end, chapterStart)
        }
        if (end - start > MAX_CAST_SCAN) {
            start = maxOf(start, here - MAX_CAST_SCAN / 4)
            end = minOf(end, start + MAX_CAST_SCAN)
        }
        return start until end
    }

    private const val MAX_CAST_SCAN = 120_000

    fun key(role: TtsVoiceRole): String = when (role) {
        TtsVoiceRole.MALE -> "male"
        TtsVoiceRole.FEMALE -> "female"
        TtsVoiceRole.DIALOGUE -> "dialogue"
    }

    private fun roleVoice(preferences: ReaderPreferences, role: TtsVoiceRole): TtsRoleVoice {
        val fallback = TtsVoicePlan().roleVoice(role)
        return TtsRoleVoice(
            voiceName = preferences.ttsRoleVoiceName(key(role)),
            pitch = preferences.ttsRolePitch(key(role), fallback.pitch),
        )
    }
}
