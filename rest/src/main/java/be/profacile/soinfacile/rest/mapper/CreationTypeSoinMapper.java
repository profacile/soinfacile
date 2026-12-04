package be.profacile.soinfacile.rest.mapper;

import be.profacile.soinfacile.domain.model.TypeSoin;
import be.profacile.soinfacile.rest.dto.request.CreationTypeSoinRequest;
import org.springframework.stereotype.Component;

/** Mapping pur : aucune règle métier, aucun accès repository. */
@Component
public class CreationTypeSoinMapper {

    public TypeSoin toEntity(CreationTypeSoinRequest request) {
        if (request == null) throw new IllegalArgumentException("DTO requis");
        TypeSoin entity = new TypeSoin();
        entity.setLibelle(request.libelle());
        if (request.prescriptionRequise() != null) entity.setPrescriptionRequise(request.prescriptionRequise());
        if (request.dureeMinutes() != null) entity.setDureeMinutes(request.dureeMinutes());
        return entity;
    }
}
