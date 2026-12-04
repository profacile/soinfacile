package be.profacile.soinfacile.rest.mapper;

import be.profacile.soinfacile.domain.model.Prestation;
import be.profacile.soinfacile.rest.dto.request.CreationPrestationRequest;
import org.springframework.stereotype.Component;

/** Mapping pur : aucune règle métier, aucun accès repository. */
@Component
public class CreationPrestationMapper {

    public Prestation toEntity(CreationPrestationRequest request) {
        if (request == null) throw new IllegalArgumentException("DTO requis");
        Prestation entity = new Prestation();
        entity.setDateHeure(request.dateHeure());
        entity.setRemarques(request.remarques());
        return entity;
    }
}
