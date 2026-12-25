package app.maoyankanshu.novel.selfuse.ui.reader

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** JVM tests for [TtsRoleAnalyzer]; every sentence here was written for the tests. */
class TtsRoleAnalyzerTest {

    private fun spans(text: String, known: Set<String> = emptySet()): List<TtsRoleSpan> =
        TtsRoleAnalyzer.analyze(text, 0, text.length, known)

    private fun quoted(text: String, known: Set<String> = emptySet()): List<TtsRoleSpan> =
        spans(text, known).filter { it.kind != TtsSpeechKind.NARRATION }

    private fun words(text: String): List<String> =
        quoted(text).map { text.substring(it.start, it.endExclusive) }

    private fun speakers(text: String): List<String?> = quoted(text).map { it.speaker }

    private fun genders(text: String): List<TtsGender> = quoted(text).map { it.gender }

    private fun kinds(text: String): List<TtsSpeechKind> = quoted(text).map { it.kind }

    private fun assertNarrationOnly(text: String) {
        assertEquals(
            text,
            listOf(TtsRoleSpan(0, text.length, TtsSpeechKind.NARRATION)),
            spans(text),
        )
    }

    private fun assertPartition(text: String, from: Int, to: Int) {
        val start = from.coerceIn(0, text.length)
        val end = to.coerceIn(start, text.length)
        var cursor = start
        for (span in TtsRoleAnalyzer.analyze(text, from, to)) {
            assertEquals(text, cursor, span.start)
            assertTrue(text, span.endExclusive > span.start)
            cursor = span.endExclusive
        }
        assertEquals(text, end, cursor)
    }

    // Quote marks ------------------------------------------------------------

    @Test
    fun splitsNarrationAndDialogueWithMarksInTheQuote() {
        val text = "他推开门。“有人吗？”屋里没有回答。"
        assertEquals(
            listOf(
                TtsRoleSpan(0, 5, TtsSpeechKind.NARRATION),
                TtsRoleSpan(5, 11, TtsSpeechKind.DIALOGUE),
                TtsRoleSpan(11, text.length, TtsSpeechKind.NARRATION),
            ),
            spans(text),
        )
    }

    @Test
    fun understandsEveryQuoteStyle() {
        val text = "「走吧。」\n『好。』\n\"行。\"\n＂嗯，知道了。＂"
        assertEquals(listOf("「走吧。」", "『好。』", "\"行。\"", "＂嗯，知道了。＂"), words(text))
    }

    @Test
    fun nestedQuotesKeepTheOuterVoice() {
        val corner = "「书上写的是『道可道』三个字。」"
        assertEquals(listOf(corner), words(corner))
        val curly = "“他只回了一句“好”就走了。”"
        assertEquals(listOf(curly), words(curly))
    }

    @Test
    fun asciiQuotesToggleInsideOneParagraph() {
        val text = "\"走吧。\"他说。\"好。\""
        assertEquals(listOf("\"走吧。\"", "\"好。\""), words(text))
        assertEquals(listOf(TtsGender.MALE, TtsGender.MALE), genders(text))
        assertNarrationOnly("这根管子长 5\" 左右。")
        assertEquals(listOf("\"走。\""), words("他说了一个\"字。\n\"走。\""))
    }

    @Test
    fun openingMarkTypedAsClosingMarkStillCloses() {
        val text = "“好。“他笑道。"
        assertEquals(listOf("“好。“"), words(text))
        assertEquals(listOf(TtsGender.MALE), genders(text))
    }

    // Several paragraphs -----------------------------------------------------

    @Test
    fun repeatedOpeningMarkContinuesOneSpeech() {
        val text = "张三道：“第一件事要记住。\n“第二件事也别忘。”"
        assertEquals(listOf("“第一件事要记住。", "“第二件事也别忘。”"), words(text))
        assertEquals(listOf("张三", "张三"), speakers(text))
    }

