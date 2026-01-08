package com.weather.weatherapp.mcp;

import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpAsyncClient;
import io.modelcontextprotocol.client.transport.HttpClientSseClientTransport;
import io.modelcontextprotocol.spec.McpSchema;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import java.time.Duration;
import java.util.Map;

@RestController
@RequestMapping("/mcp")
public class McpProxyController {

    private static final Logger log = LoggerFactory.getLogger(McpProxyController.class);

    @GetMapping(value = "/weather", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> weather(@RequestParam String q, HttpServletRequest request) {
        String base = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort() + "/sse";
        HttpClientSseClientTransport transport = null;
        McpAsyncClient client = null;
        try {
            transport = new HttpClientSseClientTransport(base);
            Object asyncSpec = McpClient.async(transport);

            // find a factory method on the asyncSpec that returns McpAsyncClient
            java.lang.reflect.Method factory = java.util.Arrays.stream(asyncSpec.getClass().getMethods())
                    .filter(m -> McpAsyncClient.class.isAssignableFrom(m.getReturnType()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("No factory method found on asyncSpec to create McpAsyncClient"));

            client = (McpAsyncClient) factory.invoke(asyncSpec);

            client.initialize().block(Duration.ofSeconds(5));

            McpSchema.ReadResourceRequest readReq = new McpSchema.ReadResourceRequest("weather/current/" + q);
            McpSchema.ReadResourceResult result = client.readResource(readReq).block(Duration.ofSeconds(5));
            if (result == null || result.contents().isEmpty()) {
                return ResponseEntity.noContent().build();
            }

            var content = result.contents().get(0);
            if (content instanceof McpSchema.TextResourceContents text) {
                String json = text.text();
                // parse JSON to Map
                com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                Map map = mapper.readValue(json, Map.class);
                return ResponseEntity.ok(map);
            }

            return ResponseEntity.status(415).body(Map.of("error", "Unsupported content"));
        } catch (Exception ex) {
            log.warn("Failed to fetch weather via MCP", ex);
            return ResponseEntity.status(500).body(Map.of("error", ex.getMessage()));
        } finally {
            try {
                if (client != null) client.closeGracefully().block(Duration.ofSeconds(2));
            } catch (Exception ignored) {}
            try {
                if (transport != null) transport.closeGracefully().block(Duration.ofSeconds(2));
            } catch (Exception ignored) {}
        }
    }
}
