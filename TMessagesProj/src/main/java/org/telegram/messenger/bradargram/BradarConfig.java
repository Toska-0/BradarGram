package org.telegram.messenger.bradargram;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.BuildVars;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.SharedConfig;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Persistent configuration store, Ghost Mode presets, and local anti-delete / edit history store for BradarGram.
 */
public final class BradarConfig {

    public static final String MOD_NAME = "BradarGram";
    public static final String MOD_VERSION = "0.2.5 beta build";
    public static final String MOD_VERSION_TAG = "v0.2.5-beta";
    public static final String GITHUB_REPO = "Toska-0/BradarGram";

    public static final int ACCENT_TELEGRAM = -1;
    public static final int ACCENT_EMERALD = 0;
    public static final int ACCENT_OCEAN = 1;
    public static final int ACCENT_AMETHYST = 2;
    public static final int ACCENT_CORAL = 3;
    public static final int ACCENT_GOLD = 4;

    public static final int UPDATE_CHANNEL_BETA = 0;
    public static final int UPDATE_CHANNEL_STABLE = 1;
    private static final String PREFS_NAME = "bradargram_config";
    private static final String DELETED_PREFS_NAME = "bradargram_deleted";

    public static final int FONT_STYLE_DEFAULT = 0;
    public static final int FONT_STYLE_SYSTEM = 1;
    public static final int FONT_STYLE_SERIF = 2;
    public static final int FONT_STYLE_MONO = 3;

    public static final int DOUBLE_TAP_REACTION = 0;
    public static final int DOUBLE_TAP_REPLY = 1;
    public static final int DOUBLE_TAP_FORWARD = 2;
    public static final int DOUBLE_TAP_COPY = 3;
    public static final int DOUBLE_TAP_NONE = 4;

    public static final int NAV_BAR_STYLE_PILL = 0;
    public static final int NAV_BAR_STYLE_CLASSIC = 1;

    public static final int BORDER_SHAPE_AUTO = 0;
    public static final int BORDER_SHAPE_CIRCLE = 1;
    public static final int BORDER_SHAPE_ROUNDED_SQUARE = 2;
    public static final int BORDER_SHAPE_SQUARE = 3;

    public static final int BORDER_STYLE_SOLID = 0;
    public static final int BORDER_STYLE_GRADIENT = 1;
    public static final int BORDER_STYLE_DASHED = 2;
    public static final int BORDER_STYLE_DOUBLE = 3;

    public static final int BORDER_COLOR_ACCENT = 0;
    public static final int BORDER_COLOR_EMERALD = 1;
    public static final int BORDER_COLOR_OCEAN = 2;
    public static final int BORDER_COLOR_AMETHYST = 3;
    public static final int BORDER_COLOR_CORAL = 4;
    public static final int BORDER_COLOR_GOLD = 5;
    public static final int BORDER_COLOR_CONTRAST = 6;

    private static volatile boolean loaded = false;

    // Account / Status
    public static boolean modAccountConnected = true;
    public static boolean showModBadge = true;

    // Appearance (Оформление)
    public static boolean hideStoriesInDialogs = false;
    public static boolean showExactNumbers = false;
    public static boolean showTimeWithSeconds = false;
    public static boolean compactChatList = false;
    public static boolean disableBlur = false;
    public static boolean hideFloatingButtonInDialogs = false;
    public static boolean hideSponsoredMessages = false;
    public static int bubbleRadiusOverride = -1; // -1 = Telegram default, 0..18 dp
    public static int navBarStyle = NAV_BAR_STYLE_PILL;
    public static boolean useMaterial3Player = true;
    public static int m3BgStyle = 1; // 0 = Material You, 1 = Live Mesh, 2 = Blur Art, 3 = AMOLED
    public static int m3CoverRadiusMode = 0; // 0 = 28dp M3, 1 = 16dp Soft, 2 = Vinyl circle
    public static boolean m3SquigglySeekbar = true;
    public static boolean m3CarouselGestures = true;
    public static boolean m3SwipeToDismiss = true;
    public static boolean m3Haptics = true;
    public static boolean m3ShowLyricsButton = true;
    public static boolean m3FadeOnPause = true;
    public static int m3EqPreset = 0; // 0=Normal, 1=Bass, 2=Vocal, 3=Rock, 4=Electro, 5=Custom
    public static int m3EqBassBoost = 0; // 0..1000
    public static String m3EqBands = "0,0,0,0,0";

    // Avatars (Аватарки)
    public static int avatarRadiusDp = 28; // 0..28 dp
    public static boolean hideAvatarsInDialogs = false;
    public static boolean hideAvatarsInGroups = false;
    public static boolean hideAvatarInSettings = false;
    public static boolean disableStoriesRing = false;
    public static boolean avatarBorderEnabled = false;
    public static int avatarBorderShape = BORDER_SHAPE_AUTO;
    public static int avatarBorderStyle = BORDER_STYLE_SOLID;
    public static int avatarBorderColorPreset = BORDER_COLOR_ACCENT;
    public static int avatarBorderWidthDp = 2;

    // Typography (Типографика)
    public static int fontStyle = FONT_STYLE_DEFAULT;
    public static boolean boldChatTitles = true;
    public static boolean monospaceTimestamps = false;
    public static boolean iconEditedLabel = false;
    public static boolean disableEmojiStatuses = false;

    // Chats (Чаты)
    public static boolean hideKeyboardOnScroll = false;
    public static boolean disableNextChannel = false;
    public static boolean confirmSendStickers = false;
    public static boolean confirmSendVoice = false;
    public static boolean confirmCalls = false;
    public static boolean showMessageId = false;
    public static boolean forwardWithoutQuote = false;
    public static boolean disableProximitySensor = false;
    public static boolean disableAutoPlayGifs = false;
    public static int doubleTapAction = DOUBLE_TAP_REACTION;

    // Navigation (Навигация)
    public static boolean hideAllChatsTab = false;
    public static boolean hideArchiveInDialogs = false;
    public static boolean hideTabsUnreadCounters = false;
    public static boolean confirmExitApp = false;
    public static boolean hideNewsTab = false;
    public static boolean hideContactsTab = false;

    // Privacy / Ghost Mode (Приватность)
    public static boolean dontSendReadMessages = false;
    public static boolean dontSendTyping = false;
    public static boolean dontReadStories = false;
    public static boolean dontReadVoiceMessages = false;
    public static boolean stayOffline = false;
    public static boolean saveDeletedMessages = false;
    public static boolean saveEditHistory = false;
    public static boolean disableScreenshots = false;

    // Profile (Профиль)
    public static boolean hidePhoneNumber = false;
    public static boolean showUserIdInProfile = true;
    public static boolean showDcIdInProfile = true;
    public static boolean showRegDateInProfile = true;
    public static boolean localPremium = false;

    // Custom Telegram API credentials
    public static int customApiId = 0;
    public static String customApiHash = "";

    // v0.2.0 UI, Chat, Privacy v2, Media & Updater settings
    public static int accentPreset = ACCENT_EMERALD;
    public static int updateChannel = UPDATE_CHANNEL_BETA;
    public static boolean autoCheckUpdatesOnStart = true;
    public static long lastUpdateCheckMs = 0L;
    public static boolean hideInputGiftButton = false;
    public static boolean confirmExternalLinks = false;
    public static boolean translateNoLimitUI = false;
    public static float defaultVoiceSpeed = 1.0f;
    public static boolean disableVoiceAutoPauseOnScroll = false;
    public static boolean saveDeletedMedia = true;
    public static boolean antiTimerMedia = false;
    public static boolean chatListEnterAnim = true;
    public static boolean chatListScrollAnim = true;
    public static int chatListAnimStyle = 0; // 0=SlideUp, 1=FadeScale, 2=SlideSide
    public static boolean hiddenChatsBiometric = true;
    private static String hiddenChatsPinHash = "";

    // In-memory + persisted local anti-delete, edit history, ghost exceptions & hidden chats stores
    private static final Set<Long> ghostExcludedDialogs = Collections.synchronizedSet(new HashSet<>());
    private static final Set<Long> hiddenDialogs = Collections.synchronizedSet(new HashSet<>());
    private static final Set<String> deletedMessageKeys = Collections.synchronizedSet(new HashSet<>());
    private static final Map<String, List<String>> editHistoryMap = Collections.synchronizedMap(new HashMap<>());

    private BradarConfig() {}

