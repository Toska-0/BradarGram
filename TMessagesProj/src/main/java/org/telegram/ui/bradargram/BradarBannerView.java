package org.telegram.ui.bradargram;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.GradientDrawable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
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
 * Modern hero banner card displayed at the top of BradarGram Settings.
 * Adapts to light/dark themes with layered Bezier waves, subtle glow, and vector paper-plane emblem.
 */
public class BradarBannerView extends FrameLayout {

    private final FrameLayout cardContainer;
    private final TextView titleView;
    private final TextView versionBadgeView;
    private final EmblemView emblemView;

    public BradarBannerView(@NonNull Context context) {
        super(context);
        setPadding(dp(12), dp(6), dp(12), dp(10));

        cardContainer = new FrameLayout(context) {
            private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint wavePaint1 = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint wavePaint2 = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint sparklePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final RectF cardRect = new RectF();
            private final Path clipPath = new Path();
            private final Path wavePath1 = new Path();
            private final Path wavePath2 = new Path();
            private int lastW = -1;
            private int lastH = -1;
            private boolean lastDark = false;

            @Override
            protected void onSizeChanged(int w, int h, int oldw, int oldh) {
                super.onSizeChanged(w, h, oldw, oldh);
                if (w > 0 && h > 0) {
                    lastW = w;
                    lastH = h;
                    lastDark = Theme.isCurrentThemeDark();
                    updateGeometry(w, h, lastDark);
                }
            }

            private void updateGeometry(int w, int h, boolean isDark) {
                float r = dp(22);
                cardRect.set(0, 0, w, h);
                clipPath.reset();
                clipPath.addRoundRect(cardRect, r, r, Path.Direction.CW);

                bgPaint.setShader(new LinearGradient(
                    0, 0, w, h,
                    isDark
                        ? new int[] { 0xFF0E1D1A, 0xFF132D27, 0xFF183D34 }
                        : new int[] { 0xFFF2FAF7, 0xFFE6F4EE, 0xFFD9EDE5 },
                    new float[] { 0f, 0.55f, 1f },
                    Shader.TileMode.CLAMP
                ));

                glowPaint.setShader(new RadialGradient(
                    w * 0.5f, h * 0.28f, Math.max(w, h) * 0.65f,
                    isDark ? 0x3A3ED9A4 : 0x2E24A87E,
                    0x00000000,
                    Shader.TileMode.CLAMP
                ));

                // Smooth sweeping Bezier waves at the bottom
                wavePath1.reset();
                wavePath1.moveTo(0, h * 0.72f);
                wavePath1.cubicTo(w * 0.25f, h * 0.56f, w * 0.55f, h * 0.90f, w, h * 0.64f);
                wavePath1.lineTo(w, h);
                wavePath1.lineTo(0, h);
                wavePath1.close();

                wavePath2.reset();
                wavePath2.moveTo(0, h * 0.84f);
                wavePath2.cubicTo(w * 0.34f, h * 0.96f, w * 0.68f, h * 0.68f, w, h * 0.82f);
                wavePath2.lineTo(w, h);
                wavePath2.lineTo(0, h);
                wavePath2.close();

                wavePaint1.setColor(isDark ? 0x1F56E2B3 : 0x1A1E8E6C);
                wavePaint2.setColor(isDark ? 0x2629A882 : 0x22269B77);

                ringPaint.setStyle(Paint.Style.STROKE);
                ringPaint.setStrokeWidth(dp(1));
                ringPaint.setColor(isDark ? 0x18FFFFFF : 0x161B7A5E);

                borderPaint.setStyle(Paint.Style.STROKE);
                borderPaint.setStrokeWidth(dp(1));
                borderPaint.setColor(isDark ? 0x285BE3B5 : 0x2A1F8A69);

                sparklePaint.setColor(isDark ? 0x558FF0CD : 0x441B8464);
            }

            @Override
            protected void dispatchDraw(@NonNull Canvas canvas) {
                boolean isDark = Theme.isCurrentThemeDark();
                if (lastW > 0 && lastH > 0 && isDark != lastDark) {
                    lastDark = isDark;
                    updateGeometry(lastW, lastH, isDark);
                }

                canvas.save();
                canvas.clipPath(clipPath);
                canvas.drawRect(cardRect, bgPaint);
                canvas.drawRect(cardRect, glowPaint);

                // Subtle decorative orbital arcs
                canvas.drawCircle(lastW * 0.12f, lastH * 0.18f, dp(52), ringPaint);
                canvas.drawCircle(lastW * 0.90f, lastH * 0.22f, dp(68), ringPaint);
                canvas.drawCircle(lastW * 0.50f, dp(52), dp(46), ringPaint);

                // Sparkle dots
                canvas.drawCircle(lastW * 0.18f, lastH * 0.30f, dp(2.2f), sparklePaint);
                canvas.drawCircle(lastW * 0.82f, lastH * 0.26f, dp(2.5f), sparklePaint);
                canvas.drawCircle(lastW * 0.74f, lastH * 0.58f, dp(1.8f), sparklePaint);
                canvas.drawCircle(lastW * 0.24f, lastH * 0.62f, dp(1.8f), sparklePaint);

                canvas.drawPath(wavePath1, wavePaint1);
                canvas.drawPath(wavePath2, wavePaint2);

                super.dispatchDraw(canvas);
                canvas.restore();

                // Crisp outer border
                float halfStroke = borderPaint.getStrokeWidth() * 0.5f;
                RectF borderRect = new RectF(halfStroke, halfStroke, getWidth() - halfStroke, getHeight() - halfStroke);
                canvas.drawRoundRect(borderRect, dp(22), dp(22), borderPaint);
            }
        };
        cardContainer.setWillNotDraw(false);
        cardContainer.setForeground(Theme.createSimpleSelectorRoundRectDrawable(dp(22), 0, 0x1AFFFFFF));
        addView(cardContainer, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        LinearLayout inner = new LinearLayout(context);
        inner.setOrientation(LinearLayout.VERTICAL);
        inner.setGravity(Gravity.CENTER_HORIZONTAL);
        inner.setPadding(dp(20), dp(22), dp(20), dp(20));
        cardContainer.addView(inner, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        emblemView = new EmblemView(context);
        inner.addView(emblemView, LayoutHelper.createLinear(72, 72, Gravity.CENTER_HORIZONTAL, 0, 0, 0, 12));

        titleView = new TextView(context);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 24);
        titleView.setTypeface(AndroidUtilities.bold());
        titleView.setGravity(Gravity.CENTER);
        inner.addView(titleView, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL));

        versionBadgeView = new TextView(context);
        versionBadgeView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12.5f);
        versionBadgeView.setTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf"));
        versionBadgeView.setGravity(Gravity.CENTER);
        versionBadgeView.setPadding(dp(12), dp(4), dp(12), dp(4));
        versionBadgeView.setText(LocaleController.formatString(R.string.BradarBannerPill, BradarConfig.MOD_VERSION, BuildVars.BUILD_VERSION_STRING));
        inner.addView(versionBadgeView, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL, 0, 8, 0, 0));

        updateThemeColors();
    }

    public void updateThemeColors() {
        boolean isDark = Theme.isCurrentThemeDark();
        SpannableStringBuilder titleText = new SpannableStringBuilder("BradarGram");
        titleText.setSpan(new ForegroundColorSpan(isDark ? 0xFFF3FBF8 : 0xFF102A22), 0, 6, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        titleText.setSpan(new ForegroundColorSpan(isDark ? 0xFF5CE4B5 : 0xFF1C926E), 6, 10, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        titleView.setText(titleText);

        GradientDrawable pillBg = new GradientDrawable();
        pillBg.setCornerRadius(dp(99));
        pillBg.setColor(isDark ? 0x265CE4B5 : 0x1E1C926E);
        pillBg.setStroke(dp(1), isDark ? 0x445CE4B5 : 0x331C926E);
        versionBadgeView.setBackground(pillBg);
        versionBadgeView.setTextColor(isDark ? 0xFFB8F6DF : 0xFF145E47);

        emblemView.invalidate();
        cardContainer.invalidate();
    }

    public FrameLayout getCardView() {
        return cardContainer;
    }

    private static final class EmblemView extends View {
        private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint waveOuterPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint waveInnerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint planeShadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint planePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint planeFoldPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint planeKeelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        private final RectF glowRect = new RectF();
        private final RectF iconRect = new RectF();
        private final RectF rimRect = new RectF();
        private final RectF arcOuterRect = new RectF();
        private final RectF arcInnerRect = new RectF();

        private final Path silhouettePath = new Path();
        private final Path shadowPath = new Path();
        private final Path foldPath = new Path();
        private final Path keelPath = new Path();
        private final Path clipPath = new Path();

        EmblemView(Context context) {
            super(context);
            rimPaint.setStyle(Paint.Style.STROKE);
            waveOuterPaint.setStyle(Paint.Style.STROKE);
            waveOuterPaint.setStrokeCap(Paint.Cap.ROUND);
            waveInnerPaint.setStyle(Paint.Style.STROKE);
            waveInnerPaint.setStrokeCap(Paint.Cap.ROUND);
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            float pad = dp(3);
            glowRect.set(0, dp(2), w, h);
            iconRect.set(pad, pad, w - pad, h - pad);
            float strokeW = dp(1.25f);
            rimPaint.setStrokeWidth(strokeW);
            rimRect.set(
                iconRect.left + strokeW * 0.5f,
                iconRect.top + strokeW * 0.5f,
                iconRect.right - strokeW * 0.5f,
                iconRect.bottom - strokeW * 0.5f
            );

            clipPath.reset();
            float outerRadius = dp(19);
            clipPath.addRoundRect(iconRect, outerRadius, outerRadius, Path.Direction.CW);

            glowPaint.setShader(new RadialGradient(
                w * 0.5f, h * 0.56f, w * 0.52f,
                new int[] { 0x5529C992, 0x1A1CA378, 0x001CA378 },
                new float[] { 0.45f, 0.78f, 1.0f },
                Shader.TileMode.CLAMP
            ));

            bgPaint.setShader(new LinearGradient(
                iconRect.left, iconRect.top, iconRect.right, iconRect.bottom,
                new int[] { 0xFF4BE7B5, 0xFF23B888, 0xFF107559 },
                new float[] { 0f, 0.52f, 1f },
                Shader.TileMode.CLAMP
            ));

            sheenPaint.setShader(new LinearGradient(
                iconRect.left, iconRect.top, iconRect.right * 0.7f, iconRect.bottom * 0.65f,
                new int[] { 0x48FFFFFF, 0x10FFFFFF, 0x00FFFFFF },
                new float[] { 0f, 0.45f, 1f },
                Shader.TileMode.CLAMP
            ));

            rimPaint.setShader(new LinearGradient(
                iconRect.left, iconRect.top, iconRect.right, iconRect.bottom,
                new int[] { 0x7AFFFFFF, 0x1FFFFFFF },
                null,
                Shader.TileMode.CLAMP
            ));

            // Subtle radar arcs anchored near top-left edge inside the squircle
            float iw = iconRect.width();
            float ih = iconRect.height();
            float anchorX = iconRect.left + iw * 0.14f;
            float anchorY = iconRect.top + ih * 0.14f;
            float r1 = iw * 0.34f;
            float r2 = iw * 0.52f;
            arcInnerRect.set(anchorX - r1, anchorY - r1, anchorX + r1, anchorY + r1);
            arcOuterRect.set(anchorX - r2, anchorY - r2, anchorX + r2, anchorY + r2);
            waveInnerPaint.setColor(0x3DFFFFFF);
            waveInnerPaint.setStrokeWidth(dp(2.0f));
            waveOuterPaint.setColor(0x22FFFFFF);
            waveOuterPaint.setStrokeWidth(dp(2.0f));

            // Crisp classic paper plane geometry centered in iconRect
            float tipX = iconRect.left + iw * 0.78f;
            float tipY = iconRect.top + ih * 0.25f;
            float leftX = iconRect.left + iw * 0.20f;
            float leftY = iconRect.top + ih * 0.49f;
            float creaseLeftX = iconRect.left + iw * 0.39f;
            float creaseLeftY = iconRect.top + ih * 0.58f;
            float keelX = iconRect.left + iw * 0.43f;
            float keelY = iconRect.top + ih * 0.75f;
            float creaseRightX = iconRect.left + iw * 0.485f;
            float creaseRightY = iconRect.top + ih * 0.63f;
            float rightX = iconRect.left + iw * 0.675f;
            float rightY = iconRect.top + ih * 0.74f;
            float innerNoseX = iconRect.left + iw * 0.695f;
            float innerNoseY = iconRect.top + ih * 0.34f;

            silhouettePath.reset();
            silhouettePath.moveTo(tipX, tipY);
            silhouettePath.lineTo(leftX, leftY);
            silhouettePath.lineTo(creaseLeftX, creaseLeftY);
            silhouettePath.lineTo(keelX, keelY);
            silhouettePath.lineTo(creaseRightX, creaseRightY);
            silhouettePath.lineTo(rightX, rightY);
            silhouettePath.close();

            shadowPath.set(silhouettePath);
            shadowPath.offset(0, dp(2.0f));

            foldPath.reset();
            foldPath.moveTo(creaseLeftX, creaseLeftY);
            foldPath.lineTo(innerNoseX, innerNoseY);
            foldPath.lineTo(creaseRightX, creaseRightY);
            foldPath.close();

            keelPath.reset();
            keelPath.moveTo(creaseLeftX, creaseLeftY);
            keelPath.lineTo(creaseRightX, creaseRightY);
            keelPath.lineTo(keelX, keelY);
            keelPath.close();

            planeShadowPaint.setColor(0x2E063B2C);
            planePaint.setColor(0xFFFFFFFF);
            planeFoldPaint.setColor(0xFFC5F3E3);
            planeKeelPaint.setColor(0xFF8CDCC2);
        }

        @Override
        protected void onDraw(@NonNull Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            float r = dp(19);
            canvas.drawOval(glowRect, glowPaint);

            canvas.save();
            canvas.clipPath(clipPath);
            canvas.drawRoundRect(iconRect, r, r, bgPaint);
            canvas.drawRoundRect(iconRect, r, r, sheenPaint);
            canvas.drawArc(arcInnerRect, 10, 72, false, waveInnerPaint);
            canvas.drawArc(arcOuterRect, 8, 76, false, waveOuterPaint);
            canvas.restore();

            canvas.drawRoundRect(rimRect, r - dp(0.6f), r - dp(0.6f), rimPaint);
            canvas.drawPath(shadowPath, planeShadowPaint);
            canvas.drawPath(silhouettePath, planePaint);
            canvas.drawPath(foldPath, planeFoldPaint);
            canvas.drawPath(keelPath, planeKeelPaint);
        }
    }
}
