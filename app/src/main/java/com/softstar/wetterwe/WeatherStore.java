package com.softstar.wetterwe;

import android.content.Context;
import android.content.SharedPreferences;

final class WeatherStore {
    private static final String PREFS = "weather";
    private WeatherStore() {}

    static void save(Context context, WeatherData data) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putString("city", data.city)
                .putLong("latitude", Double.doubleToRawLongBits(data.latitude))
                .putLong("longitude", Double.doubleToRawLongBits(data.longitude))
                .putString("temperature", WeatherText.temperature(data.temperature))
                .putString("description", WeatherText.description(data.weatherCode))
                .putString("icon", WeatherText.icon(data.weatherCode))
                .putString("updated", WeatherText.updatedNow())
                .apply();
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
}
