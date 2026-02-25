package com.weather.app.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Loads key=value pairs from a .env file in the current working directory.
 * Used only at startup; does not log or expose values.
 */
public final class EnvConfig {
    private static final String ENV_FILE = ".env";
    private static final String OPENWEATHER_API_KEY = "OPENWEATHER_API_KEY";

    private EnvConfig() {}

    /**
     * Returns the OpenWeatherMap API key: from .env first, then system property, then environment.
     * Never returns a non-blank key from a source that might be logged; .env is read once and not cached in a way that could leak.
     */
    public static String getOpenWeatherApiKey() {
        String fromEnvFile = loadEnvFile().get(OPENWEATHER_API_KEY);
        if (fromEnvFile != null && !fromEnvFile.isBlank()) {
            return fromEnvFile.trim();
        }
        String fromProperty = System.getProperty("openweather.api.key");
        if (fromProperty != null && !fromProperty.isBlank()) {
            return fromProperty.trim();
        }
        String fromEnv = System.getenv(OPENWEATHER_API_KEY);
        if (fromEnv != null && !fromEnv.isBlank()) {
            return fromEnv.trim();
        }
        return null;
    }

    /**
     * Loads .env from the current working directory. Format: KEY=value, one per line.
     * Lines starting with # are ignored. Values may be wrapped in single or double quotes.
     */
    static Map<String, String> loadEnvFile() {
        Path path = Path.of(System.getProperty("user.dir", "."), ENV_FILE);
        if (!Files.isRegularFile(path)) {
            return Collections.emptyMap();
        }
        try {
            Map<String, String> map = new HashMap<>();
            for (String line : Files.readAllLines(path)) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                int eq = line.indexOf('=');
                if (eq <= 0) continue;
                String key = line.substring(0, eq).trim();
                String value = line.substring(eq + 1).trim();
                if (value.length() >= 2) {
                    if ((value.startsWith("\"") && value.endsWith("\"")) || (value.startsWith("'") && value.endsWith("'"))) {
                        value = value.substring(1, value.length() - 1);
                    }
                }
                map.put(key, value);
            }
            return map;
        } catch (IOException e) {
            return Collections.emptyMap();
        }
    }
}
