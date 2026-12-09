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
import android.graphics.Rect;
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
    private static final int[] DAY_DETAIL_ICON_IDS = {
            R.id.widget_day_1_detail_icons, R.id.widget_day_2_detail_icons,
            R.id.widget_day_3_detail_icons, R.id.widget_day_4_detail_icons,
            R.id.widget_day_5_detail_icons
    };
    private static final int[] DAY_DETAIL_TEMP_IDS = {
            R.id.widget_day_1_detail_temps, R.id.widget_day_2_detail_temps,
            R.id.widget_day_3_detail_temps, R.id.widget_day_4_detail_temps,
            R.id.widget_day_5_detail_temps
    };

    private static final int DETAIL_POINTS = 4;
    private static final int DETAIL_ICON_SIZE = 64;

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
                weatherDrawable(prefs.getInt("weather_code", 0)));
    }

    private static void renderHours(RemoteViews views, SharedPreferences prefs) {
        List<String> times = WeatherStore.strings(prefs, "hourly_times");
        List<Double> temperatures = WeatherStore.doubles(prefs, "hourly_temperatures");
        List<Integer> codes = WeatherStore.integers(prefs, "hourly_codes");
        int available = Math.min(times.size(), Math.min(temperatures.size(), codes.size()));
        int first = firstCurrentHour(times, prefs.getString("current_time", ""), available);

        for (int slot = 0; slot < 5; slot++) {
            int index = first + slot;
            if (index < available) {
                views.setTextViewText(HOUR_TIME_IDS[slot], clock(times.get(index)));
                views.setImageViewResource(HOUR_ICON_IDS[slot], weatherDrawable(codes.get(index)));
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
        List<String> hours = WeatherStore.strings(prefs, "hourly_times");
        List<Double> hourTemps = WeatherStore.doubles(prefs, "hourly_temperatures");
        List<Integer> hourCodes = WeatherStore.integers(prefs, "hourly_codes");
        int dayCount = Math.min(dates.size(), Math.min(maxima.size(),
                Math.min(minima.size(), dayCodes.size())));

        for (int day = 0; day < 5; day++) {
            if (day < dayCount) {
                String date = dates.get(day);
                views.setTextViewText(DAY_NAME_IDS[day], dayName(date, day));
                views.setImageViewResource(DAY_ICON_IDS[day], weatherDrawable(dayCodes.get(day)));
                views.setTextViewText(DAY_RANGE_IDS[day], String.format(Locale.GERMANY,
                        "↑ %.0f°   ↓ %.0f°", maxima.get(day), minima.get(day)));
                DetailForecast detail = detailForecast(date, hours, hourTemps, hourCodes);
                views.setImageViewBitmap(DAY_DETAIL_ICON_IDS[day],
                        detailIconStrip(context, detail.codes));
                views.setContentDescription(DAY_DETAIL_ICON_IDS[day], detail.description);
                views.setTextViewText(DAY_DETAIL_TEMP_IDS[day], detail.temperatures);
            } else {
                views.setTextViewText(DAY_NAME_IDS[day], "–");
                views.setImageViewResource(DAY_ICON_IDS[day], R.drawable.weather_cloudy);
                views.setTextViewText(DAY_RANGE_IDS[day], "↑ --°   ↓ --°");
                views.setImageViewBitmap(DAY_DETAIL_ICON_IDS[day],
                        detailIconStrip(context, new int[] {-1, -1, -1, -1}));
                views.setContentDescription(DAY_DETAIL_ICON_IDS[day], "Keine Wetterdaten");
                views.setTextViewText(DAY_DETAIL_TEMP_IDS[day], defaultDetailTemperatures());
            }
        }
    }

    private static DetailForecast detailForecast(String date, List<String> times,
                                                 List<Double> temperatures, List<Integer> codes) {
        int count = Math.min(times.size(), Math.min(temperatures.size(), codes.size()));
        String[] search = {date + "T06:00", date + "T12:00", date + "T18:00",
                nextDate(date) + "T00:00"};
        int[] detailCodes = {-1, -1, -1, -1};
        StringBuilder temps = new StringBuilder();
        StringBuilder description = new StringBuilder();
        for (int point = 0; point < search.length; point++) {
            if (point > 0) {
                temps.append("  ·  ");
                description.append(", ");
            }
            int index = indexOf(times, search[point], count);
            detailCodes[point] = index >= 0 ? codes.get(index) : -1;
            temps.append(index >= 0 ? compactTemperature(temperatures.get(index)) : "--°");
            description.append(index >= 0 ? WeatherText.description(codes.get(index)) : "keine Daten");
        }
        return new DetailForecast(detailCodes, temps.toString(), description.toString());
    }

    private static Bitmap detailIconStrip(Context context, int[] codes) {
        Bitmap strip = Bitmap.createBitmap(DETAIL_ICON_SIZE * DETAIL_POINTS,
                DETAIL_ICON_SIZE, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(strip);
        for (int point = 0; point < DETAIL_POINTS; point++) {
            if (point >= codes.length || codes[point] < 0) continue;
            Bitmap source = BitmapFactory.decodeResource(context.getResources(),
                    weatherDrawable(codes[point]));
            if (source == null) continue;
            int left = point * DETAIL_ICON_SIZE;
            Rect target = new Rect(left, 0, left + DETAIL_ICON_SIZE, DETAIL_ICON_SIZE);
            canvas.drawBitmap(source, null, target, null);
            source.recycle();
        }
        strip.setDensity(context.getResources().getDisplayMetrics().densityDpi);
        return strip;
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

    private static String defaultDetailTemperatures() {
        return "--°  ·  --°  ·  --°  ·  --°";
    }

    private static final class DetailForecast {
        final int[] codes;
        final String temperatures;
        final String description;

        DetailForecast(int[] codes, String temperatures, String description) {
            this.codes = codes;
            this.temperatures = temperatures;
            this.description = description;
        }
    }

    private static int weatherDrawable(int code) {
        if (code == 0) return R.drawable.weather_clear;
        if (code <= 2) return R.drawable.weather_partly_cloudy;
        if (code == 3) return R.drawable.weather_cloudy;
        if (code == 45 || code == 48) return R.drawable.weather_fog;
        if (code >= 51 && code <= 67) return R.drawable.weather_rain;
        if (code >= 71 && code <= 77) return R.drawable.weather_snow;
        if (code >= 80 && code <= 82) return R.drawable.weather_showers;
        if (code >= 85 && code <= 86) return R.drawable.weather_snow;
        if (code >= 95) return R.drawable.weather_thunder;
        return R.drawable.weather_cloudy;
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
