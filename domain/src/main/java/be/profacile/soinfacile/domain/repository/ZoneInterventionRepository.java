package be.profacile.soinfacile.domain.repository;

import be.profacile.soinfacile.domain.model.ZoneIntervention;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ZoneInterventionRepository extends JpaRepository<ZoneIntervention, Long> {
    List<ZoneIntervention> findByCodePostal(String value);

    List<ZoneIntervention> findByPrestataireId(Long id);

    boolean existsByPrestataireIdAndCodePostal(Long id, String codePostal);
}
