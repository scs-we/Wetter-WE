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
    private static final int[] DAY_HIGH_IDS = {
            R.id.widget_day_1_high, R.id.widget_day_2_high, R.id.widget_day_3_high,
            R.id.widget_day_4_high, R.id.widget_day_5_high
    };
    private static final int[] DAY_LOW_IDS = {
            R.id.widget_day_1_low, R.id.widget_day_2_low, R.id.widget_day_3_low,
            R.id.widget_day_4_low, R.id.widget_day_5_low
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
        String details = prefs.getString("details", context.getString(R.string.widget_details_placeholder));
        String updated = prefs.getString("updated", "--:--");

        Intent openApp = new Intent(context, MainActivity.class);
        PendingIntent pending = PendingIntent.getActivity(context, 0, openApp,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        for (int widgetId : appWidgetIds) {
            RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_wetter);
            views.setTextViewText(R.id.widget_city, city);
            views.setImageViewResource(R.id.widget_current_icon,
                    weatherDrawable(WeatherStore.weatherCode(prefs)));
            views.setTextViewText(R.id.widget_temperature, temperature);
            views.setTextViewText(R.id.widget_forecast, description);
            views.setTextViewText(R.id.widget_details, details);
            views.setTextViewText(R.id.widget_updated,
                    context.getString(R.string.widget_updated, updated));
            bindHours(views, prefs);
            bindDays(views, prefs);
            views.setOnClickPendingIntent(R.id.widget_root, pending);
            manager.updateAppWidget(widgetId, views);
        }
    }

    private static void bindHours(RemoteViews views, SharedPreferences prefs) {
        int count = WeatherStore.hourCount(prefs);
        for (int i = 0; i < HOUR_TIME_IDS.length; i++) {
            if (i < count) {
                views.setTextViewText(HOUR_TIME_IDS[i], compactHour(WeatherStore.hourTime(prefs, i)));
                views.setImageViewResource(HOUR_ICON_IDS[i], weatherDrawable(WeatherStore.hourCode(prefs, i)));
                views.setTextViewText(HOUR_TEMP_IDS[i], compactTemperature(
                        WeatherStore.hourTemperature(prefs, i)));
            } else {
                views.setTextViewText(HOUR_TIME_IDS[i], "--:--");
                views.setImageViewResource(HOUR_ICON_IDS[i], R.drawable.weather_partly_cloudy);
                views.setTextViewText(HOUR_TEMP_IDS[i], "--°");
            }
        }
    }

    private static void bindDays(RemoteViews views, SharedPreferences prefs) {
        int count = WeatherStore.dayCount(prefs);
        for (int i = 0; i < DAY_NAME_IDS.length; i++) {
            if (i < count) {
                views.setTextViewText(DAY_NAME_IDS[i], compactDay(WeatherStore.dayDate(prefs, i), i));
                views.setImageViewResource(DAY_ICON_IDS[i], weatherDrawable(WeatherStore.dayCode(prefs, i)));
                views.setTextViewText(DAY_HIGH_IDS[i], compactTemperature(WeatherStore.dayMaximum(prefs, i)));
                views.setTextViewText(DAY_LOW_IDS[i], compactTemperature(WeatherStore.dayMinimum(prefs, i)));
            } else {
                views.setTextViewText(DAY_NAME_IDS[i], "–");
                views.setImageViewResource(DAY_ICON_IDS[i], R.drawable.weather_partly_cloudy);
                views.setTextViewText(DAY_HIGH_IDS[i], "--°");
                views.setTextViewText(DAY_LOW_IDS[i], "--°");
            }
        }
    }

    private static String compactHour(String isoTime) {
        return isoTime != null && isoTime.length() >= 16 ? isoTime.substring(11, 16) : "--:--";
    }

    private static String compactDay(String isoDate, int index) {
        if (index == 0) return "Heute";
        if (index == 1) return "Morgen";
        try {
            Date date = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(isoDate);
            if (date != null) return new SimpleDateFormat("EEEE", Locale.GERMANY).format(date);
        } catch (ParseException ignored) {
            // Ein unübliches Datumsformat wird unten unverändert angezeigt.
        }
        return isoDate == null || isoDate.isEmpty() ? "–" : isoDate;
    }

    private static String compactTemperature(double value) {
        return String.format(Locale.GERMANY, "%.0f°", value);
    }

    private static int weatherDrawable(int code) {
        if (code == 0) return R.drawable.weather_clear;
        if (code == 1 || code == 2) return R.drawable.weather_partly_cloudy;
        if (code == 3) return R.drawable.weather_cloudy;
        if (code == 45 || code == 48) return R.drawable.weather_fog;
        if (code >= 51 && code <= 67) return R.drawable.weather_rain;
        if (code >= 71 && code <= 77) return R.drawable.weather_snow;
        if (code >= 80 && code <= 82) return R.drawable.weather_showers;
        if (code >= 85 && code <= 86) return R.drawable.weather_snow;
        if (code >= 95) return R.drawable.weather_thunder;
        return R.drawable.weather_partly_cloudy;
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
