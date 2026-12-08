package com.softstar.wetterwe;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.BroadcastReceiver.PendingResult;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.RemoteViews;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class WetterWidgetProvider extends AppWidgetProvider {
    private static final int[] HOURLY_TIME_IDS = {
            R.id.widget_hour_1_time, R.id.widget_hour_2_time, R.id.widget_hour_3_time,
            R.id.widget_hour_4_time, R.id.widget_hour_5_time
    };
    private static final int[] HOURLY_ICON_IDS = {
            R.id.widget_hour_1_icon, R.id.widget_hour_2_icon, R.id.widget_hour_3_icon,
            R.id.widget_hour_4_icon, R.id.widget_hour_5_icon
    };
    private static final int[] HOURLY_TEMPERATURE_IDS = {
            R.id.widget_hour_1_temperature, R.id.widget_hour_2_temperature,
            R.id.widget_hour_3_temperature, R.id.widget_hour_4_temperature,
            R.id.widget_hour_5_temperature
    };
    private static final int[] DAILY_IDS = {
            R.id.widget_day_1, R.id.widget_day_2, R.id.widget_day_3,
            R.id.widget_day_4, R.id.widget_day_5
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
        String city = prefs.getString("city", context.getString(R.string.default_city));
        String temperature = prefs.getString("temperature", context.getString(R.string.test_temperature));
        String description = prefs.getString("description", context.getString(R.string.test_forecast_short));
        String icon = prefs.getString("icon", "☀");
        String updated = prefs.getString("updated", "--:--");

        Intent openApp = new Intent(context, MainActivity.class);
        PendingIntent pending = PendingIntent.getActivity(context, 0, openApp,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        for (int widgetId : appWidgetIds) {
            RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_wetter);
            views.setTextViewText(R.id.widget_city, city);
            views.setTextViewText(R.id.widget_icon, icon);
            views.setTextViewText(R.id.widget_temperature, temperature);
            views.setTextViewText(R.id.widget_description, description);
            views.setTextViewText(R.id.widget_updated, context.getString(R.string.widget_updated, updated));
            bindHourlyForecast(views, prefs);
            bindDailyForecast(views, prefs);
            views.setOnClickPendingIntent(R.id.widget_root, pending);
            manager.updateAppWidget(widgetId, views);
        }
    }

    private static void bindHourlyForecast(RemoteViews views, SharedPreferences prefs) {
        int count = WeatherStore.hourlyCount(prefs);
        for (int slot = 0; slot < HOURLY_TIME_IDS.length; slot++) {
            if (slot < count) {
                views.setTextViewText(HOURLY_TIME_IDS[slot], formatHour(WeatherStore.hourlyTime(prefs, slot)));
                views.setTextViewText(HOURLY_ICON_IDS[slot], WeatherText.icon(WeatherStore.hourlyCode(prefs, slot)));
                views.setTextViewText(HOURLY_TEMPERATURE_IDS[slot],
                        compactTemperature(WeatherStore.hourlyTemperature(prefs, slot)));
            } else {
                views.setTextViewText(HOURLY_TIME_IDS[slot], "--:--");
                views.setTextViewText(HOURLY_ICON_IDS[slot], "·");
                views.setTextViewText(HOURLY_TEMPERATURE_IDS[slot], "--°");
            }
        }
    }

    private static void bindDailyForecast(RemoteViews views, SharedPreferences prefs) {
        int count = WeatherStore.dailyCount(prefs);
        for (int slot = 0; slot < DAILY_IDS.length; slot++) {
            if (slot < count) {
                String label = dayLabel(WeatherStore.dailyDate(prefs, slot), slot);
                String text = String.format(Locale.GERMANY, "%s   %s   %.0f° / %.0f°",
                        label, WeatherText.icon(WeatherStore.dailyCode(prefs, slot)),
                        WeatherStore.dailyMinimum(prefs, slot), WeatherStore.dailyMaximum(prefs, slot));
                views.setTextViewText(DAILY_IDS[slot], text);
            } else {
                views.setTextViewText(DAILY_IDS[slot], contextFreeDayPlaceholder(slot));
            }
        }
    }

    private static String formatHour(String isoDateTime) {
        return isoDateTime != null && isoDateTime.length() >= 16
                ? isoDateTime.substring(11, 16) : "--:--";
    }

    private static String compactTemperature(double value) {
        return String.format(Locale.GERMANY, "%.0f°", value);
    }

    private static String dayLabel(String isoDate, int index) {
        if (index == 0) return "Heute";
        if (index == 1) return "Morgen";
        try {
            Date date = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(isoDate);
            if (date != null) return new SimpleDateFormat("EEE, dd.MM.", Locale.GERMANY).format(date);
        } catch (ParseException ignored) {
            // Fallback below keeps the last saved value visible even if the date is malformed.
        }
        return isoDate == null || isoDate.isEmpty() ? "Tag " + (index + 1) : isoDate;
    }

    private static String contextFreeDayPlaceholder(int index) {
        if (index == 0) return "Heute   ·   --° / --°";
        if (index == 1) return "Morgen   ·   --° / --°";
        return "Tag " + (index + 1) + "   ·   --° / --°";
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
