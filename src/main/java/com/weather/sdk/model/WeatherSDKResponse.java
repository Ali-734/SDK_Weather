package com.weather.sdk.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Модель ответа SDK в формате, требуемом ТЗ
 */
public class WeatherSDKResponse {
    @JsonProperty("weather")
    private Weather weather;
    
    @JsonProperty("temperature")
    private Temperature temperature;
    
    @JsonProperty("visibility")
    private Integer visibility;
    
    @JsonProperty("wind")
    private Wind wind;
    
    @JsonProperty("datetime")
    private Long datetime;
    
    @JsonProperty("sys")
    private Sys sys;
    
    @JsonProperty("timezone")
    private Integer timezone;
    
    @JsonProperty("name")
    private String name;

    public WeatherSDKResponse() {
    }

    public Weather getWeather() {
        return weather;
    }

    public void setWeather(Weather weather) {
        this.weather = weather;
    }

    public Temperature getTemperature() {
        return temperature;
    }

    public void setTemperature(Temperature temperature) {
        this.temperature = temperature;
    }

    public Integer getVisibility() {
        return visibility;
    }

    public void setVisibility(Integer visibility) {
        this.visibility = visibility;
    }

    public Wind getWind() {
        return wind;
    }

    public void setWind(Wind wind) {
        this.wind = wind;
    }

    public Long getDatetime() {
        return datetime;
    }

    public void setDatetime(Long datetime) {
        this.datetime = datetime;
    }

    public Sys getSys() {
        return sys;
    }

    public void setSys(Sys sys) {
        this.sys = sys;
    }

    public Integer getTimezone() {
        return timezone;
    }

    public void setTimezone(Integer timezone) {
        this.timezone = timezone;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public static class Weather {
        @JsonProperty("main")
        private String main;
        
        @JsonProperty("description")
        private String description;

        public Weather() {
        }

        public Weather(String main, String description) {
            this.main = main;
            this.description = description;
        }

        public String getMain() {
            return main;
        }

        public void setMain(String main) {
            this.main = main;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }
    }

    public static class Temperature {
        @JsonProperty("temp")
        private Double temp;
        
        @JsonProperty("feels_like")
        private Double feelsLike;

        public Temperature() {
        }

        public Temperature(Double temp, Double feelsLike) {
            this.temp = temp;
            this.feelsLike = feelsLike;
        }

        public Double getTemp() {
            return temp;
        }

        public void setTemp(Double temp) {
            this.temp = temp;
        }

        public Double getFeelsLike() {
            return feelsLike;
        }

        public void setFeelsLike(Double feelsLike) {
            this.feelsLike = feelsLike;
        }
    }

    public static class Wind {
        @JsonProperty("speed")
        private Double speed;

        public Wind() {
        }

        public Wind(Double speed) {
            this.speed = speed;
        }

        public Double getSpeed() {
            return speed;
        }

        public void setSpeed(Double speed) {
            this.speed = speed;
        }
    }

    public static class Sys {
        @JsonProperty("sunrise")
        private Long sunrise;
        
        @JsonProperty("sunset")
        private Long sunset;

        public Sys() {
        }

        public Sys(Long sunrise, Long sunset) {
            this.sunrise = sunrise;
            this.sunset = sunset;
        }

        public Long getSunrise() {
            return sunrise;
        }

        public void setSunrise(Long sunrise) {
            this.sunrise = sunrise;
        }

        public Long getSunset() {
            return sunset;
        }

        public void setSunset(Long sunset) {
            this.sunset = sunset;
        }
    }
}

