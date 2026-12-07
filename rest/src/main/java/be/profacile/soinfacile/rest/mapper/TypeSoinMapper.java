package be.profacile.soinfacile.rest.mapper;

import be.profacile.soinfacile.domain.model.TypeSoin;
import be.profacile.soinfacile.rest.dto.response.ProfessionResponse;
import be.profacile.soinfacile.rest.dto.response.TypeSoinResponse;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Component;

/** Mapping pur entité → réponse : aucune donnée patient, professions triées par libellé. */
@Component
public class TypeSoinMapper {
    private final ProfessionMapper professionMapper;

    public TypeSoinMapper(ProfessionMapper professionMapper) {
        this.professionMapper = professionMapper;
    }

    public TypeSoinResponse toResponse(TypeSoin soin) {
        if (soin == null) throw new IllegalArgumentException("Type de soin requis");
        List<ProfessionResponse> professions = soin.getProfessions() == null ? List.of()
                : soin.getProfessions().stream()
                        .map(professionMapper::toResponse)
                        .sorted(Comparator.comparing(ProfessionResponse::libelle,
                                Comparator.nullsLast(Comparator.naturalOrder())))
                        .toList();
        return new TypeSoinResponse(soin.getId(), soin.getLibelle(), soin.getDureeMinutes(),
                soin.getPrescriptionRequise(), professions);
    }
}