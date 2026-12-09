package com.softstar.wetterwe;

/** Verifies measured rain/snow intensity maps to the exact 1/2/3-row artwork. */
public final class WeatherIconMapperTest {
    private static int checks;

    private WeatherIconMapperTest() {}

    public static void main(String[] args) {
        expect("rain light", R.drawable.weather_rain_light,
                WeatherIconMapper.drawable(61, 0.1, 0.0));
        expect("rain moderate", R.drawable.weather_rain_moderate,
                WeatherIconMapper.drawable(61, 2.5, 0.0));
        expect("rain heavy", R.drawable.weather_rain_heavy,
                WeatherIconMapper.drawable(61, 7.5, 0.0));
        expect("snow light", R.drawable.weather_snow_light,
                WeatherIconMapper.drawable(71, 0.0, 0.1));
        expect("snow moderate", R.drawable.weather_snow_moderate,
                WeatherIconMapper.drawable(73, 0.0, 0.5));
        expect("snow heavy", R.drawable.weather_snow_heavy,
                WeatherIconMapper.drawable(75, 0.0, 1.5));
        expect("WMO rain fallback", R.drawable.weather_rain_moderate,
                WeatherIconMapper.drawable(63, 0.0, 0.0));
        expect("WMO snow fallback", R.drawable.weather_snow_heavy,
                WeatherIconMapper.drawable(86, 0.0, 0.0));
        expect("snow wins over rain for snow code", R.drawable.weather_snow_light,
                WeatherIconMapper.drawable(71, 4.0, 0.1));
        expect("thunder keeps lightning", R.drawable.weather_thunder,
                WeatherIconMapper.drawable(95, 9.0, 0.0));
        System.out.println(checks + "/" + checks + " weather icon mapping checks passed.");
    }

    private static void expect(String label, int expected, int actual) {
        checks++;
        if (expected != actual) {
            throw new AssertionError(label + ": expected " + expected + ", got " + actual);
        }
    }
}
