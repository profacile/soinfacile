package be.profacile.soinfacile.rest.mapper;

import be.profacile.soinfacile.domain.model.Profession;
import be.profacile.soinfacile.rest.dto.response.ProfessionResponse;

import org.springframework.stereotype.Component;

/** Mapping pur entité → réponse : aucune règle métier, aucun accès repository. */
@Component
public class ProfessionMapper {

    public ProfessionResponse toResponse(Profession profession) {
        if (profession == null) throw new IllegalArgumentException("Profession requise");
        return new ProfessionResponse(profession.getId(), profession.getLibelle());
    }
}
