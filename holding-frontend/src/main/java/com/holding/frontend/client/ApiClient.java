package com.holding.frontend.client;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * Cliente HTTP centralizado para comunicarse con la API REST de Spring Boot en formato JSON.
 */
public class ApiClient {

    // Cambiar "localhost" por la IP de la PC 2 al desplegar en red distribuida
    private static String baseUrl = "http://localhost:8080/api";
    private static final HttpClient CLIENT = HttpClient.newHttpClient();
    private static final Gson GSON = new Gson();

    public static void setBaseUrl(String url) {
        baseUrl = url;
    }

    public static String getBaseUrl() {
        return baseUrl;
    }

    public static Gson getGson() {
        return GSON;
    }

    /**
     * Ejecuta una petición GET y devuelve el cuerpo JSON como String.
     */
    public static String get(String endpoint) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + endpoint))
                .header("Accept", "application/json")
                .GET()
                .build();

        return enviar(request);
    }

    /**
     * Ejecuta una petición POST enviando un objeto serializado a JSON.
     */
    public static String post(String endpoint, Object payload) throws Exception {
        String jsonBody = GSON.toJson(payload);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + endpoint))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        return enviar(request);
    }

    /**
     * Ejecuta una petición PUT enviando un objeto serializado a JSON.
     */
    public static String put(String endpoint, Object payload) throws Exception {
        String jsonBody = GSON.toJson(payload);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + endpoint))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        return enviar(request);
    }

    /**
     * Ejecuta una petición DELETE sobre el recurso indicado.
     */
    public static void delete(String endpoint) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + endpoint))
                .DELETE()
                .build();

        enviar(request);
    }

    /**
     * Procesa la respuesta HTTP y lanza una excepción con el mensaje de negocio si el código >= 400.
     */
    private static String enviar(HttpRequest request) throws Exception {
        HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() >= 400) {
            String body = response.body();
            try {
                JsonObject obj = JsonParser.parseString(body).getAsJsonObject();
                if (obj.has("error")) {
                    throw new RuntimeException(obj.get("error").getAsString());
                }
            } catch (RuntimeException re) {
                throw re;
            } catch (Exception ignored) {
            }
            throw new RuntimeException("Error HTTP " + response.statusCode() + ": " + body);
        }

        return response.body();
    }
}