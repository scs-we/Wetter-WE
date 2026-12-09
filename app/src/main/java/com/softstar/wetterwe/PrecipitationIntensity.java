package com.softstar.wetterwe;

/** Pure precipitation classification, kept separate so thresholds are testable. */
final class PrecipitationIntensity {
    static final int NONE = 0;
    static final int LIGHT = 1;
    static final int MODERATE = 2;
    static final int HEAVY = 3;

    private PrecipitationIntensity() {}

    static int rainRows(double millimetresPerHour, int weatherCode) {
        if (millimetresPerHour > 0.0) {
            if (millimetresPerHour >= 7.5) return HEAVY;
            if (millimetresPerHour >= 2.5) return MODERATE;
            return LIGHT;
        }
        if (weatherCode == 55 || weatherCode == 65 || weatherCode == 82) return HEAVY;
        if (weatherCode == 53 || weatherCode == 57 || weatherCode == 63
                || weatherCode == 67 || weatherCode == 81) return MODERATE;
        if ((weatherCode >= 51 && weatherCode <= 67)
                || (weatherCode >= 80 && weatherCode <= 82)) return LIGHT;
        return NONE;
    }

    static int snowRows(double centimetresPerHour, int weatherCode) {
        if (centimetresPerHour > 0.0) {
            if (centimetresPerHour >= 1.5) return HEAVY;
            if (centimetresPerHour >= 0.5) return MODERATE;
            return LIGHT;
        }
        if (weatherCode == 75 || weatherCode == 86) return HEAVY;
        if (weatherCode == 73) return MODERATE;
        if ((weatherCode >= 71 && weatherCode <= 77)
                || (weatherCode >= 85 && weatherCode <= 86)) return LIGHT;
        return NONE;
    }

    static boolean isSnowCode(int weatherCode) {
        return (weatherCode >= 71 && weatherCode <= 77)
                || (weatherCode >= 85 && weatherCode <= 86);
    }

    static boolean isRainCode(int weatherCode) {
        return (weatherCode >= 51 && weatherCode <= 67)
                || (weatherCode >= 80 && weatherCode <= 82);
    }
}
