package com.weather.sdk.exception;

/**
 * Исключение для невалидного API ключа
 */
public class InvalidAPIKeyException extends WeatherSDKException {
    public InvalidAPIKeyException(String message) {
        super(message);
    }
}

