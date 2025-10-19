package com.producto.config;

import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.core.IntervalFunction;
import io.github.resilience4j.retry.RetryConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;




@Configuration
public class Resilience4jConfig {

    @Bean
    public CircuitBreakerConfig circuitBreakerConfig() {
        return CircuitBreakerConfig.custom()
                .failureRateThreshold(50) // Se abre si el 50% de las llamadas fallan
                .waitDurationInOpenState(Duration.ofSeconds(5)) // tiempo en estado abierto
                .slidingWindowSize(10)
                .minimumNumberOfCalls(3) // al menos 3 llamadas antes de evaluar
                .permittedNumberOfCallsInHalfOpenState(2)
                .automaticTransitionFromOpenToHalfOpenEnabled(true)
                .build();
    }

    @Bean
    public RetryConfig retryConfig() {
        return RetryConfig.custom()
                .maxAttempts(3) // Reintentos máximos
                .intervalFunction(IntervalFunction.ofExponentialBackoff(1000, 2.0)) // 1s, 2s, 4s
                .build();
    }
}



