package com.softstar.wetterwe;

import java.util.ArrayList;
import java.util.List;

public final class WeatherData {
    public String city;
    public String country;
    public String timezone;
    public double latitude;
    public double longitude;
    public double currentTemperature;
    public double apparentTemperature;
    public double windSpeed;
    public int currentCode;
    public boolean isDay;
    public String currentTime;
    public final List<Hourly> hourly = new ArrayList<>();
    public final List<Daily> daily = new ArrayList<>();

    public static final class Hourly {
        public String time;
        public double temperature;
        public int code;
        public int precipitationProbability;
    }

    public static final class Daily {
        public String date;
        public double high;
        public double low;
        public int code;
        public int precipitationProbability;
        public String sunrise;
        public String sunset;
    }
}
