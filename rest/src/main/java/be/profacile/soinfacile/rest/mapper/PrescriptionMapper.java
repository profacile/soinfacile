package be.profacile.soinfacile.rest.mapper;

import be.profacile.soinfacile.domain.model.*;
import be.profacile.soinfacile.domain.model.Prescription;
import be.profacile.soinfacile.rest.dto.request.CreationPrescriptionFictiveRequest;
import be.profacile.soinfacile.rest.dto.response.PrescriptionResponse;

import org.springframework.stereotype.Component;

/** Mapping REST pur : DTO ↔ entité, sans accès à la base. */
@Component
public class PrescriptionMapper {

    public Prescription toEntity(CreationPrescriptionFictiveRequest request) {
        if (request == null) throw new IllegalArgumentException("DTO requis");
        Prescription entity = new Prescription();
        entity.setNomFichier(request.nomFichier());
        entity.setCheminChiffre(request.referenceStockageProtege());
        return entity;
    }

    public PrescriptionResponse toResponse(Prescription entity) {
        if (entity == null) throw new IllegalArgumentException("Entité requise");
        return new PrescriptionResponse(
                entity.getId(),
                entity.getNomFichier(),
                entity.getDateAjout(),
                entity.getPrestation() == null ? null : entity.getPrestation().getId());
    }
}
