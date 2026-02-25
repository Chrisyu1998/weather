package com.weather.app.util;

/**
 * Maps OpenWeatherMap icon IDs to a simple symbol (sun or cloud).
 */
public final class WeatherIconHelper {
    private WeatherIconHelper() {}

    /** OpenWeather icon codes: 01d, 01n = clear; 02xx = few clouds; 03xx = scattered; 04xx = broken; 09,10,11 = rain/storm etc. */
    public static String toSymbol(String iconId) {
        if (iconId == null || iconId.isEmpty()) return "☁";
        if (iconId.startsWith("01")) return "☀";  // clear sky
        return "☁";  // clouds, rain, snow, etc.
    }
}
