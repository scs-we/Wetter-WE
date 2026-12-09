package com.softstar.wetterwe;

public final class PrecipitationIntensityTest {
    private static int checks;

    public static void main(String[] args) {
        expect("rain 0.1", PrecipitationIntensity.LIGHT,
                PrecipitationIntensity.rainRows(0.1, 0));
        expect("rain 2.49", PrecipitationIntensity.LIGHT,
                PrecipitationIntensity.rainRows(2.49, 0));
        expect("rain 2.5", PrecipitationIntensity.MODERATE,
                PrecipitationIntensity.rainRows(2.5, 0));
        expect("rain 7.49", PrecipitationIntensity.MODERATE,
                PrecipitationIntensity.rainRows(7.49, 0));
        expect("rain 7.5", PrecipitationIntensity.HEAVY,
                PrecipitationIntensity.rainRows(7.5, 0));
        expect("WMO rain 51", PrecipitationIntensity.LIGHT,
                PrecipitationIntensity.rainRows(0.0, 51));
        expect("WMO rain 53", PrecipitationIntensity.MODERATE,
                PrecipitationIntensity.rainRows(0.0, 53));
        expect("WMO rain 65", PrecipitationIntensity.HEAVY,
                PrecipitationIntensity.rainRows(0.0, 65));
        expect("snow 0.1", PrecipitationIntensity.LIGHT,
                PrecipitationIntensity.snowRows(0.1, 0));
        expect("snow 0.5", PrecipitationIntensity.MODERATE,
                PrecipitationIntensity.snowRows(0.5, 0));
        expect("snow 1.5", PrecipitationIntensity.HEAVY,
                PrecipitationIntensity.snowRows(1.5, 0));
        expect("WMO snow 73", PrecipitationIntensity.MODERATE,
                PrecipitationIntensity.snowRows(0.0, 73));
        expect("WMO snow 86", PrecipitationIntensity.HEAVY,
                PrecipitationIntensity.snowRows(0.0, 86));
        System.out.println(checks + "/13 precipitation threshold checks passed.");
    }

    private static void expect(String label, int expected, int actual) {
        checks++;
        if (expected != actual) {
            throw new AssertionError(label + ": expected " + expected + ", got " + actual);
        }
    }
}
