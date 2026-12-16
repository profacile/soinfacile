package be.saintluc.healthcare.healthtrackerpro.integration;

import be.saintluc.healthcare.healthtrackerpro.entity.enums.Role;
import be.saintluc.healthcare.healthtrackerpro.entity.User;
import be.saintluc.healthcare.healthtrackerpro.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureWebMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("Tests d'intégration - Authentification")
class AuthenticationIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(webApplicationContext)
                .apply(springSecurity())
                .build();

        // Créer un utilisateur de test
        User testUser = new User("testuser", "test@example.com", 
                               passwordEncoder.encode("password123"), 
                               "Test", "User", Role.DOCTOR);
        userRepository.save(testUser);
    }

    @Test
    @DisplayName("Test de connexion réussie")
    void testSuccessfulLogin() throws Exception {
        String loginRequest = """
                {
                    "username": "testuser",
                    "password": "password123"
                }
                """;

        MvcResult result = mockMvc.perform(post("/auth/signin")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginRequest))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.type").value("Bearer"))
                .andExpect(jsonPath("$.username").value("testuser"))
                .andExpect(jsonPath("$.firstName").value("Test"))
                .andExpect(jsonPath("$.lastName").value("User"))
                .andExpect(jsonPath("$.role").value("DOCTOR"))
                .andReturn();

        String responseContent = result.getResponse().getContentAsString();
        assertTrue(responseContent.contains("token"));
        assertTrue(responseContent.contains("Bearer"));
    }

    @Test
    @DisplayName("Test de connexion avec mot de passe incorrect")
    void testLoginWithWrongPassword() throws Exception {
        String loginRequest = """
                {
                    "username": "testuser",
                    "password": "wrongpassword"
                }
                """;

        mockMvc.perform(post("/auth/signin")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginRequest))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Test de connexion avec utilisateur inexistant")
    void testLoginWithNonExistentUser() throws Exception {
        String loginRequest = """
                {
                    "username": "nonexistent",
                    "password": "password123"
                }
                """;

        mockMvc.perform(post("/auth/signin")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginRequest))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Test d'inscription réussie")
    void testSuccessfulSignup() throws Exception {
        String signupRequest = """
                {
                    "username": "newuser",
                    "email": "newuser@example.com",
                    "password": "newpassword123",
                    "firstName": "New",
                    "lastName": "User",
                    "role": "PATIENT"
                }
                """;

        mockMvc.perform(post("/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(signupRequest))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value("Utilisateur enregistré avec succès !"));

        // Vérifier que l'utilisateur a été créé en base
        assertTrue(userRepository.existsByUsername("newuser"));
        assertTrue(userRepository.existsByEmail("newuser@example.com"));
    }

    @Test
    @DisplayName("Test d'inscription avec username déjà existant")
    void testSignupWithExistingUsername() throws Exception {
        String signupRequest = """
                {
                    "username": "testuser",
                    "email": "different@example.com",
                    "password": "password123",
                    "firstName": "Different",
                    "lastName": "User",
                    "role": "PATIENT"
                }
                """;

        mockMvc.perform(post("/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(signupRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Le nom d'utilisateur est déjà pris !"));
    }

    @Test
    @DisplayName("Test d'inscription avec email déjà existant")
    void testSignupWithExistingEmail() throws Exception {
        String signupRequest = """
                {
                    "username": "differentuser",
                    "email": "test@example.com",
                    "password": "password123",
                    "firstName": "Different",
                    "lastName": "User",
                    "role": "PATIENT"
                }
                """;

        mockMvc.perform(post("/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(signupRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("L'adresse email est déjà utilisée !"));
    }

    @Test
    @DisplayName("Test d'accès aux endpoints publics")
    void testPublicEndpoints() throws Exception {
        // Test endpoint de santé
        mockMvc.perform(get("/test/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.message").value("HealthTracker API is running"));

        // Test endpoint public
        mockMvc.perform(get("/test/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Contenu public accessible à tous"))
                .andExpect(jsonPath("$.access").value("PUBLIC"));
    }

    @Test
    @DisplayName("Test d'accès à un endpoint protégé sans authentification")
    void testProtectedEndpointWithoutAuth() throws Exception {
        mockMvc.perform(get("/api/test/user"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Test d'accès à un endpoint protégé avec authentification")
    void testProtectedEndpointWithAuth() throws Exception {
        // D'abord, se connecter pour obtenir un token
        String loginRequest = """
                {
                    "username": "testuser",
                    "password": "password123"
                }
                """;

        MvcResult loginResult = mockMvc.perform(post("/auth/signin")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginRequest))
                .andExpect(status().isOk())
                .andReturn();

        String loginResponse = loginResult.getResponse().getContentAsString();
        String token = objectMapper.readTree(loginResponse).get("token").asText();

        // Utiliser le token pour accéder à un endpoint protégé
        mockMvc.perform(get("/test/user")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Contenu utilisateur"))
                .andExpect(jsonPath("$.access").value("USER"));
    }

    @Test
    @DisplayName("Test d'accès au profil utilisateur")
    void testGetUserProfile() throws Exception {
        // Se connecter
        String loginRequest = """
                {
                    "username": "testuser",
                    "password": "password123"
                }
                """;

        MvcResult loginResult = mockMvc.perform(post("/auth/signin")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginRequest))
                .andExpect(status().isOk())
                .andReturn();

        String loginResponse = loginResult.getResponse().getContentAsString();
        String token = objectMapper.readTree(loginResponse).get("token").asText();

        // Récupérer le profil
        mockMvc.perform(get("/auth/me")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("testuser"))
                .andExpect(jsonPath("$.email").value("test@example.com"))
                .andExpect(jsonPath("$.firstName").value("Test"))
                .andExpect(jsonPath("$.lastName").value("User"))
                .andExpect(jsonPath("$.role").value("DOCTOR"));
    }

    @Test
    @DisplayName("Test de token invalide")
    void testInvalidToken() throws Exception {
        String invalidToken = "invalid.token.here";

        mockMvc.perform(get("/api/test/user")
                .header("Authorization", "Bearer " + invalidToken))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Test de déconnexion")
    void testLogout() throws Exception {
        mockMvc.perform(post("/auth/logout"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Déconnexion réussie"));
    }
}