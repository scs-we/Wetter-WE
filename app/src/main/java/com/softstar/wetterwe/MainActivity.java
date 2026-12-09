package com.softstar.wetterwe;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class MainActivity extends Activity {
    private EditText cityInput;
    private Button searchButton;
    private ProgressBar progress;
    private TextView status;
    private TextView city;
    private TextView icon;
    private TextView temperature;
    private TextView details;
    private LinearLayout hourlyContainer;
    private LinearLayout dailyContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        cityInput = findViewById(R.id.city_input);
        searchButton = findViewById(R.id.search_button);
        progress = findViewById(R.id.progress);
        status = findViewById(R.id.status);
        city = findViewById(R.id.city);
        icon = findViewById(R.id.weather_icon);
        temperature = findViewById(R.id.temperature);
        details = findViewById(R.id.details);
        hourlyContainer = findViewById(R.id.hourly_container);
        dailyContainer = findViewById(R.id.daily_container);

        String savedCity = WeatherStore.preferences(this).getString("city", "München");
        cityInput.setText(savedCity.contains(",") ? savedCity.substring(0, savedCity.indexOf(',')) : savedCity);
        searchButton.setOnClickListener(v -> loadCity(cityInput.getText().toString()));
        loadCity(cityInput.getText().toString());
    }

    private void loadCity(String query) {
        String trimmed = query == null ? "" : query.trim();
        if (trimmed.length() < 2) {
            status.setText(R.string.enter_city_error);
            return;
        }
        hideKeyboard();
        setLoading(true);
        new Thread(() -> {
            try {
                WeatherData data = WeatherClient.loadForCity(trimmed);
                runOnUiThread(() -> showWeather(data));
            } catch (Exception error) {
                runOnUiThread(() -> showError(error));
            }
        }, "weather-load").start();
    }

    private void showWeather(WeatherData data) {
        if (isFinishing() || isDestroyed()) return;
        setLoading(false);
        WeatherStore.save(this, data);
        city.setText(data.city);
        icon.setText("");
        icon.setBackgroundResource(WeatherIconMapper.drawable(data.weatherCode,
                data.currentRainRate, data.currentSnowfallRate));
        temperature.setText(WeatherText.temperature(data.temperature));
        details.setText(getString(R.string.current_details,
                WeatherText.description(data.weatherCode), data.apparentTemperature, data.windSpeed));
        status.setText(getString(R.string.updated_at, WeatherText.updatedNow()));
        populateHourly(data);
        populateDaily(data);
        int[] widgetIds = AppWidgetManager.getInstance(this)
                .getAppWidgetIds(new ComponentName(this, WetterWidgetProvider.class));
        WetterWidgetProvider.updateWidgets(this, AppWidgetManager.getInstance(this), widgetIds);
    }

    private void showError(Exception error) {
        if (isFinishing() || isDestroyed()) return;
        setLoading(false);
        String message = error.getMessage();
        if (message == null || message.trim().isEmpty()) message = getString(R.string.unknown_error);
        status.setText(getString(R.string.load_error, message));
    }

    private void setLoading(boolean loading) {
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        searchButton.setEnabled(!loading);
        status.setText(loading ? R.string.loading : R.string.ready);
    }

    private void populateHourly(WeatherData data) {
        hourlyContainer.removeAllViews();
        int first = firstCurrentHour(data);
        int end = Math.min(first + 24, data.hourlyTimes.size());
        for (int i = first; i < end; i += 3) {
            TextView item = makeForecastItem();
            String time = data.hourlyTimes.get(i);
            String hour = time.length() >= 16 ? time.substring(11, 16) : time;
            item.setText(getString(R.string.hourly_item, hour, data.hourlyTemperatures.get(i)));
            setForecastIcon(item, WeatherIconMapper.drawable(data.hourlyCodes.get(i),
                    data.hourlyRainRates.get(i), data.hourlySnowfallRates.get(i)), 48);
            hourlyContainer.addView(item);
        }
    }

    private int firstCurrentHour(WeatherData data) {
        if (data.currentTime == null) return 0;
        String currentHour = data.currentTime.length() >= 13
                ? data.currentTime.substring(0, 13) : data.currentTime;
        for (int i = 0; i < data.hourlyTimes.size(); i++) {
            String candidate = data.hourlyTimes.get(i);
            String candidateHour = candidate.length() >= 13 ? candidate.substring(0, 13) : candidate;
            if (candidateHour.compareTo(currentHour) >= 0) return i;
        }
        return 0;
    }

    private void populateDaily(WeatherData data) {
        dailyContainer.removeAllViews();
        for (int i = 0; i < data.dailyDates.size(); i++) {
            TextView item = makeForecastItem();
            item.setText(getString(R.string.daily_item, formatDay(data.dailyDates.get(i)),
                    data.dailyMin.get(i), data.dailyMax.get(i)));
            setForecastIcon(item, WeatherIconMapper.drawable(data.dailyCodes.get(i),
                    data.dailyRainMaxRates.get(i), data.dailySnowfallMaxRates.get(i)), 52);
            dailyContainer.addView(item);
        }
    }

    private TextView makeForecastItem() {
        TextView item = new TextView(this);
        item.setTextColor(getColor(R.color.white));
        item.setTextSize(16);
        item.setPadding(18, 14, 18, 14);
        item.setBackgroundResource(R.drawable.bg_info);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, 8);
        item.setLayoutParams(params);
        return item;
    }

    private void setForecastIcon(TextView view, int drawableId, int sizeDp) {
        Drawable drawable = getDrawable(drawableId);
        if (drawable == null) return;
        int size = Math.round(sizeDp * getResources().getDisplayMetrics().density);
        drawable.setBounds(0, 0, size, size);
        view.setCompoundDrawables(drawable, null, null, null);
        view.setCompoundDrawablePadding(Math.round(12 * getResources().getDisplayMetrics().density));
    }

    private String formatDay(String isoDate) {
        try {
            Date date = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(isoDate);
            if (date != null) return new SimpleDateFormat("EEE, dd.MM.", Locale.GERMANY).format(date);
        } catch (ParseException ignored) {
        }
        return isoDate;
    }

    private void hideKeyboard() {
        View focused = getCurrentFocus();
        if (focused == null) return;
        InputMethodManager keyboard = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (keyboard != null) keyboard.hideSoftInputFromWindow(focused.getWindowToken(), 0);
    }
}
