package com.softstar.wetterwe;

/** Unit-aware precipitation thresholds plus WMO-code fallbacks. */
final class PrecipitationIntensity {
    static final int LIGHT = 1;
    static final int MODERATE = 2;
    static final int HEAVY = 3;

    private PrecipitationIntensity() {}

    /** Rain rate in millimetres per hour. */
    static int rain(double millimetresPerHour, int weatherCode) {
        if (millimetresPerHour > 0.0) {
            if (millimetresPerHour < 2.5) return LIGHT;
            if (millimetresPerHour < 7.5) return MODERATE;
            return HEAVY;
        }
        if (weatherCode == 53 || weatherCode == 63 || weatherCode == 66 || weatherCode == 81) {
            return MODERATE;
        }
        if (weatherCode == 55 || weatherCode == 57 || weatherCode == 65
                || weatherCode == 67 || weatherCode == 82) {
            return HEAVY;
        }
        return LIGHT;
    }

    /** Snowfall rate in centimetres per hour, as supplied by Open-Meteo. */
    static int snow(double centimetresPerHour, int weatherCode) {
        if (centimetresPerHour > 0.0) {
            if (centimetresPerHour < 1.0) return LIGHT;
            if (centimetresPerHour < 3.0) return MODERATE;
            return HEAVY;
        }
        if (weatherCode == 73) return MODERATE;
        if (weatherCode == 75 || weatherCode == 86) return HEAVY;
        return LIGHT;
    }
}