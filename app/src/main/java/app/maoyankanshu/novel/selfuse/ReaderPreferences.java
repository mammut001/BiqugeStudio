package app.maoyankanshu.novel.selfuse;

import android.content.Context;
import android.content.SharedPreferences;

import app.maoyankanshu.novel.selfuse.ui.reader.TtsVoicePlan;

/** Device-local reader preferences. */
public final class ReaderPreferences {
    private static final String PREFS = "reader_preferences";
    private static final String FONT = "font_size";
    private static final String LINE_HEIGHT = "line_height_multiplier";
    private static final String NIGHT = "night_mode";
    private static final String THEME = "reader_theme";
    private static final String BRIGHTNESS = "reader_brightness";
    private static final String TTS_RATE = "tts_rate";
    /** TTS engine package; empty = system default. */
    private static final String TTS_ENGINE = "tts_engine_package";
    /** TTS voice name; empty = engine-selected voice. */
    private static final String TTS_VOICE = "tts_voice_name";
    /** Multi-voice read-aloud switch. Absent key → off (one voice, as before). */
    private static final String TTS_MULTI_VOICE = "tts_multi_voice";
    /** Per-role voice name; the role key is appended. */
    private static final String TTS_ROLE_VOICE_PREFIX = "tts_role_voice_";
    /** Per-role pitch; the role key is appended. */
    private static final String TTS_ROLE_PITCH_PREFIX = "tts_role_pitch_";
    /** Body margin step: 0 narrow / 1 standard / 2 wide. Absent key → standard. */
    private static final String MARGIN = "reader_margin";
    private static final String FONT_FAMILY = "reader_font_family";
    private static final String KEEP_SCREEN_ON = "reader_keep_screen_on";
    private static final String VOLUME_PAGE_TURN = "reader_volume_page_turn";
    private static final String PAGE_TURN_ANIMATION = "reader_page_turn_animation";
    private static final String PAGE_TURN_STYLE = "reader_page_turn_style";
    private static final String PARAGRAPH_INDENT = "reader_paragraph_indent";
    private static final String AUTO_NIGHT = "reader_auto_night";
    private static final String THEME_DAY = "reader_theme_day";
    private static final String THEME_NIGHT_VARIANT = "reader_theme_night_variant";
    private static final String AUTO_NIGHT_START = "reader_auto_night_start";
    private static final String AUTO_NIGHT_END = "reader_auto_night_end";
    private static final String CUSTOM_FONT_NAME = "reader_custom_font_name";
    /** Auto page-turn interval in seconds; 0 = off. */
    private static final String AUTO_PAGE_TURN_SEC = "reader_auto_page_turn_sec";
    /** TTS sleep timer in minutes; 0 = off. Persisted, so it survives app restarts. */
    private static final String TTS_SLEEP_MIN = "reader_tts_sleep_min";
    /** Recent search terms (local shelf + wikisource), newest first, capped. */
    private static final String SEARCH_HISTORY = "search_history_terms";

    // ── Themes (stable ints — never reorder existing values) ───────────────
    public static final int THEME_PAPER = 0;
    public static final int THEME_NIGHT = 1;
    public static final int THEME_EYE_CARE = 2;
    public static final int THEME_WHITE = 3;
    public static final int THEME_GREEN = 4;
    public static final int THEME_PINK = 5;
    public static final int THEME_GRAY = 6;
    public static final int THEME_PARCHMENT = 7;
    public static final int THEME_SOFT_NIGHT = 8;
    public static final int THEME_MIN = THEME_PAPER;
    public static final int THEME_MAX = THEME_SOFT_NIGHT;

    public static final int MARGIN_NARROW = 0;
    public static final int MARGIN_STANDARD = 1;
    public static final int MARGIN_WIDE = 2;

    public static final int PAGE_TURN_STYLE_SIMULATION = 0;
    public static final int PAGE_TURN_STYLE_SLIDE = 1;
    public static final int PAGE_TURN_STYLE_COVER = 2;
    public static final int PAGE_TURN_STYLE_NONE = 3;
    public static final int PAGE_TURN_STYLE_MIN = PAGE_TURN_STYLE_SIMULATION;
    public static final int PAGE_TURN_STYLE_MAX = PAGE_TURN_STYLE_NONE;

    public static final int FONT_SERIF = 0;
    public static final int FONT_SANS = 1;
    public static final int FONT_DEFAULT = 2;
    /** User-imported TTF/OTF under app files/fonts/. */
    public static final int FONT_CUSTOM = 3;

