package com.weather.sdk;

import com.weather.sdk.config.SDKMode;
import com.weather.sdk.exception.CityNotFoundException;
import com.weather.sdk.exception.InvalidAPIKeyException;
import com.weather.sdk.exception.WeatherSDKException;
import com.weather.sdk.model.WeatherSDKResponse;
import com.weather.sdk.service.PollingService;
import com.weather.sdk.service.WeatherApiClient;
import com.weather.sdk.service.WeatherCacheManager;
import com.weather.sdk.service.WeatherDataConverter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * SDK для работы с OpenWeatherMap API
 * 
 * Режимы работы:
 * - ON_DEMAND: обновление данных только по запросу
 * - POLLING: периодическое обновление данных для всех кэшированных городов
 */
public class WeatherSDK {
    private static final Logger logger = LoggerFactory.getLogger(WeatherSDK.class);
    
    // Singleton registry для управления экземплярами по API ключам
    private static final ConcurrentHashMap<String, WeatherSDK> instances = new ConcurrentHashMap<>();
    private static final ReentrantReadWriteLock registryLock = new ReentrantReadWriteLock();
    
    private final SDKMode mode;
    private final WeatherApiClient apiClient;
    private final WeatherDataConverter converter;
    private final WeatherCacheManager cacheManager;
    private final PollingService pollingService;
    
    private volatile boolean isShutdown = false;

    /**
     * Создает или возвращает существующий экземпляр SDK для указанного API ключа
     * 
     * @param apiKey API ключ для OpenWeatherMap
     * @param mode режим работы SDK (ON_DEMAND или POLLING)
     * @return экземпляр SDK
     * @throws InvalidAPIKeyException если API ключ пустой или null
     * @throws WeatherSDKException если экземпляр с таким ключом уже существует
     */
    public static WeatherSDK getInstance(String apiKey, SDKMode mode) throws WeatherSDKException {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new InvalidAPIKeyException("API key cannot be null or empty");
        }
        
        registryLock.writeLock().lock();
        try {
            WeatherSDK existing = instances.get(apiKey);
            if (existing != null && !existing.isShutdown) {
                throw new WeatherSDKException("SDK instance with this API key already exists. Use deleteInstance() to remove it first.");
            }
            
            WeatherSDK instance = new WeatherSDK(apiKey, mode);
            instances.put(apiKey, instance);
            logger.info("Created new SDK instance for API key: {}", maskApiKey(apiKey));
            return instance;
        } finally {
            registryLock.writeLock().unlock();
        }
    }

    /**
     * Удаляет экземпляр SDK для указанного API ключа
     * 
     * @param apiKey API ключ
     * @return true если экземпляр был удален, false если не найден
     */
    public static boolean deleteInstance(String apiKey) {
        registryLock.writeLock().lock();
        try {
            WeatherSDK instance = instances.remove(apiKey);
            if (instance != null) {
                instance.shutdown();
                logger.info("Deleted SDK instance for API key: {}", maskApiKey(apiKey));
                return true;
            }
            return false;
        } finally {
            registryLock.writeLock().unlock();
        }
    }

    /**
     * Получает существующий экземпляр SDK для указанного API ключа
     * 
     * @param apiKey API ключ
     * @return экземпляр SDK или null если не найден
     */
    public static WeatherSDK getExistingInstance(String apiKey) {
        registryLock.readLock().lock();
        try {
            return instances.get(apiKey);
        } finally {
            registryLock.readLock().unlock();
        }
    }

    private WeatherSDK(String apiKey, SDKMode mode) {
        this(apiKey, mode, new WeatherApiClient(apiKey), new WeatherDataConverter(), new WeatherCacheManager());
    }

    /**
     * Конструктор с инъекцией зависимостей для тестирования и расширяемости
     * 
     * @param apiKey API ключ
     * @param mode режим работы
     * @param apiClient клиент API
     * @param converter конвертер данных
     * @param cacheManager менеджер кэша
     */
    WeatherSDK(String apiKey, SDKMode mode, WeatherApiClient apiClient, 
               WeatherDataConverter converter, WeatherCacheManager cacheManager) {
        this.mode = mode;
        this.apiClient = apiClient;
        this.converter = converter;
        this.cacheManager = cacheManager;
        this.pollingService = new PollingService(apiClient, converter, cacheManager, apiKey);
        
        if (mode == SDKMode.POLLING) {
            pollingService.start();
        }
        
        logger.info("Initialized WeatherSDK in {} mode", mode);
    }

    /**
     * Получает информацию о погоде для указанного города
     * 
     * @param cityName название города
     * @return данные о погоде в формате SDK
     * @throws WeatherSDKException если произошла ошибка
     * @throws CityNotFoundException если город не найден
     */
    public WeatherSDKResponse getWeather(String cityName) throws WeatherSDKException, CityNotFoundException {
        validateState();
        validateCityName(cityName);
        
        String normalizedCityName = cityName.trim();
        
        // Проверяем кэш
        WeatherSDKResponse cached = cacheManager.get(normalizedCityName);
        if (cached != null) {
            return cached;
        }
        
        // Если данных нет в кэше или они устарели, запрашиваем из API
        return fetchAndCacheWeather(normalizedCityName);
    }

    private void validateState() throws WeatherSDKException {
        if (isShutdown) {
            throw new WeatherSDKException("SDK instance has been shut down");
        }
    }

    private void validateCityName(String cityName) throws WeatherSDKException {
        if (cityName == null || cityName.trim().isEmpty()) {
            throw new WeatherSDKException("City name cannot be null or empty");
        }
    }

    private WeatherSDKResponse fetchAndCacheWeather(String cityName) throws WeatherSDKException, CityNotFoundException {
        var apiResponse = apiClient.fetchWeatherData(cityName);
        var sdkResponse = converter.convert(apiResponse);
        cacheManager.put(cityName, sdkResponse);
        return sdkResponse;
    }

    /**
     * Завершает работу SDK и освобождает ресурсы
     */
    public void shutdown() {
        if (isShutdown) {
            return;
        }
        
        isShutdown = true;
        
        pollingService.stop();
        
        try {
            apiClient.close();
        } catch (IOException e) {
            logger.warn("Error closing API client", e);
        }
        
        cacheManager.clear();
        logger.info("WeatherSDK shutdown completed");
    }

    /**
     * Получает текущий режим работы SDK
     */
    public SDKMode getMode() {
        return mode;
    }

    /**
     * Получает количество кэшированных городов
     */
    public int getCachedCitiesCount() {
        return cacheManager.size();
    }

    private static String maskApiKey(String apiKey) {
        if (apiKey == null || apiKey.length() <= 4) {
            return "****";
        }
        return apiKey.substring(0, 4) + "****";
    }
}
