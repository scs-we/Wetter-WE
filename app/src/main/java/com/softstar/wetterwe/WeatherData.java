package com.softstar.wetterwe;

import java.util.ArrayList;
import java.util.List;

final class WeatherData {
    String city;
    double latitude;
    double longitude;
    double temperature;
    double apparentTemperature;
    double windSpeed;
    double currentRainRate;
    double currentSnowfallRate;
    int weatherCode;
    String currentTime;
    final List<String> hourlyTimes = new ArrayList<>();
    final List<Double> hourlyTemperatures = new ArrayList<>();
    final List<Integer> hourlyCodes = new ArrayList<>();
    final List<Double> hourlyRainRates = new ArrayList<>();
    final List<Double> hourlySnowfallRates = new ArrayList<>();
    final List<String> dailyDates = new ArrayList<>();
    final List<Double> dailyMax = new ArrayList<>();
    final List<Double> dailyMin = new ArrayList<>();
    final List<Integer> dailyCodes = new ArrayList<>();
    final List<Double> dailyRainMaxRates = new ArrayList<>();
    final List<Double> dailySnowfallMaxRates = new ArrayList<>();
}
