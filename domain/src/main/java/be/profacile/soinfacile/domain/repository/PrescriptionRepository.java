package be.profacile.soinfacile.domain.repository;

import be.profacile.soinfacile.domain.model.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {
    Optional<Prescription> findByPrestationId(Long value);
}
