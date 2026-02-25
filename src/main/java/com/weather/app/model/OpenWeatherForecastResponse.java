package com.weather.app.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/**
 * Response from OpenWeatherMap 5 Day / 3 Hour Forecast API.
 */
public class OpenWeatherForecastResponse {
    private List<ForecastItem> list;

    public List<ForecastItem> getList() { return list; }
    public void setList(List<ForecastItem> list) { this.list = list; }

    public static class ForecastItem {
        private long dt;
        @SerializedName("dt_txt")
        private String dtTxt;
        private Main main;
        private List<Weather> weather;

        public long getDt() { return dt; }
        public void setDt(long dt) { this.dt = dt; }
        public String getDtTxt() { return dtTxt; }
        public void setDtTxt(String dtTxt) { this.dtTxt = dtTxt; }
        public Main getMain() { return main; }
        public void setMain(Main main) { this.main = main; }
        public List<Weather> getWeather() { return weather; }
        public void setWeather(List<Weather> weather) { this.weather = weather; }
    }

    public static class Main {
        private double temp;
        @SerializedName("temp_min")
        private double tempMin;
        @SerializedName("temp_max")
        private double tempMax;

        public double getTemp() { return temp; }
        public void setTemp(double temp) { this.temp = temp; }
        public double getTempMin() { return tempMin; }
        public void setTempMin(double tempMin) { this.tempMin = tempMin; }
        public double getTempMax() { return tempMax; }
        public void setTempMax(double tempMax) { this.tempMax = tempMax; }
    }

    public static class Weather {
        private String main;
        private String description;
        private String icon;

        public String getMain() { return main; }
        public void setMain(String main) { this.main = main; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getIcon() { return icon; }
        public void setIcon(String icon) { this.icon = icon; }
    }
}
