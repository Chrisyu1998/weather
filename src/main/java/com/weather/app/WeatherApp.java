package com.weather.app;

import com.weather.app.config.EnvConfig;
import com.weather.app.service.WeatherService;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Desktop Weather Application. Uses OpenWeatherMap and ip-api.com.
 * API key is read from .env (OPENWEATHER_API_KEY), or system property / environment as fallback.
 */
public class WeatherApp extends Application {
    private static final int DEFAULT_WIDTH = 520;
    private static final int DEFAULT_HEIGHT = 480;

    @Override
    public void start(Stage stage) {
        String apiKey = EnvConfig.getOpenWeatherApiKey();
        WeatherService service = new WeatherService(apiKey);
        WeatherViewController controller = new WeatherViewController(service);
        Scene scene = new Scene(controller.buildView(), DEFAULT_WIDTH, DEFAULT_HEIGHT);
        stage.setTitle("Weather");
        stage.setScene(scene);
        stage.setMinWidth(360);
        stage.setMinHeight(380);
        stage.show();
        controller.onShow();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
