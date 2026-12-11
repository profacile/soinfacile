package be.profacile.soinfacile.domain.repository;

import be.profacile.soinfacile.domain.model.Patient;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PatientRepository extends JpaRepository<Patient, Long> {
    Optional<Patient> findByEmail(String value);

    /**
     * Verrou du compte parent : sérialise aussi deux rendez-vous distincts du même planning. SQL
     * explicite, testé sur H2 ; compatible avec SELECT FOR UPDATE de PostgreSQL. Le verrou JPA du
     * sous-type JOINED ne produisait pas FOR UPDATE sur ce moteur.
     */
    @Query(value = "select id from utilisateur where id = :id for update", nativeQuery = true)
    Optional<Long> verrouillerCompte(@Param("id") Long id);

    default Optional<Patient> findForModification(Long id) {
        return verrouillerCompte(id).flatMap(this::findById);
    }
}
