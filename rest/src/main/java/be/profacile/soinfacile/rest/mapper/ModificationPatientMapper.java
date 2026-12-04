package be.profacile.soinfacile.rest.mapper;

import be.profacile.soinfacile.domain.model.Patient;
import be.profacile.soinfacile.rest.dto.request.ModificationPatientRequest;
import org.springframework.stereotype.Component;

/** Mapping pur : aucune règle métier, aucun accès repository. */
@Component
public class ModificationPatientMapper {

    public Patient toEntity(ModificationPatientRequest request) {
        if (request == null) throw new IllegalArgumentException("DTO requis");
        Patient entity = new Patient();
        entity.setNom(request.nom());
        entity.setPrenom(request.prenom());
        entity.setAdresseSoins(request.adresseSoins());
        entity.setCodePostal(request.codePostal());
        entity.setPersonneContact(request.personneContact());
        entity.setTelephone(request.telephone());
        return entity;
    }
}
