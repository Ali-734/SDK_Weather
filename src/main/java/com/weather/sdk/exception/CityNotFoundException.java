package com.weather.sdk.exception;

/**
 * Исключение когда город не найден
 */
public class CityNotFoundException extends WeatherSDKException {
    public CityNotFoundException(String cityName) {
        super("City not found: " + cityName);
    }
}

