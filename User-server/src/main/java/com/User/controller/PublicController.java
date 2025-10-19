package com.User.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/public")
public class PublicController {
    
    @GetMapping("/health")
    public Map<String, String> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "user-service");
        return response;
    }
    
    @GetMapping("/login")
    public Map<String, Object> login() {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Opciones de autenticación disponibles");
        response.put("googleLogin", "/oauth2/authorization/google");
        response.put("localRegister", "POST /auth/register");
        response.put("localLogin", "POST /auth/login");
        response.put("examples", Map.of(
            "register", Map.of(
                "email", "usuario@ejemplo.com",
                "name", "Usuario Ejemplo",
                "password", "password123"
            ),
            "login", Map.of(
                "email", "usuario@ejemplo.com",
                "password", "password123"
            )
        ));
        return response;
    }
}
