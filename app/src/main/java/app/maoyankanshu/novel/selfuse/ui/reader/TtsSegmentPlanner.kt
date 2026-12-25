package app.maoyankanshu.novel.selfuse.ui.reader

/** One stretch of text to synthesize with a single voice. */
data class TtsSegment(
    /** Raw range `[start, endExclusive)`: the reader's offset advances to [endExclusive]. */
    val start: Int,
    val endExclusive: Int,
    /** `[speakStart, speakEnd)` is the whitespace-trimmed audible part that is synthesized. */
    val speakStart: Int,
    val speakEnd: Int,
    /** Start of the natural chunk this segment belongs to (used to follow pages). */
    val chunkStart: Int,
    val voice: TtsRoleVoice,
    /** [kind] and [speaker] are those of the first piece with a letter or digit. */
    val kind: TtsSpeechKind,
    val speaker: String?,
)

/**
 * Splits the natural chunks of [TtsSpeechChunks] into single-voice segments.
 *
 * Pure Kotlin and not thread safe: call it from one thread.
 *
 * @param analyze returns the role spans of `[from, to)` of a text.
 * @param window returns the range of a text to analyze around an offset.
 */
class TtsSegmentPlanner(
    private val analyze: (text: String, from: Int, to: Int, knownNames: Set<String>) -> List<TtsRoleSpan>,
    private val window: (text: String, offset: Int) -> IntRange,
) {
    private var chunkText: String? = null
    private var chunkStart = 0
    private var chunkEnd = 0

    private var analyzedText: String? = null
    private var analyzedNames: Set<String> = emptySet()
    private var analyzedFrom = 0
    private var analyzedTo = 0

    /** Cached spans are used for chunks ending at or before this index. */
    private var trustedEnd = 0
    private var spans: List<TtsRoleSpan> = emptyList()

    // Kept across [reset], so a speaker sounds the same however the position was reached.
    private var genderText: String? = null
    private val speakerGenders = HashMap<String, TtsGender>()

    /** Forgets the current chunk and the analyzed window, e.g. before a new start or seek. */
    fun reset() {
        chunkText = null
        chunkStart = 0
        chunkEnd = 0
        analyzedText = null
        analyzedNames = emptySet()
        analyzedFrom = 0
        analyzedTo = 0
        trustedEnd = 0
        spans = emptyList()
    }

    /** The segment starting at or after [offset], or null when nothing speakable remains. */
    fun next(text: String, offset: Int, plan: TtsVoicePlan): TtsSegment? {
        var position = offset.coerceIn(0, text.length)
        while (position < text.length) {
            enterChunk(text, position)
            // Punctuation alone must never reach the engine.
            if (!hasLetterOrDigit(text, position, chunkEnd)) {
                position = chunkEnd
                continue
            }
            return if (plan.enabled) {
                roleSegment(text, position, plan)
            } else {
                segment(text, position, chunkEnd, TtsVoicePlan.NARRATOR, TtsSpeechKind.NARRATION, null)
            }
        }
        return null
    }

    private fun enterChunk(text: String, position: Int) {
        if (chunkText === text && position >= chunkStart && position < chunkEnd) return
        chunkText = text
        chunkStart = position
        val end = TtsSpeechChunks.nextChunkEnd(text, position)
        chunkEnd = if (end > position) end else text.length
    }

    /** Only called when `[position, chunkEnd)` holds a letter or digit. */
    private fun roleSegment(text: String, position: Int, plan: TtsVoicePlan): TtsSegment {
        val roles = spansFor(text, position, plan.cast.keys)
        var end = position
        var voiced = false
        var voice = TtsVoicePlan.NARRATOR
        var kind = TtsSpeechKind.NARRATION
        var speaker: String? = null
        while (end < chunkEnd) {
            val piece = pieceAt(text, roles, end, chunkEnd)
            // A piece without letters or digits joins the segment whatever its voice.
            if (hasLetterOrDigit(text, piece.start, piece.endExclusive)) {
                val pieceVoice = plan.voiceFor(piece)
                if (!voiced) {
                    voiced = true
                    voice = pieceVoice
                    kind = piece.kind
                    speaker = piece.speaker
                } else if (pieceVoice != voice) {
                    break
                }
            }
            end = piece.endExclusive
        }
        return segment(text, position, end, voice, kind, speaker)
    }

    private fun segment(
        text: String,
        start: Int,
        endExclusive: Int,
        voice: TtsRoleVoice,
        kind: TtsSpeechKind,
        speaker: String?,
    ): TtsSegment {
        val audible = TtsSpeechChunks.trimmedChunkRange(text, start, endExclusive)
        return TtsSegment(
            start = start,
            endExclusive = endExclusive,
            speakStart = audible.first,
            speakEnd = audible.last + 1,
            chunkStart = chunkStart,
            voice = voice,
            kind = kind,
            speaker = speaker,
        )
    }

    private fun spansFor(text: String, position: Int, knownNames: Set<String>): List<TtsRoleSpan> {
        val sameInput = analyzedText === text && analyzedNames == knownNames
        if (sameInput && position >= analyzedFrom && chunkEnd <= trustedEnd) return spans

        // The analyzed range always covers the rest of the current chunk.
        val range = window(text, position)
        val from = range.first.coerceIn(0, position)
        val to = (range.last + 1).coerceIn(chunkEnd, text.length)
        if (sameInput && from == analyzedFrom && to == analyzedTo) return spans

        val names = knownNames.toSet()
        spans = withKnownGenders(text, analyze(text, from, to, names))
        analyzedText = text
        analyzedNames = names
        analyzedFrom = from
        analyzedTo = to
        // When the text goes on past the window, its tail was seen without what follows
        // (a closing quote, a speaker tag), so move the window before reading that far.
        trustedEnd = if (to >= text.length) {
            text.length
        } else {
            to - minOf(TtsSpeechChunks.MAX_CHUNK_CHARS, (to - from) / 4)
        }
        return spans
    }

    /**
     * A window may miss what settled a speaker's gender earlier: fill it in from the
     * first window of this text that knew it. A gender the window does give stays.
     */
    private fun withKnownGenders(text: String, found: List<TtsRoleSpan>): List<TtsRoleSpan> {
        if (genderText !== text) {
            genderText = text
            speakerGenders.clear()
        }
        for (span in found) {
            val speaker = span.speaker ?: continue
            if (span.gender != TtsGender.UNKNOWN) speakerGenders.getOrPut(speaker) { span.gender }
        }
        return found.map { span ->
            val known = span.speaker?.let { speakerGenders[it] }
            if (span.gender == TtsGender.UNKNOWN && known != null) span.copy(gender = known) else span
        }
    }

    /**
     * The stretch starting at [position] with one role, cut at [limit]. Where spans overlap
     * the first in the list wins; a gap between spans counts as narration.
     */
    private fun pieceAt(
        text: String,
        roles: List<TtsRoleSpan>,
        position: Int,
        limit: Int,
    ): TtsRoleSpan {
        val covering = roles.firstOrNull { position >= it.start && position < it.endExclusive }
        var end = limit
        if (covering != null) {
            end = minOf(covering.endExclusive, limit)
        } else {
            for (span in roles) {
                if (span.start > position && span.start < end && span.endExclusive > span.start) {
                    end = span.start
                }
            }
        }
        // Never split a surrogate pair.
        if (end < limit && text[end - 1].isHighSurrogate() && text[end].isLowSurrogate()) end++
        return covering?.copy(start = position, endExclusive = end)
            ?: TtsRoleSpan(position, end, TtsSpeechKind.NARRATION)
    }

    private fun hasLetterOrDigit(text: String, from: Int, to: Int): Boolean {
        var index = from
        while (index < to) {
            // By code point: rare Han characters are surrogate pairs.
            val codePoint = text.codePointAt(index)
            if (Character.isLetterOrDigit(codePoint)) return true
            index += Character.charCount(codePoint)
        }
        return false
    }
}
