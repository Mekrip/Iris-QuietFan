package org.irisquietfan.app;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

/**
 * Lightweight vector flag & globe Drawable rendered directly on Canvas so flags
 * look sharp on every Android TV / Google TV build regardless of system emoji fonts.
 */
public class FlagDrawable extends Drawable {

    private final String code;
    private final int widthPx;
    private final int heightPx;
    private final float radiusPx;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public FlagDrawable(String langCode, int widthPx, int heightPx, float radiusPx) {
        this.code = langCode != null ? langCode : FanPrefs.LANG_AUTO;
        this.widthPx = widthPx;
        this.heightPx = heightPx;
        this.radiusPx = radiusPx;

        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setColor(Color.parseColor("#475569"));
        strokePaint.setStrokeWidth(Math.max(1f, heightPx * 0.05f));
    }

    @Override
    public int getIntrinsicWidth() {
        return widthPx;
    }

    @Override
    public int getIntrinsicHeight() {
        return heightPx;
    }

    @Override
    public void draw(Canvas canvas) {
        Rect b = getBounds();
        float w = b.width() > 0 ? b.width() : widthPx;
        float h = b.height() > 0 ? b.height() : heightPx;
        float left = b.left;
        float top = b.top;

        RectF rect = new RectF(left, top, left + w, top + h);
        Path clip = new Path();
        clip.addRoundRect(rect, radiusPx, radiusPx, Path.Direction.CW);

        int save = canvas.save();
        canvas.clipPath(clip);
        canvas.translate(left, top);

        if (FanPrefs.LANG_DE.equals(code)) {
            drawGermany(canvas, w, h);
        } else if (FanPrefs.LANG_FR.equals(code)) {
            drawFrance(canvas, w, h);
        } else if (FanPrefs.LANG_ES.equals(code)) {
            drawSpain(canvas, w, h);
        } else if (FanPrefs.LANG_TR.equals(code)) {
            drawTurkey(canvas, w, h);
        } else if (FanPrefs.LANG_ZH.equals(code)) {
            drawChina(canvas, w, h);
        } else if (FanPrefs.LANG_EN.equals(code)) {
            drawUK(canvas, w, h);
        } else {
            drawGlobe(canvas, w, h);
        }

        canvas.restoreToCount(save);
        canvas.drawRoundRect(rect, radiusPx, radiusPx, strokePaint);
    }

