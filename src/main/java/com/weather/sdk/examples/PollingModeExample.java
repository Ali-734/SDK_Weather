package com.weather.sdk.examples;

import com.weather.sdk.WeatherSDK;
import com.weather.sdk.config.SDKMode;
import com.weather.sdk.exception.CityNotFoundException;
import com.weather.sdk.exception.WeatherSDKException;
import com.weather.sdk.model.WeatherSDKResponse;

/**
 * Пример использования SDK в режиме POLLING
 * 
 * В этом режиме SDK автоматически обновляет данные для всех кэшированных городов
 * каждые 5 минут, обеспечивая нулевую задержку при запросах
 */
public class PollingModeExample {
    public static void main(String[] args) {
        String apiKey = "ac6a464fce53cd9ac0b487fa0e0e7479";
        
        try {
            // Создаем экземпляр SDK в режиме POLLING
            WeatherSDK sdk = WeatherSDK.getInstance(apiKey, SDKMode.POLLING);
            
            // Добавляем города в кэш (данные будут автоматически обновляться)
            System.out.println("Fetching initial weather data for 3 cities...");
            WeatherSDKResponse london = sdk.getWeather("London");
            WeatherSDKResponse paris = sdk.getWeather("Paris");
            WeatherSDKResponse berlin = sdk.getWeather("Berlin");
            
            System.out.println("\nInitial weather data:");
            System.out.println("London: " + london.getTemperature().getTemp() + " C - " + london.getWeather().getDescription());
            System.out.println("Paris: " + paris.getTemperature().getTemp() + " C - " + paris.getWeather().getDescription());
            System.out.println("Berlin: " + berlin.getTemperature().getTemp() + " C - " + berlin.getWeather().getDescription());
            
            System.out.println("\nCached cities count: " + sdk.getCachedCitiesCount());
            System.out.println("SDK is now in polling mode. Data will be updated every 5 minutes.");
            System.out.println("Subsequent requests will return cached data with zero latency.");
            
            // Симулируем запросы - данные будут браться из кэша
            String[] cities = {"London", "Paris", "Berlin"};
            for (int i = 0; i < 3; i++) {
                Thread.sleep(2000); // Ждем 2 секунды
                
                String city = cities[i];
                WeatherSDKResponse weather = sdk.getWeather(city);
                System.out.println("\nRequest #" + (i + 1) + " - " + city + " weather (from cache):");
                System.out.println("Temperature: " + weather.getTemperature().getTemp() + " C");
                System.out.println("Description: " + weather.getWeather().getDescription());
            }
            
            System.out.println("\nNote: Polling service will update cached data every 5 minutes.");
            System.out.println("The example demonstrates that subsequent requests use cached data.");
            
            // Завершаем работу SDK
            sdk.shutdown();
            
        } catch (CityNotFoundException e) {
            System.err.println("City not found: " + e.getMessage());
        } catch (WeatherSDKException e) {
            System.err.println("SDK error: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Interrupted");
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

