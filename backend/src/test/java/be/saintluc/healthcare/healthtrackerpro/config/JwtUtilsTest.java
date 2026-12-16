package be.saintluc.healthcare.healthtrackerpro.config;

import be.saintluc.healthcare.healthtrackerpro.entity.enums.Role;
import be.saintluc.healthcare.healthtrackerpro.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.context.ActiveProfiles;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@DisplayName("Tests des utilitaires JWT")
class JwtUtilsTest {

    @Autowired
    private JwtUtils jwtUtils;

    private User testUser;
    private Authentication authentication;

    @BeforeEach
    void setUp() {
        testUser = new User("testuser", "test@example.com", "password", 
                          "Test", "User", Role.DOCTOR);
        authentication = new UsernamePasswordAuthenticationToken(testUser, null, testUser.getAuthorities());
    }

    @Test
    @DisplayName("Test de génération de token JWT")
    void testGenerateJwtToken() {
        String token = jwtUtils.generateJwtToken(authentication);
        
        assertNotNull(token);
        assertFalse(token.isEmpty());
        assertTrue(token.startsWith("eyJ")); // Format JWT standard
    }

    @Test
    @DisplayName("Test de génération de token à partir du username")
    void testGenerateTokenFromUsername() {
        String token = jwtUtils.generateTokenFromUsername("testuser");
        
        assertNotNull(token);
        assertFalse(token.isEmpty());
        assertTrue(token.startsWith("eyJ"));
    }

    @Test
    @DisplayName("Test d'extraction du username depuis le token")
    void testGetUserNameFromJwtToken() {
        String token = jwtUtils.generateJwtToken(authentication);
        String extractedUsername = jwtUtils.getUserNameFromJwtToken(token);
        
        assertEquals("testuser", extractedUsername);
    }

    @Test
    @DisplayName("Test de validation d'un token valide")
    void testValidateJwtToken_ValidToken() {
        String token = jwtUtils.generateJwtToken(authentication);
        boolean isValid = jwtUtils.validateJwtToken(token);
        
        assertTrue(isValid);
    }

    @Test
    @DisplayName("Test de validation d'un token invalide")
    void testValidateJwtToken_InvalidToken() {
        String invalidToken = "invalid.token.here";
        boolean isValid = jwtUtils.validateJwtToken(invalidToken);
        
        assertFalse(isValid);
    }

    @Test
    @DisplayName("Test de validation d'un token malformé")
    void testValidateJwtToken_MalformedToken() {
        String malformedToken = "notajwttoken";
        boolean isValid = jwtUtils.validateJwtToken(malformedToken);
        
        assertFalse(isValid);
    }

    @Test
    @DisplayName("Test de validation d'un token null")
    void testValidateJwtToken_NullToken() {
        boolean isValid = jwtUtils.validateJwtToken(null);
        
        assertFalse(isValid);
    }

    @Test
    @DisplayName("Test de validation d'un token vide")
    void testValidateJwtToken_EmptyToken() {
        boolean isValid = jwtUtils.validateJwtToken("");
        
        assertFalse(isValid);
    }

    @Test
    @DisplayName("Test d'extraction de la date d'expiration")
    void testGetExpirationDateFromJwtToken() {
        String token = jwtUtils.generateJwtToken(authentication);
        Date expirationDate = jwtUtils.getExpirationDateFromJwtToken(token);
        
        assertNotNull(expirationDate);
        assertTrue(expirationDate.after(new Date())); // Le token n'est pas encore expiré
    }

    @Test
    @DisplayName("Test de cohérence entre génération et extraction")
    void testTokenConsistency() {
        // Générer un token
        String token = jwtUtils.generateJwtToken(authentication);
        
        // Vérifier qu'il est valide
        assertTrue(jwtUtils.validateJwtToken(token));
        
        // Extraire le username
        String extractedUsername = jwtUtils.getUserNameFromJwtToken(token);
        assertEquals("testuser", extractedUsername);
        
        // Vérifier l'expiration
        Date expirationDate = jwtUtils.getExpirationDateFromJwtToken(token);
        assertTrue(expirationDate.after(new Date()));
    }

    @Test
    @DisplayName("Test avec différents utilisateurs")
    void testTokensForDifferentUsers() {
        // Premier utilisateur
        User user1 = new User("user1", "user1@test.com", "pass", "User", "One", Role.ADMIN);
        Authentication auth1 = new UsernamePasswordAuthenticationToken(user1, null, user1.getAuthorities());
        String token1 = jwtUtils.generateJwtToken(auth1);
        
        // Deuxième utilisateur
        User user2 = new User("user2", "user2@test.com", "pass", "User", "Two", Role.PATIENT);
        Authentication auth2 = new UsernamePasswordAuthenticationToken(user2, null, user2.getAuthorities());
        String token2 = jwtUtils.generateJwtToken(auth2);
        
        // Les tokens doivent être différents
        assertNotEquals(token1, token2);
        
        // Mais chacun doit être valide
        assertTrue(jwtUtils.validateJwtToken(token1));
        assertTrue(jwtUtils.validateJwtToken(token2));
        
        // Et extraire les bons usernames
        assertEquals("user1", jwtUtils.getUserNameFromJwtToken(token1));
        assertEquals("user2", jwtUtils.getUserNameFromJwtToken(token2));
    }

    @Test
    @DisplayName("Test de token avec caractères spéciaux dans le username")
    void testTokenWithSpecialCharacters() {
        User userSpecial = new User("test.user-123", "test@example.com", "pass", 
                                  "Test", "User", Role.DOCTOR);
        Authentication authSpecial = new UsernamePasswordAuthenticationToken(userSpecial, null, userSpecial.getAuthorities());
        
        String token = jwtUtils.generateJwtToken(authSpecial);
        
        assertTrue(jwtUtils.validateJwtToken(token));
        assertEquals("test.user-123", jwtUtils.getUserNameFromJwtToken(token));
    }
}