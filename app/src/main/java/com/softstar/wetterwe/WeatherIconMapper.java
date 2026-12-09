package com.softstar.wetterwe;

/** Maps WMO weather data and measured precipitation to the matching artwork. */
final class WeatherIconMapper {
    private WeatherIconMapper() {}

    static int drawable(int code, double rainMillimetresPerHour, double snowCentimetresPerHour) {
        // A thunderstorm must keep its lightning, even if rain is also reported.
        if (code >= 95) return R.drawable.weather_thunder;

        int snowRows = PrecipitationIntensity.snowRows(snowCentimetresPerHour, code);
        if (snowRows != PrecipitationIntensity.NONE || PrecipitationIntensity.isSnowCode(code)) {
            return snowDrawable(snowRows == PrecipitationIntensity.NONE
                    ? PrecipitationIntensity.LIGHT : snowRows);
        }

        int rainRows = PrecipitationIntensity.rainRows(rainMillimetresPerHour, code);
        if (rainRows != PrecipitationIntensity.NONE || PrecipitationIntensity.isRainCode(code)) {
            return rainDrawable(rainRows == PrecipitationIntensity.NONE
                    ? PrecipitationIntensity.LIGHT : rainRows);
        }

        if (code == 0) return R.drawable.weather_clear;
        if (code <= 2) return R.drawable.weather_partly_cloudy;
        if (code == 3) return R.drawable.weather_cloudy;
        if (code == 45 || code == 48) return R.drawable.weather_fog;
        return R.drawable.weather_cloudy;
    }

    private static int rainDrawable(int rows) {
        if (rows >= PrecipitationIntensity.HEAVY) return R.drawable.weather_rain_heavy;
        if (rows == PrecipitationIntensity.MODERATE) return R.drawable.weather_rain_moderate;
        return R.drawable.weather_rain_light;
    }

    private static int snowDrawable(int rows) {
        if (rows >= PrecipitationIntensity.HEAVY) return R.drawable.weather_snow_heavy;
        if (rows == PrecipitationIntensity.MODERATE) return R.drawable.weather_snow_moderate;
        return R.drawable.weather_snow_light;
    }
}
