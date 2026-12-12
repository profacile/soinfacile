package be.profacile.soinfacile.rest.mapper;

import static org.junit.jupiter.api.Assertions.*;

import be.profacile.soinfacile.domain.model.Prestataire;
import be.profacile.soinfacile.domain.model.Profession;
import be.profacile.soinfacile.domain.model.StatutCompte;
import be.profacile.soinfacile.domain.model.TypeSoin;
import be.profacile.soinfacile.rest.dto.response.PrestataireResponse;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Set;

/** Données fictives uniquement. */
class ReferentielResponseMapperTest {
    private final ProfessionMapper professionMapper = new ProfessionMapper();
    private final TypeSoinMapper typeSoinMapper = new TypeSoinMapper(professionMapper);
    private final PrestataireMapper prestataireMapper = new PrestataireMapper();

    private Profession profession(String libelle) {
        Profession p = new Profession();
        p.setLibelle(libelle);
        return p;
    }

    @Test
    void professionExposeSeulementIdEtLibelle() {
        var r = professionMapper.toResponse(profession("Infirmier fictif"));
        assertEquals("Infirmier fictif", r.libelle());
    }

    @Test
    void typeSoinExposeDureePrescriptionEtProfessionsTriees() {
        TypeSoin soin = new TypeSoin();
        soin.setLibelle("Soin fictif");
        soin.setDureeMinutes(30);
        soin.setPrescriptionRequise(true);
        soin.setProfessions(Set.of(profession("Zeta fictive"), profession("Alpha fictive")));

        var r = typeSoinMapper.toResponse(soin);

        assertEquals("Soin fictif", r.libelle());
        assertEquals(30, r.dureeMinutes());
        assertTrue(r.prescriptionRequise());
        assertEquals("Alpha fictive", r.professions().get(0).libelle());
        assertEquals("Zeta fictive", r.professions().get(1).libelle());
    }

    @Test
    void prestataireNExposeAucuneDonneeDeCompte() {
        Prestataire p = new Prestataire();
        p.setNom("Exemple");
        p.setPrenom("Prestataire");
        p.setEmail("compte@example.invalid");
        p.setNumeroProfessionnel("FICTIF-1");
        p.setStatutCompte(StatutCompte.VALIDE);
        p.setProfession(profession("Infirmier fictif"));

        var r = prestataireMapper.toResponse(p);

        assertEquals("Exemple", r.nom());
        assertEquals("Infirmier fictif", r.profession());
        assertEquals("VALIDE", r.statutCompte());
        // La réponse ne contient structurellement ni email, ni mot de passe, ni numéro
        // professionnel.
        var champs =
                Arrays.stream(PrestataireResponse.class.getRecordComponents())
                        .map(c -> c.getName())
                        .toList();
        assertFalse(champs.contains("email"));
        assertFalse(champs.contains("motDePasse"));
        assertFalse(champs.contains("numeroProfessionnel"));
    }

    @Test
    void entreeNulleRefusee() {
        assertThrows(IllegalArgumentException.class, () -> prestataireMapper.toResponse(null));
    }
}
