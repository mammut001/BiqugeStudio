package app.maoyankanshu.novel.selfuse.ui.reader

/**
 * Rule-based split of book text into narration, dialogue and thought, with a speaker
 * and a gender only where the text states them. Precision comes first: a wrong guess
 * sounds worse than the generic dialogue voice, so anything unsure stays null/UNKNOWN.
 *
 * All offsets are in the raw book string. Pure Kotlin, JVM-testable.
 */
object TtsRoleAnalyzer {

    private const val LOOKBACK_CHARS = 2000
    private const val LOOKAHEAD_CHARS = 4000
    private const val ALIGN_SLACK_CHARS = 1000

    /** Farthest a window stretches to keep a speech over several paragraphs whole. */
    private const val SPEECH_LOOKBACK_CHARS = 6000
    private const val SPEECH_LOOKAHEAD_CHARS = 3000

    /** Longest quote on one line, and longest reach of a quote over hard-wrapped lines. */
    private const val MAX_QUOTE_CHARS = 1500
    private const val MAX_WRAPPED_CHARS = 500
    private const val MAX_WRAPPED_LINES = 16

    /** A quote that never closes counts as speech only up to the end of a line this short. */
    private const val MAX_UNCLOSED_CHARS = 200

    private const val CONTEXT_CHARS = 80
    private const val TERM_CONTEXT_CHARS = 40
    private const val MAX_TERM_LETTERS = 12
    private const val MAX_EMBEDDED_LETTERS = 20
    private const val MAX_INFERRED_TURNS = 4
    private const val MIN_WRAPPED_LINE = 16
    private const val MIN_GENDER_VOTES = 3

    // Words that may directly follow a subject.
    private const val ACTION =
        "道|说|說|问|問|笑|叫|喊|喝|骂|罵|叹|嘆|歎|哼|吼|嚷|哭|答|皱|皺|摇|搖|愣|怔|瞪|盯|瞥|抬|又|也|便|就|却|卻|" +
            "忽然|忽地|突然|突地|猛|缓缓|緩緩|缓声|默默|默然|微笑|微微|微一|点头|点了|点点|點頭|點了|點點|看|望|想|忙|" +
            "连忙|连声|连连|連忙|連聲|連連|立刻|立即|立马|立馬|当即|當即|向|朝|对|對|冲|衝|跟|与|與|给|給|拱|抱|" +
            "摆|擺|挥|揮|伸手|拍了|拍拍|拍着|拍著|指着|指著|指了|耸|聳|撇|挑|眨|闭|閉|睁|睜|咬|深吸|深深|" +
            "顿了|顿时|顿住|頓了|頓時|頓住|仍|还|還|只|已|先|再|满脸|满眼|满意|滿臉|滿眼|滿意|似|" +
            "沉声|沉聲|沉默|沉吟|沉着|沉著|沉思|冷冷|冷笑|冷声|冷聲|冷哼|冷然|淡淡|淡然|淡笑|" +
            "轻声|轻轻|轻笑|轻叹|輕聲|輕輕|輕笑|輕嘆|柔声|柔聲|厉|厲|大声|大聲|大笑|大喝|大叫|大喊|大怒|大惊|大驚|" +
            "大吼|大骂|大罵|低声|低聲|低头|低頭|低喝|低语|低語|低笑|低低|低吼|苦笑|苦着|苦著|怒|急|小声|小聲|" +
            "开口|開口|接|回头|回頭|回过|回過|回答|回道|回了|回应|回應|应声|应道|應聲|應道|听|聽|闻言|聞言|" +
            "见状|見狀|见此|見此|面色|面无|面無|面带|面帶|面露|脸|臉|神色|神情|眼|眉头|眉頭|眉毛|嘴|目光|语气|語氣|" +
            "声音|聲音|心中|心里|心裡|心下|心想|暗暗|暗道|暗想|暗自|有些|有点|有點|忍|不由|正色|正要|正在|平静|平靜|" +
            "郑重|鄭重|随即|随口|随手|随后|隨即|隨口|隨手|隨後|顺口|順口|继续|繼續|终于|終於|半晌|良久|" +
            "转身|转头|转过|轉身|轉頭|轉過|站起|站在|站了|起身|坐在|坐下|坐直|走上|走过|走過|走了|走到|走进|走進|" +
            "走出|走来|走來|上前|挠|撓|长叹|長嘆|长长|長長|哈哈|呵呵|呵斥|嘿嘿|嗤|啐|嗔|娇声|娇笑|嬌聲|嬌笑|幽幽|" +
            "朗声|朗聲|朗笑|扬声|扬起|扬眉|揚聲|揚起|揚眉|高声|高聲|高兴|高興|插嘴|插话|插話|插口|打断|打斷|打量|打了|" +
            "反问|反問|反驳|反駁|追问|追問|质问|質問|询问|詢問|解释|解釋|补充|補充|提醒|吩咐|安慰|催|抱怨|嘀咕|嘟囔|" +
            "喃喃|讪|訕|尴|尷|故作|假装|假裝|思索|思考|思忖|犹豫|猶豫|迟疑|遲疑|马上|馬上|蓦|驀|霍然|陡然|愕然|恍然|" +
            "傲然|悠然|黯然|讶然|訝然|愤然|憤然|温声|溫聲|温和|溫和|干笑|乾笑|干咳|乾咳|咳|莞|嫣然|白了|" +
            "仰头|仰頭|扭头|扭頭|侧头|側頭|歪头|歪着|搓|捂|攥|握着|握著|放下|端起|拿起|递|遞|停下|停住|停了|" +
            "脚步|腳步|手一|手中|手指|" +
            // Manner words that sit between a name and its speech verb.
            "无奈|無奈|好奇|疑惑|惊讶|驚訝|诧异|詫異|激动|激動|兴奋|興奮|赶紧|趕緊|赶忙|趕忙|急忙|认真|認真|得意|不禁|忍不住|" +
            // These start with a surname character and would otherwise pass as names.
            "安抚|安撫|高呼|高喊|高叫|祝贺|祝賀|祝福(?=道|说|說)|温言|溫言|许诺|許諾|沈声|沈聲|庄重|莊重|雷霆|龙颜|龍顏|" +
            // Adverbs that would otherwise be swallowed by a two-character name.
            "略一|略略|稍一|稍稍|头也|頭也|才(?=道|说|說|开口|開口)"

    // What may also follow a name, without making a clause that starts with it subjectless.
    private const val AFTER_NAME =
        "毫不|毫无|毫無|漫不|满不|滿不|面不|并(?=不|没|未)|並(?=不|沒|未)|含笑|含着|含著|赔笑|賠笑|咧嘴|咧开|咧開|" +
            "眯眼|眯着|眯著|眯起|惊道|驚道|惊呼|驚呼|奇道|(?:则|則|亦|遂)(?=(?:$ACTION))"

    // Other ways a clause without a subject may begin.
    private const val MORE_LEAD =
        "过|過|片刻|半天|之后|之後|而后|而後|最后|最後|一会|一會|许久|許久|张口|張口|张嘴|張嘴|温柔|溫柔|" +
            "莫名|胡乱|胡亂|顾不|顧不|严肃|嚴肅|严厉|嚴厲|安静|安靜|安然|气|氣|喜|乐|樂|恨|惊|驚|吓|嚇|慌|赶|趕|" +
            "干脆|乾脆|毫|漫不|意味|颇|頗|很|极|極|不悦|不悅|不屑|不满|不滿|不耐|不解|不紧|不緊|不动声色|不動聲色|" +
            "手上|手里|手裡|脚下|腳下|身子|身形|身体|身體|头也|頭也|仿佛|彷彿|像是|故意|" +
            "压|壓|咧|扯|翻|靠|倚|举|舉|放|收|端|拿|推|拉|扶|挡|擋|拦|攔|踏|迈|邁|呆|僵|缩|縮|颤|顫|抖|喘|噗|" +
            "扑哧|撲哧|冷|淡|轻|輕|柔|低|" +
            "一边|一邊|一面|一脸|一臉|一把|一愣|一怔|一笑|这才|這才"