    public static synchronized void ensureLoaded() {
        if (loaded) {
            return;
        }
        SharedPreferences prefs = getPrefs();
        if (prefs == null) {
            return;
        }

        modAccountConnected = prefs.getBoolean("modAccountConnected", true);
        showModBadge = prefs.getBoolean("showModBadge", true);

        hideStoriesInDialogs = prefs.getBoolean("hideStoriesInDialogs", false);
        showExactNumbers = prefs.getBoolean("showExactNumbers", false);
        showTimeWithSeconds = prefs.getBoolean("showTimeWithSeconds", false);
        compactChatList = prefs.getBoolean("compactChatList", false);
        disableBlur = prefs.getBoolean("disableBlur", false);
        hideFloatingButtonInDialogs = prefs.getBoolean("hideFloatingButtonInDialogs", false);
        hideSponsoredMessages = prefs.getBoolean("hideSponsoredMessages", false);
        bubbleRadiusOverride = prefs.getInt("bubbleRadiusOverride", -1);
        navBarStyle = Math.max(0, Math.min(1, prefs.getInt("navBarStyle", NAV_BAR_STYLE_PILL)));
        useMaterial3Player = prefs.getBoolean("useMaterial3Player", true);
        m3BgStyle = prefs.getInt("m3BgStyle", 1);
        m3CoverRadiusMode = prefs.getInt("m3CoverRadiusMode", 0);
        m3SquigglySeekbar = prefs.getBoolean("m3SquigglySeekbar", true);
        m3CarouselGestures = prefs.getBoolean("m3CarouselGestures", true);
        m3SwipeToDismiss = prefs.getBoolean("m3SwipeToDismiss", true);
        m3Haptics = prefs.getBoolean("m3Haptics", true);
        m3ShowLyricsButton = prefs.getBoolean("m3ShowLyricsButton", true);
        m3FadeOnPause = prefs.getBoolean("m3FadeOnPause", true);
        m3EqPreset = prefs.getInt("m3EqPreset", 0);
        m3EqBassBoost = prefs.getInt("m3EqBassBoost", 0);
        m3EqBands = prefs.getString("m3EqBands", "0,0,0,0,0");

        if (prefs.contains("avatarRadiusDp")) {
            avatarRadiusDp = prefs.getInt("avatarRadiusDp", 28);
        } else {
            int legacyShape = prefs.getInt("avatarShape", 0);
            avatarRadiusDp = legacyShape == 1 ? 16 : legacyShape == 2 ? 10 : legacyShape == 3 ? 4 : 28;
        }
        hideAvatarsInDialogs = prefs.getBoolean("hideAvatarsInDialogs", false);
        hideAvatarsInGroups = prefs.getBoolean("hideAvatarsInGroups", false);
        hideAvatarInSettings = prefs.getBoolean("hideAvatarInSettings", false);
        disableStoriesRing = prefs.getBoolean("disableStoriesRing", false);
        avatarBorderEnabled = prefs.getBoolean("avatarBorderEnabled", false);
        avatarBorderShape = Math.max(0, Math.min(3, prefs.getInt("avatarBorderShape", BORDER_SHAPE_AUTO)));
        avatarBorderStyle = Math.max(0, Math.min(3, prefs.getInt("avatarBorderStyle", BORDER_STYLE_SOLID)));
        avatarBorderColorPreset = Math.max(0, Math.min(6, prefs.getInt("avatarBorderColorPreset", BORDER_COLOR_ACCENT)));
        avatarBorderWidthDp = Math.max(1, Math.min(5, prefs.getInt("avatarBorderWidthDp", 2)));

        if (prefs.contains("fontStyle")) {
            fontStyle = prefs.getInt("fontStyle", FONT_STYLE_DEFAULT);
        } else {
            fontStyle = prefs.getBoolean("useSystemFont", false) ? FONT_STYLE_SYSTEM : FONT_STYLE_DEFAULT;
        }
        boldChatTitles = prefs.getBoolean("boldChatTitles", true);
        monospaceTimestamps = prefs.getBoolean("monospaceTimestamps", false);
        iconEditedLabel = prefs.getBoolean("iconEditedLabel", false);
        disableEmojiStatuses = prefs.getBoolean("disableEmojiStatuses", false);

        hideKeyboardOnScroll = prefs.getBoolean("hideKeyboardOnScroll", false);
        disableNextChannel = prefs.getBoolean("disableNextChannel", false);
        confirmSendStickers = prefs.getBoolean("confirmSendStickers", false);
        confirmSendVoice = prefs.getBoolean("confirmSendVoice", false);
        confirmCalls = prefs.getBoolean("confirmCalls", false);
        showMessageId = prefs.getBoolean("showMessageId", false);
        forwardWithoutQuote = prefs.getBoolean("forwardWithoutQuote", false);
        disableProximitySensor = prefs.getBoolean("disableProximitySensor", false);
        disableAutoPlayGifs = prefs.getBoolean("disableAutoPlayGifs", false);
        doubleTapAction = prefs.getInt("doubleTapAction", DOUBLE_TAP_REACTION);

        hideAllChatsTab = prefs.getBoolean("hideAllChatsTab", false);
        hideArchiveInDialogs = prefs.getBoolean("hideArchiveInDialogs", false);
        hideTabsUnreadCounters = prefs.getBoolean("hideTabsUnreadCounters", false);
        confirmExitApp = prefs.getBoolean("confirmExitApp", false);
        hideNewsTab = prefs.getBoolean("hideNewsTab", false);
        hideContactsTab = prefs.getBoolean("hideContactsTab", false);

        dontSendReadMessages = prefs.getBoolean("dontSendReadMessages", false);
        dontSendTyping = prefs.getBoolean("dontSendTyping", false);
        dontReadStories = prefs.getBoolean("dontReadStories", false);
        dontReadVoiceMessages = prefs.getBoolean("dontReadVoiceMessages", false);
        stayOffline = prefs.getBoolean("stayOffline", false);
        saveDeletedMessages = prefs.getBoolean("saveDeletedMessages", false);
        saveEditHistory = prefs.getBoolean("saveEditHistory", false);
        disableScreenshots = prefs.getBoolean("disableScreenshots", false);

        hidePhoneNumber = prefs.getBoolean("hidePhoneNumber", false);
        showUserIdInProfile = prefs.getBoolean("showUserIdInProfile", true);
        showDcIdInProfile = prefs.getBoolean("showDcIdInProfile", true);
        showRegDateInProfile = prefs.getBoolean("showRegDateInProfile", true);
        localPremium = prefs.getBoolean("localPremium", false);

        customApiId = prefs.getInt("customApiId", 0);
        customApiHash = prefs.getString("customApiHash", "");

        accentPreset = Math.max(-1, Math.min(4, prefs.getInt("accentPreset", ACCENT_EMERALD)));
        updateChannel = Math.max(0, Math.min(1, prefs.getInt("updateChannel", UPDATE_CHANNEL_BETA)));
        autoCheckUpdatesOnStart = prefs.getBoolean("autoCheckUpdatesOnStart", true);
        lastUpdateCheckMs = prefs.getLong("lastUpdateCheckMs", 0L);
        hideInputGiftButton = prefs.getBoolean("hideInputGiftButton", false);
        confirmExternalLinks = prefs.getBoolean("confirmExternalLinks", false);
        translateNoLimitUI = prefs.getBoolean("translateNoLimitUI", false);
        defaultVoiceSpeed = prefs.getFloat("defaultVoiceSpeed", 1.0f);
        disableVoiceAutoPauseOnScroll = prefs.getBoolean("disableVoiceAutoPauseOnScroll", false);
        saveDeletedMedia = prefs.getBoolean("saveDeletedMedia", true);
        antiTimerMedia = prefs.getBoolean("antiTimerMedia", false);
        chatListEnterAnim = prefs.getBoolean("chatListEnterAnim", true);
        chatListScrollAnim = prefs.getBoolean("chatListScrollAnim", true);
        chatListAnimStyle = Math.max(0, Math.min(2, prefs.getInt("chatListAnimStyle", 0)));
        hiddenChatsBiometric = prefs.getBoolean("hiddenChatsBiometric", true);
        hiddenChatsPinHash = prefs.getString("hiddenChatsPinHash", "");

        if (bubbleRadiusOverride >= 0) {
            SharedConfig.bubbleRadius = bubbleRadiusOverride;
        }

        loadLongSet(prefs, "ghost_excluded_dialogs", ghostExcludedDialogs);
        loadLongSet(prefs, "hidden_dialogs", hiddenDialogs);
        loadDeletedStore();
        loaded = true;
    }

