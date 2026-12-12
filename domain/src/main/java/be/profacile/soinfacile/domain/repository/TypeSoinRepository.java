package be.profacile.soinfacile.domain.repository;

import be.profacile.soinfacile.domain.model.TypeSoin;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TypeSoinRepository extends JpaRepository<TypeSoin, Long> {
    @EntityGraph(attributePaths = "professions")
    Optional<TypeSoin> findByLibelleIgnoreCase(String value);

    @Override
    @EntityGraph(attributePaths = "professions")
    Optional<TypeSoin> findById(Long id);

    @Override
    @EntityGraph(attributePaths = "professions")
    List<TypeSoin> findAll();
}
