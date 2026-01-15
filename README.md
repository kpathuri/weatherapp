# weatherapp

Simple Spring Boot sample that exposes a proxy endpoint to read weather via MCP resources and a basic UI.

## Run locally

- Using Maven:

```bash
mvn -Dspring-boot.run.arguments='--server.port=8080 --spring.ai.mcp.server.type=async' spring-boot:run
```

- Using packaged jar:

```bash
java -jar target/weatherapp-0.0.1-SNAPSHOT.jar --server.port=8080 --spring.ai.mcp.server.type=async
```

Visit http://localhost:8080/ and use `/mcp/weather?q=Paris` for MCP proxy validation.

## H2 Database Console

The application uses an in-memory H2 database to store weather query records. 

### Accessing H2 Console

The H2 console is available at:

```
http://localhost:8080/h2-console/
```

**Note:** Make sure to include the trailing slash `/`

**H2 Console Connection Settings:**
- JDBC URL: `jdbc:h2:mem:weatherdb`
- Username: `sa`
- Password: (leave blank)

All weather API calls are automatically saved to the `weather_records` table. You can query the data with:

```sql
SELECT * FROM WEATHER_RECORDS ORDER BY CREATED_AT DESC;
```

## Tests

Run unit and integration tests:

```bash
mvn clean verify
```

## Notes

- The project registers an MCP resource `weather/current/{q}` on application ready and exposes a proxy at `/mcp/weather`.
- Java 21 is the target runtime (declared in `pom.xml`).
