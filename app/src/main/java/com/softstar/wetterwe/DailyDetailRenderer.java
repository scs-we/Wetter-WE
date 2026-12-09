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
    // Five bitmaps total about 675 KiB, leaving safe headroom below Android's
    // RemoteViews/Binder transaction limit while still scaling crisply.
    private static final int WIDTH = 240;
    private static final int HEIGHT = 144;
    private static final int COLUMN_WIDTH = WIDTH / 4;
    private static final int ICON_SIZE = 58;

    private DailyDetailRenderer() {}

    static Bitmap render(Context context, String[] labels, Double[] temperatures,
                         Integer[] codes, Double[] rain, Double[] snowfall) {
        Bitmap result = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(result);
        Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        text.setColor(Color.WHITE);
        text.setTextAlign(Paint.Align.CENTER);
        text.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));

        Paint bitmapPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        for (int point = 0; point < 4; point++) {
            int centreX = point * COLUMN_WIDTH + COLUMN_WIDTH / 2;
            boolean available = codes[point] != null && temperatures[point] != null;

            text.setTextSize(26f);
            text.setAlpha(220);
            canvas.drawText(labels[point], centreX, 24, text);

            int drawable = available
                    ? WeatherIconMapper.drawable(codes[point], value(rain[point]), value(snowfall[point]))
                    : R.drawable.weather_cloudy;
            Bitmap icon = BitmapFactory.decodeResource(context.getResources(), drawable);
            if (icon != null) {
                int left = centreX - ICON_SIZE / 2;
                Rect target = new Rect(left, 27, left + ICON_SIZE, 27 + ICON_SIZE);
                canvas.drawBitmap(icon, null, target, bitmapPaint);
                icon.recycle();
            }

            text.setTextSize(27f);
            text.setAlpha(available ? 255 : 170);
            String temperature = available
                    ? String.format(Locale.GERMANY, "%.0f°", temperatures[point]) : "--°";
            canvas.drawText(temperature, centreX, 130, text);
        }
        return result;
    }

    private static double value(Double value) {
        return value == null ? 0.0 : value;
    }
}
