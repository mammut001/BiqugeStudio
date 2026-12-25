package app.maoyankanshu.novel.selfuse

import android.content.SharedPreferences
import app.maoyankanshu.novel.selfuse.ui.reader.TtsCastMember
import app.maoyankanshu.novel.selfuse.ui.reader.TtsGender
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BookCastStoreTest {
    private class FakePreferences : SharedPreferences {
        val values = HashMap<String, String>()
        override fun getAll(): MutableMap<String, *> = HashMap(values)
        override fun getString(key: String?, defValue: String?): String? = values[key] ?: defValue
        override fun getStringSet(key: String?, defValues: MutableSet<String>?): MutableSet<String>? = defValues
        override fun getInt(key: String?, defValue: Int): Int = defValue
        override fun getLong(key: String?, defValue: Long): Long = defValue
        override fun getFloat(key: String?, defValue: Float): Float = defValue
        override fun getBoolean(key: String?, defValue: Boolean): Boolean = defValue
        override fun contains(key: String?): Boolean = values.containsKey(key)
        override fun edit(): SharedPreferences.Editor = Editor(this)
        override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
        override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit

        private class Editor(private val target: FakePreferences) : SharedPreferences.Editor {
            private val writes = HashMap<String, String?>()
            override fun putString(key: String?, value: String?): SharedPreferences.Editor {
                if (key != null) writes[key] = value
                return this
            }
            override fun remove(key: String?): SharedPreferences.Editor {
                if (key != null) writes[key] = null
                return this
            }
            override fun clear(): SharedPreferences.Editor {
                target.values.clear()
                writes.clear()
                return this
            }
            override fun commit(): Boolean {
                apply()
                return true
            }
            override fun apply() {
                for ((key, value) in writes) {
                    if (value == null) target.values.remove(key) else target.values[key] = value
                }
            }
            override fun putStringSet(key: String?, values: MutableSet<String>?): SharedPreferences.Editor = this
            override fun putInt(key: String?, value: Int): SharedPreferences.Editor = this
            override fun putLong(key: String?, value: Long): SharedPreferences.Editor = this
            override fun putFloat(key: String?, value: Float): SharedPreferences.Editor = this
            override fun putBoolean(key: String?, value: Boolean): SharedPreferences.Editor = this
        }
    }

    private fun base64(value: String): String =
        java.util.Base64.getEncoder().encodeToString(value.toByteArray(Charsets.UTF_8))

    @Test
    fun saveAndLoad_roundTripsFreeTextNames() {
        val prefs = FakePreferences()
        val members = listOf(
            TtsCastMember("阿青", TtsGender.FEMALE, "voice-a", 1.3f),
            TtsCastMember("老周|管家\n甲", TtsGender.MALE),
            TtsCastMember("路人"),
        )

        BookCastStore(prefs).save("book", members)

        assertTrue(prefs.contains("tts_cast_book"))
        assertEquals(members, BookCastStore(prefs).load("book"))
    }

    @Test
    fun save_trimsTruncatesDedupesAndClamps() {
        val store = BookCastStore(FakePreferences())

        store.save(
            "book",
            listOf(
                TtsCastMember("  小满  ", voiceName = " v1 ", pitch = 9f),
                TtsCastMember("小满", TtsGender.MALE),
                TtsCastMember("   "),
                TtsCastMember("甲".repeat(30), pitch = 0.1f),
                TtsCastMember("无调", pitch = Float.NaN),
            ),
        )

        assertEquals(
            listOf(
                TtsCastMember("小满", voiceName = "v1", pitch = 1.6f),
                TtsCastMember("甲".repeat(24), pitch = 0.6f),
                TtsCastMember("无调"),
            ),
            store.load("book"),
        )

        // A surrogate pair straddling the limit is dropped whole.
        store.save("pair", listOf(TtsCastMember("a".repeat(23) + "\uD842\uDFB7")))
        assertEquals("a".repeat(23), store.load("pair").single().name)
    }

    @Test
    fun castIsCappedAndUpsertKeepsTheNewestChoice() {
        val store = BookCastStore(FakePreferences())

        store.save("book", (1..120).map { TtsCastMember("角色$it") })
        assertEquals(100, store.load("book").size)
        assertEquals("角色1", store.load("book").first().name)
        assertEquals("角色100", store.load("book").last().name)

        store.upsert("book", TtsCastMember("新人"))
        assertEquals(100, store.load("book").size)
        assertEquals("角色2", store.load("book").first().name)
        assertEquals("新人", store.load("book").last().name)
    }

    @Test
    fun upsertReplacesByTrimmedNameAndRemoveDropsIt() {
        val prefs = FakePreferences()
        val store = BookCastStore(prefs)

        store.upsert("book", TtsCastMember("阿青", TtsGender.FEMALE))
        store.upsert("book", TtsCastMember("老周", TtsGender.MALE))
        store.upsert("book", TtsCastMember(" 阿青 ", voiceName = "v2"))
        assertEquals(
            listOf(TtsCastMember("阿青", voiceName = "v2"), TtsCastMember("老周", TtsGender.MALE)),
            store.load("book"),
        )

        store.remove("book", " 阿青 ")
        assertEquals(listOf(TtsCastMember("老周", TtsGender.MALE)), store.load("book"))
        store.remove("book", "不存在")
        assertEquals(1, store.load("book").size)
        store.remove("book", "老周")
        assertFalse(prefs.contains("tts_cast_book"))
    }

    @Test
    fun emptySaveAndClearRemoveOnlyThatBook() {
        val prefs = FakePreferences()
        val store = BookCastStore(prefs)
        store.save("a", listOf(TtsCastMember("甲")))
        store.save("b", listOf(TtsCastMember("乙")))

        store.save("a", emptyList())
        assertFalse(prefs.contains("tts_cast_a"))
        assertEquals(listOf(TtsCastMember("乙")), store.load("b"))

        store.clear("b")
        assertTrue(prefs.values.isEmpty())
    }

    @Test
    fun blankBookIdIsANoOp() {
        val prefs = FakePreferences()
        val store = BookCastStore(prefs)

        store.save("  ", listOf(TtsCastMember("丙")))
        store.upsert("", TtsCastMember("丙"))
        store.remove("", "丙")
        store.clear("")

        assertTrue(store.load("").isEmpty())
        assertTrue(prefs.values.isEmpty())
    }

    @Test
    fun load_skipsMalformedRows() {
        val prefs = FakePreferences()
        prefs.values["tts_cast_book"] = listOf(
            "garbage",
            "!!!!|MALE||",
            "A|MALE||",
            "${base64("甲")}|ROBOT||",
            "${base64("乙")}|MALE||fast",
            "|MALE||",
            "${base64("阿青")}|FEMALE||",
        ).joinToString("\n")

        assertEquals(
            listOf(TtsCastMember("阿青", TtsGender.FEMALE)),
            BookCastStore(prefs).load("book"),
        )
    }
}