    private val NAME_BOUNDARY = Regex("^(?:的|这|這|那|一|不|$ACTION|$AFTER_NAME)")
    private val VERB_LEAD = Regex("^(?:$ACTION|$MORE_LEAD)")

    private val VERB_END = Regex(
        "(?:(?<![知难難味一两兩几幾这這那通街隧轨軌管频頻赛渠车車弯地公霸厚门門赤写寫报報])道|" +
            "说|說|问|問|喊|叫|吼|骂|罵|嚷|曰|开口|開口|发话|發話|插嘴|插话|插話|打断|打斷|接口|接话|接話|应声|應聲|" +
            "解释|解釋|补充|補充|提醒|吩咐|命令|安慰|抱怨|催促|请求|請求|哀求|宣布|介绍|介紹|嘀咕|嘟囔|喃喃|低语|低語|" +
            "大喝|低喝|怒喝|冷喝|喝问|喝問|呵斥|训斥|訓斥|怒斥|质问|質問|询问|詢問|追问|追問|反问|反問)$",
    )
    private val VERB_TAIL = Regex(
        "(?:了|着|著)?(?:一声|一聲|一句|起来|起來|完|罢|罷)?(?:了|着|著)?(?:他们|她们|他們|她們|他|她)?(?:一声|一聲|一句)?$",
    )
    private val FALSE_VERB = Regex(
        "(?:小说|小說|传说|傳說|听说|聽說|据说|據說|虽说|雖說|话说|話說|再说|再說|按说|按說|比如说|比如說|" +
            "学说|學說|学问|學問|访问|訪問|疑问|疑問|名叫|被叫|难道|難道)$",
    )

    private const val THOUGHT_WORDS =
        "(?:心想|心道|心说|心說|暗道|暗想|想道(?![歉理德])|心中道|心里道|心裡道|心下道|心中想|心里想|心裡想|心下想|" +
            "心里说|心裡說|心中说|心中說|寻思|尋思|暗忖|心忖|思忖|腹诽|腹誹|默念|默想)"
    private val THOUGHT_END = Regex("(?<![进進入钻鑽出条條个個])$THOUGHT_WORDS(?:道|着|著|了)?$")

    private val WRITTEN = Regex(
        "(?:写着|寫著|寫着|写道|寫道|写有|寫有|写了|寫了|刻着|刻著|上书|上書|题着|題著|题写|題寫|印着|印著|绣着|繡著|" +
            "标着|標著|显示|顯示|弹出|彈出|落款)[^。！？!?]{0,8}$",
    )
    private val SIGN = Regex(
        "(?:一张纸|一張紙|纸上|紙上|纸条|紙條|字条|字條|木牌|牌子|石碑|牌匾|匾额|匾額|告示|公告|横幅|橫幅|短信|信上|招牌)" +
            "[^。！？!?]{0,6}[：:]$",
    )
    private val TERM_BEFORE = Regex(
        "(?:所谓|所謂|叫做|叫作|叫|称为|稱為|称之为|稱之為|称作|稱作|称|稱|号称|號稱|名为|名為|名叫|名曰|绰号|綽號|" +
            "外号|外號|人称|人稱|一个|一個|这个|這個|那个|那個|这种|這種|那种|那種|一种|一種|什么|什麼)" +
            "(?:他|她|我|你|它)?的?$",
    )
    private val TERM_AFTER = Regex(
        "^(?:的|二字|两字|兩字|两个字|兩個字|三个字|三個字|四个字|四個字|四字|这个词|這個詞|这个字|這個字|" +
            "这两个字|這兩個字|之称|之稱|一词|一詞|之类|之類|、)",
    )
    private const val SOUND_CHARS = "轰轟砰嘭咚哐啪咔嚓嗖哗嘩嘶噗叮嗡咻吱咣哧噼当當铛鐺滴答嗒呜嗷隆喀嘎扑撲唰刷呼嘀嘟锵鏘啦"
    private val SOUND_AFTER = Regex("^的?(?:一[声聲阵陣]|几声|幾聲|两声|兩聲|巨[响響]|声|聲)")
    private val SOUND_OF = Regex("^的一[声聲下]")

    private val REACTION = Regex("听完|聽完|听了|聽了|听罢|聽罷|听到|聽到|听见|聽見|听后|聽後|一听|一聽|闻言|聞言|见状|見狀|见此|見此")
    private val NOT_A_TAG = Regex(
        "没想到|沒想到|想不到|听|聽|不知|没有|沒有|没法|沒法|无法|無法|不敢|不肯|不愿|不願|没等|沒等|还没|還沒|" +
            "正要|正想|刚要|剛要|本想|这么|這麼|那么|那麼|什么|什麼|怎么|怎麼",
    )

    /** A lead-in ending in a colon with one of these introduces someone else's reply. */
    private val REPLY = Regex("接口|接话|接話|插嘴|插话|插話|打断|打斷|接过|接過|回道|答道|回答|应道|應道|反问|反問")
    private val GROUP = Regex("齐声|齊聲|齐齐|齊齊|异口同声|異口同聲|纷纷|紛紛|有人|一人")
    private val PLURAL = Regex(
        "^(?:众|眾|大家|两人|兩人|二人|三人|几人|幾人|有人|他们|她们|他們|她們|我们|我們|你们|你們|所有人|其他人|一群|" +
            "几个|幾個|两个|兩個|那些|这些|這些)",
    )
    private val FILLER = Regex(
        "^(?:只见|只見|只听|只聽|就见|就見|却见|卻見|这时候|這時候|这时|這時|此时|此時|那时|忽然|突然|随即|隨即|接着|接著|" +
            "然后|然後|于是|於是|然而|不过|不過|只是|但是|可是|但|而后|而後|而|果然|当下|當下|方才|一旁的|身旁的|身边的|" +
            "身邊的|旁边的|旁邊的|对面的|對面的|门外的|門外的|身后的|身後的|一边的|一邊的|为首的|為首的|领头的|領頭的|" +
            "其中|这下|這下|倒是|" +
            "(?:却听|卻聽|便听|便聽|就听|就聽|又听|又聽|便见|便見)(?![了到见見得完着著过過话話从從闻聞说說出]))",
    )
    private val PERCEPTION = Regex("听见|聽見|听到|聽到|听得|聽得")
    private val ECHO = Regex("^(?:这|這|此|后|後|了|声|聲|完|罢|罷|他|她|的|之)")
    private val OWN_PART = Regex("^(?:声音|聲音|嗓音|脸|臉|眼|目光|眉|嘴|神|表情|语气|語氣|面色|笑容)")
    private val HEADING = Regex("^第[0-9零〇一二三四五六七八九十百千万两兩]{1,9}[章节節回卷集部]")

    private val DESCRIPTOR = Regex(
        "^(?:那|这|這)?一?(?:个|個|名|位)?(?:[白黑青红紅紫蓝藍绿綠灰黄黃]衣|年轻|年輕|中年|老|小)?" +
            "(老者|老头|老頭|老人|老妇|老婦|老妪|老嫗|老爷|老爺|老太太|老太|少年|少女|青年|中年人|男子|男人|男孩|女子|女人|" +
            "女孩|妇人|婦人|大汉|大漢|汉子|漢子|姑娘|小姐|夫人|太太|公子|少爷|少爺|先生|和尚|道士|师姐|師姐|师妹|師妹|" +
            "师兄|師兄|师弟|師弟|姐姐|妹妹|哥哥|弟弟|大哥|大姐|爸爸|妈妈|媽媽|母亲|母親|父亲|父親|爹爹|爹|娘亲|娘親|" +
            "爷爷|爺爺|奶奶|婆婆|叔叔|阿姨|大叔|大伯|大娘|大婶|大嬸|丫头|丫頭|丫鬟|小孩|孩子|老师|老師|师父|師父|" +
            "师尊|師尊|掌门|掌門|长老|長老|宗主|大人|殿下|王爷|王爺|王妃|皇帝|太子|太后|皇后|公主|郡主|仙子|圣女|聖女|" +
            "那人|这人|這人|来人|來人)",
    )

