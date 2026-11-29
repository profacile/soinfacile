package be.profacile.soinfacile.domain.repository;

import be.profacile.soinfacile.domain.model.Disponibilite;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DisponibiliteRepository extends JpaRepository<Disponibilite, Long> {
    List<Disponibilite> findByPrestataireId(Long value);
}