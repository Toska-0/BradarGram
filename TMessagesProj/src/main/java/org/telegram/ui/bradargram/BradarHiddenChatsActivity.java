package org.telegram.ui.bradargram;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.LocaleController.getString;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.hardware.biometrics.BiometricPrompt;
import android.os.Build;
import android.os.CancellationSignal;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.DialogObject;
import org.telegram.messenger.FingerprintController;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.UserObject;
import org.telegram.messenger.bradargram.BradarConfig;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Cells.NotificationsCheckCell;
import org.telegram.ui.Cells.TextCheckCell;
import org.telegram.ui.ChatActivity;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.EditTextBoldCursor;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalRecyclerView;

import java.util.ArrayList;
import java.util.List;

/**
 * Protected management screen for locally hidden chats in BradarGram.
 * Supports PIN verification and Android BiometricPrompt unlock.
 */
public class BradarHiddenChatsActivity extends BaseFragment {

    private static final int ID_CHANGE_PIN = 1;
    private static final int ID_TOGGLE_BIOMETRIC = 2;
    private static final int ID_CLEAR_ALL = 3;
    private static final int ID_DIALOG_BASE = 1000;

    private UniversalRecyclerView listView;
    private final ArrayList<Long> displayedDialogIds = new ArrayList<>();

    public static void openWithAuth(BaseFragment hostFragment) {
        if (hostFragment == null || hostFragment.getParentActivity() == null) {
            return;
        }
        BradarConfig.ensureLoaded();
        if (!BradarConfig.hasHiddenChatsPin()) {
            showSetPinDialog(hostFragment, () -> hostFragment.presentFragment(new BradarHiddenChatsActivity()));
            return;
        }
        if (BradarConfig.hiddenChatsBiometric
            && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
            && FingerprintController.isKeyReady()) {
            showBiometricPrompt(hostFragment);
        } else {
            showEnterPinDialog(hostFragment, () -> hostFragment.presentFragment(new BradarHiddenChatsActivity()));
        }
    }

    public static void ensurePinThenHideDialog(BaseFragment hostFragment, long dialogId, Runnable onHidden) {
        if (hostFragment == null || hostFragment.getParentActivity() == null || dialogId == 0) {
            return;
        }
        BradarConfig.ensureLoaded();
        if (!BradarConfig.hasHiddenChatsPin()) {
            showSetPinDialog(hostFragment, () -> {
                BradarConfig.toggleHiddenDialog(dialogId);
                if (onHidden != null) {
                    onHidden.run();
                }
            });
        } else {
            BradarConfig.toggleHiddenDialog(dialogId);
            if (onHidden != null) {
                onHidden.run();
            }
        }
    }