    private const val SURNAMES =
        "王李张張刘劉陈陳杨楊黄黃赵趙吴吳周徐孙孫朱胡郭林何郑鄭梁谢謝宋唐韩韓冯馮邓鄧曹彭曾萧蕭肖田董袁潘蒋蔣蔡余杜叶葉" +
            "程苏蘇魏吕呂丁沈姚卢盧姜崔钟鍾谭譚陆陸汪范金石廖贾賈夏韦韋傅白邹鄒孟熊秦邱江尹薛阎閻段雷侯龙龍史陶黎贺賀顾顧" +
            "毛郝龚龔邵钱錢严嚴覃戴莫孔汤湯庄莊柳楚洛聂聶卫衛温溫康祝俞洪岳齐齊裴穆霍苗鲁魯葛柯樊乔喬颜顏纪紀凌季童马馬高方" +
            "许許罗羅华華云雲慕墨秋安"
    private val COMPOUND_SURNAMES = listOf(
        "欧阳", "歐陽", "上官", "司马", "司馬", "诸葛", "諸葛", "东方", "東方", "独孤", "獨孤", "慕容", "令狐", "皇甫",
        "尉迟", "尉遲", "公孙", "公孫", "轩辕", "軒轅", "南宫", "南宮", "西门", "西門", "长孙", "長孫", "宇文", "夏侯", "司徒",
    )

    /** Ordinary words that begin with a surname character. */
    private val NOT_NAMES = Regex(
        "^(?:马上|馬上|高声|高聲|高兴|高興|高高|高手|方才|方法|方向|方面|张口|張口|张嘴|張嘴|张大|張大|张开|張開|何况|何況|" +
            "何必|何时|何時|何事|何人|何止|何苦|曾经|曾經|王爷|王爺|王妃|王子|王上|王后|王府|王座|周围|周圍|周身|周遭|陆续|" +
            "陸續|金光|黄昏|黃昏|石头|石頭|白眼|白光|白色|白天|夏天|秋天|秋风|秋風|江湖|林中|林间|林間|田地|苏醒|蘇醒|郑重|" +
            "鄭重|温和|溫和|温声|溫聲|温柔|溫柔|安静|安靜|安慰|安然|安心|程度|段时|段時|雷声|雷聲|雷鸣|雷鳴|龙椅|龍椅|龙头|" +
            "龍頭|谢谢|謝謝|许久|許久|许多|許多|严肃|嚴肅|严厉|嚴厲|钟声|鐘聲|汤药|湯藥|史上|余光|余下|丁点|叶子|葉子|柳眉|" +
            "胡乱|胡亂|胡说|胡說|胡扯|纪念|紀念|康复|季节|季節|童声|童聲|毛病|熊熊|楚楚|凌空|凌乱|凌亂|莫非|莫要|莫名|莫急|" +
            "莫怕|孟浪|唐突|黎明|岳父|岳母|齐声|齊聲|齐齐|齊齊|顾不|顧不|顾左|顧左|洪亮|云淡|雲淡|云云|华丽|華麗|" +
            "安抚|安撫|高呼|高喊|高叫|祝贺|祝賀|祝福(?=道|说|說)|沈声|沈聲|庄重|莊重|霍然|" +
            // These can be names too: only the words that follow them tell.
            "(?:温言|溫言|许诺|許諾)(?=道|说|說|安|相|劝|勸|软|軟|细语|細語)|雷霆(?=大怒|震怒|之)|(?:龙颜|龍顏)(?=大|震))",
    )
    private val TITLE_SUFFIXES = listOf(
        "姑娘", "小姐", "公子", "先生", "夫人", "太太", "老师", "老師", "师兄", "師兄", "师姐", "師姐", "师弟", "師弟",
        "师妹", "師妹", "掌门", "掌門", "长老", "長老", "老爷", "老爺", "少爷", "少爺", "大人", "医生", "醫生", "大夫", "秀才",
        "道长", "道長", "叔", "伯", "婶", "嬸", "嫂", "哥", "姐", "爷", "爺", "兄", "总", "總",
    )
    private const val BAD_GIVEN =
        "的了着著地得是在也都就又还還这這那个個们們和与與对對向朝被把将將从從到于於为為而但却卻只便已很更最她他它我你您" +
            "吗嗎呢吧啊呀哦嗯道说說问問笑叫喊叹嘆歎喝骂罵哼吼"
    private const val BAD_SECOND_GIVEN = "不一"
    private const val NOT_AFTER_A = "姨婆妈媽公爸爹哥姐弟妹的了弥彌拉斯"
    private const val NOT_AFTER_XIAO =
        "姐心声聲时時子孩伙丫的人个個说說道问問鬼贼賊店二厮廝和娘姑妹弟哥兄小型半步题題事路镇鎮院手嘴脸臉眼"
    private const val NOT_BEFORE_GE = "大二三四五六七八九小哥姐这這那个個的他她我你老师師表堂一位名和与與亲親好各令其阿"

    private val MALE_COMPOUNDS = listOf("姐夫", "妹夫", "姑父", "姨夫", "姑爷", "姑爺")
    private val FEMALE_TITLES = listOf(
        "女", "女子", "女人", "女孩", "姑娘", "小姐", "夫人", "太太", "老太", "娘子", "娘娘", "娘亲", "娘親", "娘", "母亲",
        "母親", "妈", "媽", "婆", "奶奶", "姥姥", "阿姨", "婶", "嬸", "姑姑", "嫂", "姐", "妹", "仙子", "王妃", "皇后",
        "太后", "郡主", "公主", "丫鬟", "丫头", "丫頭", "妇", "婦", "妇人", "婦人", "老妪", "老嫗", "师太", "師太",
    )
    private val MALE_TITLES = listOf(
        "男", "男子", "男人", "男孩", "公子", "少爷", "少爺", "先生", "爷", "爺", "爸", "爹", "父亲", "父親", "叔", "伯",
        "舅", "哥", "弟", "兄", "少年", "青年", "汉子", "漢子", "大汉", "大漢", "老者", "老头", "老頭", "和尚", "太子",
        "王子", "陛下", "皇帝",
    )
    // Who else a clause opening with 他 or 她 may be about.
    private val FEMALE_KIN =
        Regex("^(?:老婆|女朋友|妻子|女儿|女兒|弟妹|[大小二三四老亲親]?(?:妈|媽|娘|姑姑|姨|姐|妹|嫂))")
    private val MALE_KIN = Regex("^(?:老公|男朋友|丈夫|儿子|兒子|[大小二三四老亲親]?(?:爸|爹|哥|弟|兄|叔|舅))")
    private val COMPANION = Regex("^(?:朋友|同学|同學|同事|室友|秘书|秘書|助理|弟子|徒弟)")
    private val SAME_PERSON =
        Regex("^(?:(?:小?孩子|小孩|男子|男人|女子|女人|少年|少女)(?:气|氣|般|似|汉|漢|心|时|時)|老人家|大人大量|这人|這人|那人)")

    /** 对面 as a place: "他对面前的少女道" is 对 followed by 面前, and he is speaking. */
    private const val OPPOSITE = "(?:对面|對面)(?![前色带帶无無露目容含如]|[红紅]耳|不改|沉[如似])"
    private val BESIDE = Regex(
        "^(?:身边|身邊|身旁|身侧|身側|身后|身後|身前|背后|背後|$OPPOSITE|面前|前方|后方|後方|头顶|頭頂|怀里|懷里|懷裡|懷裏|" +
            "耳|脑|腦)",
    )
    private val SOUNDING = Regex("传来|傳來|响起|響起|传出|傳出")
    private val VOICE = Regex("声音|聲音|嗓音|[男女][声聲]")
    private val FEMALE_VOICE = Regex("女[声聲]|女[^，,]{0,8}(?:声音|聲音|嗓音)")
    private val MALE_VOICE = Regex("男[声聲]|男[^，,]{0,8}(?:声音|聲音|嗓音)")

