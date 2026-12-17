package org.telegram.messenger.bradargram;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;

import androidx.core.graphics.ColorUtils;

import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.Theme;

/**
 * Shared self-avatar border geometry and drawing helper with automatic rounding adaptation.
 */
public final class AvatarBorderHelper {

    private static final Paint STROKE_PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final RectF RECT = new RectF();
    private static final Path PATH = new Path();
    private static final float[] RADII = new float[8];

    private AvatarBorderHelper() {
    }

    public static boolean isSelfUser(TLObject object, int account) {
        if (!(object instanceof TLRPC.User)) {
            return false;
        }
        TLRPC.User user = (TLRPC.User) object;
        return user.id != 0 && (user.self || user.id == UserConfig.getInstance(account).getClientUserId());
    }

    public static boolean isValidAvatarRect(float w, float h) {
        return w >= dp(14) && h >= dp(14) && w <= dp(170) && h <= dp(170) && Math.abs(w - h) <= Math.max(w, h) * 0.25f;
    }

    public static boolean shouldOverrideImageClip() {
        return BradarConfig.avatarBorderEnabled && BradarConfig.avatarBorderShape != BradarConfig.BORDER_SHAPE_AUTO;
    }

    public static int getEffectiveRadiusPx(float w, float h, int originalRadius) {
        float half = Math.min(w, h) * 0.5f;
        switch (BradarConfig.avatarBorderShape) {
            case BradarConfig.BORDER_SHAPE_CIRCLE:
                return Math.round(half);
            case BradarConfig.BORDER_SHAPE_ROUNDED_SQUARE:
                return Math.round(Math.min(w, h) * 0.24f);
            case BradarConfig.BORDER_SHAPE_SQUARE:
                return Math.max(1, Math.round(Math.min(dp(2.5f), Math.min(w, h) * 0.08f)));
            default:
                return Math.max(0, Math.min(Math.round(half), originalRadius));
        }
    }

    public static int getBorderPrimaryColor() {
        return getBorderPrimaryColorForPreset(BradarConfig.avatarBorderColorPreset);
    }

    public static int getBorderPrimaryColorForPreset(int preset) {
        switch (preset) {
            case BradarConfig.BORDER_COLOR_EMERALD: return 0xFF28B885;
            case BradarConfig.BORDER_COLOR_OCEAN: return 0xFF2C9CFF;
            case BradarConfig.BORDER_COLOR_AMETHYST: return 0xFF8F6BFF;
            case BradarConfig.BORDER_COLOR_CORAL: return 0xFFFF6B5A;
            case BradarConfig.BORDER_COLOR_GOLD: return 0xFFE5A93B;
            case BradarConfig.BORDER_COLOR_CONTRAST: return Theme.isCurrentThemeDark() ? 0xFFF4F6FF : 0xFF1E293B;
            default: return BradarConfig.getAccentPrimaryColor();
        }
    }

    public static int getBorderSecondaryColor() {
        int primary = getBorderPrimaryColor();
        if (BradarConfig.avatarBorderColorPreset == BradarConfig.BORDER_COLOR_CONTRAST) {
            return ColorUtils.blendARGB(primary, BradarConfig.getAccentPrimaryColor(), 0.45f);
        }
        float[] hsl = new float[3];
        ColorUtils.colorToHSL(primary, hsl);
        hsl[0] = (hsl[0] + 34f) % 360f;
        hsl[1] = Math.min(1f, hsl[1] * 1.05f);
        hsl[2] = Math.max(0.45f, Math.min(0.72f, hsl[2] + 0.08f));
        return ColorUtils.HSLToColor(hsl);
    }

    public static void drawSelfAvatarBorder(Canvas canvas, float x, float y, float w, float h, int[] roundRadius, float alpha, int fallbackRadiusPx) {
        if (!BradarConfig.avatarBorderEnabled || canvas == null || alpha <= 0.01f || !isValidAvatarRect(w, h)) {
            return;
        }
        drawBorderInternal(canvas, x, y, w, h, roundRadius, alpha, fallbackRadiusPx);
    }

    public static void drawPreviewBorder(Canvas canvas, float x, float y, float w, float h, int fallbackRadiusPx) {
        if (!BradarConfig.avatarBorderEnabled || canvas == null) {
            return;
        }
        drawBorderInternal(canvas, x, y, w, h, null, 1f, fallbackRadiusPx);
    }

