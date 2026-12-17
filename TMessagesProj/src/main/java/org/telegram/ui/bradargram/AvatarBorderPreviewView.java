package org.telegram.ui.bradargram;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.LocaleController.getString;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ImageReceiver;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.bradargram.AvatarBorderHelper;
import org.telegram.messenger.bradargram.BradarConfig;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.AvatarDrawable;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.SeekBarView;

/**
 * Live interactive preview + color swatches + width slider for self-avatar border settings.
 */
public final class AvatarBorderPreviewView extends LinearLayout {

    private static final int[] COLOR_PRESETS = {
        BradarConfig.BORDER_COLOR_ACCENT,
        BradarConfig.BORDER_COLOR_EMERALD,
        BradarConfig.BORDER_COLOR_OCEAN,
        BradarConfig.BORDER_COLOR_AMETHYST,
        BradarConfig.BORDER_COLOR_CORAL,
        BradarConfig.BORDER_COLOR_GOLD,
        BradarConfig.BORDER_COLOR_CONTRAST
    };
    private static final int[] COLOR_LABEL_RES = {
        R.string.BradarBorderColorAccent,
        R.string.BradarAccentEmerald,
        R.string.BradarAccentOcean,
        R.string.BradarAccentAmethyst,
        R.string.BradarAccentCoral,
        R.string.BradarAccentGold,
        R.string.BradarBorderColorContrast
    };

    private final PreviewAvatarView[] sampleViews = new PreviewAvatarView[3];
    private final TextView colorTitleView;
    private final TextView[] swatchViews = new TextView[COLOR_PRESETS.length];
    private final TextView widthValueView;
    private final Runnable onChanged;

