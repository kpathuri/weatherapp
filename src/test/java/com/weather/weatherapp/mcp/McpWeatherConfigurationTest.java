package com.weather.weatherapp.mcp;

import com.weather.weatherapp.service.WeatherDto;
import com.weather.weatherapp.service.WeatherService;
import io.modelcontextprotocol.spec.McpSchema;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.core.publisher.Mono;

import static org.assertj.core.api.Assertions.assertThat;

public class McpWeatherConfigurationTest {

    @Test
    void readHandler_returns_json_content() {
        WeatherService service = Mockito.mock(WeatherService.class);
        WeatherDto dto = new WeatherDto("City", "Region", "Country", 1.0, 2.0, 10.0, "Sunny", 50);
        Mockito.when(service.current("Paris")).thenReturn(Mono.just(dto));

        com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();

        var spec = McpWeatherConfiguration.createSpec(service, mapper);

        var handler = spec.readHandler();
        var req = new McpSchema.ReadResourceRequest("weather/current/Paris");

        var resultMono = handler.apply(null, req);
        McpSchema.ReadResourceResult result = resultMono.block();
        assertThat(result).isNotNull();
        assertThat(result.contents()).hasSize(1);
        var content = result.contents().get(0);
        assertThat(content).isInstanceOf(McpSchema.TextResourceContents.class);
        var text = ((McpSchema.TextResourceContents) content).text();
        assertThat(text).contains("City");
        assertThat(((McpSchema.TextResourceContents) content).mimeType()).isEqualTo("application/json");
        assertThat(((McpSchema.TextResourceContents) content).uri()).isEqualTo("weather/current/Paris");
    }
}
