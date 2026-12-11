package be.profacile.soinfacile.rest.mapper;

import be.profacile.soinfacile.domain.model.*;
import be.profacile.soinfacile.domain.model.Prestation;
import be.profacile.soinfacile.rest.dto.request.CreationPrestationRequest;
import be.profacile.soinfacile.rest.dto.response.PrestationResponse;

import org.springframework.stereotype.Component;

/** Mapping REST pur : DTO ↔ entité, sans accès à la base. */
@Component
public class PrestationMapper {

    public Prestation toEntity(CreationPrestationRequest request) {
        if (request == null) throw new IllegalArgumentException("DTO requis");
        Prestation entity = new Prestation();
        entity.setDateHeure(request.dateHeure());
        entity.setRemarques(request.remarques());
        return entity;
    }

    public PrestationResponse toResponse(Prestation entity) {
        if (entity == null) throw new IllegalArgumentException("Entité requise");
        return new PrestationResponse(
                entity.getId(),
                entity.getDateHeure(),
                entity.getDureeMinutes(),
                entity.getStatut(),
                entity.getAnnulationTardive(),
                entity.getPatient() == null ? null : entity.getPatient().getId(),
                entity.getPrestataire() == null ? null : entity.getPrestataire().getId(),
                entity.getTypeSoin() == null ? null : entity.getTypeSoin().getId());
    }

    public be.profacile.soinfacile.rest.dto.response.CloturePrestationResponse toClotureResponse(
            Prestation entity) {
        return new be.profacile.soinfacile.rest.dto.response.CloturePrestationResponse(
                entity.getId(), entity.getStatut(), entity.getNotePassage());
    }
}
