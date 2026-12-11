package be.profacile.soinfacile.rest.mapper;

import be.profacile.soinfacile.domain.model.Profession;
import be.profacile.soinfacile.domain.model.TypeSoin;
import be.profacile.soinfacile.rest.dto.request.CreationTypeSoinRequest;
import be.profacile.soinfacile.rest.dto.response.TypeSoinResponse;
import org.springframework.stereotype.Component;

/** Mapping REST pur : DTO ↔ entité, sans accès à la base. */
@Component
public class TypeSoinMapper {

    public TypeSoin toEntity(CreationTypeSoinRequest request) {
        if (request == null) throw new IllegalArgumentException("DTO requis");
        TypeSoin entity = new TypeSoin();
        entity.setLibelle(request.libelle());
        if (request.prescriptionRequise() != null)
            entity.setPrescriptionRequise(request.prescriptionRequise());
        if (request.dureeMinutes() != null) entity.setDureeMinutes(request.dureeMinutes());
        return entity;
    }

    public TypeSoinResponse toResponse(TypeSoin entity) {
        if (entity == null) throw new IllegalArgumentException("Entité requise");
        return new TypeSoinResponse(
                entity.getId(),
                entity.getLibelle(),
                entity.getPrescriptionRequise(),
                entity.getDureeMinutes(),
                entity.getProfessions().stream().map(Profession::getId).sorted().toList());
    }
}
