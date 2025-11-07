package com.weather.sdk.server;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.weather.sdk.WeatherSDK;
import com.weather.sdk.config.SDKMode;
import com.weather.sdk.exception.CityNotFoundException;
import com.weather.sdk.exception.WeatherSDKException;
import com.weather.sdk.model.WeatherSDKResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * HTTP сервер для демонстрации Weather SDK
 */
public class WeatherSDKServer {
    private static final Logger logger = LoggerFactory.getLogger(WeatherSDKServer.class);
    private static final int PORT = 8080;
    private static final int THREAD_POOL_SIZE = 10;
    
    private final WeatherSDK sdk;
    private final ObjectMapper objectMapper;
    private final ExecutorService executorService;
    private ServerSocket serverSocket;
    private volatile boolean running = false;

    public WeatherSDKServer(String apiKey) throws WeatherSDKException {
        logger.info("Initializing WeatherSDKServer with API key: {}", maskApiKey(apiKey));
        try {
            this.sdk = WeatherSDK.getInstance(apiKey, SDKMode.ON_DEMAND);
            logger.info("SDK instance created successfully");
        } catch (WeatherSDKException e) {
            logger.error("Failed to create SDK instance: {}", e.getMessage());
            throw e;
        }
        this.objectMapper = new ObjectMapper();
        this.executorService = Executors.newFixedThreadPool(THREAD_POOL_SIZE);
        logger.info("WeatherSDKServer initialized");
    }
    
    private String maskApiKey(String apiKey) {
        if (apiKey == null || apiKey.length() <= 4) {
            return "****";
        }
        return apiKey.substring(0, 4) + "****";
    }

    public void start() throws IOException {
        logger.info("Attempting to start server on port {}", PORT);
        try {
            serverSocket = new ServerSocket(PORT);
            running = true;
            System.out.println("========================================");
            System.out.println("Weather SDK HTTP server started!");
            System.out.println("Port: " + PORT);
            System.out.println("Open in browser: http://localhost:" + PORT);
            System.out.println("API endpoint: http://localhost:" + PORT + "/weather?city=Moscow");
            System.out.println("========================================");
            System.out.println("Server is running. Press Ctrl+C to stop.");
            logger.info("========================================");
            logger.info("Weather SDK HTTP server started!");
            logger.info("Port: {}", PORT);
            logger.info("Open in browser: http://localhost:{}", PORT);
            logger.info("API endpoint: http://localhost:{}/weather?city=Moscow", PORT);
            logger.info("========================================");
            logger.info("Server is running and waiting for connections...");
            
            while (running) {
                try {
                    logger.debug("Waiting for client connection...");
                    Socket clientSocket = serverSocket.accept();
                    logger.info("New client connected from: {}", clientSocket.getRemoteSocketAddress());
                    executorService.submit(() -> handleRequest(clientSocket));
                } catch (IOException e) {
                    if (running) {
                        logger.error("Error accepting client connection", e);
                    }
                }
            }
        } catch (IOException e) {
            logger.error("Failed to start server on port {}: {}", PORT, e.getMessage(), e);
            System.err.println("ERROR: Failed to start server on port " + PORT);
            System.err.println("Error: " + e.getMessage());
            if (e.getMessage() != null && e.getMessage().contains("Address already in use")) {
                System.err.println("Port " + PORT + " is already in use. Please stop the other application or change the port.");
            }
            throw e;
        }
    }

    public void stop() {
        running = false;
        logger.info("Stopping HTTP server...");
        
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            logger.error("Error closing server socket", e);
        }
        