    @Test
    fun quoteRunsAcrossHardWrappedLines() {
        val speech = "“这件事说来话长，要从三年前的那个冬天讲\n起，那时候我还只是个无名小卒。”"
        val text = "　　他沉吟了很久，缓缓说道：" + speech + "\n　　窗外起风了。"
        assertEquals(listOf(speech), words(text))
        assertEquals(listOf(TtsGender.MALE), genders(text))
        assertEquals(listOf<String?>(null), speakers(text))
    }

    @Test
    fun unmatchedOpenerStopsAtItsOwnLine() {
        val text = "“这话没有说完。\n他转身走进了院子，院子里静悄悄的。\n桌上还放着半碗凉茶。"
        assertEquals(listOf("“这话没有说完。"), words(text))
    }

    @Test
    fun strayCloserFarBelowDoesNotSwallowNarration() {
        val text = "“忘了关上的话。\n" + "天气很好。\n".repeat(100) + "末尾。”"
        assertEquals(listOf("“忘了关上的话。"), words(text))
    }

    @Test
    fun unmatchedOpenerDoesNotReachTheNextIndentedParagraph() {
        val text = "　　“没说完的话。\n　　他走了。”"
        assertEquals(listOf("“没说完的话。"), words(text))
    }

    @Test
    fun unmatchedOpenerInTheMiddleOfNarrationIsIgnored() {
        assertNarrationOnly("他想起那句“往事不必再提，转身走了很远。\n天黑了。")
    }

    // Not speech -------------------------------------------------------------

    @Test
    fun embeddedTermsAndNicknamesAreNarration() {
        assertNarrationOnly("他那些所谓的“朋友”，一个都没来。")
        assertNarrationOnly("大家都叫他“铁头”。")
        assertNarrationOnly("“天才”这两个字，他从小听到大。")
        assertNarrationOnly("他那套“先下手为强”的理论不灵了。")
        assertNarrationOnly("她管这叫“缘分”。")
    }

    @Test
    fun writtenTextIsNarration() {
        assertNarrationOnly("门上贴着一张纸：“闲人免进。”")
        assertNarrationOnly("石碑上刻着：“到此为止。”")
        assertNarrationOnly("他提笔写道：“见字如面。”")
    }

    @Test
    fun soundsAndSilenceAreNarration() {
        assertNarrationOnly("“轰！”的一声巨响，山壁崩塌。")
        assertNarrationOnly("“啊”的一声，她叫了出来。")
        assertNarrationOnly("“……”他没有回答。")
    }

    // Thought ----------------------------------------------------------------

    @Test
    fun thoughtCuesMakeThought() {
        val heart = "他心道：“糟了。”"
        assertEquals(listOf(TtsSpeechKind.THOUGHT), kinds(heart))
        assertEquals(listOf(TtsGender.MALE), genders(heart))

        val dark = "张三暗道：“不好。”"
        assertEquals(listOf(TtsSpeechKind.THOUGHT), kinds(dark))
        assertEquals(listOf("张三"), speakers(dark))

        val after = "“终于走了。”王芳暗想。"
        assertEquals(listOf(TtsSpeechKind.THOUGHT), kinds(after))
        assertEquals(listOf("王芳"), speakers(after))
        assertEquals(listOf(TtsGender.FEMALE), genders(after))
    }

    @Test
    fun thoughtCueBeforeTheNextQuoteDoesNotTurnThisOneIntoThought() {
        val text = "“走吧。”他心想：“终于走了。”"
        assertEquals(listOf(TtsSpeechKind.DIALOGUE, TtsSpeechKind.THOUGHT), kinds(text))
        assertEquals(listOf(TtsGender.MALE, TtsGender.MALE), genders(text))
    }

    // Speakers ---------------------------------------------------------------

