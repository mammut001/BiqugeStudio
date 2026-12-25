package app.maoyankanshu.novel.selfuse.ui.reader

/** Parse helpers for `synth-$gen-$end` / `speak-$gen-$end` / `next-$gen-$end` utterance ids. */
object TtsUtteranceIds {
    fun synth(gen: Int, endExclusive: Int): String = "synth-$gen-$endExclusive"

    fun speak(gen: Int, endExclusive: Int): String = "speak-$gen-$endExclusive"

    /** Synthesis of the following segment while the current one is still playing. */
    fun prefetch(gen: Int, endExclusive: Int): String = "next-$gen-$endExclusive"

    fun isSynth(id: String): Boolean = id.startsWith("synth-")

    fun isSpeak(id: String): Boolean = id.startsWith("speak-")

    fun isPrefetch(id: String): Boolean = id.startsWith("next-")

    /** Speak-generation embedded in the utterance id, or null if malformed. */
    fun parseGeneration(utteranceId: String): Int? {
        val parts = utteranceId.split('-')
        if (parts.size < 3) return null
        if (parts[0] != "synth" && parts[0] != "speak" && parts[0] != "next") return null
        return parts[1].toIntOrNull()
    }
}
