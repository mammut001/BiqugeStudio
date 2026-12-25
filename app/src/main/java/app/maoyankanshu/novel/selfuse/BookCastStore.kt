package app.maoyankanshu.novel.selfuse

import android.content.Context
import android.content.SharedPreferences
import app.maoyankanshu.novel.selfuse.ui.reader.TtsCastMember
import app.maoyankanshu.novel.selfuse.ui.reader.TtsGender
import app.maoyankanshu.novel.selfuse.ui.reader.TtsVoicePlan
import java.nio.charset.StandardCharsets

/**
 * Per-book device-local voice choices for named characters.
 *
 * One preference per book, one row per member:
 * `base64(name)|GENDER|base64(voiceName)|pitch` (empty pitch = not chosen).
 */
class BookCastStore(private val prefs: SharedPreferences) {

    /** Members of one book's cast in stored order. Malformed rows are skipped. */
    fun load(bookId: String): List<TtsCastMember> {
        if (bookId.isBlank()) return emptyList()
        val raw: String = try {
            prefs.getString(key(bookId), "") ?: ""
        } catch (ignored: ClassCastException) {
            ""
        }
        val rows = ArrayList<TtsCastMember>()
        for (row in raw.split('\n')) {
            val member = decodeRow(row)
            if (member != null) rows.add(member)
        }
        return normalize(rows)
    }

    /** Replace one book's cast; an empty list removes it. */
    fun save(bookId: String, members: List<TtsCastMember>) {
        if (bookId.isBlank()) return
        val clean = normalize(members)
        if (clean.isEmpty()) {
            clear(bookId)
            return
        }
        val out = StringBuilder()
        for (member in clean) {
            val pitch = member.pitch
            out.append(encode(member.name)).append('|')
                .append(member.gender.name).append('|')
                .append(encode(member.voiceName)).append('|')
                .append(if (pitch == null) "" else pitch.toString())
                .append('\n')
        }
        prefs.edit().putString(key(bookId), out.toString()).apply()
    }

    /** Add or replace the member with the same name. A full cast drops its oldest entry. */
    fun upsert(bookId: String, member: TtsCastMember) {
        if (bookId.isBlank()) return
        val name = cleanName(member.name)
        if (name.isEmpty()) return
        val all = ArrayList(load(bookId))
        val updated = member.copy(name = name)
        val index = all.indexOfFirst { it.name == name }
        if (index >= 0) {
            all[index] = updated
        } else {
            all.add(updated)
            while (all.size > MAX_MEMBERS) all.removeAt(0)
        }
        save(bookId, all)
    }

    fun remove(bookId: String, name: String) {
        if (bookId.isBlank()) return
        val target = cleanName(name)
        val all = load(bookId)
        val kept = all.filter { it.name != target }
        if (kept.size != all.size) save(bookId, kept)
    }

    fun clear(bookId: String) {
        if (bookId.isBlank()) return
        prefs.edit().remove(key(bookId)).apply()
    }

    /** Trimmed names and values, first entry per name, at most [MAX_MEMBERS]. */
    private fun normalize(members: List<TtsCastMember>): List<TtsCastMember> {
        val byName = LinkedHashMap<String, TtsCastMember>()
        for (member in members) {
            if (byName.size >= MAX_MEMBERS) break
            val name = cleanName(member.name)
            if (name.isEmpty() || byName.containsKey(name)) continue
            val pitch = member.pitch
            byName[name] = member.copy(
                name = name,
                voiceName = member.voiceName.trim(),
                pitch = if (pitch == null || pitch.isNaN()) null else TtsVoicePlan.clampPitch(pitch),
            )
        }
        return byName.values.toList()
    }

    private fun cleanName(name: String): String {
        val trimmed = name.trim()
        if (trimmed.length <= MAX_NAME_LENGTH) return trimmed
        // Never cut a surrogate pair in half.
        val cut = if (trimmed[MAX_NAME_LENGTH - 1].isHighSurrogate()) MAX_NAME_LENGTH - 1 else MAX_NAME_LENGTH
        return trimmed.substring(0, cut).trim()
    }

    private fun decodeRow(row: String): TtsCastMember? {
        val fields = row.split('|')
        if (fields.size != 4) return null
        val gender = TtsGender.values().firstOrNull { it.name == fields[1] } ?: return null
        var pitch: Float? = null
        if (fields[3].isNotEmpty()) {
            pitch = fields[3].toFloatOrNull() ?: return null
        }
        val name = decode(fields[0]) ?: return null
        val voiceName = decode(fields[2]) ?: return null
        return TtsCastMember(name, gender, voiceName, pitch)
    }

    private fun encode(value: String): String =
        TextBase64.encode(value.toByteArray(StandardCharsets.UTF_8))

    /** Null when [value] is not valid Base64. */
    private fun decode(value: String): String? {
        if (value.length % 4 != 0) return null
        return try {
            String(TextBase64.decode(value), StandardCharsets.UTF_8)
        } catch (ignored: RuntimeException) {
            // Bad characters or impossible padding.
            null
        }
    }

    private fun key(bookId: String): String = KEY_PREFIX + bookId

    companion object {
        /** Shared with the reader preferences, so the backup rules already cover it. */
        private const val PREFS = "reader_preferences"
        private const val KEY_PREFIX = "tts_cast_"
        private const val MAX_NAME_LENGTH = 24
        private const val MAX_MEMBERS = 100

        @JvmStatic
        fun get(context: Context): BookCastStore =
            BookCastStore(context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE))
    }
}
