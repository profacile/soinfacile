package be.saintluc.healthcare.healthtrackerpro.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/test")
@Tag(name = "Test", description = "API de test pour vérifier l'authentification et les autorisations")
public class TestController {
    
    @GetMapping("/all")
    @Operation(summary = "Accès public", description = "Endpoint accessible à tous")
    public ResponseEntity<?> allAccess() {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Contenu public accessible à tous");
        response.put("timestamp", LocalDateTime.now());
        response.put("access", "PUBLIC");
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/user")
    @PreAuthorize("hasRole('USER') or hasRole('PATIENT') or hasRole('DOCTOR') or hasRole('ADMIN')")
    @Operation(summary = "Accès utilisateur", description = "Endpoint accessible aux utilisateurs authentifiés")
    public ResponseEntity<?> userAccess() {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Contenu utilisateur");
        response.put("timestamp", LocalDateTime.now());
        response.put("access", "USER");
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/patient")
    @PreAuthorize("hasRole('PATIENT') or hasRole('DOCTOR') or hasRole('ADMIN')")
    @Operation(summary = "Accès patient", description = "Endpoint accessible aux patients, médecins et admins")
    public ResponseEntity<?> patientAccess() {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Contenu patient");
        response.put("timestamp", LocalDateTime.now());
        response.put("access", "PATIENT");
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/doctor")
    @PreAuthorize("hasRole('DOCTOR') or hasRole('ADMIN')")
    @Operation(summary = "Accès médecin", description = "Endpoint accessible aux médecins et admins")
    public ResponseEntity<?> doctorAccess() {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Contenu médecin");
        response.put("timestamp", LocalDateTime.now());
        response.put("access", "DOCTOR");
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Accès admin", description = "Endpoint accessible aux admins seulement")
    public ResponseEntity<?> adminAccess() {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Contenu administrateur");
        response.put("timestamp", LocalDateTime.now());
        response.put("access", "ADMIN");
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/health")
    @Operation(summary = "Status santé", description = "Vérifie que l'API fonctionne")
    public ResponseEntity<?> healthCheck() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("message", "HealthTracker API is running");
        response.put("timestamp", LocalDateTime.now());
        response.put("version", "1.0.0");
        
        return ResponseEntity.ok(response);
    }
}