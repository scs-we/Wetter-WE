package com.softstar.wetterwe;

import android.content.Context;
import android.content.SharedPreferences;

final class WeatherStore {
    private static final String PREFS = "weather";
    private static final String HOURLY_COUNT = "hourly_count";
    private static final String DAILY_COUNT = "daily_count";
    private static final int MAX_HOURLY_ITEMS = 24;
    private static final int MAX_DAILY_ITEMS = 5;

    private WeatherStore() {}

    static void save(Context context, WeatherData data) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putString("city", data.city)
                .putLong("latitude", Double.doubleToRawLongBits(data.latitude))
                .putLong("longitude", Double.doubleToRawLongBits(data.longitude))
                .putString("temperature", WeatherText.temperature(data.temperature))
                .putString("description", WeatherText.description(data.weatherCode))
                .putString("icon", WeatherText.icon(data.weatherCode))
                .putString("updated", WeatherText.updatedNow());

        int hourlyCount = Math.min(MAX_HOURLY_ITEMS, Math.min(data.hourlyTimes.size(),
                Math.min(data.hourlyTemperatures.size(), data.hourlyCodes.size())));
        editor.putInt(HOURLY_COUNT, hourlyCount);
        for (int i = 0; i < hourlyCount; i++) {
            editor.putString(hourlyKey("time", i), data.hourlyTimes.get(i));
            editor.putLong(hourlyKey("temperature", i),
                    Double.doubleToRawLongBits(data.hourlyTemperatures.get(i)));
            editor.putInt(hourlyKey("code", i), data.hourlyCodes.get(i));
        }

        int dailyCount = Math.min(MAX_DAILY_ITEMS, Math.min(data.dailyDates.size(),
                Math.min(data.dailyMax.size(), Math.min(data.dailyMin.size(), data.dailyCodes.size()))));
        editor.putInt(DAILY_COUNT, dailyCount);
        for (int i = 0; i < dailyCount; i++) {
            editor.putString(dailyKey("date", i), data.dailyDates.get(i));
            editor.putLong(dailyKey("max", i), Double.doubleToRawLongBits(data.dailyMax.get(i)));
            editor.putLong(dailyKey("min", i), Double.doubleToRawLongBits(data.dailyMin.get(i)));
            editor.putInt(dailyKey("code", i), data.dailyCodes.get(i));
        }
        editor.apply();
    }

    static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static boolean hasLocation(SharedPreferences prefs) {
        return prefs.contains("latitude") && prefs.contains("longitude");
    }

    static double latitude(SharedPreferences prefs) {
        return Double.longBitsToDouble(prefs.getLong("latitude", Double.doubleToRawLongBits(48.137154)));
    }

    static double longitude(SharedPreferences prefs) {
        return Double.longBitsToDouble(prefs.getLong("longitude", Double.doubleToRawLongBits(11.576124)));
    }

    static int hourlyCount(SharedPreferences prefs) {
        return Math.min(MAX_HOURLY_ITEMS, Math.max(0, prefs.getInt(HOURLY_COUNT, 0)));
    }

    static String hourlyTime(SharedPreferences prefs, int index) {
        return prefs.getString(hourlyKey("time", index), "");
    }

    static double hourlyTemperature(SharedPreferences prefs, int index) {
        return Double.longBitsToDouble(prefs.getLong(hourlyKey("temperature", index),
                Double.doubleToRawLongBits(0.0)));
    }

    static int hourlyCode(SharedPreferences prefs, int index) {
        return prefs.getInt(hourlyKey("code", index), -1);
    }

    static int dailyCount(SharedPreferences prefs) {
        return Math.min(MAX_DAILY_ITEMS, Math.max(0, prefs.getInt(DAILY_COUNT, 0)));
    }

    static String dailyDate(SharedPreferences prefs, int index) {
        return prefs.getString(dailyKey("date", index), "");
    }

    static double dailyMaximum(SharedPreferences prefs, int index) {
        return Double.longBitsToDouble(prefs.getLong(dailyKey("max", index),
                Double.doubleToRawLongBits(0.0)));
    }

    static double dailyMinimum(SharedPreferences prefs, int index) {
        return Double.longBitsToDouble(prefs.getLong(dailyKey("min", index),
                Double.doubleToRawLongBits(0.0)));
    }

    static int dailyCode(SharedPreferences prefs, int index) {
        return prefs.getInt(dailyKey("code", index), -1);
    }

    private static String hourlyKey(String field, int index) {
        return "hourly_" + field + "_" + index;
    }

    private static String dailyKey(String field, int index) {
        return "daily_" + field + "_" + index;
    }
}
