package com.weather.app.model;

/**
 * Simple result object for the UI (temperature, city, status).
 */
public class WeatherResult {
    private final String cityName;
    private final String country;
    private final double tempCelsius;
    private final String description;
    private final String iconId;

    public WeatherResult(String cityName, String country, double tempCelsius, String description, String iconId) {
        this.cityName = cityName;
        this.country = country;
        this.tempCelsius = tempCelsius;
        this.description = description;
        this.iconId = iconId;
    }

    public String getCityName() { return cityName; }
    public String getCountry() { return country; }
    public double getTempCelsius() { return tempCelsius; }
    public double getTempFahrenheit() { return tempCelsius * 9 / 5 + 32; }
    public String getDescription() { return description; }
    public String getIconId() { return iconId; }
}
