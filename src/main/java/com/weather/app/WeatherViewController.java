package com.weather.app;

import com.weather.app.model.DayForecast;
import com.weather.app.model.IpApiResponse;
import com.weather.app.model.WeatherResult;
import com.weather.app.model.WeatherWithForecast;
import com.weather.app.service.WeatherService;
import com.weather.app.util.WeatherIconHelper;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;

public class WeatherViewController {
    private final WeatherService weatherService;
    private final Label cityLabel;
    private final Label weatherIconLabel;
    private final Label tempLabel;
    private final Label statusLabel;
    private final Label loadingLabel;
    private final Label errorMessageLabel;
    private final TextField searchField;
    private final ToggleButton unitToggle;
    private final HBox forecastBox;
    private final Label[] forecastDayLabels;
    private final Label[] forecastIconLabels;
    private final Label[] forecastTempLabels;
    private boolean useFahrenheit;

    private static final int FORECAST_DAYS = 5;

    public WeatherViewController(WeatherService weatherService) {
        this.weatherService = weatherService;
        this.useFahrenheit = false;

        cityLabel = new Label("—");
        cityLabel.getStyleClass().add("city-label");
        cityLabel.setFont(Font.font("System", FontWeight.BOLD, 28));

        weatherIconLabel = new Label("☁");
        weatherIconLabel.getStyleClass().add("weather-icon");
        weatherIconLabel.setFont(Font.font("System", FontWeight.NORMAL, 48));

        tempLabel = new Label("—");
        tempLabel.getStyleClass().add("temp-label");
        tempLabel.setFont(Font.font("System", FontWeight.NORMAL, 56));

        statusLabel = new Label("—");
        statusLabel.getStyleClass().add("status-label");
        statusLabel.setFont(Font.font("System", FontWeight.NORMAL, 18));

        loadingLabel = new Label("Loading…");
        loadingLabel.getStyleClass().add("loading-label");
        loadingLabel.setVisible(false);

        errorMessageLabel = new Label("");
        errorMessageLabel.getStyleClass().add("error-message");
        errorMessageLabel.setWrapText(true);
        errorMessageLabel.setVisible(false);

        searchField = new TextField();
        searchField.setPromptText("Enter city name…");
        searchField.getStyleClass().add("search-field");
        searchField.setMaxWidth(320);
        searchField.setOnAction(e -> searchWeather());

        unitToggle = new ToggleButton("°C");
        unitToggle.getStyleClass().add("unit-toggle");
        unitToggle.setSelected(false);
        unitToggle.setOnAction(e -> {
            useFahrenheit = unitToggle.isSelected();
            unitToggle.setText(useFahrenheit ? "°F" : "°C");
            refreshDisplayIfResultCached();
        });

        forecastDayLabels = new Label[FORECAST_DAYS];
        forecastIconLabels = new Label[FORECAST_DAYS];
        forecastTempLabels = new Label[FORECAST_DAYS];
        forecastBox = new HBox(8);
        forecastBox.setAlignment(Pos.CENTER);
        forecastBox.getStyleClass().add("forecast-box");
        forecastBox.setPadding(new Insets(16, 8, 8, 8));
        for (int i = 0; i < FORECAST_DAYS; i++) {
            VBox tile = new VBox(4);
            tile.getStyleClass().add("forecast-tile");
            tile.setAlignment(Pos.CENTER);
            tile.setPadding(new Insets(10));
            Label day = new Label("—");
            day.getStyleClass().add("forecast-day");
            Label icon = new Label("☁");
            icon.getStyleClass().add("forecast-icon");
            icon.setFont(Font.font("System", FontWeight.NORMAL, 24));
            Label temp = new Label("—");
            temp.getStyleClass().add("forecast-temp");
            forecastDayLabels[i] = day;
            forecastIconLabels[i] = icon;
            forecastTempLabels[i] = temp;
            tile.getChildren().addAll(day, icon, temp);
            forecastBox.getChildren().add(tile);
        }
    }

    public BorderPane buildView() {
        BorderPane root = new BorderPane();
        root.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        root.getStyleClass().add("root");

        HBox top = new HBox(12);
        top.setAlignment(Pos.CENTER_LEFT);
        top.setPadding(new Insets(16));
        top.getStyleClass().add("top-bar");
        top.getChildren().addAll(searchField, unitToggle);
        HBox.setHgrow(searchField, Priority.ALWAYS);
        root.setTop(top);

        VBox center = new VBox(8);
        center.setAlignment(Pos.CENTER);
        center.setPadding(new Insets(24, 32, 16, 32));
        center.getStyleClass().add("center-panel");
        HBox currentRow = new HBox(12);
        currentRow.setAlignment(Pos.CENTER);
        currentRow.getChildren().addAll(weatherIconLabel, tempLabel);
        center.getChildren().addAll(
                loadingLabel,
                errorMessageLabel,
                cityLabel,
                currentRow,
                statusLabel,
                forecastBox
        );
        root.setCenter(center);

        return root;
    }

    public void onShow() {
        if (!weatherService.isApiKeyConfigured()) {
            Platform.runLater(() -> {
                cityLabel.setText("No API key");
                statusLabel.setText("Set OPENWEATHER_API_KEY in .env");
            });
            return;
        }
        loadWeatherByIp();
    }

