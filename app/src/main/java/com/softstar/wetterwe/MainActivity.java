package com.softstar.wetterwe;

import android.app.Activity;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.inputmethod.EditorInfo;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    public static final String PREFS = "weather_preferences";
    public static final String KEY_CITY = "city";
    public static final String KEY_COUNTRY = "country";
    public static final String KEY_LAT = "latitude";
    public static final String KEY_LON = "longitude";
    public static final String KEY_TIMEZONE = "timezone";
    public static final String DEFAULT_CITY = "München";

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final DateTimeFormatter clockFormat = DateTimeFormatter.ofPattern("EEEE, dd. MMMM  ·  HH:mm", Locale.GERMAN);

    private TextView clock;
    private TextView cityName;
    private TextView currentIcon;
    private TextView currentTemperature;
    private TextView currentDescription;
    private TextView currentDetails;
    private TextView status;
    private EditText cityInput;
    private Button searchButton;
    private Button refreshButton;
    private ProgressBar progress;
    private LinearLayout hourlyContainer;
    private LinearLayout dailyContainer;

    private final Runnable clockTicker = new Runnable() {
        @Override public void run() {
            if (clock != null) clock.setText(LocalDateTime.now().format(clockFormat));
            mainHandler.postDelayed(this, 30_000L);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        bindViews();
        setupActions();
        clockTicker.run();

        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        cityInput.setText(prefs.getString(KEY_CITY, DEFAULT_CITY));
        loadSavedLocation();
    }

    private void bindViews() {
        clock = findViewById(R.id.clock);
        cityName = findViewById(R.id.city_name);
        currentIcon = findViewById(R.id.current_icon);
        currentTemperature = findViewById(R.id.current_temperature);
        currentDescription = findViewById(R.id.current_description);
        currentDetails = findViewById(R.id.current_details);
        status = findViewById(R.id.status);
        cityInput = findViewById(R.id.city_input);
        searchButton = findViewById(R.id.search_button);
        refreshButton = findViewById(R.id.refresh_button);
        progress = findViewById(R.id.progress);
        hourlyContainer = findViewById(R.id.hourly_container);
        dailyContainer = findViewById(R.id.daily_container);
    }

    private void setupActions() {
        searchButton.setOnClickListener(v -> searchCity());
        refreshButton.setOnClickListener(v -> loadSavedLocation());
        cityInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                searchCity();
                return true;
            }
            return false;
        });
    }

    private void searchCity() {
        String query = cityInput.getText().toString().trim();
        if (query.length() < 2) {
            cityInput.setError("Bitte mindestens zwei Zeichen eingeben.");
            return;
        }
        hideKeyboard();
        setLoading(true, "Suche „" + query + "“ …");
        executor.execute(() -> {
            try {
                WeatherData data = WeatherRepository.loadCity(query);
                saveLocation(data);
                mainHandler.post(() -> {
                    render(data);
                    WeatherWidgetProvider.refreshAll(this);
                });
            } catch (Exception exception) {
                showError(exception);
            }
        });
    }

    private void loadSavedLocation() {
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        String city = prefs.getString(KEY_CITY, DEFAULT_CITY);
        setLoading(true, "Live-Wetter für " + city + " wird geladen …");
        executor.execute(() -> {
            try {
                WeatherData data;
                if (prefs.contains(KEY_LAT) && prefs.contains(KEY_LON)) {
                    WeatherRepository.Location location = new WeatherRepository.Location();
                    location.name = city;
                    location.country = prefs.getString(KEY_COUNTRY, "");
                    location.timezone = prefs.getString(KEY_TIMEZONE, "auto");
                    location.latitude = Double.longBitsToDouble(prefs.getLong(KEY_LAT, 0L));
                    location.longitude = Double.longBitsToDouble(prefs.getLong(KEY_LON, 0L));
                    data = WeatherRepository.loadCoordinates(location);
                } else {
                    data = WeatherRepository.loadCity(city);
                    saveLocation(data);
                }
                mainHandler.post(() -> render(data));
            } catch (Exception exception) {
                showError(exception);
            }
        });
    }

    private void saveLocation(WeatherData data) {
        getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                .putString(KEY_CITY, data.city)
                .putString(KEY_COUNTRY, data.country)
                .putString(KEY_TIMEZONE, data.timezone)
                .putLong(KEY_LAT, Double.doubleToRawLongBits(data.latitude))
                .putLong(KEY_LON, Double.doubleToRawLongBits(data.longitude))
                .apply();
    }

    private void render(WeatherData data) {
        setLoading(false, "Aktualisiert " + displayTime(data.currentTime) + "  ·  Open-Meteo");
        String location = data.city;
        if (data.country != null && !data.country.isEmpty()) location += ", " + data.country;
        cityName.setText(location);
        cityInput.setText(data.city);
        currentIcon.setText(WeatherCode.icon(data.currentCode, data.isDay));
        currentTemperature.setText(number(data.currentTemperature) + "°");
        currentDescription.setText(WeatherCode.description(data.currentCode));
        currentDetails.setText("Gefühlt " + number(data.apparentTemperature) + "°  ·  Wind "
                + number(data.windSpeed) + " km/h");

        hourlyContainer.removeAllViews();
        for (WeatherData.Hourly hour : data.hourly) hourlyContainer.addView(createHourlyCard(hour));

        dailyContainer.removeAllViews();
        for (int i = 0; i < data.daily.size(); i++) {
            dailyContainer.addView(createDailyRow(data.daily.get(i), i));
        }
    }

    private View createHourlyCard(WeatherData.Hourly hour) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(android.view.Gravity.CENTER);
        card.setPadding(dp(10), dp(10), dp(10), dp(10));
        card.setBackgroundResource(R.drawable.bg_hour);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(100), dp(126));
        params.setMarginEnd(dp(8));
        card.setLayoutParams(params);

        card.addView(text(displayHour(hour.time), 14, Color.rgb(16, 35, 58), Typeface.BOLD));
        card.addView(text(WeatherCode.icon(hour.code, true), 28, Color.rgb(16, 35, 58), Typeface.NORMAL));
        card.addView(text(number(hour.temperature) + "°", 19, Color.rgb(16, 35, 58), Typeface.BOLD));
        card.addView(text("Regen " + hour.precipitationProbability + "%", 11, Color.rgb(82, 103, 126), Typeface.NORMAL));
        return card;
    }

    private View createDailyRow(WeatherData.Daily day, int index) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), dp(12), dp(12), dp(12));
        row.setBackgroundResource(R.drawable.bg_card);
        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rowParams.setMargins(0, 0, 0, dp(8));
        row.setLayoutParams(rowParams);

        TextView date = text(dayLabel(day.date, index), 15, Color.rgb(16, 35, 58), Typeface.BOLD);
        date.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.25f));
        row.addView(date);

        TextView condition = text(WeatherCode.icon(day.code, true) + "  " + WeatherCode.description(day.code),
                14, Color.rgb(16, 35, 58), Typeface.NORMAL);
        condition.setMaxLines(2);
        condition.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.8f));
        row.addView(condition);

        TextView rain = text("☂ " + day.precipitationProbability + "%", 13,
                Color.rgb(82, 103, 126), Typeface.NORMAL);
        rain.setGravity(android.view.Gravity.CENTER);
        rain.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 0.8f));
        row.addView(rain);

        TextView temperatures = text(number(day.high) + "° / " + number(day.low) + "°", 15,
                Color.rgb(16, 35, 58), Typeface.BOLD);
        temperatures.setGravity(android.view.Gravity.END);
        temperatures.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));
        row.addView(temperatures);
        return row;
    }

    private TextView text(String value, float size, int color, int style) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setTypeface(Typeface.DEFAULT, style);
        view.setGravity(android.view.Gravity.CENTER_VERTICAL);
        return view;
    }

    private void setLoading(boolean loading, String message) {
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        searchButton.setEnabled(!loading);
        refreshButton.setEnabled(!loading);
        status.setTextColor(Color.rgb(82, 103, 126));
        status.setText(message);
    }

    private void showError(Exception exception) {
        mainHandler.post(() -> {
            setLoading(false, "Keine Live-Daten: " + friendlyMessage(exception));
            status.setTextColor(getColor(R.color.error));
            Toast.makeText(this, "Wetterdaten konnten nicht geladen werden.", Toast.LENGTH_LONG).show();
        });
    }

    private String friendlyMessage(Exception exception) {
        String message = exception.getMessage();
        if (message == null || message.trim().isEmpty()) return "Netzwerkfehler";
        return message.length() > 100 ? message.substring(0, 100) : message;
    }

    private void hideKeyboard() {
        InputMethodManager keyboard = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        View focused = getCurrentFocus();
        if (keyboard != null && focused != null) keyboard.hideSoftInputFromWindow(focused.getWindowToken(), 0);
    }

    private String dayLabel(String isoDate, int index) {
        if (index == 0) return "Heute";
        if (index == 1) return "Morgen";
        LocalDate date = LocalDate.parse(isoDate);
        return date.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.GERMAN);
    }

    private String displayHour(String isoTime) {
        return isoTime.length() >= 16 ? isoTime.substring(11, 16) : isoTime;
    }

    private String displayTime(String isoTime) {
        return displayHour(isoTime) + " Uhr";
    }

    private String number(double value) {
        return String.format(Locale.GERMAN, "%.0f", value);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        mainHandler.removeCallbacks(clockTicker);
        executor.shutdownNow();
        super.onDestroy();
    }
}
