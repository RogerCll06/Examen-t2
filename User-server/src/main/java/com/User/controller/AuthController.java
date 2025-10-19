package com.User.controller;

import com.User.dto.LoginRequest;
import com.User.dto.RegisterRequest;
import com.User.entity.User;
import com.User.security.JwtUtil;
import com.User.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    // ========== AUTENTICACIÓN LOCAL (JWT) ==========
    
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody RegisterRequest request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            User user = userService.registerUser(request.getEmail(), request.getName(), request.getPassword());
            String token = jwtUtil.generateToken(user.getEmail(), user.getName());
            
            response.put("success", true);
            response.put("message", "Usuario registrado exitosamente");
            response.put("token", token);
            response.put("user", Map.of(
                "id", user.getId(),
                "email", user.getEmail(),
                "name", user.getName(),
                "authProvider", user.getAuthProvider()
            ));
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            User user = userService.authenticateUser(request.getEmail(), request.getPassword());
            String token = jwtUtil.generateToken(user.getEmail(), user.getName());
            
            response.put("success", true);
            response.put("message", "Login exitoso");
            response.put("token", token);
            response.put("user", Map.of(
                "id", user.getId(),
                "email", user.getEmail(),
                "name", user.getName(),
                "authProvider", user.getAuthProvider()
            ));
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // ========== AUTENTICACIÓN CON GOOGLE OAUTH2 ==========

    @GetMapping("/oauth2/success")
    public ResponseEntity<Map<String, Object>> oauth2Success(@AuthenticationPrincipal OAuth2User oauth2User) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String email = oauth2User.getAttribute("email");
            String name = oauth2User.getAttribute("name");
            
            // Registrar o actualizar usuario de OAuth2
            User user = userService.findOrCreateOAuth2User(email, name, "GOOGLE");
            
            // Generar token JWT para el usuario
            String token = jwtUtil.generateToken(user.getEmail(), user.getName());
            
            response.put("success", true);
            response.put("message", "Autenticación exitosa con Google");
            response.put("token", token);
            response.put("user", Map.of(
                "id", user.getId(),
                "email", user.getEmail(),
                "name", user.getName(),
                "authProvider", user.getAuthProvider()
            ));
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // ========== VALIDACIÓN DE TOKEN ==========
    
    @GetMapping("/validate")
    public Map<String, Object> validateToken(@RequestHeader("Authorization") String authHeader) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String token = authHeader.replace("Bearer ", "");
            String email = jwtUtil.extractEmail(token);
            
            if (jwtUtil.validateToken(token, email)) {
                response.put("valid", true);
                response.put("email", email);
            } else {
                response.put("valid", false);
            }
        } catch (Exception e) {
            response.put("valid", false);
            response.put("error", e.getMessage());
        }
        
        return response;
    }
}