    @Test
    fun tagBeforeOrAfterNamesTheSpeaker() {
        assertEquals(listOf("张三"), speakers("张三笑道：“你终于来了。”"))
        assertEquals(listOf("李四"), speakers("“我不去。”李四低声说。"))
        assertEquals(listOf("王五", "王五"), speakers("“好吧，”王五叹道，“我认输。”"))
        assertEquals(listOf("张三"), speakers("“我走了。”张三说完，转身就走。"))
    }

    @Test
    fun addresseeAndObjectAreNotTheSpeaker() {
        assertEquals(listOf("张三"), speakers("张三对李四说道：“走吧。”"))
        assertEquals(listOf("张三"), speakers("看着李四，张三沉声道：“走。”"))
        assertEquals(listOf("李四"), speakers("“张三，你给我站住！”李四喝道。"))
        assertEquals(listOf<String?>(null), speakers("“张三，你给我站住！”"))
    }

    @Test
    fun possessivePicksTheRightPerson() {
        val mother = "张三的母亲叹道：“这孩子。”"
        assertEquals(listOf<String?>(null), speakers(mother))
        assertEquals(listOf(TtsGender.FEMALE), genders(mother))
        assertEquals(listOf("张三"), speakers("张三的声音传来：“开门！”"))
    }

    @Test
    fun listenersReactionIsNotATag() {
        assertEquals(listOf<String?>(null), speakers("“你被开除了。”张三听完，脸色惨白。"))
        assertEquals(listOf("张三"), speakers("张三闻言，笑道：“原来如此。”"))
    }

    @Test
    fun aQuoteInAnotherParagraphIsNotClaimed() {
        assertEquals(listOf(null, "李四"), speakers("“走吧。”\n李四点头道：“好。”"))
    }

    @Test
    fun pronounGivesGenderButNoName() {
        val text = "“算了。”她摇摇头说。"
        assertEquals(listOf<String?>(null), speakers(text))
        assertEquals(listOf(TtsGender.FEMALE), genders(text))
    }

    @Test
    fun splitQuoteSharesTheBeatSubject() {
        val text = "“好吧，”她叹了口气，“我答应你。”"
        assertEquals(listOf(TtsGender.FEMALE, TtsGender.FEMALE), genders(text))
    }

    @Test
    fun kinAndTitleWordsGiveGender() {
        assertEquals(listOf(TtsGender.MALE), genders("老者缓缓道：“年轻人，回头是岸。”"))
        assertEquals(listOf(TtsGender.FEMALE), genders("那白衣少女冷冷道：“滚。”"))
        assertEquals(listOf(TtsGender.FEMALE), genders("师姐笑道：“傻瓜。”"))
        val lady = "李姑娘笑道：“请。”"
        assertEquals(listOf("李姑娘"), speakers(lady))
        assertEquals(listOf(TtsGender.FEMALE), genders(lady))
        val brother = "张哥说：“走。”"
        assertEquals(listOf("张哥"), speakers(brother))
        assertEquals(listOf(TtsGender.MALE), genders(brother))
    }

    @Test
    fun groupsAndUnknownVoicesStayGeneric() {
        for (text in listOf(
            "众人齐声道：“恭送掌门！”",
            "他听见有人喊：“着火了！”",
            "一道声音从身后传来：“站住！”",
            "张三刚要走，那胖子笑道：“慢着。”",
        )) {
            assertEquals(text, listOf<String?>(null), speakers(text))
            assertEquals(text, listOf(TtsGender.UNKNOWN), genders(text))
        }
    }

    @Test
    fun quotesInOneParagraphShareTheSpeaker() {
        assertEquals(listOf("张三", "张三"), speakers("“你来了。”张三笑道。他顿了顿。“坐吧。”"))
    }

    @Test
    fun disagreeingTagsInOneParagraphStayApart() {
        assertEquals(listOf("张三", "李四"), speakers("张三道：“走。”李四道：“不走。”"))
    }

