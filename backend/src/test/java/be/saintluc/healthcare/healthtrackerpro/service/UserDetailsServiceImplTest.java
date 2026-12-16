package be.saintluc.healthcare.healthtrackerpro.service;

import be.saintluc.healthcare.healthtrackerpro.entity.enums.Role;
import be.saintluc.healthcare.healthtrackerpro.entity.User;
import be.saintluc.healthcare.healthtrackerpro.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests du UserDetailsServiceImpl")
class UserDetailsServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserDetailsServiceImpl userDetailsService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User("testuser", "test@example.com", "password123", 
                          "Test", "User", Role.DOCTOR);
        testUser.setId(1L);
    }

    @Test
    @DisplayName("Test loadUserByUsername - utilisateur existant")
    void testLoadUserByUsername_ExistingUser() {
        // Arrange
        when(userRepository.findByUsername("testuser"))
            .thenReturn(Optional.of(testUser));

        // Act
        UserDetails userDetails = userDetailsService.loadUserByUsername("testuser");

        // Assert
        assertNotNull(userDetails);
        assertEquals("testuser", userDetails.getUsername());
        assertEquals("password123", userDetails.getPassword());
        assertTrue(userDetails.isEnabled());
        assertTrue(userDetails.isAccountNonExpired());
        assertTrue(userDetails.isAccountNonLocked());
        assertTrue(userDetails.isCredentialsNonExpired());
        
        // Vérifier les autorités
        assertEquals(1, userDetails.getAuthorities().size());
        assertTrue(userDetails.getAuthorities().stream()
            .anyMatch(auth -> auth.getAuthority().equals("ROLE_DOCTOR")));

        // Vérifier que le repository a été appelé
        verify(userRepository, times(1)).findByUsername("testuser");
    }

    @Test
    @DisplayName("Test loadUserByUsername - utilisateur inexistant")
    void testLoadUserByUsername_UserNotFound() {
        // Arrange
        when(userRepository.findByUsername("nonexistent"))
            .thenReturn(Optional.empty());

        // Act & Assert
        UsernameNotFoundException exception = assertThrows(
            UsernameNotFoundException.class,
            () -> userDetailsService.loadUserByUsername("nonexistent")
        );

        assertEquals("User Not Found with username: nonexistent", exception.getMessage());
        
        // Vérifier que le repository a été appelé
        verify(userRepository, times(1)).findByUsername("nonexistent");
    }

    @Test
    @DisplayName("Test loadUserByUsername - utilisateur désactivé")
    void testLoadUserByUsername_DisabledUser() {
        // Arrange
        testUser.setEnabled(false);
        when(userRepository.findByUsername("testuser"))
            .thenReturn(Optional.of(testUser));

        // Act
        UserDetails userDetails = userDetailsService.loadUserByUsername("testuser");

        // Assert
        assertNotNull(userDetails);
        assertFalse(userDetails.isEnabled()); // Utilisateur désactivé
        
        verify(userRepository, times(1)).findByUsername("testuser");
    }

    @Test
    @DisplayName("Test loadUserByUsername - différents rôles")
    void testLoadUserByUsername_DifferentRoles() {
        // Test ADMIN
        testUser.setRole(Role.ADMIN);
        when(userRepository.findByUsername("testuser"))
            .thenReturn(Optional.of(testUser));

        UserDetails adminDetails = userDetailsService.loadUserByUsername("testuser");
        assertTrue(adminDetails.getAuthorities().stream()
            .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN")));

        // Test PATIENT
        testUser.setRole(Role.PATIENT);
        UserDetails patientDetails = userDetailsService.loadUserByUsername("testuser");
        assertTrue(patientDetails.getAuthorities().stream()
            .anyMatch(auth -> auth.getAuthority().equals("ROLE_PATIENT")));

        // Test NURSE
        testUser.setRole(Role.NURSE);
        UserDetails nurseDetails = userDetailsService.loadUserByUsername("testuser");
        assertTrue(nurseDetails.getAuthorities().stream()
            .anyMatch(auth -> auth.getAuthority().equals("ROLE_NURSE")));
    }

    @Test
    @DisplayName("Test loadUserByUsername - gestion des exceptions du repository")
    void testLoadUserByUsername_RepositoryException() {
        // Arrange
        when(userRepository.findByUsername(anyString()))
            .thenThrow(new RuntimeException("Database error"));

        // Act & Assert
        assertThrows(RuntimeException.class, 
            () -> userDetailsService.loadUserByUsername("testuser"));
        
        verify(userRepository, times(1)).findByUsername("testuser");
    }

    @Test
    @DisplayName("Test loadUserByUsername - username null")
    void testLoadUserByUsername_NullUsername() {
        // Act & Assert
        assertThrows(UsernameNotFoundException.class,
            () -> userDetailsService.loadUserByUsername(null));
    }

    @Test
    @DisplayName("Test loadUserByUsername - username vide")
    void testLoadUserByUsername_EmptyUsername() {
        // Arrange
        when(userRepository.findByUsername(""))
            .thenReturn(Optional.empty());

        // Act & Assert
        UsernameNotFoundException exception = assertThrows(
            UsernameNotFoundException.class,
            () -> userDetailsService.loadUserByUsername("")
        );

        assertEquals("User Not Found with username: ", exception.getMessage());
    }

    @Test
    @DisplayName("Test loadUserByUsername - case sensitivity")
    void testLoadUserByUsername_CaseSensitive() {
        // Arrange
        when(userRepository.findByUsername("TESTUSER"))
            .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(UsernameNotFoundException.class,
            () -> userDetailsService.loadUserByUsername("TESTUSER"));
        
        // Vérifier que la recherche est sensible à la casse
        verify(userRepository, never()).findByUsername("testuser");
        verify(userRepository, times(1)).findByUsername("TESTUSER");
    }
}