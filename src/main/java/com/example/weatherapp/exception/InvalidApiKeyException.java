package com.example.weatherapp.exception;

/**
 * Thrown when OpenWeatherMap rejects our API key (HTTP 401).
 */
public class InvalidApiKeyException extends RuntimeException {

    public InvalidApiKeyException(String message) {
        super(message);
    }
}
