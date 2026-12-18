package com.aiarticulationcoach.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Testcontainers
class BackendIntegrationTest {

    @Container
    static final PostgreSQLContainer postgres = new PostgreSQLContainer(
            DockerImageName.parse(
                    "postgres:17.12-alpine@sha256:f2febad71654f3a3a0585a140ec675e31956eb6503418d72f81e5b9a59350ef8")
                    .asCompatibleSubstituteFor("postgres"));

    private static final HttpClient httpClient = HttpClient.newHttpClient();

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @LocalServerPort
    private int port;

    @Test
    void flywayCreatesApplicationSchemaAndDatabaseHealthIsAvailable() throws Exception {
        String schemaName = jdbcTemplate.queryForObject(
                "SELECT schema_name FROM information_schema.schemata WHERE schema_name = ?",
                String.class,
                "articulation_coach");
        HttpResponse<String> health = get("/actuator/health", null);
        HttpResponse<String> healthAlias = get("/health", null);

        assertThat(schemaName).isEqualTo("articulation_coach");
        assertThat(health.statusCode()).isEqualTo(HttpStatus.OK.value());
        assertThat(health.body()).contains("\"db\"");
        assertThat(healthAlias.statusCode()).isEqualTo(HttpStatus.OK.value());
        assertThat(healthAlias.body()).contains("\"db\"");
    }

    @Test
    void openApiSpecificationIsPublicAndIncludesApiMetadata() throws Exception {
        HttpResponse<String> response = get("/v3/api-docs", null);

        assertThat(response.statusCode()).isEqualTo(HttpStatus.OK.value());
        assertThat(response.body())
                .contains("AI Articulation Coach API")
                .contains("\"openapi\"");
    }

    @Test
    void healthAliasIsPublicAndReportsDatabaseHealth() throws Exception {
        HttpResponse<String> response = get("/health", null);

        assertThat(response.statusCode()).isEqualTo(HttpStatus.OK.value());
        assertThat(response.body()).contains("\"db\"");
    }

    @Test
    void protectedRoutesReturnProblemDetailsWhenUnauthenticated() throws Exception {
        HttpResponse<String> response = get("/api/v1/protected", "auth-check-123");

        assertThat(response.statusCode()).isEqualTo(HttpStatus.UNAUTHORIZED.value());
        assertThat(response.headers().firstValue("Content-Type").orElse(""))
                .startsWith("application/problem+json");
        assertThat(response.body())
                .contains("Authentication is required")
                .contains("auth-check-123");
    }

    @Test
    void missingFaviconReturnsNotFoundProblemDetails() throws Exception {
        HttpResponse<String> response = get("/favicon.ico", null);

        assertThat(response.statusCode()).isEqualTo(HttpStatus.NOT_FOUND.value());
        assertThat(response.headers().firstValue("Content-Type").orElse(""))
                .startsWith("application/problem+json");
        assertThat(response.body())
                .contains("Resource not found")
                .contains("/favicon.ico");
    }

    @Test
    void requestCorrelationIdIsReturnedAndInvalidValuesAreReplaced() throws Exception {
        HttpResponse<String> validResponse = get("/actuator/health", "browser-request_123");
        HttpResponse<String> invalidResponse = get("/actuator/health", "invalid value with spaces");

        assertThat(validResponse.headers().firstValue("X-Request-Id"))
                .contains("browser-request_123");
        assertThat(invalidResponse.headers().firstValue("X-Request-Id"))
                .hasValueSatisfying(requestId -> assertThat(requestId).matches("[0-9a-f-]{36}"));
    }

    private HttpResponse<String> get(String path, String requestId) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + path))
                .GET();
        if (requestId != null) {
            request.header("X-Request-Id", requestId);
        }
        return httpClient.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }
}
