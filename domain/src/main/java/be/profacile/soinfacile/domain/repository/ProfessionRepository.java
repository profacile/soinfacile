package be.profacile.soinfacile.domain.repository;

import be.profacile.soinfacile.domain.model.Profession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ProfessionRepository extends JpaRepository<Profession, Long> {
    Optional<Profession> findByLibelleIgnoreCase(String value);
}