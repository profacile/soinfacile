package be.profacile.soinfacile.rest.dto.response;

import be.profacile.soinfacile.domain.model.*;

import java.time.*;

/** Contrat de sortie explicite : aucune entité JPA ni donnée d’authentification. */
public record PrescriptionResponse(
        Long id, String nomFichier, LocalDateTime dateAjout, Long prestationId) {}
