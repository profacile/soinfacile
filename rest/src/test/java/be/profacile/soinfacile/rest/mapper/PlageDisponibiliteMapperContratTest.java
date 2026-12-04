package be.profacile.soinfacile.rest.mapper;

import be.profacile.soinfacile.rest.dto.request.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class PlageDisponibiliteMapperContratTest {

    @Test
    void leMappingConserveLaSaisieSansCreerIdentiteNiDroits() {
        var request = new PlageDisponibiliteRequest(be.profacile.soinfacile.domain.model.JourSemaine.values()[0], java.time.LocalTime.of(9,0), java.time.LocalTime.of(17,0));
        var entity = new PlageDisponibiliteMapper().toEntity(request);
        assertEquals(request.heureDebut(), entity.getHeureDebut());
        assertEquals(request.heureFin(), entity.getHeureFin());
        assertNull(entity.getId(), "L’identifiant appartient à la persistance, pas au JSON");
        assertEquals(request.jour(), entity.getJour());
        assertNull(entity.getPrestataire(), "prestataire est fixé ou chargé par le service");
    }
}
