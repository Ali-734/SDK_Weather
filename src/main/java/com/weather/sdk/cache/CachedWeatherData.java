package com.weather.sdk.cache;

import com.weather.sdk.model.WeatherSDKResponse;
import java.time.LocalDateTime;

/**
 * Класс для хранения кэшированных данных о погоде
 */
public class CachedWeatherData {
    private final WeatherSDKResponse weatherData;
    private final LocalDateTime cachedAt;
    private final String cityName;

    public CachedWeatherData(WeatherSDKResponse weatherData, String cityName) {
        this.weatherData = weatherData;
        this.cachedAt = LocalDateTime.now();
        this.cityName = cityName;
    }

    public WeatherSDKResponse getWeatherData() {
        return weatherData;
    }

    public LocalDateTime getCachedAt() {
        return cachedAt;
    }

    public String getCityName() {
        return cityName;
    }

    public boolean isExpired(int ttlMinutes) {
        return java.time.temporal.ChronoUnit.MINUTES.between(cachedAt, LocalDateTime.now()) >= ttlMinutes;
    }
}

