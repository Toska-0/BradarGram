package org.telegram.ui.bradargram;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.LocaleController.getString;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.BuildVars;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.bradargram.BradarConfig;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.EditTextBoldCursor;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalRecyclerView;
import org.telegram.ui.LaunchActivity;

import java.util.ArrayList;

/**
 * Main BradarGram mod settings screen with banner, account section, app section,
 * customization categories, privacy, profile, and settings data management.
 */
public class BradarGramSettingsActivity extends BaseFragment {

    private static final int ID_CUSTOM_APPEARANCE = 7;
    private static final int ID_CUSTOM_AVATARS = 8;
    private static final int ID_CUSTOM_TYPOGRAPHY = 9;
    private static final int ID_CUSTOM_CHATS = 10;
    private static final int ID_CUSTOM_NAVIGATION = 11;

    private static final int ID_PRIVACY_GHOST = 12;
    private static final int ID_PROFILE_CUSTOM = 13;

    private static final int ID_EXPORT_IMPORT = 14;
    private static final int ID_RESET_DEFAULTS = 15;
    private static final int ID_CHECK_UPDATES = 16;

    private UniversalRecyclerView listView;
    private BradarBannerView bannerView;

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
                    finishFragment();
                }
            }
        });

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

        // Hero Banner
        items.add(UItem.asCustomShadow(bannerView));

        // Customization section
        items.add(UItem.asHeader(getString(R.string.BradarSectionCustomization)));
        items.add(UItem.asButton(ID_CUSTOM_APPEARANCE, R.drawable.msg_palette, getString(R.string.BradarCatAppearance)));
        items.add(UItem.asButton(ID_CUSTOM_AVATARS, R.drawable.msg_contact, getString(R.string.BradarCatAvatars)));
        items.add(UItem.asButton(ID_CUSTOM_TYPOGRAPHY, R.drawable.msg_text_outlined, getString(R.string.BradarCatTypography)));
        items.add(UItem.asButton(ID_CUSTOM_CHATS, R.drawable.msg_discuss, getString(R.string.BradarCatChats)));
        items.add(UItem.asButton(ID_CUSTOM_NAVIGATION, R.drawable.msg_reorder, getString(R.string.BradarCatNavigation)));
        items.add(UItem.asShadow(null));

        // Privacy section
        items.add(UItem.asHeader(getString(R.string.BradarSectionPrivacy)));
        items.add(UItem.asButton(ID_PRIVACY_GHOST, R.drawable.msg_secret, getString(R.string.BradarCatPrivacy)));
        items.add(UItem.asShadow(null));

        // Profile section
        items.add(UItem.asHeader(getString(R.string.BradarSectionProfile)));
        items.add(UItem.asButton(ID_PROFILE_CUSTOM, R.drawable.msg_openprofile, getString(R.string.BradarCatProfile)));
        items.add(UItem.asShadow(null));

        // Updates section
        items.add(UItem.asHeader(getString(R.string.BradarSectionUpdates)));
        items.add(UItem.asButton(ID_CHECK_UPDATES, R.drawable.msg_download, getString(R.string.BradarCheckUpdates), BradarConfig.MOD_VERSION));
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

            case ID_CUSTOM_AVATARS:
                presentFragment(new BradarCategorySettingsActivity(BradarCategorySettingsActivity.CATEGORY_AVATARS));
                break;

            case ID_CUSTOM_TYPOGRAPHY:
                presentFragment(new BradarCategorySettingsActivity(BradarCategorySettingsActivity.CATEGORY_TYPOGRAPHY));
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
        }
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
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity(), resourceProvider);
        builder.setTitle(getString(R.string.BradarDataExportImport));
        builder.setMessage(getString(R.string.BradarExportImportDesc));
        builder.setPositiveButton(getString(R.string.BradarExportAction), (d, w) -> {
            String json = BradarConfig.exportToJson();
            AndroidUtilities.addToClipboard(json);
            BulletinFactory.of(this).createSimpleBulletin(R.raw.copy, getString(R.string.BradarExportSuccess)).show();
        });
        builder.setNeutralButton(getString(R.string.BradarImportAction), (d, w) -> showImportPasteDialog());
        builder.setNegativeButton(getString(R.string.Cancel), null);
        showDialog(builder.create());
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
