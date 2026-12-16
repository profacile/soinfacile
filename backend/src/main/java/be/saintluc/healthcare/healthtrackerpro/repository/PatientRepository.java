package be.saintluc.healthcare.healthtrackerpro.repository;

import be.saintluc.healthcare.healthtrackerpro.entity.Patient;
import be.saintluc.healthcare.healthtrackerpro.entity.enums.Gender;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {

    Optional<Patient> findByPatientNumber(String patientNumber);

    // Recherche par numéro patient (contient)
    List<Patient> findByPatientNumberContainingIgnoreCase(String patientNumber);

    Optional<Patient> findByUserId(Long userId);

    // Statistiques par genre
    long countByGender(Gender gender);

    // Patients créés après une date
    long countByCreatedAtAfter(LocalDateTime date);

    Boolean existsByPatientNumber(String patientNumber);

    @Query("SELECT p FROM Patient p WHERE " +
            "(LOWER(p.user.firstName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(p.user.lastName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(p.patientNumber) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Patient> findBySearchTerm(@Param("search") String search, Pageable pageable);

    @Query("SELECT p FROM Patient p WHERE p.birthDate BETWEEN :startDate AND :endDate")
    List<Patient> findByBirthDateBetween(@Param("startDate") LocalDate startDate,
                                         @Param("endDate") LocalDate endDate);

    @Query("SELECT p FROM Patient p JOIN p.appointments a WHERE a.doctor.id = :doctorId")
    List<Patient> findPatientsByDoctorId(@Param("doctorId") Long doctorId);

    @Query("SELECT COUNT(p) FROM Patient p")
    Long countAllPatients();
}
