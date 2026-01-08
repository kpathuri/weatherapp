package com.weather.weatherapp.mcp;


import com.weather.weatherapp.service.WeatherService;
import io.modelcontextprotocol.server.McpAsyncServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;


@Configuration
public class McpWeatherConfiguration {

    private static final Logger log = LoggerFactory.getLogger(McpWeatherConfiguration.class);

    private final McpAsyncServer mcpAsyncServer;
    private final WeatherService weatherService;
    private final com.fasterxml.jackson.databind.ObjectMapper objectMapper;

    public McpWeatherConfiguration(McpAsyncServer mcpAsyncServer, WeatherService weatherService, com.fasterxml.jackson.databind.ObjectMapper objectMapper) {
        this.mcpAsyncServer = mcpAsyncServer;
        this.weatherService = weatherService;
        this.objectMapper = objectMapper;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        boolean present = mcpAsyncServer != null;
        log.info("McpWeatherConfiguration.onApplicationReady called; mcpAsyncServer present={}", present);
        if (!present) {
            log.warn("McpAsyncServer bean not present; skipping MCP resource registration");
            return;
        }
        try {
            io.modelcontextprotocol.server.McpServerFeatures.AsyncResourceSpecification spec = createSpec(weatherService, objectMapper);
            log.info("Creating resource spec for {}", spec.resource().uri());
            mcpAsyncServer.addResource(spec).block(java.time.Duration.ofSeconds(10));
            log.info("MCP resource weather/current/{q} registered");
        } catch (Exception e) {
            log.warn("Failed to add MCP resource", e);
        }
    }

    // package-private for testing
    static io.modelcontextprotocol.server.McpServerFeatures.AsyncResourceSpecification createSpec(WeatherService weatherService, com.fasterxml.jackson.databind.ObjectMapper objectMapper) {
        io.modelcontextprotocol.spec.McpSchema.Resource resource = new io.modelcontextprotocol.spec.McpSchema.Resource(
                "weather/current/{q}",
                "weather/current/{q}",
                "Query the current weather for a city or postal code using parameter {q}.",
                "application/json",
                null
        );

        java.util.function.BiFunction<io.modelcontextprotocol.server.McpAsyncServerExchange, io.modelcontextprotocol.spec.McpSchema.ReadResourceRequest, reactor.core.publisher.Mono<io.modelcontextprotocol.spec.McpSchema.ReadResourceResult>> readHandler = (exchange, req) -> {
            String uri = req.uri();
            // naive extraction: assume last path segment is the q param
            String q = uri.substring(uri.lastIndexOf('/') + 1);
            return weatherService.current(q)
                    .map(dto -> {
                        try {
                            String json = objectMapper.writeValueAsString(dto);
                            io.modelcontextprotocol.spec.McpSchema.TextResourceContents contents = new io.modelcontextprotocol.spec.McpSchema.TextResourceContents(
                                    req.uri(),
                                    "application/json",
                                    json
                            );
                            return new io.modelcontextprotocol.spec.McpSchema.ReadResourceResult(java.util.List.of((io.modelcontextprotocol.spec.McpSchema.ResourceContents) contents));
                        } catch (Exception ex) {
                            throw new RuntimeException(ex);
                        }
                    });
        };

        return new io.modelcontextprotocol.server.McpServerFeatures.AsyncResourceSpecification(resource, readHandler);
    }
}

