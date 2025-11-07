package com.weather.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Простой утилитный класс для выполнения HTTP GET запросов
 */
public class HttpClientUtil implements AutoCloseable {
    private static final Logger logger = LoggerFactory.getLogger(HttpClientUtil.class);
    
    private final ObjectMapper objectMapper;
    private final CloseableHttpClient httpClient;

    public HttpClientUtil() {
        this.objectMapper = new ObjectMapper();
        this.httpClient = HttpClients.createDefault();
    }

    /**
     * Выполняет GET запрос и возвращает результат в виде объекта указанного типа
     */
    public <T> T get(String url, Class<T> responseClass) throws IOException {
        logger.debug("Making GET request to: {}", url);
        
        HttpGet request = new HttpGet(url);
        request.setHeader("Accept", "application/json");

        return httpClient.execute(request, response -> {
            int statusCode = response.getCode();
            if (statusCode < 200 || statusCode >= 300) {
                String message = String.format("HTTP request failed. Status: %d, URL: %s", statusCode, url);
                logger.error(message);
                throw new IOException(message);
            }
            
            String jsonString = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
            T result = objectMapper.readValue(jsonString, responseClass);
            logger.debug("Successfully received response from: {}", url);
            return result;
        });
    }

    /**
     * Выполняет GET запрос с одним параметром
     */
    public <T> T getWithParam(String baseUrl, String paramName, String paramValue, Class<T> responseClass) throws IOException {
        String encodedValue = URLEncoder.encode(paramValue, StandardCharsets.UTF_8);
        String url = baseUrl + "?" + URLEncoder.encode(paramName, StandardCharsets.UTF_8) + "=" + encodedValue;
        return get(url, responseClass);
    }

    @Override
    public void close() throws IOException {
        httpClient.close();
    }
}
