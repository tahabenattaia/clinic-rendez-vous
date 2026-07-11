package tn.ensprit.clinic.config;

import feign.Logger;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenFeign Configuration for inter-service communication
 * Configures logging and retry behavior for Feign clients
 */
@Configuration
public class FeignConfig {

    /**
     * Configure Feign logging level
     * FULL = log request/response details
     */
    @Bean
    Logger.Level feignLoggerLevel() {
        return Logger.Level.FULL;
    }
}