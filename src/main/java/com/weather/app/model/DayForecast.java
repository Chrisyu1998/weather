package com.weather.app.model;

/**
 * One day in the 5-day forecast (day name, icon symbol, temp).
 */
public class DayForecast {
    private final String dayName;
    private final String iconSymbol;
    private final double tempCelsius;

    public DayForecast(String dayName, String iconSymbol, double tempCelsius) {
        this.dayName = dayName;
        this.iconSymbol = iconSymbol;
        this.tempCelsius = tempCelsius;
    }

    public String getDayName() { return dayName; }
    public String getIconSymbol() { return iconSymbol; }
    public double getTempCelsius() { return tempCelsius; }
    public double getTempFahrenheit() { return tempCelsius * 9 / 5 + 32; }
}
