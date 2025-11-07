package com.weather.sdk.service;

import com.weather.sdk.exception.CityNotFoundException;
import com.weather.sdk.exception.WeatherAPIException;
import com.weather.sdk.model.OpenWeatherMapResponse;
import com.weather.util.HttpClientUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Клиент для работы с OpenWeatherMap API
 */
public class WeatherApiClient {
    private static final Logger logger = LoggerFactory.getLogger(WeatherApiClient.class);
    private static final String API_BASE_URL = "https://api.openweathermap.org/data/2.5/weather";
    
    private final String apiKey;
    private final HttpClientUtil httpClient;

    public WeatherApiClient(String apiKey) {
        this(apiKey, new HttpClientUtil());
    }

    /**
     * Конструктор с инъекцией зависимости для тестирования и расширяемости
     * 
     * @param apiKey API ключ
     * @param httpClient HTTP клиент
     */
    public WeatherApiClient(String apiKey, HttpClientUtil httpClient) {
        this.apiKey = apiKey;
        this.httpClient = httpClient;
    }

    /**
     * Получает данные о погоде для указанного города
     */
    public OpenWeatherMapResponse fetchWeatherData(String cityName) throws WeatherAPIException, CityNotFoundException {
        try {
            String url = buildApiUrl(cityName);
            logger.info("Fetching weather data from API for city: {}", cityName);
            
            OpenWeatherMapResponse response = httpClient.get(url, OpenWeatherMapResponse.class);
            
            if (response == null) {
                throw new WeatherAPIException("Empty response from weather API");
            }
            
            return response;
            
        } catch (IOException e) {
            String errorMessage = e.getMessage();
            if (errorMessage != null && (errorMessage.contains("404") || errorMessage.contains("not found"))) {
                throw new CityNotFoundException(cityName);
            }
            throw new WeatherAPIException("Failed to fetch weather data: " + e.getMessage(), e);
        }
    }

    private String buildApiUrl(String cityName) throws WeatherAPIException {
        try {
            String encodedCity = URLEncoder.encode(cityName, StandardCharsets.UTF_8);
            return String.format("%s?q=%s&appid=%s&units=metric", API_BASE_URL, encodedCity, apiKey);
        } catch (Exception e) {
            throw new WeatherAPIException("Failed to build API URL: " + e.getMessage(), e);
        }
    }

    public void close() throws IOException {
        httpClient.close();
    }
}

