package org.telegram.ui.bradargram;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.BuildVars;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.messenger.bradargram.BradarConfig;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.LayoutHelper;

/**
 * Custom photo banner card displayed at the top of BradarGram Settings.
 */
public class BradarBannerView extends FrameLayout {

    private final FrameLayout cardContainer;
    private final TextView versionBadgeView;
    private final TextView ghostBadgeView;

    public BradarBannerView(@NonNull Context context) {
        super(context);
        setPadding(dp(12), dp(6), dp(12), dp(10));

        cardContainer = new FrameLayout(context) {
            private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Path clipPath = new Path();
            private final RectF cardRect = new RectF();

            @Override
            protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                int width = MeasureSpec.getSize(widthMeasureSpec);
                if (width > 0) {
                    int height = Math.round(width * (384f / 1024f));
                    super.onMeasure(
                        MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY)
                    );
                } else {
                    super.onMeasure(widthMeasureSpec, heightMeasureSpec);
                }
            }

            @Override
            protected void onSizeChanged(int w, int h, int oldw, int oldh) {
                super.onSizeChanged(w, h, oldw, oldh);
                float r = dp(20);
                cardRect.set(0, 0, w, h);
                clipPath.reset();
                clipPath.addRoundRect(cardRect, r, r, Path.Direction.CW);
                borderPaint.setStyle(Paint.Style.STROKE);
                borderPaint.setStrokeWidth(dp(1));
                borderPaint.setColor(0x33FFFFFF);
            }

            @Override
            protected void dispatchDraw(@NonNull Canvas canvas) {
                canvas.save();
                canvas.clipPath(clipPath);
                super.dispatchDraw(canvas);
                canvas.restore();
                float halfStroke = borderPaint.getStrokeWidth() * 0.5f;
                RectF borderRect = new RectF(halfStroke, halfStroke, getWidth() - halfStroke, getHeight() - halfStroke);
                canvas.drawRoundRect(borderRect, dp(20), dp(20), borderPaint);
            }
        };
        cardContainer.setWillNotDraw(false);
        cardContainer.setForeground(Theme.createSimpleSelectorRoundRectDrawable(dp(20), 0, 0x1AFFFFFF));
        addView(cardContainer, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        ImageView bannerImage = new ImageView(context);
        bannerImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
        bannerImage.setImageResource(R.drawable.bradargram_banner);
        cardContainer.addView(bannerImage, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        LinearLayout badgesRow = new LinearLayout(context);
        badgesRow.setOrientation(LinearLayout.HORIZONTAL);
        badgesRow.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);

        ghostBadgeView = new TextView(context);
        ghostBadgeView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10.5f);
        ghostBadgeView.setTypeface(AndroidUtilities.bold());
        ghostBadgeView.setPadding(dp(8), dp(3), dp(8), dp(3));
        ghostBadgeView.setText(LocaleController.getString(R.string.BradarGhostBannerActive));
        badgesRow.addView(ghostBadgeView, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 0, 0, 6, 0));

        versionBadgeView = new TextView(context);
        versionBadgeView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11f);
        versionBadgeView.setTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf"));
        versionBadgeView.setPadding(dp(10), dp(3), dp(10), dp(3));
        versionBadgeView.setText(LocaleController.formatString(R.string.BradarBannerPill, BradarConfig.MOD_VERSION, BuildVars.BUILD_VERSION_STRING));
        badgesRow.addView(versionBadgeView, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));

        cardContainer.addView(badgesRow, LayoutHelper.createFrame(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.BOTTOM | Gravity.RIGHT, 10, 0, 10, 8));

        updateThemeColors();
    }

    public void updateThemeColors() {
        GradientDrawable pillBg = new GradientDrawable();
        pillBg.setCornerRadius(dp(99));
        pillBg.setColor(0x8808223A);
        pillBg.setStroke(dp(1), 0x44FFFFFF);
        versionBadgeView.setBackground(pillBg);
        versionBadgeView.setTextColor(0xFFFFFFFF);

        boolean ghostOn = BradarConfig.isGhostModeAllActive();
        ghostBadgeView.setVisibility(ghostOn ? VISIBLE : GONE);
        if (ghostOn) {
            GradientDrawable ghostBg = new GradientDrawable();
            ghostBg.setCornerRadius(dp(99));
            ghostBg.setColor(Theme.multAlpha(BradarConfig.getAccentPrimaryColor(), 0.85f));
            ghostBg.setStroke(dp(1), 0x55FFFFFF);
            ghostBadgeView.setBackground(ghostBg);
            ghostBadgeView.setTextColor(0xFFFFFFFF);
        }
        cardContainer.invalidate();
    }

    public FrameLayout getCardView() {
        return cardContainer;
    }
}
