package com.weather.sdk.service;

import com.weather.sdk.model.OpenWeatherMapResponse;
import com.weather.sdk.model.WeatherSDKResponse;

/**
 * Конвертер для преобразования данных из формата OpenWeatherMap API в формат SDK
 */
public class WeatherDataConverter {

    /**
     * Преобразует ответ от OpenWeatherMap API в формат SDK
     */
    public WeatherSDKResponse convert(OpenWeatherMapResponse apiResponse) {
        WeatherSDKResponse sdkResponse = new WeatherSDKResponse();
        
        convertWeather(apiResponse, sdkResponse);
        convertTemperature(apiResponse, sdkResponse);
        convertVisibility(apiResponse, sdkResponse);
        convertWind(apiResponse, sdkResponse);
        convertDateTime(apiResponse, sdkResponse);
        convertSystem(apiResponse, sdkResponse);
        convertTimezone(apiResponse, sdkResponse);
        convertName(apiResponse, sdkResponse);
        
        return sdkResponse;
    }

    private void convertWeather(OpenWeatherMapResponse apiResponse, WeatherSDKResponse sdkResponse) {
        if (apiResponse.getWeather() != null && apiResponse.getWeather().length > 0) {
            OpenWeatherMapResponse.WeatherInfo weatherInfo = apiResponse.getWeather()[0];
            sdkResponse.setWeather(new WeatherSDKResponse.Weather(
                weatherInfo.getMain(),
                weatherInfo.getDescription()
            ));
        }
    }

    private void convertTemperature(OpenWeatherMapResponse apiResponse, WeatherSDKResponse sdkResponse) {
        if (apiResponse.getMain() != null) {
            sdkResponse.setTemperature(new WeatherSDKResponse.Temperature(
                apiResponse.getMain().getTemp(),
                apiResponse.getMain().getFeelsLike()
            ));
        }
    }

    private void convertVisibility(OpenWeatherMapResponse apiResponse, WeatherSDKResponse sdkResponse) {
        sdkResponse.setVisibility(apiResponse.getVisibility());
    }

    private void convertWind(OpenWeatherMapResponse apiResponse, WeatherSDKResponse sdkResponse) {
        if (apiResponse.getWind() != null) {
            sdkResponse.setWind(new WeatherSDKResponse.Wind(apiResponse.getWind().getSpeed()));
        }
    }

    private void convertDateTime(OpenWeatherMapResponse apiResponse, WeatherSDKResponse sdkResponse) {
        sdkResponse.setDatetime(apiResponse.getDatetime());
    }

    private void convertSystem(OpenWeatherMapResponse apiResponse, WeatherSDKResponse sdkResponse) {
        if (apiResponse.getSys() != null) {
            sdkResponse.setSys(new WeatherSDKResponse.Sys(
                apiResponse.getSys().getSunrise(),
                apiResponse.getSys().getSunset()
            ));
        }
    }

    private void convertTimezone(OpenWeatherMapResponse apiResponse, WeatherSDKResponse sdkResponse) {
        sdkResponse.setTimezone(apiResponse.getTimezone());
    }

    private void convertName(OpenWeatherMapResponse apiResponse, WeatherSDKResponse sdkResponse) {
        sdkResponse.setName(apiResponse.getName());
    }
}

