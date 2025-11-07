package com.weather.sdk.examples;

import com.weather.sdk.WeatherSDK;
import com.weather.sdk.config.SDKMode;
import com.weather.sdk.exception.CityNotFoundException;
import com.weather.sdk.exception.InvalidAPIKeyException;
import com.weather.sdk.exception.WeatherAPIException;
import com.weather.sdk.exception.WeatherSDKException;

/**
 * Пример обработки ошибок в SDK
 */
public class ErrorHandlingExample {
    public static void main(String[] args) {
        // Пример 1: Невалидный API ключ
        try {
            WeatherSDK.getInstance(null, SDKMode.ON_DEMAND);
        } catch (InvalidAPIKeyException e) {
            System.out.println("Caught InvalidAPIKeyException: " + e.getMessage());
        } catch (WeatherSDKException e) {
            System.out.println("Caught WeatherSDKException: " + e.getMessage());
        }
        
        // Пример 2: Город не найден
        String apiKey = "ac6a464fce53cd9ac0b487fa0e0e7479";
        try {
            WeatherSDK sdk = WeatherSDK.getInstance(apiKey, SDKMode.ON_DEMAND);
            sdk.getWeather("NonExistentCity12345");
        } catch (CityNotFoundException e) {
            System.out.println("Caught CityNotFoundException: " + e.getMessage());
        } catch (WeatherSDKException e) {
            System.out.println("Caught WeatherSDKException: " + e.getMessage());
        }
        
        // Пример 3: Ошибка API (невалидный ключ)
        try {
            WeatherSDK sdk = WeatherSDK.getInstance("invalid_key", SDKMode.ON_DEMAND);
            sdk.getWeather("Moscow");
        } catch (WeatherAPIException e) {
            System.out.println("Caught WeatherAPIException: " + e.getMessage());
        } catch (WeatherSDKException e) {
            System.out.println("Caught WeatherSDKException: " + e.getMessage());
        }
        
        // Пример 4: Общая обработка ошибок
        try {
            WeatherSDK sdk = WeatherSDK.getInstance(apiKey, SDKMode.ON_DEMAND);
            sdk.getWeather(""); // Пустое имя города
        } catch (WeatherSDKException e) {
            System.out.println("Caught WeatherSDKException: " + e.getMessage());
        }
    }
}

