package be.saintluc.healthcare.healthtrackerpro.controller;

import be.saintluc.healthcare.healthtrackerpro.dto.CreateUserRequest;
import be.saintluc.healthcare.healthtrackerpro.dto.UserDTO;
import be.saintluc.healthcare.healthtrackerpro.entity.enums.Role;
import be.saintluc.healthcare.healthtrackerpro.entity.User;
import be.saintluc.healthcare.healthtrackerpro.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/users")
@Tag(name = "Users", description = "API de gestion des utilisateurs - TESTS")
public class UserTestController {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Liste tous les utilisateurs", description = "Récupère la liste de tous les utilisateurs")
    public ResponseEntity<?> getAllUsers() {
        try {
            List<User> users = userRepository.findAll();
            
            List<UserDTO> userDTOs = users.stream().map(user -> {
                UserDTO dto = new UserDTO();
                dto.setId(user.getId());
                dto.setUsername(user.getUsername());
                dto.setEmail(user.getEmail());
                dto.setFirstName(user.getFirstName());
                dto.setLastName(user.getLastName());
                dto.setRole(user.getRole());
                dto.setEnabled(user.isEnabled());
                dto.setCreatedAt(user.getCreatedAt());
                dto.setLastLogin(user.getLastLogin());
                return dto;
            }).collect(Collectors.toList());
            
            Map<String, Object> response = new HashMap<>();
            response.put("users", userDTOs);
            response.put("total", users.size());
            response.put("timestamp", LocalDateTime.now());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Erreur lors de la récupération des utilisateurs: " + e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('DOCTOR')")
    @Operation(summary = "Détails d'un utilisateur", description = "Récupère les détails d'un utilisateur par ID")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        try {
            User user = userRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID: " + id));
            
            UserDTO userDTO = new UserDTO();
            userDTO.setId(user.getId());
            userDTO.setUsername(user.getUsername());
            userDTO.setEmail(user.getEmail());
            userDTO.setFirstName(user.getFirstName());
            userDTO.setLastName(user.getLastName());
            userDTO.setRole(user.getRole());
            userDTO.setEnabled(user.isEnabled());
            userDTO.setCreatedAt(user.getCreatedAt());
            userDTO.setLastLogin(user.getLastLogin());
            
            return ResponseEntity.ok(userDTO);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    @GetMapping("/by-role/{role}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Utilisateurs par rôle", description = "Récupère les utilisateurs d'un rôle spécifique")
    public ResponseEntity<?> getUsersByRole(@PathVariable String role) {
        try {
            Role userRole = Role.valueOf(role.toUpperCase());
            List<User> users = userRepository.findByRole(userRole);
            
            List<UserDTO> userDTOs = users.stream().map(user -> {
                UserDTO dto = new UserDTO();
                dto.setId(user.getId());
                dto.setUsername(user.getUsername());
                dto.setEmail(user.getEmail());
                dto.setFirstName(user.getFirstName());
                dto.setLastName(user.getLastName());
                dto.setRole(user.getRole());
                dto.setEnabled(user.isEnabled());
                dto.setCreatedAt(user.getCreatedAt());
                dto.setLastLogin(user.getLastLogin());
                return dto;
            }).collect(Collectors.toList());
            
            Map<String, Object> response = new HashMap<>();
            response.put("users", userDTOs);
            response.put("role", role);
            response.put("total", users.size());
            response.put("timestamp", LocalDateTime.now());
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Rôle invalide: " + role + ". Rôles valides: ADMIN, DOCTOR, NURSE, PATIENT");
            return ResponseEntity.badRequest().body(errorResponse);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Erreur: " + e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Créer un utilisateur", description = "Crée un nouvel utilisateur")
    public ResponseEntity<?> createUser(@Valid @RequestBody CreateUserRequest request) {
        try {
            if (userRepository.existsByUsername(request.getUsername())) {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("error", "Le nom d'utilisateur existe déjà: " + request.getUsername());
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
            if (userRepository.existsByEmail(request.getEmail())) {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("error", "L'email existe déjà: " + request.getEmail());
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
            User user = new User(
                request.getUsername(),
                request.getEmail(),
                passwordEncoder.encode(request.getPassword()),
                request.getFirstName(),
                request.getLastName(),
                request.getRole()
            );
            
            User savedUser = userRepository.save(user);
            
            UserDTO userDTO = new UserDTO();
            userDTO.setId(savedUser.getId());
            userDTO.setUsername(savedUser.getUsername());
            userDTO.setEmail(savedUser.getEmail());
            userDTO.setFirstName(savedUser.getFirstName());
            userDTO.setLastName(savedUser.getLastName());
            userDTO.setRole(savedUser.getRole());
            userDTO.setEnabled(savedUser.isEnabled());
            userDTO.setCreatedAt(savedUser.getCreatedAt());
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Utilisateur créé avec succès");
            response.put("user", userDTO);
            response.put("timestamp", LocalDateTime.now());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Erreur lors de la création: " + e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Statistiques des utilisateurs", description = "Statistiques par rôle")
    public ResponseEntity<?> getUserStats() {
        try {
            Map<String, Object> stats = new HashMap<>();
            
            // Compter par rôle
            for (Role role : Role.values()) {
                List<User> users = userRepository.findByRole(role);
                stats.put(role.name().toLowerCase() + "s", users.size());
            }
            
            // Total général
            long totalUsers = userRepository.count();
            stats.put("total", totalUsers);
            stats.put("timestamp", LocalDateTime.now());
            
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Erreur lors du calcul des statistiques: " + e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Supprimer un utilisateur", description = "Supprime un utilisateur par ID")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        try {
            User user = userRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID: " + id));
            
            userRepository.delete(user);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Utilisateur supprimé avec succès");
            response.put("deletedUser", user.getUsername());
            response.put("timestamp", LocalDateTime.now());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Erreur lors de la suppression: " + e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
}