package be.profacile.soinfacile.rest.mapper;

import be.profacile.soinfacile.domain.model.Prescription;
import be.profacile.soinfacile.rest.dto.request.CreationPrescriptionFictiveRequest;
import org.springframework.stereotype.Component;

/** Mapping pur : aucune règle métier, aucun accès repository. */
@Component
public class CreationPrescriptionFictiveMapper {

    public Prescription toEntity(CreationPrescriptionFictiveRequest request) {
        if (request == null) throw new IllegalArgumentException("DTO requis");
        Prescription entity = new Prescription();
        entity.setNomFichier(request.nomFichier());
        entity.setCheminChiffre(request.referenceStockageProtege());
        return entity;
    }
}
