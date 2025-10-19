package com.producto.controller;

import com.producto.model.Product;
import com.producto.service.ProductService;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private CircuitBreakerRegistry circuitBreakerRegistry;
    
    @Autowired
    private RetryRegistry retryRegistry;
    
    @GetMapping
    public CompletableFuture<List<Product>> getProducts() {
        // Devolvemos el CompletableFuture directamente
        return productService.getProducts();
    }

    @GetMapping("/retry")
    public String getProductsRetry() {
        return productService.getProductsRetry(); // Retorna el fallback si hay fallo
    }
    
    @GetMapping("/no-delay")
    public List<Product> getProductsWithoutDelay() {
        return productService.getProductsWithoutDelay();
    }
    
    @GetMapping("/circuit-breaker-status")
    public Map<String, Object> getCircuitBreakerStatus() {
        Map<String, Object> status = new HashMap<>();
        
        CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker("productServiceCircuitBreaker");
        Retry retry = retryRegistry.retry("productServiceRetry");
        
        status.put("circuitBreaker", Map.of(
            "state", circuitBreaker.getState(),
            "failureRate", circuitBreaker.getMetrics().getFailureRate(),
            "numberOfBufferedCalls", circuitBreaker.getMetrics().getNumberOfBufferedCalls(),
            "numberOfFailedCalls", circuitBreaker.getMetrics().getNumberOfFailedCalls(),
            "numberOfSuccessfulCalls", circuitBreaker.getMetrics().getNumberOfSuccessfulCalls()
        ));
        
        status.put("retry", Map.of(
            "numberOfSuccessfulCallsWithRetryAttempt", retry.getMetrics().getNumberOfSuccessfulCallsWithRetryAttempt(),
            "numberOfFailedCallsWithRetryAttempt", retry.getMetrics().getNumberOfFailedCallsWithRetryAttempt(),
            "numberOfSuccessfulCallsWithoutRetryAttempt", retry.getMetrics().getNumberOfSuccessfulCallsWithoutRetryAttempt(),
            "numberOfFailedCallsWithoutRetryAttempt", retry.getMetrics().getNumberOfFailedCallsWithoutRetryAttempt()
        ));
        
        return status;
    }
}