    /** "对面传来…": whoever is over there, not the subject of the clause before. */
    private val ACROSS = Regex("^(?:对方(?!才)|對方(?!才)|$OPPOSITE)")

    /** "站在一旁的李四": the subject follows the place. */
    private val PLACED = Regex("^(?:站在|坐在)[^的，,]{0,8}[旁边邊后後前侧側处處口上下中里裡面]的")

    /** "石阶上" and "柳树下" start like a surname but are places, not people. */
    private val PLACE_END = Regex("[上下中里裡内內旁边邊前后後侧側处處]$")

    // A tag clause saying that the same person speaks on.
    private val RESUMES = Regex("接着|接著|继续|繼續")
    private val PAUSES = Regex("顿了顿|頓了頓|停了停|说完|說完|说着|说著|說著|說着|随即|隨即")

    private val HE = Regex("(?<!其)他(?![们們])")
    private val SHE = Regex("她(?![们們])")

    private const val FEMALE_NAME_CHARS = "娜婷娟芳妍嫣婉媛娇嬌丽麗莉薇蓉倩雯梅兰蘭瑶瑤琳玲萍霞"
    private const val MALE_NAME_CHARS = "刚剛强強伟偉勇军軍峰龙龍虎豪杰傑磊鹏鵬涛濤斌雄彪"

    private val SENTENCE_BREAKS = charArrayOf('。', '！', '？', '!', '?', '；', ';')
    private val SENTENCE_STOPS = charArrayOf('。', '！', '？', '!', '?', '；', ';', '“', '「', '『', '"', '＂')
    private val CLAUSE_STOPS = SENTENCE_STOPS + charArrayOf('，', ',', '：', ':')

    private class Line(val start: Int, val end: Int, val hardBreak: Boolean)

    /** [pronoun] is set when the clause only says 他, 她, 我 or 你. */
    private class Actor(val name: String?, val gender: TtsGender, val pronoun: Char? = null)

    /** The clause names nobody: look at the clause before it. */
    private val NO_SUBJECT = Actor(null, TtsGender.UNKNOWN)

    /** Several people, or someone the rules cannot identify: stop looking. */
    private val GENERIC = Actor(null, TtsGender.UNKNOWN)

    private class PreTag(val actor: Actor, val hasVerb: Boolean, val sentence: String)

    private class Quote(
        val open: Int,
        val end: Int,
        val firstLine: Int,
        val lastLine: Int,
        val closed: Boolean,
        val continued: Boolean,
        val continuesNext: Boolean,
    ) {
        var kind: TtsSpeechKind = TtsSpeechKind.NARRATION
        var actor: Actor? = null
        var blocked = false
        var inferredName: String? = null

        /** The narration [actor] was read from. */
        var tag = ""
    }

    private class Paragraph(val start: Int, val end: Int) {
        val quotes = ArrayList<Quote>()
        val speech = ArrayList<Quote>()
    }

    /**
     * Spans covering exactly `[from, to)` (clamped to [text]): sorted, contiguous and
     * non-empty. Nothing outside that range is read. A narration span may hold only
     * whitespace or punctuation, for example the line break between two quotes.
     */
    fun analyze(
        text: String,
        from: Int,
        to: Int,
        knownNames: Set<String> = emptySet(),
    ): List<TtsRoleSpan> {
        val start = from.coerceIn(0, text.length)
        val end = to.coerceIn(start, text.length)
        if (start >= end) return emptyList()
        val pass = Pass(text.substring(start, end), knownNames)
        pass.attribute()
        return pass.spans(start)
    }

    /**
     * Inclusive range of whole lines around [offset] to hand to [analyze] (as
     * `first` and `last + 1`). Work is bounded, whatever the size of [text].
     */
    fun windowAround(text: String, offset: Int): IntRange {
        val length = text.length
        if (length == 0) return IntRange.EMPTY
        val anchor = offset.coerceIn(0, length - 1)

        var start = (anchor - LOOKBACK_CHARS).coerceAtLeast(0)
        if (start > 0) {
            val floor = (start - ALIGN_SLACK_CHARS).coerceAtLeast(0)
            var i = start
            while (i > floor && text[i - 1] != '\n') i--
            if (i == 0 || text[i - 1] == '\n') {
                start = i
            } else if (text[start].isLowSurrogate()) {
                start--
            }
        }
        // A speech over several paragraphs repeats the opening mark on each, and only
        // the paragraph it started in says who is speaking.
        if (start > 0 && text[start - 1] == '\n') {
            val earliest = (anchor - SPEECH_LOOKBACK_CHARS).coerceAtLeast(0)
            while (opensWithQuote(text, start)) {
                val previous = previousLineStart(text, start, earliest)
                if (previous < 0) break
                start = previous
            }
        }

        var last = (anchor + LOOKAHEAD_CHARS).coerceAtMost(length - 1)
        if (last < length - 1) {
            val ceiling = (last + ALIGN_SLACK_CHARS).coerceAtMost(length - 1)
            var i = last
            while (i < ceiling && text[i] != '\n') i++
            if (text[i] == '\n' || i == length - 1) {
                last = i
            } else if (text[last].isHighSurrogate()) {
                last++
            }
        }
        return start..speechEnd(text, last)
    }

    private fun opensWithQuote(text: String, lineStart: Int): Boolean {
        var i = lineStart
        while (i < text.length && text[i] != '\n' && isBlankChar(text[i])) i++
        return i < text.length && isOpener(text[i])
    }

    /** Start of the non-blank line before [lineStart]; -1 if none starts at or after [earliest]. */
    private fun previousLineStart(text: String, lineStart: Int, earliest: Int): Int {
        var end = lineStart
        while (end > earliest) {
            var i = end - 1
            while (i > earliest && text[i - 1] != '\n') i--
            if (i > 0 && text[i - 1] != '\n') return -1
            if ((i until end).any { !isBlankChar(text[it]) }) return i
            end = i
        }
        return -1
    }

    /**
     * [last], or the end of the quote-led lines that follow it: a long paragraph of a
     * speech is only recognised when the window also holds what comes after it.
     */
    private fun speechEnd(text: String, last: Int): Int {
        if (text[last] != '\n') return last
        val limit = (last + SPEECH_LOOKAHEAD_CHARS).coerceAtMost(text.length - 1)
        var result = last
        var next = last + 1
        while (next <= limit) {
            var end = next
            while (end < limit && text[end] != '\n') end++
            if (text[end] != '\n' && end < text.length - 1) break
            if ((next..end).any { !isBlankChar(text[it]) }) {
                if (!opensWithQuote(text, next)) break
                result = end
            }
            next = end + 1
        }
        return result
    }

    /**
     * Characters the text names as speakers in `[from, to)`, most lines first. A name
     * needs two lines, or one when it is already in [knownNames].
     */
    fun detectCast(
        text: String,
        from: Int,
        to: Int,
        knownNames: Set<String> = emptySet(),
    ): List<TtsCharacter> {
        val start = from.coerceIn(0, text.length)
        val end = to.coerceIn(start, text.length)
        if (start >= end) return emptyList()
        val pass = Pass(text.substring(start, end), knownNames)
        pass.attribute()
        return pass.cast(knownNames)
    }

    private fun isBlankChar(c: Char): Boolean =
        c.isWhitespace() || c == '\u00a0' || c == '\u3000' || c == '\ufeff'

    private fun isHan(c: Char): Boolean = c in '\u4e00'..'\u9fff' || c in '\u3400'..'\u4dbf'

    private fun isOpener(c: Char): Boolean =
        c == '“' || c == '「' || c == '『' || c == '"' || c == '＂'

    private fun closerOf(opener: Char): Char = when (opener) {
        '“' -> '”'
        '「' -> '」'
        '『' -> '』'
        else -> opener
    }

    private fun isMismatchedCloser(opener: Char, c: Char): Boolean =
        (opener == '“' && (c == '"' || c == '＂')) || ((opener == '"' || opener == '＂') && c == '”')

    private fun isSentenceEnd(c: Char): Boolean = c in "。！？!?…～"

