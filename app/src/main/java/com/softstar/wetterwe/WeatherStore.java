package com.softstar.wetterwe;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class WeatherStore {
    private static final String PREFS = "weather";
    private static final String SEPARATOR = "\u001f";

    private WeatherStore() {}

    static void save(Context context, WeatherData data) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putString("city", data.city)
                .putLong("latitude", Double.doubleToRawLongBits(data.latitude))
                .putLong("longitude", Double.doubleToRawLongBits(data.longitude))
                .putString("temperature", WeatherText.temperature(data.temperature))
                .putString("description", WeatherText.description(data.weatherCode))
                .putInt("weather_code", data.weatherCode)
                .putString("current_rain_rate", Double.toString(data.currentRainRate))
                .putString("current_snowfall_rate", Double.toString(data.currentSnowfallRate))
                .putString("current_time", data.currentTime == null ? "" : data.currentTime)
                .putString("current_details", String.format(Locale.GERMANY,
                        "Gefühlt %.0f °C · Wind %.0f km/h", data.apparentTemperature, data.windSpeed))
                .putString("updated", WeatherText.updatedNow())
                .putString("hourly_times", joinStrings(data.hourlyTimes))
                .putString("hourly_temperatures", joinDoubles(data.hourlyTemperatures))
                .putString("hourly_codes", joinIntegers(data.hourlyCodes))
                .putString("hourly_rain_rates", joinDoubles(data.hourlyRainRates))
                .putString("hourly_snowfall_rates", joinDoubles(data.hourlySnowfallRates))
                .putString("daily_dates", joinStrings(data.dailyDates))
                .putString("daily_max", joinDoubles(data.dailyMax))
                .putString("daily_min", joinDoubles(data.dailyMin))
                .putString("daily_codes", joinIntegers(data.dailyCodes))
                .putString("daily_rain_max_rates", joinDoubles(data.dailyRainMaxRates))
                .putString("daily_snowfall_max_rates", joinDoubles(data.dailySnowfallMaxRates))
                .apply();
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

    static List<String> strings(SharedPreferences prefs, String key) {
        String packed = prefs.getString(key, "");
        List<String> values = new ArrayList<>();
        if (packed == null || packed.isEmpty()) return values;
        String[] parts = packed.split(SEPARATOR, -1);
        for (String part : parts) values.add(part);
        return values;
    }

    static List<Double> doubles(SharedPreferences prefs, String key) {
        List<Double> values = new ArrayList<>();
        for (String part : strings(prefs, key)) {
            try {
                values.add(Double.parseDouble(part));
            } catch (NumberFormatException ignored) {
                values.add(0.0);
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

    static double number(SharedPreferences prefs, String key) {
        String value = prefs.getString(key, "0");
        try {
            return value == null ? 0.0 : Double.parseDouble(value);
        } catch (NumberFormatException ignored) {
            return 0.0;
        }
    }

    private static String joinStrings(List<String> values) {
        StringBuilder result = new StringBuilder();
        for (String value : values) append(result, value == null ? "" : value);
        return result.toString();
    }

    private static String joinDoubles(List<Double> values) {
        StringBuilder result = new StringBuilder();
        for (Double value : values) append(result, Double.toString(value));
        return result.toString();
    }

    private static String joinIntegers(List<Integer> values) {
        StringBuilder result = new StringBuilder();
        for (Integer value : values) append(result, Integer.toString(value));
        return result.toString();
    }

    private static void append(StringBuilder result, String value) {
        if (result.length() > 0) result.append(SEPARATOR);
        result.append(value);
    }
}