        executorService.shutdown();
        sdk.shutdown();
        logger.info("HTTP server stopped");
    }

    private void handleRequest(Socket clientSocket) {
        PrintWriter writer = null;
        try {
            writer = new PrintWriter(clientSocket.getOutputStream(), true);
            BufferedReader reader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            
            String requestLine = reader.readLine();
            if (requestLine == null || requestLine.trim().isEmpty()) {
                logger.warn("Empty request received");
                return;
            }
            
            logger.info("Received request: {}", requestLine);
            System.out.println(">>> Request: " + requestLine);
            
            String[] requestParts = requestLine.split("\\s+");
            if (requestParts.length < 2 || !"GET".equals(requestParts[0])) {
                logger.warn("Invalid request method: {}", requestLine);
                sendErrorResponse(writer, 400, "Bad Request");
                return;
            }
            
            String path = requestParts[1];
            logger.info("Request path: {}", path);
            
            // Читаем остальные заголовки до пустой строки
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    break;
                }
            }
            
            if (path.startsWith("/weather")) {
                logger.info("Handling weather request for path: {}", path);
                handleWeatherRequest(path, writer);
            } else if (path.equals("/") || path.equals("/index.html")) {
                logger.info("Serving index.html");
                handleStaticFile(writer);
            } else {
                logger.warn("Path not found: {}", path);
                sendErrorResponse(writer, 404, "Not Found: " + path);
            }
            
        } catch (Exception e) {
            logger.error("Error handling request", e);
            System.err.println("ERROR handling request: " + e.getMessage());
            e.printStackTrace();
            if (writer != null) {
                try {
                    sendErrorResponse(writer, 500, "Internal Server Error: " + e.getMessage());
                } catch (Exception ex) {
                    logger.error("Error sending error response", ex);
                }
            }
        } finally {
            try {
                if (clientSocket != null && !clientSocket.isClosed()) {
                    clientSocket.close();
                }
            } catch (IOException e) {
                logger.error("Error closing client socket", e);
            }
        }
    }

    private void handleWeatherRequest(String path, PrintWriter writer) {
        try {
            Map<String, String> queryParams = parseQueryParams(path);
            String city = queryParams.get("city");
            
            if (city == null || city.trim().isEmpty()) {
                sendErrorResponse(writer, 400, "City parameter is required");
                return;
            }
            
            city = URLDecoder.decode(city, StandardCharsets.UTF_8);
            logger.info("Processing weather request for city: {}", city);
            
            WeatherSDKResponse weather = sdk.getWeather(city);
            
            String jsonResponse = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(weather);
            sendJsonResponse(writer, jsonResponse);
            
        } catch (CityNotFoundException e) {
            logger.warn("City not found: {}", e.getMessage());
            sendErrorResponse(writer, 404, "City not found: " + e.getMessage());
        } catch (WeatherSDKException e) {
            logger.error("SDK error", e);
            sendErrorResponse(writer, 500, "SDK Error: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Error processing weather request", e);
            sendErrorResponse(writer, 500, "Internal Server Error: " + e.getMessage());
        }
    }

    private void handleStaticFile(PrintWriter writer) {
        try {
            String html = getIndexHtml();
            writer.println("HTTP/1.1 200 OK");
            writer.println("Content-Type: text/html; charset=UTF-8");
            writer.println("Content-Length: " + html.getBytes(StandardCharsets.UTF_8).length);
            writer.println();
            writer.println(html);
        } catch (Exception e) {
            logger.error("Error serving static file", e);
            sendErrorResponse(writer, 500, "Internal Server Error");
        }
    }

    private String getIndexHtml() throws IOException {
        InputStream is = getClass().getClassLoader().getResourceAsStream("static/index.html");
        if (is == null) {
            // Попробуем альтернативный путь
            is = getClass().getResourceAsStream("/static/index.html");
        }
        if (is == null) {
            throw new IOException("Cannot find index.html in resources");
        }
        
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
            return sb.toString();
        }
    }

    private Map<String, String> parseQueryParams(String path) {
        Map<String, String> params = new HashMap<>();
        int queryIndex = path.indexOf('?');
        if (queryIndex >= 0 && queryIndex < path.length() - 1) {
            String query = path.substring(queryIndex + 1);
            String[] pairs = query.split("&");
            for (String pair : pairs) {
                int eqIndex = pair.indexOf('=');
                if (eqIndex > 0) {
                    String key = URLDecoder.decode(pair.substring(0, eqIndex), StandardCharsets.UTF_8);
                    String value = URLDecoder.decode(pair.substring(eqIndex + 1), StandardCharsets.UTF_8);
                    params.put(key, value);
                }
            }
        }
        return params;
    }

    private void sendJsonResponse(PrintWriter writer, String json) {
        writer.println("HTTP/1.1 200 OK");
        writer.println("Content-Type: application/json; charset=UTF-8");
        writer.println("Access-Control-Allow-Origin: *");
        writer.println("Content-Length: " + json.getBytes(StandardCharsets.UTF_8).length);
        writer.println();
        writer.println(json);
    }

    private void sendErrorResponse(PrintWriter writer, int statusCode, String message) {
        String response = String.format("{\"error\":\"%s\",\"status\":%d}", message, statusCode);
        writer.println("HTTP/1.1 " + statusCode + " " + getStatusText(statusCode));
        writer.println("Content-Type: application/json; charset=UTF-8");
        writer.println("Access-Control-Allow-Origin: *");
        writer.println("Content-Length: " + response.getBytes(StandardCharsets.UTF_8).length);
        writer.println();
        writer.println(response);
    }

    private String getStatusText(int statusCode) {
        switch (statusCode) {
            case 400: return "Bad Request";
            case 404: return "Not Found";
            case 500: return "Internal Server Error";
            default: return "Error";
        }
    }
}