    public static final float DEFAULT_LINE_HEIGHT = 1.85f;
    public static final float MIN_LINE_HEIGHT = 1.2f;
    public static final float MAX_LINE_HEIGHT = 2.6f;

    public static final int DEFAULT_AUTO_NIGHT_START_HOUR = 19;
    public static final int DEFAULT_AUTO_NIGHT_END_HOUR = 7;

    private final SharedPreferences prefs;

    public ReaderPreferences(SharedPreferences prefs) {
        this.prefs = prefs;
    }

    private ReaderPreferences(Context context) {
        this(context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE));
    }

    public static ReaderPreferences get(Context context) {
        return new ReaderPreferences(context);
    }

    public static ReaderPreferences get(SharedPreferences prefs) {
        return new ReaderPreferences(prefs);
    }

    public int fontSize() {
        // Clamp on read as well as write so stale/legacy/corrupt preferences never feed the
        // Compose reader an unsupported value before the user touches the controls again.
        return Math.max(14, Math.min(30, prefs.getInt(FONT, 18)));
    }

    public void setFontSize(int size) {
        prefs.edit().putInt(FONT, Math.max(14, Math.min(30, size))).apply();
    }

    public float lineHeightMultiplier() {
        float val = prefs.getFloat(LINE_HEIGHT, DEFAULT_LINE_HEIGHT);
        if (!Float.isFinite(val)) {
            return DEFAULT_LINE_HEIGHT;
        }
        return Math.max(MIN_LINE_HEIGHT, Math.min(MAX_LINE_HEIGHT, val));
    }

    public void setLineHeightMultiplier(float multiplier) {
        if (!Float.isFinite(multiplier)) {
            prefs.edit().putFloat(LINE_HEIGHT, DEFAULT_LINE_HEIGHT).apply();
            return;
        }
        float clamped = Math.max(MIN_LINE_HEIGHT, Math.min(MAX_LINE_HEIGHT, multiplier));
        prefs.edit().putFloat(LINE_HEIGHT, clamped).apply();
    }

    public boolean nightMode() {
        return prefs.getBoolean(NIGHT, false);
    }

    public void setNightMode(boolean enabled) {
        setTheme(enabled ? THEME_NIGHT : THEME_PAPER);
    }

    public int theme() {
        if (!prefs.contains(THEME)) return nightMode() ? THEME_NIGHT : THEME_PAPER;
        int raw = prefs.getInt(THEME, THEME_PAPER);
        return Math.max(THEME_MIN, Math.min(THEME_MAX, raw));
    }

    public void setTheme(int value) {
        int theme = Math.max(THEME_MIN, Math.min(THEME_MAX, value));
        boolean isNight = theme == THEME_NIGHT || theme == THEME_SOFT_NIGHT;
        prefs.edit().putInt(THEME, theme).putBoolean(NIGHT, isNight).apply();
    }

    /** -1 uses the system default; otherwise Android expects a value in 0..1. */
    public float brightness() {
        float value = prefs.getFloat(BRIGHTNESS, -1f);
        if (!Float.isFinite(value)) return -1f;
        return value < 0 ? -1f : Math.max(.08f, Math.min(1f, value));
    }

    public void setBrightness(float value) {
        float safe = !Float.isFinite(value) || value < 0
                ? -1f
                : Math.max(.08f, Math.min(1f, value));
        prefs.edit().putFloat(BRIGHTNESS, safe).apply();
    }

    public float ttsRate() {
        float rate = prefs.getFloat(TTS_RATE, 1f);
        if (!Float.isFinite(rate)) return 1f;
        return Math.max(.5f, Math.min(2f, rate));
    }

    public void setTtsRate(float rate) {
        float safe = Float.isFinite(rate) ? Math.max(.5f, Math.min(2f, rate)) : 1f;
        prefs.edit().putFloat(TTS_RATE, safe).apply();
    }

    /**
     * Preferred TTS engine package name.
     * Empty string = system default (do not pin a package).
     */
    public String ttsEnginePackage() {
        String raw = prefs.getString(TTS_ENGINE, "");
        return raw == null ? "" : raw.trim();
    }

    public void setTtsEnginePackage(String packageName) {
        String pkg = packageName == null ? "" : packageName.trim();
        prefs.edit().putString(TTS_ENGINE, pkg).apply();
    }

    /** Preferred Android TTS Voice.name; empty lets the engine choose. */
    public String ttsVoiceName() {
        String raw = prefs.getString(TTS_VOICE, "");
        return raw == null ? "" : raw.trim();
    }

    public void setTtsVoiceName(String voiceName) {
        String name = voiceName == null ? "" : voiceName.trim();
        prefs.edit().putString(TTS_VOICE, name).apply();
    }

    /** Read dialogue in separate voices during read-aloud. Default false. */
    public boolean ttsMultiVoice() {
        return prefs.getBoolean(TTS_MULTI_VOICE, false);
    }

    public void setTtsMultiVoice(boolean enabled) {
        prefs.edit().putBoolean(TTS_MULTI_VOICE, enabled).apply();
    }

    /**
     * Android TTS Voice.name for a role ("male" / "female" / "dialogue");
     * empty = the narrator's voice.
     */
    public String ttsRoleVoiceName(String roleKey) {
        if (roleKey == null || roleKey.isEmpty()) return "";
        String raw = prefs.getString(TTS_ROLE_VOICE_PREFIX + roleKey, "");
        return raw == null ? "" : raw.trim();
    }

    public void setTtsRoleVoiceName(String roleKey, String voiceName) {
        if (roleKey == null || roleKey.isEmpty()) return;
        String name = voiceName == null ? "" : voiceName.trim();
        prefs.edit().putString(TTS_ROLE_VOICE_PREFIX + roleKey, name).apply();
    }

    /** Pitch for a role, clamped 0.6…1.6; [fallback] when never set or unreadable. */
    public float ttsRolePitch(String roleKey, float fallback) {
        float value = fallback;
        if (roleKey != null && !roleKey.isEmpty()) {
            value = prefs.getFloat(TTS_ROLE_PITCH_PREFIX + roleKey, fallback);
        }
        if (!Float.isFinite(value)) value = fallback;
        if (!Float.isFinite(value)) value = 1f;
        return clampRolePitch(value);
    }

    /** A non-finite pitch forgets the stored value, so reads return the caller's fallback. */
    public void setTtsRolePitch(String roleKey, float pitch) {
        if (roleKey == null || roleKey.isEmpty()) return;
        String key = TTS_ROLE_PITCH_PREFIX + roleKey;
        if (!Float.isFinite(pitch)) {
            prefs.edit().remove(key).apply();
            return;
        }
        prefs.edit().putFloat(key, clampRolePitch(pitch)).apply();
    }

    private static float clampRolePitch(float pitch) {
        return Math.max(TtsVoicePlan.MIN_PITCH, Math.min(TtsVoicePlan.MAX_PITCH, pitch));
    }

    /**
     * Seconds between automatic page turns while reading (0 = off).
     * Replaces legacy continuous pixel auto-scroll with Kindle-style timed paging.
     */
    public int autoPageTurnSec() {
        if (!prefs.contains(AUTO_PAGE_TURN_SEC)) return 0;
        return Math.max(0, Math.min(300, prefs.getInt(AUTO_PAGE_TURN_SEC, 0)));
    }

    public void setAutoPageTurnSec(int seconds) {
        prefs.edit().putInt(AUTO_PAGE_TURN_SEC, Math.max(0, Math.min(300, seconds))).apply();
    }

    /**
     * TTS sleep timer in minutes (0 = off), clamped 0…180. Persisted across launches;
     * the reader sets it back to off once the timer fires.
     */
    public int ttsSleepMin() {
        if (!prefs.contains(TTS_SLEEP_MIN)) return 0;
        return Math.max(0, Math.min(180, prefs.getInt(TTS_SLEEP_MIN, 0)));
    }

    public void setTtsSleepMin(int minutes) {
        prefs.edit().putInt(TTS_SLEEP_MIN, Math.max(0, Math.min(180, minutes))).apply();
    }

    /** Max retained search terms. */
    public static final int SEARCH_HISTORY_MAX = 8;

    /**
     * Recent search terms, newest first. Plain newline-joined storage; terms are
     * single-line UI input trimmed to 60 chars.
     */
    public java.util.List<String> searchHistory() {
        String raw = prefs.getString(SEARCH_HISTORY, "");
        java.util.List<String> out = new java.util.ArrayList<>();
        if (raw == null || raw.isEmpty()) return out;
        for (String row : raw.split("\n", -1)) {
            String term = row == null ? "" : row.trim();
            if (!term.isEmpty()) out.add(term);
        }
        return out;
    }

    /** Record a term as most-recent; dedupe case-insensitively, cap at [SEARCH_HISTORY_MAX]. */
    public void pushSearchHistory(String term) {
        String clean = term == null ? "" : term.trim().replaceAll("[\r\n\t]+", " ");
        if (clean.length() > 60) clean = clean.substring(0, 60).trim();
        if (clean.isEmpty()) return;
        java.util.List<String> kept = new java.util.ArrayList<>(SEARCH_HISTORY_MAX);
        kept.add(clean);
        for (String old : searchHistory()) {
            if (kept.size() >= SEARCH_HISTORY_MAX) break;
            if (old.equalsIgnoreCase(clean)) continue;
            kept.add(old);
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < kept.size(); i++) {
            if (i > 0) sb.append('\n');
            sb.append(kept.get(i));
        }
        prefs.edit().putString(SEARCH_HISTORY, sb.toString()).apply();
    }

    public void clearSearchHistory() {
        prefs.edit().remove(SEARCH_HISTORY).apply();
    }

    /** Max retained per-book find terms. */
    public static final int FIND_HISTORY_MAX = 8;

    private static String findHistoryKey(String bookId) {
        return "find_history_" + (bookId == null ? "" : bookId);
    }

    /**
     * Recent in-book find terms for one book, newest first. Same shape as
     * [searchHistory] but keyed per book so histories do not leak across books.
     */
    public java.util.List<String> findHistory(String bookId) {
        if (bookId == null || bookId.isEmpty()) return new java.util.ArrayList<>();
        String raw = prefs.getString(findHistoryKey(bookId), "");
        java.util.List<String> out = new java.util.ArrayList<>();
        if (raw == null || raw.isEmpty()) return out;
        for (String row : raw.split("\n", -1)) {
            String term = row == null ? "" : row.trim();
            if (!term.isEmpty()) out.add(term);
        }
        return out;
    }

    /** Record a find term as most-recent for one book; dedupe case-insensitively, cap. */
    public void pushFindHistory(String bookId, String term) {
        if (bookId == null || bookId.isEmpty()) return;
        String clean = term == null ? "" : term.trim().replaceAll("[\r\n\t]+", " ");
        if (clean.length() > 60) clean = clean.substring(0, 60).trim();
        if (clean.isEmpty()) return;
        java.util.List<String> kept = new java.util.ArrayList<>(FIND_HISTORY_MAX);
        kept.add(clean);
        for (String old : findHistory(bookId)) {
            if (kept.size() >= FIND_HISTORY_MAX) break;
            if (old.equalsIgnoreCase(clean)) continue;
            kept.add(old);
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < kept.size(); i++) {
            if (i > 0) sb.append('\n');
            sb.append(kept.get(i));
        }
        prefs.edit().putString(findHistoryKey(bookId), sb.toString()).apply();
    }

    public void clearFindHistory(String bookId) {
        if (bookId == null || bookId.isEmpty()) return;
        prefs.edit().remove(findHistoryKey(bookId)).apply();
    }

    /** Max retained in-app browser recent URLs. */
    public static final int BROWSER_HISTORY_MAX = 8;

    private static final String BROWSER_HISTORY = "browser_history_urls";

    /**
     * Recent in-app browser URLs, newest first. Only normalized HTTPS page URLs
     * are recorded (never raw address-bar input), capped at [BROWSER_HISTORY_MAX].
     */
    public java.util.List<String> browserHistory() {
        String raw = prefs.getString(BROWSER_HISTORY, "");
        java.util.List<String> out = new java.util.ArrayList<>();
        if (raw == null || raw.isEmpty()) return out;
        for (String row : raw.split("\n", -1)) {
            String url = row == null ? "" : row.trim();
            if (!url.isEmpty()) out.add(url);
        }
        return out;
    }

    /** Record a browser URL as most-recent; exact-dedupe, cap at [BROWSER_HISTORY_MAX]. */
    public void pushBrowserHistory(String url) {
        String clean = url == null ? "" : url.trim();
        if (clean.isEmpty()) return;
        java.util.List<String> kept = new java.util.ArrayList<>(BROWSER_HISTORY_MAX);
        kept.add(clean);
        for (String old : browserHistory()) {
            if (kept.size() >= BROWSER_HISTORY_MAX) break;
            if (old.equals(clean)) continue;
            kept.add(old);
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < kept.size(); i++) {
            if (i > 0) sb.append('\n');
            sb.append(kept.get(i));
        }
        prefs.edit().putString(BROWSER_HISTORY, sb.toString()).apply();
    }

    public void clearBrowserHistory() {
        prefs.edit().remove(BROWSER_HISTORY).apply();
    }

    /** Remove one URL from browser history; no-op when absent. */
    public void removeBrowserHistory(String url) {
        String clean = url == null ? "" : url.trim();
        if (clean.isEmpty()) return;
        java.util.List<String> kept = new java.util.ArrayList<>();
        for (String old : browserHistory()) {
            if (old.equals(clean)) continue;
            kept.add(old);
        }
        if (kept.size() == browserHistory().size()) return;
        if (kept.isEmpty()) {
            prefs.edit().remove(BROWSER_HISTORY).apply();
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < kept.size(); i++) {
            if (i > 0) sb.append('\n');
            sb.append(kept.get(i));
        }
        prefs.edit().putString(BROWSER_HISTORY, sb.toString()).apply();
    }

    /**
     * Body margin step for the paginated reader.
     * Missing key → {@link #MARGIN_STANDARD} so prior installs keep the historical pad.
     */
    public int margin() {
        if (!prefs.contains(MARGIN)) return MARGIN_STANDARD;
        return Math.max(MARGIN_NARROW, Math.min(MARGIN_WIDE, prefs.getInt(MARGIN, MARGIN_STANDARD)));
    }

    public void setMargin(int value) {
        int step = Math.max(MARGIN_NARROW, Math.min(MARGIN_WIDE, value));
        prefs.edit().putInt(MARGIN, step).apply();
    }

    /** Body typeface: serif / sans / system / custom. */
    public int fontFamily() {
        if (!prefs.contains(FONT_FAMILY)) return FONT_SERIF;
        return Math.max(FONT_SERIF, Math.min(FONT_CUSTOM, prefs.getInt(FONT_FAMILY, FONT_SERIF)));
    }

    public void setFontFamily(int value) {
        int id = Math.max(FONT_SERIF, Math.min(FONT_CUSTOM, value));
        prefs.edit().putInt(FONT_FAMILY, id).apply();
    }

    /** Keep the screen awake while the Compose reader is open. Default true. */
    public boolean keepScreenOn() {
        return prefs.getBoolean(KEEP_SCREEN_ON, true);
    }

    public void setKeepScreenOn(boolean enabled) {
        prefs.edit().putBoolean(KEEP_SCREEN_ON, enabled).apply();
    }

    /** Volume keys turn pages in the Compose reader. Default true (common CN reader UX). */
    public boolean volumePageTurn() {
        return prefs.getBoolean(VOLUME_PAGE_TURN, true);
    }

    public void setVolumePageTurn(boolean enabled) {
        prefs.edit().putBoolean(VOLUME_PAGE_TURN, enabled).apply();
    }

    /**
     * Left/right page-turn style: SIMULATION (3D) / SLIDE / COVER / NONE.
     * Backwards-compatible with {@link #pageTurnAnimation()}:
     * when absent, falls back to NONE if animation was disabled, else SIMULATION.
     */
    public int pageTurnStyle() {
        if (prefs.contains(PAGE_TURN_STYLE)) {
            int raw = prefs.getInt(PAGE_TURN_STYLE, PAGE_TURN_STYLE_SIMULATION);
            return Math.max(PAGE_TURN_STYLE_MIN, Math.min(PAGE_TURN_STYLE_MAX, raw));
        }
        return pageTurnAnimation() ? PAGE_TURN_STYLE_SIMULATION : PAGE_TURN_STYLE_NONE;
    }

    public void setPageTurnStyle(int style) {
        int safe = Math.max(PAGE_TURN_STYLE_MIN, Math.min(PAGE_TURN_STYLE_MAX, style));
        boolean animated = safe != PAGE_TURN_STYLE_NONE;
        prefs.edit()
                .putInt(PAGE_TURN_STYLE, safe)
                .putBoolean(PAGE_TURN_ANIMATION, animated)
                .apply();
    }

    /** Left/right page-turn animation enabled. Default true. */
    public boolean pageTurnAnimation() {
        if (prefs.contains(PAGE_TURN_STYLE)) {
            return prefs.getInt(PAGE_TURN_STYLE, PAGE_TURN_STYLE_SIMULATION) != PAGE_TURN_STYLE_NONE;
        }
        return prefs.getBoolean(PAGE_TURN_ANIMATION, true);
    }

    public void setPageTurnAnimation(boolean enabled) {
        if (!enabled) {
            prefs.edit()
                    .putBoolean(PAGE_TURN_ANIMATION, false)
                    .putInt(PAGE_TURN_STYLE, PAGE_TURN_STYLE_NONE)
                    .apply();
        } else {
            int style = prefs.getInt(PAGE_TURN_STYLE, PAGE_TURN_STYLE_SIMULATION);
            if (style == PAGE_TURN_STYLE_NONE) {
                style = PAGE_TURN_STYLE_SIMULATION;
            }
            prefs.edit()
                    .putBoolean(PAGE_TURN_ANIMATION, true)
                    .putInt(PAGE_TURN_STYLE, style)
                    .apply();
        }
    }

    /** First-line fullwidth indent for paragraphs. Default true (common CN novel layout). */
    public boolean paragraphIndent() {
        return prefs.getBoolean(PARAGRAPH_INDENT, true);
    }

    public void setParagraphIndent(boolean enabled) {
        prefs.edit().putBoolean(PARAGRAPH_INDENT, enabled).apply();
    }

    /** Auto switch to night paper in the evening. Default false. */
    public boolean autoNight() {
        return prefs.getBoolean(AUTO_NIGHT, false);
    }

    public void setAutoNight(boolean enabled) {
        prefs.edit().putBoolean(AUTO_NIGHT, enabled).apply();
    }

    /** Daytime paper while auto-night is on (defaults to current non-night theme). */
    public int dayTheme() {
        if (!prefs.contains(THEME_DAY)) {
            int t = theme();
            return isNightTheme(t) ? THEME_PAPER : t;
        }
        return Math.max(THEME_MIN, Math.min(THEME_MAX, prefs.getInt(THEME_DAY, THEME_PAPER)));
    }

    public void setDayTheme(int value) {
        int theme = Math.max(THEME_MIN, Math.min(THEME_MAX, value));
        prefs.edit().putInt(THEME_DAY, theme).apply();
    }

    /** Night paper while auto-night is on: NIGHT or SOFT_NIGHT. */
    public int nightThemeVariant() {
        if (!prefs.contains(THEME_NIGHT_VARIANT)) return THEME_NIGHT;
        int raw = prefs.getInt(THEME_NIGHT_VARIANT, THEME_NIGHT);
        return raw == THEME_SOFT_NIGHT ? THEME_SOFT_NIGHT : THEME_NIGHT;
    }

    public void setNightThemeVariant(int value) {
        int theme = value == THEME_SOFT_NIGHT ? THEME_SOFT_NIGHT : THEME_NIGHT;
        prefs.edit().putInt(THEME_NIGHT_VARIANT, theme).apply();
    }

    public int autoNightStartHour() {
        return Math.max(0, Math.min(23, prefs.getInt(AUTO_NIGHT_START, DEFAULT_AUTO_NIGHT_START_HOUR)));
    }

    public void setAutoNightStartHour(int hour) {
        prefs.edit().putInt(AUTO_NIGHT_START, Math.max(0, Math.min(23, hour))).apply();
    }

    public int autoNightEndHour() {
        return Math.max(0, Math.min(23, prefs.getInt(AUTO_NIGHT_END, DEFAULT_AUTO_NIGHT_END_HOUR)));
    }

    public void setAutoNightEndHour(int hour) {
        prefs.edit().putInt(AUTO_NIGHT_END, Math.max(0, Math.min(23, hour))).apply();
    }

    /**
     * Display name of the imported custom font file under files/fonts/, or empty.
     * Does not validate that the file still exists.
     */
    public String customFontName() {
        String name = prefs.getString(CUSTOM_FONT_NAME, "");
        return name == null ? "" : name;
    }

    public void setCustomFontName(String name) {
        String clean = name == null ? "" : name.trim();
        prefs.edit().putString(CUSTOM_FONT_NAME, clean).apply();
    }

    public void clearCustomFont() {
        prefs.edit().remove(CUSTOM_FONT_NAME).apply();
        if (fontFamily() == FONT_CUSTOM) {
            setFontFamily(FONT_SERIF);
        }
    }

    public static boolean isNightTheme(int theme) {
        return theme == THEME_NIGHT || theme == THEME_SOFT_NIGHT;
    }
}
