package com.producto.service;

import com.producto.model.Product;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
@Slf4j
public class ProductService {
    public List<Product> getProductsWithoutDelay() {
        return getActualProducts();
    }


    /**
     * Método que simula una llamada al servicio de productos con TimeLimiter y CircuitBreaker.
     */
    @CircuitBreaker(name = "productServiceCircuitBreaker", fallbackMethod = "fallbackGetProducts")
    @TimeLimiter(name = "productServiceTimeLimiter")
    public CompletableFuture<List<Product>> getProducts() {
        return CompletableFuture.supplyAsync(() -> {
            log.info("➡️ Iniciando obtención de productos (simulación con retraso)...");
            simulateDelay();
            return getActualProducts();
        }).exceptionally(ex -> {
            log.error("❌ Error en el procesamiento asincrónico: {}", ex.getMessage());
            throw new RuntimeException(ex);
        });
    }

    /**
     * Método que simula reintentos y fallos consecutivos hasta que el circuito se abre.
     */
    @CircuitBreaker(name = "productServiceCircuitBreaker", fallbackMethod = "fallbackGetProductsRetry")
    @Retry(name = "productServiceRetry")
    public String getProductsRetry() {
        log.warn("⚠️ Intento de consumo de productos fallido (simulación de error)");
        throw new RuntimeException("Error al llamar al servicio de consulta de productos");
    }

    /**
     * Simula un tiempo de espera largo para forzar un timeout.
     */
    private void simulateDelay() {
        log.info("⏳ Simulando timeout...");
        try {
            Thread.sleep(3000); // más de lo configurado en TimeLimiter
            throw new RuntimeException("Simulación de fallo en el servicio");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("❌ Error en el procesamiento del servicio");
        }
    }

    /**
     * Fallback para el método con TimeLimiter.
     */
    public CompletableFuture<List<Product>> fallbackGetProducts(Throwable throwable) {
        log.warn("🧩 Fallback activado (getProducts): {}", throwable.getMessage());
        return CompletableFuture.completedFuture(getFallbackProducts());
    }

    /**
     * Fallback para el método con Retry + CircuitBreaker.
     */
    public String fallbackGetProductsRetry(Throwable throwable) {
        log.error("🚨 Fallback activado para getProductsRetry debido a: {}", throwable.getMessage());
        return "⚠️ El servicio de productos no está disponible. Inténtalo más tarde.";
    }

    /**
     * Productos reales (simulados).
     */
    private List<Product> getActualProducts() {
        log.info("✅ Recuperando lista real de productos");
        return Arrays.asList(
                new Product(1L, "Laptop", "High-performance laptop", 1200.00, 10),
                new Product(2L, "Mouse", "Wireless mouse", 25.00, 50),
                new Product(3L, "Keyboard", "Mechanical keyboard", 80.00, 30),
                new Product(4L, "Monitor", "27-inch 4K monitor", 450.00, 15),
                new Product(5L, "Headphones", "Noise-cancelling headphones", 150.00, 25)
        );
    }

    /**
     * Productos por defecto para Fallback.
     */
    private List<Product> getFallbackProducts() {
        log.info("🔁 Devolviendo lista predeterminada de productos (Fallback)");
        return Arrays.asList(
                new Product(1L, "Default Product 1", "Fallback product", 0.00, 0),
                new Product(2L, "Default Product 2", "Fallback product", 0.00, 0)
        );
    }
}

