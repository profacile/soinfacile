package be.saintluc.healthcare.healthtrackerpro.controller;


import be.saintluc.healthcare.healthtrackerpro.config.JwtUtils;
import be.saintluc.healthcare.healthtrackerpro.dto.CreateUserRequest;
import be.saintluc.healthcare.healthtrackerpro.dto.JwtResponse;
import be.saintluc.healthcare.healthtrackerpro.dto.LoginRequest;
import be.saintluc.healthcare.healthtrackerpro.dto.UserDTO;
import be.saintluc.healthcare.healthtrackerpro.entity.User;
import be.saintluc.healthcare.healthtrackerpro.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/auth")
@Tag(name = "Authentication", description = "API d'authentification")
public class AuthController {
    @Autowired
    AuthenticationManager authenticationManager;
    
    @Autowired
    UserRepository userRepository;
    
    @Autowired
    PasswordEncoder encoder;
    
    @Autowired
    JwtUtils jwtUtils;
    
    @PostMapping("/signin")
    @Operation(summary = "Connexion utilisateur", description = "Authentifie un utilisateur et retourne un token JWT")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));
        
        SecurityContextHolder.getContext().setAuthentication(authentication);

        String jwt = jwtUtils.generateJwtToken(authentication);
        
        User user = (User) authentication.getPrincipal();
        
        // Mettre à jour la date de dernière connexion
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);
        
        return ResponseEntity.ok(new JwtResponse(jwt,
                                               user.getId(),
                                               user.getUsername(),
                                               user.getEmail(),
                                               user.getFirstName(),
                                               user.getLastName(),
                                               user.getRole()));
    }
    
    @PostMapping("/signup")
    @Operation(summary = "Inscription utilisateur", description = "Crée un nouveau compte utilisateur")
    public ResponseEntity<?> registerUser(@Valid @RequestBody CreateUserRequest signUpRequest) {
        Map<String, String> response = new HashMap<>();
        
        if (userRepository.existsByUsername(signUpRequest.getUsername())) {
            response.put("error", "Le nom d'utilisateur est déjà pris !");
            return ResponseEntity.badRequest().body(response);
        }
        
        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
            response.put("error", "L'adresse email est déjà utilisée !");
            return ResponseEntity.badRequest().body(response);
        }
        
        // Créer le nouvel utilisateur
        User user = new User(signUpRequest.getUsername(),
                           signUpRequest.getEmail(),
                           encoder.encode(signUpRequest.getPassword()),
                           signUpRequest.getFirstName(),
                           signUpRequest.getLastName(),
                           signUpRequest.getRole());
        
        userRepository.save(user);
        
        response.put("message", "Utilisateur enregistré avec succès !");
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/refresh")
    @Operation(summary = "Rafraîchir le token", description = "Génère un nouveau token JWT")
    public ResponseEntity<?> refreshToken(@RequestHeader("Authorization") String token) {
        try {
            String jwt = token.substring(7); // Remove "Bearer " prefix
            String username = jwtUtils.getUserNameFromJwtToken(jwt);
            
            if (jwtUtils.validateJwtToken(jwt)) {
                String newToken = jwtUtils.generateTokenFromUsername(username);
                
                Map<String, String> response = new HashMap<>();
                response.put("token", newToken);
                response.put("type", "Bearer");
                
                return ResponseEntity.ok(response);
            }
        } catch (Exception e) {
            Map<String, String> response = new HashMap<>();
            response.put("error", "Token invalide");
            return ResponseEntity.badRequest().body(response);
        }
        
        Map<String, String> response = new HashMap<>();
        response.put("error", "Impossible de rafraîchir le token");
        return ResponseEntity.badRequest().body(response);
    }
    
    @GetMapping("/me")
    @Operation(summary = "Profil utilisateur", description = "Retourne les informations de l'utilisateur connecté")
    public ResponseEntity<?> getCurrentUser(Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.badRequest().body("Utilisateur non authentifié");
        }
        
        User user = (User) authentication.getPrincipal();
        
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
    }
    
    @PostMapping("/logout")
    @Operation(summary = "Déconnexion", description = "Déconnecte l'utilisateur")
    public ResponseEntity<?> logoutUser() {
        SecurityContextHolder.clearContext();
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Déconnexion réussie");
        return ResponseEntity.ok(response);
    }
}