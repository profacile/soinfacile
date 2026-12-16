package be.saintluc.healthcare.healthtrackerpro.repository;

import be.saintluc.healthcare.healthtrackerpro.entity.enums.Role;
import be.saintluc.healthcare.healthtrackerpro.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("Tests du UserRepository")
class UserRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UserRepository userRepository;

    private User adminUser;
    private User doctorUser;
    private User patientUser;

    @BeforeEach
    void setUp() {
        // Créer des utilisateurs de test
        adminUser = new User("admin", "admin@test.com", "password", 
                           "Admin", "User", Role.ADMIN);
        
        doctorUser = new User("doctor", "doctor@test.com", "password", 
                            "Dr. John", "Smith", Role.DOCTOR);
        
        patientUser = new User("patient", "patient@test.com", "password", 
                             "Jane", "Doe", Role.PATIENT);

        // Les sauvegarder via EntityManager pour les tests
        entityManager.persist(adminUser);
        entityManager.persist(doctorUser);
        entityManager.persist(patientUser);
        entityManager.flush();
    }

    @Test
    @DisplayName("Test findByUsername - utilisateur existant")
    void testFindByUsername_ExistingUser() {
        Optional<User> found = userRepository.findByUsername("admin");
        
        assertTrue(found.isPresent());
        assertEquals("admin", found.get().getUsername());
        assertEquals("Admin", found.get().getFirstName());
        assertEquals(Role.ADMIN, found.get().getRole());
    }

    @Test
    @DisplayName("Test findByUsername - utilisateur inexistant")
    void testFindByUsername_NonExistingUser() {
        Optional<User> found = userRepository.findByUsername("nonexistent");
        
        assertFalse(found.isPresent());
    }

    @Test
    @DisplayName("Test findByEmail - email existant")
    void testFindByEmail_ExistingEmail() {
        Optional<User> found = userRepository.findByEmail("doctor@test.com");
        
        assertTrue(found.isPresent());
        assertEquals("doctor", found.get().getUsername());
        assertEquals("Dr. John", found.get().getFirstName());
        assertEquals(Role.DOCTOR, found.get().getRole());
    }

    @Test
    @DisplayName("Test findByEmail - email inexistant")
    void testFindByEmail_NonExistingEmail() {
        Optional<User> found = userRepository.findByEmail("nonexistent@test.com");
        
        assertFalse(found.isPresent());
    }

    @Test
    @DisplayName("Test existsByUsername - utilisateur existant")
    void testExistsByUsername_ExistingUser() {
        assertTrue(userRepository.existsByUsername("admin"));
        assertTrue(userRepository.existsByUsername("doctor"));
        assertTrue(userRepository.existsByUsername("patient"));
    }

    @Test
    @DisplayName("Test existsByUsername - utilisateur inexistant")
    void testExistsByUsername_NonExistingUser() {
        assertFalse(userRepository.existsByUsername("nonexistent"));
    }

    @Test
    @DisplayName("Test existsByEmail - email existant")
    void testExistsByEmail_ExistingEmail() {
        assertTrue(userRepository.existsByEmail("admin@test.com"));
        assertTrue(userRepository.existsByEmail("doctor@test.com"));
        assertTrue(userRepository.existsByEmail("patient@test.com"));
    }

    @Test
    @DisplayName("Test existsByEmail - email inexistant")
    void testExistsByEmail_NonExistingEmail() {
        assertFalse(userRepository.existsByEmail("nonexistent@test.com"));
    }

    @Test
    @DisplayName("Test findByRole - rôle ADMIN")
    void testFindByRole_Admin() {
        List<User> admins = userRepository.findByRole(Role.ADMIN);
        
        assertEquals(1, admins.size());
        assertEquals("admin", admins.get(0).getUsername());
        assertEquals(Role.ADMIN, admins.get(0).getRole());
    }

    @Test
    @DisplayName("Test findByRole - rôle DOCTOR")
    void testFindByRole_Doctor() {
        List<User> doctors = userRepository.findByRole(Role.DOCTOR);
        
        assertEquals(1, doctors.size());
        assertEquals("doctor", doctors.get(0).getUsername());
        assertEquals(Role.DOCTOR, doctors.get(0).getRole());
    }

    @Test
    @DisplayName("Test findByRole - rôle PATIENT")
    void testFindByRole_Patient() {
        List<User> patients = userRepository.findByRole(Role.PATIENT);
        
        assertEquals(1, patients.size());
        assertEquals("patient", patients.get(0).getUsername());
        assertEquals(Role.PATIENT, patients.get(0).getRole());
    }

    @Test
    @DisplayName("Test findByRole - rôle sans utilisateurs")
    void testFindByRole_NoUsers() {
        List<User> nurses = userRepository.findByRole(Role.NURSE);
        
        assertTrue(nurses.isEmpty());
    }

    @Test
    @DisplayName("Test de création et sauvegarde d'un utilisateur")
    void testSaveUser() {
        User newUser = new User("newuser", "newuser@test.com", "password", 
                              "New", "User", Role.NURSE);
        
        User saved = userRepository.save(newUser);
        
        assertNotNull(saved.getId());
        assertEquals("newuser", saved.getUsername());
        assertEquals("newuser@test.com", saved.getEmail());
        assertEquals(Role.NURSE, saved.getRole());
        assertTrue(saved.isEnabled());
    }

    @Test
    @DisplayName("Test de suppression d'un utilisateur")
    void testDeleteUser() {
        // Vérifier que l'utilisateur existe
        assertTrue(userRepository.existsByUsername("patient"));
        
        // Supprimer l'utilisateur
        userRepository.delete(patientUser);
        entityManager.flush();
        
        // Vérifier qu'il n'existe plus
        assertFalse(userRepository.existsByUsername("patient"));
    }

    @Test
    @DisplayName("Test du comptage d'utilisateurs")
    void testCountUsers() {
        long count = userRepository.count();
        assertEquals(3, count); // admin, doctor, patient
    }

    @Test
    @DisplayName("Test des contraintes d'unicité - username")
    void testUniqueUsername() {
        User duplicateUser = new User("admin", "different@test.com", "password", 
                                    "Different", "User", Role.PATIENT);
        
        // Cette assertion dépend de la configuration de votre base de test
        // En général, cela devrait lever une exception
        assertThrows(Exception.class, () -> {
            userRepository.save(duplicateUser);
            entityManager.flush();
        });
    }

    @Test
    @DisplayName("Test des contraintes d'unicité - email")
    void testUniqueEmail() {
        User duplicateUser = new User("different", "admin@test.com", "password", 
                                    "Different", "User", Role.PATIENT);
        
        // Cette assertion dépend de la configuration de votre base de test
        assertThrows(Exception.class, () -> {
            userRepository.save(duplicateUser);
            entityManager.flush();
        });
    }

    @Test
    @DisplayName("Test de mise à jour d'un utilisateur")
    void testUpdateUser() {
        // Récupérer un utilisateur
        User user = userRepository.findByUsername("admin").orElse(null);
        assertNotNull(user);
        
        // Modifier des propriétés
        user.setFirstName("Updated Admin");
        user.setEmail("updated.admin@test.com");
        
        // Sauvegarder
        User updated = userRepository.save(user);
        entityManager.flush();
        
        // Vérifier les modifications
        assertEquals("Updated Admin", updated.getFirstName());
        assertEquals("updated.admin@test.com", updated.getEmail());
        assertEquals("admin", updated.getUsername()); // Username inchangé
    }
}