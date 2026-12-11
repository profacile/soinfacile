package be.profacile.soinfacile.domain.repository;

import be.profacile.soinfacile.domain.model.Patient;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Long> {
    Optional<Patient> findByEmail(String value);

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

    default java.util.Optional<Patient> findForModification(Long id) {
        return verrouillerCompte(id).flatMap(this::findById);
    }
}
