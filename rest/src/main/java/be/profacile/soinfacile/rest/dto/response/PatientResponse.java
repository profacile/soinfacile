package be.profacile.soinfacile.rest.dto.response;

import be.profacile.soinfacile.domain.model.*;

import java.time.*;

/** Contrat de sortie explicite : aucune entité JPA ni donnée d’authentification. */
public record PatientResponse(
        Long id,
        String nom,
        String prenom,
        String adresseSoins,
        String codePostal,
        String personneContact) {}
