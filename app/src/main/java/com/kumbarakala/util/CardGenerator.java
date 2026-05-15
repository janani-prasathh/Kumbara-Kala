package com.kumbarakala.util;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.Build;

import androidx.core.content.res.ResourcesCompat;

import com.kumbarakala.R;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;

/**
 * Generates a high-quality 1080×1620 "Benefit Card" bitmap from product data.
 * All drawing is done on a background thread via CardGeneratorTask.
 */
public class CardGenerator {

    // Card dimensions (portrait ~2:3 ratio)
    private static final int W = 1080;
    private static final int H = 1620;

    private static final int COLOR_BG         = 0xFFFDFCF7;
    private static final int COLOR_PRIMARY     = 0xFFBC544B;
    private static final int COLOR_DARK        = 0xFF3E2723;
    private static final int COLOR_MEDIUM      = 0xFF5D4037;
    private static final int COLOR_FOOTER_BG   = 0xFFBC544B;
    private static final int COLOR_FOOTER_TEXT = 0xFFFDFCF7;

    public interface Callback {
        void onSuccess(File cardFile);
        void onError(String message);
    }

    // ── Public entry-point ───────────────────────────────────────────────────

    public static void generate(
        Context context,
        String productName,
        String productImageUrl,
        List<String> benefits,
        String artisanName,
        String artisanPhone,
        Callback callback
    ) {
        new Thread(() -> {
            try {
                Bitmap productBitmap = downloadBitmap(productImageUrl);
                Bitmap card = drawCard(context, productName, productBitmap, benefits, artisanName, artisanPhone);
                File file = saveBitmapToCache(context, card, productName);
                callback.onSuccess(file);
            } catch (Exception e) {
                callback.onError(e.getMessage() != null ? e.getMessage() : "Unknown error");
            }
        }).start();
    }

    // ── Drawing ──────────────────────────────────────────────────────────────