    private static SharedPreferences getPrefs() {
        if (ApplicationLoader.applicationContext == null) {
            return null;
        }
        return ApplicationLoader.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static SharedPreferences getDeletedPrefs() {
        if (ApplicationLoader.applicationContext == null) {
            return null;
        }
        return ApplicationLoader.applicationContext.getSharedPreferences(DELETED_PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static void loadDeletedStore() {
        SharedPreferences prefs = getDeletedPrefs();
        if (prefs == null) {
            return;
        }
        Set<String> stored = prefs.getStringSet("deleted_keys", null);
        if (stored != null) {
            deletedMessageKeys.addAll(stored);
        }
        String editRaw = prefs.getString("edit_history_json", null);
        if (!TextUtils.isEmpty(editRaw)) {
            try {
                org.json.JSONObject obj = new org.json.JSONObject(editRaw);
                java.util.Iterator<String> keys = obj.keys();
                while (keys.hasNext()) {
                    String k = keys.next();
                    org.json.JSONArray arr = obj.optJSONArray(k);
                    if (arr != null && arr.length() > 0) {
                        List<String> list = new ArrayList<>();
                        for (int i = 0; i < arr.length(); i++) {
                            String v = arr.optString(i, null);
                            if (!TextUtils.isEmpty(v)) list.add(v);
                        }
                        if (!list.isEmpty()) editHistoryMap.put(k, list);
                    }
                }
            } catch (Exception ignored) {
            }
        }
    }

    public static void saveBoolean(String key, boolean value) {
        ensureLoaded();
        SharedPreferences prefs = getPrefs();
        if (prefs != null) {
            prefs.edit().putBoolean(key, value).apply();
        }
    }

    public static void saveInt(String key, int value) {
        ensureLoaded();
        SharedPreferences prefs = getPrefs();
        if (prefs != null) {
            prefs.edit().putInt(key, value).apply();
        }
    }

    public static void saveFloat(String key, float value) {
        ensureLoaded();
        SharedPreferences prefs = getPrefs();
        if (prefs != null) {
            prefs.edit().putFloat(key, value).apply();
        }
    }

    public static void saveString(String key, String value) {
        ensureLoaded();
        SharedPreferences prefs = getPrefs();
        if (prefs != null) {
            prefs.edit().putString(key, value).apply();
        }
    }

    public static void saveLong(String key, long value) {
        ensureLoaded();
        SharedPreferences prefs = getPrefs();
        if (prefs != null) {
            prefs.edit().putLong(key, value).apply();
        }
    }

    public static int getAccentPrimaryColor() {
        ensureLoaded();
        switch (accentPreset) {
            case ACCENT_TELEGRAM:
                return 0xFF2AABEE;
            case ACCENT_OCEAN:
                return 0xFF2C9CFF;
            case ACCENT_AMETHYST:
                return 0xFF8F6BFF;
            case ACCENT_CORAL:
                return 0xFFFF6B5A;
            case ACCENT_GOLD:
                return 0xFFE5A93B;
            case ACCENT_EMERALD:
            default:
                return 0xFF28B885;
        }
    }

    public static int getAccentSecondaryColor() {
        ensureLoaded();
        switch (accentPreset) {
            case ACCENT_TELEGRAM:
                return 0xFF1B7EC4;
            case ACCENT_OCEAN:
                return 0xFF1464B8;
            case ACCENT_AMETHYST:
                return 0xFF5D3EC2;
            case ACCENT_CORAL:
                return 0xFFC43D2F;
            case ACCENT_GOLD:
                return 0xFFB0781B;
            case ACCENT_EMERALD:
            default:
                return 0xFF127A5B;
        }
    }

    public static int getAccentHighlightColor() {
        ensureLoaded();
        switch (accentPreset) {
            case ACCENT_TELEGRAM:
                return 0xFF56C3FF;
            case ACCENT_OCEAN:
                return 0xFF56B4FF;
            case ACCENT_AMETHYST:
                return 0xFFB296FF;
            case ACCENT_CORAL:
                return 0xFFFF8F82;
            case ACCENT_GOLD:
                return 0xFFF5C45E;
            case ACCENT_EMERALD:
            default:
                return 0xFF4BE7B5;
        }
    }

    public static int applyAccentOverride(int key, int baseColor) {
        if (!loaded && ApplicationLoader.applicationContext != null) {
            ensureLoaded();
        }
        if (!loaded || accentPreset == ACCENT_TELEGRAM) {
            return baseColor;
        }
        final boolean dark = org.telegram.ui.ActionBar.Theme.isCurrentThemeDark();
        final int primary = getAccentPrimaryColor();
        final int secondary = getAccentSecondaryColor();
        final int highlight = getAccentHighlightColor();
        final int textTone = dark ? highlight : secondary;

        if (isAccentTextKey(key)) {
            return textTone;
        }
        if (isAccentPrimaryKey(key)) {
            return primary;
        }
        if (isAccentSecondaryKey(key)) {
            return secondary;
        }
        if (isAccentTranslucentKey(key)) {
            int alpha = android.graphics.Color.alpha(baseColor);
            if (alpha <= 0) {
                alpha = 0x33;
            }
            return androidx.core.graphics.ColorUtils.setAlphaComponent(primary, Math.min(alpha, 0x66));
        }
        if (key == org.telegram.ui.ActionBar.Theme.key_windowBackgroundChecked) {
            return androidx.core.graphics.ColorUtils.blendARGB(primary, secondary, 0.40f);
        }
        if (key == org.telegram.ui.ActionBar.Theme.key_switchTrackBlue) {
            return androidx.core.graphics.ColorUtils.blendARGB(secondary, 0xFF000000, 0.25f);
        }
        if (key == org.telegram.ui.ActionBar.Theme.key_switchTrackBlueChecked) {
            return androidx.core.graphics.ColorUtils.blendARGB(primary, 0xFFFFFFFF, 0.30f);
        }
        if (key == org.telegram.ui.ActionBar.Theme.key_switchTrackBlueThumbChecked) {
            return secondary;
        }
        if (key == org.telegram.ui.ActionBar.Theme.key_dialogTopBackground) {
            return dark
                ? androidx.core.graphics.ColorUtils.blendARGB(primary, secondary, 0.35f)
                : primary;
        }
        if (key == org.telegram.ui.ActionBar.Theme.key_login_progressInner) {
            return androidx.core.graphics.ColorUtils.blendARGB(dark ? 0xFF1A1E24 : 0xFFE8EEF5, primary, 0.25f);
        }
        int bgColor = applyBackgroundAccentOverride(key, baseColor, dark, primary, secondary, highlight);
        if (bgColor != baseColor) {
            return bgColor;
        }
        return applyOutMessageAccentOverride(key, baseColor, dark, primary, secondary, highlight);
    }

    public static int applyAccentWallpaperColor(int baseColor, int slot) {
        if (!loaded && ApplicationLoader.applicationContext != null) {
            ensureLoaded();
        }
        if (!loaded || accentPreset == ACCENT_TELEGRAM || baseColor == 0) {
            return baseColor;
        }
        if (!org.telegram.ui.ActionBar.Theme.isCurrentThemeDark()) {
            return androidx.core.graphics.ColorUtils.blendARGB(baseColor, getAccentHighlightColor(), 0.08f);
        }
        int secondary = getAccentSecondaryColor();
        float amount = slot == 0 ? 0.15f : (slot == 1 ? 0.21f : (slot == 2 ? 0.18f : 0.25f));
        return androidx.core.graphics.ColorUtils.blendARGB(0xFF0A0C0F, secondary, amount);
    }

    private static int applyBackgroundAccentOverride(int key, int baseColor, boolean dark, int primary, int secondary, int highlight) {
        if (!dark) {
            if (key == org.telegram.ui.ActionBar.Theme.key_windowBackgroundGray
                || key == org.telegram.ui.ActionBar.Theme.key_chat_wallpaper
                || key == org.telegram.ui.ActionBar.Theme.key_chat_inBubble) {
                return baseColor == 0 ? 0 : androidx.core.graphics.ColorUtils.blendARGB(baseColor, highlight, 0.08f);
            }
            if (key == org.telegram.ui.ActionBar.Theme.key_windowBackgroundWhite
                || key == org.telegram.ui.ActionBar.Theme.key_dialogBackground
                || key == org.telegram.ui.ActionBar.Theme.key_player_background
                || key == org.telegram.ui.ActionBar.Theme.key_actionBarDefault
                || key == org.telegram.ui.ActionBar.Theme.key_glass_targetMainTabs
                || key == org.telegram.ui.ActionBar.Theme.key_glass_targetMainTopPanel
                || key == org.telegram.ui.ActionBar.Theme.key_chat_messagePanelBackground) {
                return baseColor == 0 ? 0 : androidx.core.graphics.ColorUtils.blendARGB(baseColor, highlight, 0.04f);
            }
            return baseColor;
        }
        if (key == org.telegram.ui.ActionBar.Theme.key_windowBackgroundGray
            || key == org.telegram.ui.ActionBar.Theme.key_windowBackgroundGrayShadow
            || key == org.telegram.ui.ActionBar.Theme.key_chat_wallpaper
            || key == org.telegram.ui.ActionBar.Theme.key_chat_topPanelBackground
            || key == org.telegram.ui.ActionBar.Theme.key_windowBackgroundUnchecked) {
            return androidx.core.graphics.ColorUtils.blendARGB(0xFF0A0C0F, secondary, 0.16f);
        }
        if (key == org.telegram.ui.ActionBar.Theme.key_chat_wallpaper_gradient_to1
            || key == org.telegram.ui.ActionBar.Theme.key_chat_wallpaper_gradient_to2
            || key == org.telegram.ui.ActionBar.Theme.key_chat_wallpaper_gradient_to3) {
            return baseColor == 0 ? 0 : androidx.core.graphics.ColorUtils.blendARGB(0xFF0D1014, secondary, 0.22f);
        }
        if (key == org.telegram.ui.ActionBar.Theme.key_windowBackgroundWhite
            || key == org.telegram.ui.ActionBar.Theme.key_dialogBackground
            || key == org.telegram.ui.ActionBar.Theme.key_player_background
            || key == org.telegram.ui.ActionBar.Theme.key_chat_inBubble
            || key == org.telegram.ui.ActionBar.Theme.key_chat_messagePanelBackground
            || key == org.telegram.ui.ActionBar.Theme.key_chat_emojiPanelBackground) {
            return androidx.core.graphics.ColorUtils.blendARGB(0xFF121519, secondary, 0.20f);
        }
        if (key == org.telegram.ui.ActionBar.Theme.key_actionBarDefault
            || key == org.telegram.ui.ActionBar.Theme.key_actionBarDefaultArchived
            || key == org.telegram.ui.ActionBar.Theme.key_glass_targetMainTabs
            || key == org.telegram.ui.ActionBar.Theme.key_glass_targetMainTopPanel
            || key == org.telegram.ui.ActionBar.Theme.key_dialogBackgroundGray
            || key == org.telegram.ui.ActionBar.Theme.key_chat_inBubbleSelected) {
            return androidx.core.graphics.ColorUtils.blendARGB(0xFF181C21, secondary, 0.24f);
        }
        if (key == org.telegram.ui.ActionBar.Theme.key_windowBackgroundWhiteInputField
            || key == org.telegram.ui.ActionBar.Theme.key_player_progressBackground
            || key == org.telegram.ui.ActionBar.Theme.key_chat_emojiPanelShadowLine) {
            return androidx.core.graphics.ColorUtils.blendARGB(0xFF1E2228, secondary, 0.24f);
        }
        if (key == org.telegram.ui.ActionBar.Theme.key_divider) {
            int alpha = android.graphics.Color.alpha(baseColor);
            if (alpha <= 0) alpha = 0x1F;
            return androidx.core.graphics.ColorUtils.setAlphaComponent(
                androidx.core.graphics.ColorUtils.blendARGB(0xFF2B3038, secondary, 0.30f), alpha);
        }
        if ((key == org.telegram.ui.ActionBar.Theme.key_chat_serviceBackground
            || key == org.telegram.ui.ActionBar.Theme.key_chat_serviceBackgroundSelected) && baseColor != 0) {
            int alpha = android.graphics.Color.alpha(baseColor);
            if (alpha <= 0) alpha = 0x70;
            return androidx.core.graphics.ColorUtils.setAlphaComponent(
                androidx.core.graphics.ColorUtils.blendARGB(0xFF14171C, secondary, 0.28f), alpha);
        }
        return baseColor;
    }

    private static boolean isAccentTextKey(int key) {
        return key == org.telegram.ui.ActionBar.Theme.key_windowBackgroundWhiteBlueText
            || key == org.telegram.ui.ActionBar.Theme.key_windowBackgroundWhiteBlueText2
            || key == org.telegram.ui.ActionBar.Theme.key_windowBackgroundWhiteBlueText3
            || key == org.telegram.ui.ActionBar.Theme.key_windowBackgroundWhiteBlueText4
            || key == org.telegram.ui.ActionBar.Theme.key_windowBackgroundWhiteBlueText5
            || key == org.telegram.ui.ActionBar.Theme.key_windowBackgroundWhiteBlueText6
            || key == org.telegram.ui.ActionBar.Theme.key_windowBackgroundWhiteBlueText7
            || key == org.telegram.ui.ActionBar.Theme.key_windowBackgroundWhiteBlueHeader
            || key == org.telegram.ui.ActionBar.Theme.key_windowBackgroundWhiteBlueButton
            || key == org.telegram.ui.ActionBar.Theme.key_windowBackgroundWhiteValueText
            || key == org.telegram.ui.ActionBar.Theme.key_windowBackgroundWhiteLinkText
            || key == org.telegram.ui.ActionBar.Theme.key_dialogButton
            || key == org.telegram.ui.ActionBar.Theme.key_dialogTextBlue
            || key == org.telegram.ui.ActionBar.Theme.key_dialogTextBlue2
            || key == org.telegram.ui.ActionBar.Theme.key_dialogTextBlue4
            || key == org.telegram.ui.ActionBar.Theme.key_dialogTextLink
            || key == org.telegram.ui.ActionBar.Theme.key_chat_messageLinkIn
            || key == org.telegram.ui.ActionBar.Theme.key_chat_messageLinkOut
            || key == org.telegram.ui.ActionBar.Theme.key_telegram_color_text
            || key == org.telegram.ui.ActionBar.Theme.key_actionBarTabActiveText
            || key == org.telegram.ui.ActionBar.Theme.key_glass_tabSelectedText
            || key == org.telegram.ui.ActionBar.Theme.key_profile_tabSelectedText
            || key == org.telegram.ui.ActionBar.Theme.key_profile_status
            || key == org.telegram.ui.ActionBar.Theme.key_chat_status
            || key == org.telegram.ui.ActionBar.Theme.key_chats_actionMessage
            || key == org.telegram.ui.ActionBar.Theme.key_chats_nameMessage
            || key == org.telegram.ui.ActionBar.Theme.key_chats_attachMessage
            || key == org.telegram.ui.ActionBar.Theme.key_chat_inFileNameText
            || key == org.telegram.ui.ActionBar.Theme.key_chat_msgIvButtonDefaultInlineInText
            || key == org.telegram.ui.ActionBar.Theme.key_chat_inReactionButtonText
            || key == org.telegram.ui.ActionBar.Theme.key_featuredStickers_removeButtonText
            || key == org.telegram.ui.ActionBar.Theme.key_undo_cancelColor
            || key == org.telegram.ui.ActionBar.Theme.key_chat_topPanelTitle
            || key == org.telegram.ui.ActionBar.Theme.key_chat_replyPanelName
            || key == org.telegram.ui.ActionBar.Theme.key_chat_fieldOverlayText
            || key == org.telegram.ui.ActionBar.Theme.key_chat_addContact
            || key == org.telegram.ui.ActionBar.Theme.key_chat_botSwitchToInlineText
            || key == org.telegram.ui.ActionBar.Theme.key_chat_unreadMessagesStartText
            || key == org.telegram.ui.ActionBar.Theme.key_chat_inReplyNameText
            || key == org.telegram.ui.ActionBar.Theme.key_chat_inQuote
            || key == org.telegram.ui.ActionBar.Theme.key_chat_inForwardedNameText
            || key == org.telegram.ui.ActionBar.Theme.key_chat_inAudioTitleText
            || key == org.telegram.ui.ActionBar.Theme.key_chat_inContactNameText
            || key == org.telegram.ui.ActionBar.Theme.key_chat_inPreviewInstantText
            || key == org.telegram.ui.ActionBar.Theme.key_chat_inSiteNameText
            || key == org.telegram.ui.ActionBar.Theme.key_chat_inViaBotNameText
            || key == org.telegram.ui.ActionBar.Theme.key_chat_inInstant
            || key == org.telegram.ui.ActionBar.Theme.key_chat_inInstantSelected
            || key == org.telegram.ui.ActionBar.Theme.key_share_linkText
            || key == org.telegram.ui.ActionBar.Theme.key_location_sendLocationText;
    }

    private static boolean isAccentSecondaryKey(int key) {
        return key == org.telegram.ui.ActionBar.Theme.key_chats_actionPressedBackground
            || key == org.telegram.ui.ActionBar.Theme.key_featuredStickers_addButtonPressed
            || key == org.telegram.ui.ActionBar.Theme.key_dialogFloatingButtonPressed
            || key == org.telegram.ui.ActionBar.Theme.key_profile_actionPressedBackground
            || key == org.telegram.ui.ActionBar.Theme.key_passport_authorizeBackgroundSelected
            || key == org.telegram.ui.ActionBar.Theme.key_chat_recordedVoiceDarkerBackground
            || key == org.telegram.ui.ActionBar.Theme.key_chat_msgIvButtonPrimaryInPressed
            || key == org.telegram.ui.ActionBar.Theme.key_chat_msgIvButtonPrimaryOutPressed
            || key == org.telegram.ui.ActionBar.Theme.key_chat_messagePanelVoiceBackground;
    }

    private static boolean isAccentTranslucentKey(int key) {
        return key == org.telegram.ui.ActionBar.Theme.key_actionBarTabSelector
            || key == org.telegram.ui.ActionBar.Theme.key_switchTrackBlueSelector
            || key == org.telegram.ui.ActionBar.Theme.key_switchTrackBlueSelectorChecked
            || key == org.telegram.ui.ActionBar.Theme.key_chat_textSelectBackground
            || key == org.telegram.ui.ActionBar.Theme.key_chat_inTextSelectionHighlight
            || key == org.telegram.ui.ActionBar.Theme.key_chat_outTextSelectionHighlight
            || key == org.telegram.ui.ActionBar.Theme.key_chat_linkSelectBackground
            || key == org.telegram.ui.ActionBar.Theme.key_chat_outLinkSelectBackground
            || key == org.telegram.ui.ActionBar.Theme.key_windowBackgroundWhiteLinkSelection
            || key == org.telegram.ui.ActionBar.Theme.key_dialogLinkSelection
            || key == org.telegram.ui.ActionBar.Theme.key_chat_selectedBackground
            || key == org.telegram.ui.ActionBar.Theme.key_share_linkBackground;
    }

    private static boolean isAccentPrimaryKey(int key) {
        return key == org.telegram.ui.ActionBar.Theme.key_switchTrackChecked
            || key == org.telegram.ui.ActionBar.Theme.key_switch2TrackChecked
            || key == org.telegram.ui.ActionBar.Theme.key_checkboxCheck
            || key == org.telegram.ui.ActionBar.Theme.key_checkboxSquareBackground
            || key == org.telegram.ui.ActionBar.Theme.key_radioBackgroundChecked
            || key == org.telegram.ui.ActionBar.Theme.key_chats_unreadCounter
            || key == org.telegram.ui.ActionBar.Theme.key_chats_tabUnreadActiveBackground
            || key == org.telegram.ui.ActionBar.Theme.key_chats_actionBackground
            || key == org.telegram.ui.ActionBar.Theme.key_chats_onlineCircle
            || key == org.telegram.ui.ActionBar.Theme.key_chats_sentCheck
            || key == org.telegram.ui.ActionBar.Theme.key_chats_sentReadCheck
            || key == org.telegram.ui.ActionBar.Theme.key_chats_verifiedBackground
            || key == org.telegram.ui.ActionBar.Theme.key_chats_menuItemCheck
            || key == org.telegram.ui.ActionBar.Theme.key_chats_archiveBackground
            || key == org.telegram.ui.ActionBar.Theme.key_chats_archivePullDownBackgroundActive
            || key == org.telegram.ui.ActionBar.Theme.key_avatar_backgroundArchivedHidden
            || key == org.telegram.ui.ActionBar.Theme.key_topics_unreadCounter
            || key == org.telegram.ui.ActionBar.Theme.key_featuredStickers_addButton
            || key == org.telegram.ui.ActionBar.Theme.key_featuredStickers_addButton2
            || key == org.telegram.ui.ActionBar.Theme.key_featuredStickers_addedIcon
            || key == org.telegram.ui.ActionBar.Theme.key_featuredStickers_unread
            || key == org.telegram.ui.ActionBar.Theme.key_chat_messagePanelSend
            || key == org.telegram.ui.ActionBar.Theme.key_telegram_color
            || key == org.telegram.ui.ActionBar.Theme.key_telegram_color_dialogsLogo
            || key == org.telegram.ui.ActionBar.Theme.key_avatar_backgroundActionBarBlue
            || key == org.telegram.ui.ActionBar.Theme.key_glass_tabSelected
            || key == org.telegram.ui.ActionBar.Theme.key_actionBarTabLine
            || key == org.telegram.ui.ActionBar.Theme.key_windowBackgroundWhiteBlueIcon
            || key == org.telegram.ui.ActionBar.Theme.key_windowBackgroundWhiteInputFieldActivated
            || key == org.telegram.ui.ActionBar.Theme.key_voipgroup_windowBackgroundWhiteInputFieldActivated
            || key == org.telegram.ui.ActionBar.Theme.key_dialogInputFieldActivated
            || key == org.telegram.ui.ActionBar.Theme.key_dialogCheckboxSquareBackground
            || key == org.telegram.ui.ActionBar.Theme.key_dialogRoundCheckBox
            || key == org.telegram.ui.ActionBar.Theme.key_dialogRadioBackgroundChecked
            || key == org.telegram.ui.ActionBar.Theme.key_dialogLineProgress
            || key == org.telegram.ui.ActionBar.Theme.key_dialogFloatingButton
            || key == org.telegram.ui.ActionBar.Theme.key_dialog_inlineProgress
            || key == org.telegram.ui.ActionBar.Theme.key_dialog_liveLocationProgress
            || key == org.telegram.ui.ActionBar.Theme.key_progressCircle
            || key == org.telegram.ui.ActionBar.Theme.key_contextProgressOuter1
            || key == org.telegram.ui.ActionBar.Theme.key_contextProgressInner1
            || key == org.telegram.ui.ActionBar.Theme.key_contextProgressInner2
            || key == org.telegram.ui.ActionBar.Theme.key_login_progressOuter
            || key == org.telegram.ui.ActionBar.Theme.key_fastScrollActive
            || key == org.telegram.ui.ActionBar.Theme.key_sharedMedia_startStopLoadIcon
            || key == org.telegram.ui.ActionBar.Theme.key_iv_ab_progress
            || key == org.telegram.ui.ActionBar.Theme.key_profile_actionBackground
            || key == org.telegram.ui.ActionBar.Theme.key_profile_creatorIcon
            || key == org.telegram.ui.ActionBar.Theme.key_profile_verifiedBackground
            || key == org.telegram.ui.ActionBar.Theme.key_profile_tabSelectedLine
            || key == org.telegram.ui.ActionBar.Theme.key_player_buttonActive
            || key == org.telegram.ui.ActionBar.Theme.key_player_progress
            || key == org.telegram.ui.ActionBar.Theme.key_inappPlayerPlayPause
            || key == org.telegram.ui.ActionBar.Theme.key_files_folderIconBackground
            || key == org.telegram.ui.ActionBar.Theme.key_picker_badge
            || key == org.telegram.ui.ActionBar.Theme.key_picker_enabledButton
            || key == org.telegram.ui.ActionBar.Theme.key_returnToCallBackground
            || key == org.telegram.ui.ActionBar.Theme.key_botKeyboard_button_primary
            || key == org.telegram.ui.ActionBar.Theme.key_passport_authorizeBackground
            || key == org.telegram.ui.ActionBar.Theme.key_gift_ribbon
            || key == org.telegram.ui.ActionBar.Theme.key_color_blue
            || key == org.telegram.ui.ActionBar.Theme.key_changephoneinfo_image2
            || key == org.telegram.ui.ActionBar.Theme.key_color_lightblue
            || isAccentChatPrimaryKey(key);
    }

    private static boolean isAccentChatPrimaryKey(int key) {
        return key == org.telegram.ui.ActionBar.Theme.key_chat_messagePanelCursor
            || key == org.telegram.ui.ActionBar.Theme.key_groupcreate_cursor
            || key == org.telegram.ui.ActionBar.Theme.key_chat_TextSelectionCursor
            || key == org.telegram.ui.ActionBar.Theme.key_chat_outTextSelectionCursor
            || key == org.telegram.ui.ActionBar.Theme.key_chat_replyPanelIcons
            || key == org.telegram.ui.ActionBar.Theme.key_chat_topPanelLine
            || key == org.telegram.ui.ActionBar.Theme.key_chat_goDownButtonCounterBackground
            || key == org.telegram.ui.ActionBar.Theme.key_chat_attachActiveTab
            || key == org.telegram.ui.ActionBar.Theme.key_chat_attachCheckBoxBackground
            || key == org.telegram.ui.ActionBar.Theme.key_chat_attachGalleryBackground
            || key == org.telegram.ui.ActionBar.Theme.key_chat_inReactionButtonBackground
            || key == org.telegram.ui.ActionBar.Theme.key_chat_editMediaButton
            || key == org.telegram.ui.ActionBar.Theme.key_chat_emojiPanelIconSelected
            || key == org.telegram.ui.ActionBar.Theme.key_chat_emojiPanelStickerPackSelectorLine
            || key == org.telegram.ui.ActionBar.Theme.key_chat_emojiPanelStickerSetNameHighlight
            || key == org.telegram.ui.ActionBar.Theme.key_chat_recordedVoiceBackground
            || key == org.telegram.ui.ActionBar.Theme.key_chat_recordVoiceCancel
            || key == org.telegram.ui.ActionBar.Theme.key_chat_inlineResultIcon
            || key == org.telegram.ui.ActionBar.Theme.key_chat_inReplyLine
            || key == org.telegram.ui.ActionBar.Theme.key_chat_inPreviewLine
            || key == org.telegram.ui.ActionBar.Theme.key_chat_inContactBackground
            || key == org.telegram.ui.ActionBar.Theme.key_chat_inVoiceSeekbarFill
            || key == org.telegram.ui.ActionBar.Theme.key_chat_inAudioProgress
            || key == org.telegram.ui.ActionBar.Theme.key_chat_inAudioSeekbarFill
            || key == org.telegram.ui.ActionBar.Theme.key_chat_inFileProgress
            || key == org.telegram.ui.ActionBar.Theme.key_chat_inFileProgressSelected
            || key == org.telegram.ui.ActionBar.Theme.key_chat_inLoader
            || key == org.telegram.ui.ActionBar.Theme.key_chat_inLoaderSelected
            || key == org.telegram.ui.ActionBar.Theme.key_chat_msgIvButtonPrimaryIn
            || key == org.telegram.ui.ActionBar.Theme.key_chat_msgIvButtonPrimaryOut
            || key == org.telegram.ui.ActionBar.Theme.key_location_actionActiveIcon
            || key == org.telegram.ui.ActionBar.Theme.key_location_liveLocationProgress
            || key == org.telegram.ui.ActionBar.Theme.key_location_placeLocationBackground
            || key == org.telegram.ui.ActionBar.Theme.key_location_sendLocationBackground;
    }

    private static int applyOutMessageAccentOverride(int key, int baseColor, boolean dark, int primary, int secondary, int highlight) {
        if (key == org.telegram.ui.ActionBar.Theme.key_chat_outBubble) {
            return dark
                ? androidx.core.graphics.ColorUtils.blendARGB(0xFF14181D, secondary, 0.72f)
                : androidx.core.graphics.ColorUtils.blendARGB(0xFFFFFFFF, highlight, 0.34f);
        }
        if (key == org.telegram.ui.ActionBar.Theme.key_chat_outBubbleGradient1
            || key == org.telegram.ui.ActionBar.Theme.key_chat_outBubbleGradient2
            || key == org.telegram.ui.ActionBar.Theme.key_chat_outBubbleGradient3) {
            if (baseColor == 0) {
                return 0;
            }
            return dark
                ? androidx.core.graphics.ColorUtils.blendARGB(0xFF14181D, primary, 0.56f)
                : androidx.core.graphics.ColorUtils.blendARGB(0xFFFFFFFF, highlight, 0.28f);
        }
        if (key == org.telegram.ui.ActionBar.Theme.key_chat_outBubbleSelected) {
            return dark
                ? androidx.core.graphics.ColorUtils.blendARGB(0xFF14181D, primary, 0.52f)
                : androidx.core.graphics.ColorUtils.blendARGB(0xFFFFFFFF, primary, 0.44f);
        }
        if (key == org.telegram.ui.ActionBar.Theme.key_chat_outReplyLine
            || key == org.telegram.ui.ActionBar.Theme.key_chat_outPreviewLine
            || key == org.telegram.ui.ActionBar.Theme.key_chat_outReplyNameText
            || key == org.telegram.ui.ActionBar.Theme.key_chat_outForwardedNameText
            || key == org.telegram.ui.ActionBar.Theme.key_chat_outContactBackground) {
            return dark ? highlight : secondary;
        }
        if (isOutBubbleDetailKey(key)) {
            return dark
                ? androidx.core.graphics.ColorUtils.blendARGB(0xFFFFFFFF, highlight, 0.55f)
                : secondary;
        }
        return baseColor;
    }

    private static boolean isOutBubbleDetailKey(int key) {
        return key == org.telegram.ui.ActionBar.Theme.key_chat_outTimeText
            || key == org.telegram.ui.ActionBar.Theme.key_chat_outSentCheck
            || key == org.telegram.ui.ActionBar.Theme.key_chat_outSentCheckSelected
            || key == org.telegram.ui.ActionBar.Theme.key_chat_outSentCheckRead
            || key == org.telegram.ui.ActionBar.Theme.key_chat_outSentCheckReadSelected
            || key == org.telegram.ui.ActionBar.Theme.key_chat_outSentClock
            || key == org.telegram.ui.ActionBar.Theme.key_chat_outSentClockSelected
            || key == org.telegram.ui.ActionBar.Theme.key_chat_outViews
            || key == org.telegram.ui.ActionBar.Theme.key_chat_outViewsSelected
            || key == org.telegram.ui.ActionBar.Theme.key_chat_outMenu
            || key == org.telegram.ui.ActionBar.Theme.key_chat_outMenuSelected
            || key == org.telegram.ui.ActionBar.Theme.key_chat_outVoiceSeekbar
            || key == org.telegram.ui.ActionBar.Theme.key_chat_outVoiceSeekbarSelected
            || key == org.telegram.ui.ActionBar.Theme.key_chat_outAudioDurationText
            || key == org.telegram.ui.ActionBar.Theme.key_chat_outAudioDurationSelectedText
            || key == org.telegram.ui.ActionBar.Theme.key_chat_outAudioPerformerText
            || key == org.telegram.ui.ActionBar.Theme.key_chat_outAudioPerformerSelectedText
            || key == org.telegram.ui.ActionBar.Theme.key_chat_outAudioSeekbar
            || key == org.telegram.ui.ActionBar.Theme.key_chat_outAudioSeekbarSelected
            || key == org.telegram.ui.ActionBar.Theme.key_chat_outAudioSeekbarFill
            || key == org.telegram.ui.ActionBar.Theme.key_chat_outAudioProgress
            || key == org.telegram.ui.ActionBar.Theme.key_chat_outAudioSelectedProgress
            || key == org.telegram.ui.ActionBar.Theme.key_chat_outFileProgress
            || key == org.telegram.ui.ActionBar.Theme.key_chat_outFileProgressSelected
            || key == org.telegram.ui.ActionBar.Theme.key_chat_outMediaIcon
            || key == org.telegram.ui.ActionBar.Theme.key_chat_outMediaIconSelected;
    }

    private static void loadLongSet(SharedPreferences prefs, String key, Set<Long> target) {
        target.clear();
        Set<String> raw = prefs.getStringSet(key, null);
        if (raw == null) {
            return;
        }
        for (String s : raw) {
            try {
                target.add(Long.parseLong(s));
            } catch (NumberFormatException ignored) {
            }
        }
    }

    private static void saveLongSet(String key, Set<Long> source) {
        SharedPreferences prefs = getPrefs();
        if (prefs == null) {
            return;
        }
        Set<String> out = new HashSet<>();
        synchronized (source) {
            for (Long v : source) {
                if (v != null && v != 0L) {
                    out.add(String.valueOf(v));
                }
            }
        }
        prefs.edit().putStringSet(key, out).apply();
    }

    public static boolean isGhostExcluded(long dialogId) {
        if (dialogId == 0L || ghostExcludedDialogs.isEmpty()) {
            return false;
        }
        return ghostExcludedDialogs.contains(dialogId);
    }

    public static boolean toggleGhostExcluded(long dialogId) {
        ensureLoaded();
        if (dialogId == 0L) {
            return false;
        }
        boolean added;
        synchronized (ghostExcludedDialogs) {
            if (ghostExcludedDialogs.contains(dialogId)) {
                ghostExcludedDialogs.remove(dialogId);
                added = false;
            } else {
                ghostExcludedDialogs.add(dialogId);
                added = true;
            }
        }
        saveLongSet("ghost_excluded_dialogs", ghostExcludedDialogs);
        return added;
    }

    public static List<Long> getGhostExcludedDialogs() {
        ensureLoaded();
        synchronized (ghostExcludedDialogs) {
            return new ArrayList<>(ghostExcludedDialogs);
        }
    }

    public static void clearGhostExcluded() {
        ensureLoaded();
        ghostExcludedDialogs.clear();
        saveLongSet("ghost_excluded_dialogs", ghostExcludedDialogs);
    }

    public static boolean hasHiddenDialogs() {
        return !hiddenDialogs.isEmpty();
    }

    public static boolean isDialogHidden(long dialogId) {
        if (dialogId == 0L || hiddenDialogs.isEmpty()) {
            return false;
        }
        return hiddenDialogs.contains(dialogId);
    }

    public static boolean toggleHiddenDialog(long dialogId) {
        ensureLoaded();
        if (dialogId == 0L) {
            return false;
        }
        boolean added;
        synchronized (hiddenDialogs) {
            if (hiddenDialogs.contains(dialogId)) {
                hiddenDialogs.remove(dialogId);
                added = false;
            } else {
                hiddenDialogs.add(dialogId);
                added = true;
            }
        }
        saveLongSet("hidden_dialogs", hiddenDialogs);
        return added;
    }

    public static List<Long> getHiddenDialogs() {
        ensureLoaded();
        synchronized (hiddenDialogs) {
            return new ArrayList<>(hiddenDialogs);
        }
    }

    public static void clearHiddenDialogs() {
        ensureLoaded();
        hiddenDialogs.clear();
        saveLongSet("hidden_dialogs", hiddenDialogs);
    }

    public static boolean hasHiddenChatsPin() {
        ensureLoaded();
        return !TextUtils.isEmpty(hiddenChatsPinHash);
    }

    public static void setHiddenChatsPin(String pin) {
        ensureLoaded();
        hiddenChatsPinHash = TextUtils.isEmpty(pin) ? "" : sha256(pin);
        SharedPreferences prefs = getPrefs();
        if (prefs != null) {
            prefs.edit().putString("hiddenChatsPinHash", hiddenChatsPinHash).apply();
        }
    }

    public static boolean verifyHiddenChatsPin(String pin) {
        ensureLoaded();
        if (TextUtils.isEmpty(hiddenChatsPinHash)) {
            return true;
        }
        return !TextUtils.isEmpty(pin) && hiddenChatsPinHash.equals(sha256(pin));
    }

    private static String sha256(String input) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(("bg_pin:" + input).getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) {
                sb.append(String.format(java.util.Locale.US, "%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return String.valueOf(input.hashCode());
        }
    }

    public static int getDeletedMessagesCount() {
        ensureLoaded();
        return deletedMessageKeys.size();
    }

    public static int getEditHistoryCount() {
        return editHistoryMap.size();
    }

    public static void clearLocalAntiDeleteCache() {
        ensureLoaded();
        deletedMessageKeys.clear();
        editHistoryMap.clear();
        SharedPreferences prefs = getDeletedPrefs();
        if (prefs != null) {
            prefs.edit().clear().apply();
        }
    }

    public static String buildBugReport() {
        ensureLoaded();
        StringBuilder sb = new StringBuilder();
        sb.append("BradarGram Bug Report\n");
        sb.append("App: ").append(MOD_NAME).append(' ').append(MOD_VERSION).append(" (").append(MOD_VERSION_TAG).append(")\n");
        sb.append("Core: Telegram ").append(BuildVars.BUILD_VERSION_STRING).append('\n');
        sb.append("Package: ").append(ApplicationLoader.getApplicationId()).append('\n');
        sb.append("Device: ").append(android.os.Build.MANUFACTURER).append(' ').append(android.os.Build.MODEL).append('\n');
        sb.append("Android: ").append(android.os.Build.VERSION.RELEASE).append(" (SDK ").append(android.os.Build.VERSION.SDK_INT).append(")\n");
        sb.append("ABI: ").append(android.os.Build.SUPPORTED_ABIS != null && android.os.Build.SUPPORTED_ABIS.length > 0 ? android.os.Build.SUPPORTED_ABIS[0] : "unknown").append('\n');
        sb.append("UpdateChannel: ").append(updateChannel == UPDATE_CHANNEL_STABLE ? "Stable" : "Beta+Stable").append('\n');
        sb.append("Flags: ghost=").append(isGhostModeAllActive())
          .append(", antiDel=").append(saveDeletedMessages)
          .append(", editHist=").append(saveEditHistory)
          .append(", localPrem=").append(localPremium)
          .append(", confirmLinks=").append(confirmExternalLinks)
          .append(", hdPhoto=").append(SharedConfig.photoHighQualityDefault)
          .append(", voiceSpeed=").append(defaultVoiceSpeed)
          .append(", accent=").append(accentPreset)
          .append(", font=").append(fontStyle).append('\n');
        try {
            java.io.File logsDir = ApplicationLoader.getFilesDirFixed("logs");
            if (logsDir != null && logsDir.exists()) {
                java.io.File[] files = logsDir.listFiles((dir, name) -> name.endsWith(".txt") || name.endsWith(".log"));
                if (files != null && files.length > 0) {
                    java.util.Arrays.sort(files, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
                    java.io.File newest = files[0];
                    sb.append("\nLatest Log (").append(newest.getName()).append("):\n");
                    java.util.List<String> tail = new ArrayList<>();
                    try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader(newest))) {
                        String line;
                        while ((line = br.readLine()) != null) {
                            tail.add(line);
                            if (tail.size() > 25) {
                                tail.remove(0);
                            }
                        }
                    }
                    for (String line : tail) {
                        sb.append(line).append('\n');
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return sb.toString();
    }

    public static boolean isGhostModeAllActive() {
        ensureLoaded();
        return dontSendReadMessages && dontSendTyping && dontReadStories && dontReadVoiceMessages && stayOffline;
    }

    public static void setGhostModeAll(boolean enabled) {
        ensureLoaded();
        dontSendReadMessages = enabled;
        dontSendTyping = enabled;
        dontReadStories = enabled;
        dontReadVoiceMessages = enabled;
        stayOffline = enabled;
        SharedPreferences prefs = getPrefs();
        if (prefs != null) {
            prefs.edit()
                .putBoolean("dontSendReadMessages", enabled)
                .putBoolean("dontSendTyping", enabled)
                .putBoolean("dontReadStories", enabled)
                .putBoolean("dontReadVoiceMessages", enabled)
                .putBoolean("stayOffline", enabled)
                .apply();
        }
    }

    public static void markMessagesDeletedLocally(int account, long dialogId, List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        ensureLoaded();
        boolean changed = false;
        synchronized (deletedMessageKeys) {
            for (int i = 0; i < ids.size(); i++) {
                Integer id = ids.get(i);
                if (id != null && id != 0) {
                    String key = account + ":" + dialogId + ":" + id;
                    if (deletedMessageKeys.add(key)) {
                        changed = true;
                    }
                    // Also store wildcard dialog key for non-channel updates where dialogId == 0
                    if (dialogId != 0) {
                        deletedMessageKeys.add(account + ":0:" + id);
                    }
                }
            }
            if (changed) {
                SharedPreferences prefs = getDeletedPrefs();
                if (prefs != null) {
                    prefs.edit().putStringSet("deleted_keys", new HashSet<>(deletedMessageKeys)).apply();
                }
            }
        }
    }

    public static boolean isMessageDeleted(int account, long dialogId, int msgId) {
        if (!saveDeletedMessages || msgId == 0) {
            return false;
        }
        return deletedMessageKeys.contains(account + ":" + dialogId + ":" + msgId)
            || deletedMessageKeys.contains(account + ":0:" + msgId);
    }

    public static void recordMessageEdit(int account, long dialogId, int msgId, String oldText) {
        if (!saveEditHistory || msgId == 0 || TextUtils.isEmpty(oldText)) {
            return;
        }
        String key = account + ":" + dialogId + ":" + msgId;
        synchronized (editHistoryMap) {
            List<String> list = editHistoryMap.get(key);
            if (list == null) {
                list = new ArrayList<>();
                editHistoryMap.put(key, list);
            }
            if (list.isEmpty() || !oldText.equals(list.get(list.size() - 1))) {
                list.add(oldText);
                saveEditHistoryStore();
            }
        }
    }

    private static void saveEditHistoryStore() {
        SharedPreferences prefs = getDeletedPrefs();
        if (prefs == null) return;
        try {
            org.json.JSONObject obj = new org.json.JSONObject();
            synchronized (editHistoryMap) {
                for (Map.Entry<String, List<String>> e : editHistoryMap.entrySet()) {
                    obj.put(e.getKey(), new org.json.JSONArray(e.getValue()));
                }
            }
            prefs.edit().putString("edit_history_json", obj.toString()).apply();
        } catch (Exception ignored) {
        }
    }

    public static List<String> getDeletedKeysForAccount(int account) {
        String prefix = account + ":";
        List<String> out = new ArrayList<>();
        synchronized (deletedMessageKeys) {
            for (String k : deletedMessageKeys) {
                if (k != null && k.startsWith(prefix)) out.add(k);
            }
        }
        return out;
    }

    public static Map<String, List<String>> getEditHistoryForAccount(int account) {
        String prefix = account + ":";
        Map<String, List<String>> out = new HashMap<>();
        synchronized (editHistoryMap) {
            for (Map.Entry<String, List<String>> e : editHistoryMap.entrySet()) {
                if (e.getKey() != null && e.getKey().startsWith(prefix)) {
                    out.put(e.getKey(), new ArrayList<>(e.getValue()));
                }
            }
        }
        return out;
    }

    public static List<String> getEditHistory(int account, long dialogId, int msgId) {
        if (msgId == 0) {
            return Collections.emptyList();
        }
        String key = account + ":" + dialogId + ":" + msgId;
        synchronized (editHistoryMap) {
            List<String> list = editHistoryMap.get(key);
            if (list == null || list.isEmpty()) {
                return Collections.emptyList();
            }
            return new ArrayList<>(list);
        }
    }

    public static String estimateRegDate(long userId) {
        if (userId <= 0) {
            return "—";
        }
        final long[] ids = {
            100000000L, 200000000L, 350000000L, 550000000L, 800000000L,
            1150000000L, 1600000000L, 2100000000L, 5200000000L, 6100000000L,
            6800000000L, 7400000000L, 8100000000L
        };
        final String[] dates = {
            "~2013–2014", "~2015", "~2016", "~2017", "~2018",
            "~2019", "~2020", "~2021", "~2022", "~2023",
            "~2024", "~2025", "~2026"
        };
        for (int i = 0; i < ids.length; i++) {
            if (userId <= ids[i]) {
                return dates[i];
            }
        }
        return "~2026+";
    }

    public static boolean isDefaultConfig() {
        ensureLoaded();
        return modAccountConnected
            && showModBadge
            && !hideStoriesInDialogs
            && !showExactNumbers
            && !showTimeWithSeconds
            && !compactChatList
            && !disableBlur
            && !hideFloatingButtonInDialogs
            && !hideSponsoredMessages
            && bubbleRadiusOverride == -1
            && navBarStyle == NAV_BAR_STYLE_PILL
            && useMaterial3Player
            && avatarRadiusDp == 28
            && !hideAvatarsInDialogs
            && !hideAvatarsInGroups
            && !hideAvatarInSettings
            && !disableStoriesRing
            && !avatarBorderEnabled
            && avatarBorderShape == BORDER_SHAPE_AUTO
            && avatarBorderStyle == BORDER_STYLE_SOLID
            && avatarBorderColorPreset == BORDER_COLOR_ACCENT
            && avatarBorderWidthDp == 2
            && fontStyle == FONT_STYLE_DEFAULT
            && boldChatTitles
            && !monospaceTimestamps
            && !iconEditedLabel
            && !disableEmojiStatuses
            && !hideKeyboardOnScroll
            && !disableNextChannel
            && !confirmSendStickers
            && !confirmSendVoice
            && !confirmCalls
            && !showMessageId
            && !forwardWithoutQuote
            && !disableProximitySensor
            && !disableAutoPlayGifs
            && doubleTapAction == DOUBLE_TAP_REACTION
            && !hideAllChatsTab
            && !hideArchiveInDialogs
            && !hideTabsUnreadCounters
            && !confirmExitApp
            && !hideNewsTab
            && !hideContactsTab
            && !dontSendReadMessages
            && !dontSendTyping
            && !dontReadStories
            && !dontReadVoiceMessages
            && !stayOffline
            && !saveDeletedMessages
            && !saveEditHistory
            && !disableScreenshots
            && !hidePhoneNumber
            && showUserIdInProfile
            && showDcIdInProfile
            && showRegDateInProfile
            && !localPremium
            && accentPreset == ACCENT_EMERALD
            && updateChannel == UPDATE_CHANNEL_BETA
            && autoCheckUpdatesOnStart
            && !hideInputGiftButton
            && !confirmExternalLinks
            && !translateNoLimitUI
            && Math.abs(defaultVoiceSpeed - 1.0f) < 0.01f
            && !disableVoiceAutoPauseOnScroll
            && saveDeletedMedia
            && !antiTimerMedia
            && chatListEnterAnim
            && chatListScrollAnim
            && chatListAnimStyle == 0
            && hiddenChatsBiometric;
    }

    public static synchronized void resetToDefaults() {
        int savedApiId = customApiId;
        String savedApiHash = customApiHash;
        SharedPreferences prefs = getPrefs();
        if (prefs != null) {
            SharedPreferences.Editor editor = prefs.edit().clear();
            if (savedApiId > 0 && !TextUtils.isEmpty(savedApiHash)) {
                editor.putInt("customApiId", savedApiId);
                editor.putString("customApiHash", savedApiHash);
            }
            editor.apply();
        }
        loaded = false;
        modAccountConnected = true;
        showModBadge = true;
        hideStoriesInDialogs = false;
        showExactNumbers = false;
        showTimeWithSeconds = false;
        compactChatList = false;
        disableBlur = false;
        hideFloatingButtonInDialogs = false;
        hideSponsoredMessages = false;
        bubbleRadiusOverride = -1;
        navBarStyle = NAV_BAR_STYLE_PILL;
        useMaterial3Player = true;
        m3BgStyle = 1;
        m3CoverRadiusMode = 0;
        m3SquigglySeekbar = true;
        m3CarouselGestures = true;
        m3SwipeToDismiss = true;
        m3Haptics = true;
        m3ShowLyricsButton = true;
        m3FadeOnPause = true;
        m3EqPreset = 0;
        m3EqBassBoost = 0;
        m3EqBands = "0,0,0,0,0";
        avatarRadiusDp = 28;
        hideAvatarsInDialogs = false;
        hideAvatarsInGroups = false;
        hideAvatarInSettings = false;
        disableStoriesRing = false;
        avatarBorderEnabled = false;
        avatarBorderShape = BORDER_SHAPE_AUTO;
        avatarBorderStyle = BORDER_STYLE_SOLID;
        avatarBorderColorPreset = BORDER_COLOR_ACCENT;
        avatarBorderWidthDp = 2;
        fontStyle = FONT_STYLE_DEFAULT;
        boldChatTitles = true;
        monospaceTimestamps = false;
        iconEditedLabel = false;
        disableEmojiStatuses = false;
        hideKeyboardOnScroll = false;
        disableNextChannel = false;
        confirmSendStickers = false;
        confirmSendVoice = false;
        confirmCalls = false;
        showMessageId = false;
        forwardWithoutQuote = false;
        disableProximitySensor = false;
        disableAutoPlayGifs = false;
        doubleTapAction = DOUBLE_TAP_REACTION;
        hideAllChatsTab = false;
        hideArchiveInDialogs = false;
        hideTabsUnreadCounters = false;
        confirmExitApp = false;
        hideNewsTab = false;
        hideContactsTab = false;
        dontSendReadMessages = false;
        dontSendTyping = false;
        dontReadStories = false;
        dontReadVoiceMessages = false;
        stayOffline = false;
        saveDeletedMessages = false;
        saveEditHistory = false;
        disableScreenshots = false;
        hidePhoneNumber = false;
        showUserIdInProfile = true;
        showDcIdInProfile = true;
        showRegDateInProfile = true;
        localPremium = false;
        accentPreset = ACCENT_EMERALD;
        updateChannel = UPDATE_CHANNEL_BETA;
        autoCheckUpdatesOnStart = true;
        lastUpdateCheckMs = 0L;
        hideInputGiftButton = false;
        confirmExternalLinks = false;
        translateNoLimitUI = false;
        defaultVoiceSpeed = 1.0f;
        disableVoiceAutoPauseOnScroll = false;
        saveDeletedMedia = true;
        antiTimerMedia = false;
        chatListEnterAnim = true;
        chatListScrollAnim = true;
        chatListAnimStyle = 0;
        hiddenChatsBiometric = true;
        hiddenChatsPinHash = "";
        ghostExcludedDialogs.clear();
        hiddenDialogs.clear();
        customApiId = savedApiId;
        customApiHash = savedApiHash;
        loaded = true;
    }

    public static boolean hasCustomApiCredentials() {
        ensureLoaded();
        return customApiId > 0 && !TextUtils.isEmpty(customApiHash);
    }

    public static int getEffectiveApiId() {
        ensureLoaded();
        return hasCustomApiCredentials() ? customApiId : BuildVars.APP_ID;
    }

    public static String getEffectiveApiHash() {
        ensureLoaded();
        return hasCustomApiCredentials() ? customApiHash : BuildVars.APP_HASH;
    }

    public static synchronized void setCustomApiCredentials(int apiId, String apiHash) {
        ensureLoaded();
        customApiId = apiId;
        customApiHash = apiHash != null ? apiHash.trim() : "";
        SharedPreferences prefs = getPrefs();
        if (prefs != null) {
            prefs.edit()
                .putInt("customApiId", customApiId)
                .putString("customApiHash", customApiHash)
                .apply();
        }
    }

    public static String exportToJson() {
        ensureLoaded();
        try {
            JSONObject obj = new JSONObject();
            obj.put("mod", "BradarGram");
            obj.put("version", MOD_VERSION);
            obj.put("hideStoriesInDialogs", hideStoriesInDialogs);
            obj.put("showExactNumbers", showExactNumbers);
            obj.put("showTimeWithSeconds", showTimeWithSeconds);
            obj.put("compactChatList", compactChatList);
            obj.put("disableBlur", disableBlur);
            obj.put("hideFloatingButtonInDialogs", hideFloatingButtonInDialogs);
            obj.put("hideSponsoredMessages", hideSponsoredMessages);
            obj.put("bubbleRadiusOverride", bubbleRadiusOverride);
            obj.put("navBarStyle", navBarStyle);
            obj.put("useMaterial3Player", useMaterial3Player);
            obj.put("m3BgStyle", m3BgStyle);
            obj.put("m3CoverRadiusMode", m3CoverRadiusMode);
            obj.put("m3SquigglySeekbar", m3SquigglySeekbar);
            obj.put("m3CarouselGestures", m3CarouselGestures);
            obj.put("m3SwipeToDismiss", m3SwipeToDismiss);
            obj.put("m3Haptics", m3Haptics);
            obj.put("m3ShowLyricsButton", m3ShowLyricsButton);
            obj.put("m3FadeOnPause", m3FadeOnPause);
            obj.put("m3EqPreset", m3EqPreset);
            obj.put("m3EqBassBoost", m3EqBassBoost);
            obj.put("m3EqBands", m3EqBands);
            obj.put("avatarRadiusDp", avatarRadiusDp);
            obj.put("hideAvatarsInDialogs", hideAvatarsInDialogs);
            obj.put("hideAvatarsInGroups", hideAvatarsInGroups);
            obj.put("hideAvatarInSettings", hideAvatarInSettings);
            obj.put("disableStoriesRing", disableStoriesRing);
            obj.put("avatarBorderEnabled", avatarBorderEnabled);
            obj.put("avatarBorderShape", avatarBorderShape);
            obj.put("avatarBorderStyle", avatarBorderStyle);
            obj.put("avatarBorderColorPreset", avatarBorderColorPreset);
            obj.put("avatarBorderWidthDp", avatarBorderWidthDp);
            obj.put("fontStyle", fontStyle);
            obj.put("boldChatTitles", boldChatTitles);
            obj.put("monospaceTimestamps", monospaceTimestamps);
            obj.put("iconEditedLabel", iconEditedLabel);
            obj.put("disableEmojiStatuses", disableEmojiStatuses);
            obj.put("hideKeyboardOnScroll", hideKeyboardOnScroll);
            obj.put("disableNextChannel", disableNextChannel);
            obj.put("confirmSendStickers", confirmSendStickers);
            obj.put("confirmSendVoice", confirmSendVoice);
            obj.put("confirmCalls", confirmCalls);
            obj.put("showMessageId", showMessageId);
            obj.put("forwardWithoutQuote", forwardWithoutQuote);
            obj.put("disableProximitySensor", disableProximitySensor);
            obj.put("disableAutoPlayGifs", disableAutoPlayGifs);
            obj.put("doubleTapAction", doubleTapAction);
            obj.put("hideAllChatsTab", hideAllChatsTab);
            obj.put("hideArchiveInDialogs", hideArchiveInDialogs);
            obj.put("hideTabsUnreadCounters", hideTabsUnreadCounters);
            obj.put("confirmExitApp", confirmExitApp);
            obj.put("hideNewsTab", hideNewsTab);
            obj.put("hideContactsTab", hideContactsTab);
            obj.put("dontSendReadMessages", dontSendReadMessages);
            obj.put("dontSendTyping", dontSendTyping);
            obj.put("dontReadStories", dontReadStories);
            obj.put("dontReadVoiceMessages", dontReadVoiceMessages);
            obj.put("stayOffline", stayOffline);
            obj.put("saveDeletedMessages", saveDeletedMessages);
            obj.put("saveEditHistory", saveEditHistory);
            obj.put("disableScreenshots", disableScreenshots);
            obj.put("hidePhoneNumber", hidePhoneNumber);
            obj.put("showUserIdInProfile", showUserIdInProfile);
            obj.put("showDcIdInProfile", showDcIdInProfile);
            obj.put("showRegDateInProfile", showRegDateInProfile);
            obj.put("localPremium", localPremium);
            obj.put("accentPreset", accentPreset);
            obj.put("updateChannel", updateChannel);
            obj.put("autoCheckUpdatesOnStart", autoCheckUpdatesOnStart);
            obj.put("hideInputGiftButton", hideInputGiftButton);
            obj.put("confirmExternalLinks", confirmExternalLinks);
            obj.put("translateNoLimitUI", translateNoLimitUI);
            obj.put("defaultVoiceSpeed", (double) defaultVoiceSpeed);
            obj.put("disableVoiceAutoPauseOnScroll", disableVoiceAutoPauseOnScroll);
            obj.put("saveDeletedMedia", saveDeletedMedia);
            obj.put("antiTimerMedia", antiTimerMedia);
            obj.put("chatListEnterAnim", chatListEnterAnim);
            obj.put("chatListScrollAnim", chatListScrollAnim);
            obj.put("chatListAnimStyle", chatListAnimStyle);
            obj.put("hiddenChatsBiometric", hiddenChatsBiometric);
            return obj.toString(2);
        } catch (Exception e) {
            FileLog.e(e);
            return "{}";
        }
    }

    public static synchronized boolean importFromJson(String json) {
        if (json == null || json.trim().isEmpty()) {
            return false;
        }
        try {
            JSONObject obj = new JSONObject(json.trim());
            if (!obj.has("mod") && !obj.has("avatarRadiusDp") && !obj.has("dontSendReadMessages")) {
                return false;
            }
            hideStoriesInDialogs = obj.optBoolean("hideStoriesInDialogs", hideStoriesInDialogs);
            showExactNumbers = obj.optBoolean("showExactNumbers", showExactNumbers);
            showTimeWithSeconds = obj.optBoolean("showTimeWithSeconds", showTimeWithSeconds);
            compactChatList = obj.optBoolean("compactChatList", compactChatList);
            disableBlur = obj.optBoolean("disableBlur", disableBlur);
            hideFloatingButtonInDialogs = obj.optBoolean("hideFloatingButtonInDialogs", hideFloatingButtonInDialogs);
            hideSponsoredMessages = obj.optBoolean("hideSponsoredMessages", hideSponsoredMessages);
            bubbleRadiusOverride = obj.optInt("bubbleRadiusOverride", bubbleRadiusOverride);
            navBarStyle = Math.max(0, Math.min(1, obj.optInt("navBarStyle", navBarStyle)));
            useMaterial3Player = obj.optBoolean("useMaterial3Player", useMaterial3Player);
            m3BgStyle = Math.max(0, Math.min(3, obj.optInt("m3BgStyle", m3BgStyle)));
            m3CoverRadiusMode = Math.max(0, Math.min(2, obj.optInt("m3CoverRadiusMode", m3CoverRadiusMode)));
            m3SquigglySeekbar = obj.optBoolean("m3SquigglySeekbar", m3SquigglySeekbar);
            m3CarouselGestures = obj.optBoolean("m3CarouselGestures", m3CarouselGestures);
            m3SwipeToDismiss = obj.optBoolean("m3SwipeToDismiss", m3SwipeToDismiss);
            m3Haptics = obj.optBoolean("m3Haptics", m3Haptics);
            m3ShowLyricsButton = obj.optBoolean("m3ShowLyricsButton", m3ShowLyricsButton);
            m3FadeOnPause = obj.optBoolean("m3FadeOnPause", m3FadeOnPause);
            m3EqPreset = Math.max(0, Math.min(5, obj.optInt("m3EqPreset", m3EqPreset)));
            m3EqBassBoost = Math.max(0, Math.min(1000, obj.optInt("m3EqBassBoost", m3EqBassBoost)));
            m3EqBands = obj.optString("m3EqBands", m3EqBands);
            if (bubbleRadiusOverride >= 0) {
                SharedConfig.bubbleRadius = bubbleRadiusOverride;
            }
            avatarRadiusDp = Math.max(0, Math.min(28, obj.optInt("avatarRadiusDp", avatarRadiusDp)));
            hideAvatarsInDialogs = obj.optBoolean("hideAvatarsInDialogs", hideAvatarsInDialogs);
            hideAvatarsInGroups = obj.optBoolean("hideAvatarsInGroups", hideAvatarsInGroups);
            hideAvatarInSettings = obj.optBoolean("hideAvatarInSettings", hideAvatarInSettings);
            disableStoriesRing = obj.optBoolean("disableStoriesRing", disableStoriesRing);
            avatarBorderEnabled = obj.optBoolean("avatarBorderEnabled", avatarBorderEnabled);
            avatarBorderShape = Math.max(0, Math.min(3, obj.optInt("avatarBorderShape", avatarBorderShape)));
            avatarBorderStyle = Math.max(0, Math.min(3, obj.optInt("avatarBorderStyle", avatarBorderStyle)));
            avatarBorderColorPreset = Math.max(0, Math.min(6, obj.optInt("avatarBorderColorPreset", avatarBorderColorPreset)));
            avatarBorderWidthDp = Math.max(1, Math.min(5, obj.optInt("avatarBorderWidthDp", avatarBorderWidthDp)));
            fontStyle = Math.max(0, Math.min(3, obj.optInt("fontStyle", fontStyle)));
            boldChatTitles = obj.optBoolean("boldChatTitles", boldChatTitles);
            monospaceTimestamps = obj.optBoolean("monospaceTimestamps", monospaceTimestamps);
            iconEditedLabel = obj.optBoolean("iconEditedLabel", iconEditedLabel);
            disableEmojiStatuses = obj.optBoolean("disableEmojiStatuses", disableEmojiStatuses);
            hideKeyboardOnScroll = obj.optBoolean("hideKeyboardOnScroll", hideKeyboardOnScroll);
            disableNextChannel = obj.optBoolean("disableNextChannel", disableNextChannel);
            confirmSendStickers = obj.optBoolean("confirmSendStickers", confirmSendStickers);
            confirmSendVoice = obj.optBoolean("confirmSendVoice", confirmSendVoice);
            confirmCalls = obj.optBoolean("confirmCalls", confirmCalls);
            showMessageId = obj.optBoolean("showMessageId", showMessageId);
            forwardWithoutQuote = obj.optBoolean("forwardWithoutQuote", forwardWithoutQuote);
            disableProximitySensor = obj.optBoolean("disableProximitySensor", disableProximitySensor);
            disableAutoPlayGifs = obj.optBoolean("disableAutoPlayGifs", disableAutoPlayGifs);
            doubleTapAction = Math.max(0, Math.min(4, obj.optInt("doubleTapAction", doubleTapAction)));
            hideAllChatsTab = obj.optBoolean("hideAllChatsTab", hideAllChatsTab);
            hideArchiveInDialogs = obj.optBoolean("hideArchiveInDialogs", hideArchiveInDialogs);
            hideTabsUnreadCounters = obj.optBoolean("hideTabsUnreadCounters", hideTabsUnreadCounters);
            confirmExitApp = obj.optBoolean("confirmExitApp", confirmExitApp);
            hideNewsTab = obj.optBoolean("hideNewsTab", hideNewsTab);
            hideContactsTab = obj.optBoolean("hideContactsTab", hideContactsTab);
            dontSendReadMessages = obj.optBoolean("dontSendReadMessages", dontSendReadMessages);
            dontSendTyping = obj.optBoolean("dontSendTyping", dontSendTyping);
            dontReadStories = obj.optBoolean("dontReadStories", dontReadStories);
            dontReadVoiceMessages = obj.optBoolean("dontReadVoiceMessages", dontReadVoiceMessages);
            stayOffline = obj.optBoolean("stayOffline", stayOffline);
            saveDeletedMessages = obj.optBoolean("saveDeletedMessages", saveDeletedMessages);
            saveEditHistory = obj.optBoolean("saveEditHistory", saveEditHistory);
            disableScreenshots = obj.optBoolean("disableScreenshots", disableScreenshots);
            hidePhoneNumber = obj.optBoolean("hidePhoneNumber", hidePhoneNumber);
            showUserIdInProfile = obj.optBoolean("showUserIdInProfile", showUserIdInProfile);
            showDcIdInProfile = obj.optBoolean("showDcIdInProfile", showDcIdInProfile);
            showRegDateInProfile = obj.optBoolean("showRegDateInProfile", showRegDateInProfile);
            localPremium = obj.optBoolean("localPremium", localPremium);
            accentPreset = Math.max(-1, Math.min(4, obj.optInt("accentPreset", accentPreset)));
            updateChannel = Math.max(0, Math.min(1, obj.optInt("updateChannel", updateChannel)));
            autoCheckUpdatesOnStart = obj.optBoolean("autoCheckUpdatesOnStart", autoCheckUpdatesOnStart);
            hideInputGiftButton = obj.optBoolean("hideInputGiftButton", hideInputGiftButton);
            confirmExternalLinks = obj.optBoolean("confirmExternalLinks", confirmExternalLinks);
            translateNoLimitUI = obj.optBoolean("translateNoLimitUI", translateNoLimitUI);
            defaultVoiceSpeed = (float) obj.optDouble("defaultVoiceSpeed", defaultVoiceSpeed);
            disableVoiceAutoPauseOnScroll = obj.optBoolean("disableVoiceAutoPauseOnScroll", disableVoiceAutoPauseOnScroll);
            saveDeletedMedia = obj.optBoolean("saveDeletedMedia", saveDeletedMedia);
            antiTimerMedia = obj.optBoolean("antiTimerMedia", antiTimerMedia);
            chatListEnterAnim = obj.optBoolean("chatListEnterAnim", chatListEnterAnim);
            chatListScrollAnim = obj.optBoolean("chatListScrollAnim", chatListScrollAnim);
            chatListAnimStyle = Math.max(0, Math.min(2, obj.optInt("chatListAnimStyle", chatListAnimStyle)));
            hiddenChatsBiometric = obj.optBoolean("hiddenChatsBiometric", hiddenChatsBiometric);

            SharedPreferences prefs = getPrefs();
            if (prefs != null) {
                prefs.edit()
                    .putBoolean("hideStoriesInDialogs", hideStoriesInDialogs)
                    .putBoolean("showExactNumbers", showExactNumbers)
                    .putBoolean("showTimeWithSeconds", showTimeWithSeconds)
                    .putBoolean("compactChatList", compactChatList)
                    .putBoolean("disableBlur", disableBlur)
                    .putBoolean("hideFloatingButtonInDialogs", hideFloatingButtonInDialogs)
                    .putBoolean("hideSponsoredMessages", hideSponsoredMessages)
                    .putInt("bubbleRadiusOverride", bubbleRadiusOverride)
                    .putInt("navBarStyle", navBarStyle)
                    .putBoolean("useMaterial3Player", useMaterial3Player)
                    .putInt("m3BgStyle", m3BgStyle)
                    .putInt("m3CoverRadiusMode", m3CoverRadiusMode)
                    .putBoolean("m3SquigglySeekbar", m3SquigglySeekbar)
                    .putBoolean("m3CarouselGestures", m3CarouselGestures)
                    .putBoolean("m3SwipeToDismiss", m3SwipeToDismiss)
                    .putBoolean("m3Haptics", m3Haptics)
                    .putBoolean("m3ShowLyricsButton", m3ShowLyricsButton)
                    .putBoolean("m3FadeOnPause", m3FadeOnPause)
                    .putInt("m3EqPreset", m3EqPreset)
                    .putInt("m3EqBassBoost", m3EqBassBoost)
                    .putString("m3EqBands", m3EqBands)
                    .putInt("avatarRadiusDp", avatarRadiusDp)
                    .putBoolean("hideAvatarsInDialogs", hideAvatarsInDialogs)
                    .putBoolean("hideAvatarsInGroups", hideAvatarsInGroups)
                    .putBoolean("hideAvatarInSettings", hideAvatarInSettings)
                    .putBoolean("disableStoriesRing", disableStoriesRing)
                    .putBoolean("avatarBorderEnabled", avatarBorderEnabled)
                    .putInt("avatarBorderShape", avatarBorderShape)
                    .putInt("avatarBorderStyle", avatarBorderStyle)
                    .putInt("avatarBorderColorPreset", avatarBorderColorPreset)
                    .putInt("avatarBorderWidthDp", avatarBorderWidthDp)
                    .putInt("fontStyle", fontStyle)
                    .putBoolean("boldChatTitles", boldChatTitles)
                    .putBoolean("monospaceTimestamps", monospaceTimestamps)
                    .putBoolean("iconEditedLabel", iconEditedLabel)
                    .putBoolean("disableEmojiStatuses", disableEmojiStatuses)
                    .putBoolean("hideKeyboardOnScroll", hideKeyboardOnScroll)
                    .putBoolean("disableNextChannel", disableNextChannel)
                    .putBoolean("confirmSendStickers", confirmSendStickers)
                    .putBoolean("confirmSendVoice", confirmSendVoice)
                    .putBoolean("confirmCalls", confirmCalls)
                    .putBoolean("showMessageId", showMessageId)
                    .putBoolean("forwardWithoutQuote", forwardWithoutQuote)
                    .putBoolean("disableProximitySensor", disableProximitySensor)
                    .putBoolean("disableAutoPlayGifs", disableAutoPlayGifs)
                    .putInt("doubleTapAction", doubleTapAction)
                    .putBoolean("hideAllChatsTab", hideAllChatsTab)
                    .putBoolean("hideArchiveInDialogs", hideArchiveInDialogs)
                    .putBoolean("hideTabsUnreadCounters", hideTabsUnreadCounters)
                    .putBoolean("confirmExitApp", confirmExitApp)
                    .putBoolean("hideNewsTab", hideNewsTab)
                    .putBoolean("hideContactsTab", hideContactsTab)
                    .putBoolean("dontSendReadMessages", dontSendReadMessages)
                    .putBoolean("dontSendTyping", dontSendTyping)
                    .putBoolean("dontReadStories", dontReadStories)
                    .putBoolean("dontReadVoiceMessages", dontReadVoiceMessages)
                    .putBoolean("stayOffline", stayOffline)
                    .putBoolean("saveDeletedMessages", saveDeletedMessages)
                    .putBoolean("saveEditHistory", saveEditHistory)
                    .putBoolean("disableScreenshots", disableScreenshots)
                    .putBoolean("hidePhoneNumber", hidePhoneNumber)
                    .putBoolean("showUserIdInProfile", showUserIdInProfile)
                    .putBoolean("showDcIdInProfile", showDcIdInProfile)
                    .putBoolean("showRegDateInProfile", showRegDateInProfile)
                    .putBoolean("localPremium", localPremium)
                    .putInt("accentPreset", accentPreset)
                    .putInt("updateChannel", updateChannel)
                    .putBoolean("autoCheckUpdatesOnStart", autoCheckUpdatesOnStart)
                    .putBoolean("hideInputGiftButton", hideInputGiftButton)
                    .putBoolean("confirmExternalLinks", confirmExternalLinks)
                    .putBoolean("translateNoLimitUI", translateNoLimitUI)
                    .putFloat("defaultVoiceSpeed", defaultVoiceSpeed)
                    .putBoolean("disableVoiceAutoPauseOnScroll", disableVoiceAutoPauseOnScroll)
                    .putBoolean("saveDeletedMedia", saveDeletedMedia)
                    .putBoolean("antiTimerMedia", antiTimerMedia)
                    .putBoolean("chatListEnterAnim", chatListEnterAnim)
                    .putBoolean("chatListScrollAnim", chatListScrollAnim)
                    .putInt("chatListAnimStyle", chatListAnimStyle)
                    .putBoolean("hiddenChatsBiometric", hiddenChatsBiometric)
                    .apply();
            }
            loaded = true;
            return true;
        } catch (Exception e) {
            FileLog.e(e);
            return false;
        }
    }

    public static int getAvatarRoundRadiusDp() {
        ensureLoaded();
        return Math.max(0, Math.min(28, avatarRadiusDp));
    }

    public static boolean isLocalPremiumEnabled() {
        ensureLoaded();
        return localPremium;
    }

    public static boolean isClassicNavBar() {
        ensureLoaded();
        return navBarStyle == NAV_BAR_STYLE_CLASSIC;
    }
}
