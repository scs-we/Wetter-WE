package com.softstar.wetterwe;

/** Maps Open-Meteo weather and precipitation data to one consistent icon family. */
final class WeatherIconMapper {
    private WeatherIconMapper() {}

    static int drawable(int weatherCode, double rainRate, double snowfallRate) {
        // Preserve the existing thunderstorm symbol instead of hiding its lightning.
        if (weatherCode >= 95) return R.drawable.weather_thunder;

        if (isSnow(weatherCode)) {
            return snowDrawable(PrecipitationIntensity.snow(snowfallRate, weatherCode));
        }
        if (isRain(weatherCode)) {
            return rainDrawable(PrecipitationIntensity.rain(rainRate, weatherCode));
        }
        // Amounts are also considered when a model reports precipitation just
        // outside the nominal weather-code interval.
        if (snowfallRate > 0.0) {
            return snowDrawable(PrecipitationIntensity.snow(snowfallRate, weatherCode));
        }
        if (rainRate > 0.0) {
            return rainDrawable(PrecipitationIntensity.rain(rainRate, weatherCode));
        }

        if (weatherCode == 0) return R.drawable.weather_clear;
        if (weatherCode <= 2) return R.drawable.weather_partly_cloudy;
        if (weatherCode == 3) return R.drawable.weather_cloudy;
        if (weatherCode == 45 || weatherCode == 48) return R.drawable.weather_fog;
        return R.drawable.weather_cloudy;
    }

    static boolean isRain(int code) {
        return (code >= 51 && code <= 67) || (code >= 80 && code <= 82);
    }

    static boolean isSnow(int code) {
        return (code >= 71 && code <= 77) || (code >= 85 && code <= 86);
    }

    private static int rainDrawable(int level) {
        if (level == PrecipitationIntensity.HEAVY) return R.drawable.weather_rain_heavy;
        if (level == PrecipitationIntensity.MODERATE) return R.drawable.weather_rain_moderate;
        return R.drawable.weather_rain_light;
    }

    private static int snowDrawable(int level) {
        if (level == PrecipitationIntensity.HEAVY) return R.drawable.weather_snow_heavy;
        if (level == PrecipitationIntensity.MODERATE) return R.drawable.weather_snow_moderate;
        return R.drawable.weather_snow_light;
    }
}