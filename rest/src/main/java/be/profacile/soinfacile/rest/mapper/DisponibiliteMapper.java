package be.profacile.soinfacile.rest.mapper;

import be.profacile.soinfacile.domain.model.*;
import be.profacile.soinfacile.domain.model.Disponibilite;
import be.profacile.soinfacile.rest.dto.request.PlageDisponibiliteRequest;
import be.profacile.soinfacile.rest.dto.response.DisponibiliteResponse;

import org.springframework.stereotype.Component;

/** Mapping REST pur : DTO ↔ entité, sans accès à la base. */
@Component
public class DisponibiliteMapper {

    public Disponibilite toEntity(PlageDisponibiliteRequest request) {
        if (request == null) throw new IllegalArgumentException("DTO requis");
        Disponibilite entity = new Disponibilite();
        entity.setJour(request.jour());
        entity.setHeureDebut(request.heureDebut());
        entity.setHeureFin(request.heureFin());
        return entity;
    }

    public java.util.List<Disponibilite> toEntities(
            java.util.List<PlageDisponibiliteRequest> requests) {
        if (requests == null) throw new IllegalArgumentException("Plages requises");
        return requests.stream().map(this::toEntity).toList();
    }

    public DisponibiliteResponse toResponse(Disponibilite entity) {
        if (entity == null) throw new IllegalArgumentException("Entité requise");
        return new DisponibiliteResponse(
                entity.getId(), entity.getJour(), entity.getHeureDebut(), entity.getHeureFin());
    }
}