    private void searchWeather() {
        String city = searchField.getText();
        if (city == null || city.isBlank()) return;
        Task<WeatherWithForecast> task = new Task<>() {
            @Override
            protected WeatherWithForecast call() {
                WeatherResult current = weatherService.getWeatherByCity(city.trim());
                List<DayForecast> forecast = weatherService.getForecastByCity(city.trim());
                return new WeatherWithForecast(current, forecast);
            }
        };
        runTaskWithUiFeedback(task, city.trim());
    }

    private void loadWeatherByIp() {
        Task<WeatherWithForecast> task = new Task<>() {
            @Override
            protected WeatherWithForecast call() {
                IpApiResponse loc = weatherService.getLocationByIp();
                if (loc == null) return new WeatherWithForecast(null, List.of());
                WeatherResult current = weatherService.getWeatherByCoordinates(loc.getLatitude(), loc.getLongitude());
                List<DayForecast> forecast = weatherService.getForecastByCoordinates(loc.getLatitude(), loc.getLongitude());
                return new WeatherWithForecast(current, forecast);
            }
        };
        runTaskWithUiFeedback(task, null);
    }

    private void runTaskWithUiFeedback(Task<WeatherWithForecast> task, String searchCity) {
        Platform.runLater(() -> {
            loadingLabel.setVisible(true);
            errorMessageLabel.setVisible(false);
            errorMessageLabel.setText("");
            cityLabel.setText("—");
            weatherIconLabel.setText("☁");
            tempLabel.setText("—");
            statusLabel.setText(searchCity != null && !searchCity.isBlank() ? "Searching for " + searchCity + "…" : "Detecting location…");
            clearForecastTiles();
        });

        task.setOnSucceeded(e -> {
            WeatherWithForecast w = task.getValue();
            boolean wasSearch = searchCity != null && !searchCity.isBlank();
            Platform.runLater(() -> {
                loadingLabel.setVisible(false);
                if (w != null && w.getCurrent() != null) {
                    errorMessageLabel.setVisible(false);
                    errorMessageLabel.setText("");
                    applyResult(w);
                } else {
                    cityLabel.setText("Not found");
                    statusLabel.setText("Check city name or try again.");
                    tempLabel.setText("—");
                    weatherIconLabel.setText("☁");
                    clearForecastTiles();
                    if (wasSearch) {
                        errorMessageLabel.setText("\"" + searchCity + "\" is not a valid city. Please try another name.");
                        errorMessageLabel.setVisible(true);
                    } else {
                        errorMessageLabel.setVisible(false);
                    }
                }
            });
        });

        task.setOnFailed(ev -> Platform.runLater(() -> {
            loadingLabel.setVisible(false);
            errorMessageLabel.setVisible(false);
            cityLabel.setText("Error");
            statusLabel.setText("Network or API error. Try again.");
            tempLabel.setText("—");
            weatherIconLabel.setText("☁");
            clearForecastTiles();
        }));

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private void clearForecastTiles() {
        for (int i = 0; i < FORECAST_DAYS; i++) {
            forecastDayLabels[i].setText("—");
            forecastIconLabels[i].setText("☁");
            forecastTempLabels[i].setText("—");
        }
    }

    private void applyResult(WeatherWithForecast w) {
        WeatherResult r = w.getCurrent();
        cityLabel.setText(r.getCityName() + (r.getCountry() != null && !r.getCountry().isEmpty() ? ", " + r.getCountry() : ""));
        weatherIconLabel.setText(WeatherIconHelper.toSymbol(r.getIconId()));
        double t = useFahrenheit ? r.getTempFahrenheit() : r.getTempCelsius();
        tempLabel.setText(String.format("%.1f %s", t, useFahrenheit ? "°F" : "°C"));
        statusLabel.setText(r.getDescription() != null ? r.getDescription() : "—");
        lastResult = r;
        lastForecast = w.getForecast();
        updateForecastTiles();
    }

    private void updateForecastTiles() {
        if (lastForecast == null) return;
        for (int i = 0; i < FORECAST_DAYS; i++) {
            if (i < lastForecast.size()) {
                DayForecast d = lastForecast.get(i);
                forecastDayLabels[i].setText(d.getDayName());
                forecastIconLabels[i].setText(d.getIconSymbol());
                double temp = useFahrenheit ? d.getTempFahrenheit() : d.getTempCelsius();
                forecastTempLabels[i].setText(String.format("%.0f°", temp));
            } else {
                forecastDayLabels[i].setText("—");
                forecastIconLabels[i].setText("☁");
                forecastTempLabels[i].setText("—");
            }
        }
    }

    private WeatherResult lastResult;
    private List<DayForecast> lastForecast;

    private void refreshDisplayIfResultCached() {
        if (lastResult != null) {
            cityLabel.setText(lastResult.getCityName() + (lastResult.getCountry() != null && !lastResult.getCountry().isEmpty() ? ", " + lastResult.getCountry() : ""));
            weatherIconLabel.setText(WeatherIconHelper.toSymbol(lastResult.getIconId()));
            double t = useFahrenheit ? lastResult.getTempFahrenheit() : lastResult.getTempCelsius();
            tempLabel.setText(String.format("%.1f %s", t, useFahrenheit ? "°F" : "°C"));
            statusLabel.setText(lastResult.getDescription() != null ? lastResult.getDescription() : "—");
        }
        if (lastForecast != null) {
            updateForecastTiles();
        }
    }
}
