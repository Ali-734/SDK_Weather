package com.weather.sdk.examples;

import com.weather.sdk.WeatherSDK;
import com.weather.sdk.config.SDKMode;
import com.weather.sdk.exception.WeatherSDKException;
import com.weather.sdk.model.WeatherSDKResponse;

/**
 * Пример работы с несколькими экземплярами SDK для разных API ключей
 * 
 * Демонстрирует singleton паттерн: нельзя создать два экземпляра с одним ключом,
 * но можно работать с разными ключами одновременно
 */
public class MultipleInstancesExample {
    public static void main(String[] args) {
        String apiKey1 = "5e68ddcd549954c3bad90f91ae7331c8";
        String apiKey2 = "ac6a464fce53cd9ac0b487fa0e0e7479";
        
        try {
            // Создаем первый экземпляр SDK
            WeatherSDK sdk1 = WeatherSDK.getInstance(apiKey1, SDKMode.ON_DEMAND);
            System.out.println("Created SDK instance 1");
            
            // Пытаемся создать второй экземпляр с тем же ключом - это вызовет ошибку
            try {
                WeatherSDK.getInstance(apiKey1, SDKMode.ON_DEMAND);
                System.err.println("ERROR: Should not be able to create duplicate instance!");
            } catch (WeatherSDKException e) {
                System.out.println("Correctly prevented duplicate instance: " + e.getMessage());
            }
            
            // Создаем экземпляр с другим ключом - это разрешено
            WeatherSDK sdk2 = WeatherSDK.getInstance(apiKey2, SDKMode.POLLING);
            System.out.println("Created SDK instance 2 with different API key");
            
            // Используем оба экземпляра
            WeatherSDKResponse weather1 = sdk1.getWeather("Moscow");
            System.out.println("SDK1 - Moscow: " + weather1.getTemperature().getTemp() + "°C");
            
            WeatherSDKResponse weather2 = sdk2.getWeather("London");
            System.out.println("SDK2 - London: " + weather2.getTemperature().getTemp() + "°C");
            
            // Удаляем первый экземпляр
            WeatherSDK.deleteInstance(apiKey1);
            System.out.println("Deleted SDK instance 1");
            
            // Теперь можно создать новый экземпляр с тем же ключом
            WeatherSDK sdk1New = WeatherSDK.getInstance(apiKey1, SDKMode.ON_DEMAND);
            System.out.println("Created new SDK instance 1 after deletion");
            
            // Завершаем работу
            sdk1New.shutdown();
            sdk2.shutdown();
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

