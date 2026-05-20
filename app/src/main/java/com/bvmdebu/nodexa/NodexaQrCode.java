package com.bvmdebu.nodexa;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import java.util.HashMap;
import java.util.Map;

import androidx.core.content.ContextCompat;

final class NodexaQrCode
{
    private static final int QR_SKY = Color.rgb(23, 152, 200);
    private static final int QR_DEEP_CYAN = Color.rgb(6, 111, 158);
    private static final int QR_BLUE = Color.rgb(49, 109, 255);
    private static final int QR_VIOLET = Color.rgb(122, 76, 255);
    private static final int QR_MAGENTA = Color.rgb(193, 59, 255);

    private NodexaQrCode()
    {
    }

    static Bitmap create(Context context, String text, int requestedSize) throws WriterException
    {
        if ((text == null) || (text.length() == 0))
        {
            return null;
        }

        final int size = Math.max(96, requestedSize);
        final Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
        hints.put(EncodeHintType.MARGIN, 1);
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");

        final BitMatrix result;
        try
        {
            result = new MultiFormatWriter().encode(text, BarcodeFormat.QR_CODE, size, size, hints);
        }
        catch (IllegalArgumentException iae)
        {
            return null;
        }

        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        int[] pixels = new int[size * size];
        for (int y = 0; y < size; y++)
        {
            int offset = y * size;
            for (int x = 0; x < size; x++)
            {
                pixels[offset + x] = result.get(x, y) ? colorForPixel(x, y, size) : Color.TRANSPARENT;
            }
        }
        bitmap.setPixels(pixels, 0, size, 0, 0, size, size);

        drawCenterIcon(context, bitmap);
        return bitmap;
    }

    private static void drawCenterIcon(Context context, Bitmap bitmap)
    {
        Drawable icon = ContextCompat.getDrawable(context, R.mipmap.ic_launcher_round);
        if (icon == null)
        {
            return;
        }

        final int size = bitmap.getWidth();
        final float center = size / 2f;
        final float clearSize = size * 0.23f;
        final float iconSize = size * 0.18f;
        final float clearRadius = clearSize * 0.36f;

        Canvas canvas = new Canvas(bitmap);
        RectF clearArea = new RectF(center - (clearSize / 2f), center - (clearSize / 2f), center + (clearSize / 2f),
                                    center + (clearSize / 2f));

        Paint clearPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        clearPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
        canvas.drawRoundRect(clearArea, clearRadius, clearRadius, clearPaint);
        clearPaint.setXfermode(null);

        int left = Math.round(center - (iconSize / 2f));
        int top = Math.round(center - (iconSize / 2f));
        int right = Math.round(center + (iconSize / 2f));
        int bottom = Math.round(center + (iconSize / 2f));
        icon.setBounds(new Rect(left, top, right, bottom));
        icon.draw(canvas);
    }

    private static int colorForPixel(int x, int y, int size)
    {
        float nx = x / (float) Math.max(1, size - 1);
        float ny = y / (float) Math.max(1, size - 1);
        int top = lerpColor(QR_DEEP_CYAN, QR_BLUE, nx);
        int bottom = lerpColor(QR_VIOLET, QR_MAGENTA, nx);
        int mixed = lerpColor(top, bottom, ny);

        float glow = (float) Math.max(0, 1 - (Math.hypot(nx - 0.18f, ny - 0.16f) * 2.4f));
        if (glow > 0)
        {
            mixed = lerpColor(mixed, QR_SKY, Math.min(0.34f, glow * 0.34f));
        }

        return mixed;
    }

    private static int lerpColor(int from, int to, float amount)
    {
        float t = Math.max(0f, Math.min(1f, amount));
        int r = Math.round(Color.red(from) + ((Color.red(to) - Color.red(from)) * t));
        int g = Math.round(Color.green(from) + ((Color.green(to) - Color.green(from)) * t));
        int b = Math.round(Color.blue(from) + ((Color.blue(to) - Color.blue(from)) * t));
        return Color.rgb(r, g, b);
    }
}
