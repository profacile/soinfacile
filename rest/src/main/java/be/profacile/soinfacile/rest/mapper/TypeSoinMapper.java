package be.profacile.soinfacile.rest.mapper;

import be.profacile.soinfacile.domain.model.TypeSoin;
import be.profacile.soinfacile.rest.dto.request.CreationTypeSoinRequest;
import be.profacile.soinfacile.rest.dto.response.ProfessionResponse;
import be.profacile.soinfacile.rest.dto.response.TypeSoinResponse;

import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

/** Mapping pur entité → réponse : aucune donnée patient, professions triées par libellé. */
@Component
public class TypeSoinMapper {
    private final ProfessionMapper professionMapper;

    public TypeSoinMapper(ProfessionMapper professionMapper) {
        this.professionMapper = professionMapper;
    }

    public TypeSoin toEntity(CreationTypeSoinRequest request) {
        if (request == null) throw new IllegalArgumentException("DTO requis");
        TypeSoin entity = new TypeSoin();
        entity.setLibelle(request.libelle());
        if (request.prescriptionRequise() != null)
            entity.setPrescriptionRequise(request.prescriptionRequise());
        if (request.dureeMinutes() != null) entity.setDureeMinutes(request.dureeMinutes());
        return entity;
    }

    public TypeSoinResponse toResponse(TypeSoin soin) {
        if (soin == null) throw new IllegalArgumentException("Type de soin requis");
        List<ProfessionResponse> professions =
                soin.getProfessions() == null
                        ? List.of()
                        : soin.getProfessions().stream()
                                .map(professionMapper::toResponse)
                                .sorted(
                                        Comparator.comparing(
                                                ProfessionResponse::libelle,
                                                Comparator.nullsLast(Comparator.naturalOrder())))
                                .toList();
        return new TypeSoinResponse(
                soin.getId(),
                soin.getLibelle(),
                soin.getDureeMinutes(),
                soin.getPrescriptionRequise(),
                professions);
    }
}
