package org.telegram.ui.bradargram;

import static org.telegram.messenger.LocaleController.getString;

import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.FrameLayout;

import org.telegram.SQLite.SQLiteCursor;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesStorage;
import org.telegram.messenger.R;
import org.telegram.messenger.bradargram.BradarConfig;
import org.telegram.tgnet.NativeByteBuffer;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.SimpleActionBarMenu;
import org.telegram.ui.ChatActivity;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalRecyclerView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Unified Anti-Delete & Edit History journal ("Trash") across all chats.
 */
public class BradarAntiDeleteActivity extends BaseFragment {

    private static final int FILTER_ALL = 0;
    private static final int FILTER_DELETED = 1;
    private static final int FILTER_EDITS = 2;

    private static final int ID_FILTER_ALL = 1;
    private static final int ID_FILTER_DEL = 2;
    private static final int ID_FILTER_EDIT = 3;
    private static final int ID_ENTRY_BASE = 100;
    private static final int MENU_CLEAR = 10;

    private static final class JournalEntry {
        long dialogId;
        int msgId;
        int date;
        boolean isEdit;
        String dialogTitle;
        String previewText;
        List<String> edits;
    }

    private UniversalRecyclerView listView;
    private final ArrayList<JournalEntry> entries = new ArrayList<>();
    private int filterMode = FILTER_ALL;
    private boolean loading = true;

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
        simpleActionBar.setTitle(getString(R.string.BradarAntiDeleteJournal));
        SimpleActionBarMenu menu = simpleActionBar.createMenu();
        menu.addItem(MENU_CLEAR, R.drawable.msg_delete);
        simpleActionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                } else if (id == MENU_CLEAR) {
                    BradarConfig.clearLocalAntiDeleteCache();
                    entries.clear();
                    if (listView != null && listView.adapter != null) listView.adapter.update(true);
                    BulletinFactory.of(BradarAntiDeleteActivity.this).createSimpleBulletin(R.raw.info, getString(R.string.BradarAntiDeleteCleared)).show();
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
        loadEntriesAsync();
        return fragmentView = contentView;
    }

    @Override
    protected RecyclerListView getListViewForSimpleGlass() {
        return listView;
    }

    private void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader(getString(R.string.BradarJournalFilterHeader)));
        items.add(UItem.asRadio(ID_FILTER_ALL, getString(R.string.BradarJournalFilterAll)).setChecked(filterMode == FILTER_ALL));
        items.add(UItem.asRadio(ID_FILTER_DEL, getString(R.string.BradarJournalFilterDeleted)).setChecked(filterMode == FILTER_DELETED));
        items.add(UItem.asRadio(ID_FILTER_EDIT, getString(R.string.BradarJournalFilterEdits)).setChecked(filterMode == FILTER_EDITS));
        items.add(UItem.asShadow(null));

        int shown = 0;
        items.add(UItem.asHeader(getString(R.string.BradarAntiDeleteJournal)));
        for (int i = 0; i < entries.size(); i++) {
            JournalEntry e = entries.get(i);
            if (filterMode == FILTER_DELETED && e.isEdit) continue;
            if (filterMode == FILTER_EDITS && !e.isEdit) continue;
            String tag = e.isEdit ? getString(R.string.BradarJournalTagEdit) : getString(R.string.BradarJournalTagDeleted);
            String dateStr = e.date > 0 ? LocaleController.formatDateCallLog(e.date) : "";
            String sub = tag + (TextUtils.isEmpty(dateStr) ? "" : " · " + dateStr) + "\n" + e.previewText;
            items.add(org.telegram.ui.SettingsActivity.SettingCell.Factory.of(
                ID_ENTRY_BASE + i, 0, 0,
                e.isEdit ? R.drawable.msg_edit : R.drawable.msg_delete,
                e.dialogTitle, sub
            ));
            shown++;
        }
        if (shown == 0) {
            items.add(UItem.asShadow(getString(loading ? R.string.Loading : R.string.BradarJournalEmpty)));
        }
    }

    private void onItemClick(UItem item, View view, int position, float x, float y) {
        if (item.id == ID_FILTER_ALL || item.id == ID_FILTER_DEL || item.id == ID_FILTER_EDIT) {
            filterMode = item.id - ID_FILTER_ALL;
            if (listView != null && listView.adapter != null) listView.adapter.update(true);
            return;
        }
        int idx = item.id - ID_ENTRY_BASE;
        if (idx < 0 || idx >= entries.size()) return;
        JournalEntry e = entries.get(idx);
        if (e.isEdit && e.edits != null && !e.edits.isEmpty() && getParentActivity() != null) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < e.edits.size(); i++) {
                sb.append(i + 1).append(") ").append(e.edits.get(i)).append("\n");
            }
            new org.telegram.ui.ActionBar.AlertDialog.Builder(getParentActivity(), resourceProvider)
                .setTitle(e.dialogTitle)
                .setMessage(sb.toString().trim())
                .setPositiveButton(getString(R.string.BradarJournalOpenChat), (d, w) -> openEntryChat(e))
                .setNegativeButton(getString(R.string.Close), null)
                .show();
            return;
        }
        openEntryChat(e);
    }

    private void openEntryChat(JournalEntry e) {
        if (e.dialogId == 0) return;
        Bundle args = new Bundle();
        if (e.dialogId > 0) args.putLong("user_id", e.dialogId);
        else args.putLong("chat_id", -e.dialogId);
        if (e.msgId > 0) args.putInt("message_id", e.msgId);
        presentFragment(new ChatActivity(args));
    }

    private void loadEntriesAsync() {
        final int account = currentAccount;
        final List<String> deletedKeys = BradarConfig.getDeletedKeysForAccount(account);
        final Map<String, List<String>> editMap = BradarConfig.getEditHistoryForAccount(account);
        MessagesStorage.getInstance(account).getStorageQueue().postRunnable(() -> {
            ArrayList<JournalEntry> loaded = new ArrayList<>();
            MessagesStorage storage = MessagesStorage.getInstance(account);
            for (String key : deletedKeys) {
                JournalEntry e = parseKey(key, false, null);
                if (e != null) {
                    fillMessageInfo(storage, account, e);
                    loaded.add(e);
                }
            }
            for (Map.Entry<String, List<String>> item : editMap.entrySet()) {
                JournalEntry e = parseKey(item.getKey(), true, item.getValue());
                if (e != null) {
                    fillMessageInfo(storage, account, e);
                    if (TextUtils.isEmpty(e.previewText) && !item.getValue().isEmpty()) {
                        e.previewText = item.getValue().get(item.getValue().size() - 1);
                    }
                    loaded.add(e);
                }
            }
            Collections.sort(loaded, (a, b) -> Integer.compare(b.date, a.date));
            AndroidUtilities.runOnUIThread(() -> {
                loading = false;
                entries.clear();
                entries.addAll(loaded);
                if (listView != null && listView.adapter != null) listView.adapter.update(true);
            });
        });
    }

    private JournalEntry parseKey(String key, boolean isEdit, List<String> edits) {
        try {
            String[] parts = key.split(":");
            if (parts.length < 3) return null;
            JournalEntry e = new JournalEntry();
            e.dialogId = Long.parseLong(parts[1]);
            e.msgId = Integer.parseInt(parts[2]);
            e.isEdit = isEdit;
            e.edits = edits;
            e.dialogTitle = e.dialogId != 0 ? BradarHiddenChatsActivity.resolveDialogTitle(currentAccount, e.dialogId) : ("Msg #" + e.msgId);
            e.previewText = isEdit && edits != null && !edits.isEmpty() ? edits.get(edits.size() - 1) : ("ID #" + e.msgId);
            return e;
        } catch (Exception ignored) {
            return null;
        }
    }

    private void fillMessageInfo(MessagesStorage storage, int account, JournalEntry e) {
        SQLiteCursor cursor = null;
        try {
            String sql = e.dialogId != 0
                ? "SELECT data, date, uid FROM messages_v2 WHERE uid = " + e.dialogId + " AND mid = " + e.msgId
                : "SELECT data, date, uid FROM messages_v2 WHERE mid = " + e.msgId + " LIMIT 1";
            cursor = storage.getDatabase().queryFinalized(sql);
            if (cursor.next()) {
                NativeByteBuffer data = cursor.byteBufferValue(0);
                e.date = cursor.intValue(1);
                if (e.dialogId == 0) {
                    e.dialogId = cursor.longValue(2);
                    e.dialogTitle = BradarHiddenChatsActivity.resolveDialogTitle(account, e.dialogId);
                }
                if (data != null) {
                    TLRPC.Message msg = TLRPC.Message.TLdeserialize(data, data.readInt32(false), false);
                    if (msg != null) {
                        msg.readAttachPath(data, 0);
                        String text = !TextUtils.isEmpty(msg.message) ? msg.message : describeMedia(msg);
                        if (!TextUtils.isEmpty(text)) e.previewText = text;
                    }
                    data.reuse();
                }
            }
        } catch (Exception ex) {
            FileLog.e(ex);
        } finally {
            if (cursor != null) cursor.dispose();
        }
    }

    private static String describeMedia(TLRPC.Message msg) {
        if (msg.media instanceof TLRPC.TL_messageMediaPhoto) return "[Фото]";
        if (msg.media instanceof TLRPC.TL_messageMediaDocument) return "[Медиа / Файл]";
        if (msg.media instanceof TLRPC.TL_messageMediaGeo) return "[Геолокация]";
        if (msg.media instanceof TLRPC.TL_messageMediaContact) return "[Контакт]";
        return "";
    }
}
