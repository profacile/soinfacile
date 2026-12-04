package be.profacile.soinfacile.domain.repository;

import be.profacile.soinfacile.domain.model.Administrateur;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AdministrateurRepository extends JpaRepository<Administrateur, Long> {
    Optional<Administrateur> findByEmail(String value);
}
