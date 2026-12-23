package com.elleined.quickresponsecodeapi.config;

import org.junit.jupiter.api.Test;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CORSConfigTest {

    @Test
    void addCorsMappings_multipleOrigins_registersMappingWithExpectedSettings() {
        String[] origins = {"http://localhost:3000", "https://example.com"};
        CORSConfig corsConfig = new CORSConfig(origins);
        TestableCorsRegistry registry = new TestableCorsRegistry();

        corsConfig.addCorsMappings(registry);

        Map<String, CorsConfiguration> configs = registry.exposedConfigurations();
        assertTrue(configs.containsKey("/**"));

        CorsConfiguration config = configs.get("/**");
        assertNotNull(config);
        assertEquals(List.of("http://localhost:3000", "https://example.com"), config.getAllowedOrigins());
        assertEquals(List.of("GET", "POST"), config.getAllowedMethods());
        assertEquals(3600L, config.getMaxAge());
    }

    @Test
    void addCorsMappings_singleOrigin_registersSingleOrigin() {
        CORSConfig corsConfig = new CORSConfig(new String[]{"http://localhost:5173"});
        TestableCorsRegistry registry = new TestableCorsRegistry();

        corsConfig.addCorsMappings(registry);

        CorsConfiguration config = registry.exposedConfigurations().get("/**");
        assertNotNull(config);
        assertEquals(List.of("http://localhost:5173"), config.getAllowedOrigins());
        assertEquals(List.of("GET", "POST"), config.getAllowedMethods());
        assertEquals(3600L, config.getMaxAge());
    }

    @Test
    void addCorsMappings_emptyOrigins_registersEmptyAllowedOrigins() {
        CORSConfig corsConfig = new CORSConfig(new String[0]);
        TestableCorsRegistry registry = new TestableCorsRegistry();

        corsConfig.addCorsMappings(registry);

        CorsConfiguration config = registry.exposedConfigurations().get("/**");
        assertNotNull(config);
        assertEquals(List.of(), config.getAllowedOrigins());
    }

    private static final class TestableCorsRegistry extends CorsRegistry {
        Map<String, CorsConfiguration> exposedConfigurations() {
            return getCorsConfigurations();
        }
    }
}
