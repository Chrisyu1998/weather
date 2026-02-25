package com.weather.app.model;

import java.util.List;

/** Current weather plus 5-day forecast for the UI. */
public class WeatherWithForecast {
    private final WeatherResult current;
    private final List<DayForecast> forecast;

    public WeatherWithForecast(WeatherResult current, List<DayForecast> forecast) {
        this.current = current;
        this.forecast = forecast != null ? forecast : List.of();
    }

    public WeatherResult getCurrent() { return current; }
    public List<DayForecast> getForecast() { return forecast; }
}
