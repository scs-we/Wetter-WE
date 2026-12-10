package com.softstar.wetterwe;

import java.util.Arrays;
import java.util.Collections;

public final class WidgetTemperatureFormatterTest {
    private static int checks;

    private WidgetTemperatureFormatterTest() {}

    public static void main(String[] args) {
        expect("positive", "6°", WidgetTemperatureFormatter.format(5.6));
        expect("negative", "-2°", WidgetTemperatureFormatter.format(-1.6));
        expect("stored label wins", "7°", WidgetTemperatureFormatter.labelAt(
                Arrays.asList("6°", "7°"), Arrays.asList(0.0, 0.0), 1));
        expect("legacy fallback", "4°", WidgetTemperatureFormatter.labelAt(
                Collections.emptyList(), Arrays.asList(3.6), 0));
        expect("missing value", "--°", WidgetTemperatureFormatter.labelAt(
                Collections.emptyList(), Collections.emptyList(), 0));
        System.out.println(checks + "/" + checks + " widget temperature checks passed.");
    }

    private static void expect(String label, String expected, String actual) {
        checks++;
        if (!expected.equals(actual)) {
            throw new AssertionError(label + ": expected " + expected + ", got " + actual);
        }
    }
}