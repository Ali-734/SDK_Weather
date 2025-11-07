package com.weather.sdk.config;

/**
 * Режим работы SDK
 */
public enum SDKMode {
    /**
     * Обновление данных только по запросу пользователя
     */
    ON_DEMAND,
    
    /**
     * Периодическое обновление данных для всех кэшированных городов
     */
    POLLING
}