    private fun endsWithSpeechVerb(clause: String): Boolean {
        val stem = clause.replace(VERB_TAIL, "")
        return VERB_END.containsMatchIn(stem) && !FALSE_VERB.containsMatchIn(stem)
    }

    private fun isSpeechClause(clause: String): Boolean =
        endsWithSpeechVerb(clause) || THOUGHT_END.containsMatchIn(clause)

    /** "又道" or "接着说"; "又羞又恼" is not one. */
    private fun resumes(tag: String): Boolean =
        RESUMES.containsMatchIn(tag) || tag.count { it == '又' } == 1

    private fun goesOn(tag: String): Boolean = resumes(tag) || PAUSES.containsMatchIn(tag)

    private fun stripFillers(clause: String): String {
        var rest = clause
        while (true) {
            val match = FILLER.find(rest) ?: return rest
            rest = rest.substring(match.range.last + 1)
        }
    }

    private fun genderOfTitle(title: String): TtsGender = when {
        MALE_COMPOUNDS.any { title.endsWith(it) } -> TtsGender.MALE
        FEMALE_TITLES.any { title.endsWith(it) } -> TtsGender.FEMALE
        MALE_TITLES.any { title.endsWith(it) } -> TtsGender.MALE
        else -> TtsGender.UNKNOWN
    }

    /** One run over a window; every offset here is relative to [s]. */
    private class Pass(private val s: String, knownNames: Set<String>) {
        private val known: List<String> =
            knownNames.filter { it.isNotBlank() }.sortedByDescending { it.length }
        private val lines: List<Line> = splitLines()
        private val joined = BooleanArray(lines.size)
        private val quotes = ArrayList<Quote>()
        private val paragraphs = ArrayList<Paragraph>()
        private val titled = HashMap<String, TtsGender>()
        /** From "他又道" after a named line; UNKNOWN once such tags disagree. */
        private val tagged = HashMap<String, TtsGender>()
        private val maleVotes = HashMap<String, Int>()
        private val femaleVotes = HashMap<String, Int>()

        fun attribute() {
            scanQuotes()
            buildParagraphs()
            for (paragraph in paragraphs) {
                for (quote in paragraph.quotes) {
                    quote.kind = classify(paragraph, quote)
                    if (quote.kind != TtsSpeechKind.NARRATION) paragraph.speech.add(quote)
                }
                tagParagraph(paragraph)
            }
            linkContinuations()
            collectVotes()
            alternate()
        }

        fun spans(offset: Int): List<TtsRoleSpan> {
            val result = ArrayList<TtsRoleSpan>()
            var cursor = 0
            for (quote in quotes) {
                if (quote.kind == TtsSpeechKind.NARRATION) continue
                if (quote.open > cursor) {
                    result.add(TtsRoleSpan(offset + cursor, offset + quote.open, TtsSpeechKind.NARRATION))
                }
                val name = quote.actor?.name ?: quote.inferredName
                var gender = quote.actor?.gender ?: TtsGender.UNKNOWN
                if (gender == TtsGender.UNKNOWN && name != null) gender = genderOfName(name)
                result.add(TtsRoleSpan(offset + quote.open, offset + quote.end, quote.kind, name, gender))
                cursor = quote.end
            }
            if (cursor < s.length) {
                result.add(TtsRoleSpan(offset + cursor, offset + s.length, TtsSpeechKind.NARRATION))
            }
            return result
        }

        fun cast(knownNames: Set<String>): List<TtsCharacter> {
            val counts = LinkedHashMap<String, Int>()
            for (paragraph in paragraphs) {
                var previous: Quote? = null
                for (quote in paragraph.speech) {
                    val before = previous
                    previous = quote
                    val name = quote.actor?.name ?: continue
                    // "“好吧，”王五叹道，“我认输。”" is one line, not two.
                    if (before != null && before.actor?.name == name && splitByTag(before, quote)) continue
                    counts[name] = (counts[name] ?: 0) + 1
                }
            }
            val result = ArrayList<TtsCharacter>()
            for ((name, count) in counts) {
                if (count >= 2 || name in knownNames) {
                    result.add(TtsCharacter(name, genderOfName(name), count))
                }
            }
            return result.sortedByDescending { it.lines }
        }

        /** Whether [second] is the rest of the sentence [first] broke off for its tag. */
        private fun splitByTag(first: Quote, second: Quote): Boolean {
            if (!first.closed) return false
            val last = s[first.end - 2]
            if (last != '，' && last != ',') return false
            val between = compact(first.end, second.open)
            return between.endsWith("，") || between.endsWith(",")
        }

        private fun splitLines(): List<Line> {
            val result = ArrayList<Line>()
            var lineStart = 0
            var blankBefore = false
            while (lineStart <= s.length) {
                var newline = lineStart
                while (newline < s.length && s[newline] != '\n') newline++
                var start = lineStart
                var end = newline
                while (start < end && isBlankChar(s[start])) start++
                while (end > start && isBlankChar(s[end - 1])) end--
                if (start < end) {
                    val hardBreak = blankBefore || PageIndex.isSourceParagraphIndent(s, lineStart)
                    result.add(Line(start, end, hardBreak))
                    blankBefore = false
                } else {
                    blankBefore = true
                }
                lineStart = newline + 1
            }
            return result
        }

        // Quotes ---------------------------------------------------------------

        private fun scanQuotes() {
            var lineIndex = 0
            var index = 0
            var continued = false
            while (lineIndex < lines.size) {
                val line = lines[lineIndex]
                if (index < line.start) index = line.start
                if (index >= line.end) {
                    lineIndex++
                    continue
                }
                val c = s[index]
                if (!isOpener(c)) {
                    index++
                    continue
                }
                var quote = closeQuote(lineIndex, index, continued)
                if (quote == null && c != '"' && c != '＂' &&
                    opensSpeech(lineIndex, index) && line.end - index <= MAX_UNCLOSED_CHARS
                ) {
                    quote = Quote(index, line.end, lineIndex, lineIndex, false, continued, false)
                }
                continued = false
                if (quote == null) {
                    index++
                    continue
                }
                quotes.add(quote)
                for (k in quote.firstLine + 1..quote.lastLine) joined[k] = true
                continued = quote.continuesNext
                lineIndex = quote.lastLine
                index = quote.end
            }
        }

        private fun opensSpeech(lineIndex: Int, open: Int): Boolean {
            var i = open - 1
            while (i >= lines[lineIndex].start && isBlankChar(s[i])) i--
            return i < lines[lineIndex].start || s[i] in "：:，,"
        }

        private fun closeQuote(firstLine: Int, open: Int, continued: Boolean): Quote? {
            val opener = s[open]
            val closer = closerOf(opener)
            val straight = opener == closer
            var lineIndex = firstLine
            var index = open + 1
            var depth = 1
            // Where a mistyped closing mark on the first line would end the quote.
            var typoEnd = -1
            while (true) {
                val line = lines[lineIndex]
                while (index < line.end) {
                    if (index - open > MAX_QUOTE_CHARS) return typoQuote(firstLine, open, typoEnd, continued)
                    val c = s[index]
                    if (c == closer) {
                        depth--
                        if (depth == 0) {
                            return Quote(open, index + 1, firstLine, lineIndex, true, continued, false)
                        }
                    } else if (!straight && c == opener) {
                        // A new opener on a later line means the first one never closed.
                        if (lineIndex != firstLine) return null
                        depth++
                        if (typoEnd < 0 && isSentenceEnd(s[index - 1])) typoEnd = index + 1
                    } else if (typoEnd < 0 && lineIndex == firstLine && isMismatchedCloser(opener, c)) {
                        typoEnd = index + 1
                    }
                    index++
                }
                if (typoEnd >= 0) return typoQuote(firstLine, open, typoEnd, continued)
                val nextIndex = lineIndex + 1
                if (nextIndex >= lines.size) return null
                val next = lines[nextIndex]
                if (s[next.start] == opener) {
                    // A speech over several paragraphs repeats the opening mark on each.
                    if (!opensSpeech(firstLine, open)) return null
                    return Quote(open, line.end, firstLine, lineIndex, false, continued, true)
                }
                if (next.hardBreak) return null
                if (straight && isSentenceEnd(s[line.end - 1])) return null
                if (next.start - open > MAX_WRAPPED_CHARS || nextIndex - firstLine > MAX_WRAPPED_LINES) return null
                lineIndex = nextIndex
                index = next.start
            }
        }

