package com.example.weatherapp.exception;

/**
 * Thrown when OpenWeatherMap reports that the requested city does not exist (HTTP 404).
 */
public class CityNotFoundException extends RuntimeException {

    public CityNotFoundException(String message) {
        super(message);
    }
}
