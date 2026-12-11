package be.profacile.soinfacile.domain.repository;

import be.profacile.soinfacile.domain.model.TypeSoin;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TypeSoinRepository extends JpaRepository<TypeSoin, Long> {
    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = "professions")
    Optional<TypeSoin> findByLibelleIgnoreCase(String value);

    @Override
    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = "professions")
    java.util.Optional<TypeSoin> findById(Long id);

    @Override
    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = "professions")
    java.util.List<TypeSoin> findAll();
}