        private fun typoQuote(firstLine: Int, open: Int, typoEnd: Int, continued: Boolean): Quote? =
            if (typoEnd < 0) null else Quote(open, typoEnd, firstLine, firstLine, true, continued, false)

        // Paragraphs -----------------------------------------------------------

        private fun buildParagraphs() {
            var first = 0
            var quoteIndex = 0
            for (k in 1..lines.size) {
                if (k < lines.size && (joined[k] || isWrapped(lines[k - 1], lines[k]))) continue
                val paragraph = Paragraph(lines[first].start, lines[k - 1].end)
                while (quoteIndex < quotes.size && quotes[quoteIndex].open < paragraph.end) {
                    paragraph.quotes.add(quotes[quoteIndex])
                    quoteIndex++
                }
                paragraphs.add(paragraph)
                first = k
            }
        }

        private fun isWrapped(previous: Line, next: Line): Boolean {
            val last = s[previous.end - 1]
            if (last == '：' || last == ':') return true
            if (next.hardBreak) return false
            if (last == '，' || last == ',' || last == '、' || last == '；') return true
            if (previous.end - previous.start < MIN_WRAPPED_LINE) return false
            val head = s.substring(previous.start, previous.start + MIN_WRAPPED_LINE)
            return isHan(last) && !HEADING.containsMatchIn(head)
        }

        /** `[from, to)` without whitespace, so hard wraps do not split words. */
        private fun compact(from: Int, to: Int): String {
            val out = StringBuilder()
            for (i in from until to) {
                if (!isBlankChar(s[i])) out.append(s[i])
            }
            return out.toString()
        }

        // Speech or not --------------------------------------------------------

        private fun classify(paragraph: Paragraph, quote: Quote): TtsSpeechKind {
            val contentEnd = if (quote.closed) quote.end - 1 else quote.end
            var letters = 0
            var sounds = 0
            var last = ' '
            for (i in quote.open + 1 until contentEnd) {
                val c = s[i]
                if (c.isLetterOrDigit()) {
                    letters++
                    if (c in SOUND_CHARS) sounds++
                }
                if (!isBlankChar(c)) last = c
            }
            if (letters == 0) return TtsSpeechKind.NARRATION

            val before = compact(maxOf(paragraph.start, quote.open - TERM_CONTEXT_CHARS), quote.open)
            val after = compact(quote.end, minOf(paragraph.end, quote.end + TERM_CONTEXT_CHARS))
            val stem = before.trimEnd('：', ':', '，', ',', '—')
            if (THOUGHT_END.containsMatchIn(stem)) return TtsSpeechKind.THOUGHT

            val lastClause = stem.substring(stem.lastIndexOfAny(charArrayOf('，', ',', '。', '！', '？', '：', ':')) + 1)
            val speechBefore = endsWithSpeechVerb(lastClause)
            if (!speechBefore && (WRITTEN.containsMatchIn(stem) || SIGN.containsMatchIn(before))) {
                return TtsSpeechKind.NARRATION
            }

            val afterClause = after.substringBefore('。').substringBefore('，').substringBefore('：')
            if (last !in "。！？!?…～~—，,.") {
                if (letters <= MAX_TERM_LETTERS &&
                    (TERM_BEFORE.containsMatchIn(before) || TERM_AFTER.containsMatchIn(after))
                ) {
                    return TtsSpeechKind.NARRATION
                }
                if (!speechBefore && letters <= MAX_EMBEDDED_LETTERS) {
                    val embeddedBefore = before.isNotEmpty() && isHan(before[before.length - 1])
                    val embeddedAfter = after.isNotEmpty() && isHan(after[0]) && !isSpeechClause(afterClause)
                    if (embeddedBefore || embeddedAfter) return TtsSpeechKind.NARRATION
                }
            }
            // A sound opening a paragraph ("“砰！”房门开了。") is nobody's line.
            if (sounds == letters &&
                (SOUND_AFTER.containsMatchIn(after) ||
                    (before.isEmpty() && (after.isEmpty() || !isSpeechClause(afterClause))))
            ) {
                return TtsSpeechKind.NARRATION
            }
            if (letters <= 4 && SOUND_OF.containsMatchIn(after)) return TtsSpeechKind.NARRATION

            // "他心想：" after this quote belongs to the next one, not to this one.
            val tail = after.trimStart('，', ',')
            val cut = tail.indexOfAny(charArrayOf('。', '！', '？', '!', '?', '，', ',', '：', ':', '“', '「'))
            val clause = if (cut >= 0) tail.substring(0, cut) else tail
            val introducesNext = cut >= 0 && (tail[cut] == '：' || tail[cut] == ':')
            if (!introducesNext && THOUGHT_END.containsMatchIn(clause)) return TtsSpeechKind.THOUGHT
            return TtsSpeechKind.DIALOGUE
        }

        // Speakers -------------------------------------------------------------

        private fun tagParagraph(paragraph: Paragraph) {
            val speech = paragraph.speech
            for (i in speech.indices) {
                val quote = speech[i]
                val preStart = if (i == 0) paragraph.start else speech[i - 1].end
                val postEnd = if (i + 1 < speech.size) speech[i + 1].open else paragraph.end
                val pre = preTag(preStart, quote.open)
                val actor = if (pre != null && pre.hasVerb) {
                    pre.actor
                } else {
                    postTag(quote, postEnd) ?: pre?.actor
                }
                // postTag keeps its own clause; otherwise the lead-in gave the actor.
                if (quote.tag.isEmpty() && pre != null) quote.tag = pre.sentence
                if (actor === GENERIC) {
                    quote.blocked = true
                } else {
                    quote.actor = actor
                }
            }
            for (i in 0 until speech.size - 1) splitQuoteBeat(speech[i], speech[i + 1])
            shareInParagraph(paragraph)
        }

        /** "张三笑道：" or a colon after an action, in the text leading up to a quote. */
        private fun preTag(start: Int, open: Int): PreTag? {
            val from = maxOf(start, open - CONTEXT_CHARS)
            var before = compact(from, open)
            if (from > start) before = before.substring(before.indexOfFirst { it in "。！？!?，," } + 1)
            val colon = before.endsWith("：") || before.endsWith(":")
            val stem = before.trimEnd('：', ':', '，', ',', '—')
            val sentence = stem.substring(stem.lastIndexOfAny(SENTENCE_BREAKS) + 1)
            val clauses = sentence.split('，', ',').filter { it.isNotEmpty() }
            if (clauses.isEmpty()) return null
            val hasVerb = isSpeechClause(clauses[clauses.size - 1])
            if (!hasVerb && !colon) return null
            val actor = subjectOfSentence(clauses) ?: return null
            return PreTag(actor, hasVerb, sentence)
        }

        private fun subjectOfSentence(clauses: List<String>): Actor? {
            val verbClause = clauses[clauses.size - 1]
            val heard = PERCEPTION.find(verbClause)
            if (heard != null) {
                val rest = verbClause.substring(heard.range.last + 1)
                if (rest.isNotEmpty() && !ECHO.containsMatchIn(rest)) {
                    val actor = subjectOf(rest)
                    return if (actor === NO_SUBJECT) GENERIC else actor
                }
            }
            for (k in clauses.indices.reversed()) {
                val actor = subjectOf(clauses[k])
                if (actor !== NO_SUBJECT) return actor
            }
            return null
        }

