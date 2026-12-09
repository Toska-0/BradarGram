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

    public static final String MOD_VERSION = "0.1.0 beta build";
    public static final String MOD_VERSION_TAG = "v0.1.0-beta";
    public static final String GITHUB_REPO = "Toska-0/BradarGram";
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

    // Avatars (Аватарки)
    public static int avatarRadiusDp = 28; // 0..28 dp
    public static boolean hideAvatarsInDialogs = false;
    public static boolean hideAvatarsInGroups = false;
    public static boolean hideAvatarInSettings = false;
    public static boolean disableStoriesRing = false;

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

    // Custom Telegram API credentials
    public static int customApiId = 0;
    public static String customApiHash = "";

    // In-memory + persisted local anti-delete & edit history stores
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

        customApiId = prefs.getInt("customApiId", 0);
        customApiHash = prefs.getString("customApiHash", "");

        if (bubbleRadiusOverride >= 0) {
            SharedConfig.bubbleRadius = bubbleRadiusOverride;
        }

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
            }
        }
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
            && avatarRadiusDp == 28
            && !hideAvatarsInDialogs
            && !hideAvatarsInGroups
            && !hideAvatarInSettings
            && !disableStoriesRing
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
            && showRegDateInProfile;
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
        avatarRadiusDp = 28;
        hideAvatarsInDialogs = false;
        hideAvatarsInGroups = false;
        hideAvatarInSettings = false;
        disableStoriesRing = false;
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
            obj.put("avatarRadiusDp", avatarRadiusDp);
            obj.put("hideAvatarsInDialogs", hideAvatarsInDialogs);
            obj.put("hideAvatarsInGroups", hideAvatarsInGroups);
            obj.put("hideAvatarInSettings", hideAvatarInSettings);
            obj.put("disableStoriesRing", disableStoriesRing);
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
            if (bubbleRadiusOverride >= 0) {
                SharedConfig.bubbleRadius = bubbleRadiusOverride;
            }
            avatarRadiusDp = Math.max(0, Math.min(28, obj.optInt("avatarRadiusDp", avatarRadiusDp)));
            hideAvatarsInDialogs = obj.optBoolean("hideAvatarsInDialogs", hideAvatarsInDialogs);
            hideAvatarsInGroups = obj.optBoolean("hideAvatarsInGroups", hideAvatarsInGroups);
            hideAvatarInSettings = obj.optBoolean("hideAvatarInSettings", hideAvatarInSettings);
            disableStoriesRing = obj.optBoolean("disableStoriesRing", disableStoriesRing);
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
                    .putInt("avatarRadiusDp", avatarRadiusDp)
                    .putBoolean("hideAvatarsInDialogs", hideAvatarsInDialogs)
                    .putBoolean("hideAvatarsInGroups", hideAvatarsInGroups)
                    .putBoolean("hideAvatarInSettings", hideAvatarInSettings)
                    .putBoolean("disableStoriesRing", disableStoriesRing)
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
}
