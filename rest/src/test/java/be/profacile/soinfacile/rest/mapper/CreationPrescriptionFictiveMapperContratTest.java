package be.profacile.soinfacile.rest.mapper;

import be.profacile.soinfacile.rest.dto.request.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class CreationPrescriptionFictiveMapperContratTest {

    @Test
    void leMappingConserveLaSaisieSansCreerIdentiteNiDroits() {
        var request = new CreationPrescriptionFictiveRequest("Exemple", "fictif://stockage-protege");
        var entity = new CreationPrescriptionFictiveMapper().toEntity(request);
        assertEquals(request.referenceStockageProtege(), entity.getCheminChiffre());
        assertNull(entity.getId(), "L’identifiant appartient à la persistance, pas au JSON");
        assertEquals(request.nomFichier(), entity.getNomFichier());
        assertNull(entity.getDateAjout(), "dateAjout est fixé ou chargé par le service");
    }
}
