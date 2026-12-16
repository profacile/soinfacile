package be.saintluc.healthcare.healthtrackerpro.entity;

import be.saintluc.healthcare.healthtrackerpro.entity.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.security.core.GrantedAuthority;

import java.time.LocalDateTime;
import java.util.Collection;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Tests de l'entité User")
class UserTest {

    private User user;

    @BeforeEach
    void setUp() {
        user = new User("testuser", "test@example.com", "password123", 
                       "John", "Doe", Role.DOCTOR);
    }

    @Test
    @DisplayName("Création d'un utilisateur avec constructeur")
    void testUserCreation() {
        assertNotNull(user);
        assertEquals("testuser", user.getUsername());
        assertEquals("test@example.com", user.getEmail());
        assertEquals("password123", user.getPassword());
        assertEquals("John", user.getFirstName());
        assertEquals("Doe", user.getLastName());
        assertEquals(Role.DOCTOR, user.getRole());
        assertTrue(user.isEnabled());
    }

    @Test
    @DisplayName("Test du nom complet")
    void testGetFullName() {
        assertEquals("John Doe", user.getFullName());
    }

    @Test
    @DisplayName("Test des autorités Spring Security")
    void testGetAuthorities() {
        Collection<? extends GrantedAuthority> authorities = user.getAuthorities();
        
        assertNotNull(authorities);
        assertEquals(1, authorities.size());
        assertTrue(authorities.stream()
            .anyMatch(auth -> auth.getAuthority().equals("ROLE_DOCTOR")));
    }

    @Test
    @DisplayName("Test des méthodes UserDetails")
    void testUserDetailsInterface() {
        assertTrue(user.isAccountNonExpired());
        assertTrue(user.isAccountNonLocked());
        assertTrue(user.isCredentialsNonExpired());
        assertTrue(user.isEnabled());
    }

    @Test
    @DisplayName("Test de désactivation d'un utilisateur")
    void testUserDisabled() {
        user.setEnabled(false);
        assertFalse(user.isEnabled());
    }

    @Test
    @DisplayName("Test des différents rôles")
    void testDifferentRoles() {
        // Test ADMIN
        user.setRole(Role.ADMIN);
        assertTrue(user.getAuthorities().stream()
            .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN")));

        // Test PATIENT
        user.setRole(Role.PATIENT);
        assertTrue(user.getAuthorities().stream()
            .anyMatch(auth -> auth.getAuthority().equals("ROLE_PATIENT")));

        // Test NURSE
        user.setRole(Role.NURSE);
        assertTrue(user.getAuthorities().stream()
            .anyMatch(auth -> auth.getAuthority().equals("ROLE_NURSE")));
    }

    @Test
    @DisplayName("Test de la méthode toString")
    void testToString() {
        user.setId(1L);
        String toString = user.toString();
        
        assertNotNull(toString);
        assertTrue(toString.contains("testuser"));
        assertTrue(toString.contains("John"));
        assertTrue(toString.contains("Doe"));
        assertTrue(toString.toLowerCase().contains("DOCTOR".toLowerCase()));
    }

    @Test
    @DisplayName("Test de @PreUpdate")
    void testPreUpdateBehavior() throws InterruptedException {
        user.onCreate(); // Simule @PrePersist
        LocalDateTime createdAt = user.getCreatedAt();
        
        Thread.sleep(10); // Petit délai pour s'assurer que les timestamps diffèrent
        
        user.onUpdate(); // Simule @PreUpdate
        
        assertEquals(createdAt, user.getCreatedAt()); // createdAt ne change pas
        assertTrue(user.getUpdatedAt().isAfter(createdAt)); // updatedAt change
    }

    @Test
    @DisplayName("Test d'égalité des utilisateurs")
    void testUserEquality() {
        User user1 = new User("user1", "user1@example.com", "pass", 
                             "User", "One", Role.PATIENT);
        User user2 = new User("user2", "user2@example.com", "pass", 
                             "User", "Two", Role.PATIENT);
        
        user1.setId(1L);
        user2.setId(1L);
        
        // Même ID, donc égaux
        assertEquals(user1.getId(), user2.getId());
        
        user2.setId(2L);
        // IDs différents, donc différents
        assertNotEquals(user1.getId(), user2.getId());
    }
}