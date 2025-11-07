package com.weather.sdk.exception;

/**
 * Исключение для ошибок при обращении к OpenWeatherMap API
 */
public class WeatherAPIException extends WeatherSDKException {
    public WeatherAPIException(String message) {
        super(message);
    }

    public WeatherAPIException(String message, Throwable cause) {
        super(message, cause);
    }
}