        /** "李四低声说" in the text following a quote. */
        private fun postTag(quote: Quote, end: Int): Actor? {
            val after = compact(quote.end, minOf(end, quote.end + CONTEXT_CHARS)).trimStart('，', ',')
            val stop = after.indexOfAny(SENTENCE_STOPS)
            val sentence = if (stop >= 0) after.substring(0, stop) else after
            val introducesNext = sentence.endsWith("：") || sentence.endsWith(":")
            val clauses = sentence.split('，', ',', '：', ':').filter { it.isNotEmpty() }
            if (clauses.isEmpty()) return null
            val first = clauses[0]
            if (REACTION.containsMatchIn(first)) {
                // A listener reacting: the quote is not theirs.
                quote.blocked = true
                return null
            }
            var verbClause: String? = null
            if (isSpeechClause(first)) {
                verbClause = first
            } else if (clauses.size > 1 &&
                VERB_LEAD.containsMatchIn(stripFillers(clauses[1])) &&
                isSpeechClause(clauses[1])
            ) {
                verbClause = clauses[1]
            }
            if (verbClause == null || NOT_A_TAG.containsMatchIn(verbClause)) return null
            if (introducesNext && REPLY.containsMatchIn(sentence)) {
                quote.blocked = true
                return null
            }
            val actor = subjectOf(first)
            if (actor === NO_SUBJECT) return null
            quote.tag = sentence
            return actor
        }

        /** "A，"她叹了口气，"B": one speaker even without a speech verb. */
        private fun splitQuoteBeat(first: Quote, second: Quote) {
            if (first.actor != null || first.blocked || !first.closed) return
            val last = s[first.end - 2]
            if (last != '，' && last != ',') return
            if (second.open - first.end > CONTEXT_CHARS) return
            val between = compact(first.end, second.open)
            if (between.isEmpty() || between[between.length - 1] !in "，,：:") return
            if (between.indexOfAny(SENTENCE_STOPS) >= 0) return
            if (REACTION.containsMatchIn(between) || NOT_A_TAG.containsMatchIn(between)) return
            val actor = subjectOf(between.substring(0, between.indexOfAny(charArrayOf('，', ',', '：', ':'))))
            if (actor !== NO_SUBJECT && actor !== GENERIC) {
                first.actor = actor
                first.tag = between
            }
        }

        private fun shareInParagraph(paragraph: Paragraph) {
            val speech = paragraph.speech
            val names = speech.mapNotNull { it.actor?.name }.distinct()
            if (names.size > 1) return
            val name = names.firstOrNull()

            // The tags that speak of one person. "我" and "你" never do. Next to a name,
            // "他" or "她" does only when its clause says the same speech goes on.
            val same = ArrayList<Quote>()
            var onSpeaker = false
            for (quote in speech) {
                val actor = quote.actor ?: continue
                onSpeaker = actor.pronoun != '我' && actor.pronoun != '你' &&
                    (name == null || actor.name != null ||
                        (onSpeaker && actor.pronoun != null && goesOn(quote.tag)))
                if (onSpeaker) same.add(quote)
            }
            var gender = TtsGender.UNKNOWN
            for (quote in same) {
                val own = quote.actor?.gender ?: continue
                if (own == TtsGender.UNKNOWN) continue
                if (gender != TtsGender.UNKNOWN && gender != own) return
                gender = own
            }
            if (name == null && gender == TtsGender.UNKNOWN) return

            // An untagged quote belongs to them unless someone else was tagged last.
            var theirs = true
            for ((index, quote) in speech.withIndex()) {
                val actor = quote.actor
                if (actor != null) {
                    theirs = quote in same
                    if (!theirs) continue
                    if (name != null && actor.pronoun != null && resumes(quote.tag)) {
                        noteTaggedGender(name, actor.gender)
                    }
                    val merged = if (actor.gender != TtsGender.UNKNOWN) actor.gender else gender
                    quote.actor = Actor(actor.name ?: name, merged)
                } else if (theirs && !quote.blocked) {
                    val next = if (index + 1 < speech.size) speech[index + 1].open else paragraph.end
                    if (name == null || !namesAnother(quote.end, next, name)) {
                        quote.actor = Actor(name, gender)
                    }
                }
            }
        }

        private fun noteTaggedGender(name: String, gender: TtsGender) {
            val before = tagged[name]
            tagged[name] = if (before == null || before == gender) gender else TtsGender.UNKNOWN
        }

        /** Whether the narration right after a quote is about somebody else by name. */
        private fun namesAnother(from: Int, to: Int, name: String): Boolean {
            val after = compact(from, minOf(to, from + CONTEXT_CHARS)).trimStart('，', ',')
            val cut = after.indexOfAny(CLAUSE_STOPS)
            val other = subjectOf(if (cut >= 0) after.substring(0, cut) else after).name
            return other != null && other != name
        }

        /** The clause's subject, [NO_SUBJECT] or [GENERIC]. Objects never count. */
        private fun subjectOf(clause: String): Actor {
            val c = stripFillers(clause)
            if (c.isEmpty()) return NO_SUBJECT
            if (GROUP.containsMatchIn(c) || PLURAL.containsMatchIn(c)) return GENERIC
            if (ACROSS.containsMatchIn(c)) return GENERIC
            for (name in known) {
                if (c.startsWith(name) && endsName(c, name.length)) {
                    // Being in the cast must not lose what "王姑娘" says by itself.
                    val title = TITLE_SUFFIXES.firstOrNull { name.length > it.length && name.endsWith(it) }
                    val actor = if (title != null) {
                        titledActor(name, genderOfTitle(title))
                    } else {
                        Actor(name, TtsGender.UNKNOWN)
                    }
                    return withOwner(actor, c, name.length)
                }
            }
            val noun = DESCRIPTOR.find(c)
            if (noun != null) {
                val gender = genderOfTitle(noun.groupValues[1])
                return withOwner(Actor(null, gender), c, noun.range.last + 1)
            }
            val pronoun: TtsGender? = when (c[0]) {
                '他' -> TtsGender.MALE
                '她', '妳' -> TtsGender.FEMALE
                '我', '你' -> TtsGender.UNKNOWN
                else -> null
            }
            if (pronoun != null) {
                if (pronoun != TtsGender.UNKNOWN) otherThanPronoun(c)?.let { return it }
                return withOwner(Actor(null, pronoun, c[0]), c, 1)
            }
            val named = namedActor(c)
            if (named != null) return withOwner(named, c, named.name?.length ?: 0)
            val place = PLACED.find(c)
            if (place != null) personIn(c.substring(place.range.last + 1))?.let { return it }
            return if (VERB_LEAD.containsMatchIn(c)) NO_SUBJECT else GENERIC
        }

        /**
         * "他妈妈", "他身旁的少女" and "他耳边响起一道女声" are not about 他. Returns who
         * they are about, or null when the clause is about 他 or 她 after all.
         */
        private fun otherThanPronoun(c: String): Actor? {
            val rest = c.substring(1)
            if (SAME_PERSON.containsMatchIn(rest)) return null
            val compound = MALE_COMPOUNDS.firstOrNull { rest.startsWith(it) }
            val companion = COMPANION.find(rest)?.value
            val female = FEMALE_KIN.find(rest)?.value
            val male = MALE_KIN.find(rest)?.value
            val kin = compound ?: companion ?: female ?: male
            val noun = DESCRIPTOR.find(rest)
            if (kin != null || noun != null) {
                val gender = when {
                    compound != null -> TtsGender.MALE
                    companion != null -> TtsGender.UNKNOWN
                    female != null -> TtsGender.FEMALE
                    male != null -> TtsGender.MALE
                    else -> genderOfTitle(noun?.groupValues?.get(1).orEmpty())
                }
                val length = maxOf(kin?.length ?: 0, noun?.value?.length ?: 0)
                val actor = if (gender == TtsGender.UNKNOWN) GENERIC else Actor(null, gender)
                return withOwner(actor, c, 1 + length)
            }
            val place = rest.removePrefix("的")
            if (!BESIDE.containsMatchIn(place)) return null
            val de = place.indexOf('的')
            if (de >= 0) personIn(place.substring(de + 1))?.let { return it }
            if (!SOUNDING.containsMatchIn(place) || !VOICE.containsMatchIn(place)) return null
            return when {
                FEMALE_VOICE.containsMatchIn(place) -> Actor(null, TtsGender.FEMALE)
                MALE_VOICE.containsMatchIn(place) -> Actor(null, TtsGender.MALE)
                else -> GENERIC
            }
        }

