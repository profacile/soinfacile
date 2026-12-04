package be.profacile.soinfacile.domain.repository;

import be.profacile.soinfacile.domain.model.Prestataire;
import be.profacile.soinfacile.domain.model.StatutCompte;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PrestataireRepository extends JpaRepository<Prestataire, Long> {
    List<Prestataire> findByStatutCompte(StatutCompte value);
    java.util.Optional<Prestataire> findByEmail(String email);
}