    @Test
    fun knownNamesAreRecognised() {
        val text = "小医仙笑道：“你跑不掉的。”"
        assertEquals(listOf<String?>(null), speakers(text))
        assertEquals(listOf("小医仙"), quoted(text, setOf("小医仙")).map { it.speaker })
    }

    @Test
    fun traditionalSpeechVerbsWork() {
        val text = "張三笑著說道：「你終於來了。」\n「路上耽擱了。」李四嘆道。\n王五問道：「為何？」"
        assertEquals(listOf("張三", "李四", "王五"), speakers(text))
    }

    @Test
    fun aPronounOwnerOrPlaceIsNotTheSpeaker() {
        assertEquals(listOf(TtsGender.FEMALE), genders("“多吃点。”他妈妈笑道。"))
        assertEquals(listOf(TtsGender.FEMALE), genders("“你就是林轩？”他身旁的紫衣少女问道。"))
        assertEquals(listOf(TtsGender.FEMALE), genders("他耳边响起一道清冷的女声：“站住。”"))
        assertEquals(listOf(TtsGender.MALE), genders("她爸爸沉声道：“不行。”"))
        assertEquals(listOf(TtsGender.UNKNOWN), genders("他师父笑道：“好。”"))
        // Still about 他 himself.
        assertEquals(listOf(TtsGender.MALE), genders("他身后背着剑，笑道：“走。”"))
        assertEquals(listOf(TtsGender.MALE), genders("他孩子气地笑道：“我赢了。”"))
        assertEquals(listOf(TtsGender.MALE), genders("他低沉的声音响起：“过来。”"))
    }

    @Test
    fun adverbsAndMannerWordsAreNotPartOfTheName() {
        for ((line, name) in listOf(
            "韩立略一沉吟，说道：“此事可行。”" to "韩立",
            "李四则笑道：“好。”" to "李四",
            "王林才道：“走。”" to "王林",
            "张三毫不在意，笑道：“小事。”" to "张三",
            "张三咧嘴笑道：“小事。”" to "张三",
            "张三含笑道：“小事。”" to "张三",
            "张三惊道：“什么？”" to "张三",
            "张三头也不回道：“走了。”" to "张三",
            "张三无奈道：“好吧。”" to "张三",
            "张三赶紧道：“我去。”" to "张三",
            "张三温言道：“别怕。”" to "张三",
            "李清月好奇地问：“然后呢？”" to "李清月",
        )) {
            assertEquals(line, listOf(name), speakers(line))
            assertEquals(line, listOf(name), quoted(line, setOf(name)).map { it.speaker })
        }
        assertEquals(listOf("林则徐"), speakers("林则徐道：“禁烟。”"))
        assertEquals(listOf("叶惊云"), speakers("叶惊云道：“走。”"))
    }

    @Test
    fun mannerWordsAreNotSpeakers() {
        for (line in listOf(
            "他拍了拍她的肩膀，安抚道：“别怕。”",
            "他笑了笑，温言道：“没事的。”",
            "他脸色一变，霍然起身道：“走！”",
            "他闻言，沈聲道：“好。”",
        )) {
            assertEquals(line, listOf<String?>(null), speakers(line))
            assertEquals(line, listOf(TtsGender.MALE), genders(line))
        }
        assertEquals(listOf("林轩"), speakers("林轩拍了拍她的手，温言道：“没事的。”"))
        assertEquals(listOf("温言"), speakers("温言笑道：“好。”"))
    }

    @Test
    fun aClauseWithItsOwnSubjectIsNotSubjectless() {
        assertEquals(listOf<String?>(null), speakers("张三接通电话，对面传来一个女人的声音：“是我。”"))
        assertEquals(listOf("李四"), speakers("张三摇了摇头，站在一旁的李四忍不住道：“我去吧。”"))
        assertEquals(listOf("苏雨柔"), speakers("林轩正要离开，却听苏雨柔轻声道：“等一下。”"))
        assertEquals(listOf("张三"), speakers("张三笑了笑，站在门口的台阶上说道：“走。”"))
    }

