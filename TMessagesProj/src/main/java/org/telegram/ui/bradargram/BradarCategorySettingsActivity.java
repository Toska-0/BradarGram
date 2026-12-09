package org.telegram.ui.bradargram;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.LocaleController.getString;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.SharedConfig;
import org.telegram.messenger.bradargram.BradarConfig;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Cells.RadioCell;
import org.telegram.ui.Cells.TextCheckCell;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.SeekBarView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalRecyclerView;
import org.telegram.ui.LaunchActivity;

import java.util.ArrayList;

/**
 * Category settings screen for all 7 BradarGram categories:
 * Appearance, Avatars (with live radius preview slider), Typography, Chats, Navigation, Privacy, Profile.
 */
public class BradarCategorySettingsActivity extends BaseFragment {

    public static final int CATEGORY_APPEARANCE = 1;
    public static final int CATEGORY_AVATARS = 2;
    public static final int CATEGORY_TYPOGRAPHY = 3;
    public static final int CATEGORY_CHATS = 4;
    public static final int CATEGORY_PRIVACY = 5;
    public static final int CATEGORY_PROFILE = 6;
    public static final int CATEGORY_NAVIGATION = 7;

    // Appearance
    private static final int ID_HIDE_STORIES = 101;
    private static final int ID_EXACT_NUMBERS = 102;
    private static final int ID_TIME_SECONDS = 103;
    private static final int ID_COMPACT_CHATS = 104;
    private static final int ID_DISABLE_BLUR = 105;
    private static final int ID_HIDE_FAB_DIALOGS = 106;
    private static final int ID_HIDE_SPONSORED = 107;
    private static final int ID_BUBBLE_RADIUS = 108;

    // Avatars
    private static final int ID_HIDE_AVATARS_DIALOGS = 201;
    private static final int ID_HIDE_AVATARS_GROUPS = 202;
    private static final int ID_HIDE_AVATAR_SETTINGS = 203;
    private static final int ID_DISABLE_STORIES_RING = 204;

    // Typography
    private static final int ID_FONT_DEFAULT = 301;
    private static final int ID_FONT_SYSTEM = 302;
    private static final int ID_FONT_SERIF = 303;
    private static final int ID_FONT_MONO = 304;
    private static final int ID_BOLD_CHAT_TITLES = 305;
    private static final int ID_MONO_TIMESTAMPS = 306;
    private static final int ID_ICON_EDITED = 307;
    private static final int ID_DISABLE_EMOJI_STATUS = 308;
    private static final int ID_CHAT_FONT_SIZE = 309;

    // Chats
    private static final int ID_DOUBLE_TAP_ACTION = 400;
    private static final int ID_HIDE_KEYBOARD_SCROLL = 401;
    private static final int ID_DISABLE_NEXT_CHANNEL = 402;
    private static final int ID_SHOW_MESSAGE_ID = 403;
    private static final int ID_CONFIRM_STICKERS = 404;
    private static final int ID_CONFIRM_VOICE = 405;
    private static final int ID_CONFIRM_CALLS = 406;
    private static final int ID_FORWARD_NO_QUOTE = 407;
    private static final int ID_DISABLE_PROXIMITY = 408;
    private static final int ID_DISABLE_AUTOPLAY_GIF = 409;

    // Privacy
    private static final int ID_GHOST_MASTER = 500;
    private static final int ID_DONT_READ_MESSAGES = 501;
    private static final int ID_DONT_SEND_TYPING = 502;
    private static final int ID_DONT_READ_STORIES = 503;
    private static final int ID_DONT_READ_VOICE = 504;
    private static final int ID_STAY_OFFLINE = 505;
    private static final int ID_SAVE_DELETED = 506;
    private static final int ID_SAVE_EDIT_HISTORY = 507;
    private static final int ID_DISABLE_SCREENSHOTS = 508;

    // Profile
    private static final int ID_HIDE_PHONE = 601;
    private static final int ID_SHOW_USER_ID = 602;
    private static final int ID_SHOW_DC_ID = 603;
    private static final int ID_SHOW_REG_DATE = 604;

    // Navigation
    private static final int ID_HIDE_ALL_CHATS_TAB = 701;
    private static final int ID_HIDE_ARCHIVE = 702;
    private static final int ID_HIDE_TABS_COUNTERS = 703;
    private static final int ID_CONFIRM_EXIT = 704;

    private final int category;
    private UniversalRecyclerView listView;
    private AvatarRadiusEditorView avatarEditorView;

    public BradarCategorySettingsActivity(int category) {
        this.category = category;
    }

    @Override
    protected boolean useSimpleActionBar() {
        return true;
    }

    @Override
    public boolean isSupportEdgeToEdge() {
        return true;
    }

    @Override
    public View createView(Context context) {
        BradarConfig.ensureLoaded();
        setHasOwnBackground(true);
        simpleActionBar.setBackButtonImage(parentLayout != null && parentLayout.isRightLayout() ? R.drawable.ic_ab_close : R.drawable.ic_ab_back);
        simpleActionBar.setTitle(getCategoryTitle());
        simpleActionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

        if (category == CATEGORY_AVATARS) {
            avatarEditorView = new AvatarRadiusEditorView(context, resourceProvider, () ->
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.dialogsNeedReload)
            );
        }

