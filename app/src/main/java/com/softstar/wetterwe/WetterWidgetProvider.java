package com.softstar.wetterwe;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.BroadcastReceiver.PendingResult;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.widget.RemoteViews;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public final class WetterWidgetProvider extends AppWidgetProvider {
    private static final int[] HOUR_TIME_IDS = {
            R.id.widget_hour_1_time, R.id.widget_hour_2_time, R.id.widget_hour_3_time,
            R.id.widget_hour_4_time, R.id.widget_hour_5_time
    };
    private static final int[] HOUR_ICON_IDS = {
            R.id.widget_hour_1_icon, R.id.widget_hour_2_icon, R.id.widget_hour_3_icon,
            R.id.widget_hour_4_icon, R.id.widget_hour_5_icon
    };
    private static final int[] HOUR_TEMP_IDS = {
            R.id.widget_hour_1_temp, R.id.widget_hour_2_temp, R.id.widget_hour_3_temp,
            R.id.widget_hour_4_temp, R.id.widget_hour_5_temp
    };
    private static final int[] DAY_NAME_IDS = {
            R.id.widget_day_1_name, R.id.widget_day_2_name, R.id.widget_day_3_name,
            R.id.widget_day_4_name, R.id.widget_day_5_name
    };
    private static final int[] DAY_ICON_IDS = {
            R.id.widget_day_1_icon, R.id.widget_day_2_icon, R.id.widget_day_3_icon,
            R.id.widget_day_4_icon, R.id.widget_day_5_icon
    };
    private static final int[] DAY_RANGE_IDS = {
            R.id.widget_day_1_range, R.id.widget_day_2_range, R.id.widget_day_3_range,
            R.id.widget_day_4_range, R.id.widget_day_5_range
    };
    private static final int[] DAY_DETAIL_IDS = {
            R.id.widget_day_1_detail, R.id.widget_day_2_detail, R.id.widget_day_3_detail,
            R.id.widget_day_4_detail, R.id.widget_day_5_detail
    };

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] appWidgetIds) {
        updateWidgets(context, manager, appWidgetIds);
        Context applicationContext = context.getApplicationContext();
        if (WeatherStore.hasLocation(WeatherStore.preferences(applicationContext))) {
            refreshInBackground(applicationContext, manager, appWidgetIds, goAsync());
        }
    }

    static void updateWidgets(Context context, AppWidgetManager manager, int[] appWidgetIds) {
        SharedPreferences prefs = WeatherStore.preferences(context);
        Intent openApp = new Intent(context, MainActivity.class);
        PendingIntent pending = PendingIntent.getActivity(context, 0, openApp,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        for (int widgetId : appWidgetIds) {
            RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_wetter);
            renderCurrent(context, views, prefs);
            renderHours(views, prefs);
            renderDays(context, views, prefs);
            views.setOnClickPendingIntent(R.id.widget_root, pending);
            manager.updateAppWidget(widgetId, views);
        }
    }

    private static void renderCurrent(Context context, RemoteViews views, SharedPreferences prefs) {
        views.setTextViewText(R.id.widget_city,
                prefs.getString("city", context.getString(R.string.default_city)));
        views.setTextViewText(R.id.widget_temperature,
                prefs.getString("temperature", context.getString(R.string.test_temperature)));
        views.setTextViewText(R.id.widget_forecast,
                prefs.getString("description", context.getString(R.string.test_forecast_short)));
        views.setTextViewText(R.id.widget_current_details,
                prefs.getString("current_details", context.getString(R.string.widget_details_placeholder)));
        String updated = prefs.getString("updated", "--:--");
        views.setTextViewText(R.id.widget_updated,
                context.getString(R.string.widget_updated, updated));
        views.setImageViewResource(R.id.widget_current_icon,
                WeatherIconMapper.drawable(prefs.getInt("weather_code", 0),
                        WeatherStore.number(prefs, "current_rain_rate"),
                        WeatherStore.number(prefs, "current_snowfall_rate")));
    }

    private static void renderHours(RemoteViews views, SharedPreferences prefs) {
        List<String> times = WeatherStore.strings(prefs, "hourly_times");
        List<Double> temperatures = WeatherStore.doubles(prefs, "hourly_temperatures");
        List<Integer> codes = WeatherStore.integers(prefs, "hourly_codes");
        List<Double> rainRates = WeatherStore.doubles(prefs, "hourly_rain_rates");
        List<Double> snowfallRates = WeatherStore.doubles(prefs, "hourly_snowfall_rates");
        int available = Math.min(times.size(), Math.min(temperatures.size(), codes.size()));
        int first = firstCurrentHour(times, prefs.getString("current_time", ""), available);

        for (int slot = 0; slot < 5; slot++) {
            int index = first + slot;
            if (index < available) {
                views.setTextViewText(HOUR_TIME_IDS[slot], clock(times.get(index)));
                views.setImageViewResource(HOUR_ICON_IDS[slot], WeatherIconMapper.drawable(
                        codes.get(index), valueAt(rainRates, index), valueAt(snowfallRates, index)));
                views.setTextViewText(HOUR_TEMP_IDS[slot], compactTemperature(temperatures.get(index)));
            } else {
                views.setTextViewText(HOUR_TIME_IDS[slot], "--:--");
                views.setImageViewResource(HOUR_ICON_IDS[slot], R.drawable.weather_cloudy);
                views.setTextViewText(HOUR_TEMP_IDS[slot], "--°");
            }
        }
    }

    private static void renderDays(Context context, RemoteViews views, SharedPreferences prefs) {
        List<String> dates = WeatherStore.strings(prefs, "daily_dates");
        List<Double> maxima = WeatherStore.doubles(prefs, "daily_max");
        List<Double> minima = WeatherStore.doubles(prefs, "daily_min");
        List<Integer> dayCodes = WeatherStore.integers(prefs, "daily_codes");
        List<Double> dayRainRates = WeatherStore.doubles(prefs, "daily_rain_max_rates");
        List<Double> daySnowfallRates = WeatherStore.doubles(prefs, "daily_snowfall_max_rates");
        List<String> hours = WeatherStore.strings(prefs, "hourly_times");
        List<Double> hourTemps = WeatherStore.doubles(prefs, "hourly_temperatures");
        List<Integer> hourCodes = WeatherStore.integers(prefs, "hourly_codes");
        List<Double> hourRainRates = WeatherStore.doubles(prefs, "hourly_rain_rates");
        List<Double> hourSnowfallRates = WeatherStore.doubles(prefs, "hourly_snowfall_rates");
        int dayCount = Math.min(dates.size(), Math.min(maxima.size(),
                Math.min(minima.size(), dayCodes.size())));

        for (int day = 0; day < 5; day++) {
            if (day < dayCount) {
                String date = dates.get(day);
                views.setTextViewText(DAY_NAME_IDS[day], dayName(date, day));
                views.setImageViewResource(DAY_ICON_IDS[day], WeatherIconMapper.drawable(
                        dayCodes.get(day), valueAt(dayRainRates, day), valueAt(daySnowfallRates, day)));
                views.setTextViewText(DAY_RANGE_IDS[day], String.format(Locale.GERMANY,
                        "↑ %.0f°   ↓ %.0f°", maxima.get(day), minima.get(day)));
                views.setImageViewBitmap(DAY_DETAIL_IDS[day], detailBitmap(context, date,
                        hours, hourTemps, hourCodes, hourRainRates, hourSnowfallRates));
            } else {
                views.setTextViewText(DAY_NAME_IDS[day], "–");
                views.setImageViewResource(DAY_ICON_IDS[day], R.drawable.weather_cloudy);
                views.setTextViewText(DAY_RANGE_IDS[day], "↑ --°   ↓ --°");
                views.setImageViewBitmap(DAY_DETAIL_IDS[day], detailBitmap(context, "",
                        hours, hourTemps, hourCodes, hourRainRates, hourSnowfallRates));
            }
        }
    }

    private static Bitmap detailBitmap(Context context, String date, List<String> times,
                                       List<Double> temperatures, List<Integer> codes,
                                       List<Double> rainRates, List<Double> snowfallRates) {
        final int width = 220;
        final int height = 120;
        Bitmap result = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(result);
        Paint timePaint = textPaint(18, Color.rgb(217, 242, 255), false);
        Paint temperaturePaint = textPaint(22, Color.WHITE, true);
        int count = Math.min(times.size(), Math.min(temperatures.size(), codes.size()));
        String[] labels = {"06", "12", "18", "00"};
        String[] search = {date + "T06:00", date + "T12:00", date + "T18:00",
                nextDate(date) + "T00:00"};
        for (int point = 0; point < search.length; point++) {
            float centerX = (point + 0.5f) * width / 4.0f;
            canvas.drawText(labels[point], centerX, 18, timePaint);
            int index = indexOf(times, search[point], count);
            if (index >= 0) {
                int drawableId = WeatherIconMapper.drawable(codes.get(index),
                        valueAt(rainRates, index), valueAt(snowfallRates, index));
                Bitmap symbol = BitmapFactory.decodeResource(context.getResources(), drawableId);
                if (symbol != null) {
                    Rect source = new Rect(0, 0, symbol.getWidth(), symbol.getHeight());
                    RectF target = new RectF(centerX - 22, 24, centerX + 22, 68);
                    canvas.drawBitmap(symbol, source, target, null);
                }
                canvas.drawText(compactTemperature(temperatures.get(index)), centerX, 111,
                        temperaturePaint);
            } else {
                canvas.drawText("--°", centerX, 111, temperaturePaint);
            }
        }
        return result;
    }

    private static Paint textPaint(float size, int color, boolean bold) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(size);
        paint.setColor(color);
        paint.setTypeface(bold ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        return paint;
    }

    private static int indexOf(List<String> values, String wanted, int count) {
        for (int i = 0; i < count; i++) {
            if (wanted.equals(values.get(i))) return i;
        }
        return -1;
    }

    private static int firstCurrentHour(List<String> times, String currentTime, int count) {
        String wanted = currentTime == null ? "" : currentTime;
        if (wanted.length() >= 13) wanted = wanted.substring(0, 13);
        for (int i = 0; i < count; i++) {
            String candidate = times.get(i);
            if (candidate.length() >= 13) candidate = candidate.substring(0, 13);
            if (wanted.isEmpty() || candidate.compareTo(wanted) >= 0) return i;
        }
        return 0;
    }

    private static String dayName(String isoDate, int position) {
        if (position == 0) return "Heute";
        if (position == 1) return "Morgen";
        try {
            LocalDate date = LocalDate.parse(isoDate);
            return date.format(DateTimeFormatter.ofPattern("EEEE", Locale.GERMANY));
        } catch (RuntimeException ignored) {
            return isoDate;
        }
    }

    private static String nextDate(String isoDate) {
        try {
            return LocalDate.parse(isoDate).plusDays(1).toString();
        } catch (RuntimeException ignored) {
            return isoDate;
        }
    }

    private static String clock(String isoTime) {
        return isoTime != null && isoTime.length() >= 16 ? isoTime.substring(11, 16) : "--:--";
    }

    private static String compactTemperature(double value) {
        return String.format(Locale.GERMANY, "%.0f°", value);
    }

    private static double valueAt(List<Double> values, int index) {
        return index >= 0 && index < values.size() ? values.get(index) : 0.0;
    }

    private static void refreshInBackground(Context context, AppWidgetManager manager, int[] ids,
                                            PendingResult pendingResult) {
        SharedPreferences prefs = WeatherStore.preferences(context);
        String city = prefs.getString("city", context.getString(R.string.default_city));
        double latitude = WeatherStore.latitude(prefs);
        double longitude = WeatherStore.longitude(prefs);
        int[] copy = ids.clone();
        new Thread(() -> {
            try {
                WeatherData data = WeatherClient.loadForCoordinates(city, latitude, longitude);
                WeatherStore.save(context, data);
                updateWidgets(context, manager, copy);
            } catch (Exception ignored) {
                // Der letzte erfolgreiche Datenstand bleibt sichtbar.
            } finally {
                pendingResult.finish();
            }
        }, "widget-weather-load").start();
    }
}
