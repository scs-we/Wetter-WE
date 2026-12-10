package com.softstar.wetterwe;

import java.util.List;
import java.util.Locale;

/** Formats the widget's hourly temperatures without depending on Android classes. */
final class WidgetTemperatureFormatter {
    private WidgetTemperatureFormatter() {}

    static String format(Double value) {
        if (value == null || !Double.isFinite(value)) return "--°";
        return String.format(Locale.GERMANY, "%.0f°", value);
    }

    static String labelAt(List<String> storedLabels, List<Double> legacyTemperatures, int index) {
        if (index >= 0 && index < storedLabels.size()) {
            String label = storedLabels.get(index);
            if (label != null && !label.isEmpty()) return label;
        }
        return index >= 0 && index < legacyTemperatures.size()
                ? format(legacyTemperatures.get(index)) : "--°";
    }
}