    private static Bitmap drawCard(
        Context ctx,
        String productName,
        Bitmap productBitmap,
        List<String> benefits,
        String artisanName,
        String artisanPhone
    ) {
        Bitmap card = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(card);

        // ── Background ──────────────────────────────────────────────────────
        Paint bg = new Paint();
        bg.setColor(COLOR_BG);
        c.drawRect(0, 0, W, H, bg);

        // ── Product Image ───────────────────────────────────────────────────
        int imgH = (productBitmap != null) ? Math.min(720, (int) (W * (float) productBitmap.getHeight() / productBitmap.getWidth())) : 720;
        if (productBitmap != null) {
            Bitmap scaled = Bitmap.createScaledBitmap(productBitmap, W, imgH, true);
            c.drawBitmap(scaled, 0, 0, null);
            scaled.recycle();

            // Gradient fade at bottom of image
            Paint fade = new Paint();
            fade.setShader(new LinearGradient(0, imgH - 300, 0, imgH,
                Color.TRANSPARENT, COLOR_BG, Shader.TileMode.CLAMP));
            c.drawRect(0, imgH - 300, W, imgH, fade);
        }

        // ── Brand strip at top ──────────────────────────────────────────────
        Paint brandPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        brandPaint.setColor(COLOR_PRIMARY);
        brandPaint.setTextSize(34f);
        brandPaint.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD));
        brandPaint.setTextAlign(Paint.Align.CENTER);
        drawTextWithOutline(c, "KUMBARA-KALA  •  THE LEGACY OF CLAY", W / 2f, 90, brandPaint, Color.TRANSPARENT, 0);

        // ── Terracotta border frame ─────────────────────────────────────────
        Paint frame = new Paint(Paint.ANTI_ALIAS_FLAG);
        frame.setStyle(Paint.Style.STROKE);
        frame.setColor(COLOR_PRIMARY);
        frame.setStrokeWidth(14f);
        c.drawRect(36, 36, W - 36, H - 36, frame);

        // ── Product Name ────────────────────────────────────────────────────
        Paint namePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        namePaint.setColor(COLOR_DARK);
        namePaint.setTextSize(68f);
        namePaint.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD));
        namePaint.setTextAlign(Paint.Align.CENTER);
        float nameY = imgH + 100f;
        drawMultilineText(c, productName.toUpperCase(), W / 2f, nameY, namePaint, W - 120, 80f);

        // ── Section label ───────────────────────────────────────────────────
        Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        labelPaint.setColor(COLOR_PRIMARY);
        labelPaint.setTextSize(28f);
        labelPaint.setTypeface(Typeface.create(Typeface.SERIF, Typeface.NORMAL));
        labelPaint.setTextAlign(Paint.Align.LEFT);
        labelPaint.setAlpha(180);
        c.drawText("✦  HEALTH & HERITAGE BENEFITS  ✦", 100, nameY + 130, labelPaint);

        // ── Divider line ────────────────────────────────────────────────────
        Paint divider = new Paint();
        divider.setColor(COLOR_PRIMARY);
        divider.setStrokeWidth(2f);
        divider.setAlpha(60);
        c.drawLine(100, nameY + 155, W - 100, nameY + 155, divider);

        // ── Benefits ────────────────────────────────────────────────────────
        Paint benefitPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        benefitPaint.setColor(COLOR_MEDIUM);
        benefitPaint.setTextSize(44f);
        benefitPaint.setTypeface(Typeface.create(Typeface.SERIF, Typeface.ITALIC));
        benefitPaint.setTextAlign(Paint.Align.LEFT);

        float benefitStartY = nameY + 210f;
        int count = Math.min(3, benefits.size());
        for (int i = 0; i < count; i++) {
            String bullet = (i == 0 ? "❶" : i == 1 ? "❷" : "❸") + "  " + benefits.get(i);
            benefitStartY = drawMultilineText(c, bullet, 100, benefitStartY, benefitPaint, W - 200, 58f);
            benefitStartY += 28f; // spacing between benefits
        }

        // ── Footer ──────────────────────────────────────────────────────────
        int footerH = 320;
        int footerTop = H - footerH;

        Paint footerBg = new Paint();
        footerBg.setColor(COLOR_FOOTER_BG);
        c.drawRect(0, footerTop, W, H, footerBg);

        // "Heritage Craft By" label
        Paint footerLabel = new Paint(Paint.ANTI_ALIAS_FLAG);
        footerLabel.setColor(COLOR_FOOTER_TEXT);
        footerLabel.setTextSize(36f);
        footerLabel.setAlpha(180);
        footerLabel.setTextAlign(Paint.Align.CENTER);
        footerLabel.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL));
        c.drawText("HERITAGE CRAFT BY", W / 2f, footerTop + 90, footerLabel);

        // Artisan name
        Paint footerName = new Paint(Paint.ANTI_ALIAS_FLAG);
        footerName.setColor(COLOR_FOOTER_TEXT);
        footerName.setTextSize(72f);
        footerName.setTextAlign(Paint.Align.CENTER);
        footerName.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD));
        c.drawText(artisanName, W / 2f, footerTop + 185, footerName);

        // Phone
        Paint footerPhone = new Paint(Paint.ANTI_ALIAS_FLAG);
        footerPhone.setColor(COLOR_FOOTER_TEXT);
        footerPhone.setAlpha(220);
        footerPhone.setTextSize(46f);
        footerPhone.setTextAlign(Paint.Align.CENTER);
        footerPhone.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL));
        c.drawText("📞  " + artisanPhone, W / 2f, footerTop + 265, footerPhone);

        return card;
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    /** Returns the Y position after the last line drawn. */
    private static float drawMultilineText(Canvas c, String text, float x, float y, Paint paint, int maxWidth, float lineHeight) {
        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();
        float currentY = y;
        for (String word : words) {
            String test = line.length() == 0 ? word : line + " " + word;
            if (paint.measureText(test) > maxWidth && line.length() > 0) {
                c.drawText(line.toString(), x, currentY, paint);
                currentY += lineHeight;
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(test);
            }
        }
        if (line.length() > 0) {
            c.drawText(line.toString(), x, currentY, paint);
            currentY += lineHeight;
        }
        return currentY;
    }

    private static void drawTextWithOutline(Canvas c, String text, float x, float y, Paint paint, int outlineColor, float outlineWidth) {
        if (outlineWidth > 0) {
            Paint outline = new Paint(paint);
            outline.setStyle(Paint.Style.STROKE);
            outline.setStrokeWidth(outlineWidth);
            outline.setColor(outlineColor);
            c.drawText(text, x, y, outline);
        }
        c.drawText(text, x, y, paint);
    }

    // ── Network & IO ─────────────────────────────────────────────────────────

    private static Bitmap downloadBitmap(String imageUrl) {
        try {
            URL url = new URL(imageUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setDoInput(true);
            conn.connect();
            InputStream is = conn.getInputStream();
            Bitmap bmp = BitmapFactory.decodeStream(is);
            is.close();
            return bmp;
        } catch (Exception e) {
            return null;
        }
    }

    private static File saveBitmapToCache(Context ctx, Bitmap bitmap, String productName) throws IOException {
        File dir = new File(ctx.getCacheDir(), "images");
        if (!dir.exists()) dir.mkdirs();
        String filename = "card_" + productName.replaceAll("[^a-zA-Z0-9]", "_") + ".png";
        File file = new File(dir, filename);
        try (FileOutputStream fos = new FileOutputStream(file)) {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
        }
        return file;
    }
}
