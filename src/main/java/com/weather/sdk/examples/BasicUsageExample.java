package com.weather.sdk.examples;

import com.weather.sdk.WeatherSDK;
import com.weather.sdk.config.SDKMode;
import com.weather.sdk.exception.CityNotFoundException;
import com.weather.sdk.exception.WeatherSDKException;
import com.weather.sdk.model.WeatherSDKResponse;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Базовый пример использования SDK
 */
public class BasicUsageExample {
    public static void main(String[] args) {
        // ВАЖНО: Замените на ваш реальный API ключ от OpenWeatherMap
        String apiKey = "ac6a464fce53cd9ac0b487fa0e0e7479";
        
        try {
            // Создаем экземпляр SDK в режиме ON_DEMAND
            WeatherSDK sdk = WeatherSDK.getInstance(apiKey, SDKMode.ON_DEMAND);
            
            // Получаем погоду для города
            WeatherSDKResponse weather = sdk.getWeather("Moscow");
            
            // Выводим результат в JSON формате
            ObjectMapper mapper = new ObjectMapper();
            String json = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(weather);
            System.out.println("Weather data for Moscow:");
            System.out.println(json);
            
            // Завершаем работу SDK
            sdk.shutdown();
            
        } catch (CityNotFoundException e) {
            System.err.println("City not found: " + e.getMessage());
        } catch (WeatherSDKException e) {
            System.err.println("SDK error: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

