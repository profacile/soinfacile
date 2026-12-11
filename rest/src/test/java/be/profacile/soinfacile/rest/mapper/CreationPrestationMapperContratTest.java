package be.profacile.soinfacile.rest.mapper;

import static org.junit.jupiter.api.Assertions.*;

import be.profacile.soinfacile.rest.dto.request.*;

import org.junit.jupiter.api.Test;

class PrestationMapperContratTest {

    @Test
    void leMappingConserveLaSaisieSansCreerIdentiteNiDroits() {
        var request =
                new CreationPrestationRequest(
                        10L,
                        10L,
                        java.time.LocalDateTime.now().plusDays(3),
                        "Exemple",
                        new CreationPrescriptionFictiveRequest(
                                "Exemple", "fictif://stockage-protege"));
        var entity = new PrestationMapper().toEntity(request);
        assertEquals(request.remarques(), entity.getRemarques());
        assertNull(entity.getId(), "L’identifiant appartient à la persistance, pas au JSON");
        assertEquals(request.dateHeure(), entity.getDateHeure());
        assertNull(entity.getStatut(), "statut est fixé ou chargé par le service");
        assertNull(entity.getPatient(), "patient est fixé ou chargé par le service");
        assertNull(entity.getPrestataire(), "prestataire est fixé ou chargé par le service");
    }
}
