package com.softstar.wetterwe;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

final class WeatherStore {
    private static final String PREFS = "weather";
    private static final String SEPARATOR = "\u001e";

    private WeatherStore() {}

    static void save(Context context, WeatherData data) {
        SharedPreferences.Editor editor = preferences(context).edit();
        editor.putString("city", data.city)
                .putLong("latitude", Double.doubleToRawLongBits(data.latitude))
                .putLong("longitude", Double.doubleToRawLongBits(data.longitude))
                .putString("current_time", safe(data.currentTime))
                .putString("temperature", WeatherText.temperature(data.temperature))
                .putString("apparent_temperature", decimal(data.apparentTemperature))
                .putString("wind_speed", decimal(data.windSpeed))
                .putInt("weather_code", data.weatherCode)
                .putString("description", WeatherText.description(data.weatherCode))
                .putString("icon", WeatherText.icon(data.weatherCode))
                .putString("updated", WeatherText.updatedNow())
                .putString("hourly_times", joinStrings(data.hourlyTimes))
                .putString("hourly_temperatures", joinDoubles(data.hourlyTemperatures))
                .putString("hourly_codes", joinIntegers(data.hourlyCodes))
                .putString("daily_dates", joinStrings(data.dailyDates))
                .putString("daily_max", joinDoubles(data.dailyMax))
                .putString("daily_min", joinDoubles(data.dailyMin))
                .putString("daily_codes", joinIntegers(data.dailyCodes));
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

    static List<String> strings(SharedPreferences prefs, String key) {
        List<String> values = new ArrayList<>();
        String encoded = prefs.getString(key, "");
        if (encoded == null || encoded.isEmpty()) return values;
        String[] parts = encoded.split(SEPARATOR, -1);
        for (String part : parts) values.add(part);
        return values;
    }

    static List<Double> doubles(SharedPreferences prefs, String key) {
        List<Double> values = new ArrayList<>();
        for (String part : strings(prefs, key)) {
            try {
                values.add(Double.parseDouble(part));
            } catch (NumberFormatException ignored) {
                values.add(Double.NaN);
            }
        }
        return values;
    }

    static List<Integer> integers(SharedPreferences prefs, String key) {
        List<Integer> values = new ArrayList<>();
        for (String part : strings(prefs, key)) {
            try {
                values.add(Integer.parseInt(part));
            } catch (NumberFormatException ignored) {
                values.add(-1);
            }
        }
        return values;
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    private static String decimal(double value) {
        return Double.toString(value);
    }

    private static String joinStrings(List<String> values) {
        StringBuilder result = new StringBuilder();
        for (String value : values) {
            if (result.length() > 0) result.append(SEPARATOR);
            result.append(safe(value).replace(SEPARATOR, ""));
        }
        return result.toString();
    }

    private static String joinDoubles(List<Double> values) {
        StringBuilder result = new StringBuilder();
        for (double value : values) {
            if (result.length() > 0) result.append(SEPARATOR);
            result.append(value);
        }
        return result.toString();
    }

    private static String joinIntegers(List<Integer> values) {
        StringBuilder result = new StringBuilder();
        for (int value : values) {
            if (result.length() > 0) result.append(SEPARATOR);
            result.append(value);
        }
        return result.toString();
    }
}
