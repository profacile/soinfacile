package be.saintluc.healthcare.healthtrackerpro.config;

import be.saintluc.healthcare.healthtrackerpro.entity.Patient;
import be.saintluc.healthcare.healthtrackerpro.entity.User;
import be.saintluc.healthcare.healthtrackerpro.entity.enums.Gender;
import be.saintluc.healthcare.healthtrackerpro.entity.enums.Role;
import be.saintluc.healthcare.healthtrackerpro.repository.PatientRepository;
import be.saintluc.healthcare.healthtrackerpro.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        logger.info("Initializing demo data...");

        // Créer les utilisateurs par défaut si aucun n'existe
        if (userRepository.count() == 0) {
            createDefaultUsers();
            logger.info("Demo users initialized successfully!");
        } else {
            logger.info("Users already exist, skipping user initialization.");
        }

        // Créer les patients par défaut si aucun n'existe
        if (patientRepository.count() == 0) {
            createDefaultPatients();
            logger.info("Demo patients initialized successfully!");
        } else {
            logger.info("Patients already exist, skipping patient initialization.");
        }

        logger.info("Demo data initialization complete!");
    }

    private void createDefaultUsers() {
        // Admin
        User admin = new User(
                "admin",
                "admin@healthtracker.com",
                passwordEncoder.encode("admin123"),
                "Admin",
                "System",
                Role.ADMIN
        );
        userRepository.save(admin);
        logger.info("Created admin user: admin / admin123");

        // Médecin
        User doctor = new User(
                "doctor1",
                "doctor@healthtracker.com",
                passwordEncoder.encode("doctor123"),
                "Dr. Jules",
                "Wafo",
                Role.DOCTOR
        );
        userRepository.save(doctor);
        logger.info("Created doctor user: doctor1 / doctor123");

        // Infirmière
        User nurse = new User(
                "nurse1",
                "nurse@healthtracker.com",
                passwordEncoder.encode("nurse123"),
                "Dorvale",
                "Noffe",
                Role.NURSE
        );
        userRepository.save(nurse);
        logger.info("Created nurse user: nurse1 / nurse123");

        // Patient utilisateur (sera lié à une entité Patient)
        User patient = new User(
                "patient1",
                "patient@healthtracker.com",
                passwordEncoder.encode("patient123"),
                "Christian",
                "Motio",
                Role.PATIENT
        );
        userRepository.save(patient);
        logger.info("Created patient user: patient1 / patient123");
    }

    private void createDefaultPatients() {
        try {
            logger.info("Creating demo patients...");

            // Patient 1 - Christian Motio (utilisateur existant)
            User patientUser1 = userRepository.findByUsername("patient1")
                    .orElseThrow(() -> new RuntimeException("Patient user not found"));

            Patient patient1 = new Patient(
                    patientUser1,
                    generatePatientNumber(1),
                    LocalDate.of(1990, 5, 15),
                    Gender.MALE
            );
            patient1.setPhone("0498123456");
            patient1.setBloodType("A+");
            patient1.setAddress("123 Rue de la Paix, 1200 Bruxelles");
            patient1.setAllergies("Aucune allergie connue");
            patient1.setMedicalHistory("Antécédents familiaux de diabète");
            patientRepository.save(patient1);
            logger.info("✅ Created patient: {} - {}", patient1.getPatientNumber(), patient1.getFullName());

            // Patient 2 - Créer un nouvel utilisateur patient
            User patientUser2 = new User(
                    "marie.dupont",
                    "marie.dupont@saintluc.be",
                    passwordEncoder.encode("patient123"),
                    "Marie",
                    "Dupont",
                    Role.PATIENT
            );
            User savedUser2 = userRepository.save(patientUser2);

            Patient patient2 = new Patient(
                    savedUser2,
                    generatePatientNumber(2),
                    LocalDate.of(1985, 3, 22),
                    Gender.FEMALE
            );
            patient2.setPhone("0499654321");
            patient2.setBloodType("O-");
            patient2.setAddress("456 Avenue Louise, 1050 Ixelles");
            patient2.setAllergies("Pénicilline, Arachides");
            patient2.setEmergencyContact("Pierre Dupont");
            patient2.setEmergencyPhone("0476543210");
            patient2.setMedicalHistory("Asthme léger");
            patientRepository.save(patient2);
            logger.info("✅ Created patient: {} - {}", patient2.getPatientNumber(), patient2.getFullName());

            // Patient 3 - Sophie Leroy
            User patientUser3 = new User(
                    "sophie.leroy",
                    "sophie.leroy@saintluc.be",
                    passwordEncoder.encode("patient123"),
                    "Sophie",
                    "Leroy",
                    Role.PATIENT
            );
            User savedUser3 = userRepository.save(patientUser3);

            Patient patient3 = new Patient(
                    savedUser3,
                    generatePatientNumber(3),
                    LocalDate.of(1992, 11, 8),
                    Gender.FEMALE
            );
            patient3.setPhone("0487987654");
            patient3.setBloodType("B+");
            patient3.setAddress("789 Boulevard Anspach, 1000 Bruxelles");
            patient3.setEmergencyContact("Marc Leroy");
            patient3.setEmergencyPhone("0478123456");
            patient3.setAllergies("Lactose");
            patient3.setMedicalHistory("Aucun antécédent particulier");
            patientRepository.save(patient3);
            logger.info("✅ Created patient: {} - {}", patient3.getPatientNumber(), patient3.getFullName());

            // Patient 4 - Jean Martin
            User patientUser4 = new User(
                    "jean.martin",
                    "jean.martin@saintluc.be",
                    passwordEncoder.encode("patient123"),
                    "Jean",
                    "Martin",
                    Role.PATIENT
            );
            User savedUser4 = userRepository.save(patientUser4);

            Patient patient4 = new Patient(
                    savedUser4,
                    generatePatientNumber(4),
                    LocalDate.of(1978, 7, 12),
                    Gender.MALE
            );
            patient4.setPhone("0495321654");
            patient4.setBloodType("AB+");
            patient4.setAddress("321 Chaussée de Waterloo, 1180 Uccle");
            patient4.setAllergies("Aucune");
            patient4.setMedicalHistory("Hypertension contrôlée");
            patientRepository.save(patient4);
            logger.info("✅ Created patient: {} - {}", patient4.getPatientNumber(), patient4.getFullName());

            // Patient 5 - Emma Dubois
            User patientUser5 = new User(
                    "emma.dubois",
                    "emma.dubois@saintluc.be",
                    passwordEncoder.encode("patient123"),
                    "Emma",
                    "Dubois",
                    Role.PATIENT
            );
            User savedUser5 = userRepository.save(patientUser5);

            Patient patient5 = new Patient(
                    savedUser5,
                    generatePatientNumber(5),
                    LocalDate.of(2000, 2, 28),
                    Gender.FEMALE
            );
            patient5.setPhone("0486789123");
            patient5.setBloodType("O+");
            patient5.setAddress("654 Rue Royale, 1210 Saint-Josse");
            patient5.setEmergencyContact("Claire Dubois");
            patient5.setEmergencyPhone("0477654321");
            patient5.setAllergies("Pollen, Poussière");
            patient5.setMedicalHistory("Allergies saisonnières");
            patientRepository.save(patient5);
            logger.info("✅ Created patient: {} - {}", patient5.getPatientNumber(), patient5.getFullName());

            logger.info("🎉 Total patients created: {}", patientRepository.count());

        } catch (Exception e) {
            logger.error("❌ Error creating demo patients: {}", e.getMessage());
            e.printStackTrace();
        }
    }

    private String generatePatientNumber(int sequence) {
        int year = LocalDate.now().getYear();
        return String.format("SL%d%04d", year, sequence);
    }
}