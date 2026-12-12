package be.profacile.soinfacile.rest.mapper;

import be.profacile.soinfacile.domain.model.ZoneIntervention;
import be.profacile.soinfacile.rest.dto.response.ZoneInterventionResponse;
import org.springframework.stereotype.Component;

@Component
public class ZoneInterventionMapper {
    public ZoneInterventionResponse toResponse(ZoneIntervention entity) {
        if (entity == null) throw new IllegalArgumentException("Entité requise");
        return new ZoneInterventionResponse(entity.getId(), entity.getCodePostal());
    }
}