    @Test
    fun anotherPersonsTagDoesNotShareTheName() {
        val two = "张三笑道：“跟我走。”她摇头道：“我不去。”"
        assertEquals(listOf("张三", null), speakers(two))
        assertEquals(listOf(TtsGender.UNKNOWN, TtsGender.FEMALE), genders(two))

        assertEquals(listOf(null, "张薇"), speakers("“你去哪？”我问。张薇笑着说：“上班。”"))
        assertEquals(listOf(null, "张三"), speakers("“你来了。”李清月放下书。张三笑道：“嗯。”"))

        val same = "张三笑道：“走。”他顿了顿道：“快点。”"
        assertEquals(listOf("张三", "张三"), speakers(same))
        assertEquals(listOf(TtsGender.MALE, TtsGender.MALE), genders(same))
    }

    @Test
    fun aContinuedPronounTagSettlesTheNameElsewhere() {
        val text = "林动道：“走。”他顿了顿，又道：“快点。”\n林动笑道：“好。”"
        assertEquals(List(3) { TtsGender.MALE }, genders(text))

        val other = "张三问道：“走吗？”她点头道：“走。”\n张三笑道：“好。”"
        assertEquals(listOf(TtsGender.UNKNOWN, TtsGender.FEMALE, TtsGender.UNKNOWN), genders(other))
    }

    @Test
    fun aListenersPronounDoesNotSettleTheGender() {
        val text = listOf(
            "顾北辰皱眉道：“过来。”她没有动。",
            "顾北辰道：“听话。”她咬了咬唇。",
            "顾北辰笑道：“真乖。”她瞪了他一眼。",
        ).joinToString("\n")
        assertEquals(
            listOf(TtsCharacter("顾北辰", TtsGender.UNKNOWN, 3)),
            TtsRoleAnalyzer.detectCast(text, 0, text.length),
        )
    }

    @Test
    fun aSoundOpeningAParagraphIsNarration() {
        assertNarrationOnly("“砰！”房门被人一脚踹开。")
        assertNarrationOnly("“轰！”恐怖的气浪席卷四方。")
        assertEquals(listOf(TtsSpeechKind.DIALOGUE), kinds("“呜呜。”她哭着说。"))
    }

    @Test
    fun beingInTheCastKeepsTheTitlesGender() {
        val text = "王姑娘笑道：“你来了。”"
        val known = setOf("王姑娘")
        assertEquals(listOf(TtsGender.FEMALE), quoted(text, known).map { it.gender })
        assertEquals(
            listOf(TtsCharacter("王姑娘", TtsGender.FEMALE, 1)),
            TtsRoleAnalyzer.detectCast(text, 0, text.length, known),
        )
    }

    @Test
    fun aLineSplitByItsTagCountsOnce() {
        val text = "“好吧，”王五叹道，“我认输。”"
        assertEquals(emptyList<TtsCharacter>(), TtsRoleAnalyzer.detectCast(text, 0, text.length))
        assertEquals(
            listOf(TtsCharacter("王五", TtsGender.UNKNOWN, 1)),
            TtsRoleAnalyzer.detectCast(text, 0, text.length, setOf("王五")),
        )
    }

    // Alternation ------------------------------------------------------------

    @Test
    fun twoSpeakersTakeTurnsInBareParagraphs() {
        val text = listOf(
            "张三问道：“你从哪里来？”",
            "李四答道：“从北边来。”",
            "“北边哪里？”",
            "“雁门关外。”",
            "“路上可还太平？”",
        ).joinToString("\n")
        assertEquals(listOf("张三", "李四", "张三", "李四", "张三"), speakers(text))
    }

    @Test
    fun alternationStopsAtNarration() {
        val text = listOf(
            "张三问道：“你从哪里来？”",
            "李四答道：“从北边来。”",
            "“北边哪里？”",
            "两人沉默了一会儿。",
            "“雁门关外。”",
        ).joinToString("\n")
        assertEquals(listOf("张三", "李四", "张三", null), speakers(text))
    }

