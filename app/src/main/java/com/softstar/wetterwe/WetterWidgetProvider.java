package com.softstar.wetterwe;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.BroadcastReceiver.PendingResult;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.widget.RemoteViews;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public final class WetterWidgetProvider extends AppWidgetProvider {
    private static final int[] HOUR_TIME_IDS = {
            R.id.widget_hour_1_time, R.id.widget_hour_2_time, R.id.widget_hour_3_time,
            R.id.widget_hour_4_time, R.id.widget_hour_5_time, R.id.widget_hour_6_time
    };
    private static final int[] HOUR_ICON_IDS = {
            R.id.widget_hour_1_icon, R.id.widget_hour_2_icon, R.id.widget_hour_3_icon,
            R.id.widget_hour_4_icon, R.id.widget_hour_5_icon, R.id.widget_hour_6_icon
    };
    private static final int[] HOUR_TEMP_IDS = {
            R.id.widget_hour_1_temp, R.id.widget_hour_2_temp, R.id.widget_hour_3_temp,
            R.id.widget_hour_4_temp, R.id.widget_hour_5_temp, R.id.widget_hour_6_temp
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
                        storedDouble(prefs, "current_rain_hourly"),
                        storedDouble(prefs, "current_snowfall_hourly")));
    }

    private static void renderHours(RemoteViews views, SharedPreferences prefs) {
        List<String> times = WeatherStore.strings(prefs, "hourly_times");
        List<String> temperatureLabels = WeatherStore.strings(
                prefs, "widget_hourly_temperature_labels");
        List<Double> temperatures = WeatherStore.doubles(prefs, "hourly_temperatures");
        List<Integer> codes = WeatherStore.integers(prefs, "hourly_codes");
        List<Double> rain = WeatherStore.doubles(prefs, "hourly_rain");
        List<Double> snowfall = WeatherStore.doubles(prefs, "hourly_snowfall");
        int available = Math.min(times.size(), codes.size());
        int first = firstCurrentHour(times, prefs.getString("current_time", ""), available);

        for (int slot = 0; slot < HOUR_TIME_IDS.length; slot++) {
            int index = first + slot;
            if (index < available) {
                views.setTextViewText(HOUR_TIME_IDS[slot], clock(times.get(index)));
                views.setImageViewResource(HOUR_ICON_IDS[slot], WeatherIconMapper.drawable(
                        codes.get(index), valueAt(rain, index), valueAt(snowfall, index)));
                views.setTextViewText(HOUR_TEMP_IDS[slot], WidgetTemperatureFormatter.labelAt(
                        temperatureLabels, temperatures, index));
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
        List<Double> hourRain = WeatherStore.doubles(prefs, "hourly_rain");
        List<Double> hourSnowfall = WeatherStore.doubles(prefs, "hourly_snowfall");
        int dayCount = Math.min(dates.size(), Math.min(maxima.size(),
                Math.min(minima.size(), dayCodes.size())));

        for (int day = 0; day < 5; day++) {
            if (day < dayCount) {
                String date = dates.get(day);
                views.setTextViewText(DAY_NAME_IDS[day], dayName(date, day));
                views.setImageViewResource(DAY_ICON_IDS[day], WeatherIconMapper.drawable(
                        dayCodes.get(day), maximumForDate(date, hours, hourRain),
                        maximumForDate(date, hours, hourSnowfall)));
                views.setTextViewText(DAY_RANGE_IDS[day], String.format(Locale.GERMANY,
                        "↑ %.0f°   ↓ %.0f°", maxima.get(day), minima.get(day)));
                views.setImageViewBitmap(DAY_DETAIL_IDS[day],
                        detailBitmap(context, date, hours, hourTemps, hourCodes,
                                hourRain, hourSnowfall));
            } else {
                views.setTextViewText(DAY_NAME_IDS[day], "–");
                views.setImageViewResource(DAY_ICON_IDS[day], R.drawable.weather_cloudy);
                views.setTextViewText(DAY_RANGE_IDS[day], "↑ --°   ↓ --°");
                views.setImageViewBitmap(DAY_DETAIL_IDS[day],
                        detailBitmap(context, "", hours, hourTemps, hourCodes,
                                hourRain, hourSnowfall));
            }
        }
    }

    private static Bitmap detailBitmap(Context context, String date, List<String> times,
                                       List<Double> temperatures, List<Integer> codes,
                                       List<Double> rain, List<Double> snowfall) {
        int count = Math.min(times.size(), Math.min(temperatures.size(), codes.size()));
        String[] labels = {"06", "12", "18", "00"};
        String[] search = {date + "T06:00", date + "T12:00", date + "T18:00",
                nextDate(date) + "T00:00"};
        Double[] detailTemperatures = new Double[4];
        Integer[] detailCodes = new Integer[4];
        Double[] detailRain = new Double[4];
        Double[] detailSnowfall = new Double[4];
        for (int point = 0; point < search.length; point++) {
            int index = indexOf(times, search[point], count);
            if (index >= 0) {
                detailTemperatures[point] = temperatures.get(index);
                detailCodes[point] = codes.get(index);
                detailRain[point] = valueAt(rain, index);
                detailSnowfall[point] = valueAt(snowfall, index);
            }
        }
        return DailyDetailRenderer.render(context, labels, detailTemperatures,
                detailCodes, detailRain, detailSnowfall);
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

    private static double maximumForDate(String date, List<String> times, List<Double> values) {
        double maximum = 0.0;
        int count = Math.min(times.size(), values.size());
        String prefix = date + "T";
        for (int i = 0; i < count; i++) {
            if (times.get(i).startsWith(prefix)) maximum = Math.max(maximum, values.get(i));
        }
        return maximum;
    }

    private static double valueAt(List<Double> values, int index) {
        return index >= 0 && index < values.size() ? values.get(index) : 0.0;
    }

    private static double storedDouble(SharedPreferences prefs, String key) {
        try {
            return Double.parseDouble(prefs.getString(key, "0"));
        } catch (NumberFormatException ignored) {
            return 0.0;
        }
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
