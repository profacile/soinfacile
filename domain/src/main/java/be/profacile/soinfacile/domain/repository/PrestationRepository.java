package be.profacile.soinfacile.domain.repository;

import be.profacile.soinfacile.domain.model.Prestation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PrestationRepository extends JpaRepository<Prestation, Long> {
    List<Prestation> findByPrestataireIdOrderByDateHeureAsc(Long value);
}