    private static void showBiometricPrompt(BaseFragment hostFragment) {
        Activity activity = hostFragment.getParentActivity();
        if (activity == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            showEnterPinDialog(hostFragment, () -> hostFragment.presentFragment(new BradarHiddenChatsActivity()));
            return;
        }
        try {
            BiometricPrompt prompt = new BiometricPrompt.Builder(activity)
                .setTitle(getString(R.string.BradarHiddenChatsTitle))
                .setNegativeButton("PIN", activity.getMainExecutor(), (dialog, which) ->
                    AndroidUtilities.runOnUIThread(() ->
                        showEnterPinDialog(hostFragment, () -> hostFragment.presentFragment(new BradarHiddenChatsActivity()))
                    )
                )
                .build();
            prompt.authenticate(new CancellationSignal(), activity.getMainExecutor(), new BiometricPrompt.AuthenticationCallback() {
                @Override
                public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                    AndroidUtilities.runOnUIThread(() -> hostFragment.presentFragment(new BradarHiddenChatsActivity()));
                }

                @Override
                public void onAuthenticationError(int errorCode, CharSequence errString) {
                    if (errorCode != BiometricPrompt.BIOMETRIC_ERROR_USER_CANCELED
                        && errorCode != BiometricPrompt.BIOMETRIC_ERROR_CANCELED) {
                        AndroidUtilities.runOnUIThread(() ->
                            showEnterPinDialog(hostFragment, () -> hostFragment.presentFragment(new BradarHiddenChatsActivity()))
                        );
                    }
                }
            });
        } catch (Throwable e) {
            showEnterPinDialog(hostFragment, () -> hostFragment.presentFragment(new BradarHiddenChatsActivity()));
        }
    }

    public static void showSetPinDialog(BaseFragment hostFragment, Runnable onPinSet) {
        Activity activity = hostFragment.getParentActivity();
        if (activity == null) {
            return;
        }
        Theme.ResourcesProvider resourcesProvider = hostFragment.getResourceProvider();

        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dp(24), dp(8), dp(24), 0);

        EditTextBoldCursor pinInput = createPinEditText(activity, resourcesProvider, getString(R.string.BradarHiddenChatsSetPinHint));
        container.addView(pinInput, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        AlertDialog.Builder builder = new AlertDialog.Builder(activity, resourcesProvider);
        builder.setTitle(getString(R.string.BradarHiddenChatsSetPinTitle));
        builder.setView(container);
        builder.setPositiveButton(getString(R.string.Save), (d, w) -> {
            String pin = pinInput.getText() != null ? pinInput.getText().toString().trim() : "";
            if (pin.length() < 4) {
                BulletinFactory.of(hostFragment).createSimpleBulletin(R.raw.error, getString(R.string.BradarHiddenChatsSetPinHint)).show();
                return;
            }
            BradarConfig.setHiddenChatsPin(pin);
            if (onPinSet != null) {
                onPinSet.run();
            }
        });
        builder.setNegativeButton(getString(R.string.Cancel), null);
        hostFragment.showDialog(builder.create());
    }

    private static void showEnterPinDialog(BaseFragment hostFragment, Runnable onSuccess) {
        Activity activity = hostFragment.getParentActivity();
        if (activity == null) {
            return;
        }
        Theme.ResourcesProvider resourcesProvider = hostFragment.getResourceProvider();

        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dp(24), dp(8), dp(24), 0);

        EditTextBoldCursor pinInput = createPinEditText(activity, resourcesProvider, getString(R.string.BradarHiddenChatsEnterPinHint));
        container.addView(pinInput, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        AlertDialog.Builder builder = new AlertDialog.Builder(activity, resourcesProvider);
        builder.setTitle(getString(R.string.BradarHiddenChatsTitle));
        builder.setView(container);
        builder.setPositiveButton(getString(R.string.OK), (d, w) -> {
            String pin = pinInput.getText() != null ? pinInput.getText().toString().trim() : "";
            if (BradarConfig.verifyHiddenChatsPin(pin)) {
                if (onSuccess != null) {
                    onSuccess.run();
                }
            } else {
                BulletinFactory.of(hostFragment).createSimpleBulletin(R.raw.error, getString(R.string.BradarHiddenChatsWrongPin)).show();
            }
        });
        builder.setNegativeButton(getString(R.string.Cancel), null);
        hostFragment.showDialog(builder.create());
    }

    private static EditTextBoldCursor createPinEditText(Context context, Theme.ResourcesProvider resourcesProvider, String hint) {
        EditTextBoldCursor editText = new EditTextBoldCursor(context);
        editText.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16);
        editText.setTextColor(Theme.getColor(Theme.key_dialogTextBlack, resourcesProvider));
        editText.setHintTextColor(Theme.getColor(Theme.key_dialogTextHint, resourcesProvider));
        editText.setHint(hint);
        editText.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        editText.setSingleLine(true);
        return editText;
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
        simpleActionBar.setTitle(getString(R.string.BradarHiddenChatsTitle));
        simpleActionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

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
        if (listView != null && listView.adapter != null) {
            listView.adapter.update(true);
        }
    }

    private void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        BradarConfig.ensureLoaded();
        displayedDialogIds.clear();

        List<Long> hidden = BradarConfig.getHiddenDialogs();
        items.add(UItem.asHeader(getString(R.string.BradarHiddenChatsTitle)));
        if (hidden.isEmpty()) {
            items.add(UItem.asShadow(getString(R.string.BradarHiddenChatsEmpty)));
        } else {
            for (int i = 0; i < hidden.size(); i++) {
                long dialogId = hidden.get(i);
                displayedDialogIds.add(dialogId);
                items.add(UItem.asButton(ID_DIALOG_BASE + i, R.drawable.msg_discuss, resolveDialogTitle(currentAccount, dialogId)));
            }
            items.add(UItem.asShadow(null));
        }

        items.add(UItem.asHeader(getString(R.string.BradarHeaderSecurity)));
        items.add(UItem.asButton(ID_CHANGE_PIN, R.drawable.msg_secret, getString(R.string.BradarHiddenChatsChangePin)));
        items.add(UItem.asCheck(ID_TOGGLE_BIOMETRIC, getString(R.string.BradarHiddenChatsBiometric)).setChecked(BradarConfig.hiddenChatsBiometric));
        if (!hidden.isEmpty()) {
            items.add(UItem.asButton(ID_CLEAR_ALL, R.drawable.msg_reset, getString(R.string.BradarHiddenChatsClearAll)).red());
        }
        items.add(UItem.asShadow(null));
    }

    private void onItemClick(UItem item, View view, int position, float x, float y) {
        if (item.id == ID_CHANGE_PIN) {
            showSetPinDialog(this, () ->
                BulletinFactory.of(this).createSimpleBulletin(R.raw.info, getString(R.string.BradarHiddenChatsChangePin)).show()
            );
            return;
        }
        if (item.id == ID_TOGGLE_BIOMETRIC) {
            BradarConfig.hiddenChatsBiometric = !BradarConfig.hiddenChatsBiometric;
            BradarConfig.saveBoolean("hiddenChatsBiometric", BradarConfig.hiddenChatsBiometric);
            if (view instanceof TextCheckCell) {
                ((TextCheckCell) view).setChecked(BradarConfig.hiddenChatsBiometric);
            } else if (view instanceof NotificationsCheckCell) {
                ((NotificationsCheckCell) view).setChecked(BradarConfig.hiddenChatsBiometric);
            }
            listView.adapter.update(true);
            return;
        }
        if (item.id == ID_CLEAR_ALL) {
            BradarConfig.clearHiddenDialogs();
            NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.dialogsNeedReload);
            listView.adapter.update(true);
            return;
        }
        if (item.id >= ID_DIALOG_BASE) {
            int idx = item.id - ID_DIALOG_BASE;
            if (idx >= 0 && idx < displayedDialogIds.size()) {
                long dialogId = displayedDialogIds.get(idx);
                android.os.Bundle args = new android.os.Bundle();
                if (DialogObject.isUserDialog(dialogId)) {
                    args.putLong("user_id", dialogId);
                } else {
                    args.putLong("chat_id", -dialogId);
                }
                presentFragment(new ChatActivity(args));
            }
        }
    }

    public static String resolveDialogTitle(int currentAccount, long dialogId) {
        MessagesController mc = MessagesController.getInstance(currentAccount);
        if (DialogObject.isUserDialog(dialogId)) {
            TLRPC.User user = mc.getUser(dialogId);
            if (user != null) {
                String name = UserObject.getUserName(user);
                if (!TextUtils.isEmpty(name)) {
                    return name;
                }
            }
            return "User " + dialogId;
        }
        TLRPC.Chat chat = mc.getChat(-dialogId);
        if (chat != null && !TextUtils.isEmpty(chat.title)) {
            return chat.title;
        }
        return "Chat " + dialogId;
    }
}
