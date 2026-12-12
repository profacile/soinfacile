package be.profacile.soinfacile.rest.dto.response;

import be.profacile.soinfacile.domain.model.StatutPrestation;

/** Réponse privée de clôture ; aucune note clinique dans les listes de planning. */
public record CloturePrestationResponse(
        Long id,
        StatutPrestation statut,
        String notePassage
) {}
