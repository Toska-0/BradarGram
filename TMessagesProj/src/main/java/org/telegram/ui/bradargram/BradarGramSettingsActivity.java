package org.telegram.ui.bradargram;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.LocaleController.getString;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.BuildVars;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.bradargram.BradarConfig;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.ActionBarMenuItem;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.SimpleActionBarMenuItem;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Cells.NotificationsCheckCell;
import org.telegram.ui.Cells.TextCheckCell;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.EditTextBoldCursor;
import org.telegram.ui.Components.IconBackgroundColors;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalRecyclerView;
import org.telegram.ui.LaunchActivity;
import org.telegram.ui.SettingsActivity;

import java.util.ArrayList;

/**
 * Main BradarGram mod settings screen with banner, account section, app section,
 * customization categories, privacy, profile, and settings data management.
 */
public class BradarGramSettingsActivity extends BaseFragment {

    private static final int ID_CUSTOM_APPEARANCE = 7;
    private static final int ID_CUSTOM_CHATS = 10;
    private static final int ID_CUSTOM_NAVIGATION = 11;

    private static final int ID_PRIVACY_GHOST = 12;
    private static final int ID_PROFILE_CUSTOM = 13;

    private static final int ID_EXPORT_IMPORT = 14;
    private static final int ID_RESET_DEFAULTS = 15;
    private static final int ID_CHECK_UPDATES = 16;
    private static final int ID_QUICK_GHOST = 17;
    private static final int ID_HIDDEN_CHATS = 18;
    private static final int ID_UPDATE_CHANNEL = 21;
    private static final int ID_AUTO_CHECK_UPDATES = 22;
    private static final int ID_BUG_REPORT = 23;
    private static final int ID_PLUGINS = 24;
    private static final int MENU_SEARCH = 1;
    private static final int ID_SEARCH_CAT_BASE = 200;
    private static final int ID_SEARCH_SETTING_BASE = 1000;

