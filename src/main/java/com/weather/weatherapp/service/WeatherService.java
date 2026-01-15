package com.weather.weatherapp.service;

import com.weather.weatherapp.client.WeatherApiClient;
import com.weather.weatherapp.entity.WeatherRecord;
import com.weather.weatherapp.repository.WeatherRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class WeatherService {

    private final WeatherApiClient client;
    private final WeatherRepository weatherRepository;

    public WeatherService(WeatherApiClient client, WeatherRepository weatherRepository) {
        this.client = client;
        this.weatherRepository = weatherRepository;
    }

    public Mono<WeatherDto> current(String q) {
        return client.getCurrent(q)
                .map(resp -> new WeatherDto(
                        resp.location.name,
                        resp.location.region,
                        resp.location.country,
                        resp.location.lat,
                        resp.location.lon,
                        resp.current.temp_c,
                        resp.current.condition != null ? resp.current.condition.text : null,
                        resp.current.humidity
                ))
                .doOnNext(weatherDto -> {
                    // Save to database
                    WeatherRecord record = new WeatherRecord(
                            weatherDto.locationName(),
                            weatherDto.region(),
                            weatherDto.country(),
                            weatherDto.latitude(),
                            weatherDto.longitude(),
                            weatherDto.tempC(),
                            weatherDto.condition(),
                            weatherDto.humidity()
                    );
                    weatherRepository.save(record);
                });
    }
}
