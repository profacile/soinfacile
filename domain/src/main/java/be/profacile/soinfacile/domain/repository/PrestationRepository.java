package be.profacile.soinfacile.domain.repository;

import be.profacile.soinfacile.domain.model.Prestation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PrestationRepository extends JpaRepository<Prestation, Long> {
    List<Prestation> findByPrestataireIdOrderByDateHeureAsc(Long value);

    @org.springframework.data.jpa.repository.Lock(
            jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select x from Prestation x where x.id = :id")
    java.util.Optional<Prestation> findForModification(
            @org.springframework.data.repository.query.Param("id") Long id);

    List<Prestation> findByPatientIdOrderByDateHeureAsc(Long id);

    List<Prestation> findByPrestataireIdAndDateHeureBetweenOrderByDateHeureAsc(
            Long id, java.time.LocalDateTime debut, java.time.LocalDateTime fin);

    List<Prestation> findByPrestataireIdAndStatutAndDateHeureGreaterThanEqual(
            Long id,
            be.profacile.soinfacile.domain.model.StatutPrestation statut,
            java.time.LocalDateTime debut);
}