        FrameLayout contentView = new FrameLayout(context);
        listView = new UniversalRecyclerView(this, this::fillItems, this::onItemClick, null);
        listView.setSections();
        listView.setSectionsDrawBackground(true);
        listView.adapter.setApplyBackground(false);
        listView.setClipToPadding(false);
        contentView.addView(listView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        return fragmentView = contentView;
    }

    @Override
    protected RecyclerListView getListViewForSimpleGlass() {
        return listView;
    }

    private CharSequence getCategoryTitle() {
        switch (category) {
            case CATEGORY_APPEARANCE:
                return getString(R.string.BradarCatAppearance);
            case CATEGORY_AVATARS:
                return getString(R.string.BradarCatAvatars);
            case CATEGORY_TYPOGRAPHY:
                return getString(R.string.BradarCatTypography);
            case CATEGORY_CHATS:
                return getString(R.string.BradarCatChats);
            case CATEGORY_NAVIGATION:
                return getString(R.string.BradarCatNavigation);
            case CATEGORY_PRIVACY:
                return getString(R.string.BradarCatPrivacyShort);
            case CATEGORY_PROFILE:
                return getString(R.string.BradarCatProfile);
            default:
                return getString(R.string.BradarSettingsTitle);
        }
    }

    private void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        BradarConfig.ensureLoaded();
        switch (category) {
            case CATEGORY_APPEARANCE:
                items.add(UItem.asHeader(getString(R.string.BradarHeaderInterface)));
                items.add(UItem.asCheck(ID_HIDE_STORIES, getString(R.string.BradarOptHideStories)).setChecked(BradarConfig.hideStoriesInDialogs));
                items.add(UItem.asCheck(ID_HIDE_FAB_DIALOGS, getString(R.string.BradarOptHideFabDialogs)).setChecked(BradarConfig.hideFloatingButtonInDialogs));
                items.add(UItem.asCheck(ID_HIDE_SPONSORED, getString(R.string.BradarOptHideSponsored)).setChecked(BradarConfig.hideSponsoredMessages));
                items.add(UItem.asCheck(ID_COMPACT_CHATS, getString(R.string.BradarOptCompactChats)).setChecked(BradarConfig.compactChatList));
                items.add(UItem.asCheck(ID_DISABLE_BLUR, getString(R.string.BradarOptDisableBlur)).setChecked(BradarConfig.disableBlur));
                items.add(UItem.asShadow(null));
                items.add(UItem.asHeader(getString(R.string.BradarHeaderFormatting)));
                items.add(UItem.asCheck(ID_EXACT_NUMBERS, getString(R.string.BradarOptExactNumbers)).setChecked(BradarConfig.showExactNumbers));
                items.add(UItem.asCheck(ID_TIME_SECONDS, getString(R.string.BradarOptTimeSeconds)).setChecked(BradarConfig.showTimeWithSeconds));
                items.add(UItem.asButton(ID_BUBBLE_RADIUS, getString(R.string.BradarOptBubbleRadius), getBubbleRadiusLabel()));
                items.add(UItem.asShadow(getString(R.string.BradarAppearanceFooter)));
                break;

            case CATEGORY_AVATARS:
                items.add(UItem.asHeader(getString(R.string.BradarHeaderAvatarShape)));
                items.add(UItem.asCustom(avatarEditorView));
                items.add(UItem.asShadow(null));
                items.add(UItem.asHeader(getString(R.string.BradarHeaderVisibility)));
                items.add(UItem.asCheck(ID_HIDE_AVATARS_DIALOGS, getString(R.string.BradarOptHideAvatarsDialogs)).setChecked(BradarConfig.hideAvatarsInDialogs));
                items.add(UItem.asCheck(ID_HIDE_AVATARS_GROUPS, getString(R.string.BradarOptHideAvatarsGroups)).setChecked(BradarConfig.hideAvatarsInGroups));
                items.add(UItem.asCheck(ID_HIDE_AVATAR_SETTINGS, getString(R.string.BradarOptHideAvatarSettings)).setChecked(BradarConfig.hideAvatarInSettings));
                items.add(UItem.asCheck(ID_DISABLE_STORIES_RING, getString(R.string.BradarOptDisableStoriesRing)).setChecked(BradarConfig.disableStoriesRing));
                items.add(UItem.asShadow(getString(R.string.BradarAvatarsFooter)));
                break;

            case CATEGORY_TYPOGRAPHY:
                items.add(UItem.asHeader(getString(R.string.BradarHeaderFonts)));
                items.add(UItem.asRadio(ID_FONT_DEFAULT, getString(R.string.BradarFontDefault)).setChecked(BradarConfig.fontStyle == BradarConfig.FONT_STYLE_DEFAULT));
                items.add(UItem.asRadio(ID_FONT_SYSTEM, getString(R.string.BradarFontSystem)).setChecked(BradarConfig.fontStyle == BradarConfig.FONT_STYLE_SYSTEM));
                items.add(UItem.asRadio(ID_FONT_SERIF, getString(R.string.BradarFontSerif)).setChecked(BradarConfig.fontStyle == BradarConfig.FONT_STYLE_SERIF));
                items.add(UItem.asRadio(ID_FONT_MONO, getString(R.string.BradarFontMono)).setChecked(BradarConfig.fontStyle == BradarConfig.FONT_STYLE_MONO));
                items.add(UItem.asShadow(null));
                items.add(UItem.asHeader(getString(R.string.BradarHeaderTextDetails)));
                items.add(UItem.asButton(ID_CHAT_FONT_SIZE, getString(R.string.BradarOptChatFontSize), SharedConfig.fontSize + " sp"));
                items.add(UItem.asCheck(ID_BOLD_CHAT_TITLES, getString(R.string.BradarOptBoldTitles)).setChecked(BradarConfig.boldChatTitles));
                items.add(UItem.asCheck(ID_MONO_TIMESTAMPS, getString(R.string.BradarOptMonoTimestamps)).setChecked(BradarConfig.monospaceTimestamps));
                items.add(UItem.asCheck(ID_ICON_EDITED, getString(R.string.BradarOptIconEdited)).setChecked(BradarConfig.iconEditedLabel));
                items.add(UItem.asCheck(ID_DISABLE_EMOJI_STATUS, getString(R.string.BradarOptDisableEmojiStatus)).setChecked(BradarConfig.disableEmojiStatuses));
                items.add(UItem.asShadow(getString(R.string.BradarTypographyFooter)));
                break;

            case CATEGORY_CHATS:
                items.add(UItem.asHeader(getString(R.string.BradarHeaderBehavior)));
                items.add(UItem.asButton(ID_DOUBLE_TAP_ACTION, getString(R.string.BradarOptDoubleTap), getDoubleTapLabel()));
                items.add(UItem.asCheck(ID_HIDE_KEYBOARD_SCROLL, getString(R.string.BradarOptHideKeyboardScroll)).setChecked(BradarConfig.hideKeyboardOnScroll));
                items.add(UItem.asCheck(ID_DISABLE_NEXT_CHANNEL, getString(R.string.BradarOptDisableNextChannel)).setChecked(BradarConfig.disableNextChannel));
                items.add(UItem.asCheck(ID_DISABLE_PROXIMITY, getString(R.string.BradarOptDisableProximity)).setChecked(BradarConfig.disableProximitySensor));
                items.add(UItem.asCheck(ID_DISABLE_AUTOPLAY_GIF, getString(R.string.BradarOptDisableAutoPlayGif)).setChecked(BradarConfig.disableAutoPlayGifs));
                items.add(UItem.asShadow(null));
                items.add(UItem.asHeader(getString(R.string.BradarHeaderMessagesForward)));
                items.add(UItem.asCheck(ID_FORWARD_NO_QUOTE, getString(R.string.BradarOptForwardNoQuote)).setChecked(BradarConfig.forwardWithoutQuote));
                items.add(UItem.asCheck(ID_SHOW_MESSAGE_ID, getString(R.string.BradarOptShowMsgId)).setChecked(BradarConfig.showMessageId));
                items.add(UItem.asShadow(null));
                items.add(UItem.asHeader(getString(R.string.BradarHeaderConfirmations)));
                items.add(UItem.asCheck(ID_CONFIRM_STICKERS, getString(R.string.BradarOptConfirmStickers)).setChecked(BradarConfig.confirmSendStickers));
                items.add(UItem.asCheck(ID_CONFIRM_VOICE, getString(R.string.BradarOptConfirmVoice)).setChecked(BradarConfig.confirmSendVoice));
                items.add(UItem.asCheck(ID_CONFIRM_CALLS, getString(R.string.BradarOptConfirmCalls)).setChecked(BradarConfig.confirmCalls));
                items.add(UItem.asShadow(getString(R.string.BradarChatsFooter)));
                break;

            case CATEGORY_NAVIGATION:
                items.add(UItem.asHeader(getString(R.string.BradarHeaderTabsAndList)));
                items.add(UItem.asCheck(ID_HIDE_ALL_CHATS_TAB, getString(R.string.BradarOptHideAllChatsTab)).setChecked(BradarConfig.hideAllChatsTab));
                items.add(UItem.asCheck(ID_HIDE_ARCHIVE, getString(R.string.BradarOptHideArchive)).setChecked(BradarConfig.hideArchiveInDialogs));
                items.add(UItem.asCheck(ID_HIDE_TABS_COUNTERS, getString(R.string.BradarOptHideTabsCounters)).setChecked(BradarConfig.hideTabsUnreadCounters));
                items.add(UItem.asCheck(ID_CONFIRM_EXIT, getString(R.string.BradarOptConfirmExit)).setChecked(BradarConfig.confirmExitApp));
                items.add(UItem.asShadow(getString(R.string.BradarNavigationFooter)));
                break;

            case CATEGORY_PRIVACY:
                items.add(UItem.asHeader(getString(R.string.BradarHeaderGhostMode)));
                items.add(UItem.asCheck(ID_GHOST_MASTER, getString(R.string.BradarOptGhostMaster)).setChecked(BradarConfig.isGhostModeAllActive()));
                items.add(UItem.asCheck(ID_DONT_READ_MESSAGES, getString(R.string.BradarOptDontReadMessages)).setChecked(BradarConfig.dontSendReadMessages));
                items.add(UItem.asCheck(ID_DONT_SEND_TYPING, getString(R.string.BradarOptDontSendTyping)).setChecked(BradarConfig.dontSendTyping));
                items.add(UItem.asCheck(ID_DONT_READ_STORIES, getString(R.string.BradarOptDontReadStories)).setChecked(BradarConfig.dontReadStories));
                items.add(UItem.asCheck(ID_DONT_READ_VOICE, getString(R.string.BradarOptDontReadVoice)).setChecked(BradarConfig.dontReadVoiceMessages));
                items.add(UItem.asCheck(ID_STAY_OFFLINE, getString(R.string.BradarOptStayOffline)).setChecked(BradarConfig.stayOffline));
                items.add(UItem.asShadow(getString(R.string.BradarGhostFooter)));
                items.add(UItem.asHeader(getString(R.string.BradarHeaderAntiDelete)));
                items.add(UItem.asCheck(ID_SAVE_DELETED, getString(R.string.BradarOptSaveDeleted)).setChecked(BradarConfig.saveDeletedMessages));
                items.add(UItem.asCheck(ID_SAVE_EDIT_HISTORY, getString(R.string.BradarOptSaveEditHistory)).setChecked(BradarConfig.saveEditHistory));
                items.add(UItem.asShadow(getString(R.string.BradarAntiDeleteFooter)));
                items.add(UItem.asHeader(getString(R.string.BradarHeaderSecurity)));
                items.add(UItem.asCheck(ID_DISABLE_SCREENSHOTS, getString(R.string.BradarOptDisableScreenshots)).setChecked(BradarConfig.disableScreenshots));
                items.add(UItem.asShadow(getString(R.string.BradarSecurityFooter)));
                break;

            case CATEGORY_PROFILE:
                items.add(UItem.asHeader(getString(R.string.BradarHeaderProfileDisplay)));
                items.add(UItem.asCheck(ID_HIDE_PHONE, getString(R.string.BradarOptHidePhone)).setChecked(BradarConfig.hidePhoneNumber));
                items.add(UItem.asCheck(ID_SHOW_USER_ID, getString(R.string.BradarOptShowUserId)).setChecked(BradarConfig.showUserIdInProfile));
                items.add(UItem.asCheck(ID_SHOW_DC_ID, getString(R.string.BradarOptShowDcId)).setChecked(BradarConfig.showDcIdInProfile));
                items.add(UItem.asCheck(ID_SHOW_REG_DATE, getString(R.string.BradarOptShowRegDate)).setChecked(BradarConfig.showRegDateInProfile));
                items.add(UItem.asShadow(getString(R.string.BradarProfileFooter)));
                break;
        }
    }

    private String getBubbleRadiusLabel() {
        int val = BradarConfig.bubbleRadiusOverride >= 0 ? BradarConfig.bubbleRadiusOverride : SharedConfig.bubbleRadius;
        return val + " dp";
    }

    private CharSequence getDoubleTapLabel() {
        switch (BradarConfig.doubleTapAction) {
            case BradarConfig.DOUBLE_TAP_REPLY:
                return getString(R.string.BradarDoubleTapReply);
            case BradarConfig.DOUBLE_TAP_FORWARD:
                return getString(R.string.BradarDoubleTapForward);
            case BradarConfig.DOUBLE_TAP_COPY:
                return getString(R.string.BradarDoubleTapCopy);
            case BradarConfig.DOUBLE_TAP_NONE:
                return getString(R.string.BradarDoubleTapNone);
            default:
                return getString(R.string.BradarDoubleTapReaction);
        }
    }

    private void onItemClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            // Appearance
            case ID_HIDE_STORIES:
                BradarConfig.hideStoriesInDialogs = !BradarConfig.hideStoriesInDialogs;
                BradarConfig.saveBoolean("hideStoriesInDialogs", BradarConfig.hideStoriesInDialogs);
                toggleCheck(view, BradarConfig.hideStoriesInDialogs);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.storiesUpdated);
                break;
            case ID_HIDE_FAB_DIALOGS:
                BradarConfig.hideFloatingButtonInDialogs = !BradarConfig.hideFloatingButtonInDialogs;
                BradarConfig.saveBoolean("hideFloatingButtonInDialogs", BradarConfig.hideFloatingButtonInDialogs);
                toggleCheck(view, BradarConfig.hideFloatingButtonInDialogs);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.dialogsNeedReload);
                break;
            case ID_HIDE_SPONSORED:
                BradarConfig.hideSponsoredMessages = !BradarConfig.hideSponsoredMessages;
                BradarConfig.saveBoolean("hideSponsoredMessages", BradarConfig.hideSponsoredMessages);
                toggleCheck(view, BradarConfig.hideSponsoredMessages);
                break;
            case ID_EXACT_NUMBERS:
                BradarConfig.showExactNumbers = !BradarConfig.showExactNumbers;
                BradarConfig.saveBoolean("showExactNumbers", BradarConfig.showExactNumbers);
                toggleCheck(view, BradarConfig.showExactNumbers);
                break;
            case ID_TIME_SECONDS:
                BradarConfig.showTimeWithSeconds = !BradarConfig.showTimeWithSeconds;
                BradarConfig.saveBoolean("showTimeWithSeconds", BradarConfig.showTimeWithSeconds);
                toggleCheck(view, BradarConfig.showTimeWithSeconds);
                LocaleController.getInstance().recreateFormatters();
                break;
            case ID_COMPACT_CHATS:
                BradarConfig.compactChatList = !BradarConfig.compactChatList;
                BradarConfig.saveBoolean("compactChatList", BradarConfig.compactChatList);
                toggleCheck(view, BradarConfig.compactChatList);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.dialogsNeedReload);
                break;
            case ID_DISABLE_BLUR:
                BradarConfig.disableBlur = !BradarConfig.disableBlur;
                BradarConfig.saveBoolean("disableBlur", BradarConfig.disableBlur);
                toggleCheck(view, BradarConfig.disableBlur);
                break;
            case ID_BUBBLE_RADIUS:
                showBubbleRadiusDialog();
                break;

            // Avatars
            case ID_HIDE_AVATARS_DIALOGS:
                BradarConfig.hideAvatarsInDialogs = !BradarConfig.hideAvatarsInDialogs;
                BradarConfig.saveBoolean("hideAvatarsInDialogs", BradarConfig.hideAvatarsInDialogs);
                toggleCheck(view, BradarConfig.hideAvatarsInDialogs);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.dialogsNeedReload);
                break;
            case ID_HIDE_AVATARS_GROUPS:
                BradarConfig.hideAvatarsInGroups = !BradarConfig.hideAvatarsInGroups;
                BradarConfig.saveBoolean("hideAvatarsInGroups", BradarConfig.hideAvatarsInGroups);
                toggleCheck(view, BradarConfig.hideAvatarsInGroups);
                break;
            case ID_HIDE_AVATAR_SETTINGS:
                BradarConfig.hideAvatarInSettings = !BradarConfig.hideAvatarInSettings;
                BradarConfig.saveBoolean("hideAvatarInSettings", BradarConfig.hideAvatarInSettings);
                toggleCheck(view, BradarConfig.hideAvatarInSettings);
                break;
            case ID_DISABLE_STORIES_RING:
                BradarConfig.disableStoriesRing = !BradarConfig.disableStoriesRing;
                BradarConfig.saveBoolean("disableStoriesRing", BradarConfig.disableStoriesRing);
                toggleCheck(view, BradarConfig.disableStoriesRing);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.dialogsNeedReload);
                break;

            // Typography
            case ID_FONT_DEFAULT:
            case ID_FONT_SYSTEM:
            case ID_FONT_SERIF:
            case ID_FONT_MONO:
                BradarConfig.fontStyle = item.id - ID_FONT_DEFAULT;
                BradarConfig.saveInt("fontStyle", BradarConfig.fontStyle);
                if (view instanceof RadioCell) {
                    ((RadioCell) view).setChecked(true, true);
                }
                listView.adapter.update(true);
                AndroidUtilities.clearTypefaceCache();
                BulletinFactory.of(this).createSimpleBulletin(R.raw.info, getString(R.string.BradarRestartHint)).show();
                break;
            case ID_CHAT_FONT_SIZE:
                showChatFontSizeDialog();
                break;
            case ID_BOLD_CHAT_TITLES:
                BradarConfig.boldChatTitles = !BradarConfig.boldChatTitles;
                BradarConfig.saveBoolean("boldChatTitles", BradarConfig.boldChatTitles);
                toggleCheck(view, BradarConfig.boldChatTitles);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.dialogsNeedReload);
                break;
            case ID_MONO_TIMESTAMPS:
                BradarConfig.monospaceTimestamps = !BradarConfig.monospaceTimestamps;
                BradarConfig.saveBoolean("monospaceTimestamps", BradarConfig.monospaceTimestamps);
                toggleCheck(view, BradarConfig.monospaceTimestamps);
                break;
            case ID_ICON_EDITED:
                BradarConfig.iconEditedLabel = !BradarConfig.iconEditedLabel;
                BradarConfig.saveBoolean("iconEditedLabel", BradarConfig.iconEditedLabel);
                toggleCheck(view, BradarConfig.iconEditedLabel);
                break;
            case ID_DISABLE_EMOJI_STATUS:
                BradarConfig.disableEmojiStatuses = !BradarConfig.disableEmojiStatuses;
                BradarConfig.saveBoolean("disableEmojiStatuses", BradarConfig.disableEmojiStatuses);
                toggleCheck(view, BradarConfig.disableEmojiStatuses);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.dialogsNeedReload);
                break;

            // Chats
            case ID_DOUBLE_TAP_ACTION:
                showDoubleTapDialog();
                break;
            case ID_HIDE_KEYBOARD_SCROLL:
                BradarConfig.hideKeyboardOnScroll = !BradarConfig.hideKeyboardOnScroll;
                BradarConfig.saveBoolean("hideKeyboardOnScroll", BradarConfig.hideKeyboardOnScroll);
                toggleCheck(view, BradarConfig.hideKeyboardOnScroll);
                break;
            case ID_DISABLE_NEXT_CHANNEL:
                BradarConfig.disableNextChannel = !BradarConfig.disableNextChannel;
                BradarConfig.saveBoolean("disableNextChannel", BradarConfig.disableNextChannel);
                toggleCheck(view, BradarConfig.disableNextChannel);
                break;
            case ID_DISABLE_PROXIMITY:
                BradarConfig.disableProximitySensor = !BradarConfig.disableProximitySensor;
                BradarConfig.saveBoolean("disableProximitySensor", BradarConfig.disableProximitySensor);
                toggleCheck(view, BradarConfig.disableProximitySensor);
                break;
            case ID_DISABLE_AUTOPLAY_GIF:
                BradarConfig.disableAutoPlayGifs = !BradarConfig.disableAutoPlayGifs;
                BradarConfig.saveBoolean("disableAutoPlayGifs", BradarConfig.disableAutoPlayGifs);
                toggleCheck(view, BradarConfig.disableAutoPlayGifs);
                break;
            case ID_FORWARD_NO_QUOTE:
                BradarConfig.forwardWithoutQuote = !BradarConfig.forwardWithoutQuote;
                BradarConfig.saveBoolean("forwardWithoutQuote", BradarConfig.forwardWithoutQuote);
                toggleCheck(view, BradarConfig.forwardWithoutQuote);
                break;
            case ID_SHOW_MESSAGE_ID:
                BradarConfig.showMessageId = !BradarConfig.showMessageId;
                BradarConfig.saveBoolean("showMessageId", BradarConfig.showMessageId);
                toggleCheck(view, BradarConfig.showMessageId);
                break;
            case ID_CONFIRM_STICKERS:
                BradarConfig.confirmSendStickers = !BradarConfig.confirmSendStickers;
                BradarConfig.saveBoolean("confirmSendStickers", BradarConfig.confirmSendStickers);
                toggleCheck(view, BradarConfig.confirmSendStickers);
                break;
            case ID_CONFIRM_VOICE:
                BradarConfig.confirmSendVoice = !BradarConfig.confirmSendVoice;
                BradarConfig.saveBoolean("confirmSendVoice", BradarConfig.confirmSendVoice);
                toggleCheck(view, BradarConfig.confirmSendVoice);
                break;
            case ID_CONFIRM_CALLS:
                BradarConfig.confirmCalls = !BradarConfig.confirmCalls;
                BradarConfig.saveBoolean("confirmCalls", BradarConfig.confirmCalls);
                toggleCheck(view, BradarConfig.confirmCalls);
                break;

            // Navigation
            case ID_HIDE_ALL_CHATS_TAB:
                BradarConfig.hideAllChatsTab = !BradarConfig.hideAllChatsTab;
                BradarConfig.saveBoolean("hideAllChatsTab", BradarConfig.hideAllChatsTab);
                toggleCheck(view, BradarConfig.hideAllChatsTab);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.dialogFiltersUpdated);
                break;
            case ID_HIDE_ARCHIVE:
                BradarConfig.hideArchiveInDialogs = !BradarConfig.hideArchiveInDialogs;
                BradarConfig.saveBoolean("hideArchiveInDialogs", BradarConfig.hideArchiveInDialogs);
                toggleCheck(view, BradarConfig.hideArchiveInDialogs);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.dialogsNeedReload);
                break;
            case ID_HIDE_TABS_COUNTERS:
                BradarConfig.hideTabsUnreadCounters = !BradarConfig.hideTabsUnreadCounters;
                BradarConfig.saveBoolean("hideTabsUnreadCounters", BradarConfig.hideTabsUnreadCounters);
                toggleCheck(view, BradarConfig.hideTabsUnreadCounters);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.dialogFiltersUpdated);
                break;
            case ID_CONFIRM_EXIT:
                BradarConfig.confirmExitApp = !BradarConfig.confirmExitApp;
                BradarConfig.saveBoolean("confirmExitApp", BradarConfig.confirmExitApp);
                toggleCheck(view, BradarConfig.confirmExitApp);
                break;

            // Privacy
            case ID_GHOST_MASTER:
                boolean enableAll = !BradarConfig.isGhostModeAllActive();
                BradarConfig.setGhostModeAll(enableAll);
                listView.adapter.update(true);
                break;
            case ID_DONT_READ_MESSAGES:
                BradarConfig.dontSendReadMessages = !BradarConfig.dontSendReadMessages;
                BradarConfig.saveBoolean("dontSendReadMessages", BradarConfig.dontSendReadMessages);
                toggleCheck(view, BradarConfig.dontSendReadMessages);
                break;
            case ID_DONT_SEND_TYPING:
                BradarConfig.dontSendTyping = !BradarConfig.dontSendTyping;
                BradarConfig.saveBoolean("dontSendTyping", BradarConfig.dontSendTyping);
                toggleCheck(view, BradarConfig.dontSendTyping);
                break;
            case ID_DONT_READ_STORIES:
                BradarConfig.dontReadStories = !BradarConfig.dontReadStories;
                BradarConfig.saveBoolean("dontReadStories", BradarConfig.dontReadStories);
                toggleCheck(view, BradarConfig.dontReadStories);
                break;
            case ID_DONT_READ_VOICE:
                BradarConfig.dontReadVoiceMessages = !BradarConfig.dontReadVoiceMessages;
                BradarConfig.saveBoolean("dontReadVoiceMessages", BradarConfig.dontReadVoiceMessages);
                toggleCheck(view, BradarConfig.dontReadVoiceMessages);
                break;
            case ID_STAY_OFFLINE:
                BradarConfig.stayOffline = !BradarConfig.stayOffline;
                BradarConfig.saveBoolean("stayOffline", BradarConfig.stayOffline);
                toggleCheck(view, BradarConfig.stayOffline);
                break;
            case ID_SAVE_DELETED:
                BradarConfig.saveDeletedMessages = !BradarConfig.saveDeletedMessages;
                BradarConfig.saveBoolean("saveDeletedMessages", BradarConfig.saveDeletedMessages);
                toggleCheck(view, BradarConfig.saveDeletedMessages);
                break;
            case ID_SAVE_EDIT_HISTORY:
                BradarConfig.saveEditHistory = !BradarConfig.saveEditHistory;
                BradarConfig.saveBoolean("saveEditHistory", BradarConfig.saveEditHistory);
                toggleCheck(view, BradarConfig.saveEditHistory);
                break;
            case ID_DISABLE_SCREENSHOTS:
                BradarConfig.disableScreenshots = !BradarConfig.disableScreenshots;
                BradarConfig.saveBoolean("disableScreenshots", BradarConfig.disableScreenshots);
                toggleCheck(view, BradarConfig.disableScreenshots);
                if (LaunchActivity.instance != null && LaunchActivity.instance.flagSecureReason != null) {
                    LaunchActivity.instance.flagSecureReason.invalidate();
                }
                break;

            // Profile
            case ID_HIDE_PHONE:
                BradarConfig.hidePhoneNumber = !BradarConfig.hidePhoneNumber;
                BradarConfig.saveBoolean("hidePhoneNumber", BradarConfig.hidePhoneNumber);
                toggleCheck(view, BradarConfig.hidePhoneNumber);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.mainUserInfoChanged);
                break;
            case ID_SHOW_USER_ID:
                BradarConfig.showUserIdInProfile = !BradarConfig.showUserIdInProfile;
                BradarConfig.saveBoolean("showUserIdInProfile", BradarConfig.showUserIdInProfile);
                toggleCheck(view, BradarConfig.showUserIdInProfile);
                break;
            case ID_SHOW_DC_ID:
                BradarConfig.showDcIdInProfile = !BradarConfig.showDcIdInProfile;
                BradarConfig.saveBoolean("showDcIdInProfile", BradarConfig.showDcIdInProfile);
                toggleCheck(view, BradarConfig.showDcIdInProfile);
                break;
            case ID_SHOW_REG_DATE:
                BradarConfig.showRegDateInProfile = !BradarConfig.showRegDateInProfile;
                BradarConfig.saveBoolean("showRegDateInProfile", BradarConfig.showRegDateInProfile);
                toggleCheck(view, BradarConfig.showRegDateInProfile);
                break;
        }
    }

    private void showBubbleRadiusDialog() {
        if (getParentActivity() == null) return;
        final int[] values = {17, 12, 6, 2};
        final CharSequence[] labels = {
            getString(R.string.BradarBubbleDefault),
            getString(R.string.BradarBubbleSoft),
            getString(R.string.BradarBubbleMedium),
            getString(R.string.BradarBubbleSquare)
        };
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity(), resourceProvider);
        builder.setTitle(getString(R.string.BradarOptBubbleRadius));
        builder.setItems(labels, (d, which) -> {
            int val = values[which];
            BradarConfig.bubbleRadiusOverride = val;
            BradarConfig.saveInt("bubbleRadiusOverride", val);
            SharedConfig.bubbleRadius = val;
            listView.adapter.update(true);
        });
        showDialog(builder.create());
    }

    private void showChatFontSizeDialog() {
        if (getParentActivity() == null) return;
        final int[] sizes = {12, 14, 16, 18, 20, 22};
        final CharSequence[] labels = {"12 sp", "14 sp", "16 sp (Default)", "18 sp", "20 sp", "22 sp"};
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity(), resourceProvider);
        builder.setTitle(getString(R.string.BradarOptChatFontSize));
        builder.setItems(labels, (d, which) -> {
            SharedConfig.fontSize = sizes[which];
            SharedConfig.fontSizeIsDefault = false;
            listView.adapter.update(true);
            NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.didSetNewWallpapper);
        });
        showDialog(builder.create());
    }

    private void showDoubleTapDialog() {
        if (getParentActivity() == null) return;
        final CharSequence[] labels = {
            getString(R.string.BradarDoubleTapReaction),
            getString(R.string.BradarDoubleTapReply),
            getString(R.string.BradarDoubleTapForward),
            getString(R.string.BradarDoubleTapCopy),
            getString(R.string.BradarDoubleTapNone)
        };
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity(), resourceProvider);
        builder.setTitle(getString(R.string.BradarOptDoubleTap));
        builder.setItems(labels, (d, which) -> {
            BradarConfig.doubleTapAction = which;
            BradarConfig.saveInt("doubleTapAction", which);
            listView.adapter.update(true);
        });
        showDialog(builder.create());
    }

    private void toggleCheck(View view, boolean checked) {
        if (view instanceof TextCheckCell) {
            ((TextCheckCell) view).setChecked(checked);
        }
        listView.adapter.update(true);
    }

    /**
     * Live interactive avatar corner-radius preview + slider for BradarGram Avatars category.
     */
    private static final class AvatarRadiusEditorView extends LinearLayout {
        private final AvatarSamplesView samplesView;
        private final TextView valueLabel;

        AvatarRadiusEditorView(@NonNull Context context, Theme.ResourcesProvider resourcesProvider, Runnable onCommitted) {
            super(context);
            setOrientation(VERTICAL);
            setPadding(dp(16), dp(14), dp(16), dp(10));

            samplesView = new AvatarSamplesView(context);
            addView(samplesView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 76, Gravity.CENTER_HORIZONTAL, 0, 0, 0, 10));

            LinearLayout headerRow = new LinearLayout(context);
            headerRow.setOrientation(HORIZONTAL);
            headerRow.setGravity(Gravity.CENTER_VERTICAL);

            TextView title = new TextView(context);
            title.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
            title.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText, resourcesProvider));
            title.setText(getString(R.string.BradarAvatarRadiusLabel));
            headerRow.addView(title, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));

            valueLabel = new TextView(context);
            valueLabel.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
            valueLabel.setTypeface(AndroidUtilities.bold());
            valueLabel.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText4, resourcesProvider));
            headerRow.addView(valueLabel, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));
            addView(headerRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 4));

            SeekBarView seekBar = new SeekBarView(context, resourcesProvider);
            seekBar.setReportChanges(true);
            seekBar.setProgress(BradarConfig.getAvatarRoundRadiusDp() / 28f);
            updateLabel(BradarConfig.getAvatarRoundRadiusDp());
            seekBar.setDelegate(new SeekBarView.SeekBarViewDelegate() {
                @Override
                public void onSeekBarDrag(boolean stop, float progress) {
                    int dpVal = Math.max(0, Math.min(28, Math.round(progress * 28f)));
                    BradarConfig.avatarRadiusDp = dpVal;
                    updateLabel(dpVal);
                    samplesView.invalidate();
                    if (stop) {
                        BradarConfig.saveInt("avatarRadiusDp", dpVal);
                        if (onCommitted != null) {
                            onCommitted.run();
                        }
                    }
                }
            });
            addView(seekBar, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 38));
        }

        private void updateLabel(int dpVal) {
            String shape = dpVal >= 26 ? " (" + getString(R.string.BradarAvatarCircleShort) + ")" : (dpVal <= 2 ? " (" + getString(R.string.BradarAvatarSquareShort) + ")" : "");
            valueLabel.setText(dpVal + " dp" + shape);
        }

        private static final class AvatarSamplesView extends View {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final RectF rect = new RectF();
            private final String[] initials = {"BG", "T", "M"};
            private final int[][] gradients = {
                {0xFF39D29E, 0xFF198A68},
                {0xFF56B4F8, 0xFF2B7CE9},
                {0xFFFF8E53, 0xFFE24E72}
            };

            AvatarSamplesView(Context context) {
                super(context);
                textPaint.setColor(0xFFFFFFFF);
                textPaint.setTypeface(AndroidUtilities.bold());
                textPaint.setTextSize(dp(19));
                textPaint.setTextAlign(Paint.Align.CENTER);
            }

            @Override
            protected void onDraw(@NonNull Canvas canvas) {
                int w = getWidth();
                int h = getHeight();
                if (w <= 0 || h <= 0) return;

                float size = dp(56);
                float radius = dp(BradarConfig.getAvatarRoundRadiusDp());
                float gap = dp(18);
                float totalW = size * 3 + gap * 2;
                float startX = (w - totalW) * 0.5f;
                float top = (h - size) * 0.5f;
                float textOffset = (textPaint.descent() + textPaint.ascent()) * 0.5f;

                for (int i = 0; i < 3; i++) {
                    float left = startX + i * (size + gap);
                    rect.set(left, top, left + size, top + size);
                    paint.setShader(new LinearGradient(left, top, left + size, top + size, gradients[i][0], gradients[i][1], Shader.TileMode.CLAMP));
                    canvas.drawRoundRect(rect, radius, radius, paint);
                    canvas.drawText(initials[i], rect.centerX(), rect.centerY() - textOffset, textPaint);
                }
            }
        }
    }
}
