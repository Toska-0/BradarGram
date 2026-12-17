package org.telegram.ui.bradargram;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.LocaleController.getString;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MediaController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.SharedConfig;
import org.telegram.messenger.bradargram.BradarConfig;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Cells.NotificationsCheckCell;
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
    private static final int ID_M3_PLAYER = 109;
    private static final int ID_NAV_BAR_STYLE = 110;

    // Avatars
    private static final int ID_HIDE_AVATARS_DIALOGS = 201;
    private static final int ID_HIDE_AVATARS_GROUPS = 202;
    private static final int ID_HIDE_AVATAR_SETTINGS = 203;
    private static final int ID_DISABLE_STORIES_RING = 204;
    private static final int ID_AVATAR_BORDER_ENABLED = 205;
    private static final int ID_AVATAR_BORDER_SHAPE = 206;
    private static final int ID_AVATAR_BORDER_STYLE = 207;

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
    private static final int ID_HIDE_INPUT_GIFT = 410;
    private static final int ID_CONFIRM_LINKS = 411;
    private static final int ID_TRANSLATE_NO_LIMIT = 412;
    private static final int ID_DEFAULT_VOICE_SPEED = 413;
    private static final int ID_DISABLE_VOICE_AUTOPAUSE = 414;
    private static final int ID_PHOTO_HQ_DEFAULT = 415;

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
    private static final int ID_GHOST_EXCLUDED = 509;
    private static final int ID_HIDDEN_CHATS = 510;
    private static final int ID_SAVE_DELETED_MEDIA = 511;
    private static final int ID_CLEAR_ANTI_DELETE = 512;
    private static final int ID_ANTI_TIMER_MEDIA = 513;
    private static final int ID_ANTI_DELETE_JOURNAL = 514;

    // Profile
    private static final int ID_HIDE_PHONE = 601;
    private static final int ID_SHOW_USER_ID = 602;
    private static final int ID_SHOW_DC_ID = 603;
    private static final int ID_SHOW_REG_DATE = 604;
    private static final int ID_LOCAL_PREMIUM = 605;

    // Navigation
    private static final int ID_HIDE_ALL_CHATS_TAB = 701;
    private static final int ID_HIDE_ARCHIVE = 702;
    private static final int ID_HIDE_TABS_COUNTERS = 703;
    private static final int ID_CONFIRM_EXIT = 704;
    private static final int ID_HIDE_NEWS_TAB = 705;
    private static final int ID_HIDE_CONTACTS_TAB = 706;
    private static final int ID_CHAT_ENTER_ANIM = 707;
    private static final int ID_CHAT_SCROLL_ANIM = 708;
    private static final int ID_CHAT_ANIM_STYLE = 709;

    private final int category;
    private UniversalRecyclerView listView;
    private AvatarRadiusEditorView avatarEditorView;
    private AvatarBorderPreviewView avatarBorderPreviewView;
    private AppearancePreviewView appearancePreviewView;
    private TypographyPreviewView typographyPreviewView;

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

        if (category == CATEGORY_AVATARS || category == CATEGORY_APPEARANCE) {
            avatarEditorView = new AvatarRadiusEditorView(context, resourceProvider, () -> {
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.dialogsNeedReload);
                if (avatarBorderPreviewView != null) avatarBorderPreviewView.invalidatePreview();
            });
            avatarBorderPreviewView = new AvatarBorderPreviewView(context, currentAccount, resourceProvider, () -> {
                notifyAvatarBorderChanged();
                if (listView != null && listView.adapter != null) listView.adapter.update(true);
            });
        }
        if (category == CATEGORY_APPEARANCE) {
            appearancePreviewView = new AppearancePreviewView(context, resourceProvider, this::applyAccentGlobally);
        }
        if (category == CATEGORY_TYPOGRAPHY || category == CATEGORY_APPEARANCE) {
            typographyPreviewView = new TypographyPreviewView(context, resourceProvider);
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
                items.add(UItem.asCustom(appearancePreviewView));
                items.add(UItem.asShadow(null));
                items.add(UItem.asHeader(getString(R.string.BradarHeaderInterfaceCorners)));
                items.add(UItem.asButtonCheck(ID_DISABLE_BLUR, getString(R.string.BradarOptDisableBlur), getString(R.string.BradarOptDisableBlurDesc)).setChecked(BradarConfig.disableBlur));
                items.add(UItem.asButton(ID_BUBBLE_RADIUS, getString(R.string.BradarOptBubbleRadius), getBubbleRadiusLabel()));
                items.add(UItem.asButtonCheck(ID_EXACT_NUMBERS, getString(R.string.BradarOptExactNumbers), getString(R.string.BradarOptExactNumbersDesc)).setChecked(BradarConfig.showExactNumbers));
                items.add(UItem.asCheck(ID_TIME_SECONDS, getString(R.string.BradarOptTimeSeconds)).setChecked(BradarConfig.showTimeWithSeconds));
                items.add(UItem.asShadow(null));
                items.add(UItem.asHeader(getString(R.string.BradarCatAvatars)));
                items.add(UItem.asCustom(avatarEditorView));
                items.add(UItem.asButtonCheck(ID_AVATAR_BORDER_ENABLED, getString(R.string.BradarOptAvatarBorder), getString(R.string.BradarOptAvatarBorderDesc)).setChecked(BradarConfig.avatarBorderEnabled));
                items.add(UItem.asCustom(avatarBorderPreviewView));
                items.add(UItem.asButton(ID_AVATAR_BORDER_SHAPE, getString(R.string.BradarOptAvatarBorderShape), getBorderShapeLabel()));
                items.add(UItem.asButton(ID_AVATAR_BORDER_STYLE, getString(R.string.BradarOptAvatarBorderStyle), getBorderStyleLabel()));
                items.add(UItem.asCheck(ID_HIDE_AVATARS_DIALOGS, getString(R.string.BradarOptHideAvatarsDialogs)).setChecked(BradarConfig.hideAvatarsInDialogs));
                items.add(UItem.asCheck(ID_HIDE_AVATARS_GROUPS, getString(R.string.BradarOptHideAvatarsGroups)).setChecked(BradarConfig.hideAvatarsInGroups));
                items.add(UItem.asCheck(ID_HIDE_AVATAR_SETTINGS, getString(R.string.BradarOptHideAvatarSettings)).setChecked(BradarConfig.hideAvatarInSettings));
                items.add(UItem.asCheck(ID_DISABLE_STORIES_RING, getString(R.string.BradarOptDisableStoriesRing)).setChecked(BradarConfig.disableStoriesRing));
                items.add(UItem.asShadow(null));
                items.add(UItem.asHeader(getString(R.string.BradarHeaderFonts)));
                items.add(UItem.asCustom(typographyPreviewView));
                items.add(UItem.asRadio(ID_FONT_DEFAULT, getString(R.string.BradarFontDefault)).setChecked(BradarConfig.fontStyle == BradarConfig.FONT_STYLE_DEFAULT));
                items.add(UItem.asRadio(ID_FONT_SYSTEM, getString(R.string.BradarFontSystem)).setChecked(BradarConfig.fontStyle == BradarConfig.FONT_STYLE_SYSTEM));
                items.add(UItem.asRadio(ID_FONT_SERIF, getString(R.string.BradarFontSerif)).setChecked(BradarConfig.fontStyle == BradarConfig.FONT_STYLE_SERIF));
                items.add(UItem.asRadio(ID_FONT_MONO, getString(R.string.BradarFontMono)).setChecked(BradarConfig.fontStyle == BradarConfig.FONT_STYLE_MONO));
                items.add(UItem.asButton(ID_CHAT_FONT_SIZE, getString(R.string.BradarOptChatFontSize), SharedConfig.fontSize + " sp"));
                items.add(UItem.asCheck(ID_BOLD_CHAT_TITLES, getString(R.string.BradarOptBoldTitles)).setChecked(BradarConfig.boldChatTitles));
                items.add(UItem.asCheck(ID_MONO_TIMESTAMPS, getString(R.string.BradarOptMonoTimestamps)).setChecked(BradarConfig.monospaceTimestamps));
                items.add(UItem.asButtonCheck(ID_ICON_EDITED, getString(R.string.BradarOptIconEdited), getString(R.string.BradarOptIconEditedDesc)).setChecked(BradarConfig.iconEditedLabel));
                items.add(UItem.asCheck(ID_DISABLE_EMOJI_STATUS, getString(R.string.BradarOptDisableEmojiStatus)).setChecked(BradarConfig.disableEmojiStatuses));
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
                items.add(UItem.asCustom(typographyPreviewView));
                items.add(UItem.asShadow(null));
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
                items.add(UItem.asButtonCheck(ID_ICON_EDITED, getString(R.string.BradarOptIconEdited), getString(R.string.BradarOptIconEditedDesc)).setChecked(BradarConfig.iconEditedLabel));
                items.add(UItem.asCheck(ID_DISABLE_EMOJI_STATUS, getString(R.string.BradarOptDisableEmojiStatus)).setChecked(BradarConfig.disableEmojiStatuses));
                items.add(UItem.asShadow(getString(R.string.BradarTypographyFooter)));
                break;

            case CATEGORY_CHATS:
                items.add(UItem.asHeader(getString(R.string.BradarHeaderMediaAndPlayer)));
                items.add(UItem.asButtonCheck(ID_M3_PLAYER, getString(R.string.BradarPlayerOptUseM3), getString(R.string.BradarPlayerOptUseM3Desc)).setChecked(app.exteraless.appearance.AppearanceConfig.md3Player.Bool()));
                items.add(UItem.asButtonCheck(ID_PHOTO_HQ_DEFAULT, getString(R.string.BradarOptPhotoHighQuality), getString(R.string.BradarOptPhotoHighQualityDesc)).setChecked(SharedConfig.photoHighQualityDefault));
                items.add(UItem.asCheck(ID_DISABLE_AUTOPLAY_GIF, getString(R.string.BradarOptDisableAutoPlayGif)).setChecked(BradarConfig.disableAutoPlayGifs));
                items.add(UItem.asButton(ID_DEFAULT_VOICE_SPEED, getString(R.string.BradarOptDefaultVoiceSpeed), getVoiceSpeedLabel()));
                items.add(UItem.asButtonCheck(ID_DISABLE_VOICE_AUTOPAUSE, getString(R.string.BradarOptDisableVoiceAutoPause), getString(R.string.BradarOptDisableVoiceAutoPauseDesc)).setChecked(BradarConfig.disableVoiceAutoPauseOnScroll));
                items.add(UItem.asCheck(ID_DISABLE_PROXIMITY, getString(R.string.BradarOptDisableProximity)).setChecked(BradarConfig.disableProximitySensor));
                items.add(UItem.asShadow(null));
                items.add(UItem.asHeader(getString(R.string.BradarHeaderBehavior)));
                items.add(UItem.asButton(ID_DOUBLE_TAP_ACTION, getString(R.string.BradarOptDoubleTap), getDoubleTapLabel()));
                items.add(UItem.asCheck(ID_HIDE_SPONSORED, getString(R.string.BradarOptHideSponsored)).setChecked(BradarConfig.hideSponsoredMessages));
                items.add(UItem.asButtonCheck(ID_HIDE_INPUT_GIFT, getString(R.string.BradarOptHideInputGift), getString(R.string.BradarOptHideInputGiftDesc)).setChecked(BradarConfig.hideInputGiftButton));
                items.add(UItem.asCheck(ID_HIDE_KEYBOARD_SCROLL, getString(R.string.BradarOptHideKeyboardScroll)).setChecked(BradarConfig.hideKeyboardOnScroll));
                items.add(UItem.asCheck(ID_DISABLE_NEXT_CHANNEL, getString(R.string.BradarOptDisableNextChannel)).setChecked(BradarConfig.disableNextChannel));
                items.add(UItem.asCheck(ID_FORWARD_NO_QUOTE, getString(R.string.BradarOptForwardNoQuote)).setChecked(BradarConfig.forwardWithoutQuote));
                items.add(UItem.asCheck(ID_SHOW_MESSAGE_ID, getString(R.string.BradarOptShowMsgId)).setChecked(BradarConfig.showMessageId));
                items.add(UItem.asButtonCheck(ID_TRANSLATE_NO_LIMIT, getString(R.string.BradarOptTranslateNoLimit), getString(R.string.BradarOptTranslateNoLimitDesc)).setChecked(BradarConfig.translateNoLimitUI));
                items.add(UItem.asShadow(null));
                items.add(UItem.asHeader(getString(R.string.BradarHeaderConfirmations)));
                items.add(UItem.asCheck(ID_CONFIRM_STICKERS, getString(R.string.BradarOptConfirmStickers)).setChecked(BradarConfig.confirmSendStickers));
                items.add(UItem.asCheck(ID_CONFIRM_VOICE, getString(R.string.BradarOptConfirmVoice)).setChecked(BradarConfig.confirmSendVoice));
                items.add(UItem.asCheck(ID_CONFIRM_CALLS, getString(R.string.BradarOptConfirmCalls)).setChecked(BradarConfig.confirmCalls));
                items.add(UItem.asButtonCheck(ID_CONFIRM_LINKS, getString(R.string.BradarOptConfirmLinks), getString(R.string.BradarOptConfirmLinksDesc)).setChecked(BradarConfig.confirmExternalLinks));
                items.add(UItem.asShadow(getString(R.string.BradarChatsFooter)));
                break;

            case CATEGORY_NAVIGATION:
                items.add(UItem.asHeader(getString(R.string.BradarHeaderBottomNav)));
                items.add(UItem.asButton(ID_NAV_BAR_STYLE, getString(R.string.BradarOptNavBarStyle), getNavBarStyleLabel()));
                items.add(UItem.asButtonCheck(ID_HIDE_NEWS_TAB, getString(R.string.BradarOptHideNewsTab), getString(R.string.BradarOptHideNewsTabDesc)).setChecked(BradarConfig.hideNewsTab));
                items.add(UItem.asButtonCheck(ID_HIDE_CONTACTS_TAB, getString(R.string.BradarOptHideContactsTab), getString(R.string.BradarOptHideContactsTabDesc)).setChecked(BradarConfig.hideContactsTab));
                items.add(UItem.asShadow(null));
                items.add(UItem.asHeader(getString(R.string.BradarHeaderChatListFolders)));
                items.add(UItem.asCheck(ID_COMPACT_CHATS, getString(R.string.BradarOptCompactChats)).setChecked(BradarConfig.compactChatList));
                items.add(UItem.asCheck(ID_HIDE_STORIES, getString(R.string.BradarOptHideStories)).setChecked(BradarConfig.hideStoriesInDialogs));
                items.add(UItem.asCheck(ID_HIDE_FAB_DIALOGS, getString(R.string.BradarOptHideFabDialogs)).setChecked(BradarConfig.hideFloatingButtonInDialogs));
                items.add(UItem.asCheck(ID_HIDE_ARCHIVE, getString(R.string.BradarOptHideArchive)).setChecked(BradarConfig.hideArchiveInDialogs));
                items.add(UItem.asCheck(ID_HIDE_ALL_CHATS_TAB, getString(R.string.BradarOptHideAllChatsTab)).setChecked(BradarConfig.hideAllChatsTab));
                items.add(UItem.asCheck(ID_HIDE_TABS_COUNTERS, getString(R.string.BradarOptHideTabsCounters)).setChecked(BradarConfig.hideTabsUnreadCounters));
                items.add(UItem.asCheck(ID_CHAT_ENTER_ANIM, getString(R.string.BradarOptChatEnterAnim)).setChecked(BradarConfig.chatListEnterAnim));
                items.add(UItem.asCheck(ID_CHAT_SCROLL_ANIM, getString(R.string.BradarOptChatScrollAnim)).setChecked(BradarConfig.chatListScrollAnim));
                items.add(UItem.asButton(ID_CHAT_ANIM_STYLE, getString(R.string.BradarOptChatAnimStyle), getChatAnimStyleLabel()));
                items.add(UItem.asShadow(null));
                items.add(UItem.asHeader(getString(R.string.BradarHeaderAppBehavior)));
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
                items.add(UItem.asButton(ID_GHOST_EXCLUDED, getString(R.string.BradarGhostExcludedTitle), String.valueOf(BradarConfig.getGhostExcludedDialogs().size())));
                items.add(UItem.asShadow(getString(R.string.BradarGhostFooter)));
                items.add(UItem.asHeader(getString(R.string.BradarHeaderAntiDelete)));
                items.add(UItem.asButtonCheck(ID_SAVE_DELETED, getString(R.string.BradarOptSaveDeleted), getString(R.string.BradarOptSaveDeletedDesc)).setChecked(BradarConfig.saveDeletedMessages));
                items.add(UItem.asCheck(ID_SAVE_DELETED_MEDIA, getString(R.string.BradarOptSaveDeletedMedia)).setChecked(BradarConfig.saveDeletedMedia));
                items.add(UItem.asButtonCheck(ID_SAVE_EDIT_HISTORY, getString(R.string.BradarOptSaveEditHistory), getString(R.string.BradarOptSaveEditHistoryDesc)).setChecked(BradarConfig.saveEditHistory));
                items.add(UItem.asButtonCheck(ID_ANTI_TIMER_MEDIA, getString(R.string.BradarOptAntiTimerMedia), getString(R.string.BradarOptAntiTimerMediaDesc)).setChecked(BradarConfig.antiTimerMedia));
                items.add(UItem.asButton(ID_ANTI_DELETE_JOURNAL, getString(R.string.BradarAntiDeleteJournal), LocaleController.formatString(R.string.BradarAntiDeleteStats, BradarConfig.getDeletedMessagesCount(), BradarConfig.getEditHistoryCount())));
                items.add(UItem.asButton(ID_CLEAR_ANTI_DELETE, getString(R.string.BradarAntiDeleteClear), LocaleController.formatString(R.string.BradarAntiDeleteStats, BradarConfig.getDeletedMessagesCount(), BradarConfig.getEditHistoryCount())));
                items.add(UItem.asShadow(getString(R.string.BradarAntiDeleteFooter)));
                items.add(UItem.asHeader(getString(R.string.BradarHeaderSecurity)));
                items.add(UItem.asButtonCheck(ID_DISABLE_SCREENSHOTS, getString(R.string.BradarOptDisableScreenshots), getString(R.string.BradarOptDisableScreenshotsDesc)).setChecked(BradarConfig.disableScreenshots));
                items.add(UItem.asButton(ID_HIDDEN_CHATS, getString(R.string.BradarHiddenChatsTitle), String.valueOf(BradarConfig.getHiddenDialogs().size())));
                items.add(UItem.asShadow(getString(R.string.BradarSecurityFooter)));
                break;

            case CATEGORY_PROFILE:
                items.add(UItem.asHeader(getString(R.string.BradarHeaderProfileDisplay)));
                items.add(UItem.asCheck(ID_HIDE_PHONE, getString(R.string.BradarOptHidePhone)).setChecked(BradarConfig.hidePhoneNumber));
                items.add(UItem.asCheck(ID_SHOW_USER_ID, getString(R.string.BradarOptShowUserId)).setChecked(BradarConfig.showUserIdInProfile));
                items.add(UItem.asCheck(ID_SHOW_DC_ID, getString(R.string.BradarOptShowDcId)).setChecked(BradarConfig.showDcIdInProfile));
                items.add(UItem.asCheck(ID_SHOW_REG_DATE, getString(R.string.BradarOptShowRegDate)).setChecked(BradarConfig.showRegDateInProfile));
                items.add(UItem.asButtonCheck(ID_LOCAL_PREMIUM, getString(R.string.BradarOptLocalPremium), getString(R.string.BradarOptLocalPremiumDesc)).setChecked(BradarConfig.localPremium));
                items.add(UItem.asShadow(getString(R.string.BradarProfileFooter)));
                break;
        }
    }

    public static String getBubbleRadiusLabel() {
        int val = BradarConfig.bubbleRadiusOverride >= 0 ? BradarConfig.bubbleRadiusOverride : SharedConfig.bubbleRadius;
        return val + " dp";
    }

    public static String getVoiceSpeedLabel() {
        return String.format(java.util.Locale.US, "%.2fx", BradarConfig.defaultVoiceSpeed).replace(".00x", ".0x").replace("50x", "5x");
    }

    public static CharSequence getDoubleTapLabel() {
        switch (BradarConfig.doubleTapAction) {
            case BradarConfig.DOUBLE_TAP_REPLY: return getString(R.string.BradarDoubleTapReply);
            case BradarConfig.DOUBLE_TAP_FORWARD: return getString(R.string.BradarDoubleTapForward);
            case BradarConfig.DOUBLE_TAP_COPY: return getString(R.string.BradarDoubleTapCopy);
            case BradarConfig.DOUBLE_TAP_NONE: return getString(R.string.BradarDoubleTapNone);
            default: return getString(R.string.BradarDoubleTapReaction);
        }
    }

    public static String getAccentLabel() {
        switch (BradarConfig.accentPreset) {
            case BradarConfig.ACCENT_EMERALD: return getString(R.string.BradarAccentEmerald);
            case BradarConfig.ACCENT_OCEAN: return getString(R.string.BradarAccentOcean);
            case BradarConfig.ACCENT_AMETHYST: return getString(R.string.BradarAccentAmethyst);
            case BradarConfig.ACCENT_CORAL: return getString(R.string.BradarAccentCoral);
            case BradarConfig.ACCENT_GOLD: return getString(R.string.BradarAccentGold);
            default: return getString(R.string.BradarAccentTelegram);
        }
    }

    public static String getFontStyleShortLabel() {
        switch (BradarConfig.fontStyle) {
            case BradarConfig.FONT_STYLE_SYSTEM: return getString(R.string.BradarFontSystem);
            case BradarConfig.FONT_STYLE_SERIF: return getString(R.string.BradarFontSerif);
            case BradarConfig.FONT_STYLE_MONO: return getString(R.string.BradarFontMono);
            default: return getString(R.string.BradarFontDefault);
        }
    }

    public static String getCategorySummary(int category) {
        BradarConfig.ensureLoaded();
        switch (category) {
            case CATEGORY_APPEARANCE:
                return getAccentLabel() + " · " + getFontStyleShortLabel() + " · " + getBubbleRadiusLabel();
            case CATEGORY_NAVIGATION: {
                StringBuilder sb = new StringBuilder(BradarConfig.isClassicNavBar() ? getString(R.string.BradarNavBarClassicShort) : getString(R.string.BradarNavBarPillShort));
                if (BradarConfig.hideNewsTab) sb.append(" · ").append(getString(R.string.BradarSubNoNews));
                if (BradarConfig.hideNewsTab && BradarConfig.hideContactsTab) sb.append(" · ").append(getString(R.string.BradarSubNoContacts));
                if (BradarConfig.compactChatList) sb.append(" · ").append(getString(R.string.BradarSubCompact));
                return sb.toString();
            }
            case CATEGORY_CHATS:
                return (app.exteraless.appearance.AppearanceConfig.md3Player.Bool() ? getString(R.string.BradarSubPlayerM3) : getString(R.string.BradarSubPlayerClassic)) + " · " + getDoubleTapLabel();
            case CATEGORY_PRIVACY:
                return (BradarConfig.isGhostModeAllActive() ? getString(R.string.BradarSubGhostOn) : getString(R.string.BradarSubGhostOff))
                    + " · " + LocaleController.formatString(R.string.BradarAntiDeleteStats, BradarConfig.getDeletedMessagesCount(), BradarConfig.getEditHistoryCount());
            case CATEGORY_PROFILE:
                return BradarConfig.localPremium ? getString(R.string.BradarSubLocalPremOn) : getString(R.string.BradarSubProfileStd);
            default:
                return "";
        }
    }

    private void onItemClick(UItem item, View view, int position, float x, float y) {
        Boolean toggled = toggleBooleanSetting(currentAccount, item.id);
        if (toggled != null) {
            toggleCheck(view, toggled);
            return;
        }
        switch (item.id) {
            case ID_BUBBLE_RADIUS: showBubbleRadiusDialog(); break;
            case ID_NAV_BAR_STYLE: showNavBarStyleDialog(); break;
            case ID_AVATAR_BORDER_SHAPE: showBorderShapeDialog(); break;
            case ID_AVATAR_BORDER_STYLE: showBorderStyleDialog(); break;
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
                if (typographyPreviewView != null) {
                    typographyPreviewView.invalidatePreview();
                }
                BulletinFactory.of(this).createSimpleBulletin(R.raw.info, getString(R.string.BradarRestartHint)).show();
                break;
            case ID_CHAT_FONT_SIZE: showChatFontSizeDialog(); break;
            case ID_DOUBLE_TAP_ACTION: showDoubleTapDialog(); break;
            case ID_DEFAULT_VOICE_SPEED: showVoiceSpeedDialog(); break;
            case ID_GHOST_MASTER:
                BradarConfig.setGhostModeAll(!BradarConfig.isGhostModeAllActive());
                listView.adapter.update(true);
                break;
            case ID_GHOST_EXCLUDED: showGhostExcludedDialog(); break;
            case ID_HIDDEN_CHATS: BradarHiddenChatsActivity.openWithAuth(this); break;
            case ID_ANTI_DELETE_JOURNAL: presentFragment(new BradarAntiDeleteActivity()); break;
            case ID_CHAT_ANIM_STYLE: showChatAnimStyleDialog(); break;
            case ID_CLEAR_ANTI_DELETE:
                BradarConfig.clearLocalAntiDeleteCache();
                listView.adapter.update(true);
                BulletinFactory.of(this).createSimpleBulletin(R.raw.info, getString(R.string.BradarAntiDeleteCleared)).show();
                break;
        }
    }

    private static Boolean toggleBooleanSetting(int currentAccount, int id) {
        switch (id) {
            case ID_HIDE_STORIES:
                BradarConfig.hideStoriesInDialogs = !BradarConfig.hideStoriesInDialogs;
                BradarConfig.saveBoolean("hideStoriesInDialogs", BradarConfig.hideStoriesInDialogs);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.storiesUpdated);
                return BradarConfig.hideStoriesInDialogs;
            case ID_HIDE_FAB_DIALOGS:
                BradarConfig.hideFloatingButtonInDialogs = !BradarConfig.hideFloatingButtonInDialogs;
                BradarConfig.saveBoolean("hideFloatingButtonInDialogs", BradarConfig.hideFloatingButtonInDialogs);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.dialogsNeedReload);
                return BradarConfig.hideFloatingButtonInDialogs;
            case ID_HIDE_SPONSORED:
                BradarConfig.hideSponsoredMessages = !BradarConfig.hideSponsoredMessages;
                BradarConfig.saveBoolean("hideSponsoredMessages", BradarConfig.hideSponsoredMessages);
                return BradarConfig.hideSponsoredMessages;
            case ID_EXACT_NUMBERS:
                BradarConfig.showExactNumbers = !BradarConfig.showExactNumbers;
                BradarConfig.saveBoolean("showExactNumbers", BradarConfig.showExactNumbers);
                return BradarConfig.showExactNumbers;
            case ID_TIME_SECONDS:
                BradarConfig.showTimeWithSeconds = !BradarConfig.showTimeWithSeconds;
                BradarConfig.saveBoolean("showTimeWithSeconds", BradarConfig.showTimeWithSeconds);
                LocaleController.getInstance().recreateFormatters();
                return BradarConfig.showTimeWithSeconds;
            case ID_COMPACT_CHATS:
                BradarConfig.compactChatList = !BradarConfig.compactChatList;
                BradarConfig.saveBoolean("compactChatList", BradarConfig.compactChatList);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.dialogsNeedReload);
                return BradarConfig.compactChatList;
            case ID_DISABLE_BLUR:
                BradarConfig.disableBlur = !BradarConfig.disableBlur;
                BradarConfig.saveBoolean("disableBlur", BradarConfig.disableBlur);
                return BradarConfig.disableBlur;
            case ID_M3_PLAYER:
                boolean nextMd3 = !app.exteraless.appearance.AppearanceConfig.md3Player.Bool();
                app.exteraless.appearance.AppearanceConfig.md3Player.setConfigBool(nextMd3);
                return nextMd3;
            case ID_AVATAR_BORDER_ENABLED:
                BradarConfig.avatarBorderEnabled = !BradarConfig.avatarBorderEnabled;
                BradarConfig.saveBoolean("avatarBorderEnabled", BradarConfig.avatarBorderEnabled);
                notifyAvatarBorderChangedStatic(currentAccount);
                return BradarConfig.avatarBorderEnabled;
            case ID_HIDE_AVATARS_DIALOGS:
                BradarConfig.hideAvatarsInDialogs = !BradarConfig.hideAvatarsInDialogs;
                BradarConfig.saveBoolean("hideAvatarsInDialogs", BradarConfig.hideAvatarsInDialogs);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.dialogsNeedReload);
                return BradarConfig.hideAvatarsInDialogs;
            case ID_HIDE_AVATARS_GROUPS:
                BradarConfig.hideAvatarsInGroups = !BradarConfig.hideAvatarsInGroups;
                BradarConfig.saveBoolean("hideAvatarsInGroups", BradarConfig.hideAvatarsInGroups);
                return BradarConfig.hideAvatarsInGroups;
            case ID_HIDE_AVATAR_SETTINGS:
                BradarConfig.hideAvatarInSettings = !BradarConfig.hideAvatarInSettings;
                BradarConfig.saveBoolean("hideAvatarInSettings", BradarConfig.hideAvatarInSettings);
                return BradarConfig.hideAvatarInSettings;
            case ID_DISABLE_STORIES_RING:
                BradarConfig.disableStoriesRing = !BradarConfig.disableStoriesRing;
                BradarConfig.saveBoolean("disableStoriesRing", BradarConfig.disableStoriesRing);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.dialogsNeedReload);
                return BradarConfig.disableStoriesRing;
            case ID_BOLD_CHAT_TITLES:
                BradarConfig.boldChatTitles = !BradarConfig.boldChatTitles;
                BradarConfig.saveBoolean("boldChatTitles", BradarConfig.boldChatTitles);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.dialogsNeedReload);
                return BradarConfig.boldChatTitles;
            case ID_MONO_TIMESTAMPS:
                BradarConfig.monospaceTimestamps = !BradarConfig.monospaceTimestamps;
                BradarConfig.saveBoolean("monospaceTimestamps", BradarConfig.monospaceTimestamps);
                return BradarConfig.monospaceTimestamps;
            case ID_ICON_EDITED:
                BradarConfig.iconEditedLabel = !BradarConfig.iconEditedLabel;
                BradarConfig.saveBoolean("iconEditedLabel", BradarConfig.iconEditedLabel);
                return BradarConfig.iconEditedLabel;
            case ID_DISABLE_EMOJI_STATUS:
                BradarConfig.disableEmojiStatuses = !BradarConfig.disableEmojiStatuses;
                BradarConfig.saveBoolean("disableEmojiStatuses", BradarConfig.disableEmojiStatuses);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.dialogsNeedReload);
                return BradarConfig.disableEmojiStatuses;

            case ID_HIDE_KEYBOARD_SCROLL:
                BradarConfig.hideKeyboardOnScroll = !BradarConfig.hideKeyboardOnScroll;
                BradarConfig.saveBoolean("hideKeyboardOnScroll", BradarConfig.hideKeyboardOnScroll);
                return BradarConfig.hideKeyboardOnScroll;
            case ID_DISABLE_NEXT_CHANNEL:
                BradarConfig.disableNextChannel = !BradarConfig.disableNextChannel;
                BradarConfig.saveBoolean("disableNextChannel", BradarConfig.disableNextChannel);
                return BradarConfig.disableNextChannel;
            case ID_DISABLE_PROXIMITY:
                BradarConfig.disableProximitySensor = !BradarConfig.disableProximitySensor;
                BradarConfig.saveBoolean("disableProximitySensor", BradarConfig.disableProximitySensor);
                return BradarConfig.disableProximitySensor;
            case ID_DISABLE_AUTOPLAY_GIF:
                BradarConfig.disableAutoPlayGifs = !BradarConfig.disableAutoPlayGifs;
                BradarConfig.saveBoolean("disableAutoPlayGifs", BradarConfig.disableAutoPlayGifs);
                return BradarConfig.disableAutoPlayGifs;
            case ID_HIDE_INPUT_GIFT:
                BradarConfig.hideInputGiftButton = !BradarConfig.hideInputGiftButton;
                BradarConfig.saveBoolean("hideInputGiftButton", BradarConfig.hideInputGiftButton);
                return BradarConfig.hideInputGiftButton;
            case ID_CONFIRM_LINKS:
                BradarConfig.confirmExternalLinks = !BradarConfig.confirmExternalLinks;
                BradarConfig.saveBoolean("confirmExternalLinks", BradarConfig.confirmExternalLinks);
                return BradarConfig.confirmExternalLinks;
            case ID_TRANSLATE_NO_LIMIT:
                BradarConfig.translateNoLimitUI = !BradarConfig.translateNoLimitUI;
                BradarConfig.saveBoolean("translateNoLimitUI", BradarConfig.translateNoLimitUI);
                return BradarConfig.translateNoLimitUI;
            case ID_DISABLE_VOICE_AUTOPAUSE:
                BradarConfig.disableVoiceAutoPauseOnScroll = !BradarConfig.disableVoiceAutoPauseOnScroll;
                BradarConfig.saveBoolean("disableVoiceAutoPauseOnScroll", BradarConfig.disableVoiceAutoPauseOnScroll);
                return BradarConfig.disableVoiceAutoPauseOnScroll;
            case ID_PHOTO_HQ_DEFAULT:
                SharedConfig.photoHighQualityDefault = !SharedConfig.photoHighQualityDefault;
                org.telegram.messenger.MessagesController.getGlobalMainSettings().edit()
                    .putBoolean("photoHighQualityDefault", SharedConfig.photoHighQualityDefault).apply();
                return SharedConfig.photoHighQualityDefault;
            case ID_FORWARD_NO_QUOTE:
                BradarConfig.forwardWithoutQuote = !BradarConfig.forwardWithoutQuote;
                BradarConfig.saveBoolean("forwardWithoutQuote", BradarConfig.forwardWithoutQuote);
                return BradarConfig.forwardWithoutQuote;
            case ID_SHOW_MESSAGE_ID:
                BradarConfig.showMessageId = !BradarConfig.showMessageId;
                BradarConfig.saveBoolean("showMessageId", BradarConfig.showMessageId);
                return BradarConfig.showMessageId;
            case ID_CONFIRM_STICKERS:
                BradarConfig.confirmSendStickers = !BradarConfig.confirmSendStickers;
                BradarConfig.saveBoolean("confirmSendStickers", BradarConfig.confirmSendStickers);
                return BradarConfig.confirmSendStickers;
            case ID_CONFIRM_VOICE:
                BradarConfig.confirmSendVoice = !BradarConfig.confirmSendVoice;
                BradarConfig.saveBoolean("confirmSendVoice", BradarConfig.confirmSendVoice);
                return BradarConfig.confirmSendVoice;
            case ID_CONFIRM_CALLS:
                BradarConfig.confirmCalls = !BradarConfig.confirmCalls;
                BradarConfig.saveBoolean("confirmCalls", BradarConfig.confirmCalls);
                return BradarConfig.confirmCalls;

            case ID_HIDE_NEWS_TAB:
                BradarConfig.hideNewsTab = !BradarConfig.hideNewsTab;
                BradarConfig.saveBoolean("hideNewsTab", BradarConfig.hideNewsTab);
                NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.reloadInterface);
                return BradarConfig.hideNewsTab;
            case ID_HIDE_CONTACTS_TAB:
                BradarConfig.hideContactsTab = !BradarConfig.hideContactsTab;
                BradarConfig.saveBoolean("hideContactsTab", BradarConfig.hideContactsTab);
                NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.reloadInterface);
                return BradarConfig.hideContactsTab;
            case ID_HIDE_ALL_CHATS_TAB:
                BradarConfig.hideAllChatsTab = !BradarConfig.hideAllChatsTab;
                BradarConfig.saveBoolean("hideAllChatsTab", BradarConfig.hideAllChatsTab);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.dialogFiltersUpdated);
                return BradarConfig.hideAllChatsTab;
            case ID_HIDE_ARCHIVE:
                BradarConfig.hideArchiveInDialogs = !BradarConfig.hideArchiveInDialogs;
                BradarConfig.saveBoolean("hideArchiveInDialogs", BradarConfig.hideArchiveInDialogs);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.dialogsNeedReload);
                return BradarConfig.hideArchiveInDialogs;
            case ID_HIDE_TABS_COUNTERS:
                BradarConfig.hideTabsUnreadCounters = !BradarConfig.hideTabsUnreadCounters;
                BradarConfig.saveBoolean("hideTabsUnreadCounters", BradarConfig.hideTabsUnreadCounters);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.dialogFiltersUpdated);
                return BradarConfig.hideTabsUnreadCounters;
            case ID_CONFIRM_EXIT:
                BradarConfig.confirmExitApp = !BradarConfig.confirmExitApp;
                BradarConfig.saveBoolean("confirmExitApp", BradarConfig.confirmExitApp);
                return BradarConfig.confirmExitApp;
            case ID_DONT_READ_MESSAGES:
                BradarConfig.dontSendReadMessages = !BradarConfig.dontSendReadMessages;
                BradarConfig.saveBoolean("dontSendReadMessages", BradarConfig.dontSendReadMessages);
                return BradarConfig.dontSendReadMessages;
            case ID_DONT_SEND_TYPING:
                BradarConfig.dontSendTyping = !BradarConfig.dontSendTyping;
                BradarConfig.saveBoolean("dontSendTyping", BradarConfig.dontSendTyping);
                return BradarConfig.dontSendTyping;
            case ID_DONT_READ_STORIES:
                BradarConfig.dontReadStories = !BradarConfig.dontReadStories;
                BradarConfig.saveBoolean("dontReadStories", BradarConfig.dontReadStories);
                return BradarConfig.dontReadStories;
            case ID_DONT_READ_VOICE:
                BradarConfig.dontReadVoiceMessages = !BradarConfig.dontReadVoiceMessages;
                BradarConfig.saveBoolean("dontReadVoiceMessages", BradarConfig.dontReadVoiceMessages);
                return BradarConfig.dontReadVoiceMessages;
            case ID_STAY_OFFLINE:
                BradarConfig.stayOffline = !BradarConfig.stayOffline;
                BradarConfig.saveBoolean("stayOffline", BradarConfig.stayOffline);
                return BradarConfig.stayOffline;
            case ID_SAVE_DELETED:
                BradarConfig.saveDeletedMessages = !BradarConfig.saveDeletedMessages;
                BradarConfig.saveBoolean("saveDeletedMessages", BradarConfig.saveDeletedMessages);
                return BradarConfig.saveDeletedMessages;
            case ID_SAVE_EDIT_HISTORY:
                BradarConfig.saveEditHistory = !BradarConfig.saveEditHistory;
                BradarConfig.saveBoolean("saveEditHistory", BradarConfig.saveEditHistory);
                return BradarConfig.saveEditHistory;
            case ID_DISABLE_SCREENSHOTS:
                BradarConfig.disableScreenshots = !BradarConfig.disableScreenshots;
                BradarConfig.saveBoolean("disableScreenshots", BradarConfig.disableScreenshots);
                if (LaunchActivity.instance != null && LaunchActivity.instance.flagSecureReason != null) {
                    LaunchActivity.instance.flagSecureReason.invalidate();
                }
                return BradarConfig.disableScreenshots;
            case ID_SAVE_DELETED_MEDIA:
                BradarConfig.saveDeletedMedia = !BradarConfig.saveDeletedMedia;
                BradarConfig.saveBoolean("saveDeletedMedia", BradarConfig.saveDeletedMedia);
                return BradarConfig.saveDeletedMedia;
            case ID_ANTI_TIMER_MEDIA:
                BradarConfig.antiTimerMedia = !BradarConfig.antiTimerMedia;
                BradarConfig.saveBoolean("antiTimerMedia", BradarConfig.antiTimerMedia);
                return BradarConfig.antiTimerMedia;
            case ID_CHAT_ENTER_ANIM:
                BradarConfig.chatListEnterAnim = !BradarConfig.chatListEnterAnim;
                BradarConfig.saveBoolean("chatListEnterAnim", BradarConfig.chatListEnterAnim);
                return BradarConfig.chatListEnterAnim;
            case ID_CHAT_SCROLL_ANIM:
                BradarConfig.chatListScrollAnim = !BradarConfig.chatListScrollAnim;
                BradarConfig.saveBoolean("chatListScrollAnim", BradarConfig.chatListScrollAnim);
                return BradarConfig.chatListScrollAnim;
            case ID_HIDE_PHONE:
                BradarConfig.hidePhoneNumber = !BradarConfig.hidePhoneNumber;
                BradarConfig.saveBoolean("hidePhoneNumber", BradarConfig.hidePhoneNumber);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.mainUserInfoChanged);
                return BradarConfig.hidePhoneNumber;
            case ID_SHOW_USER_ID:
                BradarConfig.showUserIdInProfile = !BradarConfig.showUserIdInProfile;
                BradarConfig.saveBoolean("showUserIdInProfile", BradarConfig.showUserIdInProfile);
                return BradarConfig.showUserIdInProfile;
            case ID_SHOW_DC_ID:
                BradarConfig.showDcIdInProfile = !BradarConfig.showDcIdInProfile;
                BradarConfig.saveBoolean("showDcIdInProfile", BradarConfig.showDcIdInProfile);
                return BradarConfig.showDcIdInProfile;
            case ID_SHOW_REG_DATE:
                BradarConfig.showRegDateInProfile = !BradarConfig.showRegDateInProfile;
                BradarConfig.saveBoolean("showRegDateInProfile", BradarConfig.showRegDateInProfile);
                return BradarConfig.showRegDateInProfile;
            case ID_LOCAL_PREMIUM:
                BradarConfig.localPremium = !BradarConfig.localPremium;
                BradarConfig.saveBoolean("localPremium", BradarConfig.localPremium);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.currentUserPremiumStatusChanged);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.mainUserInfoChanged);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.dialogsNeedReload);
                return BradarConfig.localPremium;
            default:
                return null;
        }
    }

    public static String getCategoryTitleFor(int category) {
        switch (category) {
            case CATEGORY_APPEARANCE: return getString(R.string.BradarCatAppearance);
            case CATEGORY_CHATS: return getString(R.string.BradarCatChats);
            case CATEGORY_NAVIGATION: return getString(R.string.BradarCatNavigation);
            case CATEGORY_PRIVACY: return getString(R.string.BradarCatPrivacyShort);
            case CATEGORY_PROFILE: return getString(R.string.BradarCatProfile);
            default: return getString(R.string.BradarSettingsTitle);
        }
    }

    private static int getCategoryForSettingId(int id) {
        switch (id) {
            case ID_DISABLE_BLUR: case ID_BUBBLE_RADIUS: case ID_EXACT_NUMBERS: case ID_TIME_SECONDS:
            case ID_AVATAR_BORDER_ENABLED: case ID_AVATAR_BORDER_SHAPE: case ID_AVATAR_BORDER_STYLE:
            case ID_HIDE_AVATARS_DIALOGS: case ID_HIDE_AVATARS_GROUPS: case ID_HIDE_AVATAR_SETTINGS:
            case ID_DISABLE_STORIES_RING: case ID_FONT_DEFAULT: case ID_FONT_SYSTEM: case ID_FONT_SERIF:
            case ID_FONT_MONO: case ID_CHAT_FONT_SIZE: case ID_BOLD_CHAT_TITLES: case ID_MONO_TIMESTAMPS:
            case ID_ICON_EDITED: case ID_DISABLE_EMOJI_STATUS:
                return CATEGORY_APPEARANCE;
            case ID_NAV_BAR_STYLE: case ID_HIDE_NEWS_TAB: case ID_HIDE_CONTACTS_TAB:
            case ID_COMPACT_CHATS: case ID_HIDE_STORIES: case ID_HIDE_FAB_DIALOGS:
            case ID_HIDE_ARCHIVE: case ID_HIDE_ALL_CHATS_TAB: case ID_HIDE_TABS_COUNTERS: case ID_CONFIRM_EXIT:
            case ID_CHAT_ENTER_ANIM: case ID_CHAT_SCROLL_ANIM: case ID_CHAT_ANIM_STYLE:
                return CATEGORY_NAVIGATION;
            case ID_DONT_READ_MESSAGES: case ID_DONT_SEND_TYPING: case ID_DONT_READ_STORIES:
            case ID_DONT_READ_VOICE: case ID_STAY_OFFLINE: case ID_SAVE_DELETED: case ID_SAVE_DELETED_MEDIA:
            case ID_SAVE_EDIT_HISTORY: case ID_DISABLE_SCREENSHOTS: case ID_GHOST_EXCLUDED: case ID_CLEAR_ANTI_DELETE:
            case ID_ANTI_TIMER_MEDIA: case ID_ANTI_DELETE_JOURNAL:
                return CATEGORY_PRIVACY;
            case ID_HIDE_PHONE: case ID_SHOW_USER_ID: case ID_SHOW_DC_ID: case ID_SHOW_REG_DATE: case ID_LOCAL_PREMIUM:
                return CATEGORY_PROFILE;
            default:
                return CATEGORY_CHATS;
        }
    }

    public static void handleSearchSettingClick(BaseFragment host, int currentAccount, int settingId, View view, Runnable refresh) {
        Boolean toggled = toggleBooleanSetting(currentAccount, settingId);
        if (toggled != null) {
            if (view instanceof TextCheckCell) {
                ((TextCheckCell) view).setChecked(toggled);
            } else if (view instanceof NotificationsCheckCell) {
                ((NotificationsCheckCell) view).setChecked(toggled);
            }
            if (refresh != null) refresh.run();
            return;
        }
        if (host != null) {
            host.presentFragment(new BradarCategorySettingsActivity(getCategoryForSettingId(settingId)));
        }
    }

    private static void addSearchEntry(String q, ArrayList<UItem> out, int idOffset, int id, int titleRes, String kw, boolean isCheck, boolean checked, String subValue) {
        String title = getString(titleRes);
        String cat = getCategoryTitleFor(getCategoryForSettingId(id));
        if (title.toLowerCase().contains(q) || kw.contains(q)) {
            if (isCheck) {
                out.add(UItem.asButtonCheck(idOffset + id, title, cat).setChecked(checked));
            } else {
                out.add(org.telegram.ui.SettingsActivity.SettingCell.Factory.of(idOffset + id, 0, 0, 0, title, cat, subValue));
            }
        }
    }

    public static void fillSettingSearchResults(String q, ArrayList<UItem> out, int idOffset) {
        addSearchEntry(q, out, idOffset, ID_DISABLE_BLUR, R.string.BradarOptDisableBlur, "блюр размытие blur", true, BradarConfig.disableBlur, null);
        addSearchEntry(q, out, idOffset, ID_BUBBLE_RADIUS, R.string.BradarOptBubbleRadius, "скругление углы пузыри радиус", false, false, getBubbleRadiusLabel());
        addSearchEntry(q, out, idOffset, ID_EXACT_NUMBERS, R.string.BradarOptExactNumbers, "точные числа 1k 1m", true, BradarConfig.showExactNumbers, null);
        addSearchEntry(q, out, idOffset, ID_TIME_SECONDS, R.string.BradarOptTimeSeconds, "секунды время", true, BradarConfig.showTimeWithSeconds, null);
        addSearchEntry(q, out, idOffset, ID_HIDE_AVATARS_DIALOGS, R.string.BradarOptHideAvatarsDialogs, "аватарки чаты диалоги", true, BradarConfig.hideAvatarsInDialogs, null);
        addSearchEntry(q, out, idOffset, ID_AVATAR_BORDER_ENABLED, R.string.BradarOptAvatarBorder, "обводка аватарки рамка контур своя", true, BradarConfig.avatarBorderEnabled, null);
        addSearchEntry(q, out, idOffset, ID_AVATAR_BORDER_SHAPE, R.string.BradarOptAvatarBorderShape, "форма обводки аватарки скругление квадрат круг", false, false, getBorderShapeLabel());
        addSearchEntry(q, out, idOffset, ID_AVATAR_BORDER_STYLE, R.string.BradarOptAvatarBorderStyle, "стиль обводки градиент пунктир двойная сплошная", false, false, getBorderStyleLabel());
        addSearchEntry(q, out, idOffset, ID_HIDE_AVATARS_GROUPS, R.string.BradarOptHideAvatarsGroups, "аватарки группы", true, BradarConfig.hideAvatarsInGroups, null);
        addSearchEntry(q, out, idOffset, ID_HIDE_AVATAR_SETTINGS, R.string.BradarOptHideAvatarSettings, "аватарка настройки", true, BradarConfig.hideAvatarInSettings, null);
        addSearchEntry(q, out, idOffset, ID_DISABLE_STORIES_RING, R.string.BradarOptDisableStoriesRing, "кольцо историй аватарки", true, BradarConfig.disableStoriesRing, null);
        addSearchEntry(q, out, idOffset, ID_CHAT_FONT_SIZE, R.string.BradarOptChatFontSize, "шрифт размер текст sp", false, false, SharedConfig.fontSize + " sp");
        addSearchEntry(q, out, idOffset, ID_BOLD_CHAT_TITLES, R.string.BradarOptBoldTitles, "жирные заголовки шрифт", true, BradarConfig.boldChatTitles, null);
        addSearchEntry(q, out, idOffset, ID_MONO_TIMESTAMPS, R.string.BradarOptMonoTimestamps, "моноширинное время шрифт", true, BradarConfig.monospaceTimestamps, null);
        addSearchEntry(q, out, idOffset, ID_ICON_EDITED, R.string.BradarOptIconEdited, "иконка ред edited", true, BradarConfig.iconEditedLabel, null);
        addSearchEntry(q, out, idOffset, ID_DISABLE_EMOJI_STATUS, R.string.BradarOptDisableEmojiStatus, "эмодзи статусы emoji", true, BradarConfig.disableEmojiStatuses, null);
        addSearchEntry(q, out, idOffset, ID_NAV_BAR_STYLE, R.string.BradarOptNavBarStyle, "панель навигации таблетка сплошная классическая", false, false, getNavBarStyleLabel());
        addSearchEntry(q, out, idOffset, ID_HIDE_NEWS_TAB, R.string.BradarOptHideNewsTab, "новости вкладка панель навигации", true, BradarConfig.hideNewsTab, null);
        addSearchEntry(q, out, idOffset, ID_HIDE_CONTACTS_TAB, R.string.BradarOptHideContactsTab, "контакты вкладка панель навигации", true, BradarConfig.hideContactsTab, null);
        addSearchEntry(q, out, idOffset, ID_COMPACT_CHATS, R.string.BradarOptCompactChats, "компактный список чатов", true, BradarConfig.compactChatList, null);
        addSearchEntry(q, out, idOffset, ID_HIDE_STORIES, R.string.BradarOptHideStories, "истории список чатов", true, BradarConfig.hideStoriesInDialogs, null);
        addSearchEntry(q, out, idOffset, ID_HIDE_FAB_DIALOGS, R.string.BradarOptHideFabDialogs, "кнопка нового чата fab", true, BradarConfig.hideFloatingButtonInDialogs, null);
        addSearchEntry(q, out, idOffset, ID_HIDE_ARCHIVE, R.string.BradarOptHideArchive, "архив список чатов", true, BradarConfig.hideArchiveInDialogs, null);
        addSearchEntry(q, out, idOffset, ID_HIDE_ALL_CHATS_TAB, R.string.BradarOptHideAllChatsTab, "все чаты вкладки папки", true, BradarConfig.hideAllChatsTab, null);
        addSearchEntry(q, out, idOffset, ID_HIDE_TABS_COUNTERS, R.string.BradarOptHideTabsCounters, "счетчики папки вкладки", true, BradarConfig.hideTabsUnreadCounters, null);
        addSearchEntry(q, out, idOffset, ID_CONFIRM_EXIT, R.string.BradarOptConfirmExit, "выход назад подтверждение", true, BradarConfig.confirmExitApp, null);
        addSearchEntry(q, out, idOffset, ID_CHAT_ENTER_ANIM, R.string.BradarOptChatEnterAnim, "анимация чаты вход появление", true, BradarConfig.chatListEnterAnim, null);
        addSearchEntry(q, out, idOffset, ID_CHAT_SCROLL_ANIM, R.string.BradarOptChatScrollAnim, "анимация чаты прокрутка скролл", true, BradarConfig.chatListScrollAnim, null);
        addSearchEntry(q, out, idOffset, ID_CHAT_ANIM_STYLE, R.string.BradarOptChatAnimStyle, "стиль анимации чаты список", false, false, getChatAnimStyleLabel());
        addSearchEntry(q, out, idOffset, ID_M3_PLAYER, R.string.BradarPlayerOptUseM3, "плеер md3 material design музыка аудио", true, app.exteraless.appearance.AppearanceConfig.md3Player.Bool(), null);
        addSearchEntry(q, out, idOffset, ID_PHOTO_HQ_DEFAULT, R.string.BradarOptPhotoHighQuality, "фото hd качество", true, SharedConfig.photoHighQualityDefault, null);
        addSearchEntry(q, out, idOffset, ID_DISABLE_AUTOPLAY_GIF, R.string.BradarOptDisableAutoPlayGif, "gif гиф автовоспроизведение", true, BradarConfig.disableAutoPlayGifs, null);
        addSearchEntry(q, out, idOffset, ID_DEFAULT_VOICE_SPEED, R.string.BradarOptDefaultVoiceSpeed, "скорость голосовых гс", false, false, getVoiceSpeedLabel());
        addSearchEntry(q, out, idOffset, ID_DISABLE_VOICE_AUTOPAUSE, R.string.BradarOptDisableVoiceAutoPause, "пауза голосовые гс", true, BradarConfig.disableVoiceAutoPauseOnScroll, null);
        addSearchEntry(q, out, idOffset, ID_DISABLE_PROXIMITY, R.string.BradarOptDisableProximity, "датчик приближения гс", true, BradarConfig.disableProximitySensor, null);
        addSearchEntry(q, out, idOffset, ID_DOUBLE_TAP_ACTION, R.string.BradarOptDoubleTap, "двойной тап реакция ответ", false, false, String.valueOf(getDoubleTapLabel()));
        addSearchEntry(q, out, idOffset, ID_HIDE_SPONSORED, R.string.BradarOptHideSponsored, "реклама спонсорские каналы", true, BradarConfig.hideSponsoredMessages, null);
        addSearchEntry(q, out, idOffset, ID_HIDE_INPUT_GIFT, R.string.BradarOptHideInputGift, "подарок поле ввода", true, BradarConfig.hideInputGiftButton, null);
        addSearchEntry(q, out, idOffset, ID_HIDE_KEYBOARD_SCROLL, R.string.BradarOptHideKeyboardScroll, "клавиатура прокрутка", true, BradarConfig.hideKeyboardOnScroll, null);
        addSearchEntry(q, out, idOffset, ID_DISABLE_NEXT_CHANNEL, R.string.BradarOptDisableNextChannel, "следующий канал переход", true, BradarConfig.disableNextChannel, null);
        addSearchEntry(q, out, idOffset, ID_FORWARD_NO_QUOTE, R.string.BradarOptForwardNoQuote, "пересылка без автора", true, BradarConfig.forwardWithoutQuote, null);
        addSearchEntry(q, out, idOffset, ID_SHOW_MESSAGE_ID, R.string.BradarOptShowMsgId, "id сообщения", true, BradarConfig.showMessageId, null);
        addSearchEntry(q, out, idOffset, ID_TRANSLATE_NO_LIMIT, R.string.BradarOptTranslateNoLimit, "перевод translate", true, BradarConfig.translateNoLimitUI, null);
        addSearchEntry(q, out, idOffset, ID_CONFIRM_STICKERS, R.string.BradarOptConfirmStickers, "подтверждать стикеры", true, BradarConfig.confirmSendStickers, null);
        addSearchEntry(q, out, idOffset, ID_CONFIRM_VOICE, R.string.BradarOptConfirmVoice, "подтверждать голосовые", true, BradarConfig.confirmSendVoice, null);
        addSearchEntry(q, out, idOffset, ID_CONFIRM_CALLS, R.string.BradarOptConfirmCalls, "подтверждать звонки", true, BradarConfig.confirmCalls, null);
        addSearchEntry(q, out, idOffset, ID_CONFIRM_LINKS, R.string.BradarOptConfirmLinks, "подтверждать ссылки внешние", true, BradarConfig.confirmExternalLinks, null);
        addSearchEntry(q, out, idOffset, ID_DONT_READ_MESSAGES, R.string.BradarOptDontReadMessages, "не читать призрак", true, BradarConfig.dontSendReadMessages, null);
        addSearchEntry(q, out, idOffset, ID_DONT_SEND_TYPING, R.string.BradarOptDontSendTyping, "печатает призрак", true, BradarConfig.dontSendTyping, null);
        addSearchEntry(q, out, idOffset, ID_DONT_READ_STORIES, R.string.BradarOptDontReadStories, "не читать истории призрак", true, BradarConfig.dontReadStories, null);
        addSearchEntry(q, out, idOffset, ID_DONT_READ_VOICE, R.string.BradarOptDontReadVoice, "не читать голосовые призрак", true, BradarConfig.dontReadVoiceMessages, null);
        addSearchEntry(q, out, idOffset, ID_STAY_OFFLINE, R.string.BradarOptStayOffline, "оффлайн offline призрак", true, BradarConfig.stayOffline, null);
        addSearchEntry(q, out, idOffset, ID_SAVE_DELETED, R.string.BradarOptSaveDeleted, "удаленные сообщения анти-удаление", true, BradarConfig.saveDeletedMessages, null);
        addSearchEntry(q, out, idOffset, ID_SAVE_DELETED_MEDIA, R.string.BradarOptSaveDeletedMedia, "удаленные медиа фото видео", true, BradarConfig.saveDeletedMedia, null);
        addSearchEntry(q, out, idOffset, ID_SAVE_EDIT_HISTORY, R.string.BradarOptSaveEditHistory, "история правок редактирование", true, BradarConfig.saveEditHistory, null);
        addSearchEntry(q, out, idOffset, ID_ANTI_TIMER_MEDIA, R.string.BradarOptAntiTimerMedia, "анти-таймер одноразовые фото видео секретные", true, BradarConfig.antiTimerMedia, null);
        addSearchEntry(q, out, idOffset, ID_ANTI_DELETE_JOURNAL, R.string.BradarAntiDeleteJournal, "журнал анти-удаления корзина удаленные", false, false, null);
        addSearchEntry(q, out, idOffset, ID_DISABLE_SCREENSHOTS, R.string.BradarOptDisableScreenshots, "скриншоты защита экран", true, BradarConfig.disableScreenshots, null);
        addSearchEntry(q, out, idOffset, ID_HIDE_PHONE, R.string.BradarOptHidePhone, "телефон номер скрыть профиль", true, BradarConfig.hidePhoneNumber, null);
        addSearchEntry(q, out, idOffset, ID_SHOW_USER_ID, R.string.BradarOptShowUserId, "id пользователя профиль", true, BradarConfig.showUserIdInProfile, null);
        addSearchEntry(q, out, idOffset, ID_SHOW_DC_ID, R.string.BradarOptShowDcId, "dc дата центр профиль", true, BradarConfig.showDcIdInProfile, null);
        addSearchEntry(q, out, idOffset, ID_SHOW_REG_DATE, R.string.BradarOptShowRegDate, "дата регистрации профиль", true, BradarConfig.showRegDateInProfile, null);
        addSearchEntry(q, out, idOffset, ID_LOCAL_PREMIUM, R.string.BradarOptLocalPremium, "локальный премиум premium", true, BradarConfig.localPremium, null);
    }

    private void showNavBarStyleDialog() {
        if (getParentActivity() == null) return;
        final CharSequence[] labels = {
            getString(R.string.BradarNavBarPill),
            getString(R.string.BradarNavBarClassic)
        };
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity(), resourceProvider);
        builder.setTitle(getString(R.string.BradarNavBarDialogTitle));
        builder.setItems(labels, (d, which) -> {
            BradarConfig.navBarStyle = which;
            BradarConfig.saveInt("navBarStyle", which);
            listView.adapter.update(true);
            NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.reloadInterface);
        });
        showDialog(builder.create());
    }

    public static String getNavBarStyleLabel() {
        return BradarConfig.isClassicNavBar()
            ? getString(R.string.BradarNavBarClassicShort)
            : getString(R.string.BradarNavBarPillShort);
    }

    private void showChatAnimStyleDialog() {
        if (getParentActivity() == null) return;
        final CharSequence[] labels = {
            getString(R.string.BradarAnimStyleSlideUp),
            getString(R.string.BradarAnimStyleFadeScale),
            getString(R.string.BradarAnimStyleSlideSide)
        };
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity(), resourceProvider);
        builder.setTitle(getString(R.string.BradarOptChatAnimStyle));
        builder.setItems(labels, (d, which) -> {
            BradarConfig.chatListAnimStyle = which;
            BradarConfig.saveInt("chatListAnimStyle", which);
            listView.adapter.update(true);
        });
        showDialog(builder.create());
    }

    public static String getChatAnimStyleLabel() {
        if (BradarConfig.chatListAnimStyle == 1) return getString(R.string.BradarAnimStyleFadeScale);
        if (BradarConfig.chatListAnimStyle == 2) return getString(R.string.BradarAnimStyleSlideSide);
        return getString(R.string.BradarAnimStyleSlideUp);
    }

    private static void notifyAvatarBorderChangedStatic(int account) {
        NotificationCenter.getInstance(account).postNotificationName(NotificationCenter.dialogsNeedReload);
        NotificationCenter.getInstance(account).postNotificationName(NotificationCenter.mainUserInfoChanged);
        NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.reloadInterface);
    }

    private void notifyAvatarBorderChanged() {
        notifyAvatarBorderChangedStatic(currentAccount);
    }

    private void showBorderShapeDialog() {
        if (getParentActivity() == null) return;
        final CharSequence[] labels = {
            getString(R.string.BradarBorderShapeAuto),
            getString(R.string.BradarBorderShapeCircle),
            getString(R.string.BradarBorderShapeRoundedSquare),
            getString(R.string.BradarBorderShapeSquare)
        };
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity(), resourceProvider);
        builder.setTitle(getString(R.string.BradarOptAvatarBorderShape));
        builder.setItems(labels, (d, which) -> {
            BradarConfig.avatarBorderShape = which;
            BradarConfig.saveInt("avatarBorderShape", which);
            if (avatarBorderPreviewView != null) avatarBorderPreviewView.invalidatePreview();
            listView.adapter.update(true);
            notifyAvatarBorderChanged();
        });
        showDialog(builder.create());
    }

    public static String getBorderShapeLabel() {
        switch (BradarConfig.avatarBorderShape) {
            case BradarConfig.BORDER_SHAPE_CIRCLE: return getString(R.string.BradarBorderShapeCircle);
            case BradarConfig.BORDER_SHAPE_ROUNDED_SQUARE: return getString(R.string.BradarBorderShapeRoundedSquare);
            case BradarConfig.BORDER_SHAPE_SQUARE: return getString(R.string.BradarBorderShapeSquare);
            default: return getString(R.string.BradarBorderShapeAuto);
        }
    }

    private void showBorderStyleDialog() {
        if (getParentActivity() == null) return;
        final CharSequence[] labels = {
            getString(R.string.BradarBorderStyleSolid),
            getString(R.string.BradarBorderStyleGradient),
            getString(R.string.BradarBorderStyleDashed),
            getString(R.string.BradarBorderStyleDouble)
        };
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity(), resourceProvider);
        builder.setTitle(getString(R.string.BradarOptAvatarBorderStyle));
        builder.setItems(labels, (d, which) -> {
            BradarConfig.avatarBorderStyle = which;
            BradarConfig.saveInt("avatarBorderStyle", which);
            if (avatarBorderPreviewView != null) avatarBorderPreviewView.invalidatePreview();
            listView.adapter.update(true);
            notifyAvatarBorderChanged();
        });
        showDialog(builder.create());
    }

    public static String getBorderStyleLabel() {
        switch (BradarConfig.avatarBorderStyle) {
            case BradarConfig.BORDER_STYLE_GRADIENT: return getString(R.string.BradarBorderStyleGradient);
            case BradarConfig.BORDER_STYLE_DASHED: return getString(R.string.BradarBorderStyleDashed);
            case BradarConfig.BORDER_STYLE_DOUBLE: return getString(R.string.BradarBorderStyleDouble);
            default: return getString(R.string.BradarBorderStyleSolid);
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
            if (appearancePreviewView != null) {
                appearancePreviewView.invalidatePreview();
            }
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
            if (typographyPreviewView != null) {
                typographyPreviewView.invalidatePreview();
            }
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

    private void showVoiceSpeedDialog() {
        if (getParentActivity() == null) return;
        final float[] speeds = {1.0f, 1.25f, 1.5f, 2.0f};
        final CharSequence[] labels = {"1.0x", "1.25x", "1.5x", "2.0x"};
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity(), resourceProvider);
        builder.setTitle(getString(R.string.BradarOptDefaultVoiceSpeed));
        builder.setItems(labels, (d, which) -> {
            float speed = speeds[which];
            BradarConfig.defaultVoiceSpeed = speed;
            BradarConfig.saveFloat("defaultVoiceSpeed", speed);
            MediaController.getInstance().setPlaybackSpeed(false, speed);
            listView.adapter.update(true);
        });
        showDialog(builder.create());
    }

    private void showGhostExcludedDialog() {
        if (getParentActivity() == null) return;
        java.util.List<Long> excluded = BradarConfig.getGhostExcludedDialogs();
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity(), resourceProvider);
        builder.setTitle(getString(R.string.BradarGhostExcludedTitle));
        if (excluded.isEmpty()) {
            builder.setMessage(getString(R.string.BradarGhostExcludedEmpty));
            builder.setPositiveButton(getString(R.string.OK), null);
            showDialog(builder.create());
            return;
        }
        CharSequence[] items = new CharSequence[excluded.size()];
        for (int i = 0; i < excluded.size(); i++) {
            items[i] = BradarHiddenChatsActivity.resolveDialogTitle(currentAccount, excluded.get(i));
        }
        builder.setItems(items, (d, which) -> {
            BradarConfig.toggleGhostExcluded(excluded.get(which));
            listView.adapter.update(true);
            BulletinFactory.of(this).createSimpleBulletin(R.raw.info, getString(R.string.BradarGhostExcludedRemoved)).show();
        });
        builder.setNeutralButton(getString(R.string.BradarGhostExcludedClear), (d, w) -> {
            BradarConfig.clearGhostExcluded();
            listView.adapter.update(true);
        });
        builder.setNegativeButton(getString(R.string.Close), null);
        showDialog(builder.create());
    }

    private void applyAccentGlobally() {
        Theme.applyTheme(Theme.getCurrentTheme(), Theme.isCurrentThemeNight());
        Theme.reloadWallpaper(true);
        NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.didSetNewTheme, false, true);
        if (simpleActionBar != null) {
            simpleActionBar.updateColors();
        }
        if (listView != null && listView.adapter != null) {
            listView.adapter.notifyDataSetChanged();
        }
        if (avatarBorderPreviewView != null) {
            avatarBorderPreviewView.invalidatePreview();
        }
        if (parentLayout != null) {
            for (BaseFragment frag : parentLayout.getFragmentStack()) {
                if (frag != null && frag != this && frag.getFragmentView() != null) {
                    frag.getFragmentView().invalidate();
                }
            }
            parentLayout.rebuildAllFragmentViews(false, false);
        }
    }

    private void toggleCheck(View view, boolean checked) {
        if (view instanceof TextCheckCell) {
            ((TextCheckCell) view).setChecked(checked);
        } else if (view instanceof NotificationsCheckCell) {
            ((NotificationsCheckCell) view).setChecked(checked);
        }
        if (appearancePreviewView != null) {
            appearancePreviewView.invalidatePreview();
        }
        if (typographyPreviewView != null) {
            typographyPreviewView.invalidatePreview();
        }
        if (avatarEditorView != null) {
            avatarEditorView.samplesView.invalidate();
        }
        if (avatarBorderPreviewView != null) {
            avatarBorderPreviewView.invalidatePreview();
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
                    int c0 = i == 0 ? BradarConfig.getAccentHighlightColor() : gradients[i][0];
                    int c1 = i == 0 ? BradarConfig.getAccentSecondaryColor() : gradients[i][1];
                    paint.setShader(new LinearGradient(left, top, left + size, top + size, c0, c1, Shader.TileMode.CLAMP));
                    canvas.drawRoundRect(rect, radius, radius, paint);
                    canvas.drawText(initials[i], rect.centerX(), rect.centerY() - textOffset, textPaint);
                    if (i == 0 && !BradarConfig.disableStoriesRing) {
                        Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                        ringPaint.setStyle(Paint.Style.STROKE);
                        ringPaint.setStrokeWidth(dp(2.2f));
                        ringPaint.setColor(BradarConfig.getAccentPrimaryColor());
                        RectF ringRect = new RectF(left - dp(4), top - dp(4), left + size + dp(4), top + size + dp(4));
                        canvas.drawRoundRect(ringRect, radius + dp(3), radius + dp(3), ringPaint);
                    }
                }
            }
        }
    }

    /**
     * Live chat bubble preview + interactive accent swatch bar for BradarGram Appearance category.
     */
    private static final class AppearancePreviewView extends LinearLayout {
        private final LinearLayout bubble;
        private final TextView senderView;
        private final TextView bodyView;
        private final TextView metaView;
        private final TextView accentTitleView;
        private final View[] swatchViews = new View[6];
        private final TextView[] checkMarks = new TextView[6];
        private final int[] presets = {
            BradarConfig.ACCENT_TELEGRAM,
            BradarConfig.ACCENT_EMERALD,
            BradarConfig.ACCENT_OCEAN,
            BradarConfig.ACCENT_AMETHYST,
            BradarConfig.ACCENT_CORAL,
            BradarConfig.ACCENT_GOLD
        };
        private final int[] swatchColors = {
            0xFF2AABEE, 0xFF28B885, 0xFF2C9CFF, 0xFF8F6BFF, 0xFFFF6B5A, 0xFFE5A93B
        };
        private final int[] labelRes = {
            R.string.BradarAccentTelegram, R.string.BradarAccentEmerald, R.string.BradarAccentOcean,
            R.string.BradarAccentAmethyst, R.string.BradarAccentCoral, R.string.BradarAccentGold
        };

        AppearancePreviewView(@NonNull Context context, Theme.ResourcesProvider resourcesProvider, Runnable onAccentChanged) {
            super(context);
            setOrientation(VERTICAL);
            setPadding(dp(16), dp(14), dp(16), dp(14));

            bubble = new LinearLayout(context);
            bubble.setOrientation(LinearLayout.VERTICAL);
            bubble.setPadding(dp(14), dp(10), dp(14), dp(10));

            senderView = new TextView(context);
            senderView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13.5f);
            senderView.setTypeface(AndroidUtilities.bold());
            senderView.setText(getString(R.string.BradarPreviewSampleSender));
            bubble.addView(senderView);

            bodyView = new TextView(context);
            bodyView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14.5f);
            bodyView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText, resourcesProvider));
            bodyView.setText(getString(R.string.BradarPreviewSampleMsg));
            bubble.addView(bodyView, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 0, 2, 0, 4));

            metaView = new TextView(context);
            metaView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11.5f);
            metaView.setGravity(Gravity.RIGHT);
            bubble.addView(metaView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
            addView(bubble, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 14));

            accentTitleView = new TextView(context);
            accentTitleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
            accentTitleView.setTypeface(AndroidUtilities.bold());
            accentTitleView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText, resourcesProvider));
            addView(accentTitleView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10));

            LinearLayout row = new LinearLayout(context);
            row.setOrientation(HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            for (int i = 0; i < presets.length; i++) {
                final int preset = presets[i];
                FrameLayout holder = new FrameLayout(context);
                holder.setPadding(dp(4), dp(4), dp(4), dp(4));
                TextView circle = new TextView(context);
                circle.setGravity(Gravity.CENTER);
                circle.setTextColor(0xFFFFFFFF);
                circle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
                circle.setTypeface(AndroidUtilities.bold());
                swatchViews[i] = circle;
                checkMarks[i] = circle;
                holder.addView(circle, LayoutHelper.createFrame(38, 38, Gravity.CENTER));
                holder.setOnClickListener(v -> {
                    if (BradarConfig.accentPreset != preset) {
                        BradarConfig.accentPreset = preset;
                        BradarConfig.saveInt("accentPreset", preset);
                        invalidatePreview();
                        if (onAccentChanged != null) {
                            onAccentChanged.run();
                        }
                    }
                });
                row.addView(holder, LayoutHelper.createLinear(0, 48, 1f));
            }
            addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
            invalidatePreview();
        }

        void invalidatePreview() {
            int radius = BradarConfig.bubbleRadiusOverride >= 0 ? BradarConfig.bubbleRadiusOverride : SharedConfig.bubbleRadius;
            int accent = BradarConfig.getAccentPrimaryColor();
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dp(radius));
            bg.setColor(Theme.getColor(Theme.key_chat_outBubble));
            bg.setStroke(dp(1), Theme.multAlpha(accent, 0.45f));
            bubble.setBackground(bg);
            senderView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText4));
            metaView.setTextColor(Theme.getColor(Theme.key_chat_outTimeText));
            String num = BradarConfig.showExactNumbers ? "12 480" : "12.4K";
            String time = BradarConfig.showTimeWithSeconds ? "20:45:18" : "20:45";
            metaView.setText(num + " · " + time);

            for (int i = 0; i < presets.length; i++) {
                boolean selected = BradarConfig.accentPreset == presets[i];
                GradientDrawable dot = new GradientDrawable();
                dot.setShape(GradientDrawable.OVAL);
                dot.setColor(swatchColors[i]);
                dot.setStroke(dp(selected ? 3 : 1), selected ? Theme.getColor(Theme.key_windowBackgroundWhiteBlackText) : 0x33FFFFFF);
                swatchViews[i].setBackground(dot);
                checkMarks[i].setText(selected ? "✓" : "");
                if (selected) {
                    accentTitleView.setText(getString(R.string.BradarAccentTheme) + ": " + getString(labelRes[i]));
                }
            }
        }
    }

    /**
     * Live typography preview for BradarGram Typography category.
     */
    private static final class TypographyPreviewView extends FrameLayout {
        private final TextView titleView;
        private final TextView messageView;
        private final TextView timeView;

        TypographyPreviewView(@NonNull Context context, Theme.ResourcesProvider resourcesProvider) {
            super(context);
            setPadding(dp(16), dp(14), dp(16), dp(14));

            LinearLayout box = new LinearLayout(context);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(dp(14), dp(10), dp(14), dp(10));
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dp(14));
            bg.setColor(Theme.multAlpha(BradarConfig.getAccentPrimaryColor(), Theme.isCurrentThemeDark() ? 0.18f : 0.10f));
            box.setBackground(bg);

            titleView = new TextView(context);
            titleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
            titleView.setTextColor(BradarConfig.getAccentPrimaryColor());
            titleView.setText(getString(R.string.BradarPreviewSampleSender));
            box.addView(titleView);

            messageView = new TextView(context);
            messageView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText, resourcesProvider));
            messageView.setText(getString(R.string.BradarPreviewSampleMsg));
            box.addView(messageView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 3, 0, 4));

            timeView = new TextView(context);
            timeView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11.5f);
            timeView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText3, resourcesProvider));
            timeView.setGravity(Gravity.RIGHT);
            box.addView(timeView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

            addView(box, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
            invalidatePreview();
        }

        void invalidatePreview() {
            titleView.setTypeface(BradarConfig.boldChatTitles ? AndroidUtilities.bold() : android.graphics.Typeface.DEFAULT);
            messageView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, SharedConfig.fontSize);
            messageView.setTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf"));
            timeView.setTypeface(BradarConfig.monospaceTimestamps ? android.graphics.Typeface.MONOSPACE : android.graphics.Typeface.DEFAULT);
            String edited = BradarConfig.iconEditedLabel ? "✎" : getString(R.string.EditedMessage);
            timeView.setText(edited + "  " + getString(R.string.BradarPreviewSampleTime));
        }
    }
}
