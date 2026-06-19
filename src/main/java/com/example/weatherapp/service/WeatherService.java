package com.example.weatherapp.service;

import com.example.weatherapp.dto.OpenWeatherResponse;
import com.example.weatherapp.dto.WeatherResponse;
import com.example.weatherapp.exception.CityNotFoundException;
import com.example.weatherapp.exception.InvalidApiKeyException;
import com.example.weatherapp.model.SearchHistory;
import com.example.weatherapp.repository.SearchHistoryRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Business logic: calls OpenWeatherMap, maps the response to our DTO,
 * and persists each search.
 */
@Service
public class WeatherService {

    private final RestTemplate restTemplate;
    private final SearchHistoryRepository searchHistoryRepository;

    @Value("${openweather.api.url}")
    private String apiUrl;

    @Value("${openweather.api.key}")
    private String apiKey;

    public WeatherService(RestTemplate restTemplate, SearchHistoryRepository searchHistoryRepository) {
        this.restTemplate = restTemplate;
        this.searchHistoryRepository = searchHistoryRepository;
    }

    /**
     * Fetches current weather for the given city, saves the search, and returns a clean DTO.
     */
    public WeatherResponse getWeather(String city) {
        OpenWeatherResponse apiResponse = callOpenWeather(city);

        WeatherResponse response = mapToResponse(apiResponse);
        saveSearch(response);
        return response;
    }

    /**
     * Returns all past searches, most recent first.
     */
    public List<SearchHistory> getHistory() {
        return searchHistoryRepository.findAllByOrderBySearchedAtDesc();
    }

    private OpenWeatherResponse callOpenWeather(String city) {
        URI uri = UriComponentsBuilder.fromHttpUrl(apiUrl)
                .queryParam("q", city)
                .queryParam("units", "metric")
                .queryParam("appid", apiKey)
                .build()
                .encode()
                .toUri();

        try {
            return restTemplate.getForObject(uri, OpenWeatherResponse.class);
        } catch (HttpClientErrorException ex) {
            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new CityNotFoundException("City not found: " + city);
            }
            if (ex.getStatusCode() == HttpStatus.UNAUTHORIZED) {
                throw new InvalidApiKeyException("Invalid or unauthorized OpenWeatherMap API key");
            }
            // Re-throw any other client error to be handled generically.
            throw ex;
        }
    }

    private WeatherResponse mapToResponse(OpenWeatherResponse api) {
        String description = (api.getWeather() != null && !api.getWeather().isEmpty())
                ? api.getWeather().get(0).getDescription()
                : "";

        return new WeatherResponse(
                api.getName(),
                api.getMain().getTemp(),
                api.getMain().getFeels_like(),
                api.getMain().getHumidity(),
                description,
                api.getWind() != null ? api.getWind().getSpeed() : 0.0
        );
    }

    private void saveSearch(WeatherResponse response) {
        SearchHistory history = new SearchHistory(
                response.getCity(),
                response.getTemperature(),
                LocalDateTime.now()
        );
        searchHistoryRepository.save(history);
    }
}
