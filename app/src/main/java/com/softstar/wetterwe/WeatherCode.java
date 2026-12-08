package com.softstar.wetterwe;

public final class WeatherCode {
    private WeatherCode() { }

    public static String description(int code) {
        if (code == 0) return "Klarer Himmel";
        if (code == 1) return "Überwiegend klar";
        if (code == 2) return "Teilweise bewölkt";
        if (code == 3) return "Bedeckt";
        if (code == 45 || code == 48) return "Nebel";
        if (code == 51 || code == 53 || code == 55) return "Nieselregen";
        if (code == 56 || code == 57) return "Gefrierender Nieselregen";
        if (code == 61 || code == 63 || code == 65) return "Regen";
        if (code == 66 || code == 67) return "Gefrierender Regen";
        if (code == 71 || code == 73 || code == 75 || code == 77) return "Schnee";
        if (code == 80 || code == 81 || code == 82) return "Regenschauer";
        if (code == 85 || code == 86) return "Schneeschauer";
        if (code == 95) return "Gewitter";
        if (code == 96 || code == 99) return "Gewitter mit Hagel";
        return "Unbekannte Wetterlage";
    }

    public static String icon(int code, boolean isDay) {
        if (code == 0) return isDay ? "☀" : "☾";
        if (code == 1) return isDay ? "🌤" : "☾";
        if (code == 2) return "⛅";
        if (code == 3) return "☁";
        if (code == 45 || code == 48) return "≋";
        if (code >= 51 && code <= 57) return "🌦";
        if ((code >= 61 && code <= 67) || (code >= 80 && code <= 82)) return "🌧";
        if ((code >= 71 && code <= 77) || code == 85 || code == 86) return "❄";
        if (code >= 95) return "⛈";
        return "•";
    }
}
