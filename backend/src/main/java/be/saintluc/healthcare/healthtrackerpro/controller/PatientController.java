package be.saintluc.healthcare.healthtrackerpro.controller;

import be.saintluc.healthcare.healthtrackerpro.dto.UserDTO;
import be.saintluc.healthcare.healthtrackerpro.entity.Patient;
import be.saintluc.healthcare.healthtrackerpro.entity.User;
import be.saintluc.healthcare.healthtrackerpro.entity.enums.Gender;
import be.saintluc.healthcare.healthtrackerpro.entity.enums.Role;
import be.saintluc.healthcare.healthtrackerpro.repository.PatientRepository;
import be.saintluc.healthcare.healthtrackerpro.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/patients")
@Tag(name = "Patients", description = "API de gestion des patients")
public class PatientController {

    @Autowired
    private PatientRepository patientRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping
    @PreAuthorize("hasRole('DOCTOR') or hasRole('NURSE') or hasRole('ADMIN')")
    @Operation(summary = "Liste des patients", description = "Récupère la liste paginée des patients avec filtres")
    public ResponseEntity<?> getAllPatients(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) Integer ageMin,
            @RequestParam(required = false) Integer ageMax,
            @RequestParam(required = false) String bloodType) {
        
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
            
            // Pour simplicité, récupérer tous les patients et filtrer
            // Dans une vraie app, utilisez des requêtes JPA avec Specification
            Page<Patient> patients = patientRepository.findAll(pageable);
            
            // Enrichir les données
            List<PatientDTO> patientDTOs = patients.getContent().stream()
                .map(this::convertToDTO)
                .toList();
            
            Map<String, Object> response = new HashMap<>();
            response.put("content", patientDTOs);
            response.put("totalElements", patients.getTotalElements());
            response.put("totalPages", patients.getTotalPages());
            response.put("size", patients.getSize());
            response.put("number", patients.getNumber());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Erreur lors de la récupération des patients: " + e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('DOCTOR') or hasRole('NURSE') or hasRole('ADMIN')")
    @Operation(summary = "Détails d'un patient", description = "Récupère les détails d'un patient par ID")
    public ResponseEntity<?> getPatientById(@PathVariable Long id) {
        try {
            Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient non trouvé avec l'ID: " + id));
            
            PatientDTO patientDTO = convertToDTO(patient);
            return ResponseEntity.ok(patientDTO);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @GetMapping("/search")
    @PreAuthorize("hasRole('DOCTOR') or hasRole('NURSE') or hasRole('ADMIN')")
    @Operation(summary = "Recherche de patients", description = "Recherche des patients par nom ou numéro")
    public ResponseEntity<?> searchPatients(@RequestParam String search) {
        try {
            // Implémentez la recherche selon vos besoins
            List<Patient> patients = patientRepository.findByPatientNumberContainingIgnoreCase(search);
            
            List<PatientDTO> patientDTOs = patients.stream()
                .map(this::convertToDTO)
                .toList();
            
            return ResponseEntity.ok(patientDTOs);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Erreur lors de la recherche: " + e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @PostMapping
    @PreAuthorize("hasRole('DOCTOR') or hasRole('NURSE') or hasRole('ADMIN')")
    @Operation(summary = "Créer un patient", description = "Crée un nouveau patient")
    public ResponseEntity<?> createPatient(@Valid @RequestBody PatientCreateRequest request) {
        try {
            // Vérifier si l'utilisateur existe déjà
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
            
            // Créer l'utilisateur
            User user = new User(
                request.getUsername(),
                request.getEmail(),
                passwordEncoder.encode(request.getPassword()),
                request.getFirstName(),
                request.getLastName(),
                Role.PATIENT
            );
            User savedUser = userRepository.save(user);
            
            // Générer un numéro patient unique
            String patientNumber = generatePatientNumber();
            
            // Créer le patient
            Patient patient = new Patient(
                savedUser,
                patientNumber,
                LocalDate.parse(request.getBirthDate()),
                Gender.valueOf(request.getGender())
            );
            
            // Remplir les champs optionnels
            if (request.getPhone() != null) patient.setPhone(request.getPhone());
            if (request.getAddress() != null) patient.setAddress(request.getAddress());
            if (request.getEmergencyContact() != null) patient.setEmergencyContact(request.getEmergencyContact());
            if (request.getEmergencyPhone() != null) patient.setEmergencyPhone(request.getEmergencyPhone());
            if (request.getBloodType() != null) patient.setBloodType(request.getBloodType());
            if (request.getAllergies() != null) patient.setAllergies(request.getAllergies());
            if (request.getMedicalHistory() != null) patient.setMedicalHistory(request.getMedicalHistory());
            
            Patient savedPatient = patientRepository.save(patient);
            
            PatientDTO patientDTO = convertToDTO(savedPatient);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Patient créé avec succès");
            response.put("patient", patientDTO);
            response.put("timestamp", LocalDateTime.now());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Erreur lors de la création: " + e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN') or hasRole('DOCTOR')")
    @Operation(summary = "Statistiques des patients", description = "Récupère les statistiques des patients")
    public ResponseEntity<?> getPatientStats() {
        try {
            Map<String, Object> stats = new HashMap<>();
            
            long totalPatients = patientRepository.count();
            stats.put("total", totalPatients);
            
            // Statistiques par genre
            long maleCount = patientRepository.countByGender(Gender.MALE);
            long femaleCount = patientRepository.countByGender(Gender.FEMALE);
            stats.put("maleCount", maleCount);
            stats.put("femaleCount", femaleCount);
            
            // Patients créés ce mois
            LocalDateTime startOfMonth = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
            long newThisMonth = patientRepository.countByCreatedAtAfter(startOfMonth);
            stats.put("newThisMonth", newThisMonth);
            
            stats.put("timestamp", LocalDateTime.now());
            
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Erreur lors du calcul des statistiques: " + e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    // Méthodes utilitaires
    private PatientDTO convertToDTO(Patient patient) {
        PatientDTO dto = new PatientDTO();
        dto.setId(patient.getId());
        dto.setPatientNumber(patient.getPatientNumber());
        dto.setBirthDate(patient.getBirthDate().toString());
        dto.setGender(patient.getGender().name());
        dto.setPhone(patient.getPhone());
        dto.setAddress(patient.getAddress());
        dto.setEmergencyContact(patient.getEmergencyContact());
        dto.setEmergencyPhone(patient.getEmergencyPhone());
        dto.setBloodType(patient.getBloodType());
        dto.setAllergies(patient.getAllergies());
        dto.setMedicalHistory(patient.getMedicalHistory());
        dto.setCreatedAt(patient.getCreatedAt().toString());
        dto.setUpdatedAt(patient.getUpdatedAt().toString());
        
        // Calculer l'âge
        dto.setAge(Period.between(patient.getBirthDate(), LocalDate.now()).getYears());
        
        // Informations utilisateur
        if (patient.getUser() != null) {
            UserDTO userDTO = new UserDTO();
            userDTO.setId(patient.getUser().getId());
            userDTO.setUsername(patient.getUser().getUsername());
            userDTO.setEmail(patient.getUser().getEmail());
            userDTO.setFirstName(patient.getUser().getFirstName());
            userDTO.setLastName(patient.getUser().getLastName());
            userDTO.setRole(patient.getUser().getRole());
            userDTO.setEnabled(patient.getUser().isEnabled());
            dto.setUser(userDTO);
            dto.setFullName(patient.getUser().getFirstName() + " " + patient.getUser().getLastName());
        }
        
        return dto;
    }

    private String generatePatientNumber() {
        // Générer un numéro patient unique (format: P + année + numéro séquentiel)
        int year = LocalDate.now().getYear();
        long count = patientRepository.count() + 1;
        return String.format("P%d%04d", year, count);
    }

    // Classes DTO pour les requêtes
    public static class PatientCreateRequest {
        private String username;
        private String email;
        private String firstName;
        private String lastName;
        private String password;
        private String birthDate;
        private String gender;
        private String phone;
        private String address;
        private String emergencyContact;
        private String emergencyPhone;
        private String bloodType;
        private String allergies;
        private String medicalHistory;
        
        // Getters et setters...
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        
        public String getFirstName() { return firstName; }
        public void setFirstName(String firstName) { this.firstName = firstName; }
        
        public String getLastName() { return lastName; }
        public void setLastName(String lastName) { this.lastName = lastName; }
        
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        
        public String getBirthDate() { return birthDate; }
        public void setBirthDate(String birthDate) { this.birthDate = birthDate; }
        
        public String getGender() { return gender; }
        public void setGender(String gender) { this.gender = gender; }
        
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        
        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }
        
        public String getEmergencyContact() { return emergencyContact; }
        public void setEmergencyContact(String emergencyContact) { this.emergencyContact = emergencyContact; }
        
        public String getEmergencyPhone() { return emergencyPhone; }
        public void setEmergencyPhone(String emergencyPhone) { this.emergencyPhone = emergencyPhone; }
        
        public String getBloodType() { return bloodType; }
        public void setBloodType(String bloodType) { this.bloodType = bloodType; }
        
        public String getAllergies() { return allergies; }
        public void setAllergies(String allergies) { this.allergies = allergies; }
        
        public String getMedicalHistory() { return medicalHistory; }
        public void setMedicalHistory(String medicalHistory) { this.medicalHistory = medicalHistory; }
    }

    public static class PatientDTO {
        private Long id;
        private UserDTO user;
        private String patientNumber;
        private String birthDate;
        private String gender;
        private String phone;
        private String address;
        private String emergencyContact;
        private String emergencyPhone;
        private String bloodType;
        private String allergies;
        private String medicalHistory;
        private String createdAt;
        private String updatedAt;
        private Integer age;
        private String fullName;
        
        // Getters et setters...
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        
        public UserDTO getUser() { return user; }
        public void setUser(UserDTO user) { this.user = user; }
        
        public String getPatientNumber() { return patientNumber; }
        public void setPatientNumber(String patientNumber) { this.patientNumber = patientNumber; }
        
        public String getBirthDate() { return birthDate; }
        public void setBirthDate(String birthDate) { this.birthDate = birthDate; }
        
        public String getGender() { return gender; }
        public void setGender(String gender) { this.gender = gender; }
        
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        
        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }
        
        public String getEmergencyContact() { return emergencyContact; }
        public void setEmergencyContact(String emergencyContact) { this.emergencyContact = emergencyContact; }
        
        public String getEmergencyPhone() { return emergencyPhone; }
        public void setEmergencyPhone(String emergencyPhone) { this.emergencyPhone = emergencyPhone; }
        
        public String getBloodType() { return bloodType; }
        public void setBloodType(String bloodType) { this.bloodType = bloodType; }
        
        public String getAllergies() { return allergies; }
        public void setAllergies(String allergies) { this.allergies = allergies; }
        
        public String getMedicalHistory() { return medicalHistory; }
        public void setMedicalHistory(String medicalHistory) { this.medicalHistory = medicalHistory; }
        
        public String getCreatedAt() { return createdAt; }
        public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
        
        public String getUpdatedAt() { return updatedAt; }
        public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
        
        public Integer getAge() { return age; }
        public void setAge(Integer age) { this.age = age; }
        
        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
    }
}