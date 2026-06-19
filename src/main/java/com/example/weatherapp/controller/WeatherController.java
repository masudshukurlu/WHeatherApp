package com.example.weatherapp.controller;

import com.example.weatherapp.dto.WeatherResponse;
import com.example.weatherapp.model.SearchHistory;
import com.example.weatherapp.service.WeatherService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST endpoints for current weather and search history.
 */
@RestController
@RequestMapping("/api/weather")
public class WeatherController {

    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    /**
     * GET /api/weather?city={cityName}
     * Returns current weather for the given city and records the search.
     */
    @GetMapping
    public WeatherResponse getWeather(@RequestParam("city") String city) {
        return weatherService.getWeather(city);
    }

    /**
     * GET /api/weather/history
     * Returns all past searches, most recent first.
     */
    @GetMapping("/history")
    public List<SearchHistory> getHistory() {
        return weatherService.getHistory();
    }
}