    public AvatarBorderPreviewView(@NonNull Context context, int currentAccount, Theme.ResourcesProvider resourcesProvider, Runnable onChanged) {
        super(context);
        this.onChanged = onChanged;
        setOrientation(VERTICAL);
        setPadding(dp(16), dp(8), dp(16), dp(14));

        LinearLayout previewBox = new LinearLayout(context);
        previewBox.setOrientation(HORIZONTAL);
        previewBox.setGravity(Gravity.CENTER_VERTICAL);
        previewBox.setPadding(dp(12), dp(12), dp(12), dp(12));
        GradientDrawable boxBg = new GradientDrawable();
        boxBg.setCornerRadius(dp(14));
        boxBg.setColor(Theme.multAlpha(BradarConfig.getAccentPrimaryColor(), Theme.isCurrentThemeDark() ? 0.14f : 0.08f));
        previewBox.setBackground(boxBg);

        int[] sizesDp = {56, 48, 28};
        int[] labelsRes = {R.string.BradarBorderPreviewProfile, R.string.BradarBorderPreviewChat, R.string.BradarBorderPreviewTab};
        for (int i = 0; i < 3; i++) {
            LinearLayout col = new LinearLayout(context);
            col.setOrientation(VERTICAL);
            col.setGravity(Gravity.CENTER_HORIZONTAL);
            FrameLayout holder = new FrameLayout(context);
            PreviewAvatarView pv = new PreviewAvatarView(context, currentAccount, i);
            sampleViews[i] = pv;
            holder.addView(pv, LayoutHelper.createFrame(sizesDp[i], sizesDp[i], Gravity.CENTER));
            col.addView(holder, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 62));
            TextView lbl = new TextView(context);
            lbl.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11.5f);
            lbl.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText3, resourcesProvider));
            lbl.setText(getString(labelsRes[i]));
            col.addView(lbl, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 0, 4, 0, 0));
            previewBox.addView(col, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));
        }
        addView(previewBox, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 12));
        colorTitleView = new TextView(context);
        colorTitleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13.5f);
        colorTitleView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText, resourcesProvider));
        addView(colorTitleView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 6));

        LinearLayout swatchesRow = new LinearLayout(context);
        swatchesRow.setOrientation(HORIZONTAL);
        swatchesRow.setGravity(Gravity.CENTER_VERTICAL);
        for (int i = 0; i < COLOR_PRESETS.length; i++) {
            final int preset = COLOR_PRESETS[i];
            FrameLayout holder = new FrameLayout(context);
            TextView dot = new TextView(context);
            dot.setGravity(Gravity.CENTER);
            dot.setTextColor(0xFFFFFFFF);
            dot.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
            dot.setTypeface(AndroidUtilities.bold());
            swatchViews[i] = dot;
            holder.addView(dot, LayoutHelper.createFrame(32, 32, Gravity.CENTER));
            holder.setOnClickListener(v -> {
                if (BradarConfig.avatarBorderColorPreset != preset) {
                    BradarConfig.avatarBorderColorPreset = preset;
                    BradarConfig.saveInt("avatarBorderColorPreset", preset);
                    invalidatePreview();
                    if (onChanged != null) onChanged.run();
                }
            });
            swatchesRow.addView(holder, LayoutHelper.createLinear(0, 42, 1f));
        }
        addView(swatchesRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));

        LinearLayout widthRow = new LinearLayout(context);
        widthRow.setOrientation(HORIZONTAL);
        widthRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView widthTitle = new TextView(context);
        widthTitle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13.5f);
        widthTitle.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText, resourcesProvider));
        widthTitle.setText(getString(R.string.BradarBorderWidthLabel));
        widthRow.addView(widthTitle, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));
        widthValueView = new TextView(context);
        widthValueView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13.5f);
        widthValueView.setTypeface(AndroidUtilities.bold());
        widthValueView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText4, resourcesProvider));
        widthRow.addView(widthValueView, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));
        addView(widthRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 2));

        SeekBarView widthBar = new SeekBarView(context, resourcesProvider);
        widthBar.setReportChanges(true);
        widthBar.setProgress((Math.max(1, Math.min(5, BradarConfig.avatarBorderWidthDp)) - 1) / 4f);
        widthBar.setDelegate(new SeekBarView.SeekBarViewDelegate() {
            @Override
            public void onSeekBarDrag(boolean stop, float progress) {
                int wDp = 1 + Math.round(Math.max(0f, Math.min(1f, progress)) * 4f);
                BradarConfig.avatarBorderWidthDp = wDp;
                invalidatePreview();
                if (stop) {
                    BradarConfig.saveInt("avatarBorderWidthDp", wDp);
                    if (onChanged != null) onChanged.run();
                }
            }
        });
        addView(widthBar, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 38));
        invalidatePreview();
    }

    public void invalidatePreview() {
        widthValueView.setText(BradarConfig.avatarBorderWidthDp + " dp");
        for (int i = 0; i < COLOR_PRESETS.length; i++) {
            int preset = COLOR_PRESETS[i];
            boolean selected = BradarConfig.avatarBorderColorPreset == preset;
            int color = AvatarBorderHelper.getBorderPrimaryColorForPreset(preset);
            GradientDrawable dot = new GradientDrawable();
            dot.setShape(GradientDrawable.OVAL);
            dot.setColor(color);
            dot.setStroke(dp(selected ? 2.5f : 1f), selected ? Theme.getColor(Theme.key_windowBackgroundWhiteBlackText) : 0x33FFFFFF);
            swatchViews[i].setBackground(dot);
            boolean lightDot = preset == BradarConfig.BORDER_COLOR_CONTRAST && Theme.isCurrentThemeDark();
            swatchViews[i].setTextColor(lightDot ? 0xFF1E293B : 0xFFFFFFFF);
            swatchViews[i].setText(selected ? "✓" : "");
            if (selected) {
                colorTitleView.setText(getString(R.string.BradarBorderColorTitle) + ": " + getString(COLOR_LABEL_RES[i]));
            }
        }
        for (PreviewAvatarView pv : sampleViews) {
            if (pv != null) pv.refreshRadiusAndRedraw();
        }
    }

    private static final class PreviewAvatarView extends View {
        private final ImageReceiver imageReceiver = new ImageReceiver(this);
        private final int mode;

        PreviewAvatarView(Context context, int currentAccount, int mode) {
            super(context);
            this.mode = mode;
            imageReceiver.setCurrentAccount(currentAccount);
            imageReceiver.setForceSelfAvatar(true);
            TLRPC.User user = UserConfig.getInstance(currentAccount).getCurrentUser();
            AvatarDrawable drawable = new AvatarDrawable();
            if (user != null) {
                drawable.setInfo(currentAccount, user);
                imageReceiver.setForUserOrChat(user, drawable);
            } else {
                drawable.setInfo(0, "Bradar", "Gram");
                imageReceiver.setImageBitmap(drawable);
            }
            refreshRadiusAndRedraw();
        }

        void refreshRadiusAndRedraw() {
            int r = mode == 1 ? Math.max(1, dp(BradarConfig.getAvatarRoundRadiusDp())) : dp(mode == 0 ? 28 : 14);
            imageReceiver.setRoundRadius(r);
            invalidate();
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            imageReceiver.onAttachedToWindow();
        }

        @Override
        protected void onDetachedFromWindow() {
            super.onDetachedFromWindow();
            imageReceiver.onDetachedFromWindow();
        }

        @Override
        protected void onDraw(@NonNull Canvas canvas) {
            imageReceiver.setImageCoords(0, 0, getWidth(), getHeight());
            imageReceiver.draw(canvas);
        }
    }
}
