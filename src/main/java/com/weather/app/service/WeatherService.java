package com.weather.app.service;

import com.google.gson.Gson;
import com.weather.app.model.*;
import com.weather.app.util.WeatherIconHelper;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Fetches location from ip-api.com and weather from OpenWeatherMap.
 * All HTTP calls are blocking and must be run off the JavaFX thread.
 */
public class WeatherService {
    private static final String IP_API_URL = "http://ip-api.com/json/?fields=status,message,city,country,countryCode,regionName,lat,lon";
    private static final String OPEN_WEATHER_BASE = "https://api.openweathermap.org/data/2.5/weather";
    private static final String OPEN_WEATHER_FORECAST = "https://api.openweathermap.org/data/2.5/forecast";
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(10);

    private final HttpClient httpClient;
    private final Gson gson;
    private final String openWeatherApiKey;

    public WeatherService(String openWeatherApiKey) {
        this.openWeatherApiKey = openWeatherApiKey != null && !openWeatherApiKey.isBlank()
                ? openWeatherApiKey.trim()
                : null;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(REQUEST_TIMEOUT)
                .build();
        this.gson = new Gson();
    }

    /**
     * Get city and coordinates from IP (ip-api.com). Call off JavaFX thread.
     */
    public IpApiResponse getLocationByIp() {
        if (openWeatherApiKey == null) return null;
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(IP_API_URL))
                    .timeout(REQUEST_TIMEOUT)
                    .GET()
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() != 200) return null;
            IpApiResponse body = gson.fromJson(response.body(), IpApiResponse.class);
            if (body == null || !"success".equalsIgnoreCase(body.getStatus())) return null;
            return body;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Get weather by city name. Call off JavaFX thread.
     */
    public WeatherResult getWeatherByCity(String cityName) {
        if (openWeatherApiKey == null || cityName == null || cityName.isBlank()) return null;
        try {
            String encoded = URLEncoder.encode(cityName.trim(), StandardCharsets.UTF_8);
            String url = OPEN_WEATHER_BASE + "?q=" + encoded + "&appid=" + openWeatherApiKey + "&units=metric";
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(REQUEST_TIMEOUT)
                    .GET()
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() != 200) return null;
            return toWeatherResult(gson.fromJson(response.body(), OpenWeatherResponse.class));
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Get weather by latitude and longitude. Call off JavaFX thread.
     */
    public WeatherResult getWeatherByCoordinates(double lat, double lon) {
        if (openWeatherApiKey == null) return null;
        try {
            String url = OPEN_WEATHER_BASE + "?lat=" + lat + "&lon=" + lon + "&appid=" + openWeatherApiKey + "&units=metric";
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(REQUEST_TIMEOUT)
                    .GET()
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() != 200) return null;
            return toWeatherResult(gson.fromJson(response.body(), OpenWeatherResponse.class));
        } catch (Exception e) {
            return null;
        }
    }

    private static WeatherResult toWeatherResult(OpenWeatherResponse r) {
        if (r == null || r.getMain() == null) return null;
        String desc = r.getWeather() != null && !r.getWeather().isEmpty()
                ? r.getWeather().get(0).getDescription()
                : "";
        String icon = r.getWeather() != null && !r.getWeather().isEmpty()
                ? r.getWeather().get(0).getIcon()
                : "";
        String country = r.getSys() != null ? r.getSys().getCountry() : "";
        return new WeatherResult(
                r.getName() != null ? r.getName() : "",
                country,
                r.getMain().getTemp(),
                desc,
                icon
        );
    }

    /**
     * Get 5-day forecast by city name. Call off JavaFX thread.
     */
    public List<DayForecast> getForecastByCity(String cityName) {
        if (openWeatherApiKey == null || cityName == null || cityName.isBlank()) return List.of();
        try {
            String encoded = URLEncoder.encode(cityName.trim(), StandardCharsets.UTF_8);
            String url = OPEN_WEATHER_FORECAST + "?q=" + encoded + "&appid=" + openWeatherApiKey + "&units=metric";
            return fetchAndParseForecast(url);
        } catch (Exception e) {
            return List.of();
        }
    }

    /**
     * Get 5-day forecast by coordinates. Call off JavaFX thread.
     */
    public List<DayForecast> getForecastByCoordinates(double lat, double lon) {
        if (openWeatherApiKey == null) return List.of();
        try {
            String url = OPEN_WEATHER_FORECAST + "?lat=" + lat + "&lon=" + lon + "&appid=" + openWeatherApiKey + "&units=metric";
            return fetchAndParseForecast(url);
        } catch (Exception e) {
            return List.of();
        }
    }

    private List<DayForecast> fetchAndParseForecast(String url) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(REQUEST_TIMEOUT)
                    .GET()
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() != 200) return List.of();
            OpenWeatherForecastResponse body = gson.fromJson(response.body(), OpenWeatherForecastResponse.class);
            return toDayForecasts(body);
        } catch (Exception e) {
            return List.of();
        }
    }

    private static List<DayForecast> toDayForecasts(OpenWeatherForecastResponse r) {
        if (r == null || r.getList() == null || r.getList().isEmpty()) return List.of();
        ZoneOffset utc = ZoneOffset.UTC;
        // Group by day (date in UTC), take first slot per day for icon and avg-like temp
        Map<String, List<OpenWeatherForecastResponse.ForecastItem>> byDay = r.getList().stream()
                .collect(Collectors.groupingBy(item -> Instant.ofEpochSecond(item.getDt()).atOffset(utc).toLocalDate().toString()));
        List<String> orderedDates = new ArrayList<>(byDay.keySet());
        orderedDates.sort(String::compareTo);
        List<DayForecast> out = new ArrayList<>();
        int maxDays = 5;
        for (int i = 0; i < Math.min(maxDays, orderedDates.size()); i++) {
            String dateStr = orderedDates.get(i);
            List<OpenWeatherForecastResponse.ForecastItem> dayItems = byDay.get(dateStr);
            if (dayItems == null || dayItems.isEmpty()) continue;
            OpenWeatherForecastResponse.ForecastItem first = dayItems.get(0);
            double avgTemp = dayItems.stream().mapToDouble(it -> it.getMain() != null ? it.getMain().getTemp() : 0).average().orElse(0);
            String icon = first.getWeather() != null && !first.getWeather().isEmpty()
                    ? first.getWeather().get(0).getIcon()
                    : "";
            String dayName = Instant.ofEpochSecond(first.getDt()).atOffset(utc).getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.getDefault());
            out.add(new DayForecast(dayName, WeatherIconHelper.toSymbol(icon), avgTemp));
        }
        return out;
    }

    public boolean isApiKeyConfigured() {
        return openWeatherApiKey != null;
    }
}
