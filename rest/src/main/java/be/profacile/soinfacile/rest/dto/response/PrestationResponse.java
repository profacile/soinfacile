package be.profacile.soinfacile.rest.dto.response;

import be.profacile.soinfacile.domain.model.StatutPrestation;
import java.time.LocalDateTime;

/** Contrat de sortie explicite : aucune entité JPA ni donnée d’authentification. */
public record PrestationResponse(
        Long id,
        LocalDateTime dateHeure,
        int dureeMinutes,
        StatutPrestation statut,
        boolean annulationTardive,
        Long patientId,
        Long prestataireId,
        Long typeSoinId
) {}
