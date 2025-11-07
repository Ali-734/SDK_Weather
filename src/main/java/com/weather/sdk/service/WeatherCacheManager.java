package com.weather.sdk.service;

import com.weather.sdk.cache.CachedWeatherData;
import com.weather.sdk.model.WeatherSDKResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Менеджер кэширования данных о погоде
 */
public class WeatherCacheManager {
    private static final Logger logger = LoggerFactory.getLogger(WeatherCacheManager.class);
    private static final int CACHE_TTL_MINUTES = 10;
    private static final int MAX_CACHED_CITIES = 10;
    
    private final Map<String, CachedWeatherData> cache;
    private final ReentrantReadWriteLock cacheLock;

    public WeatherCacheManager() {
        this.cache = new ConcurrentHashMap<>();
        this.cacheLock = new ReentrantReadWriteLock();
    }

    /**
     * Получает данные из кэша, если они актуальны
     */
    public WeatherSDKResponse get(String cityName) {
        String normalizedKey = normalizeCityName(cityName);
        
        cacheLock.readLock().lock();
        try {
            CachedWeatherData cached = cache.get(normalizedKey);
            if (cached != null && !cached.isExpired(CACHE_TTL_MINUTES)) {
                logger.debug("Returning cached weather data for city: {}", cityName);
                return cached.getWeatherData();
            }
            return null;
        } finally {
            cacheLock.readLock().unlock();
        }
    }

    /**
     * Сохраняет данные в кэш
     */
    public void put(String cityName, WeatherSDKResponse weatherData) {
        cacheLock.writeLock().lock();
        try {
            if (cache.size() >= MAX_CACHED_CITIES) {
                removeOldestEntry();
            }
            
            String normalizedKey = normalizeCityName(cityName);
            cache.put(normalizedKey, new CachedWeatherData(weatherData, cityName));
            logger.debug("Cached weather data for city: {}", cityName);
        } finally {
            cacheLock.writeLock().unlock();
        }
    }

    /**
     * Получает все ключи кэша (для polling режима)
     */
    public String[] getCachedCityNames() {
        cacheLock.readLock().lock();
        try {
            return cache.values().stream()
                    .map(CachedWeatherData::getCityName)
                    .distinct()
                    .toArray(String[]::new);
        } finally {
            cacheLock.readLock().unlock();
        }
    }

    /**
     * Получает количество кэшированных городов
     */
    public int size() {
        cacheLock.readLock().lock();
        try {
            return cache.size();
        } finally {
            cacheLock.readLock().unlock();
        }
    }

    /**
     * Очищает кэш
     */
    public void clear() {
        cacheLock.writeLock().lock();
        try {
            cache.clear();
        } finally {
            cacheLock.writeLock().unlock();
        }
    }

    private void removeOldestEntry() {
        String oldestKey = null;
        LocalDateTime oldestTime = null;
        
        for (Map.Entry<String, CachedWeatherData> entry : cache.entrySet()) {
            LocalDateTime cachedAt = entry.getValue().getCachedAt();
            if (oldestTime == null || cachedAt.isBefore(oldestTime)) {
                oldestTime = cachedAt;
                oldestKey = entry.getKey();
            }
        }
        
        if (oldestKey != null) {
            cache.remove(oldestKey);
            logger.debug("Removed oldest cached entry: {}", oldestKey);
        }
    }

    /**
     * Нормализует название города для использования в качестве ключа кэша
     * 
     * @param cityName название города
     * @return нормализованное название
     */
    private String normalizeCityName(String cityName) {
        if (cityName == null) {
            return "";
        }
        return cityName.trim().toLowerCase();
    }
}

