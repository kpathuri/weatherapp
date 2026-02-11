
package com.weather.weatherapp.repository;

import com.weather.weatherapp.entity.WeatherRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface WeatherRepository extends JpaRepository<WeatherRecord, Long> {
    
    // Find all records for a specific location
    List<WeatherRecord> findByLocationName(String locationName);
    
    // Find records by location and country
    List<WeatherRecord> findByLocationNameAndCountry(String locationName, String country);
    
    // Find records created after a specific date
    List<WeatherRecord> findByCreatedAtAfter(LocalDateTime date);
    
    // Find most recent records for a location
    List<WeatherRecord> findTop10ByLocationNameOrderByCreatedAtDesc(String locationName);
}
