package app.maoyankanshu.novel.selfuse.ui.reader

/*
 * Shared types for multi-voice read-aloud. Everything here is plain Kotlin so it
 * can be unit tested on the JVM.
 */

/** What a stretch of book text is. */
enum class TtsSpeechKind { NARRATION, DIALOGUE, THOUGHT }

enum class TtsGender { UNKNOWN, MALE, FEMALE }

/**
 * The stretch `[start, endExclusive)` of a text. [speaker] is set only when the
 * text names the character clearly; otherwise it stays null.
 */
data class TtsRoleSpan(
    val start: Int,
    val endExclusive: Int,
    val kind: TtsSpeechKind,
    val speaker: String? = null,
    val gender: TtsGender = TtsGender.UNKNOWN,
)

/** A named speaker found in the text, with how many quoted lines were theirs. */
data class TtsCharacter(
    val name: String,
    val gender: TtsGender,
    val lines: Int,
)

/** The roles a user can give a voice to. The narrator always uses the reader's own voice. */
enum class TtsVoiceRole { MALE, FEMALE, DIALOGUE }

/** Blank [voiceName] means the narrator's voice. [pitch] is applied on top of it. */
data class TtsRoleVoice(
    val voiceName: String = "",
    val pitch: Float = 1f,
)

/**
 * The user's choices for one character of one book.
 * [gender] UNKNOWN means "use what the text suggests"; blank [voiceName] and null
 * [pitch] mean "use the voice of the character's gender".
 */
data class TtsCastMember(
    val name: String,
    val gender: TtsGender = TtsGender.UNKNOWN,
    val voiceName: String = "",
    val pitch: Float? = null,
)

/** Everything needed to choose a voice for a span. Disabled means one voice, as before. */
data class TtsVoicePlan(
    val enabled: Boolean = false,
    val male: TtsRoleVoice = TtsRoleVoice(pitch = DEFAULT_MALE_PITCH),
    val female: TtsRoleVoice = TtsRoleVoice(pitch = DEFAULT_FEMALE_PITCH),
    val dialogue: TtsRoleVoice = TtsRoleVoice(pitch = DEFAULT_DIALOGUE_PITCH),
    val cast: Map<String, TtsCastMember> = emptyMap(),
) {
    fun roleVoice(role: TtsVoiceRole): TtsRoleVoice = when (role) {
        TtsVoiceRole.MALE -> male
        TtsVoiceRole.FEMALE -> female
        TtsVoiceRole.DIALOGUE -> dialogue
    }

    /**
     * The plan as the current engine can carry it out: voice names belong to one
     * engine, so a role or character whose voice [isAvailable] rejects falls back
     * to the narrator's voice with a pitch that still sets it apart. The result
     * is only for playing and display; stored choices stay as they are.
     */
    fun availableWhere(isAvailable: (String) -> Boolean): TtsVoicePlan {
        fun usable(voice: TtsRoleVoice, fallbackPitch: Float): TtsRoleVoice =
            if (voice.voiceName.isBlank() || isAvailable(voice.voiceName)) {
                voice
            } else {
                TtsRoleVoice("", if (voice.pitch != 1f) voice.pitch else fallbackPitch)
            }
        return copy(
            male = usable(male, DEFAULT_MALE_PITCH),
            female = usable(female, DEFAULT_FEMALE_PITCH),
            dialogue = usable(dialogue, DEFAULT_DIALOGUE_PITCH),
            cast = cast.mapValues { (_, member) ->
                if (member.voiceName.isBlank() || isAvailable(member.voiceName)) {
                    member
                } else {
                    member.copy(voiceName = "", pitch = member.pitch?.takeIf { it != 1f })
                }
            },
        )
    }

    fun voiceFor(span: TtsRoleSpan): TtsRoleVoice {
        if (!enabled || span.kind == TtsSpeechKind.NARRATION) return NARRATOR
        val member = span.speaker?.let(cast::get)
        val gender = member?.gender?.takeIf { it != TtsGender.UNKNOWN } ?: span.gender
        val base = when (gender) {
            TtsGender.MALE -> male
            TtsGender.FEMALE -> female
            TtsGender.UNKNOWN -> dialogue
        }
        if (member == null) return base
        return when {
            member.voiceName.isNotBlank() -> TtsRoleVoice(member.voiceName, member.pitch ?: 1f)
            member.pitch != null -> base.copy(pitch = member.pitch)
            else -> base
        }
    }

    companion object {
        val NARRATOR = TtsRoleVoice()

        const val DEFAULT_MALE_PITCH = 0.82f
        const val DEFAULT_FEMALE_PITCH = 1.2f
        const val DEFAULT_DIALOGUE_PITCH = 1.08f
        const val MIN_PITCH = 0.6f
        const val MAX_PITCH = 1.6f

        fun clampPitch(pitch: Float): Float =
            if (pitch.isNaN()) 1f else pitch.coerceIn(MIN_PITCH, MAX_PITCH)
    }
}
