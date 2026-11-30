package kr.popollink.backend.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/** Adapts Render's PostgreSQL URL to the JDBC settings used by Spring Boot. */
public final class PostgresUrlEnvironmentPostProcessor implements EnvironmentPostProcessor {
    private static final String PROPERTY_SOURCE_NAME = "renderPostgresJdbcProperties";

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        String databaseUrl = environment.getProperty("DATABASE_URL");
        if (databaseUrl == null || databaseUrl.isBlank()
                || databaseUrl.startsWith("jdbc:postgresql:")) {
            return;
        }
        if (!databaseUrl.startsWith("postgres://") && !databaseUrl.startsWith("postgresql://")) {
            return;
        }

        try {
            URI uri = URI.create(databaseUrl);
            String rawUserInfo = uri.getRawUserInfo();
            int separator = rawUserInfo == null ? -1 : rawUserInfo.indexOf(':');
            if (separator < 0 || uri.getHost() == null) {
                throw new IllegalArgumentException("Missing PostgreSQL host or credentials");
            }

            String username = decode(rawUserInfo.substring(0, separator));
            String password = decode(rawUserInfo.substring(separator + 1));
            String host = uri.getHost().contains(":") ? "[" + uri.getHost() + "]" : uri.getHost();
            String port = uri.getPort() < 0 ? "" : ":" + uri.getPort();
            String path = uri.getRawPath() == null ? "" : uri.getRawPath();
            String query = uri.getRawQuery() == null ? "" : "?" + uri.getRawQuery();
            String jdbcUrl = "jdbc:postgresql://" + host + port + path + query;

            Map<String, Object> jdbcProperties = new LinkedHashMap<>();
            jdbcProperties.put("spring.datasource.url", jdbcUrl);
            if (environment.getProperty("DATABASE_USERNAME") == null) {
                jdbcProperties.put("spring.datasource.username", username);
            }
            if (environment.getProperty("DATABASE_PASSWORD") == null) {
                jdbcProperties.put("spring.datasource.password", password);
            }
            environment.getPropertySources().addFirst(
                    new MapPropertySource(PROPERTY_SOURCE_NAME, jdbcProperties));
        } catch (RuntimeException exception) {
            // Avoid including DATABASE_URL in the error: it contains credentials.
            throw new IllegalStateException(
                    "DATABASE_URL must be a valid PostgreSQL connection URL.", exception);
        }
    }

    private static String decode(String value) {
        // URLDecoder treats '+' as a space; in URI user-info it is a literal plus.
        return URLDecoder.decode(value.replace("+", "%2B"), StandardCharsets.UTF_8);
    }
}
