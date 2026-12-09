package com.softstar.wetterwe;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;

import java.util.Locale;

/**
 * Draws the four 06/12/18/00 forecast points into one RemoteViews-safe bitmap.
 * Keeping one view per day preserves the established widget proportions while
 * allowing the real 1/2/3-row precipitation PNGs to appear in the detail row.
 */
final class DailyDetailRenderer {
    // Five bitmaps total about 825 KiB, leaving safe headroom below Android's
    // RemoteViews/Binder transaction limit while giving the detail row more
    // vertical room. Only this lower 06/12/18/00 block is enlarged.
    private static final int WIDTH = 240;
    private static final int HEIGHT = 176;
    private static final int COLUMN_WIDTH = WIDTH / 4;
    private static final int ICON_MAX_WIDTH = 58;
    private static final int ICON_MAX_HEIGHT = 78;

    private DailyDetailRenderer() {}

    static Bitmap render(Context context, String[] labels, Double[] temperatures,
                         Integer[] codes, Double[] rain, Double[] snowfall) {
        Bitmap result = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(result);
        Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        text.setColor(Color.WHITE);
        text.setTextAlign(Paint.Align.CENTER);
        text.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD));

        Paint bitmapPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        for (int point = 0; point < 4; point++) {
            int centreX = point * COLUMN_WIDTH + COLUMN_WIDTH / 2;
            boolean available = codes[point] != null && temperatures[point] != null;

            text.setTextSize(32f);
            text.setAlpha(220);
            drawFittedText(canvas, text, labels[point], centreX, 30, 32f, 27f);

            int drawable = available
                    ? WeatherIconMapper.drawable(codes[point], value(rain[point]), value(snowfall[point]))
                    : R.drawable.weather_cloudy;
            Bitmap icon = BitmapFactory.decodeResource(context.getResources(), drawable);
            if (icon != null) {
                Rect source = opaqueBounds(icon);
                Rect target = fittedRect(source, centreX, 38, ICON_MAX_WIDTH, ICON_MAX_HEIGHT);
                canvas.drawBitmap(icon, source, target, bitmapPaint);
                icon.recycle();
            }

            text.setAlpha(available ? 255 : 170);
            String temperature = available
                    ? String.format(Locale.GERMANY, "%.0f°", temperatures[point]) : "--°";
            drawFittedText(canvas, text, temperature, centreX, 165, 34f, 27f);
        }
        return result;
    }

    private static void drawFittedText(Canvas canvas, Paint paint, String value, float x, float y,
                                       float preferredSize, float minimumSize) {
        float size = preferredSize;
        paint.setTextSize(size);
        float maximumWidth = COLUMN_WIDTH - 4f;
        while (size > minimumSize && paint.measureText(value) > maximumWidth) {
            size -= 1f;
            paint.setTextSize(size);
        }
        canvas.drawText(value, x, y, paint);
    }

    /** Removes transparent PNG padding only inside the lower detail bitmap. */
    private static Rect opaqueBounds(Bitmap bitmap) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int[] pixels = new int[width * height];
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height);
        int left = width;
        int top = height;
        int right = -1;
        int bottom = -1;
        for (int y = 0; y < height; y++) {
            int row = y * width;
            for (int x = 0; x < width; x++) {
                if ((pixels[row + x] >>> 24) != 0) {
                    left = Math.min(left, x);
                    top = Math.min(top, y);
                    right = Math.max(right, x);
                    bottom = Math.max(bottom, y);
                }
            }
        }
        return right >= left && bottom >= top
                ? new Rect(left, top, right + 1, bottom + 1)
                : new Rect(0, 0, width, height);
    }

    private static Rect fittedRect(Rect source, int centreX, int top, int maximumWidth,
                                   int maximumHeight) {
        float scale = Math.min((float) maximumWidth / source.width(),
                (float) maximumHeight / source.height());
        int width = Math.max(1, Math.round(source.width() * scale));
        int height = Math.max(1, Math.round(source.height() * scale));
        int left = centreX - width / 2;
        int verticalOffset = (maximumHeight - height) / 2;
        return new Rect(left, top + verticalOffset, left + width, top + verticalOffset + height);
    }

    private static double value(Double value) {
        return value == null ? 0.0 : value;
    }
}
