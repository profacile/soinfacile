package be.profacile.soinfacile.rest.mapper;

import be.profacile.soinfacile.domain.model.*;
import be.profacile.soinfacile.domain.model.Patient;
import be.profacile.soinfacile.rest.dto.request.ModificationPatientRequest;
import be.profacile.soinfacile.rest.dto.response.PatientResponse;

import org.springframework.stereotype.Component;

/** Mapping REST pur : DTO ↔ entité, sans accès à la base. */
@Component
public class PatientMapper {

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

    public PatientResponse toResponse(Patient entity) {
        if (entity == null) throw new IllegalArgumentException("Entité requise");
        return new PatientResponse(
                entity.getId(),
                entity.getNom(),
                entity.getPrenom(),
                entity.getAdresseSoins(),
                entity.getCodePostal(),
                entity.getPersonneContact());
    }
}
