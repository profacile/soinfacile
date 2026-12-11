package be.profacile.soinfacile.domain.repository;

import be.profacile.soinfacile.domain.model.Prestataire;
import be.profacile.soinfacile.domain.model.StatutCompte;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PrestataireRepository extends JpaRepository<Prestataire, Long> {
    List<Prestataire> findByStatutCompte(StatutCompte value);

    java.util.Optional<Prestataire> findByEmail(String email);

    /**
     * Verrou du compte parent : sérialise aussi deux rendez-vous distincts du même planning. SQL
     * explicite, testé sur H2 ; compatible avec SELECT FOR UPDATE de PostgreSQL. Le verrou JPA du
     * sous-type JOINED ne produisait pas FOR UPDATE sur ce moteur.
     */
    @org.springframework.data.jpa.repository.Query(
            value = "select id from utilisateur where id = :id for update",
            nativeQuery = true)
    java.util.Optional<Long> verrouillerCompte(
            @org.springframework.data.repository.query.Param("id") Long id);

    default java.util.Optional<Prestataire> findForModification(Long id) {
        return verrouillerCompte(id).flatMap(this::findById);
    }

    @org.springframework.data.jpa.repository.Query(
            "select distinct p from Prestataire p join p.zonesIntervention z where p.statutCompte ="
                + " be.profacile.soinfacile.domain.model.StatutCompte.VALIDE and p.profession.id in"
                + " :professions and z.codePostal = :code")
    org.springframework.data.domain.Page<Prestataire> rechercherEligibles(
            @org.springframework.data.repository.query.Param("professions")
                    java.util.Set<Long> professions,
            @org.springframework.data.repository.query.Param("code") String code,
            org.springframework.data.domain.Pageable pageable);
}