    @Test
    fun alternationIsBounded() {
        val text = (listOf("张三问道：“你从哪里来？”", "李四答道：“从北边来。”") + List(6) { "“然后呢？”" })
            .joinToString("\n")
        assertEquals(listOf("张三", "李四", "张三", "李四", "张三", "李四", null, null), speakers(text))
    }

    @Test
    fun alternationStopsWhenTheNextSpeakerIsAddressed() {
        val text = listOf(
            "张三问道：“你从哪里来？”",
            "李四答道：“从北边来。”",
            "“张三，你怎么不说话？”",
            "“我在想事情。”",
        ).joinToString("\n")
        assertEquals(listOf("张三", "李四", null, null), speakers(text))
    }

    // Cast -------------------------------------------------------------------

    @Test
    fun castListsRepeatSpeakersMostLinesFirst() {
        val text = listOf(
            "张三笑道：“你终于来了。”",
            "李四点头道：“路上耽搁了。”",
            "张三问道：“吃过饭没有？”",
            "李四答道：“还没有。”",
            "张三道：“那就一起吧。”",
            "王五喊道：“等等我！”",
        ).joinToString("\n")
        val zhang = TtsCharacter("张三", TtsGender.UNKNOWN, 3)
        val li = TtsCharacter("李四", TtsGender.UNKNOWN, 2)
        val wang = TtsCharacter("王五", TtsGender.UNKNOWN, 1)
        assertEquals(listOf(zhang, li), TtsRoleAnalyzer.detectCast(text, 0, text.length))
        assertEquals(listOf(zhang, li, wang), TtsRoleAnalyzer.detectCast(text, 0, text.length, setOf("王五")))
        assertEquals(emptyList<TtsCharacter>(), TtsRoleAnalyzer.detectCast("", 0, 10))
    }

    @Test
    fun repeatedPronounsSettleANamesGender() {
        val text = listOf(
            "林清雪笑道：“你来了。”她侧过身。",
            "林清雪又道：“进来坐。”她指了指椅子。",
            "林清雪淡淡道：“喝茶。”她把杯子推过去。",
        ).joinToString("\n")
        assertEquals(
            listOf(TtsCharacter("林清雪", TtsGender.FEMALE, 3)),
            TtsRoleAnalyzer.detectCast(text, 0, text.length),
        )
        assertEquals(List(3) { TtsGender.FEMALE }, genders(text))
    }

    // Ranges -----------------------------------------------------------------

    @Test
    fun offsetsAreAbsoluteAndTextOutsideTheRangeIsNotRead() {
        val text = "前文。\n张三道：“好。”"
        assertEquals(
            listOf(
                TtsRoleSpan(4, 8, TtsSpeechKind.NARRATION),
                TtsRoleSpan(8, 12, TtsSpeechKind.DIALOGUE, "张三"),
            ),
            TtsRoleAnalyzer.analyze(text, 4, text.length),
        )
        assertEquals(
            listOf(TtsRoleSpan(8, 12, TtsSpeechKind.DIALOGUE)),
            TtsRoleAnalyzer.analyze(text, 8, text.length),
        )
    }

    @Test
    fun windowsLineEndingsAndSurrogatePairs() {
        val crlf = "张三道：“第一句。”\r\n李四道：“第二句。”\r\n"
        assertEquals(listOf("“第一句。”", "“第二句。”"), words(crlf))
        assertEquals(listOf("张三", "李四"), speakers(crlf))
        val emoji = "张三笑道：“😀好。”"
        assertEquals(listOf("“😀好。”"), words(emoji))
    }

