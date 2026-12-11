package be.profacile.soinfacile.domain.repository;

import be.profacile.soinfacile.domain.model.Prestataire;
import be.profacile.soinfacile.domain.model.StatutCompte;
import java.util.List;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PrestataireRepository extends JpaRepository<Prestataire, Long> {
    List<Prestataire> findByStatutCompte(StatutCompte value);

    Optional<Prestataire> findByEmail(String email);

    /** Prestataires d'un statut donné, couvrant le code postal et dont la profession est autorisée pour le soin. */
    @Query("""
            select p from Prestataire p
            where p.statutCompte = :statut
              and exists (select z from ZoneIntervention z
                          where z.prestataire = p and z.codePostal = :codePostal)
              and exists (select t from TypeSoin t join t.professions pr
                          where t.id = :typeSoinId and pr = p.profession)
            """)
    Page<Prestataire> rechercherPourSoinEtZone(@Param("typeSoinId") Long typeSoinId,
                                               @Param("codePostal") String codePostal,
                                               @Param("statut") StatutCompte statut,
                                               Pageable pageable);

    /** PFD-89 : verrou d'écriture sur le prestataire pour sérialiser les acceptations concurrentes de son planning. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Prestataire p where p.id = :id")
    Optional<Prestataire> verrouillerPourPlanning(@Param("id") Long id);
}
