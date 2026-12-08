package com.softstar.wetterwe;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

final class WeatherText {
    private WeatherText() {}

    static String description(int code) {
        if (code == 0) return "Klar";
        if (code <= 3) return "Bewölkt";
        if (code == 45 || code == 48) return "Nebel";
        if (code >= 51 && code <= 57) return "Nieselregen";
        if (code >= 61 && code <= 67) return "Regen";
        if (code >= 71 && code <= 77) return "Schnee";
        if (code >= 80 && code <= 82) return "Regenschauer";
        if (code >= 85 && code <= 86) return "Schneeschauer";
        if (code >= 95) return "Gewitter";
        return "Unbekannt";
    }

    static String icon(int code) {
        if (code == 0) return "☀";
        if (code <= 3) return "☁";
        if (code == 45 || code == 48) return "≋";
        if ((code >= 51 && code <= 67) || (code >= 80 && code <= 82)) return "☂";
        if ((code >= 71 && code <= 77) || (code >= 85 && code <= 86)) return "❄";
        if (code >= 95) return "ϟ";
        return "•";
    }

    static int iconResource(int code) {
        if (code == 0) return R.drawable.ic_weather_sun;
        if (code <= 2) return R.drawable.ic_weather_partly_cloudy;
        if (code == 3) return R.drawable.ic_weather_cloud;
        if (code == 45 || code == 48) return R.drawable.ic_weather_fog;
        if ((code >= 51 && code <= 67) || (code >= 80 && code <= 82)) return R.drawable.ic_weather_rain;
        if ((code >= 71 && code <= 77) || (code >= 85 && code <= 86)) return R.drawable.ic_weather_snow;
        if (code >= 95) return R.drawable.ic_weather_storm;
        return R.drawable.ic_weather_cloud;
    }

    static int backgroundResource(int code) {
        if (code == 0) return R.drawable.bg_widget_clear;
        if (code == 45 || code == 48) return R.drawable.bg_widget_fog;
        if ((code >= 51 && code <= 67) || (code >= 80 && code <= 82)) return R.drawable.bg_widget_rain;
        if ((code >= 71 && code <= 77) || (code >= 85 && code <= 86)) return R.drawable.bg_widget_snow;
        if (code >= 95) return R.drawable.bg_widget_storm;
        return R.drawable.bg_widget_cloud;
    }

    static String temperature(double value) {
        return String.format(Locale.GERMANY, "%.0f °C", value);
    }

    static String updatedNow() {
        return new SimpleDateFormat("HH:mm", Locale.GERMANY).format(new Date());
    }
}
