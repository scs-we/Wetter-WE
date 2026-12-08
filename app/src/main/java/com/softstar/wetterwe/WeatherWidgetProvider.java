package com.softstar.wetterwe;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.RemoteViews;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class WeatherWidgetProvider extends AppWidgetProvider {
    public static final String ACTION_REFRESH = "com.softstar.wetterwe.REFRESH_WIDGET";
    private static final String CACHE_TEMP = "widget_temperature";
    private static final String CACHE_CODE = "widget_code";
    private static final String CACHE_IS_DAY = "widget_is_day";
    private static final String CACHE_UPDATED = "widget_updated";
    private static final String CACHE_DAY_PREFIX = "widget_day_";

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] appWidgetIds) {
        super.onUpdate(context, manager, appWidgetIds);
        refreshAsync(context, manager, appWidgetIds, goAsync());
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (ACTION_REFRESH.equals(intent.getAction())) {
            AppWidgetManager manager = AppWidgetManager.getInstance(context);
            int[] ids = manager.getAppWidgetIds(new ComponentName(context, WeatherWidgetProvider.class));
            refreshAsync(context, manager, ids, goAsync());
        }
    }

    public static void refreshAll(Context context) {
        Intent intent = new Intent(context, WeatherWidgetProvider.class);
        intent.setAction(ACTION_REFRESH);
        context.sendBroadcast(intent);
    }

    private void refreshAsync(Context context, AppWidgetManager manager, int[] ids, PendingResult result) {
        Context appContext = context.getApplicationContext();
        showLoading(appContext, manager, ids);
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            try {
                SharedPreferences prefs = appContext.getSharedPreferences(MainActivity.PREFS, Context.MODE_PRIVATE);
                String city = prefs.getString(MainActivity.KEY_CITY, MainActivity.DEFAULT_CITY);
                WeatherData data;
                if (prefs.contains(MainActivity.KEY_LAT) && prefs.contains(MainActivity.KEY_LON)) {
                    WeatherRepository.Location location = new WeatherRepository.Location();
                    location.name = city;
                    location.country = prefs.getString(MainActivity.KEY_COUNTRY, "");
                    location.timezone = prefs.getString(MainActivity.KEY_TIMEZONE, "auto");
                    location.latitude = Double.longBitsToDouble(prefs.getLong(MainActivity.KEY_LAT, 0L));
                    location.longitude = Double.longBitsToDouble(prefs.getLong(MainActivity.KEY_LON, 0L));
                    data = WeatherRepository.loadCoordinates(location);
                } else {
                    data = WeatherRepository.loadCity(city);
                    prefs.edit()
                            .putString(MainActivity.KEY_CITY, data.city)
                            .putString(MainActivity.KEY_COUNTRY, data.country)
                            .putString(MainActivity.KEY_TIMEZONE, data.timezone)
                            .putLong(MainActivity.KEY_LAT, Double.doubleToRawLongBits(data.latitude))
                            .putLong(MainActivity.KEY_LON, Double.doubleToRawLongBits(data.longitude))
                            .apply();
                }
                saveCache(appContext, data);
                updateWidgets(appContext, manager, ids, data, false);
            } catch (Exception exception) {
                updateFromCacheOrError(appContext, manager, ids);
            } finally {
                executor.shutdown();
                result.finish();
            }
        });
    }

    private void showLoading(Context context, AppWidgetManager manager, int[] ids) {
        SharedPreferences prefs = context.getSharedPreferences(MainActivity.PREFS, Context.MODE_PRIVATE);
        for (int id : ids) {
            RemoteViews views = baseViews(context);
            views.setTextViewText(R.id.widget_city, prefs.getString(MainActivity.KEY_CITY, MainActivity.DEFAULT_CITY));
            views.setTextViewText(R.id.widget_updated, "Wetter wird aktualisiert …");
            manager.updateAppWidget(id, views);
        }
    }

    private void updateWidgets(Context context, AppWidgetManager manager, int[] ids,
                               WeatherData data, boolean cached) {
        for (int id : ids) {
            RemoteViews views = baseViews(context);
            views.setTextViewText(R.id.widget_city, data.city);
            views.setTextViewText(R.id.widget_icon, WeatherCode.icon(data.currentCode, data.isDay));
            views.setTextViewText(R.id.widget_temperature, number(data.currentTemperature) + "°");
            views.setTextViewText(R.id.widget_description, WeatherCode.description(data.currentCode));
            views.setTextViewText(R.id.widget_updated,
                    (cached ? "Letzter Stand " : "Aktualisiert ") + displayHour(data.currentTime) + " Uhr");
            setDailyViews(views, data);
            manager.updateAppWidget(id, views);
        }
    }

    private RemoteViews baseViews(Context context) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_weather);
        Intent openApp = new Intent(context, MainActivity.class);
        PendingIntent openPending = PendingIntent.getActivity(context, 1, openApp,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.widget_root, openPending);

        Intent refresh = new Intent(context, WeatherWidgetProvider.class);
        refresh.setAction(ACTION_REFRESH);
        PendingIntent refreshPending = PendingIntent.getBroadcast(context, 2, refresh,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.widget_refresh, refreshPending);
        return views;
    }

    private void setDailyViews(RemoteViews views, WeatherData data) {
        int[] viewIds = {R.id.widget_day_1, R.id.widget_day_2, R.id.widget_day_3};
        for (int i = 0; i < viewIds.length; i++) {
            String value = i < data.daily.size() ? compactDay(data.daily.get(i), i) : "–";
            views.setTextViewText(viewIds[i], value);
        }
    }

    private String compactDay(WeatherData.Daily day, int index) {
        String label;
        if (index == 0) label = "Heute";
        else if (index == 1) label = "Morgen";
        else label = LocalDate.parse(day.date).getDayOfWeek()
                    .getDisplayName(TextStyle.SHORT, Locale.GERMAN);
        return label + "  " + WeatherCode.icon(day.code, true) + "  "
                + number(day.high) + "° / " + number(day.low) + "°  ·  ☂ "
                + day.precipitationProbability + "%";
    }

    private void saveCache(Context context, WeatherData data) {
        SharedPreferences.Editor editor = context.getSharedPreferences(MainActivity.PREFS, Context.MODE_PRIVATE).edit()
                .putString(MainActivity.KEY_CITY, data.city)
                .putLong(CACHE_TEMP, Double.doubleToRawLongBits(data.currentTemperature))
                .putInt(CACHE_CODE, data.currentCode)
                .putBoolean(CACHE_IS_DAY, data.isDay)
                .putString(CACHE_UPDATED, data.currentTime);
        for (int i = 0; i < 3; i++) {
            editor.putString(CACHE_DAY_PREFIX + i,
                    i < data.daily.size() ? compactDay(data.daily.get(i), i) : "–");
        }
        editor.apply();
    }

    private void updateFromCacheOrError(Context context, AppWidgetManager manager, int[] ids) {
        SharedPreferences prefs = context.getSharedPreferences(MainActivity.PREFS, Context.MODE_PRIVATE);
        boolean hasCache = prefs.contains(CACHE_TEMP);
        for (int id : ids) {
            RemoteViews views = baseViews(context);
            views.setTextViewText(R.id.widget_city, prefs.getString(MainActivity.KEY_CITY, MainActivity.DEFAULT_CITY));
            if (hasCache) {
                double temperature = Double.longBitsToDouble(prefs.getLong(CACHE_TEMP, 0L));
                int code = prefs.getInt(CACHE_CODE, 0);
                boolean isDay = prefs.getBoolean(CACHE_IS_DAY, true);
                views.setTextViewText(R.id.widget_icon, WeatherCode.icon(code, isDay));
                views.setTextViewText(R.id.widget_temperature, number(temperature) + "°");
                views.setTextViewText(R.id.widget_description, WeatherCode.description(code));
                views.setTextViewText(R.id.widget_updated, "Offline · letzter verfügbarer Stand");
                views.setTextViewText(R.id.widget_day_1, prefs.getString(CACHE_DAY_PREFIX + 0, "–"));
                views.setTextViewText(R.id.widget_day_2, prefs.getString(CACHE_DAY_PREFIX + 1, "–"));
                views.setTextViewText(R.id.widget_day_3, prefs.getString(CACHE_DAY_PREFIX + 2, "–"));
            } else {
                views.setTextViewText(R.id.widget_temperature, "--°");
                views.setTextViewText(R.id.widget_description, "Keine Verbindung");
                views.setTextViewText(R.id.widget_updated, "Zum Wiederholen ↻ tippen");
            }
            manager.updateAppWidget(id, views);
        }
    }

    private static String displayHour(String isoTime) {
        return isoTime != null && isoTime.length() >= 16 ? isoTime.substring(11, 16) : "--:--";
    }

    private static String number(double value) {
        return String.format(Locale.GERMAN, "%.0f", value);
    }
}
