package com.softstar.wetterwe;

/** Runs without Android dependencies in GitHub Actions before the APK build. */
public final class IntensityLogicTest {
    private static int checks;

    private static void expect(String name, int actual, int wanted) {
        checks++;
        if (actual != wanted) {
            throw new AssertionError(name + ": " + actual + " != " + wanted);
        }
    }

    public static void main(String[] args) {
        expect("rain 0.2", PrecipitationIntensity.rain(0.2, 61), 1);
        expect("rain 2.49", PrecipitationIntensity.rain(2.49, 61), 1);
        expect("rain 2.5", PrecipitationIntensity.rain(2.5, 61), 2);
        expect("rain 7.49", PrecipitationIntensity.rain(7.49, 61), 2);
        expect("rain 7.5", PrecipitationIntensity.rain(7.5, 61), 3);
        expect("WMO drizzle moderate", PrecipitationIntensity.rain(0.0, 53), 2);
        expect("WMO shower heavy", PrecipitationIntensity.rain(0.0, 82), 3);
        expect("snow 0.2", PrecipitationIntensity.snow(0.2, 71), 1);
        expect("snow 1.0", PrecipitationIntensity.snow(1.0, 71), 2);
        expect("snow 2.99", PrecipitationIntensity.snow(2.99, 71), 2);
        expect("snow 3.0", PrecipitationIntensity.snow(3.0, 71), 3);
        expect("WMO snow moderate", PrecipitationIntensity.snow(0.0, 73), 2);
        expect("WMO snow shower heavy", PrecipitationIntensity.snow(0.0, 86), 3);
        System.out.println("Intensity mapping: " + checks + "/" + checks + " passed");
    }
}
