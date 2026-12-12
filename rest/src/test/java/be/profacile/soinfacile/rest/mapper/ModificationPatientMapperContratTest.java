package be.profacile.soinfacile.rest.mapper;

import static org.junit.jupiter.api.Assertions.*;

import be.profacile.soinfacile.rest.dto.request.*;

import org.junit.jupiter.api.Test;

class PatientMapperContratTest {

    @Test
    void leMappingConserveLaSaisieSansCreerIdentiteNiDroits() {
        var request =
                new ModificationPatientRequest(
                        "Exemple", "Exemple", "Exemple", "1000", "Exemple", "Exemple");
        var entity = new PatientMapper().toEntity(request);
        assertEquals(request.prenom(), entity.getPrenom());
        assertEquals(request.adresseSoins(), entity.getAdresseSoins());
        assertEquals(request.codePostal(), entity.getCodePostal());
        assertEquals(request.personneContact(), entity.getPersonneContact());
        assertEquals(request.telephone(), entity.getTelephone());
        assertNull(entity.getId(), "L’identifiant appartient à la persistance, pas au JSON");
        assertEquals(request.nom(), entity.getNom());
        assertNull(entity.getMotDePasse(), "motDePasse est fixé ou chargé par le service");
        assertNull(entity.getRole(), "role est fixé ou chargé par le service");
    }
}
