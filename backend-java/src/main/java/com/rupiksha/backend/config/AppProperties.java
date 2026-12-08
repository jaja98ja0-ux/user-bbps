package com.rupiksha.backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(
        Jwt jwt,
        Cors cors,
        Bbps bbps,
        Services services,
        Environment environment,
        String publicBaseUrl
) {
    public AppProperties {
        if (services == null) {
            services = new Services(true);
        }
    }

    public record Jwt(String issuer, String secret, long accessTokenMinutes, long refreshTokenDays) {}
    public record Cors(String allowedOrigins) {}
    public record Bbps(String provider, String baseUrl, String apiKey, String apiSecret) {}
    public record Services(boolean bbpsEnabled) {}
    public record Environment(boolean allowMockProvidersInProduction) {}
}
