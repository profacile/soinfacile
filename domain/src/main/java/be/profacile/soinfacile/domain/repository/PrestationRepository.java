package be.profacile.soinfacile.domain.repository;

import be.profacile.soinfacile.domain.model.Prestation;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrestationRepository extends JpaRepository<Prestation, Long> {
    List<Prestation> findByPrestataireIdOrderByDateHeureAsc(Long value);

    /** Planning d'un prestataire sur une période, trié par date. */
    List<Prestation> findByPrestataireIdAndDateHeureBetweenOrderByDateHeureAsc(Long prestataireId,
                                                                                 LocalDateTime debut,
                                                                                 LocalDateTime fin);
}