    private UniversalRecyclerView listView;
    private BradarBannerView bannerView;
    private String searchQuery = "";
    private boolean searching = false;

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
        simpleActionBar.setTitle(getString(R.string.BradarSettingsTitle));
        simpleActionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    if (simpleActionBar.isSearchFieldVisible()) {
                        simpleActionBar.closeSearchField();
                    } else {
                        finishFragment();
                    }
                }
            }
        });
        SimpleActionBarMenuItem searchItem = simpleActionBar.createMenu().addItem(MENU_SEARCH, R.drawable.outline_header_search);
        searchItem.setIsSearchField(true).setActionBarMenuItemSearchListener(new ActionBarMenuItem.ActionBarMenuItemSearchListener() {
            @Override
            public void onSearchExpand() {
                searching = true;
                searchQuery = "";
                if (listView != null && listView.adapter != null) {
                    listView.adapter.update(true);
                }
            }

            @Override
            public void onSearchCollapse() {
                searching = false;
                searchQuery = "";
                if (listView != null && listView.adapter != null) {
                    listView.adapter.update(true);
                }
            }

            @Override
            public void onTextChanged(EditText editText) {
                searchQuery = editText != null && editText.getText() != null ? editText.getText().toString().trim().toLowerCase() : "";
                if (listView != null && listView.adapter != null) {
                    listView.adapter.update(true);
                }
            }
        });
        simpleActionBar.setSearchFieldHint(getString(R.string.BradarSearchSettingsHint));

        bannerView = new BradarBannerView(context);
        bannerView.getCardView().setOnClickListener(v -> showAboutDialog());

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

    @Override
    public void onResume() {
        super.onResume();
        if (bannerView != null) {
            bannerView.updateThemeColors();
        }
        if (listView != null && listView.adapter != null) {
            listView.adapter.update(true);
        }
    }

    private void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        BradarConfig.ensureLoaded();

        if (searching && !TextUtils.isEmpty(searchQuery)) {
            fillSearchResults(items);
            return;
        }

        // Hero Banner
        items.add(UItem.asCustomShadow(bannerView));

        // Quick status
        items.add(UItem.asCheck(ID_QUICK_GHOST, getString(R.string.BradarOptGhostMaster)).setChecked(BradarConfig.isGhostModeAllActive()));
        items.add(UItem.asButton(ID_HIDDEN_CHATS, R.drawable.msg_secret, getString(R.string.BradarHiddenChatsTitle), String.valueOf(BradarConfig.getHiddenDialogs().size())));
        items.add(UItem.asButton(ID_PLUGINS, R.drawable.msg_plugins, getString(R.string.Plugins), String.valueOf(com.exteragram.messenger.plugins.PluginsController.getInstance().getVisiblePluginsCount())));
        items.add(UItem.asShadow(null));

        // Mod settings (5 balanced categories with 2-line native cards and live summaries)
        items.add(UItem.asHeader(getString(R.string.BradarSectionCustomization)));
        items.add(SettingsActivity.SettingCell.Factory.of(ID_CUSTOM_APPEARANCE, IconBackgroundColors.PURPLE.top, IconBackgroundColors.PURPLE.bottom, R.drawable.msg_palette, getString(R.string.BradarCatAppearance), BradarCategorySettingsActivity.getCategorySummary(BradarCategorySettingsActivity.CATEGORY_APPEARANCE)));
        items.add(SettingsActivity.SettingCell.Factory.of(ID_CUSTOM_NAVIGATION, IconBackgroundColors.BLUE_ALT.top, IconBackgroundColors.BLUE_ALT.bottom, R.drawable.settings_folders, getString(R.string.BradarCatNavigation), BradarCategorySettingsActivity.getCategorySummary(BradarCategorySettingsActivity.CATEGORY_NAVIGATION)));
        items.add(SettingsActivity.SettingCell.Factory.of(ID_CUSTOM_CHATS, IconBackgroundColors.ORANGE.top, IconBackgroundColors.ORANGE.bottom, R.drawable.settings_chat, getString(R.string.BradarCatChats), BradarCategorySettingsActivity.getCategorySummary(BradarCategorySettingsActivity.CATEGORY_CHATS)));
        items.add(SettingsActivity.SettingCell.Factory.of(ID_PRIVACY_GHOST, IconBackgroundColors.GREEN.top, IconBackgroundColors.GREEN.bottom, R.drawable.settings_privacy, getString(R.string.BradarCatPrivacy), BradarCategorySettingsActivity.getCategorySummary(BradarCategorySettingsActivity.CATEGORY_PRIVACY)));
        items.add(SettingsActivity.SettingCell.Factory.of(ID_PROFILE_CUSTOM, 0xFFB659FF, 0xFF617CFF, R.drawable.settings_premium, getString(R.string.BradarCatProfile), BradarCategorySettingsActivity.getCategorySummary(BradarCategorySettingsActivity.CATEGORY_PROFILE)));
        items.add(UItem.asShadow(null));

        // Updates & Diagnostics section
        String cachedUpdate = BradarUpdater.getCachedAvailableVersionLabel();
        String updateBadge = !TextUtils.isEmpty(cachedUpdate)
            ? LocaleController.formatString(R.string.BradarUpdaterBadgeAvailable, cachedUpdate)
            : BradarConfig.MOD_VERSION;
        items.add(UItem.asHeader(getString(R.string.BradarSectionUpdates)));
        items.add(UItem.asButton(ID_CHECK_UPDATES, R.drawable.msg_download, getString(R.string.BradarCheckUpdates), updateBadge));
        items.add(UItem.asButton(ID_UPDATE_CHANNEL, R.drawable.msg_reorder, getString(R.string.BradarUpdaterChannel), getUpdateChannelLabel()));
        items.add(UItem.asCheck(ID_AUTO_CHECK_UPDATES, getString(R.string.BradarUpdaterAutoCheck)).setChecked(BradarConfig.autoCheckUpdatesOnStart));
        items.add(UItem.asButton(ID_BUG_REPORT, R.drawable.msg_report, getString(R.string.BradarBugReport)));
        items.add(UItem.asShadow(null));

        // Settings Data section
        items.add(UItem.asHeader(getString(R.string.BradarSectionSettingsData)));
        items.add(UItem.asButton(ID_EXPORT_IMPORT, R.drawable.msg_shareout, getString(R.string.BradarDataExportImport)));
        items.add(UItem.asButton(ID_RESET_DEFAULTS, R.drawable.msg_reset, getString(R.string.BradarDataReset)).setEnabled(!BradarConfig.isDefaultConfig()));
        items.add(UItem.asShadow(getString(R.string.BradarMainFooter)));
    }

    private void onItemClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case ID_CUSTOM_APPEARANCE:
                presentFragment(new BradarCategorySettingsActivity(BradarCategorySettingsActivity.CATEGORY_APPEARANCE));
                break;

            case ID_CUSTOM_CHATS:
                presentFragment(new BradarCategorySettingsActivity(BradarCategorySettingsActivity.CATEGORY_CHATS));
                break;

            case ID_CUSTOM_NAVIGATION:
                presentFragment(new BradarCategorySettingsActivity(BradarCategorySettingsActivity.CATEGORY_NAVIGATION));
                break;

            case ID_PRIVACY_GHOST:
                presentFragment(new BradarCategorySettingsActivity(BradarCategorySettingsActivity.CATEGORY_PRIVACY));
                break;

            case ID_PROFILE_CUSTOM:
                presentFragment(new BradarCategorySettingsActivity(BradarCategorySettingsActivity.CATEGORY_PROFILE));
                break;

            case ID_EXPORT_IMPORT:
                showExportImportDialog();
                break;

            case ID_RESET_DEFAULTS:
                showResetDialog();
                break;

            case ID_CHECK_UPDATES:
                BradarUpdater.checkAndDownloadUpdate(this);
                break;

            case ID_QUICK_GHOST:
                boolean enable = !BradarConfig.isGhostModeAllActive();
                BradarConfig.setGhostModeAll(enable);
                if (view instanceof TextCheckCell) {
                    ((TextCheckCell) view).setChecked(enable);
                } else if (view instanceof NotificationsCheckCell) {
                    ((NotificationsCheckCell) view).setChecked(enable);
                }
                if (bannerView != null) {
                    bannerView.updateThemeColors();
                }
                listView.adapter.update(true);
                break;

            case ID_HIDDEN_CHATS:
                BradarHiddenChatsActivity.openWithAuth(this);
                break;

            case ID_PLUGINS:
                presentFragment(new com.exteragram.messenger.plugins.ui.PluginsActivity());
                break;

            case ID_UPDATE_CHANNEL:
                showUpdateChannelDialog();
                break;

            case ID_AUTO_CHECK_UPDATES:
                BradarConfig.autoCheckUpdatesOnStart = !BradarConfig.autoCheckUpdatesOnStart;
                BradarConfig.saveBoolean("autoCheckUpdatesOnStart", BradarConfig.autoCheckUpdatesOnStart);
                if (view instanceof TextCheckCell) {
                    ((TextCheckCell) view).setChecked(BradarConfig.autoCheckUpdatesOnStart);
                }
                listView.adapter.update(true);
                break;

            case ID_BUG_REPORT:
                handleBugReport();
                break;

            default:
                if (item.id >= ID_SEARCH_SETTING_BASE) {
                    BradarCategorySettingsActivity.handleSearchSettingClick(this, currentAccount, item.id - ID_SEARCH_SETTING_BASE, view, () -> {
                        if (bannerView != null) {
                            bannerView.updateThemeColors();
                        }
                        if (listView != null && listView.adapter != null) {
                            listView.adapter.update(true);
                        }
                    });
                } else if (item.id >= ID_SEARCH_CAT_BASE && item.id < ID_SEARCH_CAT_BASE + 20) {
                    presentFragment(new BradarCategorySettingsActivity(item.id - ID_SEARCH_CAT_BASE));
                }
                break;
        }
    }

    private void fillSearchResults(ArrayList<UItem> items) {
        String q = searchQuery;
        addSearchMatch(items, ID_QUICK_GHOST, 0, getString(R.string.BradarOptGhostMaster), getString(R.string.BradarSectionPrivacy), true, BradarConfig.isGhostModeAllActive());
        addSearchMatch(items, ID_HIDDEN_CHATS, 0, getString(R.string.BradarHiddenChatsTitle), getString(R.string.BradarHeaderSecurity), false, false);
        addSearchMatch(items, ID_PLUGINS, 0, getString(R.string.Plugins), "плагины plugins python", false, false);
        addSearchMatch(items, ID_CHECK_UPDATES, 0, getString(R.string.BradarCheckUpdates), BradarConfig.MOD_VERSION, false, false);
        addSearchMatch(items, ID_UPDATE_CHANNEL, 0, getString(R.string.BradarUpdaterChannel), getUpdateChannelLabel(), false, false);
        addSearchMatch(items, ID_BUG_REPORT, 0, getString(R.string.BradarBugReport), "GitHub Issues", false, false);
        addSearchMatch(items, ID_EXPORT_IMPORT, 0, getString(R.string.BradarDataExportImport), getString(R.string.BradarSectionSettingsData), false, false);

        final int[] cats = {
            BradarCategorySettingsActivity.CATEGORY_APPEARANCE,
            BradarCategorySettingsActivity.CATEGORY_NAVIGATION,
            BradarCategorySettingsActivity.CATEGORY_CHATS,
            BradarCategorySettingsActivity.CATEGORY_PRIVACY,
            BradarCategorySettingsActivity.CATEGORY_PROFILE
        };
        final String[] catKeywords = {
            "внешний вид акцент цвет тема блюр размытие скругление углы числа секунды аватарки обводка рамка шрифт заголовки эмодзи",
            "список чатов навигация панель таблетка сплошная новости контакты компактный истории кнопка нового чата архив все чаты счетчики выход",
            "чаты медиа плеер md3 фото hd gif голос датчик приближения двойной тап реклама подарок клавиатура канал пересылка ссылки перевод id стикеры звонки",
            "приватность призрак не читать печатает истории оффлайн исключения анти-удаление история правок скриншоты",
            "профиль телефон id дата центр регистрация премиум premium"
        };
        for (int i = 0; i < cats.length; i++) {
            String title = BradarCategorySettingsActivity.getCategoryTitleFor(cats[i]);
            if (title.toLowerCase().contains(q) || catKeywords[i].contains(q)) {
                items.add(SettingsActivity.SettingCell.Factory.of(ID_SEARCH_CAT_BASE + cats[i], IconBackgroundColors.BLUE_DEEP.top, IconBackgroundColors.BLUE_DEEP.bottom, R.drawable.msg_settings_old, title, BradarCategorySettingsActivity.getCategorySummary(cats[i])));
            }
        }
        BradarCategorySettingsActivity.fillSettingSearchResults(q, items, ID_SEARCH_SETTING_BASE);
        if (items.isEmpty()) {
            items.add(UItem.asShadow(getString(R.string.BradarSearchNoResults)));
        }
    }

    private void addSearchMatch(ArrayList<UItem> items, int id, int icon, String title, String sub, boolean isCheck, boolean checked) {
        String q = searchQuery;
        if (title.toLowerCase().contains(q) || (sub != null && sub.toLowerCase().contains(q))) {
            if (isCheck) {
                items.add(UItem.asCheck(id, title).setChecked(checked));
            } else {
                items.add(UItem.asButton(id, icon, title, sub));
            }
        }
    }

    private String getUpdateChannelLabel() {
        return BradarConfig.updateChannel == BradarConfig.UPDATE_CHANNEL_STABLE
            ? getString(R.string.BradarUpdaterChannelStable)
            : getString(R.string.BradarUpdaterChannelBeta);
    }

    private void showUpdateChannelDialog() {
        if (getParentActivity() == null) return;
        final CharSequence[] labels = {
            getString(R.string.BradarUpdaterChannelBeta),
            getString(R.string.BradarUpdaterChannelStable)
        };
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity(), resourceProvider);
        builder.setTitle(getString(R.string.BradarUpdaterChannel));
        builder.setItems(labels, (d, which) -> {
            BradarConfig.updateChannel = which;
            BradarConfig.saveInt("updateChannel", which);
            listView.adapter.update(true);
        });
        showDialog(builder.create());
    }

    private void handleBugReport() {
        if (getParentActivity() == null) return;
        String report = BradarConfig.buildBugReport();
        AndroidUtilities.addToClipboard(report);
        BulletinFactory.of(this).createSimpleBulletin(R.raw.copy, getString(R.string.BradarBugReportCopied)).show();
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity(), resourceProvider);
        builder.setTitle(getString(R.string.BradarBugReport));
        builder.setMessage(getString(R.string.BradarBugReportDialogMsg));
        builder.setPositiveButton(getString(R.string.BradarOpenGithubIssues), (d, w) -> {
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/" + BradarConfig.GITHUB_REPO + "/issues/new"));
                getParentActivity().startActivity(intent);
            } catch (Exception ignored) {
            }
        });
        builder.setNegativeButton(getString(R.string.Close), null);
        showDialog(builder.create());
    }

    private void showAboutDialog() {
        TLRPC.User me = UserConfig.getInstance(currentAccount).getCurrentUser();
        String userLine = me != null ? ("@" + (me.username != null ? me.username : String.valueOf(me.id))) : "Guest";
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity(), resourceProvider);
        builder.setTitle("BradarGram " + BradarConfig.MOD_VERSION);
        builder.setMessage(LocaleController.formatString(
            R.string.BradarAboutBody,
            BradarConfig.MOD_VERSION,
            BuildVars.BUILD_VERSION_STRING,
            userLine
        ));
        builder.setPositiveButton(getString(R.string.OK), null);
        showDialog(builder.create());
    }

    private void showExportImportDialog() {
        Context context = getParentActivity();
        if (context == null) return;
        AlertDialog.Builder builder = new AlertDialog.Builder(context, resourceProvider);
        builder.setTitle(getString(R.string.BradarDataExportImport));
        builder.setItems(new CharSequence[]{
            getString(R.string.BradarExportAction),
            getString(R.string.BradarExportFileAction),
            getString(R.string.BradarImportAction),
            getString(R.string.BradarImportFileAction)
        }, new int[]{
            R.drawable.msg_copy,
            R.drawable.msg_download,
            R.drawable.msg_edit,
            R.drawable.msg_openin
        }, (d, which) -> {
            if (which == 0) {
                AndroidUtilities.addToClipboard(BradarConfig.exportToJson());
                BulletinFactory.of(this).createSimpleBulletin(R.raw.copy, getString(R.string.BradarExportSuccess)).show();
            } else if (which == 1) {
                startExportBradarFile();
            } else if (which == 2) {
                showImportPasteDialog();
            } else if (which == 3) {
                startImportBradarFile();
            }
        });
        builder.setNegativeButton(getString(R.string.Cancel), null);
        showDialog(builder.create());
    }

    private void startExportBradarFile() {
        try {
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("application/octet-stream");
            intent.putExtra(Intent.EXTRA_TITLE, "BradarGram_settings.bradar");
            startActivityForResult(intent, 4102);
        } catch (Exception e) {
            FileLog.e(e);
        }
    }

    private void startImportBradarFile() {
        try {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            startActivityForResult(intent, 4103);
        } catch (Exception e) {
            FileLog.e(e);
        }
    }

    @Override
    public void onActivityResultFragment(int requestCode, int resultCode, Intent data) {
        super.onActivityResultFragment(requestCode, resultCode, data);
        if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null || getParentActivity() == null) {
            return;
        }
        Uri uri = data.getData();
        if (requestCode == 4102) {
            try (java.io.OutputStream out = getParentActivity().getContentResolver().openOutputStream(uri)) {
                if (out != null) {
                    out.write(BradarConfig.exportToJson().getBytes(java.nio.charset.StandardCharsets.UTF_8));
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.info, getString(R.string.BradarExportFileSaved)).show();
                }
            } catch (Exception e) {
                FileLog.e(e);
                BulletinFactory.of(this).createSimpleBulletin(R.raw.error, getString(R.string.BradarImportError)).show();
            }
        } else if (requestCode == 4103) {
            try (java.io.InputStream in = getParentActivity().getContentResolver().openInputStream(uri)) {
                if (in != null) {
                    java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
                    byte[] buf = new byte[4096];
                    int n;
                    while ((n = in.read(buf)) > 0) {
                        baos.write(buf, 0, n);
                    }
                    String json = baos.toString("UTF-8");
                    if (BradarConfig.importFromJson(json)) {
                        applyAllSideEffects();
                        if (listView != null && listView.adapter != null) {
                            listView.adapter.update(true);
                        }
                        BulletinFactory.of(this).createSimpleBulletin(R.raw.info, getString(R.string.BradarImportSuccess)).show();
                    } else {
                        BulletinFactory.of(this).createSimpleBulletin(R.raw.error, getString(R.string.BradarImportError)).show();
                    }
                }
            } catch (Exception e) {
                FileLog.e(e);
                BulletinFactory.of(this).createSimpleBulletin(R.raw.error, getString(R.string.BradarImportError)).show();
            }
        }
    }

    private void showImportPasteDialog() {
        Context context = getParentActivity();
        if (context == null) return;

        LinearLayout container = new LinearLayout(context);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dp(24), dp(8), dp(24), 0);

        EditTextBoldCursor editText = new EditTextBoldCursor(context);
        editText.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        editText.setTextColor(Theme.getColor(Theme.key_dialogTextBlack, resourceProvider));
        editText.setHintTextColor(Theme.getColor(Theme.key_dialogTextHint, resourceProvider));
        editText.setHint(getString(R.string.BradarImportHint));
        editText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        editText.setMaxLines(6);
        editText.setGravity(Gravity.TOP | Gravity.LEFT);

        ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip() != null && cm.getPrimaryClip().getItemCount() > 0) {
            ClipData.Item clipItem = cm.getPrimaryClip().getItemAt(0);
            if (clipItem != null && clipItem.getText() != null) {
                String clipText = clipItem.getText().toString();
                if (clipText.trim().startsWith("{")) {
                    editText.setText(clipText);
                }
            }
        }

        container.addView(editText, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        AlertDialog.Builder builder = new AlertDialog.Builder(context, resourceProvider);
        builder.setTitle(getString(R.string.BradarImportAction));
        builder.setView(container);
        builder.setPositiveButton(getString(R.string.ApplyTheme), (d, w) -> {
            String raw = editText.getText() != null ? editText.getText().toString() : "";
            if (BradarConfig.importFromJson(raw)) {
                applyAllSideEffects();
                listView.adapter.update(true);
                BulletinFactory.of(this).createSimpleBulletin(R.raw.info, getString(R.string.BradarImportSuccess)).show();
            } else {
                BulletinFactory.of(this).createSimpleBulletin(R.raw.error, getString(R.string.BradarImportError)).show();
            }
        });
        builder.setNegativeButton(getString(R.string.Cancel), null);
        showDialog(builder.create());
    }

    private void showResetDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity(), resourceProvider);
        builder.setTitle(getString(R.string.BradarDataReset));
        builder.setMessage(getString(R.string.BradarResetConfirm));
        builder.setPositiveButton(getString(R.string.Reset), (d, w) -> {
            BradarConfig.resetToDefaults();
            applyAllSideEffects();
            listView.adapter.update(true);
            BulletinFactory.of(this).createSimpleBulletin(R.raw.info, getString(R.string.BradarResetDone)).show();
        });
        builder.setNegativeButton(getString(R.string.Cancel), null);
        showDialog(builder.create());
    }

    private void applyAllSideEffects() {
        AndroidUtilities.clearTypefaceCache();
        LocaleController.getInstance().recreateFormatters();
        NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.storiesUpdated);
        NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.dialogsNeedReload);
        NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.mainUserInfoChanged);
        NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.reloadInterface);
        if (LaunchActivity.instance != null && LaunchActivity.instance.flagSecureReason != null) {
            LaunchActivity.instance.flagSecureReason.invalidate();
        }
    }

    /**
     * Shows a dialog allowing the user to enter personal Telegram API credentials (api_id / api_hash)
     * from my.telegram.org and restarts the app so ConnectionsManager initializes with the new ID.
     */
    public static void showApiConfigDialog(BaseFragment fragment, Runnable onSaved) {
        if (fragment == null || fragment.getParentActivity() == null) {
            return;
        }
        Activity activity = fragment.getParentActivity();
        Theme.ResourcesProvider resourcesProvider = fragment.getResourceProvider();

        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dp(24), dp(8), dp(24), 0);

        EditTextBoldCursor apiIdInput = new EditTextBoldCursor(activity);
        apiIdInput.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        apiIdInput.setTextColor(Theme.getColor(Theme.key_dialogTextBlack, resourcesProvider));
        apiIdInput.setHintTextColor(Theme.getColor(Theme.key_dialogTextHint, resourcesProvider));
        apiIdInput.setHint(getString(R.string.BradarApiIdHint));
        apiIdInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        apiIdInput.setSingleLine(true);
        if (BradarConfig.customApiId > 0) {
            apiIdInput.setText(String.valueOf(BradarConfig.customApiId));
        }
        container.addView(apiIdInput, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 12));

        EditTextBoldCursor apiHashInput = new EditTextBoldCursor(activity);
        apiHashInput.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        apiHashInput.setTextColor(Theme.getColor(Theme.key_dialogTextBlack, resourcesProvider));
        apiHashInput.setHintTextColor(Theme.getColor(Theme.key_dialogTextHint, resourcesProvider));
        apiHashInput.setHint(getString(R.string.BradarApiHashHint));
        apiHashInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
        apiHashInput.setSingleLine(true);
        if (BradarConfig.customApiHash != null && !BradarConfig.customApiHash.isEmpty()) {
            apiHashInput.setText(BradarConfig.customApiHash);
        }
        container.addView(apiHashInput, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        AlertDialog.Builder builder = new AlertDialog.Builder(activity, resourcesProvider);
        builder.setTitle(getString(R.string.BradarApiDialogTitle));
        builder.setMessage(getString(R.string.BradarApiDialogDesc));
        builder.setView(container);
        builder.setPositiveButton(getString(R.string.Save), (d, w) -> {
            String rawId = apiIdInput.getText() != null ? apiIdInput.getText().toString().trim() : "";
            String rawHash = apiHashInput.getText() != null ? apiHashInput.getText().toString().trim() : "";
            int parsedId = 0;
            try {
                parsedId = Integer.parseInt(rawId);
            } catch (NumberFormatException ignored) {
            }
            if (parsedId <= 0 || rawHash.length() < 8) {
                BulletinFactory.of(fragment).createSimpleBulletin(R.raw.error, getString(R.string.BradarApiInvalidInput)).show();
                return;
            }
            BradarConfig.setCustomApiCredentials(parsedId, rawHash);
            if (onSaved != null) {
                onSaved.run();
            }
            BulletinFactory.of(fragment).createSimpleBulletin(R.raw.info, getString(R.string.BradarApiSavedRestart)).show();
            AndroidUtilities.runOnUIThread(() -> {
                Intent restartIntent = new Intent(activity, LaunchActivity.class);
                restartIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                activity.startActivity(restartIntent);
                activity.finishAffinity();
                System.exit(0);
            }, 450);
        });
        builder.setNegativeButton(getString(R.string.Cancel), null);
        fragment.showDialog(builder.create());
    }
}
