package com.weather.weatherapp.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
public class WeatherApiClient {

    private final WebClient webClient;
    private final String apiKey;

    public WeatherApiClient(WebClient.Builder builder,
                            @Value("${weatherapi.base-url}") String baseUrl,
                            @Value("${weatherapi.key:}") String apiKey) {
        this.webClient = builder.baseUrl(baseUrl).build();
        this.apiKey = apiKey;
    }

    public Mono<WeatherApiResponse> getCurrent(String q) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder.path("/current.json")
                        .queryParam("key", apiKey)
                        .queryParam("q", q)
                        .build())
                .retrieve()
                .bodyToMono(WeatherApiResponse.class);
    }
}
