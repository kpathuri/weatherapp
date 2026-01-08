package com.weather.weatherapp.service;

import com.weather.weatherapp.client.WeatherApiClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class WeatherService {

    private final WeatherApiClient client;

    public WeatherService(WeatherApiClient client) {
        this.client = client;
    }

    public Mono<WeatherDto> current(String q) {
        return client.getCurrent(q).map(resp -> new WeatherDto(
                resp.location.name,
                resp.location.region,
                resp.location.country,
                resp.location.lat,
                resp.location.lon,
                resp.current.temp_c,
                resp.current.condition != null ? resp.current.condition.text : null,
                resp.current.humidity
        ));
    }
}
