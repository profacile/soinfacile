package be.profacile.soinfacile.domain.repository;

import be.profacile.soinfacile.domain.model.Prestataire;
import be.profacile.soinfacile.domain.model.StatutCompte;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PrestataireRepository extends JpaRepository<Prestataire, Long> {
    List<Prestataire> findByStatutCompte(StatutCompte value);

    Optional<Prestataire> findByEmail(String email);

    /**
     * Verrou du compte parent : sérialise aussi deux rendez-vous distincts du même planning. SQL
     * explicite, testé sur H2 ; compatible avec SELECT FOR UPDATE de PostgreSQL. Le verrou JPA du
     * sous-type JOINED ne produisait pas FOR UPDATE sur ce moteur.
     */
    @Query(value = "select id from utilisateur where id = :id for update", nativeQuery = true)
    Optional<Long> verrouillerCompte(@Param("id") Long id);

    default Optional<Prestataire> findForModification(Long id) {
        return verrouillerCompte(id).flatMap(this::findById);
    }

    @Query(
            "select distinct p from Prestataire p join p.zonesIntervention z where p.statutCompte ="
                + " be.profacile.soinfacile.domain.model.StatutCompte.VALIDE and p.profession.id in"
                + " :professions and z.codePostal = :code")
    Page<Prestataire> rechercherEligibles(
            @Param("professions") Set<Long> professions,
            @Param("code") String code,
            Pageable pageable);
}
