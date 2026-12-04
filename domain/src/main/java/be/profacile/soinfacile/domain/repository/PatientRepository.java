package be.profacile.soinfacile.domain.repository;

import be.profacile.soinfacile.domain.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Long> {
    Optional<Patient> findByEmail(String value);
}
