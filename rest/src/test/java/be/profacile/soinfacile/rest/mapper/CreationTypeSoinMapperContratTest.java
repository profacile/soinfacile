package be.profacile.soinfacile.rest.mapper;

import be.profacile.soinfacile.rest.dto.request.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class CreationTypeSoinMapperContratTest {

    @Test
    void leMappingConserveLaSaisieSansCreerIdentiteNiDroits() {
        var request = new CreationTypeSoinRequest("Exemple", true, 2, java.util.Set.of(10L));
        var entity = new CreationTypeSoinMapper().toEntity(request);
        assertEquals(request.prescriptionRequise(), entity.getPrescriptionRequise());
        assertEquals(request.dureeMinutes(), entity.getDureeMinutes());
        assertNull(entity.getId(), "L’identifiant appartient à la persistance, pas au JSON");
        assertEquals(request.libelle(), entity.getLibelle());
    }
}
