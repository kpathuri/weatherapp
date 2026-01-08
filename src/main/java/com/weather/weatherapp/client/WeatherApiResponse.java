package com.weather.weatherapp.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class WeatherApiResponse {
    public Location location;
    public Current current;

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Location {
        public String name;
        public String region;
        public String country;
        public double lat;
        public double lon;
        public String tz_id;
        public String localtime;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Current {
        public double temp_c;
        public Condition condition;
        public double wind_kph;
        public int humidity;
        public double precip_mm;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Condition {
        public String text;
        public String icon;
        public int code;
    }
}
