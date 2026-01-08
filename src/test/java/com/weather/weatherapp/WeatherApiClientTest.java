package com.weather.weatherapp;

import com.weather.weatherapp.client.WeatherApiClient;
import com.weather.weatherapp.client.WeatherApiResponse;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.test.StepVerifier;

@SpringBootTest
class WeatherApiClientTest {

    static MockWebServer mockServer;

    @Autowired
    private WeatherApiClient client;

    @BeforeAll
    static void beforeAll() throws Exception {
        mockServer = new MockWebServer();
        mockServer.start();
    }

    @AfterAll
    static void afterAll() throws Exception {
        mockServer.shutdown();
    }

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("weatherapi.base-url", () -> mockServer.url("/").toString());
        registry.add("weatherapi.key", () -> "test-key");
    }

    @Test
    void getCurrent_shouldReturn_mappedResponse() {
        String body = "{\"location\":{\"name\":\"London\",\"region\":\"City\",\"country\":\"UK\",\"lat\":51.52,\"lon\":-0.11},\"current\":{\"temp_c\":7.0,\"condition\":{\"text\":\"Cloudy\"},\"humidity\":80}}";

        mockServer.enqueue(new MockResponse()
                .setHeader("Content-Type", "application/json")
                .setBody(body));

        // and verify service mapping via WeatherApiClient
        StepVerifier.create(client.getCurrent("London"))
                .assertNext(resp -> {
                    assert resp.location.name.equals("London");
                    assert resp.current.temp_c == 7.0;
                })
                .verifyComplete();

        // second call to ensure subsequent calls work
        mockServer.enqueue(new MockResponse()
                .setHeader("Content-Type", "application/json")
                .setBody(body));

        StepVerifier.create(client.getCurrent("London"))
                .assertNext(resp -> {
                    assert resp.location.name.equals("London");
                    assert resp.current.temp_c == 7.0;
                })
                .verifyComplete();
    }

}