    @Test
    fun messyInputIsAlwaysPartitionedExactly() {
        val messy = listOf(
            "",
            "“",
            "”",
            "“”",
            "\"\"\"",
            "“甲“乙”",
            "「『」』",
            "张三道：“\r\n“”\r\n\r\n　　”好。“",
            "😀“😀”😀张三笑道：“😀。”",
            "\n\n\n",
            "　　",
            "他心道：“……”",
            "“A，”B，“C”",
            "张",
            "道：“",
            "张的“的”的",
            "王五的：“",
            "阿小老“，”，“",
            "。“。”。",
        )
        for (text in messy) {
            for (from in -1..text.length + 1) {
                for (to in -1..text.length + 1) {
                    assertPartition(text, from, to)
                }
            }
            TtsRoleAnalyzer.detectCast(text, 0, text.length)
        }
    }

    @Test
    fun randomSoupNeverBreaksThePartition() {
        val pieces = listOf(
            "张三", "李四", "王", "阿", "小", "老", "他", "她", "的", "道", "说", "笑", "：", "，", "。", "！",
            "“", "”", "「", "」", "『", "』", "\"", "＂", "\n", "\r\n", "　　", " ", "😀", "心想", "所谓", "母亲",
            "众人", "听见", "有人", "……", "——", "欧阳", "哥", "姑娘",
        )
        val random = java.util.Random(20261224L)
        repeat(1500) {
            val text = buildString {
                repeat(random.nextInt(40)) { append(pieces[random.nextInt(pieces.size)]) }
            }
            assertPartition(text, 0, text.length)
            assertPartition(text, random.nextInt(text.length + 1), random.nextInt(text.length + 1))
            TtsRoleAnalyzer.detectCast(text, 0, text.length)
        }
    }

    // Window -----------------------------------------------------------------

    @Test
    fun windowOfShortTextIsTheWholeText() {
        assertTrue(TtsRoleAnalyzer.windowAround("", 0).isEmpty())
        assertEquals(0..6, TtsRoleAnalyzer.windowAround("abc\ndef", 5))
        assertEquals(0..6, TtsRoleAnalyzer.windowAround("abc\ndef", -5))
        assertEquals(0..6, TtsRoleAnalyzer.windowAround("abc\ndef", 100))
    }

    @Test
    fun windowOfAHugeBookIsBoundedAndParagraphAligned() {
        val book = ("甲".repeat(99) + "\n").repeat(30_000)
        assertEquals(1_498_000..1_504_099, TtsRoleAnalyzer.windowAround(book, 1_500_000))
        val solid = "乙".repeat(1_000_000)
        assertEquals(498_000..504_000, TtsRoleAnalyzer.windowAround(solid, 500_000))
    }

    @Test
    fun windowReachesBackToTheTagOfALongSpeech() {
        // Lines of 100 and 500 chars: the speech starts at 5000, its last paragraph at 8500.
        val narration = ("丙".repeat(98) + "。\n").repeat(50)
        val tag = "她缓缓道：“" + "乙".repeat(492) + "。\n"
        val middle = ("“" + "甲".repeat(497) + "。\n").repeat(6)
        val end = "“" + "甲".repeat(496) + "。”\n"
        val text = narration + tag + middle + end + narration.repeat(2)

        val range = TtsRoleAnalyzer.windowAround(text, 8600)
        assertEquals(5000..12_699, range)
        val span = TtsRoleAnalyzer.analyze(text, range.first, range.last + 1)
            .first { 8600 >= it.start && 8600 < it.endExclusive }
        assertEquals(TtsGender.FEMALE, span.gender)
    }

    @Test
    fun windowTakesInTheRestOfASpeechAtItsEnd() {
        val narration = ("丙".repeat(98) + "。\n").repeat(39)
        val opening = "“" + "甲".repeat(997) + "。\n"
        val closing = "“" + "甲".repeat(96) + "。”\n"
        val text = narration + opening + "\n" + closing + narration
        assertEquals(0..5000, TtsRoleAnalyzer.windowAround(text, 0))
    }
}
