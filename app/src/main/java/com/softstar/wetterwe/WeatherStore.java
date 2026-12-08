package com.softstar.wetterwe;

import android.content.Context;
import android.content.SharedPreferences;

final class WeatherStore {
    private static final String PREFS = "weather";
    private static final int WIDGET_HOURS = 5;
    private static final int WIDGET_DAYS = 5;

    private WeatherStore() {}

    static void save(Context context, WeatherData data) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putString("city", data.city)
                .putLong("latitude", Double.doubleToRawLongBits(data.latitude))
                .putLong("longitude", Double.doubleToRawLongBits(data.longitude))
                .putString("temperature", WeatherText.temperature(data.temperature))
                .putString("description", WeatherText.description(data.weatherCode))
                .putString("icon", WeatherText.icon(data.weatherCode))
                .putInt("weather_code", data.weatherCode)
                .putString("details", context.getString(R.string.widget_current_details,
                        data.apparentTemperature, data.windSpeed))
                .putString("updated", WeatherText.updatedNow());

        int hourCount = Math.min(WIDGET_HOURS, Math.min(data.hourlyTimes.size(),
                Math.min(data.hourlyTemperatures.size(), data.hourlyCodes.size())));
        editor.putInt("hour_count", hourCount);
        for (int i = 0; i < hourCount; i++) {
            editor.putString("hour_time_" + i, data.hourlyTimes.get(i));
            editor.putLong("hour_temperature_" + i,
                    Double.doubleToRawLongBits(data.hourlyTemperatures.get(i)));
            editor.putInt("hour_code_" + i, data.hourlyCodes.get(i));
        }

        int dayCount = Math.min(WIDGET_DAYS, Math.min(data.dailyDates.size(),
                Math.min(data.dailyMax.size(), Math.min(data.dailyMin.size(), data.dailyCodes.size()))));
        editor.putInt("day_count", dayCount);
        for (int i = 0; i < dayCount; i++) {
            editor.putString("day_date_" + i, data.dailyDates.get(i));
            editor.putLong("day_max_" + i, Double.doubleToRawLongBits(data.dailyMax.get(i)));
            editor.putLong("day_min_" + i, Double.doubleToRawLongBits(data.dailyMin.get(i)));
            editor.putInt("day_code_" + i, data.dailyCodes.get(i));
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
        return Double.longBitsToDouble(prefs.getLong("latitude",
                Double.doubleToRawLongBits(48.137154)));
    }

    static double longitude(SharedPreferences prefs) {
        return Double.longBitsToDouble(prefs.getLong("longitude",
                Double.doubleToRawLongBits(11.576124)));
    }

    static int weatherCode(SharedPreferences prefs) {
        return prefs.getInt("weather_code", 0);
    }

    static int hourCount(SharedPreferences prefs) {
        return Math.min(WIDGET_HOURS, prefs.getInt("hour_count", 0));
    }

    static String hourTime(SharedPreferences prefs, int index) {
        return prefs.getString("hour_time_" + index, "");
    }

    static double hourTemperature(SharedPreferences prefs, int index) {
        return Double.longBitsToDouble(prefs.getLong("hour_temperature_" + index,
                Double.doubleToRawLongBits(0)));
    }

    static int hourCode(SharedPreferences prefs, int index) {
        return prefs.getInt("hour_code_" + index, 0);
    }

    static int dayCount(SharedPreferences prefs) {
        return Math.min(WIDGET_DAYS, prefs.getInt("day_count", 0));
    }

    static String dayDate(SharedPreferences prefs, int index) {
        return prefs.getString("day_date_" + index, "");
    }

    static double dayMaximum(SharedPreferences prefs, int index) {
        return Double.longBitsToDouble(prefs.getLong("day_max_" + index,
                Double.doubleToRawLongBits(0)));
    }

    static double dayMinimum(SharedPreferences prefs, int index) {
        return Double.longBitsToDouble(prefs.getLong("day_min_" + index,
                Double.doubleToRawLongBits(0)));
    }

    static int dayCode(SharedPreferences prefs, int index) {
        return prefs.getInt("day_code_" + index, 0);
    }
}
