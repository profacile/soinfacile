package be.profacile.soinfacile.rest.dto.response;

import be.profacile.soinfacile.domain.model.*;

import java.time.*;

/** Contrat de sortie explicite : aucune entité JPA ni donnée d’authentification. */
public record TypeSoinResponse(
        Long id,
        String libelle,
        boolean prescriptionRequise,
        int dureeMinutes,
        java.util.List<Long> professionIds) {}
