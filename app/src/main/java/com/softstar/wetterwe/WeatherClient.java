package com.softstar.wetterwe;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

final class WeatherClient {
    private static final int CONNECT_TIMEOUT_MS = 12000;
    private static final int READ_TIMEOUT_MS = 15000;

    private WeatherClient() {}

    static WeatherData loadForCity(String query) throws Exception {
        String cityQuery = query == null ? "" : query.trim();
        if (cityQuery.length() < 2) {
            throw new IllegalArgumentException("Bitte mindestens zwei Zeichen für den Ort eingeben.");
        }
        String geocodeUrl = "https://geocoding-api.open-meteo.com/v1/search?count=1&language=de&format=json&name="
                + URLEncoder.encode(cityQuery, StandardCharsets.UTF_8.name());
        JSONObject geocode = new JSONObject(get(geocodeUrl));
        JSONArray results = geocode.optJSONArray("results");
        if (results == null || results.length() == 0) {
            throw new IllegalArgumentException("Ort nicht gefunden.");
        }
        JSONObject place = results.getJSONObject(0);
        String city = place.getString("name");
        String country = place.optString("country", "");
        if (!country.isEmpty()) city += ", " + country;
        return loadForCoordinates(city, place.getDouble("latitude"), place.getDouble("longitude"));
    }

    static WeatherData loadForCoordinates(String city, double latitude, double longitude) throws Exception {
        String forecastUrl = "https://api.open-meteo.com/v1/forecast?latitude=" + latitude
                + "&longitude=" + longitude
                + "&current=temperature_2m,apparent_temperature,weather_code,wind_speed_10m,rain,snowfall"
                + "&hourly=temperature_2m,weather_code,rain,snowfall"
                + "&daily=weather_code,temperature_2m_max,temperature_2m_min"
                + "&timezone=auto&forecast_days=6";
        JSONObject root = new JSONObject(get(forecastUrl));
        JSONObject current = root.getJSONObject("current");
        JSONObject hourly = root.getJSONObject("hourly");
        JSONObject daily = root.getJSONObject("daily");

        WeatherData data = new WeatherData();
        data.city = city;
        data.latitude = latitude;
        data.longitude = longitude;
        data.temperature = current.getDouble("temperature_2m");
        data.apparentTemperature = current.getDouble("apparent_temperature");
        data.windSpeed = current.getDouble("wind_speed_10m");
        data.weatherCode = current.getInt("weather_code");
        data.currentTime = current.getString("time");
        // Current values are accumulations for the interval reported by Open-Meteo
        // (normally 15 minutes). Convert them to rates so the same thresholds can
        // be used for current, hourly and daily-max symbols.
        int intervalSeconds = current.optInt("interval", 3600);
        double hourlyFactor = intervalSeconds > 0 ? 3600.0 / intervalSeconds : 1.0;
        data.currentRainRate = nonNegative(current.optDouble("rain", 0.0)) * hourlyFactor;
        data.currentSnowfallRate = nonNegative(current.optDouble("snowfall", 0.0)) * hourlyFactor;

        JSONArray hourlyTimes = hourly.getJSONArray("time");
        JSONArray hourlyTemperatures = hourly.getJSONArray("temperature_2m");
        JSONArray hourlyCodes = hourly.getJSONArray("weather_code");
        JSONArray hourlyRain = hourly.optJSONArray("rain");
        JSONArray hourlySnowfall = hourly.optJSONArray("snowfall");
        int availableHours = Math.min(hourlyTimes.length(), Math.min(hourlyTemperatures.length(), hourlyCodes.length()));
        // Open-Meteo liefert die Stunden ab 00:00 Ortszeit. Sechs komplette Tage
        // bleiben erhalten, damit jede Tageskarte 06/12/18/00 Uhr darstellen kann.
        int endHour = Math.min(144, availableHours);
        for (int i = 0; i < endHour; i++) {
            data.hourlyTimes.add(hourlyTimes.getString(i));
            data.hourlyTemperatures.add(hourlyTemperatures.getDouble(i));
            data.hourlyCodes.add(hourlyCodes.getInt(i));
            data.hourlyRainRates.add(arrayRate(hourlyRain, i));
            data.hourlySnowfallRates.add(arrayRate(hourlySnowfall, i));
        }

        JSONArray dailyDates = daily.getJSONArray("time");
        JSONArray dailyMax = daily.getJSONArray("temperature_2m_max");
        JSONArray dailyMin = daily.getJSONArray("temperature_2m_min");
        JSONArray dailyCodes = daily.getJSONArray("weather_code");
        int dailyCount = Math.min(5, Math.min(dailyDates.length(), Math.min(dailyMax.length(), Math.min(dailyMin.length(), dailyCodes.length()))));
        for (int i = 0; i < dailyCount; i++) {
            data.dailyDates.add(dailyDates.getString(i));
            data.dailyMax.add(dailyMax.getDouble(i));
            data.dailyMin.add(dailyMin.getDouble(i));
            data.dailyCodes.add(dailyCodes.getInt(i));
            data.dailyRainMaxRates.add(maxRateForDate(data, dailyDates.getString(i), false));
            data.dailySnowfallMaxRates.add(maxRateForDate(data, dailyDates.getString(i), true));
        }
        return data;
    }

    private static double arrayRate(JSONArray values, int index) {
        if (values == null || index >= values.length()) return 0.0;
        return nonNegative(values.optDouble(index, 0.0));
    }

    private static double maxRateForDate(WeatherData data, String date, boolean snowfall) {
        List<Double> values = snowfall ? data.hourlySnowfallRates : data.hourlyRainRates;
        int count = Math.min(data.hourlyTimes.size(), values.size());
        double maximum = 0.0;
        String prefix = date + "T";
        for (int i = 0; i < count; i++) {
            if (data.hourlyTimes.get(i).startsWith(prefix)) {
                maximum = Math.max(maximum, values.get(i));
            }
        }
        return maximum;
    }

    private static double nonNegative(double value) {
        return Double.isFinite(value) && value > 0.0 ? value : 0.0;
    }

    private static String get(String address) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
        connection.setReadTimeout(READ_TIMEOUT_MS);
        connection.setRequestProperty("Accept", "application/json");
        connection.setRequestProperty("User-Agent", "Wetter-WE/2.0");
        try {
            int status = connection.getResponseCode();
            InputStream stream = status >= 200 && status < 300
                    ? connection.getInputStream() : connection.getErrorStream();
            if (stream == null) throw new IOException("Serverantwort " + status);
            BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
            StringBuilder body = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) body.append(line);
            if (status < 200 || status >= 300) throw new IOException("Wetterdienst antwortet mit " + status);
            return body.toString();
        } finally {
            connection.disconnect();
        }
    }
}
