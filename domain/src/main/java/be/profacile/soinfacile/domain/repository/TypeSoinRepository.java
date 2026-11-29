package be.profacile.soinfacile.domain.repository;

import be.profacile.soinfacile.domain.model.TypeSoin;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TypeSoinRepository extends JpaRepository<TypeSoin, Long> {
    Optional<TypeSoin> findByLibelleIgnoreCase(String value);
}