    private void drawGermany(Canvas c, float w, float h) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.parseColor("#111111"));
        c.drawRect(0, 0, w, h / 3f, paint);
        paint.setColor(Color.parseColor("#DD0000"));
        c.drawRect(0, h / 3f, w, 2f * h / 3f, paint);
        paint.setColor(Color.parseColor("#FFCE00"));
        c.drawRect(0, 2f * h / 3f, w, h, paint);
    }

    private void drawFrance(Canvas c, float w, float h) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.parseColor("#0055A4"));
        c.drawRect(0, 0, w / 3f, h, paint);
        paint.setColor(Color.WHITE);
        c.drawRect(w / 3f, 0, 2f * w / 3f, h, paint);
        paint.setColor(Color.parseColor("#EF4135"));
        c.drawRect(2f * w / 3f, 0, w, h, paint);
    }

    private void drawSpain(Canvas c, float w, float h) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.parseColor("#AA151B"));
        c.drawRect(0, 0, w, h * 0.25f, paint);
        paint.setColor(Color.parseColor("#F1BF00"));
        c.drawRect(0, h * 0.25f, w, h * 0.75f, paint);
        paint.setColor(Color.parseColor("#AA151B"));
        c.drawRect(0, h * 0.75f, w, h, paint);
        // Subtle coat-of-arms accent on the left
        paint.setColor(Color.parseColor("#AA151B"));
        c.drawRoundRect(new RectF(w * 0.22f, h * 0.36f, w * 0.36f, h * 0.64f),
                h * 0.06f, h * 0.06f, paint);
        paint.setColor(Color.parseColor("#F1BF00"));
        c.drawCircle(w * 0.29f, h * 0.50f, h * 0.055f, paint);
    }

    private void drawTurkey(Canvas c, float w, float h) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.parseColor("#E30A17"));
        c.drawRect(0, 0, w, h, paint);

        // Crescent
        paint.setColor(Color.WHITE);
        c.drawCircle(w * 0.39f, h * 0.50f, h * 0.26f, paint);
        paint.setColor(Color.parseColor("#E30A17"));
        c.drawCircle(w * 0.45f, h * 0.50f, h * 0.21f, paint);

        // 5-pointed star
        paint.setColor(Color.WHITE);
        drawStar(c, w * 0.63f, h * 0.50f, h * 0.14f, h * 0.058f, -18f);
    }

    private void drawChina(Canvas c, float w, float h) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.parseColor("#DE2910"));
        c.drawRect(0, 0, w, h, paint);

        paint.setColor(Color.parseColor("#FFDE00"));
        drawStar(c, w * 0.22f, h * 0.32f, h * 0.18f, h * 0.072f, -90f);
        drawStar(c, w * 0.39f, h * 0.16f, h * 0.065f, h * 0.028f, -90f);
        drawStar(c, w * 0.46f, h * 0.28f, h * 0.065f, h * 0.028f, -90f);
        drawStar(c, w * 0.46f, h * 0.43f, h * 0.065f, h * 0.028f, -90f);
        drawStar(c, w * 0.39f, h * 0.54f, h * 0.065f, h * 0.028f, -90f);
    }

    private void drawUK(Canvas c, float w, float h) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.parseColor("#012169"));
        c.drawRect(0, 0, w, h, paint);

        // White diagonals
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(Color.WHITE);
        paint.setStrokeWidth(h * 0.22f);
        c.drawLine(0, 0, w, h, paint);
        c.drawLine(w, 0, 0, h, paint);

        // Red diagonals
        paint.setColor(Color.parseColor("#C8102E"));
        paint.setStrokeWidth(h * 0.095f);
        c.drawLine(0, 0, w, h, paint);
        c.drawLine(w, 0, 0, h, paint);

        // White cross
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.WHITE);
        c.drawRect(0, h * 0.35f, w, h * 0.65f, paint);
        c.drawRect(w * 0.39f, 0, w * 0.61f, h, paint);

        // Red cross
        paint.setColor(Color.parseColor("#C8102E"));
        c.drawRect(0, h * 0.41f, w, h * 0.59f, paint);
        c.drawRect(w * 0.435f, 0, w * 0.565f, h, paint);
    }

    private void drawGlobe(Canvas c, float w, float h) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.parseColor("#1E3A5F"));
        c.drawRect(0, 0, w, h, paint);

        float cx = w * 0.5f;
        float cy = h * 0.5f;
        float r = Math.min(w, h) * 0.36f;

        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(Color.parseColor("#38BDF8"));
        paint.setStrokeWidth(Math.max(1.2f, h * 0.065f));
        c.drawCircle(cx, cy, r, paint);
        c.drawLine(cx - r, cy, cx + r, cy, paint);
        c.drawLine(cx, cy - r, cx, cy + r, paint);
        c.drawOval(new RectF(cx - r * 0.52f, cy - r, cx + r * 0.52f, cy + r), paint);
    }

    private void drawStar(Canvas c, float cx, float cy, float outerR, float innerR, float startAngleDeg) {
        Path p = new Path();
        for (int i = 0; i < 10; i++) {
            double rad = Math.toRadians(startAngleDeg + i * 36.0);
            float r = (i % 2 == 0) ? outerR : innerR;
            float x = (float) (cx + Math.cos(rad) * r);
            float y = (float) (cy + Math.sin(rad) * r);
            if (i == 0) p.moveTo(x, y);
            else p.lineTo(x, y);
        }
        p.close();
        c.drawPath(p, paint);
    }

    @Override
    public void setAlpha(int alpha) {
        paint.setAlpha(alpha);
        strokePaint.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        paint.setColorFilter(colorFilter);
        strokePaint.setColorFilter(colorFilter);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
