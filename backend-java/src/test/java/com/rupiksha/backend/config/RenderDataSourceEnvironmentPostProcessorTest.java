package com.rupiksha.backend.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.mock.env.MockEnvironment;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class RenderDataSourceEnvironmentPostProcessorTest {

    @Test
    void parsesRenderInternalUrlWithoutPort() {
        Map<String, Object> props = RenderDataSourceEnvironmentPostProcessor.parsePostgresUri(
                "postgresql://rupiksha:secret123@dpg-abc123-a/rupiksha"
        );

        assertThat(props).containsEntry("spring.datasource.url", "jdbc:postgresql://dpg-abc123-a:5432/rupiksha?sslmode=prefer");
        assertThat(props).containsEntry("spring.datasource.username", "rupiksha");
        assertThat(props).containsEntry("spring.datasource.password", "secret123");
    }

    @Test
    void parsesPostgresSchemeWithUrlEncodedPasswordAndPort() {
        Map<String, Object> props = RenderDataSourceEnvironmentPostProcessor.parsePostgresUri(
                "postgres://dbuser:p%40ss%23word@oregon-postgres.render.com:5432/mydb?sslmode=require"
        );

        assertThat(props).containsEntry("spring.datasource.url", "jdbc:postgresql://oregon-postgres.render.com:5432/mydb?sslmode=require");
        assertThat(props).containsEntry("spring.datasource.username", "dbuser");
        assertThat(props).containsEntry("spring.datasource.password", "p@ss#word");
    }

    @Test
    void ignoresLocalH2ProfileAndAlreadyJdbcUrl() {
        assertThat(RenderDataSourceEnvironmentPostProcessor.parsePostgresUri("jdbc:postgresql://localhost:5432/rupiksha"))
                .isEmpty();

        MockEnvironment env = new MockEnvironment();
        env.setActiveProfiles("local");
        env.setProperty("DATABASE_URL", "postgres://user:pass@host/db");

        new RenderDataSourceEnvironmentPostProcessor().postProcessEnvironment(env, new SpringApplication());
        assertThat(env.getPropertySources().contains("renderDatabaseUrlOverride")).isFalse();
    }
}