    private static void drawBorderInternal(Canvas canvas, float x, float y, float w, float h, int[] roundRadius, float alpha, int fallbackRadiusPx) {
        float minDim = Math.min(w, h);
        float baseStroke = dp(Math.max(1, Math.min(5, BradarConfig.avatarBorderWidthDp)));
        float stroke = Math.min(baseStroke, Math.max(dp(1.25f), minDim * 0.09f));
        int primary = Theme.multAlpha(getBorderPrimaryColor(), alpha);
        int secondary = Theme.multAlpha(getBorderSecondaryColor(), alpha);

        STROKE_PAINT.reset();
        STROKE_PAINT.setAntiAlias(true);
        STROKE_PAINT.setStyle(Paint.Style.STROKE);

        if (BradarConfig.avatarBorderStyle == BradarConfig.BORDER_STYLE_GRADIENT) {
            STROKE_PAINT.setShader(new LinearGradient(x, y, x + w, y + h, primary, secondary, Shader.TileMode.CLAMP));
            STROKE_PAINT.setStrokeWidth(stroke);
            strokeShape(canvas, x, y, w, h, stroke * 0.5f + 0.25f, roundRadius, fallbackRadiusPx);
        } else if (BradarConfig.avatarBorderStyle == BradarConfig.BORDER_STYLE_DASHED) {
            float dash = Math.max(dp(2.5f), minDim * 0.14f);
            STROKE_PAINT.setColor(primary);
            STROKE_PAINT.setStrokeCap(Paint.Cap.ROUND);
            STROKE_PAINT.setPathEffect(new DashPathEffect(new float[]{dash, dash * 0.65f}, 0f));
            STROKE_PAINT.setStrokeWidth(stroke);
            strokeShape(canvas, x, y, w, h, stroke * 0.5f + 0.25f, roundRadius, fallbackRadiusPx);
        } else if (BradarConfig.avatarBorderStyle == BradarConfig.BORDER_STYLE_DOUBLE) {
            float outerW = Math.max(dp(1f), stroke * 0.48f);
            float innerW = Math.max(dp(0.8f), stroke * 0.36f);
            float gap = Math.max(dp(1.2f), stroke * 0.55f);
            STROKE_PAINT.setColor(primary);
            STROKE_PAINT.setStrokeWidth(outerW);
            strokeShape(canvas, x, y, w, h, outerW * 0.5f + 0.25f, roundRadius, fallbackRadiusPx);
            STROKE_PAINT.setColor(ColorUtils.blendARGB(primary, secondary, 0.55f));
            STROKE_PAINT.setStrokeWidth(innerW);
            strokeShape(canvas, x, y, w, h, outerW + gap + innerW * 0.5f, roundRadius, fallbackRadiusPx);
        } else {
            STROKE_PAINT.setColor(primary);
            STROKE_PAINT.setStrokeWidth(stroke);
            strokeShape(canvas, x, y, w, h, stroke * 0.5f + 0.25f, roundRadius, fallbackRadiusPx);
        }
    }

    private static void strokeShape(Canvas canvas, float x, float y, float w, float h, float inset, int[] roundRadius, int fallbackRadiusPx) {
        RECT.set(x + inset, y + inset, x + w - inset, y + h - inset);
        if (RECT.width() <= 0 || RECT.height() <= 0) {
            return;
        }
        float halfInner = Math.min(RECT.width(), RECT.height()) * 0.5f;
        if (BradarConfig.avatarBorderShape == BradarConfig.BORDER_SHAPE_CIRCLE) {
            canvas.drawRoundRect(RECT, halfInner, halfInner, STROKE_PAINT);
            return;
        }
        if (BradarConfig.avatarBorderShape != BradarConfig.BORDER_SHAPE_AUTO || roundRadius == null) {
            float r = Math.min(halfInner, Math.max(0f, getEffectiveRadiusPx(w, h, fallbackRadiusPx) - inset * 0.5f));
            canvas.drawRoundRect(RECT, r, r, STROKE_PAINT);
            return;
        }
        boolean uniform = roundRadius[0] == roundRadius[1] && roundRadius[1] == roundRadius[2] && roundRadius[2] == roundRadius[3];
        if (uniform) {
            float baseR = roundRadius[0] > 0 ? roundRadius[0] : fallbackRadiusPx;
            float r = Math.min(halfInner, Math.max(0f, baseR - inset * 0.5f));
            canvas.drawRoundRect(RECT, r, r, STROKE_PAINT);
            return;
        }
        for (int i = 0; i < 4; i++) {
            float r = Math.min(halfInner, Math.max(0f, roundRadius[i] - inset * 0.5f));
            RADII[i * 2] = r;
            RADII[i * 2 + 1] = r;
        }
        PATH.rewind();
        PATH.addRoundRect(RECT, RADII, Path.Direction.CW);
        canvas.drawPath(PATH, STROKE_PAINT);
    }
}
