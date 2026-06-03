package com.ecommerce.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.List;

/**
 * CorsConfig — Allows the React frontend (localhost:5173 in dev,
 * and the deployed Vercel URL in prod) to call the Spring Boot API.
 *
 * Without this, browsers block cross-origin requests.
 */
@Configuration
public class CorsConfig {

    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();

        // ── Allowed Origins ────────────────────────────────────────────────
        // Add your Vercel URL here when deploying to production
        config.setAllowedOrigins(List.of(
                "http://localhost:5173",   // Vite dev server
                "http://localhost:3000",   // CRA dev server (fallback)
                "https://your-app.vercel.app" // Production (replace with real URL)
        ));

        // ── Allowed Methods ────────────────────────────────────────────────
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));

        // ── Allowed Headers ────────────────────────────────────────────────
        // Authorization is required to pass the JWT Bearer token
        config.setAllowedHeaders(List.of("*"));

        // ── Credentials ───────────────────────────────────────────────────
        // Required when sending cookies or Authorization headers
        config.setAllowCredentials(true);

        // ── Apply to all routes ───────────────────────────────────────────
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);

        return new CorsFilter(source);
    }
}
