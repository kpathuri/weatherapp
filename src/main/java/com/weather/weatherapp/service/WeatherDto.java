package com.weather.weatherapp.service;

public record WeatherDto(
        String locationName,
        String region,
        String country,
        double latitude,
        double longitude,
        double tempC,
        String condition,
        int humidity
) {}
