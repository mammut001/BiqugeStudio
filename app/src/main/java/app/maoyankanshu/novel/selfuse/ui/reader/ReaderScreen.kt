package app.maoyankanshu.novel.selfuse.ui.reader

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.SuggestionChip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.ParagraphStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextIndent
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.math.roundToInt
import app.maoyankanshu.novel.selfuse.Book
import app.maoyankanshu.novel.selfuse.BookCastStore
import app.maoyankanshu.novel.selfuse.BookmarkStore
import app.maoyankanshu.novel.selfuse.LibraryStore
import app.maoyankanshu.novel.selfuse.R
import app.maoyankanshu.novel.selfuse.ReaderActivity
import app.maoyankanshu.novel.selfuse.ReaderPreferences
import app.maoyankanshu.novel.selfuse.ReadingHistory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import androidx.compose.foundation.shape.CircleShape
import app.maoyankanshu.novel.selfuse.ui.theme.appFilterChipColors

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class, FlowPreview::class)
@Composable
fun ReaderScreen(
    book: Book,
    activity: ComponentActivity,
    onClose: () -> Unit,
    /**
     * False while [book.text] is only a progressive first-window around saved progress.
     * Footer keeps the restored progress; full virtual pagination activates when true.
     */
    textFullyLoaded: Boolean = true,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val preferences = remember { ReaderPreferences.get(context) }
    val scope = rememberCoroutineScope()
    val textMeasurer = rememberTextMeasurer()
    val tapHint = stringResource(R.string.reader_tap_hint)
    val backCd = stringResource(R.string.reader_back_cd)
    val appearanceCd = stringResource(R.string.reader_appearance_cd)
    val findCd = stringResource(R.string.reader_find_cd)
    val bookmarksCd = stringResource(R.string.reader_bookmarks_cd)
    val tocCd = stringResource(R.string.reader_toc_cd)
    val ttsCd = stringResource(R.string.reader_tts_cd)
    val ttsStopCd = stringResource(R.string.reader_tts_stop_cd)
    val voiceManagerCd = stringResource(R.string.reader_voice_manager_cd)
    val fontSmallerCd = stringResource(R.string.reader_font_smaller_cd)
    val fontLargerCd = stringResource(R.string.reader_font_larger_cd)
    val lineHeightSmallerCd = stringResource(R.string.reader_line_height_smaller_cd)
    val lineHeightLargerCd = stringResource(R.string.reader_line_height_larger_cd)

    var theme by remember { mutableIntStateOf(preferences.theme()) }
    var fontSizeSp by remember { mutableIntStateOf(preferences.fontSize()) }
    var lineHeightMultiplier by remember { mutableFloatStateOf(preferences.lineHeightMultiplier()) }
    var marginStep by remember { mutableIntStateOf(preferences.margin()) }
    var fontFamilyId by remember { mutableIntStateOf(preferences.fontFamily()) }
    var brightness by remember { mutableFloatStateOf(preferences.brightness()) }
    var keepScreenOn by remember { mutableStateOf(preferences.keepScreenOn()) }
    var volumePageTurn by remember { mutableStateOf(preferences.volumePageTurn()) }
    var pageTurnStyle by remember { mutableIntStateOf(preferences.pageTurnStyle()) }
    var pageTurnAnimation by remember { mutableStateOf(preferences.pageTurnAnimation()) }
    var paragraphIndent by remember { mutableStateOf(preferences.paragraphIndent()) }
    var autoNight by remember { mutableStateOf(preferences.autoNight()) }
    var customFontName by remember { mutableStateOf(preferences.customFontName()) }
    // In-page system TTS (no jump to legacy UI). Same engine family as Accessibility.
    var ttsState by remember { mutableStateOf(ReaderTtsState.Preparing) }
    var ttsRate by remember { mutableFloatStateOf(TtsRate.clamp(preferences.ttsRate())) }
    var ttsVoiceName by remember { mutableStateOf(preferences.ttsVoiceName()) }
    var ttsEnginePackage by remember {
        // Drop invalid pins (e.g. 小布 com.heytap.speechassist) so TTS can init.
        val raw = TtsEngineCatalog.normalizePackage(preferences.ttsEnginePackage())
        val safe = if (TtsEngineCatalog.isNotATtsEngine(raw)) {
            preferences.setTtsEnginePackage("")
            ""
        } else {
            raw
        }
        mutableStateOf(safe)
    }
    var ttsEngines by remember { mutableStateOf<List<TtsEngineOption>>(emptyList()) }
    var ttsVoices by remember { mutableStateOf<List<TtsVoiceOption>>(emptyList()) }
    var showVoiceManagerSheet by remember { mutableStateOf(false) }
    var ttsSleepMin by remember { mutableIntStateOf(preferences.ttsSleepMin()) }
    // Multi-voice: role voices are global, the cast is per book.
    val castStore = remember { BookCastStore.get(context) }
    var ttsCast by remember(book.id) { mutableStateOf(castStore.load(book.id)) }
    var ttsVoicePlan by remember(book.id) {
        mutableStateOf(TtsVoicePlanStore.load(preferences, ttsCast))
    }
    var ttsDetectedCast by remember(book.id) { mutableStateOf<List<TtsCharacter>>(emptyList()) }
    var ttsCastScanning by remember(book.id) { mutableStateOf(false) }
    var autoPageTurnSec by remember { mutableIntStateOf(preferences.autoPageTurnSec()) }
    var batteryPercent by remember { mutableIntStateOf(-1) }
    var batteryCharging by remember { mutableStateOf(false) }
    var menuVisible by remember { mutableStateOf(false) }
    var showToc by remember { mutableStateOf(false) }
    var showBookmarks by remember { mutableStateOf(false) }
    var showFind by remember { mutableStateOf(false) }
    var showAppearance by remember { mutableStateOf(false) }
    var bookmarkVersion by remember { mutableIntStateOf(0) }

    val palette = remember(theme) { readerPalette(theme) }
    val fullTextChapterLabel = stringResource(R.string.reader_chapter_full)
    var chapters by remember(book.id) {
        mutableStateOf(listOf(Chapter(fullTextChapterLabel, 0)))
    }
    var chaptersLoaded by remember(book.id) { mutableStateOf(false) }

    // Chapter regex scanning is linear over the entire book. For a large import, defer it until
    // the TOC is requested so the first page is not competing with a multi-megabyte scan.
    // Also skip while only a progressive window is loaded (incomplete body).
    LaunchedEffect(book.id, book.text.length, showToc, textFullyLoaded) {
        if (!textFullyLoaded) return@LaunchedEffect
        if (chaptersLoaded) return@LaunchedEffect
        // Large books: wait one frame-budget so first paint/TTS win, then scan anyway
        // so 上一章 / footer titles work without opening TOC first.
        if (!showToc && book.text.length > PageIndex.MAX_EXACT_MEASURE_CHARS) {
            delay(400)
        }
        val text = book.text
        val label = fullTextChapterLabel
        chapters = withContext(Dispatchers.Default) {
            ChapterIndex.findChapters(text, label)
        }
        chaptersLoaded = true
    }

    val controlsScrollState = rememberScrollState()
    // Survives progressive→full swap (keyed only on book.id) so saved progress is not reset.
    var progress by remember(book.id) {
        mutableIntStateOf(ProgressMath.clampProgress(book.position))
    }
    var currentChapter by remember { mutableIntStateOf(0) }
    // Chapter step pressed while the large-book scan is still deferred: remember the
    // direction and apply it once chapters land, so 上一章/下一章 never feel dead.
    var pendingChapterStep by remember(book.id) { mutableIntStateOf(0) }
    var clock by remember { mutableStateOf(formatTime()) }
    // False until full-book pager sits on pageForProgress(saved). Blocks leave-save clobber.
    var restoreApplied by remember(book.id, textFullyLoaded) { mutableStateOf(false) }
    // Local layout ready (window or full); distinct from restoreApplied so window page-turns
    // are not reset to 0 on every reflow while progress commits stay gated.
    var layoutReady by remember(book.id, textFullyLoaded) { mutableStateOf(false) }

    // Large full-body books use virtual approximate pages (O(1) first body — no full index list).
    val useApproxPaging = textFullyLoaded && book.text.length > PageIndex.MAX_EXACT_MEASURE_CHARS
    var approxCharsPerPage by remember(book.id) {
        mutableIntStateOf(PageIndex.DEFAULT_APPROX_CHARS_PER_PAGE)
    }
    // Tighten / expand large-book capacity from the current real layout. Keep a
    // fit/overflow bracket so feedback converges instead of oscillating forever.
    var pendingApproxCalibrationOffset by remember(book.id) { mutableStateOf<Int?>(null) }
    var largestFittingCalibrationCapacity by remember(book.id) { mutableIntStateOf(-1) }
    var smallestOverflowingCalibrationCapacity by remember(book.id) {
        mutableIntStateOf(Int.MAX_VALUE)
    }
    var approxCalibrationSettled by remember(book.id) { mutableStateOf(false) }
    // Forces one fresh Text layout after an anchor-preserving capacity remap. Without this,
    // calibration could pause until the next user page turn and make page totals jump then.
    var approxCalibrationEpoch by remember(book.id) { mutableIntStateOf(0) }
    // Locally measured raw page starts around the current large-book page.
    // Sequential turns chain these so density changes fill the viewport without
    // remeshing the entire 5M-char book to a single chars-per-page.
    var approxLocalStarts by remember(book.id) { mutableStateOf<Map<Int, Int>>(emptyMap()) }
    var approxJumpNonce by remember(book.id) { mutableIntStateOf(0) }

    // Character anchor for reflow: keep nearest page after font/line/theme change.
    var anchorOffset by remember(book.id, book.text.length, textFullyLoaded) {
        mutableIntStateOf(
            if (!textFullyLoaded) {
                0
            } else {
                ((ProgressMath.clampProgress(book.position) / 1000f) * book.text.length)
                    .roundToInt()
                    .coerceIn(0, book.text.length.coerceAtLeast(0))
            },
        )
    }
    // Exact-measure books only. Empty until measured — [safePageText] returns "" so Compose
    // never lays out the whole multi‑MB string as one page (ANR regression guard).
    var pageStarts by remember(book.id, textFullyLoaded) { mutableStateOf(emptyList<Int>()) }
    var contentWidthPx by remember { mutableIntStateOf(0) }
    var contentHeightPx by remember { mutableIntStateOf(0) }
    // Keep slider drag preview separate from committed reading progress. The body/pager must stay
    // completely still while the thumb is down; otherwise every pointer tick remounts another page
    // and can also persist an intermediate seek through the debounced progress writer.
    var sliderScrubbing by remember(book.id) { mutableStateOf(false) }
    var sliderPreviewProgress by remember(book.id) { mutableStateOf<Int?>(null) }

    val approxPageCount = if (useApproxPaging) {
        PageIndex.approximatePageCount(book.text.length, approxCharsPerPage)
    } else {
        1
    }
    val pageCount = when {
        useApproxPaging -> approxPageCount
        // Progressive window: paginate the window itself (small); body is visible immediately.
        !textFullyLoaded -> pageStarts.size.coerceAtLeast(1)
        else -> pageStarts.size.coerceAtLeast(1)
    }
    // Keep the same pager across progressive→full. Remounting reset the user to a
    // new initialPage and looked like a jump-back after the first second.
    val pagerState = key(book.id) {
        val initialPagerPage = if (useApproxPaging) {
            OpenProgressGate.restoreTargetPage(
                ProgressMath.clampProgress(book.position),
                PageIndex.approximatePageCount(book.text.length, approxCharsPerPage),
            )
        } else {
            0
        }
        rememberPagerState(
            initialPage = initialPagerPage,
            pageCount = {
                when {
                    useApproxPaging -> {
                        PageIndex.approximatePageCount(book.text.length, approxCharsPerPage)
                    }
                    else -> pageStarts.size.coerceAtLeast(1)
                }
            },
        )
    }

    // Latest progress for leave-save: DisposableEffect keys only on book.id.
    val latestProgress by rememberUpdatedState(progress)
    val latestTextFullyLoaded by rememberUpdatedState(textFullyLoaded)
    val latestRestoreApplied by rememberUpdatedState(restoreApplied)
    val latestPagerPage by rememberUpdatedState(pagerState.currentPage)
    val latestPageCount by rememberUpdatedState(pageCount)

    // The first body can be laid out while restore is still gated, so its onTextLayout callback
    // intentionally skips calibration. Trigger one fresh layout as soon as restore completes;
    // otherwise the first user page turn becomes the accidental calibration trigger.
    LaunchedEffect(useApproxPaging, restoreApplied) {
        if (useApproxPaging && restoreApplied) {
            delay(16L)
            approxCalibrationEpoch += 1
        }
    }

    val bodyFontFamily = remember(fontFamilyId, customFontName, context) {
        if (fontFamilyId == ReaderPreferences.FONT_CUSTOM && customFontName.isNotEmpty()) {
            ReaderCustomFont.loadFontFamily(context, customFontName) ?: readerFontFamily(ReaderPreferences.FONT_SERIF)
        } else {
            readerFontFamily(fontFamilyId)
        }
    }
    val bodyTextStyle = remember(
        fontSizeSp,
        lineHeightMultiplier,
        palette.onBackground,
        bodyFontFamily,
    ) {
        TextStyle(
            color = palette.onBackground,
            fontSize = fontSizeSp.sp,
            lineHeight = (fontSizeSp * lineHeightMultiplier).sp,
            fontFamily = bodyFontFamily,
            letterSpacing = 0.2.sp,
        )
    }

    DisposableEffect(brightness) {
        applyBrightness(activity, brightness)
        onDispose { applyBrightness(activity, -1f) }
    }

    DisposableEffect(keepScreenOn) {
        val window = activity.window
        if (keepScreenOn) {
            window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    // Auto-night: re-resolve paper by local hour while the reader is open.
    LaunchedEffect(autoNight, preferences) {
        if (!autoNight) return@LaunchedEffect
        while (true) {
            val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            val resolved = ReaderReadingPolish.resolveEffectiveTheme(
                autoNightEnabled = true,
                hourOfDay = hour,
                manualTheme = theme,
                dayTheme = preferences.dayTheme(),
                nightTheme = preferences.nightThemeVariant(),
                startHour = preferences.autoNightStartHour(),
                endHour = preferences.autoNightEndHour(),
            )
            if (resolved != theme) {
                theme = resolved
                preferences.setTheme(resolved)
            }
            delay(60_000)
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, book.id) {
        val appContext = context.applicationContext
        val bookId = book.id
        ReadingHistory.get(appContext).record(bookId)
        val started = android.os.SystemClock.elapsedRealtime()
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                ReaderLeaveSave.persistAsync(
                    appContext,
                    bookId,
                    ReaderLeaveSave.progressToFlushOnPause(
                        committedProgress = latestProgress,
                        textFullyLoaded = latestTextFullyLoaded,
                        restoreApplied = latestRestoreApplied,
                        pagerPage = latestPagerPage,
                        pageCount = latestPageCount,
                    ),
                    0L,
                )
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            // Do not use rememberCoroutineScope here — composition is leaving.
            val ended = android.os.SystemClock.elapsedRealtime()
            val duration = ReaderLeaveSave.elapsedReadingMs(started, ended)
            val finalProgress = ReaderLeaveSave.progressToFlushOnPause(
                committedProgress = latestProgress,
                textFullyLoaded = latestTextFullyLoaded,
                restoreApplied = latestRestoreApplied,
                pagerPage = latestPagerPage,
                pageCount = latestPageCount,
            )
            ReaderLeaveSave.persistAsync(appContext, bookId, finalProgress, duration)
            // Bump recent-reading order: opening records entry, leaving refreshes it
            // so “最近阅读” sorts by when reading ended, not when it started.
            // Cheap prefs write on the main thread — same cost as the open record.
            ReadingHistory.get(appContext).record(bookId)
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            clock = formatTime()
            delay(30_000)
        }
    }

    // Viewport page breaking / approx chars-per-page: first body for large books is O(1)
    // via virtual pages (no full index list). Exact measure stays for smaller bodies.
    LaunchedEffect(
        book.text,
        textFullyLoaded,
        fontSizeSp,
        lineHeightMultiplier,
        theme,
        marginStep,
        fontFamilyId,
        paragraphIndent,
        contentWidthPx,
        contentHeightPx,
    ) {
        if (contentWidthPx <= 0 || contentHeightPx <= 0) return@LaunchedEffect
        val style = bodyTextStyle
        val width = contentWidthPx
        val height = contentHeightPx
        val text = book.text

        if (useApproxPaging) {
            val fontPx = with(density) { fontSizeSp.sp.toPx() }
            val gridSeed = PageIndex.approximateCharsPerPage(
                widthPx = width,
                heightPx = height,
                fontSizePx = fontPx,
                lineHeightMultiplier = lineHeightMultiplier,
            )
            val sampleStart = PageIndex.approximateMeasureSampleStart(
                textLength = text.length,
                anchorOffset = anchorOffset,
            )
            val sampleEnd = (sampleStart + PageIndex.APPROX_MEASURE_SAMPLE_CHARS)
                .coerceAtMost(text.length)
            val sampleLength = sampleEnd - sampleStart
            val measured = if (sampleLength <= 0) {
                gridSeed
            } else {
                withContext(Dispatchers.Default) {
                    // Calibrate where the user is actually reading. Front matter and chapter
                    // indexes often have very different paragraph density from the current body.
                    val rawSample = text.substring(sampleStart, sampleEnd)
                    val displaySample = PageIndex.unwrapHardLineBreaks(rawSample)
                    val layout = textMeasurer.measure(
                        text = displaySample,
                        style = style,
                        constraints = Constraints(maxWidth = width),
                    )
                    val lineCount = layout.lineCount
                    if (lineCount <= 0) {
                        gridSeed
                    } else {
                        val tops = FloatArray(lineCount)
                        val bottoms = FloatArray(lineCount)
                        val chars = IntArray(lineCount)
                        for (i in 0 until lineCount) {
                            tops[i] = layout.getLineTop(i)
                            bottoms[i] = layout.getLineBottom(i)
                            chars[i] = layout.getLineStart(i)
                        }
                        val unwrappedFit = PageIndex.charsPerPageFromMeasuredLines(
                            tops,
                            bottoms,
                            chars,
                            displaySample.length,
                            height.toFloat(),
                        )
                        PageIndex.rawCharsSpanningUnwrapped(rawSample, unwrappedFit)
                    }
                }
            }
            // Prefer the real layout; never seed below the grid estimate when the
            // sample was shorter than one page (would lock in a half-empty screen).
            val charsPerPage = if (measured >= sampleLength && sampleLength < text.length) {
                maxOf(measured, gridSeed)
            } else {
                measured
            }
            approxCharsPerPage = charsPerPage
            approxLocalStarts = emptyMap()
            pendingApproxCalibrationOffset = null
            largestFittingCalibrationCapacity = -1
            smallestOverflowingCalibrationCapacity = Int.MAX_VALUE
            approxCalibrationSettled = false
            val count = PageIndex.approximatePageCount(text.length, charsPerPage)
            val saved = ProgressMath.clampProgress(book.position)
            // Seed held progress from library only before first layout; reflow must not
            // overwrite commits already allowed after restore.
            if (!layoutReady && !restoreApplied) {
                progress = OpenProgressGate.afterRestoreApplied(saved)
            }
            val targetPage = if (!layoutReady) {
                // Full-book open / progressive→full swap: always from saved progress.
                OpenProgressGate.restoreTargetPage(saved, count)
            } else {
                // Preserve reading position across reflow (font / margin / theme).
                (anchorOffset / charsPerPage.coerceAtLeast(PageIndex.MIN_APPROX_CHARS_PER_PAGE))
                    .coerceIn(0, (count - 1).coerceAtLeast(0))
            }
            val clamped = PageIndex.clampPageIndex(targetPage, count)
            if (pagerState.currentPage != clamped) {
                pagerState.scrollToPage(clamped)
            }
            // Open gate only once the pager sits on the restore target (not before measure).
            if (textFullyLoaded && !restoreApplied && pagerState.currentPage == clamped) {
                progress = OpenProgressGate.afterRestoreApplied(saved)
                restoreApplied = true
            }
            layoutReady = true
            anchorOffset = PageIndex.approximateOffsetForPage(clamped, charsPerPage, text.length)
            currentChapter = ChapterIndex.chapterAtOffset(chapters, anchorOffset)
            return@LaunchedEffect
        }

        // Progressive window or small book: exact TextMeasurer path (body is bounded).
        // Measure off the main thread — up to MAX_EXACT_MEASURE_CHARS can ANR if done on UI.
        val starts = if (text.isEmpty()) {
            listOf(0)
        } else {
            withContext(Dispatchers.Default) {
                // Measure exactly what the page paints. Measuring raw hard wraps and then
                // unwrapping only at render time produced half-empty pages with the next
                // paragraph clipped behind the footer.
                val display = PageIndex.unwrapHardLineBreaksWithRawOffsets(text)
                val measuredText = annotateParagraphIndents(
                    source = AnnotatedString(display.text),
                    displayedPlain = display.text,
                    enabled = paragraphIndent,
                    indentFirstParagraph = true,
                    fontSizeSp = fontSizeSp,
                )
                val layout = textMeasurer.measure(
                    text = measuredText,
                    style = style,
                    constraints = Constraints(maxWidth = width),
                )
                val lineCount = layout.lineCount
                if (lineCount <= 0) {
                    listOf(0)
                } else {
                    val tops = FloatArray(lineCount)
                    val bottoms = FloatArray(lineCount)
                    val chars = IntArray(lineCount)
                    for (i in 0 until lineCount) {
                        tops[i] = layout.getLineTop(i)
                        bottoms[i] = layout.getLineBottom(i)
                        chars[i] = layout.getLineStart(i)
                    }
                    PageIndex.pageStartOffsets(tops, bottoms, chars, height.toFloat())
                        .map(display::rawOffset)
                        .distinct()
                }
            }
        }
        pageStarts = starts
        val saved = ProgressMath.clampProgress(book.position)
        if (!layoutReady && !OpenProgressGate.mayCommitProgressFromPageTurn(textFullyLoaded, restoreApplied)) {
            progress = OpenProgressGate.afterRestoreApplied(saved)
        }
        val targetPage = if (!layoutReady) {
            // Window preview: start of window (content already around progress).
            // Full small book: restore via progress.
            if (!textFullyLoaded) {
                0
            } else {
                OpenProgressGate.restoreTargetPage(saved, starts.size)
            }
        } else {
            PageIndex.pageForOffset(starts, anchorOffset)
        }
        val clamped = PageIndex.clampPageIndex(targetPage, starts.size)
        if (pagerState.currentPage != clamped) {
            pagerState.scrollToPage(clamped)
        }
        // Open the commit gate only once the full body is loaded and pager is restored.
        if (textFullyLoaded && !restoreApplied && pagerState.currentPage == clamped) {
            progress = OpenProgressGate.afterRestoreApplied(saved)
            restoreApplied = true
        }
        layoutReady = true
        anchorOffset = PageIndex.offsetForPage(starts, clamped)
        currentChapter = ChapterIndex.chapterAtOffset(chapters, anchorOffset)
    }

    // Preserve the underlying character anchor when overflow feedback changes chars/page.
    LaunchedEffect(
        approxCharsPerPage,
        pendingApproxCalibrationOffset,
        useApproxPaging,
        book.text.length,
        menuVisible,
        sliderScrubbing,
    ) {
        if (!useApproxPaging || menuVisible || sliderScrubbing) return@LaunchedEffect
        val offset = pendingApproxCalibrationOffset ?: return@LaunchedEffect
        val cpp = approxCharsPerPage.coerceAtLeast(PageIndex.MIN_APPROX_CHARS_PER_PAGE)
        val count = PageIndex.approximatePageCount(book.text.length, cpp)
        val target = PageIndex.clampPageIndex(offset / cpp, count)
        anchorOffset = offset.coerceIn(0, book.text.length)
        if (pagerState.currentPage != target) pagerState.scrollToPage(target)
        pendingApproxCalibrationOffset = null
        approxCalibrationEpoch += 1
    }

    // Large-book current page: measure a bounded sample from this page's start
    // instead of painting a fixed character slice. Neighbors are chained so a
    // short chapter title cannot leave 1–3 empty lines above the footer.
    val latestApproxLocalStarts by rememberUpdatedState(approxLocalStarts)
    val latestApproxJumpNonce by rememberUpdatedState(approxJumpNonce)
    LaunchedEffect(
        useApproxPaging,
        restoreApplied,
        book.text,
        approxCharsPerPage,
        contentWidthPx,
        contentHeightPx,
        bodyTextStyle,
        paragraphIndent,
        fontSizeSp,
    ) {
        if (!useApproxPaging || !restoreApplied) return@LaunchedEffect
        if (contentWidthPx <= 0 || contentHeightPx <= 0) return@LaunchedEffect
        approxLocalStarts = emptyMap()
        val text = book.text
        val style = bodyTextStyle
        val width = contentWidthPx
        val height = contentHeightPx
        val cpp = approxCharsPerPage
        val indent = paragraphIndent
        val sizeSp = fontSizeSp
        var existing = emptyMap<Int, Int>()
        snapshotFlow { pagerState.currentPage to latestApproxJumpNonce }
            .distinctUntilChanged()
            .collect { (rawPage, _) ->
                val count = PageIndex.approximatePageCount(text.length, cpp)
                val page = PageIndex.clampPageIndex(rawPage, count)
                val jumped = latestApproxLocalStarts[page]
                val seed = when {
                    jumped != null && existing[page] != jumped -> mapOf(page to jumped)
                    page in existing -> existing
                    else -> latestApproxLocalStarts
                }
                val window = withContext(Dispatchers.Default) {
                    val currentStart = PageIndex.approximatePageStartWithOverrides(
                        page,
                        cpp,
                        text.length,
                        seed,
                    )
                    val fittedEnd = measureFittedRawEnd(
                        text = text,
                        rawStart = currentStart,
                        textMeasurer = textMeasurer,
                        style = style,
                        widthPx = width,
                        heightPx = height,
                        paragraphIndent = indent,
                        fontSizeSp = sizeSp,
                        charsPerPage = cpp,
                    )
                    val previousStart = if (page > 0 && page - 1 !in seed) {
                        measurePreviousRawStart(
                            text = text,
                            currentStart = currentStart,
                            textMeasurer = textMeasurer,
                            style = style,
                            widthPx = width,
                            heightPx = height,
                            paragraphIndent = indent,
                            fontSizeSp = sizeSp,
                        )
                    } else {
                        seed[page - 1]
                    }
                    val nextStart = seed[page + 1] ?: fittedEnd
                    val followingStart = if (page + 2 !in seed && nextStart < text.length) {
                        measureFittedRawEnd(
                            text = text,
                            rawStart = nextStart,
                            textMeasurer = textMeasurer,
                            style = style,
                            widthPx = width,
                            heightPx = height,
                            paragraphIndent = indent,
                            fontSizeSp = sizeSp,
                            charsPerPage = cpp,
                        )
                    } else {
                        seed[page + 2]
                    }
                    PageIndex.nextApproxLocalStarts(
                        pageIndex = page,
                        textLength = text.length,
                        existing = seed,
                        currentStart = currentStart,
                        fittedEndExclusive = fittedEnd,
                        previousStart = previousStart,
                        followingStart = followingStart,
                    )
                }
                existing = window
                if (window != approxLocalStarts) {
                    approxLocalStarts = window
                }
            }
    }

    // Page turns → progress (0…1000) + chapter + anchor.
    // Must not commit progress until OpenProgressGate allows (avoids clobber on swap).
    val sliderScrubbingNow by rememberUpdatedState(sliderScrubbing)
    LaunchedEffect(pagerState, pageStarts, chapters, useApproxPaging, approxCharsPerPage, approxLocalStarts, textFullyLoaded, restoreApplied) {
        snapshotFlow {
            Triple(pagerState.currentPage, pageStarts, approxCharsPerPage)
        }
            .distinctUntilChanged()
            .collect { (page, starts, cpp) ->
                if (pendingApproxCalibrationOffset != null) return@collect
                if (sliderScrubbingNow) return@collect
                if (useApproxPaging) {
                    val count = PageIndex.approximatePageCount(book.text.length, cpp)
                    val p = PageIndex.clampPageIndex(page, count)
                    progress = OpenProgressGate.progressAfterPageTurn(
                        textFullyLoaded = textFullyLoaded,
                        restoreApplied = restoreApplied,
                        heldProgress = progress,
                        page = p,
                        pageCount = count,
                    )
                    val offset = PageIndex.approximatePageStartWithOverrides(
                        p,
                        cpp,
                        book.text.length,
                        approxLocalStarts,
                    )
                    anchorOffset = offset
                    currentChapter = ChapterIndex.chapterAtOffset(chapters, offset)
                } else {
                    val count = starts.size.coerceAtLeast(1)
                    val p = PageIndex.clampPageIndex(page, count)
                    progress = OpenProgressGate.progressAfterPageTurn(
                        textFullyLoaded = textFullyLoaded,
                        restoreApplied = restoreApplied,
                        heldProgress = progress,
                        page = p,
                        pageCount = count,
                    )
                    val offset = PageIndex.offsetForPage(starts, p)
                    anchorOffset = offset
                    currentChapter = ChapterIndex.chapterAtOffset(chapters, offset)
                }
            }
    }

    LaunchedEffect(book.id) {
        snapshotFlow { progress }
            .distinctUntilChanged()
            .debounce(500L)
            .collect { p ->
                val clamped = ProgressMath.clampProgress(p)
                withContext(Dispatchers.IO) {
                    LibraryStore.getForReading(context).savePosition(book.id, clamped)
                }
            }
    }

    fun animateToPage(target: Int) {
        val count = if (useApproxPaging) {
            PageIndex.approximatePageCount(book.text.length, approxCharsPerPage)
        } else {
            pageStarts.size
        }
        val page = PageIndex.clampPageIndex(target, count)
        if (page == pagerState.currentPage) return
        scope.launch {
            val animate = PageIndex.shouldAnimatePageTurn(pagerState.currentPage, page)
            val ms = if (animate) {
                ReaderReadingPolish.pageTurnDurationMs(pageTurnStyle)
            } else {
                0
            }
            if (ms <= 0) {
                pagerState.scrollToPage(page)
            } else {
                pagerState.animateScrollToPage(
                    page = page,
                    animationSpec = tween(durationMillis = ms),
                )
            }
        }
    }

    fun jumpToOffset(offset: Int) {
        val clampedOffset = offset.coerceIn(0, book.text.length)
        anchorOffset = clampedOffset
        val page = if (useApproxPaging) {
            val cpp = approxCharsPerPage.coerceAtLeast(PageIndex.MIN_APPROX_CHARS_PER_PAGE)
            val target = PageIndex.clampPageIndex(
                clampedOffset / cpp,
                PageIndex.approximatePageCount(book.text.length, cpp),
            )
            // Seed the local window so the landed page starts at the chapter/search
            // hit, then local measure fills from there instead of page * cpp.
            approxLocalStarts = mapOf(target to clampedOffset)
            approxJumpNonce++
            target
        } else {
            PageIndex.pageForOffset(pageStarts, clampedOffset)
        }
        animateToPage(page)
        currentChapter = ChapterIndex.chapterAtOffset(chapters, clampedOffset)
    }

    fun jumpToProgress(p: Int) {
        val count = if (useApproxPaging) {
            PageIndex.approximatePageCount(book.text.length, approxCharsPerPage)
        } else {
            pageStarts.size
        }
        animateToPage(PageIndex.pageForProgress(p, count))
    }

    fun onReadingSurfaceTap(xFraction: Float) {
        when (PageIndex.tapZoneAction(xFraction)) {
            TapZoneAction.PREV_PAGE -> {
                animateToPage(PageIndex.stepPage(pagerState.currentPage, pageCount, -1))
            }
            TapZoneAction.NEXT_PAGE -> {
                animateToPage(PageIndex.stepPage(pagerState.currentPage, pageCount, 1))
            }
            TapZoneAction.TOGGLE_CHROME -> {
                menuVisible = !menuVisible
            }
        }
    }

    fun currentReadingOffset(): Int {
        return if (useApproxPaging) {
            PageIndex.approximatePageStartWithOverrides(
                pagerState.currentPage,
                approxCharsPerPage,
                book.text.length,
                approxLocalStarts,
            )
        } else {
            PageIndex.offsetForPage(pageStarts, pagerState.currentPage)
        }
    }

    // Queued 上一章/下一章 pressed while the chapter scan was still running:
    // applied once chapters land, then cleared so later scans never replay it.
    // Placed after jumpToOffset (Kotlin local funs must be declared before use).
    LaunchedEffect(chaptersLoaded, chapters) {
        if (!chaptersLoaded) return@LaunchedEffect
        val from = currentReadingOffset()
        currentChapter = ChapterIndex.chapterAtOffset(chapters, from)
        val step = pendingChapterStep
        if (step == 0) return@LaunchedEffect
        pendingChapterStep = 0
        val target = ChapterIndex.chapterStartForStep(chapters, from, step)
        if (target != from) {
            jumpToOffset(target)
        }
    }

    // In-page system TTS — stays on Compose reader (no jump to legacy chrome).
    // Large TXT opens in two passes (window → full body). Do not bind TTS during the
    // window pass: replacing the reader body can otherwise create two TextToSpeech
    // clients that race while binding the same OEM engine and leave the UI Preparing.
    val ttsChunkJump = remember { mutableStateOf<(Int) -> Unit>({}) }
    ttsChunkJump.value = { jumpToOffset(it) }
    var ttsHighlightRange by remember { mutableStateOf<IntRange?>(null) }
    var ttsChunkPlayback by remember(book.id) { mutableStateOf<TtsChunkPlayback?>(null) }
    /** Body snapshot used by the active TTS session (offsets from controller.start). */
    val ttsSpeakBodyRef = remember { mutableStateOf("") }
    /** Natural chunk the page last followed; the voices inside one chunk must not re-jump. */
    val ttsFollowedChunk = remember { intArrayOf(-1) }
    var ttsController by remember { mutableStateOf<ReaderTtsController?>(null) }
    if (textFullyLoaded) {
        DisposableEffect(book.id) {
            val ctrl = ReaderTtsController(
                context = context,
                onState = { ttsState = it },
                onChunkRange = { start, _, chunkStart ->
                    // Cancel any delayed turns from the previous audio chunk immediately.
                    ttsChunkPlayback = null
                    if (chunkStart != ttsFollowedChunk[0]) {
                        ttsFollowedChunk[0] = chunkStart
                        ttsChunkJump.value(start)
                    }
                    val body = ttsSpeakBodyRef.value
                    ttsHighlightRange = if (body.isEmpty()) {
                        null
                    } else {
                        TtsSpeechChunks.paragraphRangeContaining(body, start)
                    }
                },
                onChunkPlayback = { start, endExclusive, durationMs ->
                    ttsChunkPlayback = TtsChunkPlayback(
                        start = start,
                        endExclusive = endExclusive,
                        durationMs = durationMs,
                        startedElapsedRealtimeMs = android.os.SystemClock.elapsedRealtime(),
                    )
                },
                onEnginesDiscovered = { list ->
                    if (list.isNotEmpty()) ttsEngines = list
                },
                // The saved voice is never cleared here: this also fires with another
                // engine's voices, or none, after a temporary engine failure. The
                // controller falls back to the engine default when it is missing.
                onVoicesDiscovered = { list, activeName ->
                    ttsVoices = list
                    if (activeName.isNotEmpty() && ttsVoiceName.isEmpty()) {
                        ttsVoiceName = activeName
                    }
                },
                // The segment is read again: forget its page turns so it jumps back.
                onInterrupted = {
                    ttsChunkPlayback = null
                    ttsFollowedChunk[0] = -1
                },
            )
            ttsController = ctrl
            ctrl.setVoicePlan(ttsVoicePlan)
            ctrl.prepare(
                rate = TtsRate.clamp(preferences.ttsRate()),
                enginePackage = TtsEngineCatalog.normalizePackage(preferences.ttsEnginePackage()),
                voiceName = preferences.ttsVoiceName(),
            )
            onDispose {
                ctrl.shutdown()
                if (ttsController === ctrl) ttsController = null
                ttsHighlightRange = null
                ttsChunkPlayback = null
                ttsSpeakBodyRef.value = ""
                ttsState = ReaderTtsState.Ready
            }
        }
    }

    // Clear follow highlight when reading truly ends — keep it during Preparing
    // engine failover so the current paragraph does not blink off mid-session.
    // Sleep timer: stop TTS when the countdown elapses. Restarting playback
    // re-arms it; stopping or changing the selection cancels the pending stop.
    // An engine failover passes through Preparing and must not restart the count.
    var ttsSessionActive by remember { mutableStateOf(false) }
    LaunchedEffect(ttsState) {
        when (ttsState) {
            ReaderTtsState.Speaking -> ttsSessionActive = true
            ReaderTtsState.Ready, ReaderTtsState.Unavailable -> ttsSessionActive = false
            ReaderTtsState.Preparing -> Unit
        }
    }
    LaunchedEffect(ttsSessionActive, ttsSleepMin, book.id) {
        if (!ttsSessionActive || !TtsSleepTimer.isEnabled(ttsSleepMin)) return@LaunchedEffect
        delay(TtsSleepTimer.delayMs(ttsSleepMin))
        if (ttsSessionActive) {
            ttsController?.stop()
            ttsSleepMin = TtsSleepTimer.OFF_MIN
            preferences.setTtsSleepMin(TtsSleepTimer.OFF_MIN)
            Toast.makeText(
                context,
                context.getString(R.string.reader_tts_sleep_done),
                Toast.LENGTH_SHORT,
            ).show()
        }
    }

    LaunchedEffect(ttsState) {
        if (ttsState != ReaderTtsState.Speaking) {
            // Playback has stopped or the engine is rebinding; stale timed turns must die.
            ttsChunkPlayback = null
        }
        when (ttsState) {
            ReaderTtsState.Ready, ReaderTtsState.Unavailable -> {
                ttsHighlightRange = null
            }
            else -> Unit
        }
    }

    // App-owned WAV playback has a real duration even though Android gives us no character-level
    // range callbacks for it. Map page boundaries inside the active chunk onto that duration so a
    // paragraph can visually continue onto page 2 before the next paragraph/chunk begins.
    LaunchedEffect(
        ttsChunkPlayback,
        ttsState,
        useApproxPaging,
        approxCharsPerPage,
        approxLocalStarts,
        pageStarts,
        book.text.length,
    ) {
        val playback = ttsChunkPlayback ?: return@LaunchedEffect
        if (ttsState != ReaderTtsState.Speaking) return@LaunchedEffect
        val cues = if (useApproxPaging) {
            // Prefer locally measured page starts (what the user actually sees) over
            // the uniform char grid; falls back to grid pages with no measurements yet.
            TtsPageFollow.cuesForMeasuredApproxPages(
                startOverrides = approxLocalStarts,
                textLength = book.text.length,
                charsPerPage = approxCharsPerPage,
                pageCount = PageIndex.approximatePageCount(book.text.length, approxCharsPerPage),
                chunkStart = playback.start,
                chunkEndExclusive = playback.endExclusive,
                durationMs = playback.durationMs,
            )
        } else {
            TtsPageFollow.cuesForExactPages(
                pageStarts = pageStarts,
                textLength = book.text.length,
                chunkStart = playback.start,
                chunkEndExclusive = playback.endExclusive,
                durationMs = playback.durationMs,
            )
        }
        for (cue in cues) {
            val elapsed = (
                android.os.SystemClock.elapsedRealtime() - playback.startedElapsedRealtimeMs
                ).coerceAtLeast(0L)
            val waitMs = cue.atMillis - elapsed
            if (waitMs > 0L) delay(waitMs)
            if (ttsState != ReaderTtsState.Speaking || ttsChunkPlayback != playback) {
                return@LaunchedEffect
            }
            // Never fight manual navigation. Only advance if TTS still owns the page expected
            // immediately before this boundary; the next chunk can resume following naturally.
            if (pagerState.currentPage != cue.fromPage) return@LaunchedEffect
            pagerState.scrollToPage(cue.page)
        }
    }

    // Speakers of the current chapter for the voice sheet, scanned only when it is shown.
    // A name added by hand is searched for too, so the scan follows the set of names.
    val ttsCastNames = ttsCast.map { it.name }.toSet()
    LaunchedEffect(showVoiceManagerSheet, ttsVoicePlan.enabled, chaptersLoaded, ttsCastNames, book.id) {
        if (!showVoiceManagerSheet) {
            // The next opening may be in another chapter.
            ttsDetectedCast = emptyList()
            ttsCastScanning = false
            return@LaunchedEffect
        }
        if (!ttsVoicePlan.enabled || !textFullyLoaded) return@LaunchedEffect
        ttsCastScanning = true
        val text = book.text
        val range = TtsVoicePlanStore.castScanRange(
            chapterStarts = chapters.map { it.start },
            offset = currentReadingOffset(),
            length = text.length,
        )
        ttsDetectedCast = withContext(Dispatchers.Default) {
            TtsRoleAnalyzer.detectCast(text, range.first, range.last + 1, ttsCastNames)
        }
        ttsCastScanning = false
    }

    // Load installed engines (Oplus / Google / 讯飞 / …) for the picker.
    // Requires manifest <queries> for TTS_SERVICE (Android 11+ package visibility).
    // Also refresh when the engine dialog opens so the list is never stale.
    LaunchedEffect(showVoiceManagerSheet) {
        ttsEngines = withContext(Dispatchers.Default) {
            TtsEngineCatalog.listInstalled(context)
        }
    }

    // Battery for Kindle-style footer (sticky + change broadcasts).
    DisposableEffect(Unit) {
        fun applyBattery(intent: Intent?) {
            if (intent == null) return
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
            batteryPercent = if (level < 0) -1 else ((level * 100f) / scale).toInt().coerceIn(0, 100)
            val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            batteryCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL
        }
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val sticky = ContextCompat.registerReceiver(
            context,
            null,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        applyBattery(sticky)
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: Intent?) = applyBattery(intent)
        }
        ContextCompat.registerReceiver(
            context,
            receiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        onDispose {
            try {
                context.unregisterReceiver(receiver)
            } catch (_: Exception) {
            }
        }
    }

    // Timed auto page-turn: pauses with chrome/TTS, idles on the last page instead of
    // exiting (survives menu open/close without a relaunch), and stops counting while
    // the user is scrubbing the progress slider. Keyed on the settled page so any
    // manual turn restarts the interval — a fresh page always gets its full time
    // instead of auto-turning one second after you just turned it yourself.
    // (Our own auto tick also changes the page and restarts an identical interval.)
    val autoTurnPage by rememberUpdatedState(pagerState.currentPage)
    LaunchedEffect(autoPageTurnSec, menuVisible, ttsState, pageCount, sliderScrubbing, autoTurnPage) {
        val delayMs = AutoPageTurn.delayMs(autoPageTurnSec)
        if (delayMs <= 0L) return@LaunchedEffect
        while (true) {
            delay(delayMs)
            if (menuVisible) continue
            if (sliderScrubbing) continue
            if (ttsState == ReaderTtsState.Speaking) continue
            val next = AutoPageTurn.nextPageOrNull(pagerState.currentPage, pageCount)
                ?: continue
            animateToPage(next)
        }
    }

    fun requestTtsStart(): Boolean {
        if (book.text.isEmpty()) {
            Toast.makeText(
                context,
                context.getString(R.string.reader_tts_body_not_ready),
                Toast.LENGTH_SHORT,
            ).show()
            return false
        }
        // Snapshot the speaking body so paragraph lookup stays aligned with
        // controller offsets even if book.text is replaced later under the same id.
        val start = currentReadingOffset()
        ttsSpeakBodyRef.value = book.text
        ttsFollowedChunk[0] = -1
        ttsHighlightRange = TtsSpeechChunks.paragraphRangeContaining(book.text, start)
            .takeUnless { it.isEmpty() }
        val started = ttsController?.start(book.text, start) == true
        if (started) {
            // Hide chrome so taps don't fight TTS; user can show it again if needed.
            menuVisible = false
        }
        return started
    }

    fun requestTtsStartAtParagraph(absoluteOffset: Int): Boolean {
        if (!textFullyLoaded || book.text.isEmpty()) return false
        val start = TtsSpeechChunks.paragraphSpeechStart(book.text, absoluteOffset) ?: return false
        val range = TtsSpeechChunks.paragraphRangeContaining(book.text, start)
        ttsSpeakBodyRef.value = book.text
        ttsFollowedChunk[0] = -1
        ttsHighlightRange = range.takeUnless { it.isEmpty() }
        val started = ttsController?.start(book.text, start) == true
        if (started) menuVisible = false
        return started
    }

    fun toggleInPageTts() {
        if (!textFullyLoaded) {
            Toast.makeText(
                context,
                context.getString(R.string.reader_tts_body_not_ready),
                Toast.LENGTH_SHORT,
            ).show()
            return
        }
        val ctrl = ttsController
        when (ttsState) {
            ReaderTtsState.Speaking -> ctrl?.stop()
            ReaderTtsState.Ready -> {
                val started = requestTtsStart()
                if (!started) {
                    // Engine not ready or speak rejected — offer engine picker.
                    showVoiceManagerSheet = true
                    Toast.makeText(
                        context,
                        context.getString(R.string.reader_tts_pick_engine_hint),
                        Toast.LENGTH_SHORT,
                    ).show()
                }
            }
            ReaderTtsState.Preparing -> {
                // Queue the request. Slow OEM engines may take several seconds to bind;
                // ReaderTtsController starts automatically from its Ready callback.
                val queued = requestTtsStart()
                if (queued) return
                Toast.makeText(
                    context,
                    context.getString(R.string.reader_tts_preparing_toast),
                    Toast.LENGTH_SHORT,
                ).show()
            }
            ReaderTtsState.Unavailable -> {
                // Re-prepare and open engine picker (Google / 国产) so user can switch.
                ctrl?.prepare(TtsRate.clamp(ttsRate), ttsEnginePackage, ttsVoiceName)
                // Queue the current request so a successful re-init speaks automatically.
                requestTtsStart()
                showVoiceManagerSheet = true
                Toast.makeText(
                    context,
                    context.getString(R.string.reader_tts_unavailable),
                    Toast.LENGTH_LONG,
                ).show()
            }
        }
    }

    fun currentTtsEngineLabel(): String {
        val match = ttsEngines.firstOrNull {
            it.packageName == ttsEnginePackage
        }
        return match?.label
            ?: TtsEngineCatalog.friendlyLabel(ttsEnginePackage)
    }

    fun applyTtsEngine(packageName: String) {
        val pkg = TtsEngineCatalog.normalizePackage(packageName)
        if (pkg.isNotEmpty() && TtsEngineCatalog.isNotATtsEngine(pkg)) {
            Toast.makeText(
                context,
                context.getString(R.string.reader_tts_engine_invalid),
                Toast.LENGTH_SHORT,
            ).show()
            return
        }
        ttsEnginePackage = pkg
        preferences.setTtsEnginePackage(pkg)
        // Voice names are engine-specific; let the newly selected engine expose its own default.
        ttsVoiceName = ""
        preferences.setTtsVoiceName("")
        // switchEngine already stops playback; avoid double stop/race.
        ttsController?.switchEngine(pkg, TtsRate.clamp(ttsRate), voiceName = "")
        Toast.makeText(
            context,
            context.getString(R.string.reader_tts_engine_switching),
            Toast.LENGTH_SHORT,
        ).show()
    }

    /** Re-reads the multi-voice settings and hands them to the running session. */
    fun refreshVoicePlan() {
        ttsVoicePlan = TtsVoicePlanStore.load(preferences, ttsCast)
        ttsController?.setVoicePlan(ttsVoicePlan)
    }

    fun applyTtsVoice(voiceName: String) {
        val name = voiceName.trim()
        ttsVoiceName = name
        preferences.setTtsVoiceName(name)
        ttsController?.switchVoice(name, TtsRate.clamp(ttsRate))
        Toast.makeText(
            context,
            context.getString(R.string.reader_tts_engine_switching),
            Toast.LENGTH_SHORT,
        ).show()
    }

    // Volume keys → page turn when enabled (common CN novel-reader gesture).
    val volumeTurnEnabled by rememberUpdatedState(volumePageTurn)
    DisposableEffect(activity, pagerState) {
        val readerActivity = activity as? ReaderActivity
        if (readerActivity != null) {
            readerActivity.volumePageTurnHandler = handler@{ keyCode ->
                if (!volumeTurnEnabled) return@handler false
                when (keyCode) {
                    android.view.KeyEvent.KEYCODE_VOLUME_UP -> {
                        animateToPage(
                            PageIndex.stepPage(pagerState.currentPage, latestPageCount, -1),
                        )
                        true
                    }
                    android.view.KeyEvent.KEYCODE_VOLUME_DOWN -> {
                        animateToPage(
                            PageIndex.stepPage(pagerState.currentPage, latestPageCount, 1),
                        )
                        true
                    }
                    else -> false
                }
            }
        }
        onDispose {
            readerActivity?.volumePageTurnHandler = null
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            // Body + tight gap + footer: only the status strip is reserved at the bottom.
            val bodyFooterGap = PageLayout.BODY_FOOTER_GAP_DP.dp
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(bottom = bodyFooterGap),
            ) {
                // Kindle-style adjustable body margins (narrow / standard / wide).
                val padH = PageLayout.horizontalPadDp(marginStep).dp
                val padV = PageLayout.verticalPadDp(marginStep).dp
                val padBottom = PageLayout.BODY_BOTTOM_PAD_DP.dp
                val pageMaxHeight = maxHeight
                val widthPx = with(density) { (maxWidth - padH * 2).toPx().toInt().coerceAtLeast(1) }
                // Top margin stays user-controlled; bottom is a thin inset above the footer.
                val heightPx = with(density) {
                    (pageMaxHeight - padV - padBottom).toPx().toInt().coerceAtLeast(1)
                }
                // Publish measured viewport for page breaking (side-effect free after first frame).
                LaunchedEffect(widthPx, heightPx, marginStep) {
                    contentWidthPx = widthPx
                    contentHeightPx = heightPx
                }

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxSize()
                        // Clip page paint so Visible overflow cannot bleed onto the footer.
                        .clipToBounds()
                        .semantics { contentDescription = tapHint },
                    userScrollEnabled = true,
                    beyondViewportPageCount = 1,
                ) { page ->
                    // Window: follow the pager (window text is already around saved progress).
                    // Full body before restore: map the current slot so a stale index 0
                    // never paints page-0 of the whole book at mid-book progress.
                    val bodyPage = if (page == pagerState.currentPage) {
                        OpenProgressGate.displayPageForOpen(
                            textFullyLoaded = textFullyLoaded,
                            restoreApplied = restoreApplied,
                            pagerPage = page,
                            savedProgress = book.position,
                            pageCount = pageCount,
                        )
                    } else {
                        page
                    }
                    val pageBody = remember(
                        book.text,
                        pageStarts,
                        bodyPage,
                        useApproxPaging,
                        approxCharsPerPage,
                        pageCount,
                        approxLocalStarts,
                    ) {
                        when {
                            useApproxPaging -> {
                                PageIndex.approximatePageTextWithOverrides(
                                    book.text,
                                    approxCharsPerPage,
                                    bodyPage,
                                    approxLocalStarts,
                                )
                            }
                            pageStarts.isEmpty() && book.text.isNotEmpty() -> {
                                // First frame before exact measure: bounded slice only
                                // (progressive window or small book). Never feed full text
                                // when length exceeds one approximate page.
                                PageIndex.approximatePageText(
                                    book.text,
                                    PageIndex.DEFAULT_APPROX_CHARS_PER_PAGE,
                                    bodyPage,
                                )
                            }
                            // Empty index + empty body → ""; incomplete index never yields
                            // the entire book as a single Compose page (ANR guard).
                            else -> PageIndex.safePageText(book.text, pageStarts, bodyPage)
                        }
                    }
                    val displayBody = remember(pageBody) {
                        PageIndex.unwrapHardLineBreaks(pageBody)
                    }
                    // Highlight and tap offsets are in the raw book; the page shows
                    // unwrapped text, so both need this map.
                    val displayMapping = remember(pageBody) {
                        PageIndex.unwrapHardLineBreaksWithRawOffsets(pageBody)
                    }
                    // Left/right book-style turn: 3D tilt about the vertical edge while the
                    // pager scrolls (finger swipe or tap animateScrollToPage).
                    val pageOffset =
                        (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                    val turn = PageTurnEffect.transform(pageOffset, pageTurnStyle)
                    // Page-local indent: only true paragraph starts (offset 0 or after \n).
                    // Applying firstLineIndent on every page re-wraps mid-paragraph lines and
                    // clips the last line — the longstanding half-line bug.
                    // Use bodyPage so indent matches the gated approx body before restore.
                    val pageStartOffset = when {
                        useApproxPaging -> PageIndex.approximatePageStartWithOverrides(
                            bodyPage,
                            approxCharsPerPage,
                            book.text.length,
                            approxLocalStarts,
                        )
                        pageStarts.isNotEmpty() -> PageIndex.offsetForPage(pageStarts, bodyPage)
                        else -> 0
                    }
                    val pageTextStyle = bodyTextStyle
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                // Density-aware camera so the Y-axis tilt reads as a page flip.
                                cameraDistance = 18f * density.density
                                transformOrigin = TransformOrigin(
                                    pivotFractionX = turn.pivotFractionX,
                                    pivotFractionY = 0.5f,
                                )
                                rotationY = turn.rotationY
                                alpha = turn.alpha
                                scaleX = turn.scale
                                scaleY = turn.scale
                                translationX = turn.translationXFraction * size.width
                                // Prevent 3D layer from cropping descenders at the bottom edge.
                                clip = false
                            }
                            .pointerInput(pageCount) {
                                detectTapGestures { offset ->
                                    val fraction = if (size.width > 0) {
                                        offset.x / size.width.toFloat()
                                    } else {
                                        0.5f
                                    }
                                    onReadingSurfaceTap(fraction)
                                }
                            },
                    ) {
                        val highlightColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                        val annotatedBody = remember(
                            displayBody,
                            pageStartOffset,
                            ttsHighlightRange,
                            highlightColor,
                        ) {
                            ttsFollowHighlightAnnotated(
                                displayBody = displayBody,
                                mapping = displayMapping,
                                pageStartOffset = pageStartOffset,
                                highlight = ttsHighlightRange,
                                highlightColor = highlightColor,
                            )
                        }
                        val renderedBody = remember(
                            annotatedBody,
                            displayBody,
                            paragraphIndent,
                            pageStartOffset,
                            book.text,
                            fontSizeSp,
                        ) {
                            annotateParagraphIndents(
                                source = annotatedBody,
                                displayedPlain = displayBody,
                                enabled = paragraphIndent,
                                indentFirstParagraph = PageIndex.shouldApplyParagraphIndent(
                                    book.text,
                                    pageStartOffset,
                                ),
                                fontSizeSp = fontSizeSp,
                            )
                        }
                        var pageTextLayout by remember(displayBody, pageTextStyle) {
                            mutableStateOf<androidx.compose.ui.text.TextLayoutResult?>(null)
                        }
                        fun capturePageTextLayout(layout: TextLayoutResult) {
                            pageTextLayout = layout
                        }
                        val bodyModifier = Modifier
                            .align(Alignment.TopStart)
                            .fillMaxWidth()
                            .heightIn(max = pageMaxHeight)
                            .padding(start = padH, top = padV, end = padH, bottom = padBottom)
                        val textModifier = Modifier
                            .fillMaxWidth()
                            .pointerInput(ttsState, pageStartOffset, pageBody) {
                                if (ttsState == ReaderTtsState.Speaking && pageBody.isNotEmpty()) {
                                    detectTapGestures { position ->
                                        val layout = pageTextLayout ?: return@detectTapGestures
                                        val localOffset = displayMapping
                                            .rawOffset(layout.getOffsetForPosition(position))
                                            .coerceIn(0, pageBody.lastIndex)
                                        requestTtsStartAtParagraph(pageStartOffset + localOffset)
                                    }
                                }
                            }
                        key(approxCalibrationEpoch) {
                            if (ttsHighlightRange != null) {
                                Text(
                                    text = renderedBody,
                                    modifier = bodyModifier.then(textModifier),
                                    style = pageTextStyle,
                                    onTextLayout = ::capturePageTextLayout,
                                    // Clip within the padded body; footer gap + line safety prevent cut-off.
                                    overflow = TextOverflow.Clip,
                                    softWrap = true,
                                )
                            } else {
                                // HorizontalPager keeps neighboring pages composed. Re-key the
                                // selection host when the active page or reader surface changes so
                                // stale selection handles / copy-select-all toolbar cannot remain
                                // attached to content the user has already navigated away from.
                                key(
                                    page,
                                    pagerState.currentPage,
                                    menuVisible,
                                    showToc,
                                    showBookmarks,
                                    showFind,
                                    showAppearance,
                                    showVoiceManagerSheet,
                                ) {
                                    SelectionContainer(modifier = bodyModifier) {
                                        Text(
                                            text = renderedBody,
                                            modifier = textModifier,
                                            style = pageTextStyle,
                                            onTextLayout = ::capturePageTextLayout,
                                            // Clip within the padded body; footer gap + line safety prevent cut-off.
                                            overflow = TextOverflow.Clip,
                                            softWrap = true,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Keep this row in layout while chrome is open. Removing it changed the body
            // viewport height, restarted approximate pagination, and could enter an endless
            // overflow/underfill loop behind the slider. Chrome paints over the transparent row.
            val percent = ProgressMath.percentOfProgress(progress)
            val pageNum = PageLayout.displayPageNumber(pagerState.currentPage, pageCount)
            val pageTotal = PageLayout.displayPageCount(pageCount)
            val pageLocation = PageLayout.pageLocationLabel(pagerState.currentPage, pageCount)
            val pageLocationCd = stringResource(R.string.reader_page_location_cd, pageNum, pageTotal)
            val progressCd = stringResource(R.string.reader_progress_cd, percent)
            val batteryText = ReaderFooterFormat.batteryLabel(batteryPercent, batteryCharging)
            val batteryCd = ReaderFooterFormat.batteryContentDescription(
                batteryPercent,
                batteryCharging,
            )
            val footerSemantics = if (menuVisible) {
                Modifier.clearAndSetSemantics { }
            } else {
                Modifier.semantics {
                    contentDescription = "$pageLocationCd，$progressCd，$batteryCd"
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .graphicsLayer { alpha = if (menuVisible) 0f else 1f }
                    .then(footerSemantics),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "$clock · $batteryText",
                    color = palette.muted,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                )
                Text(
                    text = "$pageLocation · $percent%",
                    color = palette.muted,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                )
                val chapterTitle = if (chaptersLoaded) {
                    chapters.getOrNull(currentChapter)?.title.orEmpty()
                } else {
                    fullTextChapterLabel
                }
                if (chapterTitle.isNotEmpty()) {
                    Text(
                        text = buildString {
                            append(chapterTitle.take(18))
                            if (chapterTitle.length > 18) append('…')
                        },
                        color = palette.muted,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = true),
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f, fill = true))
                }
            }
        }

        AnimatedVisibility(
            visible = menuVisible,
            enter = fadeIn() + slideInVertically(),
            exit = fadeOut() + slideOutVertically(),
            modifier = Modifier.align(Alignment.TopCenter),
        ) {
            TopAppBar(
                title = {
                    Text(
                        text = book.title,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.semantics { heading() },
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .semantics { contentDescription = backCd },
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showAppearance = true },
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .semantics { contentDescription = appearanceCd },
                    ) {
                        Icon(Icons.Filled.FormatSize, contentDescription = null)
                    }
                    IconButton(
                        onClick = { showFind = true },
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .semantics { contentDescription = findCd },
                    ) {
                        Icon(Icons.Filled.Search, contentDescription = null)
                    }
                    IconButton(
                        onClick = { showBookmarks = true },
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .semantics { contentDescription = bookmarksCd },
                    ) {
                        Icon(Icons.Filled.Bookmark, contentDescription = null)
                    }
                    IconButton(
                        onClick = { showToc = true },
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .semantics { contentDescription = tocCd },
                    ) {
                        Icon(Icons.AutoMirrored.Filled.List, contentDescription = null)
                    }
                    // Tap: TTS start/stop. Long-press: pick engine (Google / 国产) + rate.
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .combinedClickable(
                                role = Role.Button,
                                onClick = { toggleInPageTts() },
                                onLongClick = { showVoiceManagerSheet = true },
                            )
                            .semantics {
                                val actionLabel = if (ttsState == ReaderTtsState.Speaking) {
                                    ttsStopCd
                                } else {
                                    ttsCd
                                }
                                val hint = if (ttsState == ReaderTtsState.Speaking) {
                                    context.getString(R.string.reader_tts_stop_hint)
                                } else {
                                    null
                                }
                                contentDescription = if (hint != null) {
                                    "$actionLabel。$hint，长按打开$voiceManagerCd"
                                } else {
                                    "$actionLabel，长按打开$voiceManagerCd"
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (ttsState == ReaderTtsState.Speaking) {
                                Icons.Filled.Stop
                            } else {
                                Icons.AutoMirrored.Filled.VolumeUp
                            },
                            contentDescription = null,
                            tint = palette.onBar,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = palette.bar,
                    titleContentColor = palette.onBar,
                    navigationIconContentColor = palette.onBar,
                    actionIconContentColor = palette.onBar,
                ),
                modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars),
            )
        }

        AnimatedVisibility(
            visible = menuVisible,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            Surface(
                color = palette.bar,
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    val sliderDisplayProgress = sliderPreviewProgress ?: progress
                    val sliderPercent = ProgressMath.percentOfProgress(sliderDisplayProgress)
                    val sliderProgressCd = stringResource(R.string.reader_progress_cd, sliderPercent)
                    // Tomato-style preview bubble: chapter · percent · page, only while scrubbing.
                    if (sliderScrubbing && sliderPreviewProgress != null) {
                        val previewProgress = sliderPreviewProgress!!
                        val previewOffset = ((previewProgress / 1000f) * book.text.length)
                            .roundToInt().coerceIn(0, book.text.length.coerceAtLeast(0))
                        val previewChapterIdx = if (chaptersLoaded) {
                            ChapterIndex.chapterAtOffset(chapters, previewOffset)
                        } else {
                            0
                        }
                        val previewChapterTitle = if (chaptersLoaded) {
                            chapters.getOrNull(previewChapterIdx)?.title
                                ?.takeIf { it != fullTextChapterLabel }?.take(22)
                        } else {
                            null
                        }
                        val previewPageLoc = if (pageCount > 0) {
                            val p = PageIndex.pageForProgress(previewProgress, pageCount) + 1
                            "$p / $pageCount"
                        } else ""
                        val untitledChapter = stringResource(
                            R.string.reader_preview_chapter_untitled,
                            previewChapterIdx + 1,
                        )
                        val bubbleTitle = when {
                            !chaptersLoaded -> fullTextChapterLabel
                            previewChapterTitle.isNullOrEmpty() -> untitledChapter
                            else -> previewChapterTitle
                        }
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Surface(
                                color = palette.background,
                                shape = RoundedCornerShape(12.dp),
                                shadowElevation = 6.dp,
                                tonalElevation = 2.dp,
                                modifier = Modifier.shadow(8.dp, RoundedCornerShape(12.dp)),
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(
                                        text = bubbleTitle,
                                        color = palette.onBackground,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = if (previewPageLoc.isNotEmpty()) "$previewPageLoc · $sliderPercent%" else "$sliderPercent%",
                                        color = palette.muted,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                    // Percent label + slider on one row so progress is never “bar only”.
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .semantics { contentDescription = sliderProgressCd },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "$sliderPercent%",
                            color = palette.onBar,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                        )
                        Slider(
                            value = sliderDisplayProgress.toFloat(),
                            onValueChange = {
                                sliderScrubbing = true
                                sliderPreviewProgress = ProgressMath.clampProgress(it.roundToInt())
                            },
                            onValueChangeFinished = {
                                val target = sliderPreviewProgress ?: progress
                                // Release the pager observer before the one committed seek so the
                                // resulting page can refresh anchor/chapter/progress normally.
                                sliderPreviewProgress = null
                                sliderScrubbing = false
                                progress = target
                                jumpToProgress(target)
                            },
                            valueRange = 0f..1000f,
                            colors = SliderDefaults.colors(
                                thumbColor = palette.onBar,
                                activeTrackColor = palette.onBar,
                                inactiveTrackColor = palette.muted,
                            ),
                            modifier = Modifier.weight(1f),
                        )
                    }
                    // Six controls need ≥48dp targets; SpaceEvenly when they fit,
                    // horizontalScroll when the bar is narrower than the labels.
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .widthIn(min = maxWidth)
                                .horizontalScroll(controlsScrollState)
                                .heightIn(min = 56.dp)
                                .padding(horizontal = 4.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ControlLabel(
                                text = stringResource(R.string.reader_prev_chapter),
                                enabled = if (!chaptersLoaded) {
                                    true
                                } else {
                                    val from = currentReadingOffset()
                                    ChapterIndex.chapterStartForStep(chapters, from, -1) != from
                                },
                                color = palette.onBar,
                                onClick = {
                                    if (!chaptersLoaded) {
                                        pendingChapterStep = -1
                                        return@ControlLabel
                                    }
                                    val from = currentReadingOffset()
                                    val target = ChapterIndex.chapterStartForStep(chapters, from, -1)
                                    if (target != from) jumpToOffset(target)
                                },
                            )
                            ControlLabel(
                                text = stringResource(R.string.reader_font_smaller),
                                enabled = fontSizeSp > 14,
                                color = palette.onBar,
                                onClick = {
                                    fontSizeSp = (fontSizeSp - 1).coerceAtLeast(14)
                                    preferences.setFontSize(fontSizeSp)
                                },
                                contentDescription = fontSmallerCd,
                            )
                            ControlLabel(
                                text = stringResource(R.string.reader_font_larger),
                                enabled = fontSizeSp < 30,
                                color = palette.onBar,
                                onClick = {
                                    fontSizeSp = (fontSizeSp + 1).coerceAtMost(30)
                                    preferences.setFontSize(fontSizeSp)
                                },
                                contentDescription = fontLargerCd,
                            )
                            ControlLabel(
                                text = stringResource(R.string.reader_line_height_smaller),
                                enabled = lineHeightMultiplier > ReaderPreferences.MIN_LINE_HEIGHT,
                                color = palette.onBar,
                                onClick = {
                                    lineHeightMultiplier = (lineHeightMultiplier - 0.15f)
                                        .coerceAtLeast(ReaderPreferences.MIN_LINE_HEIGHT)
                                    preferences.setLineHeightMultiplier(lineHeightMultiplier)
                                },
                                contentDescription = lineHeightSmallerCd,
                            )
                            ControlLabel(
                                text = stringResource(R.string.reader_line_height_larger),
                                enabled = lineHeightMultiplier < ReaderPreferences.MAX_LINE_HEIGHT,
                                color = palette.onBar,
                                onClick = {
                                    lineHeightMultiplier = (lineHeightMultiplier + 0.15f)
                                        .coerceAtMost(ReaderPreferences.MAX_LINE_HEIGHT)
                                    preferences.setLineHeightMultiplier(lineHeightMultiplier)
                                },
                                contentDescription = lineHeightLargerCd,
                            )
                            ControlLabel(
                                text = stringResource(R.string.reader_next_chapter),
                                enabled = if (!chaptersLoaded) {
                                    true
                                } else {
                                    val from = currentReadingOffset()
                                    ChapterIndex.chapterStartForStep(chapters, from, 1) != from
                                },
                                color = palette.onBar,
                                onClick = {
                                    if (!chaptersLoaded) {
                                        pendingChapterStep = 1
                                        return@ControlLabel
                                    }
                                    val from = currentReadingOffset()
                                    val target = ChapterIndex.chapterStartForStep(chapters, from, 1)
                                    if (target != from) jumpToOffset(target)
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showToc) {
        // While the large-book scan is still deferred, the list shows the single 全文
        // placeholder (initial chapters value) — never an empty sheet.
        val currentSuffix = stringResource(R.string.reader_chapter_current_suffix)
        val tocJumpLabel = stringResource(R.string.reader_toc_jump_current)
        val tocJumpCd = stringResource(R.string.reader_toc_jump_current_cd)
        val tocScrubCd = stringResource(R.string.reader_toc_scrub_cd)
        val tocListState = rememberLazyListState()
        var scrubbing by remember { mutableStateOf(false) }
        var scrubIndex by remember { mutableIntStateOf(currentChapter) }
        // Open at the chapter being read — not always at the top of a long TOC.
        LaunchedEffect(showToc, currentChapter, chapters.size) {
            if (!showToc || chapters.isEmpty()) return@LaunchedEffect
            val index = ChapterIndex.tocScrollIndex(currentChapter, chapters.size)
            scrubIndex = index
            tocListState.scrollToItem(index)
        }
        ModalBottomSheet(
            onDismissRequest = { showToc = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            var tocFilter by remember(showToc) { mutableStateOf("") }
            val tocVisible = remember(chapters, tocFilter) {
                val needle = tocFilter.trim()
                if (needle.isEmpty()) {
                    chapters.mapIndexed { index, chapter -> index to chapter }
                } else {
                    chapters.mapIndexed { index, chapter -> index to chapter }
                        .filter { (_, chapter) -> chapter.title.contains(needle, ignoreCase = true) }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.reader_toc),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .semantics { heading() },
                )
                TextButton(
                    onClick = {
                        // Clear an active filter first: the current chapter may be
                        // hidden by it, and scrolling to a filtered-out row is a no-op.
                        tocFilter = ""
                        scope.launch {
                            val index = ChapterIndex.tocScrollIndex(currentChapter, chapters.size)
                            scrubIndex = index
                            tocListState.animateScrollToItem(index)
                        }
                    },
                    enabled = chapters.isNotEmpty(),
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .semantics {
                            contentDescription = tocJumpCd
                            role = Role.Button
                        },
                ) {
                    Icon(
                        Icons.Filled.MyLocation,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 4.dp),
                    )
                    Text(tocJumpLabel)
                }
            }
            OutlinedTextField(
                value = tocFilter,
                onValueChange = { tocFilter = it },
                singleLine = true,
                label = { Text(stringResource(R.string.reader_toc_filter_hint)) },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Search,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .semantics {
                        contentDescription = context.getString(R.string.reader_toc_filter_cd)
                    },
            )
            // List + right-edge fast scrub: drag 1 → 20 → 30 instantly (not slow fling).
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
            ) {
                val filtering = tocFilter.trim().isNotEmpty()
                LazyColumn(
                    state = tocListState,
                    contentPadding = PaddingValues(bottom = 32.dp, end = 36.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (tocVisible.isEmpty()) {
                        item {
                            Text(
                                text = stringResource(R.string.reader_toc_filter_none),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp),
                            )
                        }
                    }
                    items(
                        count = tocVisible.size,
                        key = { i -> "toc-${tocVisible[i].first}" },
                    ) { i ->
                        val (index, chapter) = tocVisible[i]
                        val selected = index == currentChapter
                        val highlight = !filtering && scrubbing && index == scrubIndex
                        val chapterCd = chapter.title + if (selected) currentSuffix else ""
                        ListItem(
                            headlineContent = {
                                Text(
                                    text = chapter.title,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = when {
                                        selected -> MaterialTheme.colorScheme.primary
                                        highlight -> MaterialTheme.colorScheme.tertiary
                                        else -> MaterialTheme.colorScheme.onSurface
                                    },
                                    fontWeight = if (selected || highlight) {
                                        FontWeight.SemiBold
                                    } else {
                                        FontWeight.Normal
                                    },
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            colors = ListItemDefaults.colors(
                                containerColor = MaterialTheme.colorScheme.surface,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minWidth = 48.dp, minHeight = 56.dp)
                                .clickable(role = Role.Button) {
                                    showToc = false
                                    jumpToOffset(chapter.start)
                                }
                                .semantics {
                                    contentDescription = chapterCd
                                    role = Role.Button
                                },
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
                if (!filtering && chapters.size > 1) {
                    TocScrubRail(
                        chapterCount = chapters.size,
                        scrubIndex = scrubIndex,
                        scrubbing = scrubbing,
                        bubbleTitle = chapters.getOrNull(scrubIndex)?.title.orEmpty(),
                        contentDescription = tocScrubCd,
                        onScrub = { index ->
                            scrubbing = true
                            if (index != scrubIndex) {
                                scrubIndex = index
                                // Instant jump (not animate) so 1→20→30 feels snappy.
                                scope.launch {
                                    tocListState.scrollToItem(index)
                                }
                            }
                        },
                        onScrubEnd = { scrubbing = false },
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .fillMaxHeight()
                            .padding(vertical = 8.dp, horizontal = 2.dp),
                    )
                }
            }
        }
    }

    if (showBookmarks) {
        val bookmarks = remember(bookmarkVersion, book.id) {
            BookmarkStore.get(context).list(book.id)
        }
        val addBookmarkLabel = stringResource(R.string.reader_add_bookmark)
        val addBookmarkCd = stringResource(R.string.reader_add_bookmark_cd)
        val bookmarksEmpty = stringResource(R.string.reader_bookmarks_empty)
        ModalBottomSheet(
            onDismissRequest = { showBookmarks = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            Text(
                text = stringResource(R.string.reader_bookmarks),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .semantics { heading() },
            )
            TextButton(
                onClick = {
                    val label = (if (chaptersLoaded) chapters.getOrNull(currentChapter)?.title else fullTextChapterLabel)
                        ?: context.getString(R.string.reader_current_position)
                    BookmarkStore.get(context).add(
                        book.id,
                        ProgressMath.clampProgress(progress),
                        label,
                        currentReadingOffset(),
                    )
                    bookmarkVersion++
                    Toast.makeText(
                        context,
                        context.getString(R.string.reader_bookmark_added),
                        Toast.LENGTH_SHORT,
                    ).show()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .padding(horizontal = 8.dp)
                    .semantics {
                        contentDescription = addBookmarkCd
                        role = Role.Button
                    },
            ) {
                Text(addBookmarkLabel)
            }
            if (bookmarks.isEmpty()) {
                Text(
                    text = bookmarksEmpty,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                )
            } else {
                var showClearBookmarks by remember(book.id) { mutableStateOf(false) }
                TextButton(
                    onClick = { showClearBookmarks = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .padding(horizontal = 8.dp)
                        .semantics {
                            contentDescription = context.getString(R.string.reader_bookmarks_clear_cd)
                            role = Role.Button
                        },
                ) {
                    Text(
                        stringResource(R.string.reader_bookmarks_clear),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                if (showClearBookmarks) {
                    AlertDialog(
                        onDismissRequest = { showClearBookmarks = false },
                        title = { Text(stringResource(R.string.reader_bookmarks_clear_title)) },
                        text = {
                            Text(
                                stringResource(
                                    R.string.reader_bookmarks_clear_body,
                                    bookmarks.size,
                                ),
                            )
                        },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    val count = bookmarks.size
                                    BookmarkStore.get(context).clear(book.id)
                                    bookmarkVersion++
                                    showClearBookmarks = false
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.reader_bookmarks_cleared, count),
                                        Toast.LENGTH_SHORT,
                                    ).show()
                                },
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text(
                                    stringResource(R.string.reader_delete),
                                    color = MaterialTheme.colorScheme.error,
                                )
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = { showClearBookmarks = false },
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text(stringResource(R.string.reader_cancel))
                            }
                        },
                    )
                }
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 32.dp),
                    modifier = Modifier.heightIn(max = 360.dp),
                ) {
                    itemsIndexed(bookmarks) { index, mark ->
                        val pct = Math.round(mark.progress / 10f)
                        val itemLabel = stringResource(
                            R.string.reader_bookmark_list_item,
                            mark.label,
                            pct,
                        )
                        val excerpt = remember(book.text, mark.offset) {
                            BookmarkStore.excerpt(book.text, mark.offset)
                        }
                        val itemCd = stringResource(
                            R.string.reader_bookmark_item_cd,
                            mark.label,
                            pct,
                        )
                        val deleteCd = stringResource(
                            R.string.reader_delete_bookmark_cd,
                            mark.label,
                        )
                        ListItem(
                            headlineContent = {
                                Text(
                                    text = itemLabel,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            supportingContent = if (excerpt.isNotEmpty()) {
                                {
                                    Text(
                                        text = excerpt,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            } else null,
                            trailingContent = {
                                TextButton(
                                    onClick = {
                                        BookmarkStore.get(context).remove(book.id, index)
                                        bookmarkVersion++
                                    },
                                    modifier = Modifier
                                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                        .semantics {
                                            contentDescription = deleteCd
                                            role = Role.Button
                                        },
                                ) {
                                    Text(stringResource(R.string.reader_delete))
                                }
                            },
                            colors = ListItemDefaults.colors(
                                containerColor = MaterialTheme.colorScheme.surface,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minWidth = 48.dp, minHeight = 56.dp)
                                .clickable(role = Role.Button) {
                                    showBookmarks = false
                                    jumpToProgress(mark.progress)
                                }
                                .semantics {
                                    contentDescription = itemCd
                                    role = Role.Button
                                },
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }
        }
    }

    if (showFind) {
        FindDialog(
            bookId = book.id,
            bookText = book.text,
            onDismiss = { showFind = false },
            onJump = { offset ->
                showFind = false
                jumpToOffset(offset)
            },
        )
    }

    // Custom font picker (TTF/OTF).
    val importFontLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val outcome = ReaderCustomFont.importFromUriDetailed(context, uri, uri.lastPathSegment)
        val name = (outcome as? ReaderCustomFont.ImportOutcome.Ok)?.fileName
        if (name != null) {
            // Drop previous custom file if renamed differently.
            val previous = preferences.customFontName()
            if (previous.isNotEmpty() && previous != name) {
                ReaderCustomFont.deleteCustomFont(context, previous)
            }
            preferences.setCustomFontName(name)
            preferences.setFontFamily(ReaderPreferences.FONT_CUSTOM)
            customFontName = name
            fontFamilyId = ReaderPreferences.FONT_CUSTOM
            Toast.makeText(
                context,
                context.getString(R.string.reader_font_import_ok, name),
                Toast.LENGTH_SHORT,
            ).show()
        } else {
            val reason = (outcome as? ReaderCustomFont.ImportOutcome.Failed)?.reason
            Toast.makeText(
                context,
                context.getString(
                    when (reason) {
                        ReaderCustomFont.ImportFailure.UNSUPPORTED_TYPE ->
                            R.string.reader_font_import_wrong_type
                        else -> R.string.reader_font_import_unreadable
                    },
                ),
                Toast.LENGTH_SHORT,
            ).show()
        }
    }

    if (showAppearance) {
        AppearanceDialog(
            selectedTheme = theme,
            fontSize = fontSizeSp,
            lineHeightMultiplier = lineHeightMultiplier,
            marginStep = marginStep,
            fontFamilyId = fontFamilyId,
            brightness = brightness,
            keepScreenOn = keepScreenOn,
            volumePageTurn = volumePageTurn,
            pageTurnStyle = pageTurnStyle,
            paragraphIndent = paragraphIndent,
            autoNight = autoNight,
            customFontName = customFontName,
            autoNightStartHour = preferences.autoNightStartHour(),
            autoNightEndHour = preferences.autoNightEndHour(),
            ttsRate = ttsRate,
            ttsEnginePackage = ttsEnginePackage,
            ttsEngines = ttsEngines,
            autoPageTurnSec = autoPageTurnSec,
            onDismiss = { showAppearance = false },
            onTheme = { value ->
                val t = clampReaderTheme(value)
                preferences.setTheme(t)
                theme = t
                if (ReaderPreferences.isNightTheme(t)) {
                    preferences.setNightThemeVariant(t)
                } else {
                    preferences.setDayTheme(t)
                }
            },
            onFontSize = { size ->
                fontSizeSp = size
                preferences.setFontSize(size)
            },
            onLineHeightMultiplier = { mult ->
                lineHeightMultiplier = mult
                preferences.setLineHeightMultiplier(mult)
            },
            onMarginStep = { step ->
                marginStep = PageLayout.clampMarginStep(step)
                preferences.setMargin(marginStep)
            },
            onFontFamily = { id ->
                val clamped = clampFontFamily(id)
                if (clamped == ReaderPreferences.FONT_CUSTOM && customFontName.isEmpty()) {
                    importFontLauncher.launch(
                        arrayOf(
                            "font/ttf",
                            "font/otf",
                            "application/x-font-ttf",
                            "application/x-font-otf",
                            "application/octet-stream",
                            "*/*",
                        ),
                    )
                } else {
                    fontFamilyId = clamped
                    preferences.setFontFamily(fontFamilyId)
                }
            },
            onImportFont = {
                importFontLauncher.launch(
                    arrayOf(
                        "font/ttf",
                        "font/otf",
                        "application/x-font-ttf",
                        "application/x-font-otf",
                        "application/octet-stream",
                        "*/*",
                    ),
                )
            },
            onClearCustomFont = {
                val previous = preferences.customFontName()
                if (previous.isNotEmpty()) {
                    ReaderCustomFont.deleteCustomFont(context, previous)
                }
                preferences.clearCustomFont()
                customFontName = ""
                fontFamilyId = ReaderPreferences.FONT_SERIF
            },
            onBrightness = { value ->
                brightness = value
                preferences.setBrightness(value)
                applyBrightness(activity, value)
            },
            onKeepScreenOn = { enabled ->
                keepScreenOn = enabled
                preferences.setKeepScreenOn(enabled)
            },
            onVolumePageTurn = { enabled ->
                volumePageTurn = enabled
                preferences.setVolumePageTurn(enabled)
            },
            onPageTurnStyle = { style ->
                pageTurnStyle = style
                preferences.setPageTurnStyle(style)
                pageTurnAnimation = preferences.pageTurnAnimation()
            },
            onParagraphIndent = { enabled ->
                paragraphIndent = enabled
                preferences.setParagraphIndent(enabled)
            },
            onAutoNight = { enabled ->
                autoNight = enabled
                preferences.setAutoNight(enabled)
                if (enabled) {
                    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
                    val resolved = ReaderReadingPolish.resolveEffectiveTheme(
                        autoNightEnabled = true,
                        hourOfDay = hour,
                        manualTheme = theme,
                        dayTheme = preferences.dayTheme(),
                        nightTheme = preferences.nightThemeVariant(),
                        startHour = preferences.autoNightStartHour(),
                        endHour = preferences.autoNightEndHour(),
                    )
                    theme = resolved
                    preferences.setTheme(resolved)
                }
            },
            onTtsRate = { rate ->
                val clamped = TtsRate.clamp(rate)
                ttsRate = clamped
                preferences.setTtsRate(clamped)
                ttsController?.setSpeechRate(clamped)
            },
            onTtsEngine = { pkg -> applyTtsEngine(pkg) },
            onOpenTtsSettings = {
                try {
                    context.startActivity(TtsEngineCatalog.systemTtsSettingsIntent())
                } catch (_: Exception) {
                    Toast.makeText(
                        context,
                        context.getString(R.string.reader_tts_unavailable),
                        Toast.LENGTH_SHORT,
                    ).show()
                }
            },
            onAutoPageTurnSec = { sec ->
                autoPageTurnSec = AutoPageTurn.clampSec(sec)
                preferences.setAutoPageTurnSec(autoPageTurnSec)
            },
        )
    }

    if (showVoiceManagerSheet) {
        VoiceManagerSheet(
            ttsState = ttsState,
            ttsSleepMin = ttsSleepMin,
            onTtsSleepMin = { min ->
                val clamped = TtsSleepTimer.clampMin(min)
                ttsSleepMin = clamped
                preferences.setTtsSleepMin(clamped)
            },
            ttsRate = ttsRate,
            ttsEnginePackage = ttsEnginePackage,
            ttsEngines = ttsEngines,
            ttsVoiceName = ttsVoiceName,
            ttsVoices = ttsVoices,
            currentEngineLabel = currentTtsEngineLabel(),
            onDismiss = { showVoiceManagerSheet = false },
            onTtsEngine = { pkg -> applyTtsEngine(pkg) },
            onTtsVoice = { name -> applyTtsVoice(name) },
            onTtsRate = { rate ->
                val clamped = TtsRate.clamp(rate)
                ttsRate = clamped
                preferences.setTtsRate(clamped)
                ttsController?.setSpeechRate(clamped)
            },
            onPreview = {
                val started = ttsController?.preview() == true
                if (!started) {
                    Toast.makeText(
                        context,
                        context.getString(R.string.reader_voice_preview_queued),
                        Toast.LENGTH_SHORT,
                    ).show()
                }
            },
            onOpenTtsSettings = {
                try {
                    context.startActivity(TtsEngineCatalog.systemTtsSettingsIntent())
                } catch (_: Exception) {
                    Toast.makeText(
                        context,
                        context.getString(R.string.reader_tts_unavailable),
                        Toast.LENGTH_SHORT,
                    ).show()
                }
            },
            multiVoiceSection = {
                // Voice names belong to one engine: show and preview what this one can do.
                val voiceNames = ttsVoices.mapTo(HashSet<String>()) { it.name }
                val shownPlan = if (voiceNames.isEmpty()) {
                    ttsVoicePlan
                } else {
                    ttsVoicePlan.availableWhere { it in voiceNames }
                }
                MultiVoiceSection(
                    plan = shownPlan,
                    voices = ttsVoices,
                    cast = ttsCast.map { shownPlan.cast[it.name] ?: it },
                    detected = ttsDetectedCast,
                    scanning = ttsCastScanning,
                    onEnabledChange = { enabled ->
                        preferences.setTtsMultiVoice(enabled)
                        refreshVoicePlan()
                    },
                    onRoleVoiceChange = { role, voice ->
                        TtsVoicePlanStore.saveRole(preferences, role, voice)
                        refreshVoicePlan()
                    },
                    onCastChange = { member ->
                        castStore.upsert(book.id, member)
                        ttsCast = castStore.load(book.id)
                        refreshVoicePlan()
                    },
                    onCastRemove = { name ->
                        castStore.remove(book.id, name)
                        ttsCast = castStore.load(book.id)
                        refreshVoicePlan()
                    },
                    onPreview = { voice ->
                        if (ttsController?.preview(voice) != true) {
                            Toast.makeText(
                                context,
                                context.getString(R.string.reader_voice_preview_queued),
                                Toast.LENGTH_SHORT,
                            ).show()
                        }
                    },
                )
            },
        )
    }

}


/**
 * Right-edge TOC scrub rail: drag to jump chapter index instantly (1 → 20 → 30),
 * with a floating bubble showing the chapter number and title.
 */
@Composable
private fun TocScrubRail(
    chapterCount: Int,
    scrubIndex: Int,
    scrubbing: Boolean,
    bubbleTitle: String,
    contentDescription: String,
    onScrub: (Int) -> Unit,
    onScrubEnd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    var railHeightPx by remember { mutableIntStateOf(0) }
    val ticks = remember(chapterCount) { ChapterIndex.tocScrubTickLabels(chapterCount) }
    val bubbleLabel = if (bubbleTitle.isNotEmpty()) {
        stringResource(
            R.string.reader_toc_scrub_bubble_named,
            scrubIndex + 1,
            bubbleTitle.take(18),
        )
    } else {
        stringResource(R.string.reader_toc_scrub_bubble, scrubIndex + 1)
    }

    fun indexFromY(y: Float): Int {
        val h = railHeightPx.coerceAtLeast(1).toFloat()
        val fraction = (y / h).coerceIn(0f, 1f)
        return ChapterIndex.tocIndexForScrubFraction(fraction, chapterCount)
    }

    Box(
        modifier = modifier
            .width(40.dp)
            .fillMaxHeight()
            .semantics { this.contentDescription = contentDescription }
            .onSizeChanged { railHeightPx = it.height }
            .pointerInput(chapterCount) {
                detectTapGestures { offset ->
                    onScrub(indexFromY(offset.y))
                    onScrubEnd()
                }
            }
            .pointerInput(chapterCount) {
                detectDragGestures(
                    onDragStart = { offset -> onScrub(indexFromY(offset.y)) },
                    onDragEnd = { onScrubEnd() },
                    onDragCancel = { onScrubEnd() },
                    onDrag = { change, _ ->
                        change.consume()
                        onScrub(indexFromY(change.position.y))
                    },
                )
            },
    ) {
        // Soft track
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .width(3.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(2.dp))
                .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        )
        // Sparse chapter numbers along the rail (1 … 20 … 30 … last)
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth()
                .padding(vertical = 2.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ticks.forEach { oneBased ->
                Text(
                    text = oneBased.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 9.sp,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                )
            }
        }
        // Thumb
        val thumbFrac = ChapterIndex.tocScrubFractionForIndex(scrubIndex, chapterCount)
        val thumbY = ((railHeightPx - with(density) { 14.dp.toPx() }) * thumbFrac)
            .coerceAtLeast(0f)
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset { IntOffset(0, thumbY.roundToInt()) }
                .width(14.dp)
                .height(14.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(MaterialTheme.colorScheme.primary),
        )
        // Floating bubble while dragging
        if (scrubbing && railHeightPx > 0) {
            Surface(
                color = MaterialTheme.colorScheme.inverseSurface,
                shape = RoundedCornerShape(8.dp),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset {
                        val by = (thumbY - with(density) { 18.dp.toPx() })
                            .coerceIn(0f, (railHeightPx - with(density) { 36.dp.toPx() }).coerceAtLeast(0f))
                        IntOffset(with(density) { (-120).dp.roundToPx() }, by.roundToInt())
                    }
                    .widthIn(max = 160.dp),
            ) {
                Text(
                    text = bubbleLabel,
                    color = MaterialTheme.colorScheme.inverseOnSurface,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }
    }
}

/**
 * Material 3 text control for the reader bottom bar.
 * ≥48dp touch target, TalkBack [contentDescription] + [Role.Button].
 */
@Composable
private fun ControlLabel(
    text: String,
    enabled: Boolean,
    color: Color,
    onClick: () -> Unit,
    contentDescription: String = text,
) {
    TextButton(
        onClick = onClick,
        enabled = enabled,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
        colors = ButtonDefaults.textButtonColors(
            contentColor = color,
            disabledContentColor = color.copy(alpha = 0.35f),
        ),
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .semantics {
                this.contentDescription = contentDescription
                this.role = Role.Button
            },
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun FindDialog(
    bookId: String,
    bookText: String,
    onDismiss: () -> Unit,
    onJump: (Int) -> Unit,
) {
    val context = LocalContext.current
    val preferences = remember { ReaderPreferences.get(context) }
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<Pair<Int, String>>>(emptyList()) }
    var searched by remember { mutableStateOf(false) }
    var findHistory: List<String> by remember(bookId) {
        mutableStateOf(preferences.findHistory(bookId).toList())
    }

    // Total hits for the current keyword (may exceed the rendered window below).
    var totalHits by remember { mutableIntStateOf(0) }
    // Rendered window into the full hit list; grows as the user scrolls.
    var visibleCount by remember { mutableIntStateOf(0) }
    // Full hit offsets for the current search; snippets are built lazily per window
    // so a common single-char query in a long book does not allocate hundreds of strings.
    var allPositions by remember { mutableStateOf<List<Int>>(emptyList()) }

    fun snippetFor(at: Int, keyword: String): Pair<Int, String> {
        val start = (at - 20).coerceAtLeast(0)
        val end = (at + keyword.length + 36).coerceAtMost(bookText.length)
        val snippet = buildString {
            append(bookText.substring(start, at).replace('\n', ' '))
            append('【')
            append(bookText.substring(at, at + keyword.length))
            append('】')
            append(bookText.substring(at + keyword.length, end).replace('\n', ' '))
        }
        return at to snippet
    }

    fun runSearch(term: String = query) {
        val keyword = term.trim()
        if (keyword.isEmpty()) {
            Toast.makeText(context, context.getString(R.string.reader_find_empty), Toast.LENGTH_SHORT).show()
            return
        }
        query = keyword
        preferences.pushFindHistory(bookId, keyword)
        findHistory = preferences.findHistory(bookId).toList()
        val content = bookText.lowercase(Locale.ROOT)
        val needle = keyword.lowercase(Locale.ROOT)
        // Cap total scan work: 2000 hits is plenty for navigation; beyond that the
        // count label reports 2000+ and the list pages through the first 2000.
        val positions = ArrayList<Int>()
        var from = 0
        while (positions.size < 2000) {
            val at = content.indexOf(needle, from)
            if (at < 0) break
            positions.add(at)
            from = at + needle.length.coerceAtLeast(1)
            if (from >= content.length) break
        }
        searched = true
        if (positions.isEmpty()) {
            // No toast: the dialog already shows 未找到“关键词” inline below the
            // input; a second floating message is redundant and hides the history.
            results = emptyList()
            allPositions = emptyList()
            totalHits = 0
            visibleCount = 0
            return
        }
        allPositions = positions
        totalHits = positions.size
        visibleCount = 50.coerceAtMost(positions.size)
        results = positions.take(visibleCount).map { at -> snippetFor(at, keyword) }
    }

    fun loadMoreResults() {
        if (visibleCount >= allPositions.size) return
        val keyword = query.trim()
        visibleCount = (visibleCount + 50).coerceAtMost(allPositions.size)
        results = allPositions.take(visibleCount).map { at -> snippetFor(at, keyword) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.reader_find_title)) },
        text = {
            Column {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    label = { Text(stringResource(R.string.reader_find_hint)) },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Search,
                    ),
                    keyboardActions = KeyboardActions(onSearch = { runSearch() }),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (findHistory.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    @OptIn(ExperimentalLayoutApi::class)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        findHistory.forEach { term ->
                            SuggestionChip(
                                onClick = { runSearch(term) },
                                label = { Text(term) },
                                modifier = Modifier.semantics {
                                    contentDescription = context.getString(
                                        R.string.search_history_cd,
                                        term,
                                    )
                                },
                            )
                        }
                    }
                }
                if (results.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (totalHits >= 2000) {
                            stringResource(R.string.reader_find_results_capped, query.trim(), 2000)
                        } else {
                            stringResource(R.string.reader_find_results, query.trim(), totalHits)
                        },
                        style = MaterialTheme.typography.labelLarge,
                    )
                    LazyColumn(modifier = Modifier.heightIn(max = 280.dp)) {
                        itemsIndexed(results) { index, item ->
                            if (index >= results.size - 5) {
                                LaunchedEffect(index, visibleCount, totalHits) {
                                    loadMoreResults()
                                }
                            }
                            Text(
                                text = item.second,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clickable { onJump(item.first) }
                                    .padding(vertical = 10.dp)
                                    .semantics {
                                        contentDescription = context.getString(
                                            R.string.reader_jump_match_cd,
                                            item.second,
                                        )
                                    },
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                            )
                            HorizontalDivider()
                        }
                        if (visibleCount < totalHits) {
                            item {
                                Text(
                                    text = stringResource(R.string.reader_find_loading),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp),
                                )
                            }
                        }
                    }
                } else if (searched) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.reader_find_none, query.trim()),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { runSearch() },
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
            ) {
                Text(stringResource(R.string.reader_search))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
            ) {
                Text(stringResource(R.string.reader_cancel))
            }
        },
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VoiceManagerSheet(
    ttsState: ReaderTtsState,
    ttsSleepMin: Int,
    onTtsSleepMin: (Int) -> Unit,
    ttsRate: Float,
    ttsEnginePackage: String,
    ttsEngines: List<TtsEngineOption>,
    ttsVoiceName: String,
    ttsVoices: List<TtsVoiceOption>,
    currentEngineLabel: String,
    onDismiss: () -> Unit,
    onTtsEngine: (String) -> Unit,
    onTtsVoice: (String) -> Unit,
    onTtsRate: (Float) -> Unit,
    onPreview: () -> Unit,
    onOpenTtsSettings: () -> Unit,
    multiVoiceSection: @Composable () -> Unit,
) {
    val scrollState = rememberScrollState()
    var voiceQuery by remember { mutableStateOf("") }
    var voiceFilter by remember { mutableStateOf(TtsVoiceFilter.ALL) }
    val selectedSuffix = stringResource(R.string.reader_selected_suffix)
    val stateLabel = when (ttsState) {
        ReaderTtsState.Preparing -> stringResource(R.string.reader_voice_state_preparing)
        ReaderTtsState.Ready -> stringResource(R.string.reader_voice_state_ready)
        ReaderTtsState.Speaking -> stringResource(R.string.reader_voice_state_speaking)
        ReaderTtsState.Unavailable -> stringResource(R.string.reader_voice_state_unavailable)
    }
    val engines = ttsEngines.ifEmpty { listOf(TtsEngineCatalog.systemDefaultOption()) }
    val visibleVoices = TtsVoiceCatalog.filter(ttsVoices, voiceQuery, voiceFilter)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 720.dp)
                .verticalScroll(scrollState)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            Text(
                text = stringResource(R.string.reader_voice_manager_title),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = stringResource(R.string.reader_voice_manager_status, stateLabel),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )

            Spacer(Modifier.height(12.dp))
            multiVoiceSection()
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.reader_voice_engine_section),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = currentEngineLabel,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp),
            )
            engines.forEach { engine ->
                val selected = engine.packageName == ttsEnginePackage
                Text(
                    text = if (selected) "● ${engine.label}" else "○ ${engine.label}",
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .clickable { onTtsEngine(engine.packageName) }
                        .padding(vertical = 12.dp)
                        .semantics {
                            contentDescription = engine.label + if (selected) selectedSuffix else ""
                            role = Role.Button
                        },
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Text(
                text = stringResource(R.string.reader_voice_section),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = if (ttsVoiceName.isEmpty()) {
                    stringResource(R.string.reader_voice_default)
                } else {
                    ttsVoices.firstOrNull { it.name == ttsVoiceName }?.label ?: ttsVoiceName
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp),
            )
            Text(
                text = if (ttsVoiceName.isEmpty()) {
                    "● ${stringResource(R.string.reader_voice_default)}"
                } else {
                    "○ ${stringResource(R.string.reader_voice_default)}"
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .clickable { onTtsVoice("") }
                    .padding(vertical = 12.dp),
                style = MaterialTheme.typography.bodyLarge,
                color = if (ttsVoiceName.isEmpty()) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
            )
            OutlinedTextField(
                value = voiceQuery,
                onValueChange = { voiceQuery = it },
                singleLine = true,
                label = { Text(stringResource(R.string.reader_voice_search_hint)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = voiceFilter == TtsVoiceFilter.ALL,
                    onClick = { voiceFilter = TtsVoiceFilter.ALL },
                    label = { Text(stringResource(R.string.reader_voice_filter_all)) },
                    colors = appFilterChipColors(),
                    border = null,
                    shape = CircleShape,
                )
                FilterChip(
                    selected = voiceFilter == TtsVoiceFilter.LOCAL,
                    onClick = { voiceFilter = TtsVoiceFilter.LOCAL },
                    label = { Text(stringResource(R.string.reader_voice_filter_local)) },
                    colors = appFilterChipColors(),
                    border = null,
                    shape = CircleShape,
                )
                FilterChip(
                    selected = voiceFilter == TtsVoiceFilter.NETWORK,
                    onClick = { voiceFilter = TtsVoiceFilter.NETWORK },
                    label = { Text(stringResource(R.string.reader_voice_filter_network)) },
                    colors = appFilterChipColors(),
                    border = null,
                    shape = CircleShape,
                )
            }
            Text(
                text = stringResource(
                    R.string.reader_voice_result_count,
                    visibleVoices.size,
                ),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp),
            )
            if (ttsVoices.isEmpty()) {
                Text(
                    text = stringResource(R.string.reader_voice_empty),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            } else {
                visibleVoices.forEach { voice ->
                    val selected = voice.name == ttsVoiceName
                    Text(
                        text = if (selected) "● ${voice.label}" else "○ ${voice.label}",
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .clickable { onTtsVoice(voice.name) }
                            .padding(vertical = 10.dp)
                            .semantics {
                                contentDescription = voice.label + if (selected) selectedSuffix else ""
                                role = Role.Button
                            },
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (visibleVoices.isEmpty()) {
                    Text(
                        text = stringResource(R.string.reader_voice_search_empty),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 10.dp),
                    )
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Text(
                text = stringResource(R.string.reader_tts_rate_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.reader_tts_rate_label, TtsRate.label(ttsRate)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                val slowerCd = stringResource(R.string.reader_tts_rate_slower_cd)
                val fasterCd = stringResource(R.string.reader_tts_rate_faster_cd)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = { onTtsRate(TtsRate.step(ttsRate, -TtsRate.STEP)) },
                        enabled = ttsRate > TtsRate.MIN,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .semantics {
                                contentDescription = slowerCd
                            },
                    ) {
                        Text(stringResource(R.string.reader_tts_rate_slower))
                    }
                    TextButton(
                        onClick = { onTtsRate(TtsRate.step(ttsRate, TtsRate.STEP)) },
                        enabled = ttsRate < TtsRate.MAX,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .semantics {
                                contentDescription = fasterCd
                            },
                    ) {
                        Text(stringResource(R.string.reader_tts_rate_faster))
                    }
                }
            }
            Slider(
                value = ttsRate,
                onValueChange = onTtsRate,
                valueRange = 0.5f..2f,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
            ) {
                TtsRate.PRESETS.forEach { preset ->
                    val selected = TtsRate.isPresetSelected(ttsRate, preset)
                    TextButton(
                        onClick = { onTtsRate(preset) },
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                    ) {
                        Text(
                            text = TtsRate.label(preset),
                            color = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Text(
                text = stringResource(R.string.reader_tts_sleep_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = if (TtsSleepTimer.isEnabled(ttsSleepMin)) {
                    stringResource(R.string.reader_tts_rate_label, TtsSleepTimer.label(ttsSleepMin))
                } else {
                    stringResource(R.string.reader_tts_sleep_off)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                TtsSleepTimer.PRESETS_MIN.forEach { preset ->
                    val selected = TtsSleepTimer.isPresetSelected(ttsSleepMin, preset)
                    TextButton(
                        onClick = { onTtsSleepMin(preset) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = if (preset <= 0) {
                                stringResource(R.string.reader_tts_sleep_off)
                            } else {
                                TtsSleepTimer.label(preset)
                            },
                            color = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            TextButton(
                onClick = onPreview,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp),
            ) {
                Text(stringResource(R.string.reader_voice_preview))
            }
            TextButton(
                onClick = onOpenTtsSettings,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp),
            ) {
                Text(stringResource(R.string.reader_tts_engine_open_settings))
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun AppearanceDialog(
    selectedTheme: Int,
    fontSize: Int,
    lineHeightMultiplier: Float,
    marginStep: Int,
    fontFamilyId: Int,
    brightness: Float,
    keepScreenOn: Boolean,
    volumePageTurn: Boolean,
    pageTurnStyle: Int,
    paragraphIndent: Boolean,
    autoNight: Boolean,
    customFontName: String,
    autoNightStartHour: Int,
    autoNightEndHour: Int,
    ttsRate: Float,
    ttsEnginePackage: String,
    ttsEngines: List<TtsEngineOption>,
    autoPageTurnSec: Int,
    onDismiss: () -> Unit,
    onTheme: (Int) -> Unit,
    onFontSize: (Int) -> Unit,
    onLineHeightMultiplier: (Float) -> Unit,
    onMarginStep: (Int) -> Unit,
    onFontFamily: (Int) -> Unit,
    onImportFont: () -> Unit,
    onClearCustomFont: () -> Unit,
    onBrightness: (Float) -> Unit,
    onKeepScreenOn: (Boolean) -> Unit,
    onVolumePageTurn: (Boolean) -> Unit,
    onPageTurnStyle: (Int) -> Unit,
    onParagraphIndent: (Boolean) -> Unit,
    onAutoNight: (Boolean) -> Unit,
    onTtsRate: (Float) -> Unit,
    onTtsEngine: (String) -> Unit,
    onOpenTtsSettings: () -> Unit,
    onAutoPageTurnSec: (Int) -> Unit,
) {
    val selectedSuffix = stringResource(R.string.reader_selected_suffix)
    val themeLabels = mapOf(
        ReaderPreferences.THEME_PAPER to stringResource(R.string.reader_theme_paper),
        ReaderPreferences.THEME_WHITE to stringResource(R.string.reader_theme_white),
        ReaderPreferences.THEME_PARCHMENT to stringResource(R.string.reader_theme_parchment),
        ReaderPreferences.THEME_EYE_CARE to stringResource(R.string.reader_theme_eye),
        ReaderPreferences.THEME_GREEN to stringResource(R.string.reader_theme_green),
        ReaderPreferences.THEME_PINK to stringResource(R.string.reader_theme_pink),
        ReaderPreferences.THEME_GRAY to stringResource(R.string.reader_theme_gray),
        ReaderPreferences.THEME_NIGHT to stringResource(R.string.reader_theme_night),
        ReaderPreferences.THEME_SOFT_NIGHT to stringResource(R.string.reader_theme_soft_night),
    )
    val papers = paperThemeOptions()
    val lineHeights = listOf(
        1.4f to stringResource(R.string.reader_line_height_compact),
        1.85f to stringResource(R.string.reader_line_height_standard),
        2.2f to stringResource(R.string.reader_line_height_relaxed),
    )
    val margins = listOf(
        ReaderPreferences.MARGIN_NARROW to (
            stringResource(R.string.reader_margin_narrow) to
                stringResource(R.string.reader_margin_narrow_cd)
            ),
        ReaderPreferences.MARGIN_STANDARD to (
            stringResource(R.string.reader_margin_standard) to
                stringResource(R.string.reader_margin_standard_cd)
            ),
        ReaderPreferences.MARGIN_WIDE to (
            stringResource(R.string.reader_margin_wide) to
                stringResource(R.string.reader_margin_wide_cd)
            ),
    )
    val fonts = listOf(
        ReaderPreferences.FONT_SERIF to (
            stringResource(R.string.reader_font_serif) to
                stringResource(R.string.reader_font_serif_cd)
            ),
        ReaderPreferences.FONT_SANS to (
            stringResource(R.string.reader_font_sans) to
                stringResource(R.string.reader_font_sans_cd)
            ),
        ReaderPreferences.FONT_DEFAULT to (
            stringResource(R.string.reader_font_system) to
                stringResource(R.string.reader_font_system_cd)
            ),
        ReaderPreferences.FONT_CUSTOM to (
            stringResource(R.string.reader_font_custom) to
                stringResource(R.string.reader_font_custom_cd)
            ),
    )
    val followSystem = brightness < 0f
    val brightnessPercent = if (followSystem) {
        -1
    } else {
        (brightness.coerceIn(0.08f, 1f) * 100f).roundToInt()
    }
    val appearanceScroll = rememberScrollState()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.reader_appearance_title)) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 480.dp)
                    .verticalScroll(appearanceScroll),
            ) {
                Text(
                    text = stringResource(R.string.reader_theme_section),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    papers.chunked(3).forEach { row ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            row.forEach { paper ->
                                val label = themeLabels[paper.id].orEmpty()
                                val selected = paper.id == selectedTheme
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onTheme(paper.id) }
                                        .padding(4.dp)
                                        .semantics {
                                            contentDescription =
                                                label + if (selected) selectedSuffix else ""
                                        },
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(40.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(paper.swatch),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = "Aa",
                                            color = paper.ink,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = if (selected) {
                                                FontWeight.Bold
                                            } else {
                                                FontWeight.Normal
                                            },
                                        )
                                    }
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(top = 4.dp),
                                    )
                                }
                            }
                            repeat(3 - row.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                AppearanceToggleRow(
                    label = stringResource(R.string.reader_auto_night),
                    contentDescription = stringResource(R.string.reader_auto_night_cd),
                    checked = autoNight,
                    onCheckedChange = onAutoNight,
                )
                if (autoNight) {
                    Text(
                        text = stringResource(
                            R.string.reader_auto_night_hours,
                            autoNightStartHour,
                            autoNightEndHour,
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 6.dp),
                    )
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.reader_font_family_section),
                    style = MaterialTheme.typography.titleSmall,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(top = 4.dp),
                ) {
                    fonts.forEach { (id, labels) ->
                        val (label, cd) = labels
                        val selected = id == fontFamilyId
                        TextButton(
                            onClick = { onFontFamily(id) },
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .semantics {
                                    contentDescription =
                                        cd + if (selected) selectedSuffix else ""
                                },
                        ) {
                            Text(
                                text = label,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }
                    }
                }
                if (customFontName.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.reader_font_custom_using, customFontName),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                val importFontLabel = stringResource(R.string.reader_font_import)
                val importFontCd = stringResource(R.string.reader_font_import_cd)
                val clearFontLabel = stringResource(R.string.reader_font_clear)
                val clearFontCd = stringResource(R.string.reader_font_clear_cd)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = onImportFont,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .semantics { contentDescription = importFontCd },
                    ) {
                        Text(importFontLabel)
                    }
                    if (customFontName.isNotEmpty()) {
                        TextButton(
                            onClick = onClearCustomFont,
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .semantics { contentDescription = clearFontCd },
                        ) {
                            Text(clearFontLabel)
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.reader_font_size_label, fontSize),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(
                        onClick = { onFontSize((fontSize - 5).coerceAtLeast(14)) },
                        enabled = fontSize > 14,
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                    ) { Text(stringResource(R.string.reader_font_smaller5)) }
                    TextButton(
                        onClick = { onFontSize((fontSize - 1).coerceAtLeast(14)) },
                        enabled = fontSize > 14,
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                    ) { Text(stringResource(R.string.reader_font_smaller)) }
                    TextButton(
                        onClick = { onFontSize((fontSize + 1).coerceAtMost(30)) },
                        enabled = fontSize < 30,
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                    ) { Text(stringResource(R.string.reader_font_larger)) }
                    TextButton(
                        onClick = { onFontSize((fontSize + 5).coerceAtMost(30)) },
                        enabled = fontSize < 30,
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                    ) { Text(stringResource(R.string.reader_font_larger5)) }
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.reader_line_height_label, lineHeightMultiplier),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(
                        onClick = {
                            onLineHeightMultiplier(
                                (lineHeightMultiplier - 0.15f)
                                    .coerceAtLeast(ReaderPreferences.MIN_LINE_HEIGHT),
                            )
                        },
                        enabled = lineHeightMultiplier > ReaderPreferences.MIN_LINE_HEIGHT,
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                    ) { Text(stringResource(R.string.reader_line_height_smaller)) }
                    TextButton(
                        onClick = {
                            onLineHeightMultiplier(
                                (lineHeightMultiplier + 0.15f)
                                    .coerceAtMost(ReaderPreferences.MAX_LINE_HEIGHT),
                            )
                        },
                        enabled = lineHeightMultiplier < ReaderPreferences.MAX_LINE_HEIGHT,
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                    ) { Text(stringResource(R.string.reader_line_height_larger)) }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(top = 4.dp),
                ) {
                    lineHeights.forEach { (preset, label) ->
                        val selected = Math.abs(lineHeightMultiplier - preset) < 0.05f
                        TextButton(
                            onClick = { onLineHeightMultiplier(preset) },
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                        ) {
                            Text(
                                text = label,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }
                    }
                }

                AppearanceToggleRow(
                    label = stringResource(R.string.reader_paragraph_indent),
                    contentDescription = stringResource(R.string.reader_paragraph_indent_cd),
                    checked = paragraphIndent,
                    onCheckedChange = onParagraphIndent,
                )

                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.reader_tts_engine_title),
                    style = MaterialTheme.typography.bodyMedium,
                )
                val engineLabel = ttsEngines.firstOrNull { it.packageName == ttsEnginePackage }?.label
                    ?: TtsEngineCatalog.friendlyLabel(ttsEnginePackage)
                Text(
                    text = stringResource(R.string.reader_tts_engine_label, engineLabel),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                val enginesForUi = ttsEngines.ifEmpty {
                    listOf(TtsEngineCatalog.systemDefaultOption())
                }
                enginesForUi.forEach { engine ->
                    val selected = engine.packageName == ttsEnginePackage
                    Text(
                        text = if (selected) "● ${engine.label}" else "○ ${engine.label}",
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .clickable { onTtsEngine(engine.packageName) }
                            .padding(vertical = 10.dp)
                            .semantics {
                                contentDescription =
                                    engine.label + if (selected) selectedSuffix else ""
                            },
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                    )
                }
                TextButton(
                    onClick = onOpenTtsSettings,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp),
                ) {
                    Text(stringResource(R.string.reader_tts_engine_open_settings))
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.reader_tts_rate_title),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = stringResource(
                        R.string.reader_tts_rate_label,
                        TtsRate.label(ttsRate),
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(top = 4.dp),
                ) {
                    TtsRate.PRESETS.forEach { preset ->
                        val selected = TtsRate.isPresetSelected(ttsRate, preset)
                        val label = TtsRate.label(preset)
                        TextButton(
                            onClick = { onTtsRate(preset) },
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .semantics {
                                    contentDescription =
                                        label + if (selected) selectedSuffix else ""
                                },
                        ) {
                            Text(
                                text = label,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.reader_auto_page_turn_title),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = stringResource(
                        R.string.reader_auto_page_turn_label,
                        AutoPageTurn.label(autoPageTurnSec),
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                val autoPageTurnCdPrefix = stringResource(R.string.reader_auto_page_turn_cd)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .horizontalScroll(rememberScrollState()),
                ) {
                    AutoPageTurn.PRESETS_SEC.forEach { preset ->
                        val selected = AutoPageTurn.isPresetSelected(autoPageTurnSec, preset)
                        val label = AutoPageTurn.label(preset)
                        TextButton(
                            onClick = { onAutoPageTurnSec(preset) },
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .semantics {
                                    contentDescription =
                                        "$autoPageTurnCdPrefix $label" +
                                            if (selected) selectedSuffix else ""
                                },
                        ) {
                            Text(
                                text = label,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.reader_margin_label),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(top = 4.dp),
                ) {
                    margins.forEach { (step, labels) ->
                        val (label, cd) = labels
                        val selected = step == marginStep
                        TextButton(
                            onClick = { onMarginStep(step) },
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .semantics {
                                    contentDescription =
                                        cd + if (selected) selectedSuffix else ""
                                },
                        ) {
                            Text(
                                text = label,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Text(
                    text = if (followSystem) {
                        stringResource(R.string.reader_brightness_title) +
                            " · " + stringResource(R.string.reader_brightness_follow)
                    } else {
                        stringResource(R.string.reader_brightness_value, brightnessPercent)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = stringResource(R.string.reader_brightness_note),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp, bottom = 4.dp),
                )
                Slider(
                    value = if (followSystem) 0.55f else brightness.coerceIn(0.08f, 1f),
                    onValueChange = { onBrightness(it.coerceIn(0.08f, 1f)) },
                    valueRange = 0.08f..1f,
                    modifier = Modifier.fillMaxWidth(),
                )
                TextButton(
                    onClick = { onBrightness(-1f) },
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                ) {
                    Text(stringResource(R.string.reader_brightness_system))
                }

                Spacer(Modifier.height(4.dp))
                AppearanceToggleRow(
                    label = stringResource(R.string.reader_keep_screen_on),
                    contentDescription = stringResource(R.string.reader_keep_screen_on_cd),
                    checked = keepScreenOn,
                    onCheckedChange = onKeepScreenOn,
                )
                AppearanceToggleRow(
                    label = stringResource(R.string.reader_volume_page_turn),
                    contentDescription = stringResource(R.string.reader_volume_page_turn_cd),
                    checked = volumePageTurn,
                    onCheckedChange = onVolumePageTurn,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.reader_page_turn_style_title),
                    style = MaterialTheme.typography.bodyMedium,
                )
                val pageTurnStyles = listOf(
                    ReaderPreferences.PAGE_TURN_STYLE_SIMULATION to (
                        stringResource(R.string.reader_page_turn_style_simulation) to
                            stringResource(R.string.reader_page_turn_style_simulation_cd)
                    ),
                    ReaderPreferences.PAGE_TURN_STYLE_SLIDE to (
                        stringResource(R.string.reader_page_turn_style_slide) to
                            stringResource(R.string.reader_page_turn_style_slide_cd)
                    ),
                    ReaderPreferences.PAGE_TURN_STYLE_COVER to (
                        stringResource(R.string.reader_page_turn_style_cover) to
                            stringResource(R.string.reader_page_turn_style_cover_cd)
                    ),
                    ReaderPreferences.PAGE_TURN_STYLE_NONE to (
                        stringResource(R.string.reader_page_turn_style_none) to
                            stringResource(R.string.reader_page_turn_style_none_cd)
                    ),
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(top = 4.dp),
                ) {
                    pageTurnStyles.forEach { (style, labels) ->
                        val (label, cd) = labels
                        val selected = style == pageTurnStyle
                        TextButton(
                            onClick = { onPageTurnStyle(style) },
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .semantics {
                                    contentDescription =
                                        cd + if (selected) selectedSuffix else ""
                                },
                        ) {
                            Text(
                                text = label,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
            ) {
                Text(stringResource(R.string.reader_close))
            }
        },
    )
}


@Composable
private fun AppearanceToggleRow(
    label: String,
    contentDescription: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 6.dp)
            .semantics {
                this.contentDescription = contentDescription
                role = Role.Button
            },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = if (checked) "开" else "关",
            style = MaterialTheme.typography.labelLarge,
            color = if (checked) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
    }
}


private fun formatTime(): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

private fun annotateParagraphIndents(
    source: AnnotatedString,
    displayedPlain: String,
    enabled: Boolean,
    indentFirstParagraph: Boolean,
    fontSizeSp: Int,
): AnnotatedString {
    if (!enabled) return source
    val ranges = PageIndex.paragraphIndentRanges(displayedPlain, indentFirstParagraph)
    if (ranges.isEmpty()) return source
    return buildAnnotatedString {
        append(source)
        for (range in ranges) {
            addStyle(
                ParagraphStyle(
                    textIndent = TextIndent(
                        firstLine = (fontSizeSp * range.missingEm).sp,
                        restLine = 0.sp,
                    ),
                ),
                range.start,
                range.endExclusive,
            )
        }
    }
}

private fun measureFittedRawEnd(
    text: String,
    rawStart: Int,
    textMeasurer: TextMeasurer,
    style: TextStyle,
    widthPx: Int,
    heightPx: Int,
    paragraphIndent: Boolean,
    fontSizeSp: Int,
    charsPerPage: Int,
): Int {
    val length = text.length
    if (rawStart >= length) return length
    val sampleChars = maxOf(PageIndex.APPROX_MEASURE_SAMPLE_CHARS, charsPerPage * 3)
    val sampleEnd = (rawStart + sampleChars).coerceAtMost(length)
    val rawSample = text.substring(rawStart, sampleEnd)
    val mapping = PageIndex.unwrapHardLineBreaksWithRawOffsets(rawSample)
    if (mapping.text.isEmpty()) {
        return sampleEnd.coerceAtLeast(rawStart + 1).coerceAtMost(length)
    }
    val measuredText = annotateParagraphIndents(
        source = AnnotatedString(mapping.text),
        displayedPlain = mapping.text,
        enabled = paragraphIndent,
        indentFirstParagraph = PageIndex.shouldApplyParagraphIndent(text, rawStart),
        fontSizeSp = fontSizeSp,
    )
    val layout = textMeasurer.measure(
        text = measuredText,
        style = style,
        constraints = Constraints(maxWidth = widthPx.coerceAtLeast(1)),
    )
    val lineCount = layout.lineCount
    if (lineCount <= 0) {
        return sampleEnd.coerceAtLeast(rawStart + 1).coerceAtMost(length)
    }
    val tops = FloatArray(lineCount)
    val bottoms = FloatArray(lineCount)
    val chars = IntArray(lineCount)
    for (i in 0 until lineCount) {
        tops[i] = layout.getLineTop(i)
        bottoms[i] = layout.getLineBottom(i)
        chars[i] = layout.getLineStart(i)
    }
    val unwrappedFit = PageIndex.charsPerPageFromMeasuredLines(
        tops,
        bottoms,
        chars,
        mapping.text.length,
        heightPx.toFloat(),
    )
    val rawSpan = PageIndex.rawCharsSpanningUnwrapped(rawSample, unwrappedFit)
    return (rawStart + rawSpan.coerceAtLeast(1)).coerceAtMost(length)
}

private fun measurePreviousRawStart(
    text: String,
    currentStart: Int,
    textMeasurer: TextMeasurer,
    style: TextStyle,
    widthPx: Int,
    heightPx: Int,
    paragraphIndent: Boolean,
    fontSizeSp: Int,
): Int {
    if (currentStart <= 0) return 0
    val origin = (currentStart - PageIndex.APPROX_MEASURE_SAMPLE_CHARS).coerceAtLeast(0)
    val rawSample = text.substring(origin, currentStart)
    val mapping = PageIndex.unwrapHardLineBreaksWithRawOffsets(rawSample)
    if (mapping.text.isEmpty()) return origin
    val measuredText = annotateParagraphIndents(
        source = AnnotatedString(mapping.text),
        displayedPlain = mapping.text,
        enabled = paragraphIndent,
        indentFirstParagraph = PageIndex.shouldApplyParagraphIndent(text, origin),
        fontSizeSp = fontSizeSp,
    )
    val layout = textMeasurer.measure(
        text = measuredText,
        style = style,
        constraints = Constraints(maxWidth = widthPx.coerceAtLeast(1)),
    )
    val lineCount = layout.lineCount
    if (lineCount <= 0) return origin
    val tops = FloatArray(lineCount)
    val bottoms = FloatArray(lineCount)
    val chars = IntArray(lineCount)
    for (i in 0 until lineCount) {
        tops[i] = layout.getLineTop(i)
        bottoms[i] = layout.getLineBottom(i)
        chars[i] = layout.getLineStart(i)
    }
    val displayStart = PageIndex.lastPageStartFromMeasuredLines(
        tops,
        bottoms,
        chars,
        heightPx.toFloat(),
    )
    return (origin + mapping.rawOffset(displayStart)).coerceIn(0, currentStart)
}

/**
 * Overlaps a book-absolute TTS highlight range with the current page slice and
 * paints a soft background behind the spoken paragraph.
 */
private fun ttsFollowHighlightAnnotated(
    displayBody: String,
    mapping: PageIndex.UnwrappedTextMapping,
    pageStartOffset: Int,
    highlight: IntRange?,
    highlightColor: Color,
): AnnotatedString {
    val raw = TtsFollowHighlight.overlapInPage(
        pageStartOffset = pageStartOffset,
        pageLength = mapping.rawOffset(Int.MAX_VALUE),
        highlight = highlight,
    ) ?: return AnnotatedString(displayBody)
    val start = mapping.displayOffset(raw.first).coerceAtMost(displayBody.length)
    val end = mapping.displayOffset(raw.last + 1).coerceIn(start, displayBody.length)
    return buildAnnotatedString {
        append(displayBody)
        addStyle(
            SpanStyle(background = highlightColor),
            start,
            end,
        )
    }
}

private fun applyBrightness(activity: ComponentActivity, brightness: Float) {
    val attrs = activity.window.attributes
    attrs.screenBrightness = brightness
    activity.window.attributes = attrs
}
