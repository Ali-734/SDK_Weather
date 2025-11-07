package com.weather.sdk;

import com.weather.sdk.exception.WeatherSDKException;
import com.weather.sdk.server.WeatherSDKServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * Главный класс для запуска веб-сервера с Weather SDK
 */
public class WeatherSDKApplication {
    private static final Logger logger = LoggerFactory.getLogger(WeatherSDKApplication.class);
    
    // API ключ - можно задать через системную переменную или переменную окружения
    private static final String DEFAULT_API_KEY = "ac6a464fce53cd9ac0b487fa0e0e7479";

    public static void main(String[] args) {
        String apiKey = System.getProperty("api.key", 
                           System.getenv("WEATHER_API_KEY") != null ? 
                           System.getenv("WEATHER_API_KEY") : DEFAULT_API_KEY);
        
        logger.info("Starting Weather SDK Application");
        logger.info("Using API key: {}", maskApiKey(apiKey));
        
        // Удаляем существующий экземпляр SDK, если он есть
        WeatherSDK existingSdk = WeatherSDK.getExistingInstance(apiKey);
        if (existingSdk != null) {
            logger.info("Found existing SDK instance, deleting it...");
            WeatherSDK.deleteInstance(apiKey);
        }
        
        WeatherSDKServer server;
        try {
            logger.info("Creating WeatherSDKServer...");
            server = new WeatherSDKServer(apiKey);
            logger.info("WeatherSDKServer created successfully");
        } catch (WeatherSDKException e) {
            logger.error("Failed to initialize SDK: {}", e.getMessage(), e);
            System.exit(1);
            return;
        } catch (Exception e) {
            logger.error("Unexpected error creating server: {}", e.getMessage(), e);
            System.exit(1);
            return;
        }
        
        // Добавляем обработчик для graceful shutdown
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            logger.info("Shutdown signal received");
            server.stop();
        }));
        
        try {
            server.start();
        } catch (IOException e) {
            logger.error("Failed to start HTTP server", e);
            System.exit(1);
        }
    }
    
    private static String maskApiKey(String apiKey) {
        if (apiKey == null || apiKey.length() <= 4) {
            return "****";
        }
        return apiKey.substring(0, 4) + "****";
    }
}

