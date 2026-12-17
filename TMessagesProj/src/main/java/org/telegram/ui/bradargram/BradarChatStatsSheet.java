package org.telegram.ui.bradargram;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.LocaleController.getString;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.telegram.SQLite.SQLiteCursor;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesStorage;
import org.telegram.messenger.R;
import org.telegram.messenger.bradargram.BradarConfig;
import org.telegram.tgnet.NativeByteBuffer;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.BottomSheet;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.LayoutHelper;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Local dialog statistics BottomSheet computed from cached MessagesStorage rows.
 */
public class BradarChatStatsSheet extends BottomSheet {

    private final TextView summaryView;
    private final LinearLayout statsContainer;
    private String plainReport = "";

    public BradarChatStatsSheet(Context context, int currentAccount, long dialogId, Theme.ResourcesProvider resourcesProvider) {
        super(context, false, resourcesProvider);
        setApplyBottomPadding(true);

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(10), dp(18), dp(16));

        TextView titleView = new TextView(context);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 18);
        titleView.setTypeface(AndroidUtilities.bold());
        titleView.setTextColor(getThemedColor(Theme.key_dialogTextBlack));
        titleView.setText(getString(R.string.BradarChatStatsTitle) + ": " + BradarHiddenChatsActivity.resolveDialogTitle(currentAccount, dialogId));
        root.addView(titleView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 4));

        summaryView = new TextView(context);
        summaryView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13.5f);
        summaryView.setTextColor(getThemedColor(Theme.key_dialogTextGray3));
        summaryView.setText(getString(R.string.Loading));
        root.addView(summaryView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 12));

        ScrollView scroll = new ScrollView(context);
        statsContainer = new LinearLayout(context);
        statsContainer.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(statsContainer, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        root.addView(scroll, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, dp(290), 0, 0, 0, 12));

        TextView copyBtn = new TextView(context);
        copyBtn.setGravity(Gravity.CENTER);
        copyBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14.5f);
        copyBtn.setTypeface(AndroidUtilities.bold());
        copyBtn.setTextColor(0xFFFFFFFF);
        copyBtn.setText(getString(R.string.BradarChatStatsCopy));
        GradientDrawable btnBg = new GradientDrawable();
        btnBg.setCornerRadius(dp(12));
        btnBg.setColor(BradarConfig.getAccentPrimaryColor());
        copyBtn.setBackground(btnBg);
        copyBtn.setOnClickListener(v -> {
            if (!TextUtils.isEmpty(plainReport)) {
                AndroidUtilities.addToClipboard(plainReport);
                Toast.makeText(context, getString(R.string.TextCopied), Toast.LENGTH_SHORT).show();
            }
        });
        root.addView(copyBtn, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 44));
        setCustomView(root);
        computeAsync(currentAccount, dialogId);
    }

    private void computeAsync(int account, long dialogId) {
        MessagesStorage.getInstance(account).getStorageQueue().postRunnable(() -> {
            int total = 0, out = 0, photos = 0, videos = 0, voices = 0, stickers = 0, docs = 0;
            long textChars = 0;
            int[] hours = new int[24];
            Map<Long, Integer> senders = new HashMap<>();
            Calendar cal = Calendar.getInstance();
            SQLiteCursor cursor = null;
            try {
                cursor = MessagesStorage.getInstance(account).getDatabase().queryFinalized(
                    "SELECT data, out, date FROM messages_v2 WHERE uid = " + dialogId + " ORDER BY date DESC LIMIT 5000"
                );
                while (cursor.next()) {
                    total++;
                    if (cursor.intValue(1) == 1) out++;
                    int dateSec = cursor.intValue(2);
                    if (dateSec > 0) {
                        cal.setTimeInMillis(dateSec * 1000L);
                        hours[cal.get(Calendar.HOUR_OF_DAY)]++;
                    }
                    NativeByteBuffer data = cursor.byteBufferValue(0);
                    if (data != null) {
                        TLRPC.Message msg = TLRPC.Message.TLdeserialize(data, data.readInt32(false), false);
                        data.reuse();
                        if (msg != null) {
                            if (!TextUtils.isEmpty(msg.message)) textChars += msg.message.length();
                            if (msg.media instanceof TLRPC.TL_messageMediaPhoto) photos++;
                            else if (msg.media instanceof TLRPC.TL_messageMediaDocument) {
                                TLRPC.Document d = ((TLRPC.TL_messageMediaDocument) msg.media).document;
                                if (MessageObject.isVideoDocument(d)) videos++;
                                else if (MessageObject.isVoiceDocument(d) || MessageObject.isRoundVideoDocument(d)) voices++;
                                else if (MessageObject.isStickerDocument(d) || MessageObject.isAnimatedStickerDocument(d, true)) stickers++;
                                else docs++;
                            }
                            long from = msg.from_id != null ? MessageObject.getPeerId(msg.from_id) : (msg.out ? 0 : dialogId);
                            if (from != 0) senders.put(from, senders.getOrDefault(from, 0) + 1);
                        }
                    }
                }
            } catch (Exception e) {
                FileLog.e(e);
            } finally {
                if (cursor != null) cursor.dispose();
            }

            int peakH = 0, peakCount = 0;
            for (int h = 0; h < 24; h++) {
                if (hours[h] > peakCount) { peakCount = hours[h]; peakH = h; }
            }
            List<Map.Entry<Long, Integer>> topSenders = new ArrayList<>(senders.entrySet());
            Collections.sort(topSenders, (a, b) -> Integer.compare(b.getValue(), a.getValue()));

            final int fTotal = total, fOut = out, fIn = total - out, fPhotos = photos, fVideos = videos, fVoices = voices, fStickers = stickers, fDocs = docs, fPeakH = peakH;
            final long avgLen = total > 0 ? Math.round(textChars / (double) total) : 0;
            AndroidUtilities.runOnUIThread(() -> bindStats(account, fTotal, fOut, fIn, fPhotos, fVideos, fVoices, fStickers, fDocs, avgLen, fPeakH, topSenders));
        });
    }

    private void bindStats(int account, int total, int out, int in, int photos, int videos, int voices, int stickers, int docs, long avgLen, int peakH, List<Map.Entry<Long, Integer>> topSenders) {
        summaryView.setText(String.format(Locale.US, getString(R.string.BradarChatStatsSummaryFmt), total, out, in));
        statsContainer.removeAllViews();
        StringBuilder report = new StringBuilder();
        report.append(summaryView.getText()).append("\n");
        addStatRow(getString(R.string.BradarStatsMediaPhotoVideo), photos + " / " + videos, report);
        addStatRow(getString(R.string.BradarStatsVoiceStickers), voices + " / " + stickers, report);
        addStatRow(getString(R.string.BradarStatsFilesAvgLen), docs + " · ~" + avgLen + " ch", report);
        addStatRow(getString(R.string.BradarStatsPeakHour), String.format(Locale.US, "%02d:00 – %02d:59", peakH, peakH), report);
        if (!topSenders.isEmpty()) {
            addSectionLabel(getString(R.string.BradarStatsTopSenders));
            int limit = Math.min(5, topSenders.size());
            for (int i = 0; i < limit; i++) {
                Map.Entry<Long, Integer> e = topSenders.get(i);
                String name = BradarHiddenChatsActivity.resolveDialogTitle(account, e.getKey());
                int pct = total > 0 ? Math.round(e.getValue() * 100f / total) : 0;
                addStatRow((i + 1) + ". " + name, e.getValue() + " (" + pct + "%)", report);
            }
        }
        plainReport = report.toString();
    }

    private void addSectionLabel(String text) {
        TextView tv = new TextView(getContext());
        tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        tv.setTypeface(AndroidUtilities.bold());
        tv.setTextColor(BradarConfig.getAccentPrimaryColor());
        tv.setPadding(0, dp(10), 0, dp(4));
        tv.setText(text);
        statsContainer.addView(tv);
    }

    private void addStatRow(String label, String value, StringBuilder report) {
        LinearLayout row = new LinearLayout(getContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, dp(5), 0, dp(5));
        TextView l = new TextView(getContext());
        l.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        l.setTextColor(getThemedColor(Theme.key_dialogTextBlack));
        l.setText(label);
        row.addView(l, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));
        TextView v = new TextView(getContext());
        v.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        v.setTypeface(AndroidUtilities.bold());
        v.setTextColor(getThemedColor(Theme.key_windowBackgroundWhiteBlueText4));
        v.setText(value);
        row.addView(v, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));
        statsContainer.addView(row);
        report.append(label).append(": ").append(value).append("\n");
    }
}
