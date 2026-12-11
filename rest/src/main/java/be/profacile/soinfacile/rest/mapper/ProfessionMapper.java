package be.profacile.soinfacile.rest.mapper;

import be.profacile.soinfacile.domain.model.Profession;
import be.profacile.soinfacile.rest.dto.response.ProfessionResponse;
import org.springframework.stereotype.Component;

@Component
public class ProfessionMapper {
    public ProfessionResponse toResponse(Profession entity) {
        if (entity == null) throw new IllegalArgumentException("Entité requise");
        return new ProfessionResponse(entity.getId(), entity.getLibelle());
    }
}
