# Weather SDK

SDK для работы с OpenWeatherMap API, предоставляющий простой и удобный интерфейс для получения данных о погоде с поддержкой кэширования и двух режимов работы.

## Описание

Weather SDK - это библиотека для Java, которая упрощает работу с OpenWeatherMap API. SDK предоставляет:

- **Кэширование данных** - автоматическое кэширование погодных данных на 10 минут
- **Два режима работы** - on-demand (по запросу) и polling (периодическое обновление)
- **Управление экземплярами** - работа с несколькими API ключами одновременно
- **Обработка ошибок** - детальные исключения для различных сценариев
- **Ограничение памяти** - автоматическое управление кэшем (максимум 10 городов)

## Требования

- Java 11 или выше
- Maven 3.6+
- API ключ от OpenWeatherMap (получить можно на [openweathermap.org](https://openweathermap.org/api))

## Установка

```bash
# Клонируйте репозиторий
git clone https://github.com/Ali-734/SDK_Weather.git
cd SDK_Weather

# Соберите проект
mvn clean package

# Запустите приложение
java -jar target/weather-sdk-1.0.0.jar
```

## Быстрый старт

### Запуск приложения

```bash
# Запуск с API ключом по умолчанию
java -jar target/weather-sdk-1.0.0.jar

# Запуск с указанием API ключа через системную переменную
java -Dapi.key=your-api-key -jar target/weather-sdk-1.0.0.jar

# Запуск с указанием API ключа через переменную окружения
export WEATHER_API_KEY=your-api-key
java -jar target/weather-sdk-1.0.0.jar
```

### Визуализация

После запуска приложения откройте в браузере:

```
http://localhost:8080
```

На странице доступен интерфейс для поиска погоды по названию города.

### Тестирование базового функционала

Проект содержит примеры использования SDK в пакете `com.weather.sdk.examples`:

**Базовое использование:**
```bash

# Windows PowerShell
mvn compile exec:java '-Dexec.mainClass=com.weather.sdk.examples.BasicUsageExample'
```

**Режим polling:**
```bash

# Windows PowerShell
mvn compile exec:java '-Dexec.mainClass=com.weather.sdk.examples.PollingModeExample'
```

**Обработка ошибок:**
```bash

# Windows PowerShell
mvn compile exec:java '-Dexec.mainClass=com.weather.sdk.examples.ErrorHandlingExample'
```

**Работа с несколькими экземплярами:**
```bash

# Windows PowerShell
mvn compile exec:java '-Dexec.mainClass=com.weather.sdk.examples.MultipleInstancesExample'
```

## Режимы работы

### ON_DEMAND (по запросу)

Данные обновляются только при явном запросе пользователя:

```java
WeatherSDK sdk = WeatherSDK.getInstance(apiKey, SDKMode.ON_DEMAND);
WeatherSDKResponse weather = sdk.getWeather("London");
```

### POLLING (периодическое обновление)

SDK автоматически обновляет данные для всех кэшированных городов каждые 5 минут, обеспечивая нулевую задержку при запросах:

```java
WeatherSDK sdk = WeatherSDK.getInstance(apiKey, SDKMode.POLLING);
sdk.getWeather("London");  // Первый запрос - загрузка из API
sdk.getWeather("London");  // Последующие запросы - из кэша (нулевая задержка)
```

## Формат ответа

SDK возвращает данные в следующем JSON формате:

```json
{
  "weather": {
    "main": "Clouds",
    "description": "scattered clouds"
  },
  "temperature": {
    "temp": 269.6,
    "feels_like": 267.57
  },
  "visibility": 10000,
  "wind": {
    "speed": 1.38
  },
  "datetime": 1675744800,
  "sys": {
    "sunrise": 1675751262,
    "sunset": 1675787560
  },
  "timezone": 3600,
  "name": "Zocca"
}
```

## Используемые технологии

- **Java 11** - язык программирования
- **Maven** - система сборки проекта
- **Jackson 2.15.2** - работа с JSON
- **SLF4J 1.7.36** - логирование
- **Apache HttpClient 5.1.3** - HTTP клиент
- **Bootstrap 5.3.0** - UI фреймворк для веб-интерфейса

## Структура проекта

```
src/main/java/com/weather/
├── sdk/
│   ├── WeatherSDK.java              # Основной класс SDK
│   ├── WeatherSDKApplication.java    # Точка входа приложения
│   ├── config/
│   │   └── SDKMode.java             # Режимы работы SDK
│   ├── exception/                   # Исключения SDK
│   │   ├── WeatherSDKException.java
│   │   ├── CityNotFoundException.java
│   │   ├── InvalidAPIKeyException.java
│   │   └── WeatherAPIException.java
│   ├── model/                       # Модели данных
│   │   ├── WeatherSDKResponse.java
│   │   └── OpenWeatherMapResponse.java
│   ├── service/                     # Сервисы
│   │   ├── WeatherApiClient.java    # Клиент для работы с API
│   │   ├── WeatherCacheManager.java # Менеджер кэширования
│   │   ├── WeatherDataConverter.java # Конвертер данных
│   │   └── PollingService.java      # Сервис polling режима
│   ├── cache/
│   │   └── CachedWeatherData.java   # Кэшированные данные
│   ├── server/
│   │   └── WeatherSDKServer.java    # HTTP сервер
│   └── examples/                    # Примеры использования
│       ├── BasicUsageExample.java
│       ├── PollingModeExample.java
│       ├── ErrorHandlingExample.java
│       └── MultipleInstancesExample.java
└── util/
    └── HttpClientUtil.java          # Утилита для HTTP запросов
```
