package com.softstar.wetterwe;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public final class WeatherRepository {
    private static final String GEOCODING_URL = "https://geocoding-api.open-meteo.com/v1/search";
    private static final String FORECAST_URL = "https://api.open-meteo.com/v1/forecast";
    private static final int CONNECT_TIMEOUT_MS = 7_000;
    private static final int READ_TIMEOUT_MS = 8_000;

    private WeatherRepository() { }

    public static Location searchLocation(String query) throws IOException, JSONException {
        String url = GEOCODING_URL
                + "?name=" + URLEncoder.encode(query, StandardCharsets.UTF_8.name())
                + "&count=1&language=de&format=json";
        JSONObject root = new JSONObject(download(url));
        JSONArray results = root.optJSONArray("results");
        if (results == null || results.length() == 0) {
            throw new IOException("Kein passender Ort gefunden.");
        }
        JSONObject first = results.getJSONObject(0);
        Location location = new Location();
        location.name = first.getString("name");
        location.country = first.optString("country", "");
        location.admin1 = first.optString("admin1", "");
        location.latitude = first.getDouble("latitude");
        location.longitude = first.getDouble("longitude");
        location.timezone = first.optString("timezone", "auto");
        return location;
    }

    public static WeatherData loadCity(String query) throws IOException, JSONException {
        Location location = searchLocation(query);
        return loadCoordinates(location);
    }

    public static WeatherData loadCoordinates(Location location) throws IOException, JSONException {
        String url = FORECAST_URL
                + "?latitude=" + location.latitude
                + "&longitude=" + location.longitude
                + "&current=temperature_2m,apparent_temperature,is_day,weather_code,wind_speed_10m"
                + "&hourly=temperature_2m,weather_code,precipitation_probability"
                + "&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max,sunrise,sunset"
                + "&timezone=auto&forecast_days=5";
        JSONObject root = new JSONObject(download(url));
        WeatherData data = new WeatherData();
        data.city = location.name;
        data.country = location.country;
        data.timezone = root.optString("timezone", location.timezone);
        data.latitude = location.latitude;
        data.longitude = location.longitude;

        JSONObject current = root.getJSONObject("current");
        data.currentTemperature = current.getDouble("temperature_2m");
        data.apparentTemperature = current.getDouble("apparent_temperature");
        data.windSpeed = current.getDouble("wind_speed_10m");
        data.currentCode = current.getInt("weather_code");
        data.isDay = current.optInt("is_day", 1) == 1;
        data.currentTime = current.getString("time");

        JSONObject hourly = root.getJSONObject("hourly");
        JSONArray hTimes = hourly.getJSONArray("time");
        JSONArray hTemps = hourly.getJSONArray("temperature_2m");
        JSONArray hCodes = hourly.getJSONArray("weather_code");
        JSONArray hRain = hourly.getJSONArray("precipitation_probability");
        int hourStart = findHourStart(hTimes, data.currentTime);
        int hourEnd = Math.min(hTimes.length(), hourStart + 24);
        for (int i = hourStart; i < hourEnd; i++) {
            WeatherData.Hourly item = new WeatherData.Hourly();
            item.time = hTimes.getString(i);
            item.temperature = hTemps.getDouble(i);
            item.code = hCodes.getInt(i);
            item.precipitationProbability = hRain.isNull(i) ? 0 : hRain.getInt(i);
            data.hourly.add(item);
        }

        JSONObject daily = root.getJSONObject("daily");
        JSONArray dDates = daily.getJSONArray("time");
        JSONArray dHigh = daily.getJSONArray("temperature_2m_max");
        JSONArray dLow = daily.getJSONArray("temperature_2m_min");
        JSONArray dCodes = daily.getJSONArray("weather_code");
        JSONArray dRain = daily.getJSONArray("precipitation_probability_max");
        JSONArray dSunrise = daily.getJSONArray("sunrise");
        JSONArray dSunset = daily.getJSONArray("sunset");
        int days = Math.min(5, dDates.length());
        for (int i = 0; i < days; i++) {
            WeatherData.Daily item = new WeatherData.Daily();
            item.date = dDates.getString(i);
            item.high = dHigh.getDouble(i);
            item.low = dLow.getDouble(i);
            item.code = dCodes.getInt(i);
            item.precipitationProbability = dRain.isNull(i) ? 0 : dRain.getInt(i);
            item.sunrise = dSunrise.getString(i);
            item.sunset = dSunset.getString(i);
            data.daily.add(item);
        }
        return data;
    }

    private static int findHourStart(JSONArray times, String currentTime) throws JSONException {
        for (int i = 0; i < times.length(); i++) {
            if (times.getString(i).compareTo(currentTime) >= 0) return i;
        }
        return 0;
    }

    private static String download(String address) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
        connection.setReadTimeout(READ_TIMEOUT_MS);
        connection.setRequestProperty("Accept", "application/json");
        connection.setRequestProperty("User-Agent", "Wetter-WE/1.1 Android");
        try {
            int code = connection.getResponseCode();
            InputStream stream = code >= 200 && code < 300
                    ? connection.getInputStream() : connection.getErrorStream();
            String body = readFully(stream);
            if (code < 200 || code >= 300) {
                throw new IOException("Wetterdienst antwortet mit HTTP " + code + ".");
            }
            return body;
        } finally {
            connection.disconnect();
        }
    }

    private static String readFully(InputStream stream) throws IOException {
        if (stream == null) return "";
        StringBuilder result = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) result.append(line);
        }
        return result.toString();
    }

    public static final class Location {
        public String name;
        public String country;
        public String admin1;
        public String timezone;
        public double latitude;
        public double longitude;
    }
}