        /** The person [phrase] starts with: a name, a descriptor or a pronoun, else null. */
        private fun personIn(phrase: String): Actor? {
            val noun = DESCRIPTOR.find(phrase)
            // "母亲身旁" is still a place.
            if (noun != null && BESIDE.containsMatchIn(phrase.substring(noun.range.last + 1))) return null
            val actor = subjectOf(phrase)
            if (actor === NO_SUBJECT || actor === GENERIC) return null
            return if (PLACE_END.containsMatchIn(actor.name.orEmpty())) null else actor
        }

        /** "X的母亲" speaks as the mother; "X的声音" is still X. */
        private fun withOwner(owner: Actor, clause: String, length: Int): Actor {
            if (length >= clause.length || clause[length] != '的') return owner
            val rest = clause.substring(length + 1)
            if (OWN_PART.containsMatchIn(rest)) return owner
            val noun = DESCRIPTOR.find(rest) ?: return GENERIC
            return Actor(null, genderOfTitle(noun.groupValues[1]))
        }

        private fun endsName(clause: String, length: Int): Boolean =
            length >= clause.length || !isHan(clause[length]) ||
                NAME_BOUNDARY.containsMatchIn(clause.substring(length))

        private fun surnameLength(clause: String): Int = when {
            COMPOUND_SURNAMES.any { clause.startsWith(it) } -> 2
            clause[0] in SURNAMES -> 1
            else -> 0
        }

        private fun namedActor(c: String): Actor? {
            if (NOT_NAMES.containsMatchIn(c)) return null
            val surname = surnameLength(c)
            if (surname > 0) {
                for (title in TITLE_SUFFIXES) {
                    val end = surname + title.length
                    if (c.startsWith(title, surname) && endsName(c, end)) {
                        return titledActor(c.substring(0, end), genderOfTitle(title))
                    }
                }
            }
            if (c.length >= 2 && isHan(c[1])) {
                val head = c[0]
                val tail = c[1]
                val nickname = (head == '阿' && tail !in NOT_AFTER_A) ||
                    (head == '小' && tail !in NOT_AFTER_XIAO) ||
                    (head == '老' && tail in SURNAMES)
                if (nickname && endsName(c, 2)) return Actor(c.substring(0, 2), TtsGender.UNKNOWN)
                if ((tail == '哥' || tail == '姐') && isHan(head) && head !in NOT_BEFORE_GE && endsName(c, 2)) {
                    val gender = if (tail == '哥') TtsGender.MALE else TtsGender.FEMALE
                    return titledActor(c.substring(0, 2), gender)
                }
            }
            if (surname == 0) return null
            for (given in 1..2) {
                val end = surname + given
                if (end > c.length) break
                val ch = c[end - 1]
                if (!isHan(ch) || ch in BAD_GIVEN || (given == 2 && ch in BAD_SECOND_GIVEN)) break
                if (endsName(c, end)) return Actor(c.substring(0, end), TtsGender.UNKNOWN)
            }
            return null
        }

        private fun titledActor(name: String, gender: TtsGender): Actor {
            if (gender != TtsGender.UNKNOWN) titled[name] = gender
            return Actor(name, gender)
        }

        // Across paragraphs ----------------------------------------------------

        private fun linkContinuations() {
            val speech = quotes.filter { it.kind != TtsSpeechKind.NARRATION }
            for (i in 1 until speech.size) {
                val quote = speech[i]
                if (quote.continued && speech[i - 1].continuesNext && quote.actor == null) {
                    quote.actor = speech[i - 1].actor
                }
            }
            for (i in speech.size - 1 downTo 1) {
                val previous = speech[i - 1]
                if (speech[i].continued && previous.continuesNext && previous.actor == null) {
                    previous.actor = speech[i].actor
                }
            }
        }

        /** 他/她 opening a clause in a paragraph with a single named speaker. */
        private fun collectVotes() {
            for (paragraph in paragraphs) {
                val names = paragraph.speech.mapNotNull { it.actor?.name }.distinct()
                if (names.size != 1 || mentionsBoth(paragraph)) continue
                val name = names[0]
                var quoteIndex = 0
                var previous = '。'
                var i = paragraph.start
                while (i < paragraph.end) {
                    if (quoteIndex < paragraph.speech.size && i == paragraph.speech[quoteIndex].open) {
                        i = paragraph.speech[quoteIndex].end
                        previous = '”'
                        quoteIndex++
                        continue
                    }
                    val c = s[i]
                    val plural = i + 1 < paragraph.end && (s[i + 1] == '们' || s[i + 1] == '們')
                    if (!plural && previous in "。！？!?，,：:；;…”」』") {
                        if (c == '他') maleVotes[name] = (maleVotes[name] ?: 0) + 1
                        if (c == '她') femaleVotes[name] = (femaleVotes[name] ?: 0) + 1
                    }
                    if (!isBlankChar(c)) previous = c
                    i++
                }
            }
        }

        /** Whether the narration has both a 他 and a 她: then either may be the listener. */
        private fun mentionsBoth(paragraph: Paragraph): Boolean {
            val narration = StringBuilder()
            var cursor = paragraph.start
            for (quote in paragraph.speech) {
                narration.append(compact(cursor, quote.open)).append('。')
                cursor = quote.end
            }
            narration.append(compact(cursor, paragraph.end))
            return HE.containsMatchIn(narration) && SHE.containsMatchIn(narration)
        }

        private fun genderOfName(name: String): TtsGender {
            val title = titled[name]
            if (title != null) return title
            val male = maleVotes[name] ?: 0
            val female = femaleVotes[name] ?: 0
            if (tagged[name] == TtsGender.MALE && female == 0) return TtsGender.MALE
            if (tagged[name] == TtsGender.FEMALE && male == 0) return TtsGender.FEMALE
            val total = male + female
            if (total >= MIN_GENDER_VOTES) {
                return when {
                    male * 5 >= total * 4 -> TtsGender.MALE
                    female * 5 >= total * 4 -> TtsGender.FEMALE
                    else -> TtsGender.UNKNOWN
                }
            }
            val given = name.drop(1)
            val feminine = given.any { it in FEMALE_NAME_CHARS }
            val masculine = given.any { it in MALE_NAME_CHARS }
            return when {
                feminine && !masculine -> TtsGender.FEMALE
                masculine && !feminine -> TtsGender.MALE
                else -> TtsGender.UNKNOWN
            }
        }

        /** Untagged quote-only paragraphs after two named speakers take turns. */
        private fun alternate() {
            var beforePrevious: String? = null
            var previous: String? = null
            var inferred = 0
            for (paragraph in paragraphs) {
                val dialogue = paragraph.speech.filter { it.kind == TtsSpeechKind.DIALOGUE }
                if (dialogue.isNotEmpty() && dialogue[0].continued) continue
                val names = dialogue.mapNotNull { it.actor?.name }.distinct()
                if (names.size == 1) {
                    beforePrevious = previous
                    previous = names[0]
                    inferred = 0
                    continue
                }
                val turn = beforePrevious
                if (turn != null && previous != null && turn != previous &&
                    inferred < MAX_INFERRED_TURNS && dialogue.isNotEmpty() && isBare(paragraph) &&
                    dialogue.all { it.actor == null && !it.blocked } &&
                    dialogue.none { s.substring(it.open, it.end).contains(turn) }
                ) {
                    for (quote in dialogue) quote.inferredName = turn
                    beforePrevious = previous
                    previous = turn
                    inferred++
                    continue
                }
                beforePrevious = null
                previous = null
                inferred = 0
            }
        }

        private fun isBare(paragraph: Paragraph): Boolean {
            var cursor = paragraph.start
            for (quote in paragraph.speech) {
                for (i in cursor until quote.open) {
                    if (s[i].isLetterOrDigit()) return false
                }
                cursor = quote.end
            }
            for (i in cursor until paragraph.end) {
                if (s[i].isLetterOrDigit()) return false
            }
            return true
        }
    }
}
