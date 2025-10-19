package com.producto;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class ProductoServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(ProductoServerApplication.class, args);
	}

}
