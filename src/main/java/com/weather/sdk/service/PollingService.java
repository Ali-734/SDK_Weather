package com.weather.sdk.service;

import com.weather.sdk.exception.WeatherSDKException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Служба для периодического обновления данных о погоде в режиме POLLING
 */
public class PollingService {
    private static final Logger logger = LoggerFactory.getLogger(PollingService.class);
    private static final int POLLING_INTERVAL_MINUTES = 5;
    
    private final WeatherApiClient apiClient;
    private final WeatherDataConverter converter;
    private final WeatherCacheManager cacheManager;
    private final String apiKey;
    private ScheduledExecutorService executor;

    public PollingService(WeatherApiClient apiClient, 
                         WeatherDataConverter converter,
                         WeatherCacheManager cacheManager,
                         String apiKey) {
        this.apiClient = apiClient;
        this.converter = converter;
        this.cacheManager = cacheManager;
        this.apiKey = apiKey;
    }

    /**
     * Запускает периодическое обновление данных
     */
    public void start() {
        executor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "WeatherSDK-Polling-" + maskApiKey(apiKey));
            t.setDaemon(true);
            return t;
        });
        
        executor.scheduleAtFixedRate(this::updateAllCachedCities, 
                POLLING_INTERVAL_MINUTES, 
                POLLING_INTERVAL_MINUTES, 
                TimeUnit.MINUTES);
        
        logger.info("Started polling mode with interval: {} minutes", POLLING_INTERVAL_MINUTES);
    }

    /**
     * Останавливает периодическое обновление
     */
    public void stop() {
        if (executor != null) {
            executor.shutdown();
            try {
                if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                }
            } catch (InterruptedException e) {
                executor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }

    private void updateAllCachedCities() {
        logger.debug("Polling: updating weather data for all cached cities");
        
        String[] cityNames = cacheManager.getCachedCityNames();
        for (String cityName : cityNames) {
            try {
                var apiResponse = apiClient.fetchWeatherData(cityName);
                var sdkResponse = converter.convert(apiResponse);
                cacheManager.put(cityName, sdkResponse);
            } catch (WeatherSDKException e) {
                logger.warn("Failed to update weather data for city {} during polling: {}", 
                          cityName, e.getMessage());
            }
        }
    }

    private String maskApiKey(String apiKey) {
        if (apiKey == null || apiKey.length() <= 4) {
            return "****";
        }
        return apiKey.substring(0, 4) + "****";
    }
}

