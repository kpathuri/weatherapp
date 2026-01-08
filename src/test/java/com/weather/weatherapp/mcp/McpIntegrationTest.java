package com.weather.weatherapp.mcp;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpAsyncClient;
import io.modelcontextprotocol.client.transport.HttpClientSseClientTransport;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import io.modelcontextprotocol.spec.McpSchema;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import reactor.core.publisher.Mono;

import java.net.http.HttpClient;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = "spring.ai.mcp.server.type=async")
public class McpIntegrationTest {

    @LocalServerPort
    int port;

    @Autowired
    ObjectMapper objectMapper;

    HttpClientSseClientTransport transport;
    McpAsyncClient client;



    @BeforeEach
    public void setup() throws Exception {
        String base = "http://localhost:" + port + "/sse";

        // construct transport directly with the SSE endpoint
        transport = new HttpClientSseClientTransport(base);

        // obtain the async-spec using the convenience factory
        Object asyncSpec = io.modelcontextprotocol.client.McpClient.async(transport);

        // try to find a factory method on the asyncSpec that returns McpAsyncClient and invoke it
        java.lang.reflect.Method factory = java.util.Arrays.stream(asyncSpec.getClass().getMethods())
                .filter(m -> io.modelcontextprotocol.client.McpAsyncClient.class.isAssignableFrom(m.getReturnType()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No factory method found on asyncSpec to create McpAsyncClient"));

        client = (McpAsyncClient) factory.invoke(asyncSpec);

        // initialize the client to fetch server capabilities
        client.initialize().block(Duration.ofSeconds(5));
    }

    @AfterEach
    public void teardown() {
        if (client != null) {
            client.close();
        }
        if (transport != null) {
            transport.closeGracefully().block(Duration.ofSeconds(5));
        }
    }

    @Test
    public void readResource_returns_json() throws Exception {
        var req = new McpSchema.ReadResourceRequest("weather/current/Paris");

        McpSchema.ReadResourceResult result = null;
        int attempts = 0;
        // wait up to ~10s for the resource to be registered
        while (attempts < 20) {
            try {
                result = client.readResource(req).block(Duration.ofSeconds(5));
                break;
            } catch (io.modelcontextprotocol.spec.McpError e) {
                // resource may not be registered yet; wait and retry
                attempts++;
                Thread.sleep(500);
            }
        }

        assertThat(result).isNotNull();
        assertThat(result.contents()).hasSize(1);
        var content = result.contents().get(0);
        assertThat(content).isInstanceOf(McpSchema.TextResourceContents.class);
        var text = ((McpSchema.TextResourceContents) content).text();
        // parse JSON and assert expected keys
        var map = objectMapper.readValue(text, java.util.Map.class);
        assertThat(map).containsKeys("locationName", "tempC");
        assertThat(((McpSchema.TextResourceContents) content).mimeType()).isEqualTo("application/json");
    }
}
