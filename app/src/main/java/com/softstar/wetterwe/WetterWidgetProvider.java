package com.softstar.wetterwe;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.BroadcastReceiver.PendingResult;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.RemoteViews;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public final class WetterWidgetProvider extends AppWidgetProvider {
    private static final Locale GERMAN = Locale.GERMANY;

    private static final int[] HOURLY_TIME_IDS = {
            R.id.hour_1_time, R.id.hour_2_time, R.id.hour_3_time, R.id.hour_4_time, R.id.hour_5_time
    };
    private static final int[] HOURLY_ICON_IDS = {
            R.id.hour_1_icon, R.id.hour_2_icon, R.id.hour_3_icon, R.id.hour_4_icon, R.id.hour_5_icon
    };
    private static final int[] HOURLY_TEMP_IDS = {
            R.id.hour_1_temp, R.id.hour_2_temp, R.id.hour_3_temp, R.id.hour_4_temp, R.id.hour_5_temp
    };
    private static final int[] DAY_NAME_IDS = {
            R.id.day_1_name, R.id.day_2_name, R.id.day_3_name, R.id.day_4_name, R.id.day_5_name
    };
    private static final int[] DAY_ICON_IDS = {
            R.id.day_1_icon, R.id.day_2_icon, R.id.day_3_icon, R.id.day_4_icon, R.id.day_5_icon
    };
    private static final int[] DAY_RANGE_IDS = {
            R.id.day_1_range, R.id.day_2_range, R.id.day_3_range, R.id.day_4_range, R.id.day_5_range
    };
    private static final int[][] DAY_POINT_ICON_IDS = {
            {R.id.day_1_p1_icon, R.id.day_1_p2_icon, R.id.day_1_p3_icon, R.id.day_1_p4_icon},
            {R.id.day_2_p1_icon, R.id.day_2_p2_icon, R.id.day_2_p3_icon, R.id.day_2_p4_icon},
            {R.id.day_3_p1_icon, R.id.day_3_p2_icon, R.id.day_3_p3_icon, R.id.day_3_p4_icon},
            {R.id.day_4_p1_icon, R.id.day_4_p2_icon, R.id.day_4_p3_icon, R.id.day_4_p4_icon},
            {R.id.day_5_p1_icon, R.id.day_5_p2_icon, R.id.day_5_p3_icon, R.id.day_5_p4_icon}
    };
    private static final int[][] DAY_POINT_TEMP_IDS = {
            {R.id.day_1_p1_temp, R.id.day_1_p2_temp, R.id.day_1_p3_temp, R.id.day_1_p4_temp},
            {R.id.day_2_p1_temp, R.id.day_2_p2_temp, R.id.day_2_p3_temp, R.id.day_2_p4_temp},
            {R.id.day_3_p1_temp, R.id.day_3_p2_temp, R.id.day_3_p3_temp, R.id.day_3_p4_temp},
            {R.id.day_4_p1_temp, R.id.day_4_p2_temp, R.id.day_4_p3_temp, R.id.day_4_p4_temp},
            {R.id.day_5_p1_temp, R.id.day_5_p2_temp, R.id.day_5_p3_temp, R.id.day_5_p4_temp}
    };
    private static final int[] POINT_HOURS = {6, 12, 18, 24};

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
        String city = prefs.getString("city", context.getString(R.string.default_city));
        String temperature = prefs.getString("temperature", context.getString(R.string.test_temperature));
        String description = prefs.getString("description", context.getString(R.string.test_forecast_short));
        String updated = prefs.getString("updated", "--:--");
        int currentCode = prefs.getInt("weather_code", 0);
        String apparent = formatStoredNumber(prefs.getString("apparent_temperature", "--"));
        String wind = formatStoredNumber(prefs.getString("wind_speed", "--"));

        List<String> hourlyTimes = WeatherStore.strings(prefs, "hourly_times");
        List<Double> hourlyTemperatures = WeatherStore.doubles(prefs, "hourly_temperatures");
        List<Integer> hourlyCodes = WeatherStore.integers(prefs, "hourly_codes");
        List<String> dailyDates = WeatherStore.strings(prefs, "daily_dates");
        List<Double> dailyMax = WeatherStore.doubles(prefs, "daily_max");
        List<Double> dailyMin = WeatherStore.doubles(prefs, "daily_min");
        List<Integer> dailyCodes = WeatherStore.integers(prefs, "daily_codes");

        Intent openApp = new Intent(context, MainActivity.class);
        PendingIntent pending = PendingIntent.getActivity(context, 0, openApp,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        for (int widgetId : appWidgetIds) {
            RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_wetter);
            views.setInt(R.id.widget_root, "setBackgroundResource", WeatherText.backgroundResource(currentCode));
            views.setTextViewText(R.id.widget_date, DateTimeFormatter.ofPattern("EEEE, d. MMMM", GERMAN).format(LocalDate.now()));
            views.setTextViewText(R.id.widget_city, city);
            views.setTextViewText(R.id.widget_temperature, temperature);
            views.setTextViewText(R.id.widget_forecast, description);
            views.setTextViewText(R.id.widget_details, context.getString(R.string.widget_details, apparent, wind));
            views.setTextViewText(R.id.widget_updated, context.getString(R.string.widget_updated, updated));
            views.setImageViewResource(R.id.widget_icon, WeatherText.iconResource(currentCode));
            bindHourly(views, prefs.getString("current_time", ""), hourlyTimes, hourlyTemperatures, hourlyCodes);
            bindDaily(views, dailyDates, dailyMax, dailyMin, dailyCodes, hourlyTimes, hourlyTemperatures, hourlyCodes);
            views.setOnClickPendingIntent(R.id.widget_root, pending);
            manager.updateAppWidget(widgetId, views);
        }
    }

    private static void bindHourly(RemoteViews views, String currentTime, List<String> times,
                                   List<Double> temperatures, List<Integer> codes) {
        int first = firstCurrentHour(currentTime, times);
        for (int slot = 0; slot < HOURLY_TIME_IDS.length; slot++) {
            int index = first + slot;
            if (hasWeather(index, times, temperatures, codes)) {
                views.setTextViewText(HOURLY_TIME_IDS[slot], clock(times.get(index)));
                views.setImageViewResource(HOURLY_ICON_IDS[slot], WeatherText.iconResource(codes.get(index)));
                views.setTextViewText(HOURLY_TEMP_IDS[slot], compactTemperature(temperatures.get(index)));
            } else {
                views.setTextViewText(HOURLY_TIME_IDS[slot], "--:--");
                views.setImageViewResource(HOURLY_ICON_IDS[slot], R.drawable.ic_weather_cloud);
                views.setTextViewText(HOURLY_TEMP_IDS[slot], "--°");
            }
        }
    }

    private static void bindDaily(RemoteViews views, List<String> dates, List<Double> maximums,
                                  List<Double> minimums, List<Integer> dailyCodes, List<String> hourlyTimes,
                                  List<Double> hourlyTemperatures, List<Integer> hourlyCodes) {
        LocalDate today = LocalDate.now();
        for (int day = 0; day < DAY_NAME_IDS.length; day++) {
            if (day < dates.size() && day < maximums.size() && day < minimums.size() && day < dailyCodes.size()) {
                LocalDate date = parseDate(dates.get(day), today.plusDays(day));
                views.setTextViewText(DAY_NAME_IDS[day], dayLabel(date, today));
                views.setImageViewResource(DAY_ICON_IDS[day], WeatherText.iconResource(dailyCodes.get(day)));
                views.setTextViewText(DAY_RANGE_IDS[day], String.format(GERMAN, "%.0f° / %.0f°", maximums.get(day), minimums.get(day)));
                for (int point = 0; point < POINT_HOURS.length; point++) {
                    String target = targetHour(date, POINT_HOURS[point]);
                    int index = hourlyTimes.indexOf(target);
                    if (hasWeather(index, hourlyTimes, hourlyTemperatures, hourlyCodes)) {
                        views.setImageViewResource(DAY_POINT_ICON_IDS[day][point], WeatherText.iconResource(hourlyCodes.get(index)));
                        views.setTextViewText(DAY_POINT_TEMP_IDS[day][point], compactTemperature(hourlyTemperatures.get(index)));
                    } else {
                        views.setImageViewResource(DAY_POINT_ICON_IDS[day][point], R.drawable.ic_weather_cloud);
                        views.setTextViewText(DAY_POINT_TEMP_IDS[day][point], "--°");
                    }
                }
            } else {
                views.setTextViewText(DAY_NAME_IDS[day], "–");
                views.setImageViewResource(DAY_ICON_IDS[day], R.drawable.ic_weather_cloud);
                views.setTextViewText(DAY_RANGE_IDS[day], "--° / --°");
                for (int point = 0; point < POINT_HOURS.length; point++) {
                    views.setImageViewResource(DAY_POINT_ICON_IDS[day][point], R.drawable.ic_weather_cloud);
                    views.setTextViewText(DAY_POINT_TEMP_IDS[day][point], "--°");
                }
            }
        }
    }

    private static int firstCurrentHour(String currentTime, List<String> times) {
        String current = hourKey(currentTime);
        for (int i = 0; i < times.size(); i++) {
            if (hourKey(times.get(i)).compareTo(current) >= 0) return i;
        }
        return 0;
    }

    private static boolean hasWeather(int index, List<String> times, List<Double> temperatures, List<Integer> codes) {
        return index >= 0 && index < times.size() && index < temperatures.size() && index < codes.size()
                && !Double.isNaN(temperatures.get(index)) && codes.get(index) >= 0;
    }

    private static String hourKey(String value) {
        if (value == null) return "";
        return value.length() >= 13 ? value.substring(0, 13) : value;
    }

    private static String clock(String iso) {
        return iso != null && iso.length() >= 16 ? iso.substring(11, 16) : "--:--";
    }

    private static String compactTemperature(double value) {
        return String.format(GERMAN, "%.0f°", value);
    }

    private static String formatStoredNumber(String value) {
        try {
            return String.format(GERMAN, "%.0f", Double.parseDouble(value));
        } catch (Exception ignored) {
            return "--";
        }
    }

    private static LocalDate parseDate(String value, LocalDate fallback) {
        try {
            return LocalDate.parse(value);
        } catch (Exception ignored) {
            return fallback;
        }
    }

    private static String dayLabel(LocalDate date, LocalDate today) {
        if (date.equals(today)) return "Heute";
        if (date.equals(today.plusDays(1))) return "Morgen";
        return DateTimeFormatter.ofPattern("EEEE", GERMAN).format(date);
    }

    private static String targetHour(LocalDate date, int hour) {
        LocalDate targetDate = hour == 24 ? date.plusDays(1) : date;
        int normalizedHour = hour == 24 ? 0 : hour;
        return String.format(GERMAN, "%sT%02d:00", targetDate, normalizedHour);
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
                // Der zuletzt gespeicherte, funktionierende Stand bleibt sichtbar.
            } finally {
                pendingResult.finish();
            }
        }, "widget-weather-load").start();
    }
}
