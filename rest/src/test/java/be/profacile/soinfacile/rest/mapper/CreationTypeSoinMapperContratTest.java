package be.profacile.soinfacile.rest.mapper;

import static org.junit.jupiter.api.Assertions.*;

import be.profacile.soinfacile.rest.dto.request.*;

import org.junit.jupiter.api.Test;

import java.util.Set;

class TypeSoinMapperContratTest {

    @Test
    void leMappingConserveLaSaisieSansCreerIdentiteNiDroits() {
        var request = new CreationTypeSoinRequest("Exemple", true, 2, Set.of(10L));
        var entity = new TypeSoinMapper(new ProfessionMapper()).toEntity(request);
        assertEquals(request.prescriptionRequise(), entity.getPrescriptionRequise());
        assertEquals(request.dureeMinutes(), entity.getDureeMinutes());
        assertNull(entity.getId(), "L’identifiant appartient à la persistance, pas au JSON");
        assertEquals(request.libelle(), entity.getLibelle());
    }
}
