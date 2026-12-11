package be.profacile.soinfacile.domain.repository;

import be.profacile.soinfacile.domain.model.Prestation;
import be.profacile.soinfacile.domain.model.StatutPrestation;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PrestationRepository extends JpaRepository<Prestation, Long> {
    List<Prestation> findByPrestataireIdOrderByDateHeureAsc(Long value);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select x from Prestation x where x.id = :id")
    Optional<Prestation> findForModification(@Param("id") Long id);

    List<Prestation> findByPatientIdOrderByDateHeureAsc(Long id);

    List<Prestation> findByPrestataireIdAndDateHeureBetweenOrderByDateHeureAsc(
            Long id, LocalDateTime debut, LocalDateTime fin);

    List<Prestation> findByPrestataireIdAndStatutAndDateHeureGreaterThanEqual(
            Long id, StatutPrestation statut, LocalDateTime debut);
}
