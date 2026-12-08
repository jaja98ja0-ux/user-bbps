package com.rupiksha.backend.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * Normalizes Render-style Postgres connection URIs (postgres:// or postgresql://user:pass@host[:port]/db)
 * into JDBC format (jdbc:postgresql://host:port/db) and populates spring.datasource credentials.
 */
public class RenderDataSourceEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {

    private static final String PROPERTY_SOURCE_NAME = "renderDatabaseUrlOverride";

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        if (Arrays.asList(environment.getActiveProfiles()).contains("local")) {
            return;
        }
        String driver = environment.getProperty("spring.datasource.driver-class-name");
        if (driver != null && driver.contains("h2")) {
            return;
        }

        String rawUrl = firstNonBlank(
                environment.getProperty("DB_URL"),
                environment.getProperty("DATABASE_URL"),
                environment.getProperty("spring.datasource.url")
        );

        Map<String, Object> parsed = parsePostgresUri(rawUrl);
        if (!parsed.isEmpty()) {
            environment.getPropertySources().addFirst(new MapPropertySource(PROPERTY_SOURCE_NAME, parsed));
        }
    }

    static Map<String, Object> parsePostgresUri(String rawUrl) {
        Map<String, Object> props = new HashMap<>();
        if (rawUrl == null || rawUrl.isBlank()) {
            return props;
        }
        String trimmed = rawUrl.trim();
        if (trimmed.startsWith("jdbc:")) {
            return props;
        }
        if (!trimmed.startsWith("postgres://") && !trimmed.startsWith("postgresql://")) {
            return props;
        }

        String normalizedScheme = trimmed.startsWith("postgres://")
                ? "postgresql://" + trimmed.substring("postgres://".length())
                : trimmed;

        URI uri = URI.create(normalizedScheme);
        String host = uri.getHost();
        if (host == null || host.isBlank()) {
            return props;
        }
        int port = uri.getPort() > 0 ? uri.getPort() : 5432;
        String path = uri.getPath();
        String dbName = (path != null && path.length() > 1) ? path.substring(1) : "rupiksha";

        String query = uri.getRawQuery();
        StringBuilder jdbcUrl = new StringBuilder()
                .append("jdbc:postgresql://")
                .append(host)
                .append(':')
                .append(port)
                .append('/')
                .append(dbName);

        if (query != null && !query.isBlank()) {
            jdbcUrl.append('?').append(query);
            if (!query.contains("sslmode=")) {
                jdbcUrl.append("&sslmode=prefer");
            }
        } else {
            jdbcUrl.append("?sslmode=prefer");
        }

        props.put("spring.datasource.url", jdbcUrl.toString());

        String userInfo = uri.getRawUserInfo();
        if (userInfo != null && !userInfo.isBlank()) {
            int colonIdx = userInfo.indexOf(':');
            if (colonIdx >= 0) {
                props.put("spring.datasource.username", decode(userInfo.substring(0, colonIdx)));
                props.put("spring.datasource.password", decode(userInfo.substring(colonIdx + 1)));
            } else {
                props.put("spring.datasource.username", decode(userInfo));
            }
        }
        return props;
    }

    private static String decode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }

    private static String firstNonBlank(String... candidates) {
        for (String c : candidates) {
            if (c != null && !c.isBlank()) {
                return c;
            }
        }
        return null;
    }
}
